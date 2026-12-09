package com.purchasetracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.purchasetracker.data.entity.ReceiptPhoto
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptPhotoDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(photo: ReceiptPhoto): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(photos: List<ReceiptPhoto>): List<Long>

    @Update
    suspend fun update(photo: ReceiptPhoto): Int

    @Delete
    suspend fun delete(photo: ReceiptPhoto): Int

    @Query("DELETE FROM receipt_photos WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM receipt_photos WHERE purchase_id = :purchaseId")
    suspend fun deleteByPurchaseId(purchaseId: Long): Int

    @Query("SELECT * FROM receipt_photos WHERE purchase_id = :purchaseId ORDER BY sort_order ASC, created_at ASC")
    fun getPhotosByPurchaseId(purchaseId: Long): Flow<List<ReceiptPhoto>>

    @Query("SELECT * FROM receipt_photos WHERE purchase_id = :purchaseId ORDER BY sort_order ASC, created_at ASC")
    suspend fun getPhotosByPurchaseIdSync(purchaseId: Long): List<ReceiptPhoto>

    @Query("SELECT * FROM receipt_photos WHERE id = :id")
    suspend fun getPhotoById(id: Long): ReceiptPhoto?

    @Transaction
    suspend fun insertPhotosForPurchase(purchaseId: Long, photos: List<ReceiptPhoto>) {
        deleteByPurchaseId(purchaseId)
        val photosWithPurchaseId = photos.mapIndexed { index, photo ->
            photo.copy(purchaseId = purchaseId, sortOrder = index)
        }
        insertAll(photosWithPurchaseId)
    }

    @Query("SELECT * FROM receipt_photos")
    suspend fun getAllPhotosSync(): List<ReceiptPhoto>
}