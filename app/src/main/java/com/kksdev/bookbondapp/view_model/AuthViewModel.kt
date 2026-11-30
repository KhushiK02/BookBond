package com.kksdev.bookbondapp.view_model

import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.kksdev.bookbondapp.model.AuthRepository

class AuthViewModel() : ViewModel() {

    private val repo = AuthRepository()

    private val _loginSuccess = MutableLiveData<Boolean>()
    val loginSuccess: LiveData<Boolean> = _loginSuccess

    private val _signupSuccess = MutableLiveData<Boolean>()
    val signupSuccess: LiveData<Boolean> = _signupSuccess
    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message
    fun login(userEmail: String, userPassword: String) {
        if (userEmail.isEmpty()) {
            _message.value = "Email cannot be empty"
            return
        }
        if (userPassword.isEmpty()) {
            _message.value = "Password cannot be empty"
            return
        }
        repo.login(userEmail, userPassword) { success, message ->
            _message.value = message
            _loginSuccess.value = success
        }
    }

    fun signup(email: String, password: String) {
        if (email.isEmpty()) {
            _message.value = "Email cannot be empty"
            return
        }
        if (password.isEmpty()) {
            _message.value = "Password cannot be empty"
            return
        }
        repo.signup(email, password) { success, message ->
            _message.value = message
            _signupSuccess.value = success
        }
    }

    fun loginWithGoogle(idToken: String) {
        if (idToken.isEmpty()) {
            _message.value = "Google sign-in failed"
            return
        }
        repo.loginWithGoogle(idToken) { success, msg ->
            _message.value = msg
            _loginSuccess.value = success
        }
    }

    fun resetPassword(email: String) {
        if (email.isEmpty()) {
            _message.value = "Enter your email first"
            return
        }
        repo.resetPassword(email) { success, msg ->
            _message.value = msg
        }
    }

}