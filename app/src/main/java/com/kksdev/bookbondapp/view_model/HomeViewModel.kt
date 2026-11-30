package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.BookRepository
import com.kksdev.bookbondapp.model.Books
import com.kksdev.bookbondapp.model.UserRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val userRepo = UserRepository()
    private val bookRepo = BookRepository()

    private var hasLoaded = false

    private val _userName = MutableLiveData<String>()
    val userName: LiveData<String> = _userName

    private val _popularTitle = MutableLiveData<String>()
    val popularTitle: LiveData<String> = _popularTitle

    private val _popularBooks = MutableLiveData<List<Books>>()
    val popularBooks: LiveData<List<Books>> = _popularBooks

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    // Called once when Home opens
    fun loadHome() {
        if (hasLoaded) return           // rotated: data is already here
        hasLoaded = true

        val uid = userRepo.getCurrentUserId() ?: return

        viewModelScope.launch {
            val user = userRepo.getUserProfile(uid).getOrNull()
            _userName.value = user?.userName ?: "Reader"

            // Books from the genres this user picked, mixed together
            _popularTitle.value = "Popular Books"
            bookRepo.getBooksForGenres(user?.selectedGenres.orEmpty())
                .onSuccess { books -> _popularBooks.value = books.shuffled().take(10) }
                .onFailure { e -> _message.value = "Could not load books: ${e.localizedMessage}" }
        }
    }

    // Called when a genre tile is tapped
    fun showGenre(genre: String) {
        viewModelScope.launch {
            _popularTitle.value = "Popular in $genre"
            bookRepo.getBooksByGenre(genre)
                .onSuccess { books -> _popularBooks.value = books.take(10) }
                .onFailure { e -> _message.value = "Could not load books: ${e.localizedMessage}" }
        }
    }
}