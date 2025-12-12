package com.example.music_player_10

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val filePath: String, // Or URL
    val version: Long = 1L // For data versioning
)
