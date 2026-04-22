package com.example.closet_iq.data

import android.graphics.Bitmap
import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiService(apiKey: String) {
    // If the standard model is throwing errors, it's often due to 
    // API key configuration. We ensure we are using the globally available 1.5-flash.
    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey
    )

    suspend fun categorizeImage(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        try {
            // Further reduce resolution for faster/safer API transfer
            val scaledBitmap = scaleBitmap(bitmap, 480) 
            val prompt = """
                Analyze this clothing item for the 'Closet IQ' app.
                Return ONLY a JSON object with EXACTLY these keys (do not add any markdown formatting like ```json):
                {"category" : "(Tops, Bottoms, Shoes, Accessories, or Outerwear)", "subCategory" : "Specific type", "color" : "Primary color", "tags" : "4 tags comma separated"}
            """.trimIndent()
            
            Log.d("AiService", "Sending image to Gemini API...")
            
            val response = model.generateContent(
                content {
                    image(scaledBitmap)
                    text(prompt)
                }
            )
            
            val rawText = response.text ?: ""
            Log.d("AiService", "Received response from Gemini API: $rawText")
            
            // Clean up the response
            val cleanText = rawText.replace("```json", "").replace("```", "").trim()
            
            val startIndex = cleanText.indexOf("{")
            val endIndex = cleanText.lastIndexOf("}")
            
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                cleanText.substring(startIndex, endIndex + 1)
            } else {
                Log.w("AiService", "Failed to extract JSON from: $cleanText")
                "{}" // Fallback if no valid JSON block is found
            }
        } catch (e: Exception) {
            Log.e("AiService", "Categorization API Call Failed: ${e.message}", e)
            "{}"
        }
    }

    suspend fun suggestOutfit(
        items: List<ClothingItem>,
        occasion: String,
        weather: String,
        comfort: String,
        userPrompt: String,
        profile: UserProfile?
    ): String = withContext(Dispatchers.IO) {
        if (items.isEmpty()) return@withContext "[]"
        try {
            val itemsDescription = items.joinToString { 
                "[ID: ${it.id}] ${it.color} ${it.subCategory ?: it.category} (${it.tags})" 
            }
            
            val userContext = if (profile != null && profile.name.isNotBlank()) {
                "User is a ${profile.age} year old ${profile.profession} named ${profile.name}."
            } else ""

            val prompt = """
                As an elite AI Fashion Stylist for 'Closet IQ', create 3 outfits based on:
                $userContext
                
                Requirements:
                - Occasion: $occasion
                - Weather: $weather
                - Comfort Level: $comfort
                - Additional Request: $userPrompt
                
                Inventory: $itemsDescription
                
                Return ONLY a JSON array containing objects with keys: "name", "itemIds", "note".
                Do NOT use markdown.
            """.trimIndent()
            
            Log.d("AiService", "Sending outfit request to Gemini API...")
            val response = model.generateContent(prompt)
            val rawText = response.text ?: ""
            Log.d("AiService", "Received stylist response: $rawText")
            
            val cleanText = rawText.replace("```json", "").replace("```", "").trim()
            val startIndex = cleanText.indexOf("[")
            val endIndex = cleanText.lastIndexOf("]")
            
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                cleanText.substring(startIndex, endIndex + 1)
            } else {
                Log.w("AiService", "Failed to extract JSON Array from: $cleanText")
                "[]"
            }
        } catch (e: Exception) {
            Log.e("AiService", "Stylist API Call Failed: ${e.message}", e)
            "[]"
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val ratio = width.toFloat() / height.toFloat()
        val targetWidth = if (ratio > 1) maxSize else (maxSize * ratio).toInt()
        val targetHeight = if (ratio > 1) (maxSize / ratio).toInt() else maxSize
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }
}
