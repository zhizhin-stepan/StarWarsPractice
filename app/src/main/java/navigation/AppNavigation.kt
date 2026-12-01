
package navigation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zhizhin.starwarspractice.domain.model.Character
import com.zhizhin.starwarspractice.domain.repository.FavoriteRepository
import com.zhizhin.starwarspractice.domain.repository.FilterSettingsRepository
import com.zhizhin.starwarspractice.presentation.CharacterDetailsScreen
import com.zhizhin.starwarspractice.presentation.CharactersListScreen
import com.zhizhin.starwarspractice.presentation.characters.CharactersViewModel
import com.zhizhin.starwarspractice.presentation.characters.CharactersViewModelFactory
import com.zhizhin.starwarspractice.presentation.favorites.FavoritesScreen
import com.zhizhin.starwarspractice.presentation.favorites.FavoritesViewModel
import com.zhizhin.starwarspractice.presentation.favorites.FavoritesViewModelFactory
import com.zhizhin.starwarspractice.presentation.profile.ProfileEditScreen
import com.zhizhin.starwarspractice.presentation.profile.ProfileScreen
import com.zhizhin.starwarspractice.presentation.profile.ProfileViewModel
import com.zhizhin.starwarspractice.presentation.profile.ProfileViewModelFactory
import com.zhizhin.starwarspractice.presentation.settings.FilterBadgeCache
import com.zhizhin.starwarspractice.presentation.settings.FilterSettingsScreen
import org.koin.java.KoinJavaComponent
import java.io.File
import androidx.activity.result.PickVisualMediaRequest
import com.zhizhin.starwarspractice.presentation.profile.rememberResumeDownloadHandler

