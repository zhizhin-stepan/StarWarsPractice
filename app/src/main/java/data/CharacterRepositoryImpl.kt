package com.zhizhin.starwarspractice.data

import com.zhizhin.starwarspractice.data.remote.CharacterApi
import com.zhizhin.starwarspractice.data.remote.toDomain
import com.zhizhin.starwarspractice.domain.model.Character
import com.zhizhin.starwarspractice.domain.repository.CharacterRepository

class CharacterRepositoryImpl(
    private val characterApi: CharacterApi
) : CharacterRepository {

    override suspend fun getCharacters(
        page: Int,
        search: String
    ): List<Character> {
        return characterApi.getCharacters(page, search).results.map { dto ->
            dto.toDomain()
        }
    }

    override suspend fun getCharacterById(id: Int): Character {
        return characterApi.getCharacterById(id).toDomain()
    }
}