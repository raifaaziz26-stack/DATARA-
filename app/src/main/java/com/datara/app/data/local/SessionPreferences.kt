package com.datara.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataraSessionDataStore by preferencesDataStore(name = "datara_session")

/**
 * Preferensi non-sensitif untuk mode demonstrasi.
 * Hanya menyimpan ID pengguna simulasi yang sedang masuk, tidak pernah menyimpan kata sandi atau token.
 */
class SessionPreferences(private val context: Context) {

    private val userIdKey = stringPreferencesKey("demo_user_id")

    val currentUserId: Flow<String?> = context.dataraSessionDataStore.data
        .catch { throwable ->
            if (throwable is IOException) {
                emit(emptyPreferences())
            } else {
                throw throwable
            }
        }
        .map { preferences -> preferences[userIdKey] }

    suspend fun setLoggedIn(userId: String?) {
        context.dataraSessionDataStore.edit { preferences ->
            if (userId == null) {
                preferences.remove(userIdKey)
            } else {
                preferences[userIdKey] = userId
            }
        }
    }
}
