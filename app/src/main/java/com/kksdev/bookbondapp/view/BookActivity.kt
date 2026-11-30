package com.kksdev.bookbondapp.view

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.kksdev.bookbondapp.R
import com.kksdev.bookbondapp.databinding.ActivityBookBinding
import com.kksdev.bookbondapp.view_model.BookViewModel

class BookActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_GENRES = "extra_selected_genres"
    }

    private lateinit var bookBinding: ActivityBookBinding
    private val bookvm: BookViewModel by viewModels()
    private lateinit var booksAdapter: BooksAdapter

    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        bookBinding = ActivityBookBinding.inflate(layoutInflater)
        setContentView(bookBinding.root)

        setupRecyclerView()
        setupSearch()
        observeViewModel()

        bookBinding.nextButton.setOnClickListener {
            bookvm.saveBooks()
        }

        // From Genre screen we get genres; from Splash we get nothing (ViewModel handles it)
        val genres = intent.getStringArrayListExtra(EXTRA_GENRES) ?: arrayListOf()
        isEditMode = intent.getBooleanExtra(CreateProfileActivity.EXTRA_EDIT_MODE, false)

// Last screen of the edit flow
        if (isEditMode) {
            bookBinding.nextButton.text = "Save"
        }

        bookvm.start(genres, isEditMode)

        ViewCompat.setOnApplyWindowInsetsListener(bookBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupRecyclerView() {
        booksAdapter = BooksAdapter(
            isSelected = { book -> bookvm.isSelected(book) },
            onBookClick = { book -> bookvm.toggleBook(book) }
        )
        bookBinding.booksRecyclerView.layoutManager = GridLayoutManager(this, 2)
        bookBinding.booksRecyclerView.adapter = booksAdapter
    }

    private fun setupSearch() {
        bookBinding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            // User pressed the search button on the keyboard
            override fun onQueryTextSubmit(query: String?): Boolean {
                bookvm.search(query.orEmpty())
                bookBinding.searchView.clearFocus()      // hides the keyboard
                return true
            }

            // User is typing; if they cleared the box, go back to genre books
            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrBlank()) bookvm.clearSearch()
                return true
            }
        })
    }

    // "All" chip + one chip for every genre the user picked
    private fun buildGenreChips(genres: List<String>) {
        val chipGroup = bookBinding.genreChipGroup
        chipGroup.removeAllViews()

        val chipBackground = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(getColor(R.color.gold), getColor(R.color.bg_color))
        )

        val chipNames = listOf(BookViewModel.ALL) + genres
        for (name in chipNames) {
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = name
                isCheckable = true
                isCheckedIconVisible = false
                chipBackgroundColor = chipBackground
                chipStrokeColor = ColorStateList.valueOf(getColor(R.color.gold))
                chipStrokeWidth = resources.displayMetrics.density   // = 1dp
                setTextColor(getColor(R.color.text_color))
                isChecked = (name == bookvm.currentFilter)
            }
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(checkedId)
            bookvm.setFilter(chip.text.toString())
        }
    }

    private fun observeViewModel() {
        bookvm.genres.observe(this) { genres ->
            buildGenreChips(genres)
        }

        bookvm.books.observe(this) { books ->
            booksAdapter.submitList(books)
            bookBinding.emptyText.visibility = if (books.isEmpty()) View.VISIBLE else View.GONE
        }

        bookvm.isLoading.observe(this) { loading ->
            bookBinding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            bookBinding.nextButton.isEnabled = !loading
        }

        bookvm.message.observe(this) { msg ->
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        bookvm.booksSaved.observe(this) { saved ->
            if (saved) {
                if (isEditMode) {
                    // Close Genre and Book, return to the Profile screen already open
                    val intent = Intent(this, ProfileActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                } else {
                    // First-time setup: go Home and clear the whole setup flow
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
            }
        }
    }
}