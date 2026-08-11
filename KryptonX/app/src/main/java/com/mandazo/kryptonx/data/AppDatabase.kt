package com.mandazo.kryptonx.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mandazo.kryptonx.data.dao.*
import com.mandazo.kryptonx.data.entities.*

@Database(
    entities = [DevNote::class, MotoVehicle::class, MotoLog::class, Client::class, Intervention::class, VaultNote::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun devNoteDao(): DevNoteDao
    abstract fun motoDao(): MotoDao
    abstract fun clientDao(): ClientDao
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kryptonx.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
