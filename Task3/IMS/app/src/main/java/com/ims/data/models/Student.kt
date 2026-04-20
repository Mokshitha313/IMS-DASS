package com.ims.data.models

data class Student(
    val id: String,
    val name: String,
    val batchId: String,
    val status: String = "Active",
    val email: String,
    val phone: String,
    val guardianName: String,
    val guardianPhone: String = "",
    val address: String,
    val previousEducation: String,
    val feeStatus: FeeStatus = FeeStatus.PENDING
)
