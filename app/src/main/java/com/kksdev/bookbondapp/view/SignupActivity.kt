package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.view_model.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.kksdev.bookbondapp.databinding.ActivitySignupBinding
import kotlin.math.sign

class SignupActivity : AppCompatActivity() {

    private val svm: AuthViewModel by viewModels()
    private lateinit var signupBinding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        signupBinding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(signupBinding.root)

        signupBinding.tvLogIn.setOnClickListener {

            startActivity(Intent(this, LoginActivity::class.java))

        }

        signupBinding.btnBack.setOnClickListener {

            startActivity(Intent(this, LoginActivity::class.java))
        }

        signupBinding.signupbutton.setOnClickListener {

            signupBinding.signupbutton.isEnabled = false
            var email = signupBinding.editEmailtext.text.toString()
            var password = signupBinding.editPassword.text.toString()

            svm.signup(email, password)
        }

        svm.message.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            signupBinding.signupbutton.isEnabled = true
        }

        svm.signupSuccess.observe(this) { success ->
            if (success) {
                val intent = Intent(this, CreateProfileActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(signupBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }



}