package com.zhizhin.starwarspractice.data

import com.zhizhin.starwarspractice.data.local.ProfileLocalSource
import com.zhizhin.starwarspractice.domain.model.UserProfile
import com.zhizhin.starwarspractice.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow

class ProfileRepositoryImpl(
    private val localSource: ProfileLocalSource
) : ProfileRepository {

    override val profile: Flow<UserProfile> =
        localSource.profile

    override suspend fun saveProfile(profile: UserProfile) {
        localSource.saveProfile(profile)
    }
}