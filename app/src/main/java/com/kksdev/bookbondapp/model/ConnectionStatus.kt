package com.kksdev.bookbondapp.model

enum class ConnectionStatus {
    NONE,               // no relationship yet
    REQUEST_SENT,       // I sent them a request
    REQUEST_RECEIVED,   // they sent me a request
    CONNECTED
}