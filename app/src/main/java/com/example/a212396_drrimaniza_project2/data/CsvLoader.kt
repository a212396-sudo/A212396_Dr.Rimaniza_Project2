package com.example.a212396_drrimaniza_project2.data

import android.content.Context
import com.example.a212396_drrimaniza_project2.R

object CsvLoader {

    fun loadPlants(context: Context): List<PlantEntity> {

        val plants = mutableListOf<PlantEntity>()

        val inputStream = context.resources.openRawResource(R.raw.plants)

        inputStream.bufferedReader().useLines { lines ->

            lines.drop(1).forEach { line ->

                val data = line.split(",")

                if (data.size >= 10) {

                    plants.add(
                        PlantEntity(
                            id = data[0].toInt(),
                            name = data[1],
                            scientificName = data[2],
                            plantType = data[3],
                            leafType = data[4],
                            flowerType = data[5],
                            fruitType = data[6],
                            habitat = data[7],
                            imageUrl = data[8],
                            apiName = data[9]
                        )
                    )
                }
            }
        }

        return plants
    }
}