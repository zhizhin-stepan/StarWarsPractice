package com.zhizhin.starwarspractice.data.local

import com.zhizhin.starwarspractice.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileLocalSource {
    val profile: Flow<UserProfile>

    suspend fun saveProfile(profile: UserProfile)
}