package com.example.localbusinesspromotionapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.localbusinesspromotionapp.data.models.CustomerData
import com.example.localbusinesspromotionapp.data.models.InventoryItemData

@Entity(tableName = "inventory_items")
data class InventoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val quantity: String,
    val status: String
) {
    fun toDomainModel() = InventoryItemData(id, name, quantity, status)
}

fun InventoryItemData.toEntity() = InventoryEntity(id, name, quantity, status)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val visits: String,
    val tier: String,
    val lastVisit: String
) {
    fun toDomainModel() = CustomerData(id, name, visits, tier, lastVisit)
}

fun CustomerData.toEntity() = CustomerEntity(id, name, visits, tier, lastVisit)
