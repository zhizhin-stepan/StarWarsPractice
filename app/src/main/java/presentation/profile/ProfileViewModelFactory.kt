
package com.zhizhin.starwarspractice.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.zhizhin.starwarspractice.domain.usecase.GetProfileUseCase
import com.zhizhin.starwarspractice.domain.usecase.SaveProfileUseCase
import org.koin.java.KoinJavaComponent

class ProfileViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {

            val getProfileUseCase: GetProfileUseCase =
                KoinJavaComponent.get(GetProfileUseCase::class.java)

            val saveProfileUseCase: SaveProfileUseCase =
                KoinJavaComponent.get(SaveProfileUseCase::class.java)

            return ProfileViewModel(
                getProfileUseCase = getProfileUseCase,
                saveProfileUseCase = saveProfileUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
