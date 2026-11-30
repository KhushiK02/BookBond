package com.kksdev.bookbondapp.model

data class User(

    var id: String? = null,
    var userName: String? = null,
    var emailId: String? = null,
    var dob: String? = null,
    var bio: String? = null,
    var selectedBooks: Map<String, Books>? = null,
    var selectedGenres: List<String>? = null,
    var selectedAvatar: String? = null
)