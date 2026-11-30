package com.kksdev.bookbondapp.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class CreateProfileRepository {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("users")

    fun saveProfile(user: User, onResult: (Boolean, String) -> Unit) {

        // 1. Who is logged in?
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onResult(false, "User not logged in")
            return
        }

        // 2. List ONLY the profile fields, so genres and books are not touched
        val updates = mapOf<String, Any?>(
            "id" to uid,
            "emailId" to auth.currentUser?.email,
            "userName" to user.userName,
            "dob" to user.dob,
            "bio" to user.bio,
            "selectedAvatar" to user.selectedAvatar
        )

// 3. Update just those fields at users/<uid>
        database.child(uid).updateChildren(updates)
            .addOnSuccessListener {
                onResult(true, "Your profile has been saved")
            }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "Something went wrong")
            }
    }

    fun saveGenres(genres: List<String>, onResult: (Boolean, String) -> Unit) {

        val uid = auth.currentUser?.uid

        if (uid == null) {
            onResult(false, "User not logged in")
            return
        }

        database.child(uid).child("selectedGenres").setValue(genres)
            .addOnSuccessListener {
                onResult(true, "Genres saved")
            }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "Could not save genres")
            }
    }

    fun saveBooks(books: Map<String, Books>, onResult: (Boolean, String) -> Unit)  {

        val uid = auth.currentUser?.uid

        if (uid == null) {
            onResult(false, "User not logged in")
            return
        }

        database.child(uid).child("selectedBooks").setValue(books)
            .addOnSuccessListener {
                onResult(true, "Books saved")
            }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "Could not save books")
            }
    }


}