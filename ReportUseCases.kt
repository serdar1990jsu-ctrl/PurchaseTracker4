package com.purchasetracker.domain.usecase

import com.purchasetracker.data.entity.Payment
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.data.entity.ReceiptPhoto
import com.purchasetracker.data.entity.Store
import com.purchasetracker.data.repository.PurchaseRepository
import com.purchasetracker.data.repository.PaymentRepository
import com.purchasetracker.data.repository.ReceiptPhotoRepository
import com.purchasetracker.data.repository.StoreRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import java.math.BigDecimal
import java.time.LocalDateTime

@Singleton
class ReportUseCases @Inject constructor(
    private val storeRepository: StoreRepository,
    private val purchaseRepository: PurchaseRepository,
    private val paymentRepository: PaymentRepository,
    private val photoRepository: ReceiptPhotoRepository
) {

    suspend fun generateStoreStatement(
        storeId: Long,
        fromDate: LocalDateTime? = null,
        toDate: LocalDateTime? = null
    ): StoreStatement {
        return withContext(Dispatchers.IO) {
            val store = storeRepository.getStoreById(storeId)!!
            val purchases = purchaseRepository.getPurchasesByStoreSync(storeId)
            val payments = paymentRepository.getPaymentsByStoreSync(storeId)
            val items = mutableMapOf<Long, List<PurchaseItem>>()
            val photos = mutableMapOf<Long, List<ReceiptPhoto>>()

            for (purchase in purchases) {
                items[purchase.id!!] = purchaseRepository.getItemsByPurchaseId(purchase.id!!)
                photos[purchase.id!!] = photoRepository.getPhotosByPurchaseIdSync(purchase.id!!)
            }

            // Filter by date if provided
            val filteredPurchases = purchases.filter { purchase ->
                (fromDate == null || purchase.transactionDate.isAfter(fromDate) || purchase.transactionDate == fromDate) &&
                (toDate == null || purchase.transactionDate.isBefore(toDate) || purchase.transactionDate == toDate)
            }

            val filteredPayments = payments.filter { payment ->
                (fromDate == null || payment.paymentDate.isAfter(fromDate) || payment.paymentDate == fromDate) &&
                (toDate == null || payment.paymentDate.isBefore(toDate) || payment.paymentDate == toDate)
            }

            // Calculate totals
            var tmtPurchases = BigDecimal.ZERO
            var usdPurchases = BigDecimal.ZERO
            var tmtPayments = BigDecimal.ZERO
            var usdPayments = BigDecimal.ZERO

            for (p in filteredPurchases) {
                if (p.currency == "TMT") tmtPurchases += p.getTotalAmount() else usdPurchases += p.getTotalAmount()
            }
            for (p in filteredPayments) {
                if (p.paymentCurrency == "TMT" && p.debtCurrency == "TMT") tmtPayments += p.getAmountPaid()
                else if (p.paymentCurrency == "USD" && p.debtCurrency == "USD") usdPayments += p.getAmountPaid()
                else if (p.paymentCurrency == "TMT" && p.debtCurrency == "USD") usdPayments += p.getAmountPaid() / p.getExchangeRate()
                else if (p.paymentCurrency == "USD" && p.debtCurrency == "TMT") tmtPayments += p.getAmountPaid() * p.getExchangeRate()
            }

            val tmtBalance = tmtPurchases - tmtPayments
            val usdBalance = usdPurchases - usdPayments

            // Build transaction entries
            val entries = mutableListOf<StatementEntry>()

            for (purchase in filteredPurchases.sortedBy { it.transactionDate }) {
                val purchaseItems = items[purchase.id!!] ?: emptyList()
                val materialsDesc = purchaseItems.joinToString(", ") { "${it.materialName} (${it.getQuantity()}${it.unit} x ${it.getUnitPrice()})" }
                entries.add(StatementEntry(
                    date = purchase.transactionDate,
                    type = "ALIŞVERİŞ",
                    description = "Fiş: ${purchase.receiptNumber} - ${materialsDesc}",
                    amount = purchase.getTotalAmount(),
                    currency = purchase.currency,
                    exchangeRate = purchase.getExchangeRate(),
                    tmtEquivalent = purchase.getTmtEquivalent()
                ))
            }

            for (payment in filteredPayments.sortedBy { it.paymentDate }) {
                val covered = payment.getDebtCovered()
                entries.add(StatementEntry(
                    date = payment.paymentDate,
                    type = "ÖDEME",
                    description = "Ödeme: ${payment.description}",
                    amount = payment.getAmountPaid(),
                    currency = payment.paymentCurrency,
                    exchangeRate = payment.getExchangeRate(),
                    tmtEquivalent = payment.getTmtEquivalent(),
                    debtCurrency = payment.debtCurrency,
                    debtCovered = covered
                ))
            }

            // Sort by date
            entries.sortBy { it.date }

            StoreStatement(
                store = store,
                entries = entries,
                tmtPurchases = tmtPurchases,
                usdPurchases = usdPurchases,
                tmtPayments = tmtPayments,
                usdPayments = usdPayments,
                tmtBalance = tmtBalance,
                usdBalance = usdBalance,
                purchaseCount = filteredPurchases.size,
                paymentCount = filteredPayments.size,
                fromDate = fromDate,
                toDate = toDate
            )
        }
    }

    suspend fun getGlobalSummary(): GlobalSummary {
        return withContext(Dispatchers.IO) {
            val stores = storeRepository.getAllStoresSync()
            var totalTmtDebt = BigDecimal.ZERO
            var totalUsdDebt = BigDecimal.ZERO
            var totalStoresWithDebt = 0

            for (store in stores) {
                val statement = generateStoreStatement(store.id!!)
                if (statement.tmtBalance > BigDecimal("0.01")) totalTmtDebt += statement.tmtBalance
                if (statement.usdBalance > BigDecimal("0.01")) totalUsdDebt += statement.usdBalance
                if (statement.tmtBalance > BigDecimal("0.01") || statement.usdBalance > BigDecimal("0.01")) {
                    totalStoresWithDebt++
                }
            }

            GlobalSummary(
                totalStores = stores.size,
                totalTmtDebt = totalTmtDebt,
                totalUsdDebt = totalUsdDebt,
                storesWithDebt = totalStoresWithDebt
            )
        }
    }
}

