package com.ims.data.repository

import com.ims.data.dao.StudentDao
import com.ims.data.model.Student
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing Student data operations.
 */
class StudentRepository(private val studentDao: StudentDao) {
    fun getAllStudents(): Flow<List<Student>> = studentDao.getAllStudents()
    fun getStudentsByBatch(batch: String): Flow<List<Student>> = studentDao.getStudentsByBatch(batch)
    fun getStudentById(id: String): Flow<Student?> = studentDao.getStudentById(id)
    suspend fun insertStudent(student: Student) = studentDao.insertStudent(student)
}
