package com.zhizhin.starwarspractice.presentation.characters

data class CharactersUiState(
    val characters: List<CharacterListItemUiModel> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)