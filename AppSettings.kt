package com.purchasetracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    @SerializedName("key")
    val key: String,

    @SerializedName("value")
    val value: String,

    @SerializedName("updated_at")
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        const String KEY_DEFAULT_TMT_RATE = "default_tmt_rate"
        const String KEY_THEME = "theme"
        const String KEY_CURRENCY_FORMAT = "currency_format"
        const String KEY_AUTO_BACKUP = "auto_backup"
        const String KEY_BACKUP_FREQUENCY = "backup_frequency"

        fun createDefaultTmtRate(rate: BigDecimal): AppSettings {
            return AppSettings(KEY_DEFAULT_TMT_RATE, rate.toPlainString(), LocalDateTime.now())
        }

        fun createTheme(theme: String): AppSettings {
            return AppSettings(KEY_THEME, theme, LocalDateTime.now())
        }
    }
}