package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NicheEntity::class,
        BidOpportunityEntity::class,
        CalculatorEntity::class,
        ProposalEntity::class,
        SupplierEntity::class,
        HistoricBidEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LicitaDatabase : RoomDatabase() {
    abstract fun nicheDao(): NicheDao
    abstract fun bidOpportunityDao(): BidOpportunityDao
    abstract fun calculatorDao(): CalculatorDao
    abstract fun proposalDao(): ProposalDao
    abstract fun supplierDao(): SupplierDao
    abstract fun historicBidDao(): HistoricBidDao

    companion object {
        @Volatile
        private var INSTANCE: LicitaDatabase? = null

        fun getDatabase(context: Context): LicitaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LicitaDatabase::class.java,
                    "licita_ia_pro_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
