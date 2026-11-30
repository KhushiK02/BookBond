package com.kksdev.bookbondapp.model

import android.content.Intent
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class AuthRepository {


    val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun login(userEmail: String, userPassword: String, onResult: (Boolean, String) -> Unit) {

        auth.signInWithEmailAndPassword(userEmail, userPassword).addOnCompleteListener { task ->

            if (task.isSuccessful) {
                onResult(true, "Login successful")
            } else {
                onResult(false, task.exception?.localizedMessage ?: "Login failed")
            }
        }

    }


    fun signup(email: String, password: String, onResult: (Boolean, String) -> Unit) {

        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->

            if (task.isSuccessful) {
                onResult(true, "Your account has been created")
            }
            else {
                onResult(false, task.exception?.localizedMessage ?: "Signup failed")
            }

        }
    }

    fun loginWithGoogle(idToken: String, onResult: (Boolean, String) -> Unit) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onResult(true, "Signed in with Google")
            } else {
                onResult(false, task.exception?.localizedMessage ?: "Google sign-in failed")
            }
        }
    }

    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, "Password reset link sent to your email")
                } else {
                    onResult(false, task.exception?.localizedMessage ?: "Could not send reset email")
                }
            }
    }
}