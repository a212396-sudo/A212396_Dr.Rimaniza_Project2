package com.example.a212396_drrimaniza_project2.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.a212396_drrimaniza_project2.viewmodel.PlantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPage(
    plantId: Int?,
    viewModel: PlantViewModel,
    navController: NavHostController,
    contributorEmail: String = "community_contributor@aboutgreen.com" // 🚀 Ditambah untuk align dengan keperluan Repository/ViewModel (Boleh diganti dengan e-mel user sebenar nanti)
) {
    val plants by viewModel.plants.collectAsState()
    val context = LocalContext.current

    // 1. Cari data tumbuhan berdasarkan plantId
    val plant = remember(plantId, plants) {
        plantId?.let { id ->
            plants.find { it.id == id }
        }
    }

    // Trigger simpan sejarah (Recent View) secara automatik sekali sahaja apabila page dibuka & data sedia ada
    LaunchedEffect(plant) {
        plant?.let {
            viewModel.markPlantAsViewed(it)
        }
    }

    var description by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }

    // 3. Set nilai initial description daripada local Room jika Firestore belum bagi data
    LaunchedEffect(plant) {
        if (plant != null && description.isBlank()) {
            description = plant.description ?: ""
        }
    }

    // 4. 📡 LIVE LISTENER FROM FIREBASE FIRESTORE (DisposableEffect)
    DisposableEffect(plantId) {
        var listenerRegistration: com.google.firebase.firestore.ListenerRegistration? = null

        if (plantId != null) {
            listenerRegistration = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("plant_descriptions")
                .document(plantId.toString())
                .addSnapshotListener { snapshot, error ->
                    if (snapshot != null && snapshot.exists()) {
                        val firebaseDesc = snapshot.getString("description") ?: ""
                        if (firebaseDesc.isNotBlank()) {
                            // Update UI state secara langsung
                            description = firebaseDesc
                            // Seterusnya selaraskan update ke local Room DB di background
                            viewModel.updateDescription(plantId, firebaseDesc)
                        }
                    }
                }
        }

        // 🛑 AUTOMATIK OFF LISTENER: Bila user 'Back' atau tukar page, listener ditutup!
        onDispose {
            listenerRegistration?.remove()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = plant?.name ?: "Plant Detail",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = plant?.scientificName ?: "",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontStyle = FontStyle.Italic
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (plant == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Plant not found")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF6F6F6))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 🌿 HEADER IMAGE
            val imageRes = context.resources.getIdentifier(
                plant.imageUrl,
                "drawable",
                context.packageName
            )

            if (imageRes != 0) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = plant.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Image not found")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = plant.name,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = plant.scientificName,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = Color.LightGray)

            // 🌿 INFO SECTION
            WikiSection("Plant Type", plant.plantType)
            WikiSection("Leaf Type", plant.leafType)
            WikiSection("Flower", plant.flowerType)
            WikiSection("Fruit", plant.fruitType)
            WikiSection("Habitat", plant.habitat)

            HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
            Spacer(modifier = Modifier.height(12.dp))

            // 📝 CROWDSOURCED INSIGHTS SECTION (STYLE WIKIPEDIA)
            Text(
                text = "Community Insights",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (description.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFFF9F9F9),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(14.dp)
                        ) {
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black,
                                lineHeight = 20.sp
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No crowdsourced insights available yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                            Text(
                                text = "Help improve this wiki by contributing!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { isEditing = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Wiki",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (description.isBlank()) "Contribute Information" else "Edit / Expand Info",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // 📢 DIALOG EDIT POP-UP WIKIPEDIA
    if (isEditing && plant != null) {
        var tempDescription by remember { mutableStateOf(description) }

        AlertDialog(
            onDismissRequest = { isEditing = false },
            title = {
                Text(
                    text = if (description.isBlank()) "Contribute to AboutGreen" else "Edit This Page",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = tempDescription,
                    onValueChange = { tempDescription = it },
                    label = { Text("Update plant details or community findings...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        // 🚀 ALIGNED CALL: Membawa parameter e-mel dinamik masuk ke ViewModel & Firestore
                        viewModel.updatePlantDescriptionGlobally(
                            plantId = plant.id,
                            plantName = plant.name,
                            newDesc = tempDescription,
                            userEmail = contributorEmail
                        )
                        description = tempDescription
                        isEditing = false
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditing = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun WikiSection(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.4f),
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            fontSize = 14.sp
        )
        Text(
            text = value,
            modifier = Modifier.weight(0.6f),
            fontSize = 14.sp,
            color = Color.Black
        )
    }
}
