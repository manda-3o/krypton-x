package com.mandazo.kryptonx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mandazo.kryptonx.data.AppDatabase
import com.mandazo.kryptonx.data.entities.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)

    val devNotes = db.devNoteDao().getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val vehicle = db.motoDao().getVehicle()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val motoLogs = db.motoDao().getLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val clients = db.clientDao().getClients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allInterventions = db.clientDao().getAllInterventions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val vaultNotes = db.vaultDao().getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addDevNote(title: String, category: String, code: String) = viewModelScope.launch {
        db.devNoteDao().insert(DevNote(title = title, category = category, code = code))
    }
    fun updateDevNote(note: DevNote) = viewModelScope.launch { db.devNoteDao().update(note) }
    fun deleteDevNote(note: DevNote) = viewModelScope.launch { db.devNoteDao().delete(note) }

    fun saveVehicle(vehicle: MotoVehicle) = viewModelScope.launch { db.motoDao().upsertVehicle(vehicle) }
    fun addMotoLog(log: MotoLog) = viewModelScope.launch {
        db.motoDao().insertLog(log)
        val current = vehicle.value ?: MotoVehicle()
        if (log.km > current.km) db.motoDao().upsertVehicle(current.copy(km = log.km))
    }
    fun deleteMotoLog(log: MotoLog) = viewModelScope.launch { db.motoDao().deleteLog(log) }

    fun addClient(nom: String, tel: String) = viewModelScope.launch {
        db.clientDao().insertClient(Client(nom = nom, telephone = tel))
    }
    fun deleteClient(client: Client) = viewModelScope.launch { db.clientDao().deleteClient(client) }
    fun interventionsFor(clientId: Long) = db.clientDao().getInterventions(clientId)
    fun addIntervention(i: Intervention) = viewModelScope.launch { db.clientDao().insertIntervention(i) }
    fun deleteIntervention(i: Intervention) = viewModelScope.launch { db.clientDao().deleteIntervention(i) }

    fun addVaultNote(note: VaultNote) = viewModelScope.launch { db.vaultDao().insert(note) }
    fun updateVaultNote(note: VaultNote) = viewModelScope.launch { db.vaultDao().update(note) }
    fun deleteVaultNote(note: VaultNote) = viewModelScope.launch { db.vaultDao().delete(note) }
}
