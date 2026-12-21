
package com.zhizhin.starwarspractice.domain.usecase

import com.zhizhin.starwarspractice.domain.model.UserProfile
import com.zhizhin.starwarspractice.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow

class GetProfileUseCase(
    private val repository: ProfileRepository
) {

    operator fun invoke(): Flow<UserProfile> {
        return repository.profile
    }
}
