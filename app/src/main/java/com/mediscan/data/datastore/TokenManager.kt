package com.mediscan.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mediscan.data.dto.UserDto
import com.mediscan.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = Constants.DATASTORE_PREFS_NAME)

class TokenManager(private val context: Context) {
    companion object {
        val TOKEN_KEY = stringPreferencesKey(Constants.KEY_AUTH_TOKEN)
        val USER_ID_KEY = stringPreferencesKey(Constants.KEY_USER_ID)
        val USER_NAME_KEY = stringPreferencesKey(Constants.KEY_USER_NAME)
        val USER_EMAIL_KEY = stringPreferencesKey(Constants.KEY_USER_EMAIL)
        val USER_ROLE_KEY = stringPreferencesKey(Constants.KEY_USER_ROLE)
    }

    val authToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    val currentUser: Flow<UserDto?> = context.dataStore.data.map { preferences ->
        val id = preferences[USER_ID_KEY]
        val name = preferences[USER_NAME_KEY]
        val email = preferences[USER_EMAIL_KEY]
        val role = preferences[USER_ROLE_KEY]
        if (id != null || email != null) {
            UserDto(id = id, name = name, email = email, role = role)
        } else {
            null
        }
    }

    suspend fun saveAuthData(token: String, user: UserDto?) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            user?.id?.let { preferences[USER_ID_KEY] = it }
            user?.name?.let { preferences[USER_NAME_KEY] = it }
            user?.email?.let { preferences[USER_EMAIL_KEY] = it }
            user?.role?.let { preferences[USER_ROLE_KEY] = it }
        }
    }

    suspend fun clearAuthData() {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(USER_NAME_KEY)
            preferences.remove(USER_EMAIL_KEY)
            preferences.remove(USER_ROLE_KEY)
        }
    }
}
