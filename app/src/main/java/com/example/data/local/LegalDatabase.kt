package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LegalReportEntity::class,
        ReportVersionEntity::class,
        ReportPromptEntity::class,
        ReminderEntity::class,
        FavoriteTemplateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LegalDatabase : RoomDatabase() {
    abstract fun legalDao(): LegalDao

    companion object {
        @Volatile
        private var INSTANCE: LegalDatabase? = null

        fun getInstance(context: Context): LegalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LegalDatabase::class.java,
                    "legal_assistant_wahyu.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
