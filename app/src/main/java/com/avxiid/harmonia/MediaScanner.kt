package com.avxiid.harmonia

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore

private val ALLOWED_EXTS = setOf("mp3", "flac", "wav", "aac", "m4a", "ogg", "opus", "alac", "wma")

fun scanLocalMusic(context: Context): List<AudioTrack> {
    val tracks = mutableListOf<AudioTrack>()
    val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.DISPLAY_NAME
    )
    val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
    val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

    context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

        while (cursor.moveToNext()) {
            val displayName = cursor.getString(nameCol) ?: continue
            val ext = displayName.substringAfterLast('.', "").lowercase()
            if (ext == "mp4" || ext !in ALLOWED_EXTS) continue

            val id = cursor.getLong(idCol)
            val uri = ContentUris.withAppendedId(collection, id)
            tracks.add(
                AudioTrack(
                    id = id,
                    title = cursor.getString(titleCol) ?: displayName,
                    artist = cursor.getString(artistCol) ?: "Unknown Artist",
                    durationMs = cursor.getLong(durCol),
                    uri = uri,
                    ext = ext
                )
            )
        }
    }
    return tracks
}
