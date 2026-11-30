package com.kksdev.bookbondapp.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kksdev.bookbondapp.model.StartDestination
import com.kksdev.bookbondapp.model.User
import com.kksdev.bookbondapp.model.UserRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashViewModel : ViewModel() {

    private val userRepo = UserRepository()

    // Where the app should go. The Activity watches this.
    private val _destination = MutableLiveData<StartDestination>()
    val destination: LiveData<StartDestination> = _destination

    // Set when the read fails, so the Activity can show "Retry"
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Stops a second check from starting (e.g. when the screen rotates)
    private var isChecking = false

    fun decideStartDestination() {
        if (isChecking || _destination.value != null) return
        isChecking = true
        _error.value = null

        viewModelScope.launch {
            val startTime = System.currentTimeMillis()

            val result = findDestination()

            // Keep the splash on screen for at least 1.5s so the animation can play
            val timeTaken = System.currentTimeMillis() - startTime
            if (timeTaken < MIN_SPLASH_TIME_MS) {
                delay(MIN_SPLASH_TIME_MS - timeTaken)
            }

            isChecking = false
            result
                .onSuccess { _destination.value = it }
                .onFailure { _error.value = "Couldn't load your profile. Check your internet." }
        }
    }

    private suspend fun findDestination(): Result<StartDestination> {

        // 1. Nobody logged in -> Login
        val uid = userRepo.getCurrentUserId()
            ?: return Result.success(StartDestination.LOGIN)

        // 2. Read the user's data once
        return userRepo.getUserProfile(uid).map { user -> pickScreen(user) }
    }

    // Checks the steps in the same order the user fills them in
    private fun pickScreen(user: User?): StartDestination {
        return when {
            user == null -> StartDestination.CREATE_PROFILE
            user.userName.isNullOrBlank() || user.dob.isNullOrBlank() || user.bio.isNullOrBlank() ->
                StartDestination.CREATE_PROFILE
            user.selectedGenres.isNullOrEmpty() -> StartDestination.GENRE
            user.selectedBooks.isNullOrEmpty() -> StartDestination.BOOK
            else -> StartDestination.HOME
        }
    }

    companion object {
        private const val MIN_SPLASH_TIME_MS = 1500L
    }

}