
package com.zhizhin.starwarspractice.domain.usecase

import com.zhizhin.starwarspractice.domain.model.UserProfile
import com.zhizhin.starwarspractice.domain.repository.ProfileRepository

class SaveProfileUseCase(
    private val repository: ProfileRepository
) {

    suspend operator fun invoke(profile: UserProfile) {
        repository.saveProfile(profile)
    }
}
