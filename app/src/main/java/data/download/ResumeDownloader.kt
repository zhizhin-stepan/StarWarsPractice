
package com.zhizhin.starwarspractice.data.download

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import android.webkit.URLUtil

class ResumeDownloader(context: Context) {

    private val appContext = context.applicationContext

    private val downloadManager =
        appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    /**
     * Запускает скачивание резюме.
     *
     * Файл сохраняется в системную папку Downloads.
     * DownloadManager самостоятельно выполняет загрузку в фоне.
     */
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

        // Добавляем временную метку, чтобы не перезаписывать
        // ранее скачанный файл с таким же именем.
        val fileName = "${System.currentTimeMillis()}_$safeFileName"

        val extension = fileName.substringAfterLast(
            ".",
            "pdf"
        ).lowercase()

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
            .setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                fileName
            )
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)

        return downloadManager.enqueue(request)
    }

    /**
     * Проверяет, завершилась ли загрузка успешно.
     */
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

    /**
     * Возвращает URI скачанного документа.
     */
    fun getDownloadedUri(downloadId: Long): Uri? {
        return downloadManager.getUriForDownloadedFile(downloadId)
    }

    /**
     * Возвращает MIME-тип документа по ссылке.
     */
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
