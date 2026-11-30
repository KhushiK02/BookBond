package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.CreateProfileRepository
import com.kksdev.bookbondapp.model.UserRepository
import com.kksdev.bookbondapp.model.User
import kotlinx.coroutines.launch

class CreateProfileViewModel: ViewModel() {

    private val profilerepo = CreateProfileRepository()
    private val userRepository = UserRepository()

    // Is saving in progress? (used to disable the button)
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Messages to show in a Toast
    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    // true when the profile is saved successfully
    private val _profileSaved = MutableLiveData<Boolean>()
    val profileSaved: LiveData<Boolean> = _profileSaved

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    fun saveProfile(userName: String, dob: String, bio: String, avatar: String?) {

        // 1. Check the input
        if (userName.isBlank() || dob.isBlank() || bio.isBlank()) {
            _message.value = "Please fill in all the fields"
            return
        }
        if (avatar == null) {
            _message.value = "Please choose an avatar"
            return
        }

        // 2. Build the User object
        val user = User(
            userName = userName,
            dob = dob,
            bio = bio,
            selectedAvatar = avatar
        )

        // 3. Ask the repository to save it
        _isLoading.value = true
        profilerepo.saveProfile(user) { success, msg ->
            _isLoading.value = false
            _message.value = msg
            _profileSaved.value = success
        }
    }

    fun loadProfile() {
        val uid = userRepository.getCurrentUserId()
        if (uid == null) {
            _message.value = "User not logged in"
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            val result = userRepository.getUserProfile(uid)
            _isLoading.value = false
            result.onSuccess { loadedUser ->
                if (loadedUser != null) {
                    _user.value = loadedUser
                } else {
                    _message.value = "User profile not found"
                }
            }.onFailure { e ->
                _message.value = e.localizedMessage ?: "Failed to load profile"
            }
        }
    }

    fun signOut() {
        userRepository.signOut()
    }
}