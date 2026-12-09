package com.purchasetracker.domain.usecase

import com.purchasetracker.data.entity.Material
import com.purchasetracker.data.repository.MaterialRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaterialUseCases @Inject constructor(
    private val materialRepository: MaterialRepository
) {

    suspend fun addMaterial(name: String, unit: String = "Adet"): Result<Long> {
        return try {
            if (name.trim().isEmpty()) {
                Result.failure(IllegalArgumentException("Malzeme adı boş olamaz"))
            } else {
                val existing = materialRepository.getMaterialByName(name.trim())
                if (existing != null) {
                    Result.failure(IllegalArgumentException("Bu malzeme zaten mevcut: ${existing.name}"))
                } else {
                    val material = Material.create(name.trim(), unit.trim().ifEmpty { "Adet" })
                    val id = materialRepository.addMaterial(material)
                    Result.success(id)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMaterial(material: Material): Result<Int> {
        return try {
            if (material.name.trim().isEmpty()) {
                Result.failure(IllegalArgumentException("Malzeme adı boş olamaz"))
            } else {
                val updated = materialRepository.updateMaterial(material)
                Result.success(updated)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMaterial(materialId: Long): Result<Int> {
        return try {
            val deleted = materialRepository.deleteMaterialById(materialId)
            Result.success(deleted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllMaterials() = materialRepository.getAllMaterials()

    suspend fun getAllMaterialsSync() = materialRepository.getAllMaterialsSync()

    suspend fun getMaterialById(id: Long) = materialRepository.getMaterialById(id)

    fun searchMaterials(query: String) = materialRepository.searchMaterials(query)

    suspend fun getMaterialByName(name: String) = materialRepository.getMaterialByName(name)

    suspend fun getMaterialCount() = materialRepository.getMaterialCount()

    suspend fun importFromExcel(materials: List<Material>): Result<Pair<Int, Int>> {
        return try {
            val result = materialRepository.importFromExcel(materials)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}