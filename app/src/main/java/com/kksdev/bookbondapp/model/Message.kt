package com.kksdev.bookbondapp.model

data class Message(
    var id: String? = null,        // filled in after reading, not saved
    var senderId: String? = null,
    var text: String? = null,
    var timestamp: Long = 0
)