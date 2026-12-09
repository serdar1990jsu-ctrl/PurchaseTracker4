package com.purchasetracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(purchase: Purchase): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(purchases: List<Purchase>): List<Long>

    @Update
    suspend fun update(purchase: Purchase): Int

    @Delete
    suspend fun delete(purchase: Purchase): Int

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM purchases WHERE id = :id")
    suspend fun getPurchaseById(id: Long): Purchase?

    @Query("SELECT * FROM purchases WHERE store_id = :storeId ORDER BY transaction_date DESC, created_at DESC")
    fun getPurchasesByStore(storeId: Long): Flow<List<Purchase>>

    @Query("SELECT * FROM purchases WHERE store_id = :storeId ORDER BY transaction_date DESC, created_at DESC")
    suspend fun getPurchasesByStoreSync(storeId: Long): List<Purchase>

    @Query("SELECT * FROM purchases ORDER BY transaction_date DESC, created_at DESC LIMIT :limit")
    fun getRecentPurchases(limit: Int): Flow<List<Purchase>>

    @Query("SELECT * FROM purchases ORDER BY transaction_date DESC, created_at DESC LIMIT :limit")
    suspend fun getRecentPurchasesSync(limit: Int): List<Purchase>

    @Query("SELECT * FROM purchases WHERE receipt_number LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY transaction_date DESC")
    suspend fun searchPurchases(query: String): List<Purchase>

    @Query("SELECT COUNT(*) FROM purchases")
    suspend fun getPurchaseCount(): Int

    @Query("SELECT COUNT(*) FROM purchases WHERE store_id = :storeId")
    suspend fun getPurchaseCountByStore(storeId: Long): Int

    // Purchase Items
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: PurchaseItem): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItems(items: List<PurchaseItem>): List<Long>

    @Update
    suspend fun updateItem(item: PurchaseItem): Int

    @Delete
    suspend fun deleteItem(item: PurchaseItem): Int

    @Query("DELETE FROM purchase_items WHERE purchase_id = :purchaseId")
    suspend fun deleteItemsByPurchaseId(purchaseId: Long): Int

    @Query("SELECT * FROM purchase_items WHERE purchase_id = :purchaseId ORDER BY sort_order ASC, created_at ASC")
    suspend fun getItemsByPurchaseId(purchaseId: Long): List<PurchaseItem>

    @Transaction
    suspend fun insertPurchaseWithItems(purchase: Purchase, items: List<PurchaseItem>): Long {
        val purchaseId = insert(purchase)
        val itemsWithPurchaseId = items.map { it.copy(purchaseId = purchaseId) }
        insertItems(itemsWithPurchaseId)
        return purchaseId
    }

    @Transaction
    suspend fun updatePurchaseWithItems(purchase: Purchase, items: List<PurchaseItem>) {
        update(purchase)
        deleteItemsByPurchaseId(purchase.id!!)
        val itemsWithPurchaseId = items.map { it.copy(purchaseId = purchase.id!!) }
        insertItems(itemsWithPurchaseId)
    }

    @Transaction
    suspend fun deletePurchaseWithItems(purchaseId: Long) {
        deleteItemsByPurchaseId(purchaseId)
        deleteById(purchaseId)
    }

    // Aggregation queries for balances
    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN currency = 'TMT' THEN CAST(total_amount AS REAL) ELSE 0 END), 0) as tmt_total,
            COALESCE(SUM(CASE WHEN currency = 'USD' THEN CAST(total_amount AS REAL) ELSE 0 END), 0) as usd_total
        FROM purchases WHERE store_id = :storeId
    """)
    suspend fun getTotalPurchasesByCurrency(storeId: Long): PurchaseCurrencyTotals

    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN currency = 'TMT' THEN CAST(total_amount AS REAL) ELSE 0 END), 0) as tmt_total,
            COALESCE(SUM(CASE WHEN currency = 'USD' THEN CAST(total_amount AS REAL) ELSE 0 END), 0) as usd_total
        FROM purchases
    """)
    suspend fun getGlobalTotalPurchasesByCurrency(): PurchaseCurrencyTotals

    data class PurchaseCurrencyTotals(
        val tmt_total: Double,
        val usd_total: Double
    )

    @Query("SELECT * FROM purchases")
    suspend fun getAllPurchasesSync(): List<Purchase>

    @Query("SELECT * FROM purchase_items")
    suspend fun getAllPurchaseItemsSync(): List<PurchaseItem>
}