
package com.zhizhin.starwarspractice.presentation.profile

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.zhizhin.starwarspractice.data.download.ResumeDownloader
import org.koin.compose.koinInject

@Composable
fun ObserveResumeDownload(
    viewModel: ProfileViewModel
) {
    val context = LocalContext.current
    val downloader: ResumeDownloader = koinInject()

    val state by viewModel.uiState.collectAsState()
    val currentState by rememberUpdatedState(state)

    DisposableEffect(context, downloader, viewModel) {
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

                val downloadState = currentState

                if (completedId != downloadState.downloadId) {
                    return
                }

                if (downloader.isSuccessful(completedId)) {
                    val documentUri =
                        downloader.getDownloadedUri(completedId)

                    val url = downloadState.downloadUrl

                    if (documentUri != null && url != null) {
                        val openIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(
                                documentUri,
                                downloader.getMimeType(url)
                            )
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

                viewModel.clearDownloadState()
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
}
