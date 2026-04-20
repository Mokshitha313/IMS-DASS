package com.ims.data

import android.util.Log
import com.ims.data.models.*

object AppState {
    var currentUser: User? = null

    val examResults: MutableList<ExamResult> by lazy {
        MockData.examResults.toMutableList()
    }
    val students: MutableList<Student> by lazy {
        MockData.students.toMutableList()
    }
    val exams: MutableList<Exam> by lazy {
        MockData.exams.toMutableList()
    }
    val admissionForms: MutableList<AdmissionForm> by lazy {
        MockData.admissionForms.toMutableList()
    }
    val admissionApplications: MutableList<AdmissionApplication> by lazy {
        mutableListOf()
    }

    // Simple in-app notifications/messages keyed by studentId or applicantEmail.
    // This keeps UX consistent without adding push/email infra.
    val inboxByStudentId: MutableMap<String, MutableList<String>> by lazy {
        mutableMapOf()
    }
    val inboxByEmail: MutableMap<String, MutableList<String>> by lazy {
        mutableMapOf()
    }
    val examQuestions: MutableMap<String, MutableList<Question>> =
        mutableMapOf()

    fun login(email: String, password: String): User? {
        return try {
            val trimmed = email.trim().lowercase()
            val pass = password.trim()
            val user = MockData.users.find {
                it.email.trim().lowercase() == trimmed &&
                it.password.trim() == pass
            }
            currentUser = user
            user
        } catch (e: Exception) {
            Log.e("IMS_LOGIN", "Login error: ${e.message}", e)
            null
        }
    }

    fun loginAsRole(role: UserRole): User {
        return try {
            val user = MockData.users.first { it.role == role }
            currentUser = user
            user
        } catch (e: Exception) {
            MockData.users.first().also { currentUser = it }
        }
    }

    fun logout() { currentUser = null }

    fun currentRole(): UserRole? = currentUser?.role

    /**
     * Best-effort mapping from logged-in STUDENT user to a Student record.
     * In this mock app, we match by email (case-insensitive).
     */
    fun currentStudent(): Student? {
        val user = currentUser ?: return null
        if (user.role != UserRole.STUDENT) return null
        val email = user.email.trim().lowercase()
        val byEmail = students.firstOrNull { it.email.trim().lowercase() == email }
        if (byEmail != null) return byEmail

        // Fallbacks for demo data where user email may not match student email
        val userName = user.name.trim().lowercase()
        return students.firstOrNull { it.name.trim().lowercase() == userName }
            ?: students.firstOrNull { it.name.trim().lowercase().contains(userName) }
    }

    fun saveMarks(examId: String, studentId: String, marks: Int) {
        if (currentRole() != UserRole.TEACHER) return
        val index = examResults.indexOfFirst {
            it.examId == examId && it.studentId == studentId
        }
        if (index >= 0) {
            examResults[index] = examResults[index].copy(marksObtained = marks)
        }
    }

    fun postMessageToStudent(studentId: String, message: String) {
        if (message.isBlank()) return
        inboxByStudentId.getOrPut(studentId) { mutableListOf() }.add(message.trim())
    }

    fun postMessageToEmail(email: String, message: String) {
        if (message.isBlank()) return
        val key = email.trim().lowercase()
        if (key.isBlank()) return
        inboxByEmail.getOrPut(key) { mutableListOf() }.add(message.trim())
    }

    fun consumeMessagesForCurrentStudent(): List<String> {
        val student = currentStudent() ?: return emptyList()
        val list = inboxByStudentId[student.id] ?: mutableListOf()
        if (list.isEmpty()) return emptyList()
        inboxByStudentId[student.id] = mutableListOf()
        return list.toList()
    }

    // Generate roll number based on branch
    fun generateStudentId(batchId: String): String {
        val prefix = when (batchId) {
            "CSE", "CSD" -> "2024101"
            "ECE", "ECD" -> "2024102"
            "CHD"        -> "2024103"
            "CND"        -> "2024104"
            "CLD"        -> "2024105"
            "CGD"        -> "2024106"
            else         -> "2024101"
        }
        val existing = students
            .filter { it.id.startsWith(prefix) }
            .mapNotNull { it.id.removePrefix(prefix).toIntOrNull() }
            .maxOrNull() ?: 0
        return "$prefix${(existing + 1).toString().padStart(3, '0')}"
    }

    fun addStudent(student: Student) {
        students.add(student)
        exams.filter { it.batchId == student.batchId }.forEach { exam ->
            examResults.add(
                ExamResult(exam.id, student.id, student.name, null, exam.maxMarks)
            )
        }
    }

    fun addExam(exam: Exam) {
        exams.add(exam)
        students.filter { it.batchId == exam.batchId }.forEach { student ->
            examResults.add(
                ExamResult(exam.id, student.id, student.name, null, exam.maxMarks)
            )
        }
    }

    // Returns list of conflicting exam names for a given batch+date+startTime+endTime
    fun checkTimeConflict(
        batchId: String,
        date: String,
        startTime: String,
        endTime: String,
        excludeExamId: String = ""
    ): List<String> {
        fun timeToMinutes(t: String): Int {
            return try {
                val clean = t.trim().uppercase()
                val isPM = clean.endsWith("PM")
                val isAM = clean.endsWith("AM")
                val timePart = clean.removeSuffix("PM").removeSuffix("AM").trim()
                val parts = timePart.split(":")
                var hours = parts[0].trim().toInt()
                val minutes = if (parts.size > 1) parts[1].trim().toInt() else 0
                if (isPM && hours != 12) hours += 12
                if (isAM && hours == 12) hours = 0
                hours * 60 + minutes
            } catch (e: Exception) { -1 }
        }

        val newStart = timeToMinutes(startTime)
        val newEnd = timeToMinutes(endTime)
        if (newStart < 0 || newEnd < 0 || newStart >= newEnd) return emptyList()

        return exams.filter { exam ->
            exam.id != excludeExamId &&
            exam.batchId == batchId &&
            exam.date.trim().equals(date.trim(), ignoreCase = true) &&
            run {
                val eStart = timeToMinutes(exam.startTime)
                val eEnd = timeToMinutes(exam.endTime)
                eStart >= 0 && eEnd >= 0 &&
                newStart < eEnd && newEnd > eStart
            }
        }.map { it.name }
    }

    fun getExamStatus(examId: String): String {
        val results = examResults.filter { it.examId == examId }
        return when {
            results.isEmpty() -> "Upcoming"
            results.all { it.marksObtained != null } -> "Completed"
            results.any { it.marksObtained != null } -> "Ongoing"
            else -> "Upcoming"
        }
    }
}
