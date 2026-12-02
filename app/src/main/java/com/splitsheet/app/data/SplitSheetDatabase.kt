package com.splitsheet.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [LedgerEntity::class, MemberEntity::class, ExpenseEntity::class, SettlementEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class SplitSheetDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao
    abstract fun memberDao(): MemberDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun settlementDao(): SettlementDao

    companion object {
        @Volatile private var instance: SplitSheetDatabase? = null

        fun getInstance(context: Context): SplitSheetDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SplitSheetDatabase::class.java,
                    "splitsheet.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
