package com.zhizhin.starwarspractice.presentation.characters

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhizhin.starwarspractice.domain.model.Character
import com.zhizhin.starwarspractice.domain.model.FilterSettings
import com.zhizhin.starwarspractice.domain.repository.FavoriteRepository
import com.zhizhin.starwarspractice.domain.repository.FilterSettingsRepository
import com.zhizhin.starwarspractice.domain.usecase.GetCharactersUseCase
import com.zhizhin.starwarspractice.presentation.settings.FilterBadgeCache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CharactersViewModel(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val favoriteRepository: FavoriteRepository,
    private val filterSettingsRepository: FilterSettingsRepository,
    private val badgeCache: FilterBadgeCache
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharactersUiState())
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    private var currentPage = 1
    private var currentSearch = ""
    private var filterSettings = FilterSettings()

    private var loadedCharacters: List<Character> = emptyList()

    init {
        observeFilterSettings()
        observeFavorites()
        loadCharacters()
    }

    /**
     * Получает настройки фильтрации из репозитория.
     * Обновляет FilterBadgeCache и применяет новые фильтры.
     */
    private fun observeFilterSettings() {
        viewModelScope.launch {
            filterSettingsRepository.settings
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    Log.e(
                        "CharactersViewModel",
                        "Не удалось получить настройки фильтрации",
                        exception
                    )
                }
                .collect { settings ->
                    val previousSettings = filterSettings
                    filterSettings = settings

                    badgeCache.update(settings)

                    if (previousSettings.name.trim() != settings.name.trim()) {
                        loadCharacters(page = 1, search = "")
                    } else {
                        updateFilteredCharacters()
                    }
                }
        }
    }

    /**
     * Получает список избранных персонажей и обновляет их ID в UI-состоянии.
     */
    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.favorites
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    Log.e(
                        "CharactersViewModel",
                        "Не удалось загрузить избранное",
                        exception
                    )
                }
                .collect { characters ->
                    _uiState.value = _uiState.value.copy(
                        favoriteIds = characters.map { it.id }.toSet()
                    )
                }
        }
    }

    /**
     * Загружает персонажей из SWAPI.
     */
    fun loadCharacters(
        page: Int = currentPage,
        search: String = currentSearch
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val effectiveSearch = search.ifBlank {
                    filterSettings.name.trim()
                }

                val characters = getCharactersUseCase(
                    page = page,
                    search = effectiveSearch
                )

                currentPage = page
                currentSearch = search
                loadedCharacters = characters

                updateFilteredCharacters()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    "CharactersViewModel",
                    "Ошибка загрузки персонажей из SWAPI",
                    exception
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Не удалось загрузить персонажей: ${exception.message}"
                )
            }
        }
    }

    /**
     * Применяет настройки фильтрации к загруженным персонажам.
     */
    private fun updateFilteredCharacters() {
        val settings = filterSettings

        val filteredCharacters = loadedCharacters.filter { character ->

            val matchesName = settings.name.isBlank() ||
                    character.name.contains(
                        settings.name.trim(),
                        ignoreCase = true
                    )

            val matchesGender = settings.gender == "ALL" ||
                    character.gender.equals(
                        settings.gender,
                        ignoreCase = true
                    ) ||
                    (
                            settings.gender.equals("other", ignoreCase = true) &&
                                    !character.gender.equals("male", ignoreCase = true) &&
                                    !character.gender.equals("female", ignoreCase = true)
                            )

            val characterHeight = character.height.toIntOrNull()

            val matchesHeight = settings.minHeight <= 0 ||
                    (
                            characterHeight != null &&
                                    characterHeight >= settings.minHeight
                            )

            matchesName && matchesGender && matchesHeight
        }

        val uiModels = filteredCharacters.map { character ->
            CharacterListItemUiModel(
                id = character.id,
                name = character.name,
                heightText = "Рост: ${character.height} см",
                genderText = "Пол: ${character.gender}"
            )
        }

        _uiState.value = _uiState.value.copy(
            characters = uiModels,
            isLoading = false,
            error = null
        )
    }

    /**
     * Обновляет настройки фильтрации.
     * Обычно вызывается после сохранения настроек на экране Settings.
     */
    fun setFilterSettings(settings: FilterSettings) {
        val previousSettings = filterSettings
        filterSettings = settings

        badgeCache.update(settings)

        if (previousSettings.name.trim() != settings.name.trim()) {
            loadCharacters(page = 1, search = "")
        } else {
            updateFilteredCharacters()
        }
    }

    /**
     * Выполняет поиск персонажей.
     */
    fun searchCharacters(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query
        )

        loadCharacters(
            page = 1,
            search = query.trim()
        )
    }

    /**
     * Добавляет персонажа в избранное или удаляет его оттуда.
     */
    fun toggleFavorite(characterId: Int) {
        val character = loadedCharacters.find { it.id == characterId } ?: return

        viewModelScope.launch {
            try {
                favoriteRepository.toggleFavorite(character)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    "CharactersViewModel",
                    "Не удалось изменить состояние избранного",
                    exception
                )
            }
        }
    }

    /**
     * Повторяет загрузку персонажей после ошибки.
     */
    fun retry() {
        loadCharacters()
    }
}