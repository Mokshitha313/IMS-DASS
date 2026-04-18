package com.ims.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a Batch in the system.
 */
@Entity(tableName = "batches")
data class Batch(
    @PrimaryKey val id: String,
    val name: String,
    val courseId: String
)
