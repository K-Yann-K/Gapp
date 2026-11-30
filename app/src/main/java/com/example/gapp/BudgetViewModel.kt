package com.example.gapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VirementsRepository(application)

    val loyer = 1050
    val participants = listOf("Thomas", "Aliya")
    val part: Int get() = calculerPart(loyer, participants.size)

    val virements: StateFlow<List<Virement>> = repository.virements.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun messagesPour(liste: List<Virement>): List<String> =
        participants.map { prenom -> messageVersement(prenom, totalPour(prenom, liste), part) }

    fun ajouter(virement: Virement) {
        viewModelScope.launch {
            repository.enregistrer(virements.value + virement)
        }
    }

    fun supprimer(id: String) {
        viewModelScope.launch {
            repository.enregistrer(virements.value.filter { it.id != id })
        }
    }
}