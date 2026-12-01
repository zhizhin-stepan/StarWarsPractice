package com.zhizhin.starwarspractice.domain.repository

import com.zhizhin.starwarspractice.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {

    val profile: Flow<UserProfile>

    suspend fun saveProfile(profile: UserProfile)
}
