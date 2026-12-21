package com.zhizhin.starwarspractice.presentation.characters

data class CharacterDetailsUiModel(
    val id: Int,
    val name: String,
    val heightText: String,
    val massText: String,
    val hairColorText: String,
    val skinColorText: String,
    val eyeColorText: String,
    val birthYearText: String,
    val genderText: String,
    val homeworldText: String
)