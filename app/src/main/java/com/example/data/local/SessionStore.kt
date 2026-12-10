package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "tradeledger_session")

class SessionStore(private val context: Context) {
    private val activeUidKey = stringPreferencesKey("active_uid")

    val activeUserIdFlow: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[activeUidKey]
    }

    suspend fun setActiveUserId(uid: String?) {
        context.sessionDataStore.edit { prefs ->
            if (uid.isNullOrBlank()) {
                prefs.remove(activeUidKey)
            } else {
                prefs[activeUidKey] = uid
            }
        }
    }
}
