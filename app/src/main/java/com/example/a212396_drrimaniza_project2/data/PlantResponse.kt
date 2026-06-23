package com.example.a212396_drrimaniza_project2.data

data class PlantResponse(
    val result: Result?
)

data class Result(
    val classification: Classification?
)

data class Classification(
    val suggestions: List<Suggestion>?
)

data class Suggestion(
    val name: String,
    val probability: Double
)