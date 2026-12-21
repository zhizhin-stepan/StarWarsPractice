
package navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zhizhin.starwarspractice.presentation.CharacterDetailsScreen
import com.zhizhin.starwarspractice.presentation.CharactersListScreen
import com.zhizhin.starwarspractice.presentation.favorites.FavoritesScreen
import com.zhizhin.starwarspractice.presentation.profile.ProfileEditScreen
import com.zhizhin.starwarspractice.presentation.profile.ProfileScreen
import com.zhizhin.starwarspractice.presentation.settings.FilterBadgeCache
import com.zhizhin.starwarspractice.presentation.settings.FilterSettingsScreen
import org.koin.compose.koinInject

private const val CHARACTERS_ROUTE = "characters"
private const val FAVORITES_ROUTE = "favorites"
private const val SETTINGS_ROUTE = "settings"
private const val PROFILE_ROUTE = "profile"
private const val PROFILE_EDIT_ROUTE = "profile_edit"
private const val DETAILS_ROUTE = "details/{characterId}"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route


    // Индикатор активных фильтров.
    val badgeCache: FilterBadgeCache = koinInject()

    val showFilterBadge by badgeCache.shouldShowBadge.collectAsState()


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

            // Список персонажей.
            composable(CHARACTERS_ROUTE) {
                CharactersListScreen(
                    onCharacterClick = { characterId ->
                        navController.navigate("details/$characterId")
                    }
                )
            }

            // Избранное.
            composable(FAVORITES_ROUTE) {
                FavoritesScreen(
                    onCharacterClick = { characterId ->
                        navController.navigate("details/$characterId")
                    }
                )
            }

            // Настройки фильтрации.
            composable(SETTINGS_ROUTE) {
                FilterSettingsScreen(
                    onDone = {
                        navController.navigate(CHARACTERS_ROUTE) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Профиль.
            composable(PROFILE_ROUTE) {
                ProfileScreen(
                    onEditClick = {
                        navController.navigate(PROFILE_EDIT_ROUTE)
                    }
                )
            }

            // Редактирование профиля.
            composable(PROFILE_EDIT_ROUTE) {
                ProfileEditScreen(
                    onDone = {
                        navController.popBackStack()
                    }
                )
            }

            // Детали персонажа.
            composable(DETAILS_ROUTE) { entry ->

                val characterId = entry.arguments
                    ?.getString("characterId")
                    ?.toIntOrNull()

                if (characterId != null) {
                    CharacterDetailsScreen(
                        characterId = characterId,
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                } else {
                    Text("Некорректный идентификатор персонажа")
                }
            }
        }
    }
}
