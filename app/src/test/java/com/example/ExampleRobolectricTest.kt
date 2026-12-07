package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.LocalAudioTrack
import com.example.model.LocalPlaylist
import com.example.player.PlaylistRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("RecOnLine", appName)
  }

  @Test
  fun `local audio track duration formatting`() {
    val track = LocalAudioTrack(
        id = "t1",
        title = "Porque Ele Vive",
        artist = "Harpa Cristã",
        durationMs = 245000L,
        uriString = "content://media/audio/1"
    )
    assertEquals("4:05", track.durationFormatted)
  }

  @Test
  fun `playlist repository can save and load playlists`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PlaylistRepository(context)

    val customPlaylists = listOf(
        LocalPlaylist(id = "p1", name = "Vigília & Clamor", trackIds = listOf("t1", "t2")),
        LocalPlaylist(id = "p2", name = "Louvor Matinal", trackIds = listOf("t3"))
    )
    repo.savePlaylists(customPlaylists)

    val loaded = repo.loadPlaylists()
    assertEquals(2, loaded.size)
    assertEquals("Vigília & Clamor", loaded[0].name)
    assertEquals(2, loaded[0].trackIds.size)
    assertTrue(loaded[0].trackIds.contains("t1"))
  }
}
