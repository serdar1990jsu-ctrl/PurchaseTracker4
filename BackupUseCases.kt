package com.purchasetracker.domain.usecase

import com.purchasetracker.data.database.AppDatabase
import com.purchasetracker.util.backup.BackupManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupUseCases @Inject constructor(
    private val backupManager: BackupManager,
    private val database: AppDatabase
) {

    suspend fun createBackup(onProgress: (String) -> Unit = {}): BackupManager.Result<android.net.Uri> {
        return withContext(Dispatchers.IO) {
            backupManager.createFullBackup(onProgress)
        }
    }

    suspend fun restoreBackup(backupUri: android.net.Uri, onProgress: (String) -> Unit = {}): BackupManager.Result<Unit> {
        return withContext(Dispatchers.IO) {
            backupManager.restoreFromBackup(backupUri, onProgress)
        }
    }

    fun getBackupFiles(): List<java.io.File> {
        return backupManager.getBackupFiles()
    }

    fun deleteBackup(file: java.io.File): Boolean {
        return backupManager.deleteBackup(file)
    }

    fun getBackupDirectoryUri(): android.net.Uri {
        return backupManager.getBackupDirectoryUri()
    }
}