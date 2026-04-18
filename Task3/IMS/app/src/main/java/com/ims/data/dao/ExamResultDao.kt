package com.ims.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ims.data.model.ExamResult
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for ExamResult entity.
 */
@Dao
interface ExamResultDao {
    @Query("SELECT * FROM exam_results WHERE examId = :examId")
    fun getResultsForExam(examId: String): Flow<List<ExamResult>>

    @Query("SELECT * FROM exam_results WHERE studentId = :studentId")
    fun getResultsForStudent(studentId: String): Flow<List<ExamResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamResult(examResult: ExamResult)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamResults(examResults: List<ExamResult>)
}
