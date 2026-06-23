package com.example.a212396_drrimaniza_project2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.a212396_drrimaniza_project2.data.PlantRepository
import com.example.a212396_drrimaniza_project2.data.ProfileRepository

class AppViewModelFactory(
    private val plantRepository: PlantRepository,
    private val profileRepository: ProfileRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return when {

            modelClass.isAssignableFrom(
                PlantViewModel::class.java
            ) -> {
                PlantViewModel(
                    plantRepository
                ) as T
            }

            modelClass.isAssignableFrom(
                ProfileViewModel::class.java
            ) -> {
                ProfileViewModel(
                    profileRepository
                ) as T
            }

            else -> {
                throw IllegalArgumentException(
                    "Unknown ViewModel Class"
                )
            }
        }
    }
}