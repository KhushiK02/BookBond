package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.kksdev.bookbondapp.model.CreateProfileRepository
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.UserRepository
import kotlinx.coroutines.launch

class GenreViewModel : ViewModel() {

    private val genrerepo = CreateProfileRepository()

    private val userRepo = UserRepository()
    private var hasLoadedSaved = false

    // Tells the screen "the saved genres are ready, redraw the ticks"
    private val _savedGenresLoaded = MutableLiveData<Boolean>()
    val savedGenresLoaded: LiveData<Boolean> = _savedGenresLoaded

    // The genres the user has picked (lives here so it survives rotation)
    private val selectedGenres = mutableListOf<String>()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _genresSaved = MutableLiveData<Boolean>()
    val genresSaved: LiveData<Boolean> = _genresSaved

    // Tap once = select, tap again = unselect
    fun toggleGenre(genre: String) {
        if (genre in selectedGenres) {
            selectedGenres.remove(genre)
        } else {
            selectedGenres.add(genre)
        }
    }

    fun isSelected(genre: String): Boolean {
        return genre in selectedGenres
    }

    fun getSelectedGenres(): List<String> {
        return selectedGenres.toList()
    }

    fun saveGenres() {
        if (selectedGenres.size < MIN_GENRES) {
            _message.value = "Pick at least $MIN_GENRES genres"
            return
        }

        _isLoading.value = true
        genrerepo.saveGenres(selectedGenres.toList()) { success, msg ->
            _isLoading.value = false
            if (!success) _message.value = msg
            _genresSaved.value = success
        }
    }

    // Edit mode: start with the genres the user already saved
    fun loadSavedGenres() {
        if (hasLoadedSaved) return
        hasLoadedSaved = true

        val uid = userRepo.getCurrentUserId() ?: return

        viewModelScope.launch {
            val user = userRepo.getUserProfile(uid).getOrNull()
            selectedGenres.clear()
            selectedGenres.addAll(user?.selectedGenres.orEmpty())
            _savedGenresLoaded.value = true
        }
    }

    companion object {
        const val MIN_GENRES = 3
    }

}