package com.purchasetracker.data.repository

import com.purchasetracker.data.dao.StoreDao
import com.purchasetracker.data.entity.Store
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreRepository @Inject constructor(
    private val storeDao: StoreDao
) {

    suspend fun addStore(store: Store): Long = storeDao.insert(store)

    suspend fun updateStore(store: Store): Int = storeDao.update(store)

    suspend fun deleteStore(store: Store): Int = storeDao.delete(store)

    suspend fun deleteStoreById(id: Long): Int = storeDao.deleteById(id)

    fun getAllStores(): Flow<List<Store>> = storeDao.getAllStores()

    suspend fun getAllStoresSync(): List<Store> = storeDao.getAllStoresSync()

    suspend fun getStoreById(id: Long): Store? = storeDao.getStoreById(id)

    fun searchStores(query: String): Flow<List<Store>> = storeDao.searchStores(query)

    suspend fun getStoreCount(): Int = storeDao.getStoreCount()

    suspend fun getStoresByIds(ids: List<Long>): List<Store> = storeDao.getStoresByIds(ids)

    // Helper function to get store with calculated balances
    suspend fun getStoreWithBalances(storeId: Long, purchaseRepo: PurchaseRepository, paymentRepo: PaymentRepository): StoreWithBalances? {
        val store = getStoreById(storeId)
        if (store == null) return null

        val purchaseTotals = purchaseRepo.getTotalPurchasesByStore(storeId)
        val paymentTotals = paymentRepo.getPaymentTotalsByStore(storeId)

        val tmtDebt = purchaseTotals.tmtTotal - paymentTotals.getTotalTmtPaid()
        val usdDebt = purchaseTotals.usdTotal - paymentTotals.getTotalUsdPaid()

        return StoreWithBalances(
            store = store,
            totalPurchasesTmt = purchaseTotals.tmtTotal,
            totalPurchasesUsd = purchaseTotals.usdTotal,
            totalPaymentsTmt = paymentTotals.getTotalTmtPaid(),
            totalPaymentsUsd = paymentTotals.getTotalUsdPaid(),
            remainingTmtDebt = tmtDebt,
            remainingUsdDebt = usdDebt
        )
    }
}

data class PurchaseTotals(
    val tmtTotal: Double,
    val usdTotal: Double
)

data class PaymentTotals(
    val tmtPaidTmt: Double,
    val usdPaidUsd: Double,
    val tmtPaidUsd: Double,
    val usdPaidTmt: Double
) {
    fun getTotalTmtPaid(): Double = tmtPaidTmt + usdPaidTmt
    fun getTotalUsdPaid(): Double = usdPaidUsd + tmtPaidUsd
}

data class StoreWithBalances(
    val store: Store,
    val totalPurchasesTmt: Double,
    val totalPurchasesUsd: Double,
    val totalPaymentsTmt: Double,
    val totalPaymentsUsd: Double,
    val remainingTmtDebt: Double,
    val remainingUsdDebt: Double
) {
    val hasDebt: Boolean
        get() = remainingTmtDebt > 0.01 || remainingUsdDebt > 0.01

    val hasOverpayment: Boolean
        get() = remainingTmtDebt < -0.01 || remainingUsdDebt < -0.01
}