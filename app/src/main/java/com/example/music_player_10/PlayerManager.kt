package com.example.music_player_10

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import java.io.File

/**
 * Manages the actual playback of media files.
 * Ensures strict state management to prevent "crosstalk" (playing wrong cached content).
 */
object PlayerManager {
    private const val TAG = "PlayerManager"
    private var mediaPlayer: MediaPlayer? = null
    private var currentSong: Song? = null
    
    // SDK Version for iteration
    const val SDK_VERSION = "1.0.1"

    fun init(context: Context) {
        // Initialize resources if needed
    }

    private fun ensurePlayer() {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder() .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()

                )
                setOnCompletionListener {
                    Log.d(TAG, "Playback completed")
                    playNext()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer Error: $what, $extra")
                    // If error occurs, maybe try next song or stop
                    true
                }
            }
        }
    }

    fun play(song: Song) {
        ensurePlayer()
        try {
            Log.d(TAG, "Starting playback for: ${song.title} - ${song.artist}")
            
            // Critical: Reset player to clear any cached/buffered previous song
            mediaPlayer?.reset()
            
            val file = File(song.filePath)
            if (file.exists()) {
                Log.d(TAG, "File found at: ${song.filePath}")
                mediaPlayer?.setDataSource(song.filePath)
                mediaPlayer?.prepare() 
                mediaPlayer?.start()
                currentSong = song
                Log.d(TAG, "Playing... ${song.title}")
            } else {
                 Log.e(TAG, "File NOT found at: ${song.filePath}")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error playing song: ${song.filePath}", e)
        }
    }

    // Toggle Play/Pause
    fun togglePause() {
        ensurePlayer()
        if (mediaPlayer?.isPlaying == true) {
            Log.d(TAG, "Pausing playback")
            mediaPlayer?.pause()
        } else {
            // Check if we have a song loaded or paused
            // MediaPlayer state check would be complex, simplified: 
            // If we have a current song but not playing, try resume.
            if (currentSong != null) {
                 Log.d(TAG, "Resuming playback")
                 mediaPlayer?.start()
            } else {
                 Log.d(TAG, "No song to resume. Playing next.")
                 playNext()
            }
        }
    }

    fun pause() {
        // Standard pause command
        if (mediaPlayer?.isPlaying == true) {
             Log.d(TAG, "Pausing playback")
             mediaPlayer?.pause()
        }
    }

    fun resume() {
        // Standard resume command
        if (currentSong != null && mediaPlayer?.isPlaying == false) {
             Log.d(TAG, "Resuming playback")
             mediaPlayer?.start()
        }
    }

    fun playNext() {
        Log.d(TAG, "Requesting Next Song")
        // 1. Stop current immediately to prevent "ghost" playback from buffer if logic fails
        mediaPlayer?.stop()
        mediaPlayer?.reset() // Clear buffer
        
        // 2. Get next from Queue
        val nextSong = MusicQueueManager.playNext()
        if (nextSong != null) {
            play(nextSong)
        } else {
            Log.d(TAG, "No next song in queue")
        }
    }
    
    fun playPrevious() {
        Log.d(TAG, "Requesting Previous Song")
        mediaPlayer?.stop()
        mediaPlayer?.reset()

        val prevSong = MusicQueueManager.playPrevious()
        if (prevSong != null) {
            play(prevSong)
        } else {
            Log.d(TAG, "No previous song in queue")
        }
    }

    fun playByCommand(query: String, artist: String? = null) {
        Log.d(TAG, "Command received: Play $query ${artist ?: ""}")
        val song = MusicQueueManager.searchAndPlay(query, artist)
        if (song != null) {
            play(song)
        } else {
            Log.d(TAG, "Song not found: $query")
        }
    }
}
