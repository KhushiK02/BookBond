package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.ReaderMatch
import com.kksdev.bookbondapp.model.User
import com.kksdev.bookbondapp.model.UserRepository
import kotlinx.coroutines.launch

class DiscoverViewModel : ViewModel() {

    private val userRepo = UserRepository()

    private val _readers = MutableLiveData<List<ReaderMatch>>()
    val readers: LiveData<List<ReaderMatch>> = _readers

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun loadReaders() {
        val myId = userRepo.getCurrentUserId()
        if (myId == null) {
            _message.value = "User not logged in"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            userRepo.getAllUsers()
                .onSuccess { users ->
                    // 1. Find my own genres
                    val me = users.find { it.id == myId }
                    val myGenres = me?.selectedGenres.orEmpty()

                    // 2. Everyone except me, who has picked genres -> score -> sort
                    _readers.value = users
                        .filter { it.id != null && it.id != myId }
                        .filter { !it.selectedGenres.isNullOrEmpty() }
                        .map { other -> buildMatch(myGenres, other) }
                        .sortedByDescending { it.matchPercent }
                }
                .onFailure { e ->
                    _message.value = "Could not load readers: ${e.localizedMessage}"
                }

            _isLoading.value = false
        }
    }

    // Jaccard similarity: common genres / all unique genres * 100
    private fun buildMatch(myGenres: List<String>, other: User): ReaderMatch {
        val mine = myGenres.toSet()
        val theirs = other.selectedGenres.orEmpty().toSet()

        val common = mine.intersect(theirs)   // in BOTH
        val all = mine.union(theirs)          // in EITHER, counted once

        val percent = if (all.isEmpty()) 0 else (common.size * 100) / all.size

        return ReaderMatch(other, percent, common.toList())
    }
}