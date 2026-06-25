package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lost_items")
data class LostItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val dateString: String,
    val imageUrl: String,
    val status: String, // "LOST" or "FOUND"
    val claimStatus: String = "Available", // "Available", "Pending", "Claimed", "Resolved"
    val timestamp: Long = System.currentTimeMillis(),
    val reporterName: String = "Alex Rivers",
    val reporterId: String = "88291",
    val isSynced: Boolean = true
)
