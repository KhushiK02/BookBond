package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.kksdev.bookbondapp.view_model.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val vm: AuthViewModel by viewModels()
    private lateinit var loginBinding: ActivityLoginBinding

    val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        loginBinding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(loginBinding.root)

        loginBinding.loginbutton.setOnClickListener {

            loginBinding.loginbutton.isEnabled = false
            var email = loginBinding.editemail.text.toString()
            var password = loginBinding.editPassword.text.toString()

            vm.login(email, password)

        }

        loginBinding.txtsignup.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }

        loginBinding.forgottext.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }

        vm.message.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            loginBinding.loginbutton.isEnabled = true
            loginBinding.googlebutton.isEnabled = true
        }

        vm.loginSuccess.observe(this) { success ->
            if (success) {
                val intent = Intent(this, SplashActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        loginBinding.googlebutton.setOnClickListener {
            loginBinding.googlebutton.isEnabled = false
            googleSignIn()
        }


        ViewCompat.setOnApplyWindowInsetsListener(loginBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun googleSignIn() {
        val googleOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false) //means show all Google accounts on the phone
            .setServerClientId(getString(R.string.default_web_client_id)) //means “make the ticket for my Firebase project.
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = CredentialManager.create(this@LoginActivity).getCredential(this@LoginActivity, request)
                val googleUser = GoogleIdTokenCredential.createFrom(result.credential.data)
                vm.loginWithGoogle(googleUser.idToken)
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Google sign-in cancelled", Toast.LENGTH_SHORT).show()
            }
        }
    }

    }