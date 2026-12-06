package com.photographygallery.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class UserProfile(
    val uid: String,
    val username: String,
    val usernameLowercase: String,
    val email: String
)

data class PhotoPost(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val photoTitle: String = "",
    val photoTitleLowercase: String = "",
    val category: String = "",
    val categoryLowercase: String = "",
    val rating: Long = 0L,
    val description: String = "",
    val photoBase64: String = "",
    val createdAt: Timestamp? = null
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): PhotoPost? {
            val uid = document.getString("uid") ?: return null
            return PhotoPost(
                id = document.id,
                uid = uid,
                username = document.getString("username") ?: "photographer",
                photoTitle = document.getString("photoTitle") ?: "",
                photoTitleLowercase = document.getString("photoTitleLowercase") ?: "",
                category = document.getString("category") ?: "",
                categoryLowercase = document.getString("categoryLowercase") ?: "",
                rating = document.getLong("rating") ?: 0L,
                description = document.getString("description") ?: "",
                photoBase64 = document.getString("photoBase64") ?: "",
                createdAt = document.getTimestamp("createdAt")
            )
        }
    }
}
