package com.ims.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Enum representing the type of evaluation for an exam.
 */
enum class ExamType { GRADE, MARKS, CUSTOM }

/**
 * Entity representing an Exam in the system.
 */
@Entity(tableName = "exams")
data class Exam(
    @PrimaryKey val id: String,
    val name: String,
    val subject: String,
    val batch: String,
    val date: String,
    val maxMarks: Int,
    val examType: ExamType
)
