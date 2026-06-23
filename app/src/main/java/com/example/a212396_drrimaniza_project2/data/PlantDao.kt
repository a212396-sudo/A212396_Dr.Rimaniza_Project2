package com.example.a212396_drrimaniza_project2.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlants(
        plants: List<PlantEntity>
    )

    @Update
    suspend fun updatePlant(
        plant: PlantEntity
    )

    @Delete
    suspend fun deletePlant(
        plant: PlantEntity
    )

    @Query("SELECT * FROM plants")
    fun getAllPlants(): Flow<List<PlantEntity>>

    @Query("SELECT COUNT(*) FROM plants")
    suspend fun getCount(): Int

    @Query("SELECT * FROM plants WHERE id = :id LIMIT 1")
    fun getPlantById(id: Int): Flow<PlantEntity?>

    @Query("UPDATE plants SET description = :desc WHERE id = :id")
    suspend fun updateDescription(id: Int, desc: String)
}