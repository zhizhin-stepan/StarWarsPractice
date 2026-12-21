package com.zhizhin.starwarspractice.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhizhin.starwarspractice.data.download.ResumeDownloader
import com.zhizhin.starwarspractice.domain.usecase.GetProfileUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val resumeDownloader: ResumeDownloader
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observeProfile()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            try {
                getProfileUseCase().collect { profile ->
                    _uiState.value = _uiState.value.copy(
                        fullName = profile.fullName,
                        avatarUri = profile.avatarUri,
                        resumeUrl = profile.resumeUrl,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Не удалось загрузить профиль."
                )
            }
        }
    }

    fun downloadResume(url: String) {
        if (url.isBlank()) return

        try {
            val downloadId = resumeDownloader.download(url)

            _uiState.value = _uiState.value.copy(
                downloadId = downloadId,
                downloadUrl = url.trim(),
                error = null
            )
        } catch (exception: Exception) {
            _uiState.value = _uiState.value.copy(
                error = exception.message
                    ?: "Не удалось начать загрузку резюме."
            )
        }
    }

    fun clearDownloadState() {
        _uiState.value = _uiState.value.copy(
            downloadId = null,
            downloadUrl = null
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(
            error = null
        )
    }
}