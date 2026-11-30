package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.ConnectionRepository
import com.kksdev.bookbondapp.model.ConnectionRequest
import kotlinx.coroutines.launch

class RequestsViewModel : ViewModel() {

    private val connectionRepo = ConnectionRepository()

    private val _requests = MutableLiveData<List<ConnectionRequest>>()
    val requests: LiveData<List<ConnectionRequest>> = _requests

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun loadRequests() {
        viewModelScope.launch {
            connectionRepo.getIncomingRequests()
                .onSuccess { _requests.value = it }
                .onFailure { e -> _message.value = e.localizedMessage ?: "Could not load requests" }
        }
    }

    fun accept(request: ConnectionRequest) {
        val senderId = request.fromId ?: return
        viewModelScope.launch {
            connectionRepo.acceptRequest(senderId)
                .onSuccess {
                    _message.value = "You are now connected with ${request.fromName}"
                    loadRequests()      // refresh the list
                }
                .onFailure { e -> _message.value = e.localizedMessage ?: "Could not accept request" }
        }
    }

    fun reject(request: ConnectionRequest) {
        val senderId = request.fromId ?: return
        viewModelScope.launch {
            connectionRepo.rejectRequest(senderId)
                .onSuccess { loadRequests() }
                .onFailure { e -> _message.value = e.localizedMessage ?: "Could not reject request" }
        }
    }
}