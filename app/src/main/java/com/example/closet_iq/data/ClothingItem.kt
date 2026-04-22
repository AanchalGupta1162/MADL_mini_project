package com.example.closet_iq.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clothing_items")
data class ClothingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val imagePath: String,
    val category: String,
    val subCategory: String? = null,
    val color: String? = null,
    val tags: String? = null, // Comma separated tags
    val collectionId: Int? = null,
    val addedDate: Long = System.currentTimeMillis()
)
