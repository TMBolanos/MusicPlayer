package com.meridien.musicplayer.data

data class Playlist(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val songIds: List<Long> = emptyList()
)