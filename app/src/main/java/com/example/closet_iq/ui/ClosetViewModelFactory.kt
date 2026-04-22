package com.example.closet_iq.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.closet_iq.data.AiService
import com.example.closet_iq.data.ClothingDao

class ClosetViewModelFactory(
    private val clothingDao: ClothingDao,
    private val aiService: AiService
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClosetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClosetViewModel(clothingDao, aiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
