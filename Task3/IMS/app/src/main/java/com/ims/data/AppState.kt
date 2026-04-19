package com.ims.data

import com.ims.data.models.Exam
import com.ims.data.models.ExamResult
import com.ims.data.models.Student
import com.ims.data.models.User
import com.ims.data.models.UserRole

object AppState {
    var currentUser: User? = null
    val examResults: MutableList<ExamResult> = MockData.examResults.toMutableList()
    val students: MutableList<Student> = MockData.students.toMutableList()
    val exams: MutableList<Exam> = MockData.exams.toMutableList()

    fun login(email: String, password: String): User? {
        val trimmedEmail = email.trim().lowercase()
        val trimmedPassword = password.trim()
        val user = MockData.users.find { 
            it.email.trim().lowercase() == trimmedEmail && 
            it.password.trim() == trimmedPassword 
        }
        currentUser = user
        return user
    }

    fun loginAsRole(role: UserRole): User {
        return MockData.users.firstOrNull { it.role == role }
            ?: MockData.users.first()
    }

    fun logout() { 
        currentUser = null 
    }

    fun saveMarks(examId: String, studentId: String, marks: Int) {
        val index = examResults.indexOfFirst { 
            it.examId == examId && it.studentId == studentId 
        }
        if (index >= 0) {
            examResults[index] = examResults[index].copy(marksObtained = marks)
        }
    }

    fun addStudent(student: Student) {
        students.add(student)
        // auto-add pending results for all existing exams of that batch
        exams.filter { it.batchId == student.batchId }.forEach { exam ->
            examResults.add(
                ExamResult(exam.id, student.id, student.name, null, exam.maxMarks)
            )
        }
    }

    fun addExam(exam: Exam) {
        exams.add(exam)
        // auto-add pending results for all students in that batch
        students.filter { it.batchId == exam.batchId }.forEach { student ->
            examResults.add(
                ExamResult(exam.id, student.id, student.name, null, exam.maxMarks)
            )
        }
    }

    fun generateStudentId(): String {
        val lastNum = students
            .mapNotNull { it.id.split("-").lastOrNull()?.toIntOrNull() }
            .maxOrNull() ?: 0
        return "IMS-2025-${(lastNum + 1).toString().padStart(3, '0')}"
    }
}
