package com.example.closet_iq

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.closet_iq.data.AiService
import com.example.closet_iq.data.ClosetDatabase
import com.example.closet_iq.data.UserProfile
import com.example.closet_iq.ui.*
import com.example.closet_iq.ui.theme.Closet_IQTheme
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val db = ClosetDatabase.getDatabase(this)
        val aiService = AiService(apiKey = "AIzaSyD7_X4uyVs0RcqZsiojyjL5u4Z5znk_h_c")
        val viewModelFactory = ClosetViewModelFactory(db.clothingDao(), aiService)

        setContent {
            val viewModel: ClosetViewModel = viewModel(factory = viewModelFactory)
            val profileState by viewModel.userProfile.collectAsState(initial = UserProfile())
            
            val isDarkMode = profileState?.isDarkMode ?: isSystemInDarkTheme()

            Closet_IQTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                var isLoggedIn by remember { mutableStateOf(Firebase.auth.currentUser != null) }

                if (!isLoggedIn) {
                    LoginScreen(onLoginSuccess = { isLoggedIn = true })
                } else {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    val draftItem by viewModel.draftItem.collectAsState()
                    val collections by viewModel.allCollections.collectAsState(initial = emptyList())

                    // If there's a draft item, show the Edit screen immediately
                    if (draftItem != null) {
                        EditItemScreen(
                            item = draftItem!!,
                            collections = collections,
                            onSave = { updated -> 
                                viewModel.saveDraftItem(updated)
                                // After saving, ensure we are on the wardrobe screen
                                navController.navigate("wardrobe") {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            onCancel = { viewModel.cancelDraft() }
                        )
                    } else {
                        Scaffold(
                            topBar = {
                                CenterAlignedTopAppBar(
                                    title = { 
                                        Text(
                                            "CLOSET IQ", 
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Light,
                                                letterSpacing = 4.sp
                                            )
                                        ) 
                                    },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.background,
                                        titleContentColor = MaterialTheme.colorScheme.onBackground
                                    )
                                )
                            },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.background,
                                    tonalElevation = 0.dp
                                ) {
                                    val navItems = listOf(
                                        NavigationItem("home", "Home", Icons.Default.Home),
                                        NavigationItem("wardrobe", "Closet", Icons.Default.Checkroom),
                                        NavigationItem("stylist", "Stylist", Icons.Outlined.Lightbulb),
                                        NavigationItem("outfits", "Lookbook", Icons.Default.CollectionsBookmark),
                                        NavigationItem("profile", "Profile", Icons.Default.Person)
                                    )
                                    
                                    navItems.forEach { item ->
                                        NavigationBarItem(
                                            icon = { Icon(item.icon, contentDescription = null) },
                                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                                            onClick = {
                                                navController.navigate(item.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                indicatorColor = Color.Transparent
                                            )
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            NavHost(
                                navController = navController,
                                startDestination = "home",
                                modifier = Modifier.padding(innerPadding)
                            ) {
                                composable("home") {
                                    val items by viewModel.allItems.collectAsState(initial = emptyList())
                                    HomeScreen(
                                        recentItems = items,
                                        onScanClick = { navController.navigate("camera") },
                                        onStylistClick = { navController.navigate("stylist") }
                                    )
                                }
                                composable("wardrobe") {
                                    val items by viewModel.allItems.collectAsState(initial = emptyList())
                                    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
                                    WardrobeScreen(
                                        items = items,
                                        isAnalyzing = isAnalyzing,
                                        onAddItemClick = { navController.navigate("camera") },
                                        onDeleteItem = { viewModel.deleteItem(it) }
                                    )
                                }
                                composable("stylist") {
                                    val outfits by viewModel.suggestedOutfits.collectAsState()
                                    val isStyling by viewModel.isStyling.collectAsState()
                                    val profile by viewModel.userProfile.collectAsState(initial = UserProfile())
                                    StylistScreen(
                                        outfits = outfits,
                                        isStyling = isStyling,
                                        onSuggestClick = { occasion, weather, comfort, prompt ->
                                            viewModel.getOutfitSuggestions(occasion, weather, comfort, prompt)
                                        },
                                        onSaveOutfit = { viewModel.saveOutfit(it) }
                                    )
                                }
                                composable("outfits") {
                                    val savedOutfits by viewModel.savedOutfits.collectAsState()
                                    val allItems by viewModel.allItems.collectAsState(initial = emptyList())
                                    OutfitsScreen(
                                        outfits = savedOutfits,
                                        allItems = allItems,
                                        onCreateOutfit = { name, items, note ->
                                            viewModel.createManualOutfit(name, items, note)
                                        },
                                        onDeleteOutfit = { viewModel.deleteSavedOutfit(it) }
                                    )
                                }
                                composable("camera") {
                                    CameraPermissionWrapper {
                                        CameraScreen { bitmap, path ->
                                            viewModel.addClothingItem(bitmap, path)
                                            // Navigate to wardrobe immediately so user sees the analysis animation
                                            navController.navigate("wardrobe") {
                                                popUpTo("home") { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                }
                                composable("profile") {
                                    ProfileScreen(
                                        profile = profileState ?: UserProfile(),
                                        onProfileSave = { viewModel.updateUserProfile(it) },
                                        onLogout = { isLoggedIn = false }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun CameraPermissionWrapper(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    if (hasPermission) {
        content()
    } else {
        Box(modifier = Modifier.padding(16.dp)) {
            Text("Camera permission is required to scan clothing.")
        }
    }
}
