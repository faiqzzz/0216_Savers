package com.savers.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private const val SAVERS_DATASTORE_NAME = "savers_preferences"

/**
 * Instance Preferences DataStore tunggal untuk penyimpanan lokal ringan yang diperlukan.
 * Sesuai SRS, Room dan SQLite tidak digunakan.
 */
val Context.saversDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SAVERS_DATASTORE_NAME,
)
