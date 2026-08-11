package com.mandazo.kryptonx.data.dao

import androidx.room.*
import com.mandazo.kryptonx.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DevNoteDao {
    @Query("SELECT * FROM dev_notes ORDER BY favorite DESC, id DESC")
    fun getAll(): Flow<List<DevNote>>

    @Insert
    suspend fun insert(note: DevNote): Long

    @Update
    suspend fun update(note: DevNote)

    @Delete
    suspend fun delete(note: DevNote)
}

@Dao
interface MotoDao {
    @Query("SELECT * FROM moto_vehicle WHERE id = 1 LIMIT 1")
    fun getVehicle(): Flow<MotoVehicle?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVehicle(vehicle: MotoVehicle)

    @Query("SELECT * FROM moto_logs ORDER BY id DESC")
    fun getLogs(): Flow<List<MotoLog>>

    @Insert
    suspend fun insertLog(log: MotoLog): Long

    @Delete
    suspend fun deleteLog(log: MotoLog)
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY nom ASC")
    fun getClients(): Flow<List<Client>>

    @Insert
    suspend fun insertClient(client: Client): Long

    @Delete
    suspend fun deleteClient(client: Client)

    @Query("SELECT * FROM interventions WHERE clientId = :clientId ORDER BY id DESC")
    fun getInterventions(clientId: Long): Flow<List<Intervention>>

    @Query("SELECT * FROM interventions")
    fun getAllInterventions(): Flow<List<Intervention>>

    @Insert
    suspend fun insertIntervention(intervention: Intervention): Long

    @Delete
    suspend fun deleteIntervention(intervention: Intervention)
}

@Dao
interface VaultDao {
    @Query("SELECT * FROM vault_notes ORDER BY id DESC")
    fun getAll(): Flow<List<VaultNote>>

    @Insert
    suspend fun insert(note: VaultNote): Long

    @Update
    suspend fun update(note: VaultNote)

    @Delete
    suspend fun delete(note: VaultNote)
}
