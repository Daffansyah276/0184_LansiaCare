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
)