package com.example.a212396_drrimaniza_project2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212396_drrimaniza_project2.data.ProfileEntity
import com.example.a212396_drrimaniza_project2.data.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    val profile = repository.profile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun saveProfile(
        name: String,
        email: String,
        phone: String
    ) {
        viewModelScope.launch {

            repository.saveProfile(
                ProfileEntity(
                    id = 1,
                    name = name,
                    email = email,
                    phone = phone
                )
            )
        }
    }
}