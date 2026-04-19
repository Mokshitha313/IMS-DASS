package com.ims.data.models

data class ExamResult(
    val examId: String,
    val studentId: String,
    val studentName: String,
    val marksObtained: Int?,   // null means not yet entered
    val maxMarks: Int
)
