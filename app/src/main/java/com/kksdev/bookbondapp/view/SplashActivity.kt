package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivitySplashBinding
import com.kksdev.bookbondapp.model.StartDestination
import com.kksdev.bookbondapp.view_model.SplashViewModel

class SplashActivity : AppCompatActivity() {

    private lateinit var splashBinding: ActivitySplashBinding
    private val splashvm: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splashBinding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(splashBinding.root)

        val alphaAnimation = AnimationUtils.loadAnimation(applicationContext, R.anim.splash_anim)
        splashBinding.textView.startAnimation(alphaAnimation)
        splashBinding.textView1.startAnimation(alphaAnimation)
        splashBinding.imagelogo.startAnimation(alphaAnimation)

        observeViewModel()
        splashvm.decideStartDestination()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun observeViewModel() {
        splashvm.destination.observe(this) { destination ->
            openScreen(destination)
        }

        splashvm.error.observe(this) { msg ->
            if (msg != null) {
                Snackbar.make(splashBinding.root, msg, Snackbar.LENGTH_INDEFINITE)
                    .setAction("Retry") { splashvm.decideStartDestination() }
                    .show()
            }
        }
    }

    // Turns the enum value into the real screen
    private fun openScreen(destination: StartDestination) {
        val screen = when (destination) {
            StartDestination.LOGIN -> LoginActivity::class.java
            StartDestination.CREATE_PROFILE -> CreateProfileActivity::class.java
            StartDestination.GENRE -> GenreActivity::class.java
            StartDestination.BOOK -> BookActivity::class.java
            StartDestination.HOME -> MainActivity::class.java
            StartDestination.CHOOSE_AVATAR -> ChooseAvatarActivity::class.java
        }
        startActivity(Intent(this, screen))
        finish()
    }
}