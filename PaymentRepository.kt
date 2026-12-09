package com.purchasetracker.data.repository

import com.purchasetracker.data.dao.PaymentDao
import com.purchasetracker.data.entity.Payment
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepository @Inject constructor(
    private val paymentDao: PaymentDao
) {

    suspend fun addPayment(payment: Payment): Long = paymentDao.insert(payment)

    suspend fun updatePayment(payment: Payment): Int = paymentDao.update(payment)

    suspend fun deletePayment(paymentId: Long): Int = paymentDao.deleteById(paymentId)

    suspend fun getPaymentById(id: Long): Payment? = paymentDao.getPaymentById(id)

    fun getPaymentsByStore(storeId: Long): Flow<List<Payment>> = paymentDao.getPaymentsByStore(storeId)

    suspend fun getPaymentsByStoreSync(storeId: Long): List<Payment> = paymentDao.getPaymentsByStoreSync(storeId)

    suspend fun getPaymentsByStoreAndDebtCurrency(storeId: Long, debtCurrency: String): List<Payment> =
        paymentDao.getPaymentsByStoreAndDebtCurrency(storeId, debtCurrency)

    fun getRecentPayments(limit: Int = 10): Flow<List<Payment>> = paymentDao.getRecentPayments(limit)

    suspend fun getRecentPaymentsSync(limit: Int = 10): List<Payment> = paymentDao.getRecentPaymentsSync(limit)

    suspend fun getPaymentCount(): Int = paymentDao.getPaymentCount()

    suspend fun getPaymentCountByStore(storeId: Long): Int = paymentDao.getPaymentCountByStore(storeId)

    // Totals
    suspend fun getPaymentTotalsByStore(storeId: Long): PaymentTotals {
        val totals = paymentDao.getPaymentTotalsByStore(storeId)
        return PaymentTotals(
            totals.tmt_paid_tmt,
            totals.usd_paid_usd,
            totals.tmt_paid_usd,
            totals.usd_paid_tmt
        )
    }

    suspend fun getGlobalPaymentTotals(): PaymentTotals {
        val totals = paymentDao.getGlobalPaymentTotals()
        return PaymentTotals(
            totals.tmt_paid_tmt,
            totals.usd_paid_usd,
            totals.tmt_paid_usd,
            totals.usd_paid_tmt
        )
    }
}

data class PaymentTotals(
    val tmtPaidTmt: Double,
    val usdPaidUsd: Double,
    val tmtPaidUsd: Double,
    val usdPaidTmt: Double
) {
    fun getTotalTmtPaid(): Double = tmtPaidTmt + usdPaidTmt
    fun getTotalUsdPaid(): Double = usdPaidUsd + tmtPaidUsd
}