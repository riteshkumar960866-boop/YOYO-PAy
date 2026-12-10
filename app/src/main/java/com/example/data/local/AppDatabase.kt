package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppSettingsEntity::class,
        UserEntity::class,
        BuyOrderPoolEntity::class,
        TransactionEntity::class,
        TeamCommissionEntity::class,
        BankAccountEntity::class,
        SupportTicketEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
    abstract fun userDao(): UserDao
    abstract fun buyOrderPoolDao(): BuyOrderPoolDao
    abstract fun transactionDao(): TransactionDao
    abstract fun teamCommissionDao(): TeamCommissionDao
    abstract fun bankAccountDao(): BankAccountDao
    abstract fun supportTicketDao(): SupportTicketDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tradeledger_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