private const val CHARACTERS_ROUTE = "characters"
private const val FAVORITES_ROUTE = "favorites"
private const val SETTINGS_ROUTE = "settings"
private const val PROFILE_ROUTE = "profile"
private const val PROFILE_EDIT_ROUTE = "profile_edit"
private const val DETAILS_ROUTE = "details/{characterId}"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // ViewModel персонажей
    val charactersViewModel: CharactersViewModel = viewModel(
        factory = CharactersViewModelFactory()
    )

    val charactersState by charactersViewModel.uiState.collectAsState()

    // ViewModel избранного
    val favoriteRepository: FavoriteRepository = remember {
        KoinJavaComponent.get(FavoriteRepository::class.java)
    }

    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = remember(favoriteRepository) {
            FavoritesViewModelFactory(favoriteRepository)
        }
    )

    val favoritesState by favoritesViewModel.uiState.collectAsState()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsState()

    // Настройки фильтрации
    val settingsRepository: FilterSettingsRepository = remember {
        KoinJavaComponent.get(FilterSettingsRepository::class.java)
    }

    val filterSettings by settingsRepository.settings.collectAsState(
        initial = null
    )

    // Индикатор новых настроек фильтрации
    val badgeCache: FilterBadgeCache = remember {
        KoinJavaComponent.get(FilterBadgeCache::class.java)
    }

    val showFilterBadge by badgeCache.shouldShowBadge.collectAsState()

    LaunchedEffect(filterSettings) {
        filterSettings?.let { settings ->
            charactersViewModel.setFilterSettings(settings)
            badgeCache.update(settings)
        }
    }

    // ViewModel профиля
    val profileViewModel: ProfileViewModel = viewModel(
        factory = remember {
            ProfileViewModelFactory()
        }
    )

    val downloadResume = rememberResumeDownloadHandler()

    // Состояние диалога выбора источника фотографии
    var showAvatarDialog by remember {
        mutableStateOf(false)
    }

    // URI фотографии, которую нужно сохранить после съёмки
    var pendingCameraUri by remember {
        mutableStateOf<Uri?>(null)
    }

    // Выбор фотографии из галереи через системный Photo Picker.
    // На поддерживаемых версиях Android используется системный интерфейс.
    // На старых устройствах контракт может использовать совместимый системный
    // механизм выбора документов. Разрешение на чтение всей галереи не требуется.
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            // Сохраняем разрешение на чтение выбранного изображения,
            // чтобы приложение могло показывать его после перезапуска.
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Некоторые системные обработчики не предоставляют
                // постоянное разрешение. В таком случае используем
                // выданный системой временный доступ.
            }

            profileViewModel.onAvatarUriChange(uri.toString())
        }
    }

    // Съёмка фотографии через внешнее приложение камеры.
    // Отдельное разрешение CAMERA не требуется, поскольку съёмку
    // выполняет системное приложение камеры.
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val photoUri = pendingCameraUri

        if (success && photoUri != null) {
            profileViewModel.onAvatarUriChange(photoUri.toString())
        }

        pendingCameraUri = null
    }

    Scaffold(
        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = currentRoute == CHARACTERS_ROUTE,
                    onClick = {
                        navController.navigate(CHARACTERS_ROUTE) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Text("★")
                    },
                    label = {
                        Text("Персонажи")
                    }
                )

                NavigationBarItem(
                    selected = currentRoute == FAVORITES_ROUTE,
                    onClick = {
                        navController.navigate(FAVORITES_ROUTE) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Text("☆")
                    },
                    label = {
                        Text("Избранное")
                    }
                )

                NavigationBarItem(
                    selected = currentRoute == SETTINGS_ROUTE,
                    onClick = {
                        navController.navigate(SETTINGS_ROUTE) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (showFilterBadge) {
                                    Badge()
                                }
                            }
                        ) {
                            Text("⚙")
                        }
                    },
                    label = {
                        Text("Настройки")
                    }
                )

                NavigationBarItem(
                    selected = currentRoute == PROFILE_ROUTE ||
                            currentRoute == PROFILE_EDIT_ROUTE,
                    onClick = {
                        navController.navigate(PROFILE_ROUTE) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Text("👤")
                    },
                    label = {
                        Text("Профиль")
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = CHARACTERS_ROUTE,
            modifier = Modifier.padding(innerPadding)
        ) {

            // Список персонажей
            composable(CHARACTERS_ROUTE) {
                CharactersListScreen(
                    viewModel = charactersViewModel,
                    favoriteIds = favoriteIds,
                    onFavoriteClick = favoritesViewModel::toggleFavorite,
                    onCharacterClick = { characterId ->
                        navController.navigate("details/$characterId")
                    }
                )
            }

            // Избранное
            composable(FAVORITES_ROUTE) {
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    onCharacterClick = { characterId ->
                        navController.navigate("details/$characterId")
                    }
                )
            }

            // Настройки
            composable(SETTINGS_ROUTE) {
                FilterSettingsScreen(
                    onDone = {
                        navController.navigate(CHARACTERS_ROUTE) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Профиль
            composable(PROFILE_ROUTE) {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onEditClick = {
                        navController.navigate(PROFILE_EDIT_ROUTE)
                    },
                    onResumeClick = { url ->
                        downloadResume(url)
                    }
                )
            }

            // Редактирование профиля
            composable(PROFILE_EDIT_ROUTE) {
                ProfileEditScreen(
                    viewModel = profileViewModel,
                    onAvatarClick = {
                        showAvatarDialog = true
                    },
                    onDone = {
                        navController.popBackStack()
                    }
                )
            }

            // Детали персонажа
            composable(DETAILS_ROUTE) { entry ->

                val characterId = entry.arguments
                    ?.getString("characterId")
                    ?.toIntOrNull()

                val character: Character? =
                    charactersState.characters.firstOrNull {
                        it.id == characterId
                    } ?: favoritesState.characters.firstOrNull {
                        it.id == characterId
                    }

                if (character != null) {
                    CharacterDetailsScreen(
                        character = character,
                        isFavorite = character.id in favoriteIds,
                        onFavoriteClick = {
                            favoritesViewModel.toggleFavorite(character)
                        },
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                } else if (
                    charactersState.isLoading ||
                    favoritesState.isLoading
                ) {
                    Text("Загрузка информации о персонаже...")
                } else {
                    Text("Персонаж не найден")
                }
            }
        }
    }

    // Диалог выбора источника фотографии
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
                        // Разрешение READ_EXTERNAL_STORAGE / READ_MEDIA_IMAGES не требуется:
                        // ActivityResultContracts.PickVisualMedia использует системный Photo Picker.
                        // Если Photo Picker недоступен, AndroidX применяет ACTION_OPEN_DOCUMENT.
                        // Приложение получает доступ только к выбранному пользователем изображению,
                        // а не ко всей галерее.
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

                            // Разрешение CAMERA не запрашивается:
                            // ActivityResultContracts.TakePicture() запускает внешнее приложение камеры.
                            // Фотография сохраняется в файл приложения через FileProvider,
                            // а наше приложение получает URI результата.
                            pendingCameraUri = photoUri
                            cameraLauncher.launch(photoUri)

                        } catch (exception: Exception) {
                            pendingCameraUri = null
                        }
                    }
                ) {
                    Text("Камера")
                }
            }
        )
    }
}
