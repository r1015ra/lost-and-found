package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "claims")
data class Claim(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val claimId: String,
    val itemName: String,
    val itemDetails: String,
    val claimantName: String,
    val dateSubmitted: String,
    val status: String, // "Pending", "Approved", "Rejected"
    val location: String,
    val valueType: String, // "High Value", "Standard"
    val timestamp: Long = System.currentTimeMillis()
)
