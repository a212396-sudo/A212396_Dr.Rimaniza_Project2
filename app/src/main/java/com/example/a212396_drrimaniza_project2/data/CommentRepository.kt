package com.example.a212396_drrimaniza_project2.data

import com.google.firebase.firestore.FirebaseFirestore

class CommentRepository {

    private val db = FirebaseFirestore.getInstance()
    private val ref = db.collection("comments")

    fun addComment(comment: Comment) {
        ref.add(comment)
    }

    fun getComments(onResult: (List<Comment>) -> Unit) {
        ref.orderBy("timestamp")
            .addSnapshotListener { snapshot, _ ->

                val list = snapshot?.documents?.mapNotNull {
                    it.toObject(Comment::class.java)
                } ?: emptyList()

                onResult(list)
            }
    }
}