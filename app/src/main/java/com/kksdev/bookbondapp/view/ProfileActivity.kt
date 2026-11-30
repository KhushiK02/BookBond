package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityProfileBinding
import com.kksdev.bookbondapp.model.User
import com.kksdev.bookbondapp.view_model.CreateProfileViewModel
import android.view.View
import com.kksdev.bookbondapp.view_model.RequestsViewModel
import androidx.recyclerview.widget.LinearLayoutManager

class ProfileActivity : AppCompatActivity() {

    lateinit var profileBinding: ActivityProfileBinding

    private val profilevm: CreateProfileViewModel by viewModels()
    private val requestsvm: RequestsViewModel by viewModels()
    private val myBooksAdapter = PopularBooksAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        profileBinding = ActivityProfileBinding.inflate(layoutInflater)
        val view = profileBinding.root
        setContentView(view)

        // Books in one horizontal row
        profileBinding.rvMyBooks.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        profileBinding.rvMyBooks.adapter = myBooksAdapter

        observeViewModel()

        // Back goes to Home
        profileBinding.btnBack.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

// The pencil on the avatar opens Edit Profile, same as the menu row
        profileBinding.btnEditAvatar.setOnClickListener {
            val intent = Intent(this, CreateProfileActivity::class.java)
            intent.putExtra(CreateProfileActivity.EXTRA_EDIT_MODE, true)
            startActivity(intent)
        }

// No settings screen: keep the space so the logo stays centred, but hide the icon
        profileBinding.btnSettings.visibility = View.INVISIBLE

// Highlight the Profile tab (must be BEFORE the bottom nav listener)
        profileBinding.bottomNav.selectedItemId = R.id.bottom_profile

        profileBinding.rowEditProfile.setOnClickListener {
            val intent = Intent(this, CreateProfileActivity::class.java)
            intent.putExtra(CreateProfileActivity.EXTRA_EDIT_MODE, true)
            startActivity(intent)
        }

        // SharedPreferences
        val sharedPreferences =
            getSharedPreferences("Mode", MODE_PRIVATE)

        // Get saved theme preference
        val isDarkMode =
            sharedPreferences.getBoolean("night", false)

        // Set switch state
        profileBinding.switchDarkMode.isChecked = isDarkMode

        // Listen for switch changes
        profileBinding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->

            // Save preference
            sharedPreferences.edit()
                .putBoolean("night", isChecked)
                .apply()

            // Apply theme
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )
            } else {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )
            }
        }

        profileBinding.rowChats.setOnClickListener {

            val intent = Intent(this, ChatsActivity::class.java)
            startActivity(intent)
        }

        profileBinding.rowConnectionRequests.setOnClickListener {

            val intent = Intent(this, ConnectionRequestActivity::class.java)
            startActivity(intent)
        }

        profileBinding.bottomNav.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.bottom_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }

                R.id.bottom_discover -> {
                    val intent = Intent(this, DiscoverActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }

                R.id.bottom_chats -> {
                    val intent = Intent(this, ChatsActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }

                R.id.bottom_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }

                else -> false
            }
        }

        profileBinding.rowSignOut.setOnClickListener {
            profilevm.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Runs every time this screen becomes visible (first open AND coming back)
    override fun onResume() {
        super.onResume()
        profilevm.loadProfile()
        requestsvm.loadRequests()
    }

    private fun observeViewModel() {
        profilevm.user.observe(this) { user ->
            showUser(user)
        }

        profilevm.isLoading.observe(this) { _ ->
            // No progressBar in layout
        }

        profilevm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        // Gold bubble with the number of waiting requests; hidden when there are none
        requestsvm.requests.observe(this) { requests ->
            profileBinding.tvRequestBadge.text = requests.size.toString()
            profileBinding.tvRequestBadge.visibility =
                if (requests.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    // Puts the user's data onto the screen
    private fun showUser(user: User) {
        profileBinding.tvName.text = user.userName ?: "No name"
        profileBinding.tvdob.text = user.dob ?: "DOB not added"
        profileBinding.tvBio.text = user.bio?.takeIf { it.isNotBlank() } ?: "No bio yet"
        profileBinding.ivAvatar.setImageResource(
            com.kksdev.bookbondapp.model.AvatarProvider.getImageRes(user.selectedAvatar)
        )
        GenreChips.show(profileBinding.chipGroupGenres, user.selectedGenres.orEmpty())
        myBooksAdapter.submitList(user.selectedBooks.orEmpty().values.toList())
    }
}