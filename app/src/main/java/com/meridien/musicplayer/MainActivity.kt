package com.meridien.musicplayer

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.meridien.musicplayer.data.Playlist
import com.meridien.musicplayer.ui.MusicViewModel
import com.meridien.musicplayer.ui.screens.HomeScreen
import com.meridien.musicplayer.ui.screens.PlaylistDetailScreen
import com.meridien.musicplayer.ui.screens.PlaylistScreen
import com.meridien.musicplayer.ui.screens.PlayerScreen
import com.meridien.musicplayer.ui.theme.MusicPlayerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MusicViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val audioGranted = permissions[Manifest.permission.READ_MEDIA_AUDIO] == true ||
                permissions[Manifest.permission.READ_EXTERNAL_STORAGE] == true
        if (audioGranted) {
            viewModel.loadSongs(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Solicitar permisos
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        permissionLauncher.launch(permissions.toTypedArray())
        viewModel.initController(this)

        setContent {
            MusicPlayerTheme {
                MusicPlayerApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MusicPlayerApp(viewModel: MusicViewModel) {
    var currentScreen by remember { mutableStateOf("home") }
    var selectedPlaylist by remember { mutableStateOf<Playlist?>(null) }

    when (currentScreen) {
        "home" -> HomeScreen(
            viewModel = viewModel,
            onSongClick = { index ->
                viewModel.playSong(index)
                currentScreen = "player"
            },
            onPlaylistsClick = { currentScreen = "playlists" }
        )
        "player" -> PlayerScreen(
            viewModel = viewModel,
            onBack = { currentScreen = "home" }
        )
        "playlists" -> PlaylistScreen(
            viewModel = viewModel,
            onPlaylistClick = { playlist ->
                selectedPlaylist = playlist
                currentScreen = "playlist_detail"
            },
            onBack = { currentScreen = "home" }
        )
        "playlist_detail" -> selectedPlaylist?.let { playlist ->
            PlaylistDetailScreen(
                playlist = playlist,
                viewModel = viewModel,
                onBack = { currentScreen = "playlists" }
            )
        }
    }
}