package com.example.a212396_drrimaniza_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class PlantEntity(

    @PrimaryKey val id: Int,
    val name: String,
    val scientificName: String,
    val plantType: String,
    val leafType: String,
    val flowerType: String,
    val fruitType: String,
    val habitat: String,
    val imageUrl: String,
    val apiName: String,
    val description: String? = null,
    val lastViewedTime: Long? = null
)