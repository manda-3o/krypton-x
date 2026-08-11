package com.mandazo.kryptonx.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dev_notes")
data class DevNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val code: String,
    val favorite: Boolean = false
)

@Entity(tableName = "moto_vehicle")
data class MotoVehicle(
    @PrimaryKey val id: Int = 1,
    val marque: String = "",
    val modele: String = "",
    val plaque: String = "",
    val km: Int = 0,
    val vidangeInterval: Int = 3000,
    val bougieInterval: Int = 8000,
    val pneuAvantInterval: Int = 15000,
    val pneuArriereInterval: Int = 12000
)

@Entity(tableName = "moto_logs")
data class MotoLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val date: String,
    val km: Int,
    val prix: Int,
    val garage: String,
    val notes: String
)

@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    val telephone: String
)

@Entity(tableName = "interventions")
data class Intervention(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val machine: String,
    val probleme: String,
    val diagnostic: String,
    val actions: String,
    val prix: Int,
    val date: String
)

@Entity(tableName = "vault_notes")
data class VaultNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val cipher: String
)
