package com.zhizhin.starwarspractice.presentation.characters

data class CharacterDetailsUiState(
    val character: CharacterDetailsUiModel? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)