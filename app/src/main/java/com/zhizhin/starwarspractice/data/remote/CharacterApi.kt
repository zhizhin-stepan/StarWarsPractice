package com.zhizhin.starwarspractice.data.remote

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Path

interface CharacterApi {

    @GET("people/")
    suspend fun getCharacters(
        @Query("page") page: Int = 1,
        @Query("search") search: String = ""
    ): CharactersResponseDto

    @GET("people/{id}/")
    suspend fun getCharacterById(
        @Path("id") id: Int
    ): CharacterDto
}