package com.example.a212396_drrimaniza_project2.data

import com.google.firebase.firestore.FirebaseFirestore

class PlantCommentRepository {

    private val db = FirebaseFirestore.getInstance()
    private val ref = db.collection("plant_comments")

    fun addComment(comment: PlantComment) {
        ref.add(comment)
    }

    fun getCommentsByPlant(
        plantName: String,
        onResult: (List<PlantComment>) -> Unit
    ) {
        ref.whereEqualTo("plantName", plantName)
            .addSnapshotListener { snapshot, _ ->

                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(PlantComment::class.java)
                } ?: emptyList()

                onResult(list)
            }
    }
}