package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val price: Double,
    val originalPrice: Double? = null,
    val category: String,
    val shopeeLink: String,
    val imageUrl: String,
    val description: String,
    val promoTag: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
