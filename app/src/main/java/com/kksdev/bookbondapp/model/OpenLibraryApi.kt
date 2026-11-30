package com.kksdev.bookbondapp.model

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

    // https://openlibrary.org/subjects/fantasy.json?limit=20
    @GET("subjects/{subject}.json")
    suspend fun getBooksBySubject(
        @Path("subject") subject: String,
        @Query("limit") limit: Int = 20
    ): SubjectResponse

    // https://openlibrary.org/search.json?q=harry&fields=...&limit=20
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("fields") fields: String = "key,title,author_name,cover_i,subject",
        @Query("limit") limit: Int = 20
    ): SearchResponse
}