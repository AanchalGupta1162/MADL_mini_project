package com.example.closet_iq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.closet_iq.data.ClothingItem
import com.example.closet_iq.data.Collection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditItemScreen(
    item: ClothingItem,
    collections: List<Collection>, // Pass collections list
    onSave: (ClothingItem) -> Unit,
    onCancel: () -> Unit
) {
    var category by remember { mutableStateOf(item.category) }
    var subCategory by remember { mutableStateOf(item.subCategory ?: "") }
    var color by remember { mutableStateOf(item.color ?: "") }
    var tags by remember { mutableStateOf(item.tags ?: "") }
    var selectedCollectionId by remember { mutableStateOf(item.collectionId) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Confirm Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        onSave(item.copy(
                            category = category.takeIf { it.isNotBlank() } ?: "Uncategorized", 
                            subCategory = subCategory, 
                            color = color, 
                            tags = tags,
                            collectionId = selectedCollectionId
                        ))
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Save", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = item.imagePath,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Collection Selector
                Text("Add to Collection", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(collections) { collection ->
                        FilterChip(
                            selected = selectedCollectionId == collection.id,
                            onClick = { 
                                selectedCollectionId = if (selectedCollectionId == collection.id) null else collection.id 
                                // Auto-fill category if collection is selected
                                if (selectedCollectionId != null) category = collection.name
                            },
                            label = { Text("${collection.icon ?: ""} ${collection.name}") }
                        )
                    }
                }

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                
                OutlinedTextField(
                    value = subCategory,
                    onValueChange = { subCategory = it },
                    label = { Text("Type (e.g. Hoodie, Jeans)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                
                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("Color") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { onSave(item.copy(
                    category = category.takeIf { it.isNotBlank() } ?: "Uncategorized", 
                    subCategory = subCategory, 
                    color = color, 
                    tags = tags,
                    collectionId = selectedCollectionId
                )) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Add to Wardrobe")
            }
        }
    }
}
