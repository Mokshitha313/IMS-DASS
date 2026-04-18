package com.ims.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Enum representing the different roles a user can have.
 */
enum class UserRole { ADMIN, TEACHER, STUDENT }

/**
 * Entity representing a User in the system.
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val password: String
)
