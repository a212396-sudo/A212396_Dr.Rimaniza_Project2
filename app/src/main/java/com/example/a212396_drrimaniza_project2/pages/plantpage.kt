package com.example.a212396_drrimaniza_project2.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.a212396_drrimaniza_project2.data.PlantEntity
import com.example.a212396_drrimaniza_project2.viewmodel.PlantViewModel
import com.example.compose.AppTheme



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantPage(
    viewmodel: PlantViewModel,
    navController: NavHostController
) {


    var searchQuery by remember { mutableStateOf("") }
    var plantType by remember { mutableStateOf("") }
    var leafType by remember { mutableStateOf("") }
    var flowerType by remember { mutableStateOf("") }
    var fruitType by remember { mutableStateOf("") }
    var habitatType by remember { mutableStateOf("") }

    var applyFilter by remember { mutableStateOf(false) }

    var showFilter by remember { mutableStateOf(false) }

    // ✅ FROM ROOM (THIS IS THE FIX)
    val allPlants by viewmodel.plants.collectAsState()

    val sortedPlants = allPlants
        .filter { plant ->

            if (!applyFilter && showFilter) {
                return@filter true // show all before apply
            }

            val matchSearch =
                plant.name.contains(searchQuery, ignoreCase = true)

            val matchType =
                plantType.isBlank() || plant.plantType == plantType

            val matchLeaf =
                leafType.isBlank() || plant.leafType == leafType

            val matchFlower =
                flowerType.isBlank() || plant.flowerType == flowerType

            val matchFruit =
                fruitType.isBlank() || plant.fruitType == fruitType

            val matchHabitat =
                habitatType.isBlank() || plant.habitat == habitatType

            matchSearch &&
                    matchType &&
                    matchLeaf &&
                    matchFlower &&
                    matchFruit &&
                    matchHabitat
        }
        .sortedBy { it.name }





    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text(
                text = "Plant Identification",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search plant...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(20.dp)
            )

            Spacer(Modifier.height(16.dp))
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = { showFilter = !showFilter },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Filter Plant", modifier = Modifier.weight(1f))
                    Text(if (showFilter) "▲" else "▼")
                }
            }
        }

        if (showFilter) {

            item {

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Button(
                        onClick = {
                            applyFilter = true
                            showFilter = false
                        }
                    ) {
                        Text("Apply")
                    }

                    OutlinedButton(
                        onClick = {
                            searchQuery = ""
                            plantType = ""
                            leafType = ""
                            flowerType = ""
                            fruitType = ""
                            habitatType = ""
                            applyFilter = false
                        }
                    ) {
                        Text("Reset")
                    }
                }
            }

            item {
                Text("Step 1: Plant Type", fontWeight = FontWeight.Bold)
                val options = listOf("Tree", "Shrub", "Herb", "Palm", "Climber", "Fern")

                options.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = plantType == option,
                            onClick = { plantType = option }
                        )
                        Text(option)
                    }
                }
            }

            item {
                Text("Step 2: Leaf Characteristics", fontWeight = FontWeight.Bold)
                val leaves = listOf("Simple", "Compound", "Needle-like", "Heart-shaped", "Oval", "Narrow")

                leaves.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = leafType == option,
                            onClick = { leafType = option }
                        )
                        Text(option)
                    }
                }
            }

            item {
                Text("Step 3: Flower Characteristics", fontWeight = FontWeight.Bold)
                val flowers = listOf("None", "White", "Yellow", "Red", "Purple", "Pink")

                flowers.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = flowerType == option,
                            onClick = { flowerType = option }
                        )
                        Text(option)
                    }
                }
            }

            item {
                Text("Step 4: Fruit Characteristics", fontWeight = FontWeight.Bold)
                val fruits = listOf("None", "Berry", "Capsule", "Pod", "Nut", "Fleshy")

                fruits.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = fruitType == option,
                            onClick = { fruitType = option }
                        )
                        Text(option)
                    }
                }
            }

            item {
                Text("Step 5: Habitat", fontWeight = FontWeight.Bold)
                val habitats = listOf("Forest", "Urban", "Garden", "River", "Coastal", "Wetland")

                habitats.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = habitatType == option,
                            onClick = { habitatType = option }
                        )
                        Text(option)
                    }
                }
            }
        }

        item {
            Text(
                text = "All Plants (A-Z)",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }


        items(sortedPlants) { plant ->
            PlantItemCard(
                plant = plant,
                onClick = { navController.navigate("plant_detail/${plant.id}") }
            )
        }
    }
}

@Composable
fun PlantItemCard(plant: PlantEntity, onClick: () -> Unit) {

    val context = LocalContext.current

    val imageRes = remember(plant.imageUrl) {
        context.resources.getIdentifier(
            plant.imageUrl,
            "drawable",
            context.packageName
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 🛡️ JALAN SELAMAT: Check dulu gambar wujud atau tidak dalam drawable
            if (imageRes != 0) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = plant.name,
                    modifier = Modifier.size(70.dp)
                )
            } else {
                // 🔘 Kotak placeholder kelabu kalau gambar tak wujud (Bagi mengelakkan crash)
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(Color.LightGray, shape = RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No Image", fontSize = 10.sp, color = Color.DarkGray)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text(plant.name, fontWeight = FontWeight.Bold)
                Text(plant.scientificName, color = Color.Gray)
                Text(plant.plantType, color = Color(0xFF4CAF50))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlantPagePreview() {
    AppTheme {
        PlantPage(
            viewmodel = androidx.lifecycle.viewmodel.compose.viewModel(),
            navController = rememberNavController()
        )
    }
}