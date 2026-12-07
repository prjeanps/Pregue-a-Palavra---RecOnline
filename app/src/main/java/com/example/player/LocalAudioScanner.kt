package com.example.player

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import com.example.model.LocalAudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalAudioScanner(private val context: Context) {

    private val tag = "LocalAudioScanner"

    suspend fun scanDeviceAudio(): List<LocalAudioTrack> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<LocalAudioTrack>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE
        )

        val selection = "${MediaStore.Audio.Media.DURATION} >= ?"
        val selectionArgs = arrayOf("5000") // Only files longer than 5 seconds
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        try {
            val queryUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            }

            context.contentResolver.query(
                queryUri,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val rawTitle = cursor.getString(titleCol) ?: "Faixa Sem Título"
                    val artist = cursor.getString(artistCol).let {
                        if (it.isNullOrBlank() || it == "<unknown>") "Artista Desconhecido" else it
                    }
                    val album = cursor.getString(albumCol).let {
                        if (it.isNullOrBlank() || it == "<unknown>") "Áudio Local" else it
                    }
                    val durationMs = cursor.getLong(durationCol)
                    val sizeBytes = cursor.getLong(sizeCol)

                    val contentUri = ContentUris.withAppendedId(queryUri, id)

                    tracks.add(
                        LocalAudioTrack(
                            id = "media_$id",
                            title = rawTitle,
                            artist = artist,
                            album = album,
                            durationMs = durationMs,
                            uriString = contentUri.toString(),
                            fileSizeFormatted = formatFileSize(sizeBytes),
                            isSample = false
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Erro ao escanear MediaStore", e)
        }

        tracks
    }

    suspend fun parseTrackFromUri(uri: Uri): LocalAudioTrack? = withContext(Dispatchers.IO) {
        try {
            var fileName = "Áudio Importado"
            var fileSize = 0L

            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex) ?: fileName
                    }
                    if (sizeIndex != -1) {
                        fileSize = cursor.getLong(sizeIndex)
                    }
                }
            }

            var title = fileName.substringBeforeLast(".")
            var artist = "Artista Local"
            var album = "Importados"
            var durationMs = 0L

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val extractedTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                val extractedArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                val extractedAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                val extractedDuration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)

                if (!extractedTitle.isNullOrBlank()) title = extractedTitle
                if (!extractedArtist.isNullOrBlank()) artist = extractedArtist
                if (!extractedAlbum.isNullOrBlank()) album = extractedAlbum
                if (!extractedDuration.isNullOrBlank()) durationMs = extractedDuration.toLongOrNull() ?: 0L
            } catch (e: Exception) {
                Log.w(tag, "Não foi possível extrair metadados via MediaMetadataRetriever: ${e.message}")
            } finally {
                try {
                    retriever.release()
                } catch (ignored: Exception) {}
            }

            LocalAudioTrack(
                id = "doc_${uri.hashCode()}_${System.currentTimeMillis()}",
                title = title,
                artist = artist,
                album = album,
                durationMs = durationMs,
                uriString = uri.toString(),
                fileSizeFormatted = formatFileSize(fileSize),
                isSample = false
            )
        } catch (e: Exception) {
            Log.e(tag, "Falha ao processar arquivo importado", e)
            null
        }
    }

    private fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) {
            "%.1f MB".format(mb)
        } else {
            "%.0f KB".format(kb)
        }
    }
}
