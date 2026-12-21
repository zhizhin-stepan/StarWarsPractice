package com.zhizhin.starwarspractice.presentation.characters

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhizhin.starwarspractice.domain.model.Character
import com.zhizhin.starwarspractice.domain.repository.FavoriteRepository
import com.zhizhin.starwarspractice.domain.usecase.GetCharacterByIdUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharacterDetailsViewModel(
    private val characterId: Int,
    private val getCharacterByIdUseCase: GetCharacterByIdUseCase,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterDetailsUiState())
    val uiState: StateFlow<CharacterDetailsUiState> = _uiState.asStateFlow()

    private var loadedCharacter: Character? = null

    init {
        loadCharacter()
        observeFavorites()
    }

    private fun loadCharacter() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val character = getCharacterByIdUseCase(characterId)
                loadedCharacter = character

                _uiState.value = _uiState.value.copy(
                    character = character.toUiModel(),
                    isLoading = false,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    "CharacterDetailsViewModel",
                    "Ошибка загрузки персонажа",
                    exception
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Не удалось загрузить персонажа: ${exception.message}"
                )
            }
        }
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.favorites.collect { favorites ->
                _uiState.value = _uiState.value.copy(
                    isFavorite = favorites.any { it.id == characterId }
                )
            }
        }
    }

    fun toggleFavorite() {
        val character = loadedCharacter ?: return

        viewModelScope.launch {
            try {
                favoriteRepository.toggleFavorite(character)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    "CharacterDetailsViewModel",
                    "Ошибка изменения избранного",
                    exception
                )
            }
        }
    }

    fun retry() {
        loadCharacter()
    }

    private fun Character.toUiModel() = CharacterDetailsUiModel(
        id = id,
        name = name,
        heightText = "Рост: $height см",
        massText = "Масса: $mass",
        hairColorText = "Цвет волос: $hairColor",
        skinColorText = "Цвет кожи: $skinColor",
        eyeColorText = "Цвет глаз: $eyeColor",
        birthYearText = "Год рождения: $birthYear",
        genderText = "Пол: $gender",
        homeworldText = "Родная планета: $homeworld"
    )
}