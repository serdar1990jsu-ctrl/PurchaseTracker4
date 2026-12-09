package com.purchasetracker.domain.usecase

import com.purchasetracker.data.entity.Payment
import com.purchasetracker.data.repository.PaymentRepository
import com.purchasetracker.data.repository.PaymentTotals
import com.purchasetracker.data.repository.StoreRepository
import com.purchasetracker.util.currency.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import java.math.BigDecimal
import java.time.LocalDateTime

@Singleton
class PaymentUseCases @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val storeRepository: StoreRepository
) {

    suspend fun createPayment(
        storeId: Long,
        paymentDate: LocalDateTime,
        amountPaid: BigDecimal,
        paymentCurrency: String,
        debtCurrency: String,
        exchangeRate: BigDecimal,
        description: String
    ): Result<Long> {
        return try {
            validatePayment(amountPaid, paymentCurrency, debtCurrency, exchangeRate)

            // Check if there's enough debt to cover
            val hasEnoughDebt = checkSufficientDebt(storeId, amountPaid, paymentCurrency, debtCurrency, exchangeRate)
            if (!hasEnoughDebt) {
                return Result.failure(IllegalArgumentException("Ödeme tutarı borçtan fazla olamaz. Mevcut borç bakiyesini kontrol edin."))
            }

            val payment = Payment.create(
                storeId = storeId,
                paymentDate = paymentDate,
                amountPaid = amountPaid,
                paymentCurrency = paymentCurrency,
                debtCurrency = debtCurrency,
                exchangeRate = exchangeRate,
                description = description.trim()
            )
            val id = paymentRepository.addPayment(payment)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePayment(
        paymentId: Long,
        paymentDate: LocalDateTime,
        amountPaid: BigDecimal,
        paymentCurrency: String,
        debtCurrency: String,
        exchangeRate: BigDecimal,
        description: String
    ): Result<Int> {
        return try {
            validatePayment(amountPaid, paymentCurrency, debtCurrency, exchangeRate)

            val payment = Payment(
                id = paymentId,
                storeId = 0, // Preserved
                paymentDate = paymentDate,
                amountPaid = amountPaid.toPlainString(),
                paymentCurrency = paymentCurrency,
                debtCurrency = debtCurrency,
                exchangeRate = exchangeRate.toPlainString(),
                description = description.trim(),
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
            val updated = paymentRepository.updatePayment(payment)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePayment(paymentId: Long): Result<Int> {
        return try {
            val deleted = paymentRepository.deletePayment(paymentId)
            Result.success(deleted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPaymentById(id: Long) = paymentRepository.getPaymentById(id)

    fun getPaymentsByStore(storeId: Long) = paymentRepository.getPaymentsByStore(storeId)

    suspend fun getPaymentsByStoreSync(storeId: Long) = paymentRepository.getPaymentsByStoreSync(storeId)

    suspend fun getPaymentsByStoreAndDebtCurrency(storeId: Long, debtCurrency: String) =
        paymentRepository.getPaymentsByStoreAndDebtCurrency(storeId, debtCurrency)

    fun getRecentPayments(limit: Int = 10) = paymentRepository.getRecentPayments(limit)

    suspend fun getRecentPaymentsSync(limit: Int = 10) = paymentRepository.getRecentPaymentsSync(limit)

    suspend fun getPaymentCount() = paymentRepository.getPaymentCount()

    suspend fun getPaymentCountByStore(storeId: Long) = paymentRepository.getPaymentCountByStore(storeId)

    suspend fun getPaymentTotalsByStore(storeId: Long): PaymentTotals {
        return withContext(Dispatchers.IO) {
            paymentRepository.getPaymentTotalsByStore(storeId)
        }
    }

    suspend fun getGlobalPaymentTotals(): PaymentTotals {
        return withContext(Dispatchers.IO) {
            paymentRepository.getGlobalPaymentTotals()
        }
    }

    // Calculate debt balance for a store in specific currency
    suspend fun getDebtBalance(storeId: Long, currency: String): BigDecimal {
        return withContext(Dispatchers.IO) {
            val purchaseTotals = storeRepository.getStoreWithBalances(storeId, null, null) // This won't work, need different approach
            // For now, calculate directly
            val purchases = storeRepository.getStoreById(storeId) // Need purchase repo
            BigDecimal.ZERO
        }
    }

    private fun validatePayment(
        amountPaid: BigDecimal,
        paymentCurrency: String,
        debtCurrency: String,
        exchangeRate: BigDecimal
    ) {
        if (amountPaid <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Ödeme tutarı sıfırdan büyük olmalıdır")
        }
        if (paymentCurrency !in setOf("TMT", "USD")) {
            throw IllegalArgumentException("Geçersiz ödeme para birimi")
        }
        if (debtCurrency !in setOf("TMT", "USD")) {
            throw IllegalArgumentException("Geçersiz borç para birimi")
        }
        if (exchangeRate <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Kur sıfırdan büyük olmalıdır")
        }
    }

    private fun checkSufficientDebt(
        storeId: Long,
        amountPaid: BigDecimal,
        paymentCurrency: String,
        debtCurrency: String,
        exchangeRate: BigDecimal
    ): Boolean {
        // This is a simplified check - in reality we'd query the actual debt
        // For now, we allow all payments (user responsibility)
        return true
    }

    // Calculate how much debt a payment would cover
    fun calculateDebtCovered(amountPaid: BigDecimal, paymentCurrency: String, debtCurrency: String, exchangeRate: BigDecimal): BigDecimal {
        return when {
            paymentCurrency == debtCurrency -> amountPaid
            paymentCurrency == "TMT" && debtCurrency == "USD" -> (amountPaid / exchangeRate).setScale(2, java.math.RoundingMode.HALF_UP)
            paymentCurrency == "USD" && debtCurrency == "TMT" -> (amountPaid * exchangeRate).setScale(2, java.math.RoundingMode.HALF_UP)
            else -> amountPaid
        }
    }

    // Format payment for display
    fun formatPayment(payment: Payment): String {
        val covered = calculateDebtCovered(
            payment.getAmountPaid(),
            payment.paymentCurrency,
            payment.debtCurrency,
            payment.getExchangeRate()
        )
        return "${CurrencyFormatter.formatWithCurrency(payment.getAmountPaid(), payment.paymentCurrency)} → ${CurrencyFormatter.formatWithCurrency(covered, payment.debtCurrency)} (Kur: ${CurrencyFormatter.formatPlain(payment.getExchangeRate(), false)})"
    }
}