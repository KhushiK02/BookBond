package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.ChatRepository
import com.kksdev.bookbondapp.model.Message
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val chatRepo = ChatRepository()
    private var chatId: String? = null

    val myId: String? = chatRepo.getCurrentUserId()

    private val _chatMessages = MutableLiveData<List<Message>>()
    val chatMessages: LiveData<List<Message>> = _chatMessages

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun start(otherId: String) {
        if (chatId != null) return          // already listening (e.g. after rotation)

        val id = chatRepo.chatIdWith(otherId)
        if (id == null) {
            _message.value = "User not logged in"
            return
        }
        chatId = id

        chatRepo.listenForMessages(
            chatId = id,
            onMessages = { messages -> _chatMessages.value = messages },
            onError = { error -> _message.value = error }
        )
    }

    fun send(text: String) {
        val id = chatId ?: return
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return     // don't send blank messages

        viewModelScope.launch {
            chatRepo.sendMessage(id, cleanText)
                .onFailure { e -> _message.value = e.localizedMessage ?: "Could not send message" }
        }
    }

    // Runs when the screen is closed for good
    override fun onCleared() {
        super.onCleared()
        chatRepo.stopListening()
    }
}