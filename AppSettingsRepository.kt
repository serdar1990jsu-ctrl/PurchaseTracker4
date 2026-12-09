package com.purchasetracker.data.repository

import com.purchasetracker.data.dao.AppSettingsDao
import com.purchasetracker.data.entity.AppSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import java.math.BigDecimal

@Singleton
class AppSettingsRepository @Inject constructor(
    private val settingsDao: AppSettingsDao
) {

    suspend fun saveSetting(settings: AppSettings): Long = settingsDao.insert(settings)

    suspend fun saveSettings(settingsList: List<AppSettings>): List<Long> = settingsDao.insertAll(settingsList)

    suspend fun updateSetting(settings: AppSettings): Int = settingsDao.update(settings)

    suspend fun getSetting(key: String): AppSettings? = settingsDao.getByKey(key)

    fun getAllSettings(): Flow<List<AppSettings>> = settingsDao.getAllSettings()

    suspend fun getValue(key: String): String? = settingsDao.getValue(key)

    suspend fun deleteSetting(key: String): Int = settingsDao.deleteByKey(key)

    // Convenience methods
    suspend fun getDefaultTmtRate(): BigDecimal {
        val value = getValue(AppSettings.KEY_DEFAULT_TMT_RATE)
        return value?.let { BigDecimal(it) } ?: BigDecimal("19.0")
    }

    suspend fun setDefaultTmtRate(rate: BigDecimal) {
        saveSetting(AppSettings.createDefaultTmtRate(rate))
    }

    suspend fun getTheme(): String {
        return getValue(AppSettings.KEY_THEME) ?: "system"
    }

    suspend fun setTheme(theme: String) {
        saveSetting(AppSettings.createTheme(theme))
    }
}