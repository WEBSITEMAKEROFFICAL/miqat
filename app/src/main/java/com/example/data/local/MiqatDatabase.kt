package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PrayerDayEntity::class,
        PrayerLogEntity::class,
        GuardedAppEntity::class,
        QuizQuestionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MiqatDatabase : RoomDatabase() {
    abstract fun dao(): MiqatDao

    companion object {
        @Volatile
        private var INSTANCE: MiqatDatabase? = null

        fun getInstance(context: Context): MiqatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): MiqatDatabase {
            lateinit var db: MiqatDatabase
            db = Room.databaseBuilder(
                context,
                MiqatDatabase::class.java,
                "miqat_database.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(sqlDb: SupportSQLiteDatabase) {
                        super.onCreate(sqlDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            db.dao().insertQuestions(SeedQuizQuestions.all)
                        }
                    }
                })
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
            return db
        }
    }
}
