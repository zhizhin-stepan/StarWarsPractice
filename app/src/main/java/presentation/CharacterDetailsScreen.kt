
package com.zhizhin.starwarspractice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zhizhin.starwarspractice.presentation.characters.CharacterDetailsViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CharacterDetailsScreen(
    characterId: Int,
    onBackClick: () -> Unit
) {
    val viewModel: CharacterDetailsViewModel = koinViewModel(
        parameters = { parametersOf(characterId) }
    )

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when {
            state.isLoading -> {
                CircularProgressIndicator()
            }

            state.error != null -> {
                Text(
                    text = state.error!!,
                    color = MaterialTheme.colorScheme.error
                )

                Button(onClick = viewModel::retry) {
                    Text("Повторить")
                }
            }

            state.character != null -> {
                val character = state.character!!

                Text(
                    text = character.name,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text("ID: ${character.id}")
                Text(character.heightText)
                Text(character.massText)
                Text(character.hairColorText)
                Text(character.skinColorText)
                Text(character.eyeColorText)
                Text(character.birthYearText)
                Text(character.genderText)
                Text(character.homeworldText)

                OutlinedButton(
                    onClick = viewModel::toggleFavorite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (state.isFavorite) {
                            "★ Удалить из избранного"
                        } else {
                            "☆ Добавить в избранное"
                        }
                    )
                }
            }
        }

        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад")
        }
    }
}
