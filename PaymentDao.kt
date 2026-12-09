package com.purchasetracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.purchasetracker.data.entity.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(payment: Payment): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(payments: List<Payment>): List<Long>

    @Update
    suspend fun update(payment: Payment): Int

    @Delete
    suspend fun delete(payment: Payment): Int

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun getPaymentById(id: Long): Payment?

    @Query("SELECT * FROM payments WHERE store_id = :storeId ORDER BY payment_date DESC, created_at DESC")
    fun getPaymentsByStore(storeId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE store_id = :storeId ORDER BY payment_date DESC, created_at DESC")
    suspend fun getPaymentsByStoreSync(storeId: Long): List<Payment>

    @Query("SELECT * FROM payments WHERE store_id = :storeId AND debt_currency = :debtCurrency ORDER BY payment_date DESC")
    suspend fun getPaymentsByStoreAndDebtCurrency(storeId: Long, debtCurrency: String): List<Payment>

    @Query("SELECT * FROM payments ORDER BY payment_date DESC, created_at DESC LIMIT :limit")
    fun getRecentPayments(limit: Int): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY payment_date DESC, created_at DESC LIMIT :limit")
    suspend fun getRecentPaymentsSync(limit: Int): List<Payment>

    @Query("SELECT COUNT(*) FROM payments")
    suspend fun getPaymentCount(): Int

    @Query("SELECT COUNT(*) FROM payments WHERE store_id = :storeId")
    suspend fun getPaymentCountByStore(storeId: Long): Int

    // Aggregation queries for payment totals
    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN payment_currency = 'TMT' AND debt_currency = 'TMT' THEN CAST(amount_paid AS REAL) ELSE 0 END), 0) as tmt_paid_tmt,
            COALESCE(SUM(CASE WHEN payment_currency = 'USD' AND debt_currency = 'USD' THEN CAST(amount_paid AS REAL) ELSE 0 END), 0) as usd_paid_usd,
            COALESCE(SUM(CASE WHEN payment_currency = 'TMT' AND debt_currency = 'USD' THEN CAST(amount_paid AS REAL) / CAST(exchange_rate AS REAL) ELSE 0 END), 0) as tmt_paid_usd,
            COALESCE(SUM(CASE WHEN payment_currency = 'USD' AND debt_currency = 'TMT' THEN CAST(amount_paid AS REAL) * CAST(exchange_rate AS REAL) ELSE 0 END), 0) as usd_paid_tmt
        FROM payments WHERE store_id = :storeId
    """)
    suspend fun getPaymentTotalsByStore(storeId: Long): PaymentTotals

    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN payment_currency = 'TMT' AND debt_currency = 'TMT' THEN CAST(amount_paid AS REAL) ELSE 0 END), 0) as tmt_paid_tmt,
            COALESCE(SUM(CASE WHEN payment_currency = 'USD' AND debt_currency = 'USD' THEN CAST(amount_paid AS REAL) ELSE 0 END), 0) as usd_paid_usd,
            COALESCE(SUM(CASE WHEN payment_currency = 'TMT' AND debt_currency = 'USD' THEN CAST(amount_paid AS REAL) / CAST(exchange_rate AS REAL) ELSE 0 END), 0) as tmt_paid_usd,
            COALESCE(SUM(CASE WHEN payment_currency = 'USD' AND debt_currency = 'TMT' THEN CAST(amount_paid AS REAL) * CAST(exchange_rate AS REAL) ELSE 0 END), 0) as usd_paid_tmt
        FROM payments
    """)
    suspend fun getGlobalPaymentTotals(): PaymentTotals

    data class PaymentTotals(
        val tmt_paid_tmt: Double,
        val usd_paid_usd: Double,
        val tmt_paid_usd: Double,
        val usd_paid_tmt: Double
    ) {
        fun getTotalTmtPaid(): Double = tmt_paid_tmt + usd_paid_tmt
        fun getTotalUsdPaid(): Double = usd_paid_usd + tmt_paid_usd
    }

    @Query("SELECT * FROM payments")
    suspend fun getAllPaymentsSync(): List<Payment>
}