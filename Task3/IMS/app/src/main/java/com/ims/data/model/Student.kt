package com.ims.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a Student in the system.
 */
@Entity(tableName = "students")
data class Student(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val batch: String,
    val category: String,
    val guardianName: String,
    val phone: String,
    val isActive: Boolean = true
)
