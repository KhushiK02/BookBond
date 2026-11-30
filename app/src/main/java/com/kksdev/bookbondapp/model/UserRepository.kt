package com.kksdev.bookbondapp.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val usersRef = FirebaseDatabase.getInstance().getReference("users")

    // Who is logged in? Returns null if nobody is.
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    // Reads users/<uid> ONE time.
    // Success(user)  -> the node exists, here is the data
    // Success(null)  -> the node does not exist yet (brand-new user)
    // Failure(error) -> the read itself failed (no internet, permission denied...)
    suspend fun getUserProfile(uid: String): Result<User?> {
        return try {
            val snapshot = usersRef.child(uid).get().await()
            val user = snapshot.getValue(User::class.java)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
    }

    // Reads the whole "users" node ONE time
    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            val snapshot = usersRef.get().await()
            val users = snapshot.children.mapNotNull { child ->
                try {
                    child.getValue(User::class.java)
                } catch (e: Exception) {
                    null      // skip a broken record instead of failing the whole list
                }
            }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}