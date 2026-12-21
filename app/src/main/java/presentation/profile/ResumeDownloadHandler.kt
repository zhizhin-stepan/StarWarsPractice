
package com.zhizhin.starwarspractice.presentation.profile

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.zhizhin.starwarspractice.data.download.ResumeDownloader

@Composable
fun rememberResumeDownloadHandler(): (String) -> Unit {
    val context = LocalContext.current

    val downloader = remember(context) {
        ResumeDownloader(context)
    }

    var pendingDownloadId by remember {
        mutableStateOf<Long?>(null)
    }

    var pendingDownloadUrl by remember {
        mutableStateOf<String?>(null)
    }

    // Получаем уведомление системы о завершении загрузки.
    DisposableEffect(context, downloader) {

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(
                receiverContext: Context,
                intent: Intent
            ) {
                if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) {
                    return
                }

                val completedId = intent.getLongExtra(
                    DownloadManager.EXTRA_DOWNLOAD_ID,
                    -1L
                )

                if (completedId != pendingDownloadId) {
                    return
                }

                val url = pendingDownloadUrl

                if (downloader.isSuccessful(completedId)) {
                    val documentUri =
                        downloader.getDownloadedUri(completedId)

                    if (documentUri != null && url != null) {
                        val mimeType = downloader.getMimeType(url)

                        val openIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(documentUri, mimeType)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }

                        try {
                            context.startActivity(
                                Intent.createChooser(
                                    openIntent,
                                    "Открыть резюме"
                                )
                            )
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Не найдено приложение для открытия документа.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Не удалось получить скачанный файл.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        context,
                        "Не удалось скачать резюме.",
                        Toast.LENGTH_LONG
                    ).show()
                }

                pendingDownloadId = null
                pendingDownloadUrl = null
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    return remember(context, downloader) {
        { url: String ->
            try {
                val downloadId = downloader.download(url)

                pendingDownloadId = downloadId
                pendingDownloadUrl = url.trim()

                Toast.makeText(
                    context,
                    "Резюме загружается. Дождитесь завершения загрузки.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (exception: Exception) {
                Toast.makeText(
                    context,
                    exception.message ?: "Не удалось начать загрузку.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
