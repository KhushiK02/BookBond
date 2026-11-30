package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.BookRepository
import com.kksdev.bookbondapp.model.Books
import com.kksdev.bookbondapp.model.CreateProfileRepository
import com.kksdev.bookbondapp.model.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class BookViewModel : ViewModel() {

    companion object {
        const val ALL = "All"
    }

    private val bookRepo = BookRepository()
    private val userRepo = UserRepository()
    private val profileRepo = CreateProfileRepository()

    // ---- Memory of this screen ----
    private var hasStarted = false
    private var genreBooks: List<Books> = emptyList()     // books from genres
    private var searchResults: List<Books>? = null        // null = not searching
    private val selectedBooks = mutableMapOf<String, Books>()  // ticked books: id -> book
    private var searchJob: Job? = null

    var currentFilter: String = ALL
        private set

    // ---- Things the Activity watches ----
    private val _books = MutableLiveData<List<Books>>()
    val books: LiveData<List<Books>> = _books

    private val _genres = MutableLiveData<List<String>>()
    val genres: LiveData<List<String>> = _genres

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _booksSaved = MutableLiveData<Boolean>()
    val booksSaved: LiveData<Boolean> = _booksSaved

    // Called once when the screen opens
    fun start(genresFromIntent: List<String>, isEditMode: Boolean = false) {
        if (hasStarted) return          // screen rotated -> data is already here
        hasStarted = true

        viewModelScope.launch {
            _isLoading.value = true

            // Came from Genre screen? use those. Came from Splash? read Firebase.
            val userGenres = genresFromIntent.ifEmpty { loadGenresFromFirebase() }
            _genres.value = userGenres

            if (userGenres.isEmpty()) {
                _message.value = "No genres found. Please choose genres first."
                _isLoading.value = false
                return@launch
            }

            // Edit mode: start with the books the user already saved, already ticked
            val savedBooks = if (isEditMode) loadSavedBooksFromFirebase() else emptyMap()
            selectedBooks.putAll(savedBooks)

            bookRepo.getBooksForGenres(userGenres)
                .onSuccess { books ->
                    // Saved books first, so the user can see and untick them
                    genreBooks = (savedBooks.values.toList() + books).distinctBy { it.id }
                    showBooks()
                }
                .onFailure { e ->
                    _message.value = "Could not load books: ${e.localizedMessage}"
                }

            _isLoading.value = false
        }
    }

    private suspend fun loadGenresFromFirebase(): List<String> {
        val uid = userRepo.getCurrentUserId() ?: return emptyList()
        val user = userRepo.getUserProfile(uid).getOrNull()
        return user?.selectedGenres.orEmpty()
    }

    private suspend fun loadSavedBooksFromFirebase(): Map<String, Books> {
        val uid = userRepo.getCurrentUserId() ?: return emptyMap()
        val user = userRepo.getUserProfile(uid).getOrNull()
        return user?.selectedBooks.orEmpty()
    }

    // ---- Search ----
    fun search(query: String) {
        val text = query.trim()
        if (text.isEmpty()) {
            clearSearch()
            return
        }

        searchJob?.cancel()             // stop the old search if still running
        searchJob = viewModelScope.launch {
            _isLoading.value = true
            bookRepo.searchBooks(text)
                .onSuccess { books ->
                    searchResults = books
                    showBooks()
                }
                .onFailure { e ->
                    _message.value = "Search failed: ${e.localizedMessage}"
                }
            _isLoading.value = false
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        if (searchResults != null) {
            searchResults = null
            showBooks()
        }
    }

    // ---- Genre filter (chips) ----
    fun setFilter(genre: String) {
        currentFilter = genre
        showBooks()
    }

    // The ONE place that decides what the list shows
    private fun showBooks() {
        val source = searchResults ?: genreBooks
        _books.value = if (currentFilter == ALL) {
            source
        } else {
            source.filter { it.genre == currentFilter }
        }
    }

    // ---- Selecting books ----
    fun toggleBook(book: Books) {
        val id = book.id ?: return
        if (id in selectedBooks) {
            selectedBooks.remove(id)
        } else {
            selectedBooks[id] = book      // store the whole book under its id
        }
    }

    fun isSelected(book: Books): Boolean {
        val id = book.id ?: return false
        return id in selectedBooks
    }

    fun saveBooks() {
        if (selectedBooks.isEmpty()) {
            _message.value = "Pick at least one book"
            return
        }
        _isLoading.value = true
        profileRepo.saveBooks(selectedBooks.toMap()) { success, msg ->
            _isLoading.value = false
            if (!success) _message.value = msg
            _booksSaved.value = success
        }
    }
}