package com.example.a212396_drrimaniza_project2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212396_drrimaniza_project2.data.PlantEntity
import com.example.a212396_drrimaniza_project2.data.PlantRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlantViewModel(
    private val repository: PlantRepository
) : ViewModel() {

    // Converts the local database Flow into a state-sharing Hot Flow for Jetpack Compose UI
    val plants = repository.allPlants
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addPlant(
        id: Int,
        name: String,
        scientificName: String,
        plantType: String,
        leafType: String,
        flowerType: String,
        fruitType: String,
        habitat: String,
        imageUrl: String = "",
        apiName: String = ""
    ) {
        viewModelScope.launch {
            repository.insertPlants(
                listOf(
                    PlantEntity(
                        id = id,
                        name = name,
                        scientificName = scientificName,
                        plantType = plantType,
                        leafType = leafType,
                        flowerType = flowerType,
                        fruitType = fruitType,
                        habitat = habitat,
                        imageUrl = imageUrl,
                        apiName = apiName,
                        description = "",
                        lastViewedTime = null
                    )
                )
            )
        }
    }

    fun updatePlant(plant: PlantEntity) {
        viewModelScope.launch {
            repository.updatePlant(plant)
        }
    }

    fun deletePlant(plant: PlantEntity) {
        viewModelScope.launch {
            repository.deletePlant(plant)
        }
    }

    fun updateDescription(plantId: Int, newDesc: String) {
        viewModelScope.launch {
            repository.updateDescription(plantId, newDesc)
        }
    }

    // 🚀 INTEGRATION: CAMERA SENSOR + RETROFIT API + ROOM DATABASE
    fun identifyAndSavePlant(
        imageBytes: ByteArray,
        onSuccess: (PlantEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // 1. Call Plant.id API endpoint via Retrofit
                val response = repository.getPlantIdentification(imageBytes)

                // 2. Extract the first result classification (highest probability)
                val topSuggestion = response.result?.classification?.suggestions?.firstOrNull()

                if (topSuggestion != null) {
                    val apiPlantName = topSuggestion.name

                    // 🚀 ADJUSTMENT PRO: Generate a unique ID using system timestamp since autoGenerate=false
                    val uniqueId = (System.currentTimeMillis() % 100000000).toInt()

                    // 3. Construct a new PlantEntity object to save into Room DB with full features
                    val newPlant = PlantEntity(
                        id = uniqueId,
                        name = apiPlantName,
                        scientificName = "Pending update...",
                        plantType = "Identified via API",
                        leafType = "",
                        flowerType = "",
                        fruitType = "",
                        habitat = "",
                        imageUrl = "",
                        apiName = apiPlantName,
                        description = "",
                        lastViewedTime = System.currentTimeMillis() // Automatically adds to Recent history upon scanning
                    )

                    // 4. Save to local Room Database (RecentPage will automatically refresh)
                    repository.insertPlants(listOf(newPlant))

                    // 5. Notify UI layer that operation was successful to trigger navigation
                    onSuccess(newPlant)

                } else {
                    onError("Plant.id could not identify this image. Please try again.")
                }
            } catch (e: Exception) {
                // Catches network loss, timeouts, or API service connection failures
                onError("Failed to connect to API service: ${e.localizedMessage}")
            }
        }
    }

    // 🚀 PRO HISTORY FEATURE: Update timestamp when an existing plant is clicked/viewed
    fun markPlantAsViewed(plant: PlantEntity) {
        viewModelScope.launch {
            val updatedPlant = plant.copy(lastViewedTime = System.currentTimeMillis())
            repository.updatePlant(updatedPlant)
        }
    }

    // 🚀 CROWDSOURCING: SYNC DESCRIPTION TO LOCAL ROOM & GLOBAL FIRESTORE CLOUD
    fun updatePlantDescriptionGlobally(plantId: Int, plantName: String, newDesc: String, userEmail: String) {
        viewModelScope.launch {
            // 1. Update the local Room database instance
            repository.updateDescription(plantId, newDesc)

            // 2. Upload the changes to Firebase Firestore collection for other users
            repository.updateDescriptionToFirebase(plantId, plantName, newDesc, userEmail)
        }
    }
}