package com.example.data.repository

import com.example.data.local.CampusDao
import com.example.data.model.Claim
import com.example.data.model.LostItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SyncStatus {
    object Idle : SyncStatus
    object Syncing : SyncStatus
    data class Synced(val itemsSyncedCount: Int) : SyncStatus
    data class Error(val message: String) : SyncStatus
}

class CampusRepository(private val campusDao: CampusDao) {

    val allItems: Flow<List<LostItem>> = campusDao.getAllItems()
    val allClaims: Flow<List<Claim>> = campusDao.getAllClaims()

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    fun getItemsByStatus(status: String): Flow<List<LostItem>> {
        return campusDao.getItemsByStatus(status)
    }

    suspend fun insertItem(item: LostItem) {
        campusDao.insertItem(item)
    }

    suspend fun updateItem(item: LostItem) {
        campusDao.updateItem(item)
    }

    suspend fun deleteItem(item: LostItem) {
        campusDao.deleteItem(item)
    }

    suspend fun insertClaim(claim: Claim) {
        campusDao.insertClaim(claim)
    }

    suspend fun updateClaimStatus(claimId: Int, status: String) {
        campusDao.updateClaimStatus(claimId, status)
    }

    suspend fun deleteClaim(claim: Claim) {
        campusDao.deleteClaim(claim)
    }

    // Emulates a robust REST API synchronization endpoint for offline-first replication.
    suspend fun syncWithBackend() {
        if (_syncStatus.value is SyncStatus.Syncing) return

        _syncStatus.value = SyncStatus.Syncing
        try {
            // Simulate REST API network latency
            delay(2000)

            // Randomly simulate server pushing a new item sometimes to demonstrate real sync!
            val rand = (1..100).random()
            if (rand > 50) {
                val mockServerPush = LostItem(
                    title = "Blue Hydroflask",
                    description = "Found near Student Union. NASA and National Parks stickers.",
                    category = "Other / Drinkware",
                    location = "Student Union Cafe",
                    dateString = "Just Synced",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA2h9q1H_xI5UXJ07sI3A06BDtDUaEgE0cdjiTzUq4ieGEM469A2GV7yq4T3pk3qssxpTMLB6J0GXN4wvY1si0_5uq0pgKY_1fWXcrZRBF1tw__UjpIz3q7RkfQLZd2LSchbpIlJ9Hla7C-CcMmW_Q8TMd-9x6vca8M-hvhAEcFXf5hwq1G1qERb4rzz9dxDX77_W0DFPumGBICue7K5RKIvnwODHkfzFiuYA2qYs61WzQ9ZoEbFs4yR1E0tEUQe-8jBQj8Dtucr7A",
                    status = "FOUND",
                    isSynced = true
                )
                campusDao.insertItem(mockServerPush)
            }

            _syncStatus.value = SyncStatus.Synced(itemsSyncedCount = 1)
            delay(3000)
            _syncStatus.value = SyncStatus.Idle
        } catch (e: Exception) {
            _syncStatus.value = SyncStatus.Error(e.message ?: "Sync Timeout")
            delay(3000)
            _syncStatus.value = SyncStatus.Idle
        }
    }
}
