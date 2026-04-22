package com.example.closet_iq.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClothingDao {
    @Query("SELECT * FROM clothing_items ORDER BY addedDate DESC")
    fun getAllItems(): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE category = :category")
    fun getItemsByCategory(category: String): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE collectionId = :collectionId")
    fun getItemsByCollection(collectionId: Int): Flow<List<ClothingItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ClothingItem)

    @Delete
    suspend fun deleteItem(item: ClothingItem)

    // Collections
    @Query("SELECT * FROM collections")
    fun getAllCollections(): Flow<List<Collection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: Collection)

    @Delete
    suspend fun deleteCollection(collection: Collection)

    // Saved Outfits
    @Query("SELECT * FROM saved_outfits ORDER BY dateSaved DESC")
    fun getAllSavedOutfits(): Flow<List<SavedOutfit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedOutfit(outfit: SavedOutfit)

    @Delete
    suspend fun deleteSavedOutfit(outfit: SavedOutfit)

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)
}
