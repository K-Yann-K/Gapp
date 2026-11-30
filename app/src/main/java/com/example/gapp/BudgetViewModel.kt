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

    val loyer: StateFlow<Int> = repository.loyer.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0,
    )

    val participants: StateFlow<List<String>> = repository.participants.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val virements: StateFlow<List<Virement>> = repository.virements.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun messagesPour(liste: List<Virement>, participants: List<String>, loyer: Int): List<String> {
        val part = calculerPart(loyer, participants.size)
        return participants.map { prenom -> messageVersement(prenom, totalPour(prenom, liste), part) }
    }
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

    fun changerLoyer(montant: Int) {
        if (montant <= 0) return
        viewModelScope.launch {
            repository.enregistrerLoyer(montant)
        }
    }

    fun ajouterParticipant(prenom: String) {
        val nom = prenom.trim()
        if (nom.isBlank() || nom in participants.value) return
        viewModelScope.launch {
            repository.enregistrerParticipants(participants.value + nom)
        }
    }

    fun supprimerParticipant(prenom: String) {
        viewModelScope.launch {
            repository.enregistrerParticipants(participants.value.filter { it != prenom })
        }
     
    }
}