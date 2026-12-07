package com.example.player

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.model.LocalAudioTrack
import com.example.model.LocalPlaylist
import org.json.JSONArray
import org.json.JSONObject

class PlaylistRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("reconline_playlists_pref", Context.MODE_PRIVATE)

    private val tag = "PlaylistRepository"

    companion object {
        private const val KEY_PLAYLISTS = "saved_playlists_json"
        private const val KEY_IMPORTED_TRACKS = "saved_imported_tracks_json"
    }

    fun loadPlaylists(): List<LocalPlaylist> {
        val jsonStr = prefs.getString(KEY_PLAYLISTS, null)
        if (jsonStr.isNullOrBlank()) {
            val defaults = listOf(
                LocalPlaylist(
                    id = "pl_default_1",
                    name = "Louvores Favoritos",
                    createdAt = System.currentTimeMillis()
                ),
                LocalPlaylist(
                    id = "pl_default_2",
                    name = "Vigília & Oração",
                    createdAt = System.currentTimeMillis() - 100000
                ),
                LocalPlaylist(
                    id = "pl_default_3",
                    name = "Hinos Clássicos",
                    createdAt = System.currentTimeMillis() - 200000
                )
            )
            savePlaylists(defaults)
            return defaults
        }

        return try {
            val list = mutableListOf<LocalPlaylist>()
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.optString("id")
                val name = obj.optString("name")
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                val trackIdsArray = obj.optJSONArray("trackIds")
                val trackIds = mutableListOf<String>()
                if (trackIdsArray != null) {
                    for (j in 0 until trackIdsArray.length()) {
                        trackIds.add(trackIdsArray.getString(j))
                    }
                }
                list.add(LocalPlaylist(id = id, name = name, createdAt = createdAt, trackIds = trackIds))
            }
            list
        } catch (e: Exception) {
            Log.e(tag, "Erro ao carregar playlists", e)
            emptyList()
        }
    }

    fun savePlaylists(playlists: List<LocalPlaylist>) {
        try {
            val jsonArray = JSONArray()
            for (pl in playlists) {
                val obj = JSONObject()
                obj.put("id", pl.id)
                obj.put("name", pl.name)
                obj.put("createdAt", pl.createdAt)
                val trackIdsArray = JSONArray()
                for (tid in pl.trackIds) {
                    trackIdsArray.put(tid)
                }
                obj.put("trackIds", trackIdsArray)
                jsonArray.put(obj)
            }
            prefs.edit().putString(KEY_PLAYLISTS, jsonArray.toString()).apply()
        } catch (e: Exception) {
            Log.e(tag, "Erro ao salvar playlists", e)
        }
    }

    fun loadImportedTracks(): List<LocalAudioTrack> {
        val jsonStr = prefs.getString(KEY_IMPORTED_TRACKS, null) ?: return emptyList()
        return try {
            val list = mutableListOf<LocalAudioTrack>()
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    LocalAudioTrack(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        artist = obj.optString("artist"),
                        album = obj.optString("album"),
                        durationMs = obj.optLong("durationMs"),
                        uriString = obj.optString("uriString"),
                        fileSizeFormatted = obj.optString("fileSizeFormatted"),
                        isSample = obj.optBoolean("isSample", false)
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e(tag, "Erro ao ler faixas importadas", e)
            emptyList()
        }
    }

    fun saveImportedTracks(tracks: List<LocalAudioTrack>) {
        try {
            val jsonArray = JSONArray()
            for (t in tracks) {
                val obj = JSONObject()
                obj.put("id", t.id)
                obj.put("title", t.title)
                obj.put("artist", t.artist)
                obj.put("album", t.album)
                obj.put("durationMs", t.durationMs)
                obj.put("uriString", t.uriString)
                obj.put("fileSizeFormatted", t.fileSizeFormatted)
                obj.put("isSample", t.isSample)
                jsonArray.put(obj)
            }
            prefs.edit().putString(KEY_IMPORTED_TRACKS, jsonArray.toString()).apply()
        } catch (e: Exception) {
            Log.e(tag, "Erro ao salvar faixas importadas", e)
        }
    }
}
