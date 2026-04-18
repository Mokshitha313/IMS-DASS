package com.ims.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ims.data.model.Exam
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Exam entity.
 */
@Dao
interface ExamDao {
    @Query("SELECT * FROM exams")
    fun getAllExams(): Flow<List<Exam>>

    @Query("SELECT * FROM exams WHERE id = :id")
    fun getExamById(id: String): Flow<Exam?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: Exam)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(exams: List<Exam>)
}
