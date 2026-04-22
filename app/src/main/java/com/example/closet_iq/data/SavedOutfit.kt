package com.example.closet_iq.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_outfits")
data class SavedOutfit(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val itemIds: String, // Comma separated IDs
    val note: String? = null,
    val dateSaved: Long = System.currentTimeMillis()
)
