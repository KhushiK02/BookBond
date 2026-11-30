package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityMainBinding
import android.widget.Toast
import androidx.activity.viewModels
import com.kksdev.bookbondapp.view_model.HomeViewModel
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    lateinit var binding: ActivityMainBinding
    private val homevm: HomeViewModel by viewModels()
    private val popularAdapter = PopularBooksAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        // Greeting based on the time of day
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }

// The layout manager is already set in the XML, so only the adapter is needed
        binding.rvPopularBooks.adapter = popularAdapter

// Each tile paired with the genre name it represents
        val genreTiles = mapOf(
            binding.genreFiction to "Fiction",
            binding.genreNonFiction to "Non-Fiction",
            binding.genreRomance to "Romance",
            binding.genreFantasy to "Fantasy",
            binding.genreMystery to "Mystery and Thriller",
            binding.genreSciFi to "Sci-Fi"
        )
        genreTiles.forEach { (tile, genre) ->
            tile.setOnClickListener { homevm.showGenre(genre) }
        }

        homevm.userName.observe(this) { name -> binding.tvUserName.text = name }
        homevm.popularTitle.observe(this) { title -> binding.tvPopularTitle.text = title }
        homevm.popularBooks.observe(this) { books -> popularAdapter.submitList(books) }
        homevm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        homevm.loadHome()


        binding.btnFindReaders.setOnClickListener {

            val intent = Intent(this, DiscoverActivity::class.java)
            startActivity(intent)
            finish()

        }

        binding.bottomNav.setOnItemSelectedListener { menuItem ->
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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}