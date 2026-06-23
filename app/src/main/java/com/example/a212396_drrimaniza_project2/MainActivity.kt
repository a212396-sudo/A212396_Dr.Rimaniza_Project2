package com.example.a212396_drrimaniza_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.a212396_drrimaniza_project2.data.AppDatabase
import com.example.a212396_drrimaniza_project2.data.CsvLoader
import com.example.a212396_drrimaniza_project2.data.PlantRepository
import com.example.a212396_drrimaniza_project2.data.ProfileRepository
import com.example.a212396_drrimaniza_project2.data.RetrofitInstance
import com.example.a212396_drrimaniza_project2.pages.DetailPage
import com.example.a212396_drrimaniza_project2.pages.FavouritePage
import com.example.a212396_drrimaniza_project2.pages.HomePage
import com.example.a212396_drrimaniza_project2.pages.PlantPage
import com.example.a212396_drrimaniza_project2.pages.ProfilePage
import com.example.a212396_drrimaniza_project2.pages.RecentPage
import com.example.a212396_drrimaniza_project2.pages.ScannerPage
import com.example.a212396_drrimaniza_project2.pages.SearchPage
import com.example.a212396_drrimaniza_project2.viewmodel.AppViewModelFactory
import com.example.a212396_drrimaniza_project2.viewmodel.PlantViewModel
import com.example.a212396_drrimaniza_project2.viewmodel.ProfileViewModel
import com.example.compose.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)

    // 1. Ambil api instance daripada RetrofitInstance
    val plantApiService = RetrofitInstance.api

    // 2. Setup Factory dengan menghantar KEDUA-DUA apiService dan plantDao
    val factory = AppViewModelFactory(
        plantRepository = PlantRepository(
            apiService = plantApiService,
            plantDao = database.plantDao()
        ),
        profileRepository = ProfileRepository(database.profileDao())
    )

    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val plantViewModel: PlantViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Database pre-population dari CSV loader
    LaunchedEffect(Unit) {
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            try {
                val plants = CsvLoader.loadPlants(context)
                val count = database.plantDao().getCount()

                if (count == 0) {
                    database.plantDao().insertPlants(plants)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                // Home Item
                NavigationBarItem(
                    selected = currentRoute == "home",
                    onClick = {
                        navController.navigate("home") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )

                // Search Item
                NavigationBarItem(
                    selected = currentRoute == "search",
                    onClick = {
                        navController.navigate("search") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text("Search") }
                )

                // Plant Identification Item
                NavigationBarItem(
                    selected = currentRoute == "plant",
                    onClick = {
                        navController.navigate("plant") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.LocalFlorist, contentDescription = "Plant") },
                    label = { Text("Identify") }
                )

                // Profile Item
                NavigationBarItem(
                    selected = currentRoute == "profile",
                    onClick = {
                        navController.navigate("profile") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {

            composable("home") {
                HomePage()
            }

            // 🛠️ DIBAIKI: Sekarang SearchPage dah terima plantViewModel dengan betul!
            composable("search") {
                SearchPage(
                    navController = navController,
                    viewModel = plantViewModel
                )
            }

            composable("plant") {
                PlantPage(plantViewModel, navController)
            }

            composable("profile") {
                ProfilePage(profileViewModel, navController)
            }

            composable("scanner") {
                ScannerPage(navController)
            }

            composable("favourite") {
                FavouritePage(
                    navController = navController,
                    onClickPlant = { /* optional */ }
                )
            }

            composable("recent") {
                RecentPage(
                    navController = navController,
                    viewModel = plantViewModel
                )
            }

            composable("plant_detail/{plantId}") { backStackEntry ->
                val plantId = backStackEntry.arguments
                    ?.getString("plantId")
                    ?.toIntOrNull()

                DetailPage(
                    plantId = plantId,
                    viewModel = plantViewModel,
                    navController = navController
                )
            }
        }
    }
}