package com.meridien.musicplayer.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

val Context.dataStore by preferencesDataStore(name = "playlists")

class PlaylistRepository(private val context: Context) {

    private val PLAYLISTS_KEY = stringPreferencesKey("playlists_json")

    val playlists: Flow<List<Playlist>> = context.dataStore.data.map { prefs ->
        val json = prefs[PLAYLISTS_KEY] ?: "[]"
        parsePlaylists(json)
    }

    suspend fun createPlaylist(name: String) {
        context.dataStore.edit { prefs ->
            val current = parsePlaylists(prefs[PLAYLISTS_KEY] ?: "[]").toMutableList()
            current.add(Playlist(name = name))
            prefs[PLAYLISTS_KEY] = serializePlaylists(current)
        }
    }

    suspend fun deletePlaylist(playlistId: String) {
        context.dataStore.edit { prefs ->
            val current = parsePlaylists(prefs[PLAYLISTS_KEY] ?: "[]").toMutableList()
            current.removeAll { it.id == playlistId }
            prefs[PLAYLISTS_KEY] = serializePlaylists(current)
        }
    }

    suspend fun addSongToPlaylist(playlistId: String, songId: Long) {
        context.dataStore.edit { prefs ->
            val current = parsePlaylists(prefs[PLAYLISTS_KEY] ?: "[]").toMutableList()
            val index = current.indexOfFirst { it.id == playlistId }
            if (index >= 0) {
                val playlist = current[index]
                if (songId !in playlist.songIds) {
                    current[index] = playlist.copy(songIds = playlist.songIds + songId)
                }
            }
            prefs[PLAYLISTS_KEY] = serializePlaylists(current)
        }
    }

    suspend fun removeSongFromPlaylist(playlistId: String, songId: Long) {
        context.dataStore.edit { prefs ->
            val current = parsePlaylists(prefs[PLAYLISTS_KEY] ?: "[]").toMutableList()
            val index = current.indexOfFirst { it.id == playlistId }
            if (index >= 0) {
                val playlist = current[index]
                current[index] = playlist.copy(songIds = playlist.songIds - songId)
            }
            prefs[PLAYLISTS_KEY] = serializePlaylists(current)
        }
    }

    private fun parsePlaylists(json: String): List<Playlist> {
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                val songIds = obj.getJSONArray("songIds")
                Playlist(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    songIds = (0 until songIds.length()).map { songIds.getLong(it) }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializePlaylists(playlists: List<Playlist>): String {
        val array = JSONArray()
        playlists.forEach { playlist ->
            val obj = JSONObject()
            obj.put("id", playlist.id)
            obj.put("name", playlist.name)
            val songIds = JSONArray()
            playlist.songIds.forEach { songIds.put(it) }
            obj.put("songIds", songIds)
            array.put(obj)
        }
        return array.toString()
    }
}