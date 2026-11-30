package com.kksdev.bookbondapp.model

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class BookRepository {

    private val api = RetrofitClient.api

    // Your genre names (from Genre screen) -> Open Library subject names
    // Order matters: specific genres first, plain "Fiction" near the end
    private val genreToSubject = linkedMapOf(
        "Non-Fiction" to "nonfiction",
        "Romance" to "romance",
        "Mystery and Thriller" to "mystery_and_detective_stories",
        "Fantasy" to "fantasy",
        "Sci-Fi" to "science_fiction",
        "Self Help" to "self-help",
        "Health and Wellness" to "health",
        "History" to "history",
        "Biography" to "biography",
        "Young Adult" to "young_adult_fiction",
        "Poetry" to "poetry",
        "Fiction" to "fiction",
        "Others" to "classics"
    )

    // 1 genre -> list of books
    suspend fun getBooksByGenre(genre: String): Result<List<Books>> {
        val subject = genreToSubject[genre] ?: genre.lowercase().replace(" ", "_")
        return try {
            val response = api.getBooksBySubject(subject)
            val books = response.works.orEmpty().map { work ->
                Books(
                    id = work.key?.substringAfterLast("/"),     // "/works/OL1W" -> "OL1W"
                    book_name = work.title,
                    author = work.authors?.firstOrNull()?.name,
                    genre = genre,
                    cover_image = coverUrl(work.coverId)
                )
            }
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Many genres at the SAME time -> one combined list
    suspend fun getBooksForGenres(genres: List<String>): Result<List<Books>> = coroutineScope {
        val results = genres
            .map { genre -> async { getBooksByGenre(genre) } }   // start all together
            .awaitAll()                                          // wait for all

        val allBooks = results
            .flatMap { it.getOrDefault(emptyList()) }
            .distinctBy { it.id }                                // same book in 2 genres -> keep once

        val firstError = results.firstNotNullOfOrNull { it.exceptionOrNull() }

        if (allBooks.isEmpty() && firstError != null) Result.failure(firstError)
        else Result.success(allBooks)
    }

    // Search by title / author
    suspend fun searchBooks(query: String): Result<List<Books>> {
        return try {
            val response = api.searchBooks(query)
            val books = response.docs.orEmpty().map { doc ->
                Books(
                    id = doc.key?.substringAfterLast("/"),
                    book_name = doc.title,
                    author = doc.authorNames?.firstOrNull(),
                    genre = guessGenre(doc.subjects),
                    cover_image = coverUrl(doc.coverId)
                )
            }
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Search results don't come with OUR genre names, so we guess from their subjects
    private fun guessGenre(subjects: List<String>?): String {
        if (subjects.isNullOrEmpty()) return "Others"
        val lowerSubjects = subjects.map { it.lowercase() }

        for ((genre, subject) in genreToSubject) {
            if (genre == "Others") continue
            val word = subject.replace("_", " ")
            if (lowerSubjects.any { it.contains(word) }) return genre
        }
        return "Others"
    }

    private fun coverUrl(coverId: Long?): String? {
        if (coverId == null || coverId <= 0) return null
        return "https://covers.openlibrary.org/b/id/${coverId}-M.jpg"
    }
}