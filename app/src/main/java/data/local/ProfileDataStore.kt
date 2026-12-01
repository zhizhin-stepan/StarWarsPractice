package com.zhizhin.starwarspractice.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zhizhin.starwarspractice.domain.model.UserProfile
import com.zhizhin.starwarspractice.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore by preferencesDataStore(
    name = "user_profile"
)

class ProfileDataStore(
    private val context: Context
) : ProfileRepository {

    private companion object {
        val FULL_NAME_KEY = stringPreferencesKey("full_name")
        val AVATAR_URI_KEY = stringPreferencesKey("avatar_uri")
        val RESUME_URL_KEY = stringPreferencesKey("resume_url")
    }

    override val profile: Flow<UserProfile> =
        context.profileDataStore.data.map { preferences ->
            UserProfile(
                fullName = preferences[FULL_NAME_KEY] ?: "",
                avatarUri = preferences[AVATAR_URI_KEY],
                resumeUrl = preferences[RESUME_URL_KEY] ?: ""
            )
        }

    override suspend fun saveProfile(profile: UserProfile) {
        context.profileDataStore.edit { preferences ->
            preferences[FULL_NAME_KEY] = profile.fullName
            preferences[RESUME_URL_KEY] = profile.resumeUrl

            if (profile.avatarUri != null) {
                preferences[AVATAR_URI_KEY] = profile.avatarUri
            } else {
                preferences.remove(AVATAR_URI_KEY)
            }
        }
    }
}