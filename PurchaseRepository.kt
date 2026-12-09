package com.purchasetracker.data.repository

import com.purchasetracker.data.dao.PurchaseDao
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PurchaseRepository @Inject constructor(
    private val purchaseDao: PurchaseDao
) {

    suspend fun addPurchase(purchase: Purchase, items: List<PurchaseItem>): Long {
        return purchaseDao.insertPurchaseWithItems(purchase, items)
    }

    suspend fun updatePurchase(purchase: Purchase, items: List<PurchaseItem>) {
        purchaseDao.updatePurchaseWithItems(purchase, items)
    }

    suspend fun deletePurchase(purchaseId: Long) {
        purchaseDao.deletePurchaseWithItems(purchaseId)
    }

    suspend fun getPurchaseById(id: Long): Purchase? = purchaseDao.getPurchaseById(id)

    fun getPurchasesByStore(storeId: Long): Flow<List<Purchase>> = purchaseDao.getPurchasesByStore(storeId)

    suspend fun getPurchasesByStoreSync(storeId: Long): List<Purchase> = purchaseDao.getPurchasesByStoreSync(storeId)

    fun getRecentPurchases(limit: Int = 10): Flow<List<Purchase>> = purchaseDao.getRecentPurchases(limit)

    suspend fun getRecentPurchasesSync(limit: Int = 10): List<Purchase> = purchaseDao.getRecentPurchasesSync(limit)

    suspend fun searchPurchases(query: String): List<Purchase> = purchaseDao.searchPurchases(query)

    suspend fun getPurchaseCount(): Int = purchaseDao.getPurchaseCount()

    suspend fun getPurchaseCountByStore(storeId: Long): Int = purchaseDao.getPurchaseCountByStore(storeId)

    // Purchase Items
    suspend fun getItemsByPurchaseId(purchaseId: Long): List<PurchaseItem> = purchaseDao.getItemsByPurchaseId(purchaseId)

    // Totals
    suspend fun getTotalPurchasesByStore(storeId: Long): PurchaseTotals {
        val totals = purchaseDao.getTotalPurchasesByCurrency(storeId)
        return PurchaseTotals(totals.tmt_total, totals.usd_total)
    }

    suspend fun getGlobalTotalPurchases(): PurchaseTotals {
        val totals = purchaseDao.getGlobalTotalPurchasesByCurrency()
        return PurchaseTotals(totals.tmt_total, totals.usd_total)
    }
}

data class PurchaseTotals(
    val tmtTotal: Double,
    val usdTotal: Double
)