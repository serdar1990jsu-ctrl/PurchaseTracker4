package com.purchasetracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

@Entity(tableName = "materials")
data class Material(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @SerializedName("name")
    val name: String,

    @SerializedName("unit")
    val unit: String = "Adet",

    @SerializedName("created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @SerializedName("updated_at")
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun create(name: String, unit: String = "Adet"): Material {
            val now = LocalDateTime.now()
            return Material(name = name, unit = unit, createdAt = now, updatedAt = now)
        }
    }

    fun copyWith(name: String? = null, unit: String? = null): Material {
        return copy(
            name = name ?: this.name,
            unit = unit ?: this.unit,
            updatedAt = LocalDateTime.now()
        )
    }
}