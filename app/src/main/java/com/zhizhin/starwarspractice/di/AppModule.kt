package com.zhizhin.starwarspractice.di

import androidx.room.Room
import com.zhizhin.starwarspractice.data.CharacterRepositoryImpl
import com.zhizhin.starwarspractice.data.FavoriteRepositoryImpl
import com.zhizhin.starwarspractice.data.ProfileRepositoryImpl
import com.zhizhin.starwarspractice.data.download.ResumeDownloader
import com.zhizhin.starwarspractice.data.local.FavoriteCharacterDao
import com.zhizhin.starwarspractice.data.local.FavoriteDatabase
import com.zhizhin.starwarspractice.data.local.FilterSettingsDataStore
import com.zhizhin.starwarspractice.data.local.ProfileDataStore
import com.zhizhin.starwarspractice.data.local.ProfileLocalSource
import com.zhizhin.starwarspractice.data.remote.CharacterApi
import com.zhizhin.starwarspractice.domain.repository.CharacterRepository
import com.zhizhin.starwarspractice.domain.repository.FavoriteRepository
import com.zhizhin.starwarspractice.domain.repository.FilterSettingsRepository
import com.zhizhin.starwarspractice.domain.repository.ProfileRepository
import com.zhizhin.starwarspractice.domain.usecase.GetCharacterByIdUseCase
import com.zhizhin.starwarspractice.domain.usecase.GetCharactersUseCase
import com.zhizhin.starwarspractice.domain.usecase.GetProfileUseCase
import com.zhizhin.starwarspractice.domain.usecase.SaveProfileUseCase
import com.zhizhin.starwarspractice.presentation.characters.CharacterDetailsViewModel
import com.zhizhin.starwarspractice.presentation.characters.CharactersViewModel
import com.zhizhin.starwarspractice.presentation.favorites.FavoritesViewModel
import com.zhizhin.starwarspractice.presentation.profile.ProfileEditViewModel
import com.zhizhin.starwarspractice.presentation.profile.ProfileViewModel
import com.zhizhin.starwarspractice.presentation.settings.FilterBadgeCache
import com.zhizhin.starwarspractice.presentation.settings.FilterSettingsViewModel
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {

    // Retrofit и API

    single {
        Retrofit.Builder()
            .baseUrl("https://swapi.py4e.com/api/")
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<CharacterApi> {
        get<Retrofit>().create(CharacterApi::class.java)
    }


    // Репозиторий персонажей

    single<CharacterRepository> {
        CharacterRepositoryImpl(get())
    }

    factory {
        GetCharactersUseCase(get())
    }

    factory {
        GetCharacterByIdUseCase(get())
    }


    // Репозитории и ViewModel персонажей

    viewModel {
        CharactersViewModel(
            getCharactersUseCase = get(),
            favoriteRepository = get(),
            filterSettingsRepository = get(),
            badgeCache = get()
        )
    }

    viewModel { parameters ->
        CharacterDetailsViewModel(
            characterId = parameters.get(),
            getCharacterByIdUseCase = get(),
            favoriteRepository = get()
        )
    }


    // Локальное хранение профиля

    single<ProfileLocalSource> {
        ProfileDataStore(androidContext())
    }

    single<ProfileRepository> {
        ProfileRepositoryImpl(get())
    }

    factory {
        GetProfileUseCase(get())
    }

    factory {
        SaveProfileUseCase(get())
    }


    // Загрузка резюме

    single {
        ResumeDownloader(androidContext())
    }


    // ViewModel профиля

    viewModel {
        ProfileViewModel(
            getProfileUseCase = get(),
            resumeDownloader = get()
        )
    }

    viewModel {
        ProfileEditViewModel(
            getProfileUseCase = get(),
            saveProfileUseCase = get()
        )
    }


    // Настройки фильтрации

    single<FilterSettingsRepository> {
        FilterSettingsDataStore(androidContext())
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


    // База данных избранного

    single {
        Room.databaseBuilder(
            androidContext(),
            FavoriteDatabase::class.java,
            "star_wars_favorites.db"
        ).build()
    }

    single<FavoriteCharacterDao> {
        get<FavoriteDatabase>().favoriteCharacterDao()
    }


    // Репозиторий и ViewModel избранного

    single<FavoriteRepository> {
        FavoriteRepositoryImpl(get())
    }

    viewModel {
        FavoritesViewModel(
            repository = get()
        )
    }
}