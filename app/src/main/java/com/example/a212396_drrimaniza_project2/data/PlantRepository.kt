package com.example.a212396_drrimaniza_project2.data

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.flow.Flow
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

class PlantRepository(
    private val apiService: PlantApiService,
    private val plantDao: PlantDao
) {
    private val firestore = FirebaseFirestore.getInstance()

    // 🔑 Kekalkan API_KEY asal kau yang betul ni
    private val API_KEY = "live_fSyblLtBW54TV2rOy11111111O9sAWqz"

    // ----------------------------------------------------------------
    // ☁️ FIREBASE PILLAR (Fungsi Global Komuniti - Wikipedia Style)
    // ----------------------------------------------------------------

    // Mengemaskini description baharu ke Firebase Firestore secara RATA (Flat Structure)
    fun updateDescriptionToFirebase(plantId: Int, plantName: String, newDesc: String, contributorEmail: String) {
        val data = hashMapOf(
            "plantId" to plantId,
            "plantName" to plantName,
            "description" to newDesc,
            "updatedBy" to contributorEmail,
            "timestamp" to FieldValue.serverTimestamp() // 🚀 Menggunakan ServerTimestamp global supaya sinkronisasi masa adil untuk semua zon waktu
        )

        // 📝 Taktik Wikipedia: Simpan/Overwrite terus pada dokumen ID pokok tersebut
        firestore.collection("plant_descriptions")
            .document(plantId.toString())
            .set(data)
            .addOnSuccessListener {
                Log.d("FirebaseSuccess", "Repository: Pokok $plantName (ID: $plantId) berjaya dikemaskini ala Wikipedia!")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseError", "Repository: Gagal hantar ke Firestore", e)
            }
    }

    // ----------------------------------------------------------------
    // 🌐 1. RETROFIT API (PLANT.ID) PILLAR
    // ----------------------------------------------------------------

    suspend fun getPlantIdentification(imageBytes: ByteArray): PlantResponse {
        val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
        val request = PlantIdentificationRequest(images = listOf(base64Image))
        return apiService.identifyPlant(API_KEY, request)
    }

    // ----------------------------------------------------------------
    // 💾 2. ROOM DATABASE PILLAR
    // ----------------------------------------------------------------

    // Ambil semua data pokok dari local DB
    val allPlants: Flow<List<PlantEntity>> = plantDao.getAllPlants()

    suspend fun insertPlants(plants: List<PlantEntity>) {
        plantDao.insertPlants(plants)
    }

    suspend fun updatePlant(plant: PlantEntity) {
        plantDao.updatePlant(plant)
    }

    suspend fun deletePlant(plant: PlantEntity) {
        plantDao.deletePlant(plant)
    }

    // Kemaskini local Room DB
    suspend fun updateDescription(plantId: Int, newDesc: String) {
        plantDao.updateDescription(plantId, newDesc)
    }
}