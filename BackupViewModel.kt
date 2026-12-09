package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.domain.usecase.BackupUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupUseCases: BackupUseCases
) : ViewModel() {

    private val _backupFiles = MutableStateFlow<List<java.io.File>>(emptyList())
    val backupFiles = _backupFiles
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _progress = MutableStateFlow<String>("")
    val progress = _progress
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "")

    private val _error = MutableStateFlow<String?>(null)
    val error = _error
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    init {
        loadBackupFiles()
    }

    fun loadBackupFiles() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val files = backupUseCases.getBackupFiles()
                _backupFiles.value = files
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun createBackup(): android.net.Uri? {
        _isLoading.value = true
        _progress.value = "Yedek oluşturuluyor..."
        _error.value = null
        return try {
            val result = backupUseCases.createBackup { message ->
                _progress.value = message
            }.await()
            result.getOrNull()
        } catch (e: Exception) {
            _error.value = e.message
            null
        } finally {
            _isLoading.value = false
            _progress.value = ""
            loadBackupFiles()
        }
    }

    suspend fun restoreBackup(uri: android.net.Uri): Boolean {
        _isLoading.value = true
        _progress.value = "Geri yükleniyor..."
        _error.value = null
        return try {
            val result = backupUseCases.restoreBackup(uri) { message ->
                _progress.value = message
            }.await()
            result.getOrNull() != null
        } catch (e: Exception) {
            _error.value = e.message
            false
        } finally {
            _isLoading.value = false
            _progress.value = ""
        }
    }

    suspend fun deleteBackup(file: java.io.File): Boolean {
        return try {
            backupUseCases.deleteBackup(file).also { loadBackupFiles() }
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    fun getBackupDirectoryUri(): android.net.Uri {
        return backupUseCases.getBackupDirectoryUri()
    }
}