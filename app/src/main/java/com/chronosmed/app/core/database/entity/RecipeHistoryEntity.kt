package com.chronosmed.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recipe_history",
    indices = [Index(value = ["patientId", "createdAtEpochMs"])]
)
data class RecipeHistoryEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val photoData: String,
    val medicationSummary: String,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)
