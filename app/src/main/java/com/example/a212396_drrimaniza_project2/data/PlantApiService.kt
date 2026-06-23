package com.example.a212396_drrimaniza_project2.data

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface PlantApiService {

    // Tukar ke endpoint v3 yang betul dan gunakan @Body JSON
    @POST("v3/identification")
    suspend fun identifyPlant(
        @Header("Api-Key") apiKey: String, // Pancing API Key kau kat sini
        @Body request: PlantIdentificationRequest // Hantar data gambar dalam bentuk JSON
    ): PlantResponse
}