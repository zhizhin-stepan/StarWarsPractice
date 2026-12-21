package com.zhizhin.starwarspractice.di

import androidx.room.Room
import com.zhizhin.starwarspractice.data.FavoriteRepositoryImpl
import com.zhizhin.starwarspractice.data.local.FavoriteCharacterDao
import com.zhizhin.starwarspractice.data.local.FavoriteDatabase
import com.zhizhin.starwarspractice.data.local.FilterSettingsDataStore
import com.zhizhin.starwarspractice.domain.repository.FavoriteRepository
import com.zhizhin.starwarspractice.domain.repository.FilterSettingsRepository
import com.zhizhin.starwarspractice.presentation.settings.FilterBadgeCache
import com.zhizhin.starwarspractice.presentation.settings.FilterSettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import com.zhizhin.starwarspractice.data.local.ProfileDataStore
import com.zhizhin.starwarspractice.domain.repository.ProfileRepository
import com.zhizhin.starwarspractice.domain.usecase.GetProfileUseCase
import com.zhizhin.starwarspractice.domain.usecase.SaveProfileUseCase
import com.zhizhin.starwarspractice.presentation.profile.ProfileViewModel

val appModule = module {

    single<ProfileRepository> {
        ProfileDataStore(get())
    }

    single {
        GetProfileUseCase(get())
    }

    single {
        SaveProfileUseCase(get())
    }

    viewModel {
        ProfileViewModel(
            getProfileUseCase = get(),
            saveProfileUseCase = get()
        )
    }

    single<FilterSettingsRepository> {
        FilterSettingsDataStore(get())
    }

    single {
        Room.databaseBuilder(
            get(),
            FavoriteDatabase::class.java,
            "star_wars_favorites.db"
        ).build()
    }

    single<FavoriteCharacterDao> {
        get<FavoriteDatabase>().favoriteCharacterDao()
    }

    single<FavoriteRepository> {
        FavoriteRepositoryImpl(get())
    }

    single {
        FilterBadgeCache()
    }

    viewModel {
        FilterSettingsViewModel(
            repository = get(),
            badgeCache = get()
        )
    }
}