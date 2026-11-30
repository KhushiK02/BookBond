package com.kksdev.bookbondapp.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await

class ChatRepository {

    private val auth = FirebaseAuth.getInstance()
    private val rootRef = FirebaseDatabase.getInstance().reference

    // Remembered so the listener can be removed later
    private var messagesRef: DatabaseReference? = null
    private var messagesListener: ValueEventListener? = null

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    // Same ID for both users: the two IDs in alphabetical order, joined with "_"
    fun chatIdWith(otherId: String): String? {
        val myId = auth.currentUser?.uid ?: return null
        return if (myId < otherId) "${myId}_$otherId" else "${otherId}_$myId"
    }

    // Reads connections/<me>, then loads each connected reader's profile
    suspend fun getConnectedUsers(): Result<List<User>> {
        val myId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
        return try {
            val snapshot = rootRef.child("connections/$myId").get().await()
            val ids = snapshot.children.mapNotNull { it.key }
            val users = ids.mapNotNull { id ->
                rootRef.child("users/$id").get().await().getValue(User::class.java)
            }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Called again automatically every time a message is added
    fun listenForMessages(
        chatId: String,
        onMessages: (List<Message>) -> Unit,
        onError: (String) -> Unit
    ) {
        stopListening()     // never keep two listeners running

        val ref = rootRef.child("chats/$chatId/messages")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = snapshot.children.mapNotNull { child ->
                    val message = child.getValue(Message::class.java)
                    message?.id = child.key
                    message
                }
                onMessages(messages)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }

        ref.addValueEventListener(listener)
        messagesRef = ref
        messagesListener = listener
    }

    fun stopListening() {
        val listener = messagesListener
        if (listener != null) {
            messagesRef?.removeEventListener(listener)
        }
        messagesRef = null
        messagesListener = null
    }

    suspend fun sendMessage(chatId: String, text: String): Result<Unit> {
        val myId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
        return try {
            val message = Message(
                senderId = myId,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            rootRef.child("chats/$chatId/messages").push().setValue(message).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}