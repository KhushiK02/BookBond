package com.kksdev.bookbondapp.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityGenreBinding
import com.kksdev.bookbondapp.view_model.GenreViewModel

class GenreActivity : AppCompatActivity() {

    lateinit var genreBinding: ActivityGenreBinding
    private val genrevm: GenreViewModel by viewModels()

    // true when opened from Edit Profile, false during first-time setup
    private var isEditMode = false

    // Each card paired with the genre it represents. Built on first use,
    // after genreBinding exists.
    private val genreCards by lazy {
        mapOf(
            genreBinding.fictioncard to "Fiction",
            genreBinding.nonfictioncard to "Non-Fiction",
            genreBinding.Romancecard to "Romance",
            genreBinding.Mysterycard to "Mystery and Thriller",
            genreBinding.Fantasycard to "Fantasy",
            genreBinding.SciFicard to "Sci-Fi",
            genreBinding.selfhelpcard to "Self Help",
            genreBinding.healthcard to "Health and Wellness",
            genreBinding.Historycard to "History",
            genreBinding.Biographycard to "Biography",
            genreBinding.YoungAdultcard to "Young Adult",
            genreBinding.Poetrycard to "Poetry",
            genreBinding.Otherscard to "Others"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        genreBinding = ActivityGenreBinding.inflate(layoutInflater)
        val view = genreBinding.root
        setContentView(view)

        // Edit mode: load the genres the user already saved, so they appear ticked
        isEditMode = intent.getBooleanExtra(CreateProfileActivity.EXTRA_EDIT_MODE, false)
        if (isEditMode) {
            genrevm.loadSavedGenres()
        }

        setupGenreCards()

        observeViewModel()

        genreBinding.genrenextbutton.setOnClickListener {
            genrevm.saveGenres()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupGenreCards() {
        genreCards.forEach { (card, genre) ->
            card.setOnClickListener {
                genrevm.toggleGenre(genre)
                card.isChecked = genrevm.isSelected(genre)
            }
        }
        refreshGenreCards()   // restore ticks after rotation
    }

    // Ticks every card whose genre is selected in the ViewModel
    private fun refreshGenreCards() {
        genreCards.forEach { (card, genre) ->
            card.isChecked = genrevm.isSelected(genre)
        }
    }

    private fun observeViewModel() {
        genrevm.isLoading.observe(this) { loading ->
            genreBinding.genrenextbutton.isEnabled = !loading
        }

        genrevm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        // The saved genres arrived from Firebase: tick their cards
        genrevm.savedGenresLoaded.observe(this) {
            refreshGenreCards()
        }

        genrevm.genresSaved.observe(this) { saved ->
            if (saved) {
                val intent = Intent(this, BookActivity::class.java)
                intent.putStringArrayListExtra(
                    BookActivity.EXTRA_GENRES,
                    ArrayList(genrevm.getSelectedGenres())
                )
                // Pass the edit flag on, so the Book screen knows which mode it's in
                intent.putExtra(CreateProfileActivity.EXTRA_EDIT_MODE, isEditMode)
                startActivity(intent)
            }
        }
    }
}