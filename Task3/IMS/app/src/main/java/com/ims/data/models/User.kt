package com.ims.data.models

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val institution: String = "IIIT Hyderabad"
)
