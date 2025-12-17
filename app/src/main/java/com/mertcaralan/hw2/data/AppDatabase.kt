package com.mertcaralan.hw2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mertcaralan.hw2.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val databaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "task_db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            databaseScope.launch {
                                seedData(context.applicationContext)
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedData(context: Context) {
            val dao = INSTANCE?.taskDao() ?: return
            val now = System.currentTimeMillis()
            val sampleTasks = listOf(
                TaskEntity(
                    title = context.getString(R.string.sample_task_title1),
                    course = context.getString(R.string.sample_task_course1),
                    priority = 2,
                    isDone = false,
                    note = context.getString(R.string.sample_task_note1),
                    createdAt = now
                ),
                TaskEntity(
                    title = context.getString(R.string.sample_task_title2),
                    course = context.getString(R.string.sample_task_course2),
                    priority = 3,
                    isDone = false,
                    note = context.getString(R.string.sample_task_note2),
                    createdAt = now
                )
            )
            sampleTasks.forEach { dao.insert(it) }
        }
    }
}

