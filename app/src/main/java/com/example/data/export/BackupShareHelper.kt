package com.example.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupShareHelper {

    fun ensureExportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getFileProviderUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    suspend fun writeBackupJson(outputStream: OutputStream, jsonContent: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                outputStream.write(jsonContent.toByteArray(Charsets.UTF_8))
                outputStream.flush()
            }
        }

    suspend fun readTextFromUri(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: throw IllegalStateException("Tidak dapat membaca file yang dipilih.")
            }
        }

    suspend fun createCachedBackupFile(
        context: Context,
        jsonContent: String
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val file = File(ensureExportDir(context), "SakuKos_Backup_${timestamp}.json")
            file.writeText(jsonContent, Charsets.UTF_8)
            file
        }
    }

    fun shareFileToDriveOrChooser(
        context: Context,
        file: File,
        mimeType: String,
        chooserTitle: String,
        preferGoogleDrive: Boolean = false
    ): Boolean {
        val uri = getFileProviderUri(context, file)
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (preferGoogleDrive) {
            val driveIntent = Intent(baseIntent).apply {
                setPackage("com.google.android.apps.docs")
            }
            try {
                context.startActivity(driveIntent)
                return true
            } catch (_: ActivityNotFoundException) {
                // Fall back to chooser if Google Drive app isn't installed
            }
        }

        return try {
            context.startActivity(Intent.createChooser(baseIntent, chooserTitle))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
