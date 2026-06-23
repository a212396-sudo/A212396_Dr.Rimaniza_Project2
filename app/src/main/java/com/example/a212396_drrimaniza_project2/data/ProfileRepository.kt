package com.example.a212396_drrimaniza_project2.data

class ProfileRepository(
    private val profileDao: ProfileDao
) {

    val profile = profileDao.getProfile()

    suspend fun saveProfile(
        profile: ProfileEntity
    ) {
        profileDao.saveProfile(profile)
    }
}