package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.entity.Material
import com.purchasetracker.domain.usecase.MaterialUseCases
import com.purchasetracker.util.excel.ExcelManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class MaterialViewModel @Inject constructor(
    private val materialUseCases: MaterialUseCases
) : ViewModel() {

    private val _materials = MutableStateFlow<List<Material>>(emptyList())
    val materials = _materials
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), emptyList())

    private val _filteredMaterials = MutableStateFlow<List<Material>>(emptyList())
    val filteredMaterials = _filteredMaterials
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "")

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _error = MutableStateFlow<String?>(null)
    val error = _error
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    init {
        loadMaterials()
    }

    fun loadMaterials() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val allMaterials = materialUseCases.getAllMaterialsSync().await()
                _materials.value = allMaterials
                _filteredMaterials.value = allMaterials
            } catch (e: Exception) {
                _error.value = e.message ?: "Malzemeler yüklenirken hata oluştu"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _filteredMaterials.value = _materials.value
        } else {
            _filteredMaterials.value = _materials.value.filter { it.name.contains(query, ignoreCase = true) }
        }
    }

    suspend fun addMaterial(name: String, unit: String): Boolean {
        _error.value = null
        return try {
            val result = materialUseCases.addMaterial(name, unit).await()
            result.getOrNull()?.let { loadMaterials(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    suspend fun updateMaterial(material: Material): Boolean {
        _error.value = null
        return try {
            val result = materialUseCases.updateMaterial(material).await()
            result.getOrNull()?.let { loadMaterials(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    suspend fun deleteMaterial(materialId: Long): Boolean {
        _error.value = null
        return try {
            val result = materialUseCases.deleteMaterial(materialId).await()
            result.getOrNull()?.let { loadMaterials(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    suspend fun importFromExcel(uri: android.net.Uri, context: android.content.Context): Pair<Int, Int>? {
        _error.value = null
        _isLoading.value = true
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return@try null
            val excelManager = ExcelManager.createInstance(context)
            val materials = excelManager.importMaterials(inputStream)
            val result = materialUseCases.importFromExcel(materials).await()
            result.getOrNull()?.also { loadMaterials() }
        } catch (e: Exception) {
            _error.value = e.message
            null
        } finally {
            _isLoading.value = false
        }
    }
}