package com.meridien.musicplayer.data

data class Song(val id: Long,
                val title: String,
                val artist: String,
                val album: String,
                val duration: Long,
                val uri: android.net.Uri,
                val albumArtUri: android.net.Uri?
)
