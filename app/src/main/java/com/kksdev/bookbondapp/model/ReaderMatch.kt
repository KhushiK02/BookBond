package com.kksdev.bookbondapp.model

data class ReaderMatch(
    val user: User,                  // the other reader
    val matchPercent: Int,           // 0 to 100
    val commonGenres: List<String>   // genres you both picked
)