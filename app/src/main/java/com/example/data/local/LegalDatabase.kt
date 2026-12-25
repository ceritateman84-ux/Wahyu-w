package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LegalReportEntity::class,
        ReportVersionEntity::class,
        ReportPromptEntity::class,
        ReminderEntity::class,
        FavoriteTemplateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LegalDatabase : RoomDatabase() {
    abstract fun legalDao(): LegalDao

    companion object {
        @Volatile
        private var INSTANCE: LegalDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE legal_reports ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE legal_reports SET sync_id = 'local_r_' || id WHERE sync_id = ''")

                db.execSQL("ALTER TABLE report_versions ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE report_versions SET sync_id = 'local_v_' || id WHERE sync_id = ''")
                db.execSQL("ALTER TABLE report_versions ADD COLUMN report_sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE report_versions SET report_sync_id = 'local_r_' || report_id WHERE report_sync_id = ''")

                db.execSQL("ALTER TABLE report_prompts ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE report_prompts SET sync_id = 'local_p_' || id WHERE sync_id = ''")

                db.execSQL("ALTER TABLE reminders ADD COLUMN sync_id TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE reminders SET sync_id = 'local_m_' || id WHERE sync_id = ''")
            }
        }

        fun getInstance(context: Context): LegalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LegalDatabase::class.java,
                    "legal_assistant_wahyu.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
