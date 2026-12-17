package com.example.lansiacare.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.lansiacare.data.model.Akun
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lansiacare_prefs")

data class UserSession(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: Int? = null,
    val namaLengkap: String? = null,
    val username: String? = null,
    val role: String? = null
) {
    val isLoggedIn: Boolean
        get() = !accessToken.isNullOrBlank() && !role.isNullOrBlank()

    val isPetugas: Boolean
        get() = role.equals("Petugas", ignoreCase = true)
}

class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = intPreferencesKey("user_id")
        private val NAMA_LENGKAP_KEY = stringPreferencesKey("nama_lengkap")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val ROLE_KEY = stringPreferencesKey("role")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[ACCESS_TOKEN_KEY],
            refreshToken = prefs[REFRESH_TOKEN_KEY],
            userId = prefs[USER_ID_KEY],
            namaLengkap = prefs[NAMA_LENGKAP_KEY],
            username = prefs[USERNAME_KEY],
            role = prefs[ROLE_KEY]
        )
    }

    suspend fun getAccessToken(): String? = context.dataStore.data.first()[ACCESS_TOKEN_KEY]

    suspend fun getRefreshToken(): String? = context.dataStore.data.first()[REFRESH_TOKEN_KEY]

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String?,
        akun: Akun
    ) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN_KEY] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[REFRESH_TOKEN_KEY] = refreshToken
            }
            prefs[USER_ID_KEY] = akun.idAkun
            prefs[NAMA_LENGKAP_KEY] = akun.namaLengkap
            prefs[USERNAME_KEY] = akun.username
            prefs[ROLE_KEY] = akun.role
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String?) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN_KEY] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[REFRESH_TOKEN_KEY] = refreshToken
            }
        }
    }

    suspend fun updateProfileInfo(akun: Akun) {
        context.dataStore.edit { prefs ->
            prefs[NAMA_LENGKAP_KEY] = akun.namaLengkap
            prefs[USERNAME_KEY] = akun.username
            prefs[ROLE_KEY] = akun.role
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
