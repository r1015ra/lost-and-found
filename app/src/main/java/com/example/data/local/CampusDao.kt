package com.example.data.local

import androidx.room.*
import com.example.data.model.Claim
import com.example.data.model.LostItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {
    @Query("SELECT * FROM lost_items ORDER BY timestamp DESC")
    fun getAllItems(): Flow<List<LostItem>>

    @Query("SELECT * FROM lost_items WHERE status = :status ORDER BY timestamp DESC")
    fun getItemsByStatus(status: String): Flow<List<LostItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: LostItem)

    @Update
    suspend fun updateItem(item: LostItem)

    @Delete
    suspend fun deleteItem(item: LostItem)

    @Query("SELECT * FROM claims ORDER BY timestamp DESC")
    fun getAllClaims(): Flow<List<Claim>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClaim(claim: Claim)

    @Update
    suspend fun updateClaim(claim: Claim)

    @Query("UPDATE claims SET status = :status WHERE id = :id")
    suspend fun updateClaimStatus(id: Int, status: String)

    @Delete
    suspend fun deleteClaim(claim: Claim)
}
