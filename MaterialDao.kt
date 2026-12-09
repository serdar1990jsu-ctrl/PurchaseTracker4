package com.purchasetracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.purchasetracker.data.entity.Material
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(material: Material): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(materials: List<Material>): List<Long>

    @Update
    suspend fun update(material: Material): Int

    @Delete
    suspend fun delete(material: Material): Int

    @Query("DELETE FROM materials WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM materials ORDER BY name ASC")
    fun getAllMaterials(): Flow<List<Material>>

    @Query("SELECT * FROM materials ORDER BY name ASC")
    suspend fun getAllMaterialsSync(): List<Material>

    @Query("SELECT * FROM materials WHERE id = :id")
    suspend fun getMaterialById(id: Long): Material?

    @Query("SELECT * FROM materials WHERE name LIKE '%' || :query || '%' ORDER BY name ASC LIMIT 20")
    fun searchMaterials(query: String): Flow<List<Material>>

    @Query("SELECT * FROM materials WHERE name = :name")
    suspend fun getMaterialByName(name: String): Material?

    @Query("SELECT COUNT(*) FROM materials")
    suspend fun getMaterialCount(): Int

    @Query("DELETE FROM materials")
    suspend fun deleteAll(): Int
}