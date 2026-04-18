package com.ims.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing the result of a specific student in a specific exam.
 */
@Entity(tableName = "exam_results")
data class ExamResult(
    @PrimaryKey val id: String,
    val examId: String,
    val studentId: String,
    val marksObtained: Float,
    val grade: String,
    val remarks: String
)
