package com.ims.data.models

data class Exam(
    val id: String,
    val name: String,
    val subjectId: String,
    val subjectName: String,
    val batchId: String,
    val batchName: String,
    val date: String,          // "10 May 2025"
    val maxMarks: Int,
    val type: String           // "Mid Semester", "Unit Test", "Final Exam"
)
