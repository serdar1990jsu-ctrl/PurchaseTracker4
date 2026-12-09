package com.purchasetracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(tableName = "stores")
data class Store(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @SerializedName("name")
    val name: String,

    @SerializedName("phone")
    val phone: String = "",

    @SerializedName("address")
    val address: String = "",

    @SerializedName("description")
    val description: String = "",

    @SerializedName("created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @SerializedName("updated_at")
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun create(
            name: String,
            phone: String = "",
            address: String = "",
            description: String = ""
        ): Store {
            val now = LocalDateTime.now()
            return Store(
                name = name,
                phone = phone,
                address = address,
                description = description,
                createdAt = now,
                updatedAt = now
            )
        }
    }

    fun copyWith(
        name: String? = null,
        phone: String? = null,
        address: String? = null,
        description: String? = null
    ): Store {
        return copy(
            name = name ?: this.name,
            phone = phone ?: this.phone,
            address = address ?: this.address,
            description = description ?: this.description,
            updatedAt = LocalDateTime.now()
        )
    }
}