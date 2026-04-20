package com.ims.data.models

data class Question(
    val id: String,
    val content: String,
    val maxMarks: Float,
    val expectedAnswer: String
)
