package com.example.closet_iq.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single user profile
    val name: String = "",
    val age: String = "",
    val profession: String = "",
    val isDarkMode: Boolean = false
)
