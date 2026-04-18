package com.ims.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ims.data.dao.ExamDao
import com.ims.data.dao.ExamResultDao
import com.ims.data.dao.StudentDao
import com.ims.data.dao.UserDao
import com.ims.data.model.Batch
import com.ims.data.model.Exam
import com.ims.data.model.ExamResult
import com.ims.data.model.Student
import com.ims.data.model.User
import com.ims.util.SeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Main Room database for the application.
 */
@Database(
    entities = [User::class, Student::class, Batch::class, Exam::class, ExamResult::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun studentDao(): StudentDao
    abstract fun examDao(): ExamDao
    abstract fun examResultDao(): ExamResultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ims_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    database.userDao().insertUsers(SeedData.users)
                    database.studentDao().insertStudents(SeedData.students)
                    database.examDao().insertExams(SeedData.exams)
                    database.examResultDao().insertExamResults(SeedData.examResults)
                }
            }
        }
    }
}
