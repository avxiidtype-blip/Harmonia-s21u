package com.avxiid.harmonia

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.provider.MediaStore
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.sqrt

object HarmoniaMediaScanner {

    private val allowedExt = setOf("mp3", "flac", "wav", "aac", "m4a", "ogg", "opus", "alac", "wma")

    // Thread-safe LRU cover cache and missing-art tracker
    private val artCache = LruCache<Long, Bitmap>(140)
    private val noArtSet: MutableSet<Long> = ConcurrentHashMap.newKeySet()
    private val waveformMemCache = LruCache<Long, FloatArray>(160)
    private val specsMemCache = LruCache<Long, String>(200)
    private val neutralPalette = Pair(0xFF2B2836L, 0xFF1A1822L)

    fun getCachedArt(trackId: Long): Bitmap? = artCache.get(trackId)

    suspend fun scanTracksAsync(context: Context): List<AudioTrack> = withContext(Dispatchers.IO) {
        val list = mutableListOf<AudioTrack>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sort = "${MediaStore.Audio.Media.TITLE} ASC"

        try {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sort
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val path = cursor.getString(dataCol) ?: ""
                    val displayName = cursor.getString(nameCol) ?: ""
                    val ext = (if (displayName.contains('.')) displayName else path)
                        .substringAfterLast('.', "")
                        .lowercase()

                    if (ext == "mp4" || ext !in allowedExt) continue

                    val duration = cursor.getLong(durCol)
                    if (duration < 4000L) continue

                    val dateAdded = cursor.getLong(dateCol)
                    val rawTitle = cursor.getString(titleCol) ?: displayName.substringBeforeLast('.')
                    val rawArtist = cursor.getString(artistCol) ?: ""
                    val rawAlbum = cursor.getString(albumCol) ?: ""

                    val (cleanTitle, cleanArtist) = cleanTrackMetadata(rawTitle, rawArtist, displayName)
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)

                    list.add(
                        AudioTrack(
                            id = id,
                            rawTitle = rawTitle,
                            title = cleanTitle,
                            artist = cleanArtist,
                            album = if (rawAlbum.equals("<unknown>", true)) "" else rawAlbum,
                            durationMs = duration,
                            dateAddedSec = dateAdded,
                            uri = uri,
                            path = path,
                            extension = ext.uppercase(),
                            qualityLabel = qualityLabelFor(ext),
                            initials = extractInitials(cleanTitle),
                            gradientColors = neutralPalette
                        )
                    )
                }
            }
        } catch (_: Throwable) {}

        list.sortedBy { it.title.lowercase() }
    }

    private fun cleanTrackMetadata(rawTitle: String, rawArtist: String, displayName: String): Pair<String, String> {
        var title = rawTitle.trim()
        var artist = rawArtist.trim()

        if (artist.equals("<unknown>", ignoreCase = true) || artist.equals("unknown", ignoreCase = true)) {
            artist = ""
        }

        val looksLikeFilename = title.contains("_-_") || title.contains("_") || title.matches(Regex("^\\d{1,3}[._\\-\\s].*"))
        if (looksLikeFilename || title.isBlank()) {
            var base = title.ifBlank { displayName.substringBeforeLast('.') }
            base = base.replace(Regex("^\\d{1,3}[\\s._\\-]+"), "")
            base = base.replace("_-_", " - ").replace('_', ' ').replace(Regex("\\s+"), " ").trim()

            if (artist.isBlank() && base.contains(" - ")) {
                val parts = base.split(" - ", limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    artist = parts[0].trim()
                    title = parts[1].trim()
                } else {
                    title = base
                }
            } else {
                title = base
            }
        }

        if (title.isBlank()) title = "Track"
        if (artist.isBlank()) artist = "Harmonia Library"
        return title to artist
    }

    private fun extractInitials(title: String): String {
        val cleaned = title.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()
        val words = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
            words.size == 1 && words[0].length >= 2 -> words[0].take(2).uppercase()
            words.size == 1 -> words[0].take(1).uppercase()
            else -> "♫"
        }
    }

    private fun qualityLabelFor(ext: String): String = when (ext.lowercase()) {
        "flac", "wav", "alac", "aiff" -> "LOSSLESS"
        "aac", "wma" -> "LOW QUALITY"
        else -> "LOSSY"
    }

    suspend fun loadAlbumArt(context: Context, track: AudioTrack): Bitmap? = withContext(Dispatchers.IO) {
        artCache.get(track.id)?.let { return@withContext it }
        if (noArtSet.contains(track.id)) return@withContext null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, track.uri)
            val bytes = retriever.embeddedPicture
            if (bytes != null && bytes.isNotEmpty()) {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                val maxDim = maxOf(opts.outWidth, opts.outHeight)
                val sample = if (maxDim > 512) (maxDim / 320).coerceAtLeast(1) else 1
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                if (bmp != null) {
                    artCache.put(track.id, bmp)
                    return@withContext bmp
                }
            }
            noArtSet.add(track.id)
            null
        } catch (_: Throwable) {
            noArtSet.add(track.id)
            null
        } finally {
            try { retriever.release() } catch (_: Throwable) {}
        }
    }

    fun getCachedWaveform(context: Context, trackId: Long): FloatArray? {
        waveformMemCache.get(trackId)?.let { return it }
        val file = waveformFile(context, trackId)
        if (!file.exists()) return null
        return try {
            val bytes = file.readBytes()
            if (bytes.isEmpty()) return null
            val out = FloatArray(bytes.size) { i -> (bytes[i].toInt() and 0xFF) / 255f }
            waveformMemCache.put(trackId, out)
            out
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun extractRealWaveform(
        context: Context,
        track: AudioTrack,
        barsCount: Int = 128
    ): FloatArray? = withContext(Dispatchers.IO) {
        getCachedWaveform(context, track.id)?.let { return@withContext it }

        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, track.uri, null)
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return@withContext null

            val mime = format.getString(MediaFormat.KEY_MIME) ?: return@withContext null
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                format.getLong(MediaFormat.KEY_DURATION)
            } else {
                track.durationMs * 1000L
            }
            if (durationUs <= 0L) return@withContext null

            extractor.selectTrack(audioTrackIndex)
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val bucketRms = FloatArray(barsCount)
            val bucketCount = IntArray(barsCount)
            val bufferInfo = MediaCodec.BufferInfo()
            val stepUs = (durationUs / barsCount).coerceAtLeast(100_000L)

            for (bar in 0 until barsCount) {
                val targetUs = (bar * stepUs).coerceIn(0L, durationUs - 1L)
                extractor.seekTo(targetUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                codec.flush()

                var decodedOne = false
                for (attempt in 0 until 6) {
                    val inIdx = codec.dequeueInputBuffer(8_000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val sampleSize = extractor.readSampleData(inBuf, 0)
                            if (sampleSize >= 0) {
                                codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                                extractor.advance()
                            } else {
                                codec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            }
                        }
                    }

                    val outIdx = codec.dequeueOutputBuffer(bufferInfo, 8_000)
                    if (outIdx >= 0) {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && bufferInfo.size > 0) {
                            outBuf.order(ByteOrder.LITTLE_ENDIAN)
                            outBuf.position(bufferInfo.offset)
                            outBuf.limit(bufferInfo.offset + bufferInfo.size)
                            val shortCount = bufferInfo.size / 2
                            if (shortCount > 0) {
                                var sumSq = 0.0
                                val step = maxOf(1, shortCount / 128)
                                var samples = 0
                                var pos = 0
                                while (pos < shortCount) {
                                    val s = outBuf.getShort(bufferInfo.offset + pos * 2).toFloat() / 32768f
                                    sumSq += (s * s)
                                    samples++
                                    pos += step
                                }
                                if (samples > 0) {
                                    val rms = sqrt(sumSq / samples).toFloat()
                                    bucketRms[bar] = bucketRms[bar] + rms
                                    bucketCount[bar] = bucketCount[bar] + 1
                                    decodedOne = true
                                }
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if (decodedOne) break
                    }
                }
            }

            var maxRms = 0.001f
            val avgRms = FloatArray(barsCount) { i ->
                val cnt = bucketCount[i]
                val v = if (cnt > 0) bucketRms[i] / cnt.toFloat() else 0f
                if (v > maxRms) maxRms = v
                v
            }

            val result = FloatArray(barsCount) { i ->
                val raw = if (bucketCount[i] > 0) avgRms[i] else {
                    val prev = if (i > 0) avgRms[i - 1] else maxRms * 0.35f
                    val next = if (i + 1 < barsCount) avgRms[i + 1] else prev
                    (prev + next) * 0.5f
                }
                (raw / maxRms).coerceIn(0.10f, 1.0f)
            }

            waveformMemCache.put(track.id, result)
            val file = waveformFile(context, track.id)
            file.parentFile?.mkdirs()
            val bytes = ByteArray(barsCount) { i -> (result[i] * 255f).toInt().coerceIn(0, 255).toByte() }
            file.writeBytes(bytes)

            result
        } catch (_: Throwable) {
            null
        } finally {
            try { codec?.stop() } catch (_: Throwable) {}
            try { codec?.release() } catch (_: Throwable) {}
            try { extractor.release() } catch (_: Throwable) {}
        }
    }

    private fun waveformFile(context: Context, trackId: Long): File {
        return File(File(context.cacheDir, "waveforms"), "$trackId.peaks")
    }

    fun clearCaches(context: Context) {
        artCache.evictAll()
        noArtSet.clear()
        waveformMemCache.evictAll()
        specsMemCache.evictAll()
        try { File(context.cacheDir, "waveforms").deleteRecursively() } catch (_: Throwable) {}
    }

    suspend fun loadAudioSpecs(context: Context, track: AudioTrack): String? = withContext(Dispatchers.IO) {
        specsMemCache.get(track.id)?.let { return@withContext it }
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, track.uri, null)
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    val sr = if (f.containsKey(MediaFormat.KEY_SAMPLE_RATE)) f.getInteger(MediaFormat.KEY_SAMPLE_RATE) else 0
                    val br = if (f.containsKey(MediaFormat.KEY_BIT_RATE)) f.getInteger(MediaFormat.KEY_BIT_RATE) else 0
                    val parts = mutableListOf<String>()
                    if (sr > 0) {
                        val khz = if (sr % 1000 == 0) "${sr / 1000} kHz" else "%.1f kHz".format(sr / 1000f)
                        parts.add(khz)
                    }
                    if (br > 0) parts.add("${br / 1000} kbps")
                    val text = parts.joinToString(" · ")
                    if (text.isNotEmpty()) {
                        specsMemCache.put(track.id, text)
                        return@withContext text
                    }
                    break
                }
            }
            null
        } catch (_: Throwable) {
            null
        } finally {
            try { extractor.release() } catch (_: Throwable) {}
        }
    }
}
