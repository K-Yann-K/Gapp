package com.example.gapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "budget")

class VirementsRepository(private val context: Context) {

    private val CLE = stringPreferencesKey("virements")

    val virements: Flow<List<Virement>> = context.dataStore.data.map { prefs ->
        val texte = prefs[CLE]
        if (texte == null) {
            virementsDeDepart
        } else {
            Json.decodeFromString(texte)
        }
    }

    suspend fun enregistrer(liste: List<Virement>) {
        context.dataStore.edit { prefs ->
            prefs[CLE] = Json.encodeToString(liste)
        }
    }
}