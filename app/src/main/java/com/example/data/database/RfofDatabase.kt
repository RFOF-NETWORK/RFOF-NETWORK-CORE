package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.RfofDao
import com.example.data.entity.AccountEntity
import com.example.data.entity.MarketplaceListingEntity
import com.example.data.entity.NecCertificateEntity
import com.example.data.entity.NetworkStateEntity
import com.example.data.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        NetworkStateEntity::class,
        NecCertificateEntity::class,
        MarketplaceListingEntity::class,
        TransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RfofDatabase : RoomDatabase() {
    abstract fun rfofDao(): RfofDao

    companion object {
        @Volatile
        private var INSTANCE: RfofDatabase? = null

        fun getDatabase(context: Context): RfofDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RfofDatabase::class.java,
                    "rfof_network.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
