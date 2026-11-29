package com.example.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hubDataStore: DataStore<Preferences> by preferencesDataStore(name = "my_hub_prefs")

class HubPreferencesRepository(private val context: Context) {

    private object Keys {
        val START_ON_CASHBACK = booleanPreferencesKey("start_on_cashback")
        val DEFAULT_CASHBACK_VIEW = stringPreferencesKey("default_cashback_view")
    }

    val startOnCashback: Flow<Boolean> = context.hubDataStore.data.map { prefs ->
        prefs[Keys.START_ON_CASHBACK] ?: true
    }

    val defaultViewModeName: Flow<String> = context.hubDataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_CASHBACK_VIEW] ?: "BY_CATEGORY"
    }

    suspend fun setStartOnCashback(enabled: Boolean) {
        context.hubDataStore.edit { prefs ->
            prefs[Keys.START_ON_CASHBACK] = enabled
        }
    }

    suspend fun setDefaultViewMode(modeName: String) {
        context.hubDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_CASHBACK_VIEW] = modeName
        }
    }
}
