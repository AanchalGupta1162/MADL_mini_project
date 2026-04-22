package com.example.closet_iq.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.closet_iq.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class Outfit(
    val name: String,
    val items: List<ClothingItem>,
    val note: String,
    val id: Int = 0 // For saved outfits
)

class ClosetViewModel(
    private val clothingDao: ClothingDao,
    private val aiService: AiService
) : ViewModel() {

    val allItems = clothingDao.getAllItems()
    val allCollections = clothingDao.getAllCollections()
    val userProfile = clothingDao.getUserProfile()
    
    val savedOutfits = clothingDao.getAllSavedOutfits().combine(allItems) { savedList, items ->
        savedList.map { saved ->
            val idList = saved.itemIds.split(",").mapNotNull { it.toIntOrNull() }
            val outfitItems = idList.mapNotNull { id -> items.find { it.id == id } }
            Outfit(saved.name, outfitItems, saved.note ?: "", saved.id)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _suggestedOutfits = MutableStateFlow<List<Outfit>>(emptyList())
    val suggestedOutfits: StateFlow<List<Outfit>> = _suggestedOutfits.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _isStyling = MutableStateFlow(false)
    val isStyling: StateFlow<Boolean> = _isStyling.asStateFlow()

    // Handle draft item for editing after scan
    private val _draftItem = MutableStateFlow<ClothingItem?>(null)
    val draftItem: StateFlow<ClothingItem?> = _draftItem.asStateFlow()

    init {
        // Ensure collections are prepopulated if missing
        viewModelScope.launch {
            val collections = clothingDao.getAllCollections().first()
            if (collections.isEmpty()) {
                val defaultCollections = listOf(
                    Collection(name = "Tops", icon = "👕"),
                    Collection(name = "Bottoms", icon = "👖"),
                    Collection(name = "Shoes", icon = "👟"),
                    Collection(name = "Accessories", icon = "👜"),
                    Collection(name = "Outerwear", icon = "🧥")
                )
                defaultCollections.forEach { clothingDao.insertCollection(it) }
            }
        }
    }

    fun addClothingItem(bitmap: Bitmap, imagePath: String, collectionId: Int? = null) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val result = aiService.categorizeImage(bitmap)
                val json = try { JSONObject(result) } catch (e: Exception) { JSONObject() }
                
                val item = ClothingItem(
                    imagePath = imagePath,
                    category = json.optString("category", "Uncategorized"),
                    subCategory = json.optString("subCategory", ""),
                    color = json.optString("color", "Unknown"),
                    tags = json.optString("tags", ""),
                    collectionId = collectionId
                )
                // Instead of saving immediately, set as draft
                _draftItem.value = item
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun saveDraftItem(updatedItem: ClothingItem) {
        viewModelScope.launch {
            clothingDao.insertItem(updatedItem)
            _draftItem.value = null
        }
    }

    fun cancelDraft() {
        _draftItem.value = null
    }

    fun getOutfitSuggestions(occasion: String, weather: String, comfort: String, userPrompt: String = "") {
        viewModelScope.launch {
            _isStyling.value = true
            try {
                val items = allItems.first()
                val profile = userProfile.first()
                val result = aiService.suggestOutfit(items, occasion, weather, comfort, userPrompt, profile)
                val jsonArray = try { JSONArray(result) } catch (e: Exception) { JSONArray() }
                
                val suggestions = mutableListOf<Outfit>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val name = obj.getString("name")
                    val note = obj.getString("note")
                    val itemIds = obj.getJSONArray("itemIds")
                    
                    val outfitItems = mutableListOf<ClothingItem>()
                    for (j in 0 until itemIds.length()) {
                        val id = itemIds.getInt(j)
                        items.find { it.id == id }?.let { outfitItems.add(it) }
                    }
                    if (outfitItems.isNotEmpty()) {
                        suggestions.add(Outfit(name, outfitItems, note))
                    }
                }
                _suggestedOutfits.value = suggestions
            } finally {
                _isStyling.value = false
            }
        }
    }

    fun saveOutfit(outfit: Outfit) {
        viewModelScope.launch {
            val itemIdsStr = outfit.items.joinToString(",") { it.id.toString() }
            val savedOutfit = SavedOutfit(
                name = outfit.name,
                itemIds = itemIdsStr,
                note = outfit.note
            )
            clothingDao.insertSavedOutfit(savedOutfit)
        }
    }

    fun deleteSavedOutfit(outfitId: Int) {
        viewModelScope.launch {
            val allSaved = clothingDao.getAllSavedOutfits().first()
            allSaved.find { it.id == outfitId }?.let {
                clothingDao.deleteSavedOutfit(it)
            }
        }
    }

    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            clothingDao.insertUserProfile(profile)
        }
    }

    fun createManualOutfit(name: String, items: List<ClothingItem>, note: String) {
        viewModelScope.launch {
            val itemIdsStr = items.joinToString(",") { it.id.toString() }
            clothingDao.insertSavedOutfit(SavedOutfit(name = name, itemIds = itemIdsStr, note = note))
        }
    }

    fun deleteItem(item: ClothingItem) {
        viewModelScope.launch {
            clothingDao.deleteItem(item)
        }
    }
}
