package com.example.gapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "budget")

class VirementsRepository(private val context: Context) {

    private val CLE = stringPreferencesKey("virements")
    private val CLE_LOYER = intPreferencesKey("loyer")
    private val CLE_PARTICIPANTS = stringPreferencesKey("participants")

    val loyer: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[CLE_LOYER] ?: 1050
    }

    val participants: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val texte = prefs[CLE_PARTICIPANTS]
        if (texte == null) {
            listOf("Thomas", "Aliya")
        } else {
            Json.decodeFromString(texte)
        }
    }

    suspend fun enregistrerLoyer(montant: Int) {
        context.dataStore.edit { prefs ->
            prefs[CLE_LOYER] = montant
        }
    }

    suspend fun enregistrerParticipants(liste: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[CLE_PARTICIPANTS] = Json.encodeToString(liste)
        }
    }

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