package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.ChatRepository
import com.kksdev.bookbondapp.model.User
import kotlinx.coroutines.launch

class ChatsViewModel : ViewModel() {

    private val chatRepo = ChatRepository()

    private val _connections = MutableLiveData<List<User>>()
    val connections: LiveData<List<User>> = _connections

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun loadConnections() {
        viewModelScope.launch {
            chatRepo.getConnectedUsers()
                .onSuccess { _connections.value = it }
                .onFailure { e -> _message.value = e.localizedMessage ?: "Could not load chats" }
        }
    }
}