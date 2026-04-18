package com.ims.data.repository

import com.ims.data.dao.ExamDao
import com.ims.data.dao.ExamResultDao
import com.ims.data.model.Exam
import com.ims.data.model.ExamResult
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing Exam and ExamResult data operations.
 */
class ExamRepository(
    private val examDao: ExamDao,
    private val examResultDao: ExamResultDao
) {
    fun getAllExams(): Flow<List<Exam>> = examDao.getAllExams()
    fun getExamById(id: String): Flow<Exam?> = examDao.getExamById(id)
    suspend fun insertExam(exam: Exam) = examDao.insertExam(exam)

    fun getResultsForExam(examId: String): Flow<List<ExamResult>> = examResultDao.getResultsForExam(examId)
    fun getResultsForStudent(studentId: String): Flow<List<ExamResult>> = examResultDao.getResultsForStudent(studentId)
    suspend fun insertExamResult(result: ExamResult) = examResultDao.insertExamResult(result)
    suspend fun insertExamResults(results: List<ExamResult>) = examResultDao.insertExamResults(results)
}
