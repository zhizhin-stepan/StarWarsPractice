
package com.zhizhin.starwarspractice.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhizhin.starwarspractice.domain.model.UserProfile
import com.zhizhin.starwarspractice.domain.usecase.GetProfileUseCase
import com.zhizhin.starwarspractice.domain.usecase.SaveProfileUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileEditViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val saveProfileUseCase: SaveProfileUseCase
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

    fun onFullNameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            fullName = value,
            saved = false,
            error = null
        )
    }

    fun onAvatarUriChange(value: String?) {
        _uiState.value = _uiState.value.copy(
            avatarUri = value,
            saved = false,
            error = null
        )
    }

    fun onResumeUrlChange(value: String) {
        _uiState.value = _uiState.value.copy(
            resumeUrl = value,
            saved = false,
            error = null
        )
    }

    fun saveProfile(onSaved: () -> Unit) {
        val currentState = _uiState.value

        viewModelScope.launch {
            _uiState.value = currentState.copy(
                isSaving = true,
                saved = false,
                error = null
            )

            try {
                val profile = UserProfile(
                    fullName = currentState.fullName.trim(),
                    avatarUri = currentState.avatarUri,
                    resumeUrl = currentState.resumeUrl.trim()
                )

                saveProfileUseCase(profile)

                _uiState.value = _uiState.value.copy(
                    fullName = profile.fullName,
                    resumeUrl = profile.resumeUrl,
                    isSaving = false,
                    saved = true,
                    error = null
                )

                onSaved()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = "Не удалось сохранить профиль."
                )
            }
        }
    }
}
