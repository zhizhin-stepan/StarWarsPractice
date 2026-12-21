package com.zhizhin.starwarspractice.data.remote

import com.zhizhin.starwarspractice.domain.model.Character

fun CharacterDto.toDomain(): Character {
    val characterId = url
        .trimEnd('/')
        .substringAfterLast('/')
        .toInt()

    return Character(
        id = characterId,
        name = name,
        height = height,
        mass = mass,
        hairColor = hairColor,
        skinColor = skinColor,
        eyeColor = eyeColor,
        birthYear = birthYear,
        gender = gender,
        homeworld = homeworld
    )
}