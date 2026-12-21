
package com.zhizhin.starwarspractice.data.download

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import android.webkit.URLUtil
import androidx.core.content.FileProvider
import java.io.File

class ResumeDownloader(context: Context) {

    private val appContext = context.applicationContext

    private val downloadManager =
        appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    fun download(url: String): Long {
        val uri = Uri.parse(url.trim())

        require(
            (uri.scheme == "https" || uri.scheme == "http") &&
                    !uri.host.isNullOrBlank()
        ) {
            "Укажите корректную ссылку, начинающуюся с http:// или https://"
        }

        val originalFileName = URLUtil.guessFileName(
            url,
            null,
            "application/pdf"
        )

        val safeFileName = originalFileName
            .replace(Regex("[^a-zA-Z0-9а-яА-Я._-]"), "_")
            .ifBlank { "resume.pdf" }

        val fileName = "${System.currentTimeMillis()}_$safeFileName"

        val extension = fileName.substringAfterLast(".", "pdf").lowercase()

        val mimeType = MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(extension)
            ?: "application/pdf"

        val request = DownloadManager.Request(uri)
            .setTitle(safeFileName)
            .setDescription("Загрузка резюме")
            .setMimeType(mimeType)
            .setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)

        // Не задаём destination вручную:
        // DownloadManager использует стандартное расположение загрузок.

        return downloadManager.enqueue(request)
    }

    fun isSuccessful(downloadId: Long): Boolean {
        val query = DownloadManager.Query()
            .setFilterById(downloadId)

        downloadManager.query(query).use { cursor ->
            if (cursor.moveToFirst()) {
                val statusIndex = cursor.getColumnIndex(
                    DownloadManager.COLUMN_STATUS
                )

                if (statusIndex >= 0) {
                    return cursor.getInt(statusIndex) ==
                            DownloadManager.STATUS_SUCCESSFUL
                }
            }
        }

        return false
    }

    fun getDownloadedUri(downloadId: Long): Uri? {
        val downloadedUri = downloadManager.getUriForDownloadedFile(downloadId)
            ?: return null

        return when (downloadedUri.scheme) {
            "content" -> downloadedUri

            "file" -> {
                val filePath = downloadedUri.path ?: return null
                val file = File(filePath)

                if (!file.exists()) {
                    return null
                }

                FileProvider.getUriForFile(
                    appContext,
                    "${appContext.packageName}.fileprovider",
                    file
                )
            }

            else -> null
        }
    }

    fun getMimeType(url: String): String {
        val extension = Uri.parse(url)
            .lastPathSegment
            ?.substringAfterLast(".", "")
            ?.lowercase()

        return extension
            ?.takeIf { it.isNotBlank() }
            ?.let {
                MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(it)
            }
            ?: "application/pdf"
    }
}
