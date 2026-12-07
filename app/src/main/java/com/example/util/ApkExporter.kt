package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object ApkExporter {

    private const val TAG = "ApkExporter"
    const val APK_FILENAME = "RecOnLine.apk"

    data class ExportResult(
        val success: Boolean,
        val savedToDownloads: Boolean,
        val contentUri: Uri? = null,
        val filePath: String? = null,
        val fileSizeBytes: Long = 0L,
        val errorMessage: String? = null
    )

    /**
     * Extracts the running app's base APK file, copies it to the internal cache
     * for sharing via FileProvider, and saves a copy into the device's public Downloads directory.
     */
    fun exportApk(context: Context): ExportResult {
        return try {
            val sourceApkPath = context.applicationInfo.sourceDir
            val sourceApk = File(sourceApkPath)

            if (!sourceApk.exists() || sourceApk.length() == 0L) {
                return ExportResult(
                    success = false,
                    savedToDownloads = false,
                    errorMessage = "Arquivo do aplicativo não encontrado no sistema."
                )
            }

            val apkSize = sourceApk.length()

            // 1. Copy to cache directory for FileProvider sharing
            val cacheApkDir = File(context.cacheDir, "apks").apply { mkdirs() }
            val cachedApkFile = File(cacheApkDir, APK_FILENAME)
            copyFile(sourceApk, cachedApkFile)

            val shareUri = try {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    cachedApkFile
                )
            } catch (e: Exception) {
                Log.e(TAG, "Erro ao obter URI do FileProvider", e)
                null
            }

            // 2. Save into Downloads folder
            var savedToDownloads = false
            var finalPath = "Downloads/$APK_FILENAME"

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val contentValues = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, APK_FILENAME)
                        put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }

                    val resolver = context.contentResolver
                    val downloadUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

                    if (downloadUri != null) {
                        resolver.openOutputStream(downloadUri)?.use { output ->
                            FileInputStream(sourceApk).use { input ->
                                input.copyTo(output)
                            }
                        }
                        contentValues.clear()
                        contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(downloadUri, contentValues, null, null)
                        savedToDownloads = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    downloadsDir.mkdirs()
                    val destFile = File(downloadsDir, APK_FILENAME)
                    copyFile(sourceApk, destFile)
                    savedToDownloads = destFile.exists() && destFile.length() > 0
                    finalPath = destFile.absolutePath
                }
            } catch (e: Exception) {
                Log.w(TAG, "Aviso ao salvar na pasta Downloads (usando cache compartilhado)", e)
                // Even if public Downloads fails due to legacy permissions, cachedApkFile is available for sharing/installing
            }

            ExportResult(
                success = true,
                savedToDownloads = savedToDownloads,
                contentUri = shareUri,
                filePath = finalPath,
                fileSizeBytes = apkSize
            )
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao exportar APK", e)
            ExportResult(
                success = false,
                savedToDownloads = false,
                errorMessage = e.localizedMessage ?: "Erro desconhecido ao exportar o APK."
            )
        }
    }

    /**
     * Shares the APK file directly with another smartphone via WhatsApp, Bluetooth, Telegram, Drive, etc.
     */
    fun shareApkFile(context: Context, contentUri: Uri) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "Instalador RecOnLine APK")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Instale o aplicativo oficial RecOnLine no seu celular para ouvir a rádio 24h e tocar seus MP3!"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Enviar APK do RecOnLine para outro celular").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao compartilhar arquivo APK", e)
            Toast.makeText(context, "Não foi possível abrir o compartilhamento do arquivo APK.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Triggers the Android package installer to install the downloaded APK.
     */
    fun promptInstallApk(context: Context, contentUri: Uri) {
        try {
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao iniciar instalação do APK", e)
            Toast.makeText(context, "Para instalar, abra o arquivo RecOnLine.apk na pasta Downloads.", Toast.LENGTH_LONG).show()
        }
    }

    private fun copyFile(src: File, dst: File) {
        FileInputStream(src).use { inStream ->
            FileOutputStream(dst).use { outStream ->
                inStream.copyTo(outStream)
            }
        }
    }
}
