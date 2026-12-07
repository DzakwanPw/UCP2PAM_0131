package com.example.ucp2pam.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

/** Menyimpan token JWT dan username di DataStore. */
class TokenManager(private val context: Context) {

    private val tokenKey = stringPreferencesKey("token")
    private val usernameKey = stringPreferencesKey("username")

    val token: Flow<String?> = context.sessionDataStore.data.map { it[tokenKey] }
    val username: Flow<String?> = context.sessionDataStore.data.map { it[usernameKey] }

    suspend fun getToken(): String? = token.first()

    suspend fun saveSession(token: String, username: String) {
        context.sessionDataStore.edit {
            it[tokenKey] = token
            it[usernameKey] = username
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}