data class StoreStatement(
    val store: Store,
    val entries: List<StatementEntry>,
    val tmtPurchases: BigDecimal,
    val usdPurchases: BigDecimal,
    val tmtPayments: BigDecimal,
    val usdPayments: BigDecimal,
    val tmtBalance: BigDecimal,
    val usdBalance: BigDecimal,
    val purchaseCount: Int,
    val paymentCount: Int,
    val fromDate: LocalDateTime?,
    val toDate: LocalDateTime?
) {
    val hasOverpaymentTmt: Boolean get() = tmtBalance < BigDecimal("-0.01")
    val hasOverpaymentUsd: Boolean get() = usdBalance < BigDecimal("-0.01")
    val overpaymentTmt: BigDecimal get() = if (hasOverpaymentTmt) tmtBalance.abs() else BigDecimal.ZERO
    val overpaymentUsd: BigDecimal get() = if (hasOverpaymentUsd) usdBalance.abs() else BigDecimal.ZERO
}

data class StatementEntry(
    val date: LocalDateTime,
    val type: String, // "ALIŞVERİŞ" or "ÖDEME"
    val description: String,
    val amount: BigDecimal,
    val currency: String,
    val exchangeRate: BigDecimal,
    val tmtEquivalent: BigDecimal,
    val debtCurrency: String? = null,
    val debtCovered: BigDecimal? = null
)

data class GlobalSummary(
    val totalStores: Int,
    val totalTmtDebt: BigDecimal,
    val totalUsdDebt: BigDecimal,
    val storesWithDebt: Int
)