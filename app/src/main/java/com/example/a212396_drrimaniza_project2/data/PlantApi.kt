package com.example.a212396_drrimaniza_project2.data

import okhttp3.MultipartBody
import retrofit2.http.*

interface PlantApi {

    @Multipart
    @POST("identification")
    suspend fun identifyPlant(
        @Header("Api-Key") apiKey: String,
        @Part images: MultipartBody.Part
    ): PlantResponse
}