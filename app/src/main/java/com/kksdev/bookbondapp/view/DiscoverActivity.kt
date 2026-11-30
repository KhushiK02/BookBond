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
import androidx.recyclerview.widget.LinearLayoutManager
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityDiscoverBinding
import com.kksdev.bookbondapp.view_model.DiscoverViewModel

class DiscoverActivity : AppCompatActivity() {

    private lateinit var discoverBinding: ActivityDiscoverBinding
    private val discovervm: DiscoverViewModel by viewModels()

    private lateinit var readersAdapter: ReadersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        discoverBinding = ActivityDiscoverBinding.inflate(layoutInflater)
        setContentView(discoverBinding.root)

        setupList()
        setupBottomNav()
        observeViewModel()

        // Back goes to Home
        discoverBinding.topBar.btnBack.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(discoverBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Reload every time the screen is shown, so new readers appear
    override fun onResume() {
        super.onResume()
        discovervm.loadReaders()
    }

    private fun setupList() {
        readersAdapter = ReadersAdapter { match ->
            val intent = Intent(this, ReaderProfileActivity::class.java)
            intent.putExtra(ReaderProfileActivity.EXTRA_USER_ID, match.user.id)
            intent.putExtra(ReaderProfileActivity.EXTRA_MATCH_PERCENT, match.matchPercent)
            startActivity(intent)
        }
        discoverBinding.rvReaders.layoutManager = LinearLayoutManager(this)
        discoverBinding.rvReaders.adapter = readersAdapter
    }

    private fun observeViewModel() {
        discovervm.readers.observe(this) { readers ->
            readersAdapter.submitList(readers)
            discoverBinding.tvEmpty.visibility = if (readers.isEmpty()) View.VISIBLE else View.GONE
        }

        discovervm.isLoading.observe(this) { loading ->
            discoverBinding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        discovervm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }



    private fun setupBottomNav() {
        // Highlight "Discover" BEFORE adding the listener, so it doesn't fire by itself
        discoverBinding.bottomNav.selectedItemId = R.id.bottom_discover

        discoverBinding.bottomNav.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.bottom_discover -> true          // already here
                R.id.bottom_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.bottom_chats -> {
                    startActivity(Intent(this, ChatsActivity::class.java))
                    finish()
                    true
                }
                R.id.bottom_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}