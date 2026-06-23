package com.example.a212396_drrimaniza_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(

    @PrimaryKey
    val id: Int = 1,

    val name: String,

    val email: String,

    val phone: String
)