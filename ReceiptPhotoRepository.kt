package com.purchasetracker.data.repository

import com.purchasetracker.data.dao.ReceiptPhotoDao
import com.purchasetracker.data.entity.ReceiptPhoto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReceiptPhotoRepository @Inject constructor(
    private val photoDao: ReceiptPhotoDao
) {

    suspend fun addPhotos(purchaseId: Long, photos: List<ReceiptPhoto>) {
        photoDao.insertPhotosForPurchase(purchaseId, photos)
    }

    suspend fun deletePhotosByPurchaseId(purchaseId: Long): Int = photoDao.deleteByPurchaseId(purchaseId)

    suspend fun deletePhotoById(id: Long): Int = photoDao.deleteById(id)

    fun getPhotosByPurchaseId(purchaseId: Long): Flow<List<ReceiptPhoto>> = photoDao.getPhotosByPurchaseId(purchaseId)

    suspend fun getPhotosByPurchaseIdSync(purchaseId: Long): List<ReceiptPhoto> = photoDao.getPhotosByPurchaseIdSync(purchaseId)

    suspend fun getPhotoById(id: Long): ReceiptPhoto? = photoDao.getPhotoById(id)
}