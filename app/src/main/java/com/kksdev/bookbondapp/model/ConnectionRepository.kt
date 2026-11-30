package com.kksdev.bookbondapp.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class ConnectionRepository {

    private val auth = FirebaseAuth.getInstance()
    private val rootRef = FirebaseDatabase.getInstance().reference

    private val notLoggedIn = Exception("User not logged in")

    // What is my relationship with this reader?
    suspend fun getStatus(otherId: String): Result<ConnectionStatus> {
        val myId = auth.currentUser?.uid ?: return Result.failure(notLoggedIn)
        return try {
            val status = when {
                rootRef.child("connections/$myId/$otherId").get().await().exists() ->
                    ConnectionStatus.CONNECTED
                rootRef.child("requests/$otherId/$myId").get().await().exists() ->
                    ConnectionStatus.REQUEST_SENT
                rootRef.child("requests/$myId/$otherId").get().await().exists() ->
                    ConnectionStatus.REQUEST_RECEIVED
                else -> ConnectionStatus.NONE
            }
            Result.success(status)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Writes requests/<them>/<me>
    suspend fun sendRequest(otherId: String, me: User): Result<Unit> {
        val myId = auth.currentUser?.uid ?: return Result.failure(notLoggedIn)
        return try {
            val request = ConnectionRequest(
                fromId = myId,
                fromName = me.userName,
                fromAvatar = me.selectedAvatar,
                timestamp = System.currentTimeMillis()
            )
            rootRef.child("requests/$otherId/$myId").setValue(request).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Everything under requests/<me>, newest first
    suspend fun getIncomingRequests(): Result<List<ConnectionRequest>> {
        val myId = auth.currentUser?.uid ?: return Result.failure(notLoggedIn)
        return try {
            val snapshot = rootRef.child("requests/$myId").get().await()
            val requests = snapshot.children
                .mapNotNull { it.getValue(ConnectionRequest::class.java) }
                .sortedByDescending { it.timestamp }
            Result.success(requests)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Connect both users and delete the request, all in ONE write
    suspend fun acceptRequest(senderId: String): Result<Unit> {
        val myId = auth.currentUser?.uid ?: return Result.failure(notLoggedIn)
        return try {
            val updates = mapOf<String, Any?>(
                "connections/$myId/$senderId" to true,
                "connections/$senderId/$myId" to true,
                "requests/$myId/$senderId" to null       // null = delete
            )
            rootRef.updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectRequest(senderId: String): Result<Unit> {
        val myId = auth.currentUser?.uid ?: return Result.failure(notLoggedIn)
        return try {
            rootRef.child("requests/$myId/$senderId").removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}