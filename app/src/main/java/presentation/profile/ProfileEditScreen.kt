
package com.zhizhin.starwarspractice.presentation.profile

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import java.io.File

@Composable
fun ProfileEditScreen(
    onDone: () -> Unit
) {
    val viewModel: ProfileEditViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showAvatarDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var pendingCameraUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var pendingCameraFilePath by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedUri = copyImageToInternalStorage(context, uri)

            if (savedUri != null) {
                viewModel.onAvatarUriChange(savedUri)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val filePath = pendingCameraFilePath

        if (success && filePath != null) {
            val photoFile = File(filePath)

            if (photoFile.exists() && photoFile.length() > 0) {
                viewModel.onAvatarUriChange(
                    Uri.fromFile(photoFile).toString()
                )
            }
        }

        pendingCameraUri = null
        pendingCameraFilePath = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Редактирование профиля",
            style = MaterialTheme.typography.headlineSmall
        )

        if (state.avatarUri != null) {
            AsyncImage(
                model = state.avatarUri,
                contentDescription = "Аватар пользователя",
                modifier = Modifier
                    .size(144.dp)
                    .clip(CircleShape)
                    .clickable {
                        showAvatarDialog = true
                    },
                contentScale = ContentScale.Crop
            )
        } else {
            Button(
                onClick = {
                    showAvatarDialog = true
                },
                modifier = Modifier.size(144.dp),
                shape = CircleShape
            ) {
                Text("Добавить фото")
            }
        }

        Text(
            text = "Нажмите на изображение, чтобы изменить фотографию",
            style = MaterialTheme.typography.bodySmall
        )

        OutlinedTextField(
            value = state.fullName,
            onValueChange = viewModel::onFullNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("ФИО") },
            singleLine = false
        )

        OutlinedTextField(
            value = state.resumeUrl,
            onValueChange = viewModel::onResumeUrlChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ссылка на резюме / портфолио") },
            placeholder = { Text("https://example.com/resume.pdf") },
            singleLine = true
        )

        state.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.saveProfile(onDone)
            },
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Готово")
            }
        }
    }

    if (showAvatarDialog) {
        AlertDialog(
            onDismissRequest = {
                showAvatarDialog = false
            },
            title = {
                Text("Фотография профиля")
            },
            text = {
                Text("Выберите способ добавления фотографии.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAvatarDialog = false

                        galleryLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }
                ) {
                    Text("Галерея")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAvatarDialog = false

                        try {
                            val photoDirectory = File(
                                context.filesDir,
                                "profile_photos"
                            ).apply {
                                mkdirs()
                            }

                            val photoFile = File.createTempFile(
                                "profile_avatar_",
                                ".jpg",
                                photoDirectory
                            )

                            val photoUri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                photoFile
                            )

                            pendingCameraUri = photoUri.toString()
                            pendingCameraFilePath = photoFile.absolutePath

                            cameraLauncher.launch(photoUri)
                        } catch (_: Exception) {
                            pendingCameraUri = null
                            pendingCameraFilePath = null
                        }
                    }
                ) {
                    Text("Камера")
                }
            }
        )
    }
}

private fun copyImageToInternalStorage(
    context: Context,
    sourceUri: Uri
): String? {
    return try {
        val photoDirectory = File(
            context.filesDir,
            "profile_photos"
        ).apply {
            mkdirs()
        }

        val destinationFile = File.createTempFile(
            "profile_avatar_",
            ".jpg",
            photoDirectory
        )

        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destinationFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return null

        Uri.fromFile(destinationFile).toString()
    } catch (_: Exception) {
        null
    }
}
