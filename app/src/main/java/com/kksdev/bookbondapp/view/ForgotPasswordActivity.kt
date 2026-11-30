package com.kksdev.bookbondapp.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.view_model.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.kksdev.bookbondapp.databinding.ActivityForgotPasswordBinding
import kotlin.toString

class ForgotPasswordActivity : AppCompatActivity() {

    private val fvm: AuthViewModel by viewModels()
    private lateinit var forgotBinding: ActivityForgotPasswordBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        forgotBinding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(forgotBinding.root)

        forgotBinding.resetbutton.setOnClickListener {

            val email = forgotBinding.edittextemailfp.text.toString().trim()
            fvm.resetPassword(email)

        }

        forgotBinding.btnfpBack.setOnClickListener {
            finish()
        }


        ViewCompat.setOnApplyWindowInsetsListener(forgotBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


    }