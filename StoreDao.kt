package com.purchasetracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.purchasetracker.data.entity.Store
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(store: Store): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(stores: List<Store>): List<Long>

    @Update
    suspend fun update(store: Store): Int

    @Delete
    suspend fun delete(store: Store): Int

    @Query("DELETE FROM stores WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM stores ORDER BY name ASC")
    fun getAllStores(): Flow<List<Store>>

    @Query("SELECT * FROM stores ORDER BY name ASC")
    suspend fun getAllStoresSync(): List<Store>

    @Query("SELECT * FROM stores WHERE id = :id")
    suspend fun getStoreById(id: Long): Store?

    @Query("SELECT * FROM stores WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchStores(query: String): Flow<List<Store>>

    @Query("SELECT COUNT(*) FROM stores")
    suspend fun getStoreCount(): Int

    @Query("SELECT * FROM stores WHERE id IN (:ids)")
    suspend fun getStoresByIds(ids: List<Long>): List<Store>
}