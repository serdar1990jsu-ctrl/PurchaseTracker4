package com.purchasetracker.data.repository

import com.purchasetracker.data.dao.MaterialDao
import com.purchasetracker.data.entity.Material
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaterialRepository @Inject constructor(
    private val materialDao: MaterialDao
) {

    suspend fun addMaterial(material: Material): Long = materialDao.insert(material)

    suspend fun addMaterials(materials: List<Material>): List<Long> = materialDao.insertAll(materials)

    suspend fun updateMaterial(material: Material): Int = materialDao.update(material)

    suspend fun deleteMaterial(material: Material): Int = materialDao.delete(material)

    suspend fun deleteMaterialById(id: Long): Int = materialDao.deleteById(id)

    fun getAllMaterials(): Flow<List<Material>> = materialDao.getAllMaterials()

    suspend fun getAllMaterialsSync(): List<Material> = materialDao.getAllMaterialsSync()

    suspend fun getMaterialById(id: Long): Material? = materialDao.getMaterialById(id)

    fun searchMaterials(query: String): Flow<List<Material>> = materialDao.searchMaterials(query)

    suspend fun getMaterialByName(name: String): Material? = materialDao.getMaterialByName(name)

    suspend fun getMaterialCount(): Int = materialDao.getMaterialCount()

    suspend fun deleteAllMaterials(): Int = materialDao.deleteAll()

    // Import from Excel - returns (inserted, skipped)
    suspend fun importFromExcel(materials: List<Material>): Pair<Int, Int> {
        var inserted = 0
        var skipped = 0
        for (material in materials) {
            val existing = getMaterialByName(material.name)
            if (existing != null) {
                skipped++
            } else {
                addMaterial(material)
                inserted++
            }
        }
        return Pair(inserted, skipped)
    }
}