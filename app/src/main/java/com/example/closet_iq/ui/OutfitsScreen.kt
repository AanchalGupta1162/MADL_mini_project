package com.example.closet_iq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.closet_iq.data.ClothingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitsScreen(
    outfits: List<Outfit>,
    allItems: List<ClothingItem>,
    onCreateOutfit: (String, List<ClothingItem>, String) -> Unit,
    onDeleteOutfit: (Int) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Create Outfit") }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Your Lookbook", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            if (outfits.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No saved outfits yet. Create one or ask the AI!", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(outfits) { outfit ->
                        OutfitCard(outfit, onSave = { /* Not needed here */ }, onDelete = { onDeleteOutfit(outfit.id) })
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateOutfitDialog(
            allItems = allItems,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, items ->
                onCreateOutfit(name, items, "Manually created")
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun CreateOutfitDialog(
    allItems: List<ClothingItem>,
    onDismiss: () -> Unit,
    onConfirm: (String, List<ClothingItem>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val selectedItems = remember { mutableStateListOf<ClothingItem>() }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("New Outfit", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Outfit Name") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                )
                Text("Select Items", style = MaterialTheme.typography.labelMedium)
                LazyRow(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allItems) { item ->
                        val isSelected = selectedItems.contains(item)
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable {
                                    if (isSelected) selectedItems.remove(item) else selectedItems.add(item)
                                }
                                .padding(if (isSelected) 4.dp else 0.dp)
                        ) {
                            AsyncImage(
                                model = item.imagePath,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onConfirm(name, selectedItems.toList()) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank() && selectedItems.isNotEmpty()
                ) {
                    Text("Save Outfit")
                }
            }
        }
    }
}

// Reuse the OutfitCard from Stylist but with a delete option
@Composable
fun OutfitCard(outfit: Outfit, onSave: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(outfit.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Red)
                }
            }
            Text(outfit.note, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            LazyRow(modifier = Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(outfit.items) { item ->
                    AsyncImage(
                        model = item.imagePath,
                        contentDescription = null,
                        modifier = Modifier.size(90.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}
