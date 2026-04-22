package com.example.closet_iq.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.closet_iq.data.ClothingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StylistScreen(
    outfits: List<Outfit>,
    isStyling: Boolean,
    onSuggestClick: (String, String, String, String) -> Unit, // Added prompt parameter
    onSaveOutfit: (Outfit) -> Unit
) {
    var occasion by remember { mutableStateOf("Casual") }
    var weather by remember { mutableStateOf("Sunny") }
    var comfort by remember { mutableStateOf("High") }
    var customRequest by remember { mutableStateOf("") } // Custom text input

    val occasions = listOf("Casual", "Formal", "Party", "Work", "Date Night")
    val weathers = listOf("Sunny", "Rainy", "Cold", "Windy")
    val comfortLevels = listOf("Relaxed", "High", "Professional")

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Personal AI Stylist", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // Input Controls
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ParameterSelector("Occasion", occasions, occasion) { occasion = it }
                    ParameterSelector("Weather", weathers, weather) { weather = it }
                    ParameterSelector("Comfort", comfortLevels, comfort) { comfort = it }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Custom Prompt Field
                    OutlinedTextField(
                        value = customRequest,
                        onValueChange = { customRequest = it },
                        label = { Text("Special requirements? (e.g., 'all black', 'boho style')") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 2
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onSuggestClick(occasion, weather, comfort, customRequest) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isStyling
                    ) {
                        if (isStyling) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Style Me")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (outfits.isEmpty() && !isStyling) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("Tap 'Style Me' to see suggestions", color = Color.Gray)
                }
            }
        } else {
            items(outfits) { outfit ->
                OutfitCard(outfit, onSave = { onSaveOutfit(outfit) })
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ParameterSelector(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        LazyRow(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(options) { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text(option) },
                    shape = CircleShape
                )
            }
        }
    }
}

@Composable
fun OutfitCard(outfit: Outfit, onSave: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(outfit.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onSave) {
                    Icon(Icons.Default.BookmarkBorder, contentDescription = "Save Outfit")
                }
            }
            Text(outfit.note, style = MaterialTheme.typography.bodyMedium, color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items(outfit.items) { item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = item.imagePath,
                            contentDescription = null,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(item.subCategory ?: item.category, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}
