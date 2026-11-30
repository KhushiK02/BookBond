package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.ConnectionRepository
import com.kksdev.bookbondapp.model.ConnectionStatus
import com.kksdev.bookbondapp.model.User
import com.kksdev.bookbondapp.model.UserRepository
import kotlinx.coroutines.launch

class ReaderProfileViewModel : ViewModel() {

    private val userRepo = UserRepository()
    private val connectionRepo = ConnectionRepository()

    private var me: User? = null
    private var readerId: String = ""

    private val _reader = MutableLiveData<User>()
    val reader: LiveData<User> = _reader

    private val _commonBooks = MutableLiveData<List<String>>()
    val commonBooks: LiveData<List<String>> = _commonBooks

    private val _status = MutableLiveData<ConnectionStatus>()
    val status: LiveData<ConnectionStatus> = _status

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun load(id: String) {
        readerId = id
        val myId = userRepo.getCurrentUserId()
        if (myId == null) {
            _message.value = "User not logged in"
            return
        }

        viewModelScope.launch {
            val other = userRepo.getUserProfile(id).getOrNull()
            me = userRepo.getUserProfile(myId).getOrNull()

            if (other == null) {
                _message.value = "Could not load this reader"
                return@launch
            }
            _reader.value = other

            // Books we BOTH picked: compare the book IDs, then show the titles
            val myBooks = me?.selectedBooks.orEmpty()
            val theirBooks = other.selectedBooks.orEmpty()
            _commonBooks.value = myBooks.keys
                .intersect(theirBooks.keys)
                .mapNotNull { bookId -> myBooks[bookId]?.book_name }

            connectionRepo.getStatus(id)
                .onSuccess { _status.value = it }
                .onFailure { e -> _message.value = e.localizedMessage ?: "Could not check connection" }
        }
    }

    // One button, different action depending on the status
    fun onButtonClick() {
        when (_status.value) {
            ConnectionStatus.NONE -> sendRequest()
            ConnectionStatus.REQUEST_RECEIVED -> acceptRequest()
            else -> { }      // sent or connected: nothing to do
        }
    }

    private fun sendRequest() {
        val currentUser = me ?: return
        viewModelScope.launch {
            connectionRepo.sendRequest(readerId, currentUser)
                .onSuccess {
                    _status.value = ConnectionStatus.REQUEST_SENT
                    _message.value = "Request sent"
                }
                .onFailure { e ->
                    _status.value = ConnectionStatus.NONE
                    _message.value = e.localizedMessage ?: "Could not send request"
                }
        }
    }

    private fun acceptRequest() {
        viewModelScope.launch {
            connectionRepo.acceptRequest(readerId)
                .onSuccess {
                    _status.value = ConnectionStatus.CONNECTED
                    _message.value = "You are now connected"
                }
                .onFailure { e ->
                    _status.value = ConnectionStatus.REQUEST_RECEIVED
                    _message.value = e.localizedMessage ?: "Could not accept request"
                }
        }
    }
}