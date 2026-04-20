package com.ims.data.models

data class Exam(
    val id: String,
    val name: String,
    val subjectId: String,
    val subjectName: String,
    val batchId: String,
    val batchName: String,
    val date: String,
    val maxMarks: Int,
    val type: String,
    val startTime: String = "",
    val endTime: String = "",
    val applicableGroup: String = "All Students"
)
