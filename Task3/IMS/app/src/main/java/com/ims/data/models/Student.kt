package com.ims.data.models

data class Student(
    val id: String,           // e.g. "IMS-2025-001"
    val name: String,
    val batchId: String,
    val category: String,     // General, OBC, SC, ST
    val status: String = "Active",   // Active or Former
    val email: String,
    val phone: String,
    val guardianName: String,
    val address: String,
    val previousEducation: String
)
