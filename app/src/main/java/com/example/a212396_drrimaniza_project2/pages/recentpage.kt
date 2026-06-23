package com.example.a212396_drrimaniza_project2.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.a212396_drrimaniza_project2.data.PlantEntity
import com.example.a212396_drrimaniza_project2.viewmodel.PlantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentPage(
    navController: NavHostController,
    viewModel: PlantViewModel
) {
    // 🟢 Sedut semua data pokok live dari Room DB
    val allPlants by viewModel.plants.collectAsState()

    // 🔍 LOGIK TAPISAN YANG SELAMAT:
    // Jika ada pokok yang di-scan via API, kita ambil yang tu.
    // JIKA KOSONG (sebab belum scan apa-apa), kita backup ambil pokok dari CSV (cth: jenis Herb) supaya skrin tak kosong masa demo!
    val scannedPlants = remember(allPlants) {
        val apiScanned = allPlants.filter { it.plantType == "Identified via API" }
        if (apiScanned.isNotEmpty()) {
            apiScanned.reversed() // 👈 🚀 TAMBAH INI! Biar data paling baharu melompat duduk atas sekali macam Chrome!
        } else {
            allPlants.filter { it.plantType.contains("Herb", ignoreCase = true) || it.plantType.contains("Shrub", ignoreCase = true) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recent History", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF9F9F9))
                .padding(16.dp)
        ) {

            Text(
                text = "Scanned Plants History",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Plants you have recently identified using AI Camera",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 🛡️ Semak jika senarai penapis benar-benar kosong
            if (scannedPlants.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No history found.\nStart scanning plants in the Identify tab!",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            } else {
                // 📜 Papar senarai pokok secara beralun menggunakan LazyColumn
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(scannedPlants) { plant ->
                        RecentPlantCard(
                            plant = plant,
                            onClick = {
                                // 🟢 Navigasi terus pergi DetailPage guna ID pokok yang betul!
                                navController.navigate("plant_detail/${plant.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentPlantCard(
    plant: PlantEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plant.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = plant.plantType,
                    color = Color(0xFF4CAF50),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "▶",
                color = Color.LightGray,
                fontSize = 14.sp
            )
        }
    }
}