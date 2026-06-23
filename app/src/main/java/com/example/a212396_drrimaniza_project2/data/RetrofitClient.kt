package com.example.a212396_drrimaniza_project2.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val api: PlantApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.plant.id/v3/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PlantApi::class.java)
    }
}