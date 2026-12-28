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
import kotlin.math.abs
import kotlin.math.sqrt

object HarmoniaMediaScanner {

    private val allowedExt = setOf("mp3", "flac", "wav", "aac", "m4a", "ogg", "opus", "alac", "wma")

    private val gradientPalettes = listOf(
        Pair(0xFF7C3AEDL, 0xFF2563EBL), // Violet -> Blue
        Pair(0xFFEC4899L, 0xFF8B5CF6L), // Pink -> Purple
        Pair(0xFF0EA5E9L, 0xFF10B981L), // Sky -> Emerald
        Pair(0xFFF59E0BL, 0xFFEF4444L), // Amber -> Coral
        Pair(0xFF6366F1L, 0xFF06B6D4L), // Indigo -> Cyan
        Pair(0xFF14B8A6L, 0xFF3B82F6L), // Teal -> Blue
        Pair(0xFFF97316L, 0xFFDB2777L), // Orange -> Magenta
        Pair(0xFFA855F7L, 0xFFEC4899L)  // Purple -> Rose
    )

    // In-memory LRU caches for 120 Hz scrolling
    private val artCache = LruCache<Long, Bitmap>(64)
    private val noArtSet = mutableSetOf<Long>()
    private val waveformMemCache = LruCache<Long, FloatArray>(128)

    fun scanTracks(context: Context): List<AudioTrack> {
        val list = mutableListOf<AudioTrack>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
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
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val path = cursor.getString(dataCol) ?: ""
                    val displayName = cursor.getString(nameCol) ?: ""
                    val ext = (if (displayName.contains('.')) displayName else path)
                        .substringAfterLast('.', "")
                        .lowercase()

                    // Strictly block mp4 and unsupported formats
                    if (ext == "mp4" || ext !in allowedExt) continue

                    val duration = cursor.getLong(durCol)
                    if (duration < 4000L) continue

                    val rawTitle = cursor.getString(titleCol) ?: displayName.substringBeforeLast('.')
                    val rawArtist = cursor.getString(artistCol) ?: ""
                    val rawAlbum = cursor.getString(albumCol) ?: ""

                    val (cleanTitle, cleanArtist) = cleanTrackMetadata(rawTitle, rawArtist, displayName)
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                    val palette = gradientPalettes[abs((id * 31L + cleanTitle.hashCode()).toInt()) % gradientPalettes.size]

                    list.add(
                        AudioTrack(
                            id = id,
                            rawTitle = rawTitle,
                            title = cleanTitle,
                            artist = cleanArtist,
                            album = if (rawAlbum.equals("<unknown>", true)) "" else rawAlbum,
                            durationMs = duration,
                            uri = uri,
                            path = path,
                            extension = ext.uppercase(),
                            qualityLabel = qualityLabelFor(ext),
                            initials = extractInitials(cleanTitle),
                            gradientColors = palette
                        )
                    )
                }
            }
        } catch (_: Throwable) {}

        return list.sortedBy { it.title.lowercase() }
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
            // Strip leading file index like 01_-_ or 02_
            base = base.replace(Regex("^\\d{1,3}[\\s._\\-]+"), "")
            // Normalize separators
            base = base.replace("_-_", " - ").replace('_', ' ').replace(Regex("\\s+"), " ").trim()

            // Try splitting "Artist - Title" if artist is empty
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
        if (track.id in noArtSet) return@withContext null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, track.uri)
            val bytes = retriever.embeddedPicture
            if (bytes != null && bytes.isNotEmpty()) {
                // Downsample cleanly to keep RAM & GPU fast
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

            // Sample ~128 evenly spaced chunks across the track for fast, accurate RMS decoding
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
                                    bucketRms[bar] += rms
                                    bucketCount[bar]++
                                    decodedOne = true
                                }
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if (decodedOne) break
                    }
                }
            }

            // Fill any empty bar with neighbor interpolation & normalize cleanly
            var maxRms = 0.001f
            for (i in 0 until barsCount) {
                if (bucketCount[i] > 0) {
                    bucketRms[i] /= bucketCount[i]
                    if (bucketRms[i] > maxRms) maxRms = bucketRms[i]
                }
            }
            val result = FloatArray(barsCount)
            for (i in 0 until barsCount) {
                val raw = if (bucketCount[i] > 0) bucketRms[i] else {
                    val prev = if (i > 0) bucketRms[i - 1] else maxRms * 0.35f
                    val next = if (i + 1 < barsCount) bucketRms[i + 1] else prev
                    (prev + next) * 0.5f
                }
                result[i] = (raw / maxRms).coerceIn(0.10f, 1.0f)
            }

            // Cache compact byte array to disk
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
}
