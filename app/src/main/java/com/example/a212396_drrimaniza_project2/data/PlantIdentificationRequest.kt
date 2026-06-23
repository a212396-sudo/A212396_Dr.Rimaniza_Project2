package com.example.a212396_drrimaniza_project2.data

import com.google.gson.annotations.SerializedName

data class PlantIdentificationRequest(
    @SerializedName("images")
    val images: List<String>, // Sini nanti kita masukkan gambar dalam bentuk Base64 String

    @SerializedName("similar_images")
    val similarImages: Boolean = true
)