package com.kksdev.bookbondapp.model

data class ConnectionRequest(
    var fromId: String? = null,
    var fromName: String? = null,
    var fromAvatar: String? = null,
    var timestamp: Long = 0
)