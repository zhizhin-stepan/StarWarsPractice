package com.zhizhin.starwarspractice.presentation.profile

data class ProfileUiState(
    val fullName: String = "",
    val avatarUri: String? = null,
    val resumeUrl: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,

    // Состояние загрузки резюме
    val downloadId: Long? = null,
    val downloadUrl: String? = null
)