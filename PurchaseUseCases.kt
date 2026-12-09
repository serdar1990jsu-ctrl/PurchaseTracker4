package com.purchasetracker.domain.usecase

import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.data.repository.PurchaseRepository
import com.purchasetracker.data.repository.PurchaseTotals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import java.math.BigDecimal
import java.time.LocalDateTime

@Singleton
class PurchaseUseCases @Inject constructor(
    private val purchaseRepository: PurchaseRepository
) {

    suspend fun createPurchase(
        storeId: Long,
        receiptNumber: String,
        transactionDate: LocalDateTime,
        currency: String,
        exchangeRate: BigDecimal,
        description: String,
        items: List<PurchaseItem>
    ): Result<Long> {
        return try {
            validatePurchase(receiptNumber, currency, exchangeRate, items)
            val totalAmount = items.sumOf { it.getTotalPrice() }
            val purchase = Purchase.create(
                storeId = storeId,
                receiptNumber = receiptNumber.trim(),
                transactionDate = transactionDate,
                currency = currency,
                exchangeRate = exchangeRate,
                description = description.trim(),
                totalAmount = totalAmount
            )
            val id = purchaseRepository.addPurchase(purchase, items)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePurchase(
        purchaseId: Long,
        receiptNumber: String,
        transactionDate: LocalDateTime,
        currency: String,
        exchangeRate: BigDecimal,
        description: String,
        items: List<PurchaseItem>
    ): Result<Int> {
        return try {
            validatePurchase(receiptNumber, currency, exchangeRate, items)
            val totalAmount = items.sumOf { it.getTotalPrice() }
            val purchase = Purchase(
                id = purchaseId,
                storeId = 0, // Will be preserved from existing
                receiptNumber = receiptNumber.trim(),
                transactionDate = transactionDate,
                currency = currency,
                exchangeRate = exchangeRate.toPlainString(),
                description = description.trim(),
                totalAmount = totalAmount.toPlainString(),
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
            val updated = purchaseRepository.updatePurchase(purchase, items)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePurchase(purchaseId: Long): Result<Unit> {
        return try {
            purchaseRepository.deletePurchase(purchaseId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPurchaseById(id: Long) = purchaseRepository.getPurchaseById(id)

    fun getPurchasesByStore(storeId: Long) = purchaseRepository.getPurchasesByStore(storeId)

    suspend fun getPurchasesByStoreSync(storeId: Long) = purchaseRepository.getPurchasesByStoreSync(storeId)

    fun getRecentPurchases(limit: Int = 10) = purchaseRepository.getRecentPurchases(limit)

    suspend fun getRecentPurchasesSync(limit: Int = 10) = purchaseRepository.getRecentPurchasesSync(limit)

    suspend fun searchPurchases(query: String) = purchaseRepository.searchPurchases(query)

    suspend fun getPurchaseCount() = purchaseRepository.getPurchaseCount()

    suspend fun getPurchaseCountByStore(storeId: Long) = purchaseRepository.getPurchaseCountByStore(storeId)

    suspend fun getItemsByPurchaseId(purchaseId: Long) = purchaseRepository.getItemsByPurchaseId(purchaseId)

    suspend fun getTotalPurchasesByStore(storeId: Long): PurchaseTotals {
        return withContext(Dispatchers.IO) {
            purchaseRepository.getTotalPurchasesByStore(storeId)
        }
    }

    suspend fun getGlobalTotalPurchases(): PurchaseTotals {
        return withContext(Dispatchers.IO) {
            purchaseRepository.getGlobalTotalPurchases()
        }
    }

    private fun validatePurchase(
        receiptNumber: String,
        currency: String,
        exchangeRate: BigDecimal,
        items: List<PurchaseItem>
    ) {
        if (receiptNumber.trim().isEmpty()) {
            throw IllegalArgumentException("Fiş numarası boş olamaz")
        }
        if (currency !in setOf("TMT", "USD")) {
            throw IllegalArgumentException("Geçersiz para birimi")
        }
        if (exchangeRate <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Kur sıfırdan büyük olmalıdır")
        }
        if (items.isEmpty()) {
            throw IllegalArgumentException("En az bir malzeme eklenmelidir")
        }
        for (item in items) {
            if (item.materialName.trim().isEmpty()) {
                throw IllegalArgumentException("Malzeme adı boş olamaz")
            }
            if (item.getQuantity() <= BigDecimal.ZERO) {
                throw IllegalArgumentException("Miktar sıfırdan büyük olmalıdır")
            }
            if (item.getUnitPrice() < BigDecimal.ZERO) {
                throw IllegalArgumentException("Birim fiyat negatif olamaz")
            }
        }
    }
}