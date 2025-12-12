package com.example.music_player_10

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Receiver to handle commands sent via ADB.
 * Usage: adb shell am broadcast -a com.example.music_player.ACTION_CMD --es command "play" --es query "SongName"
 */
class AdbCommandReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_CMD = "com.example.music_player.ACTION_CMD"
        const val EXTRA_COMMAND = "command" // play, pause, next, add, previous
        const val EXTRA_QUERY = "query"
        const val EXTRA_ARTIST = "artist"
        const val EXTRA_TITLE = "title"
        const val EXTRA_PATH = "path"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_CMD) {
            val command = intent.getStringExtra(EXTRA_COMMAND)
            Log.d("AdbReceiver", "Received command: $command")
            
            when (command) {
                "play" -> {
                    val query = intent.getStringExtra(EXTRA_QUERY)
                    val artist = intent.getStringExtra(EXTRA_ARTIST)
                    Log.d("AdbReceiver", "Play request: query=$query, artist=$artist")
                    if (!query.isNullOrEmpty()) {
                        PlayerManager.playByCommand(query, artist)
                    } else {
                        // 如果没有 query，逻辑也改为 togglePause 以符合语音交互习惯
                        // 或者是 resume
                        PlayerManager.resume()
                    }
                }
                "pause" -> {
                    // 这里的 "pause" 命令现在将表现为 toggle (暂停/继续)
                    Log.d("AdbReceiver", "Toggle Pause request")
                    PlayerManager.togglePause()
                }
                "next" -> {
                    Log.d("AdbReceiver", "Next song request")
                    PlayerManager.playNext()
                }
                "previous" -> {
                    Log.d("AdbReceiver", "Previous song request")
                    PlayerManager.playPrevious()
                }
                "add" -> {
                    val title = intent.getStringExtra(EXTRA_TITLE)
                    val artist = intent.getStringExtra(EXTRA_ARTIST)
                    val path = intent.getStringExtra(EXTRA_PATH)
                    if (title != null && artist != null && path != null) {
                        val newSong = Song(System.currentTimeMillis().toString(), title, artist, path)
                        MusicQueueManager.addNewSongToLibrary(newSong)
                        Log.d("AdbReceiver", "Added new song: $title at $path")
                    } else {
                        Log.e("AdbReceiver", "Add song failed: missing params")
                    }
                }
                else -> Log.w("AdbReceiver", "Unknown command: $command")
            }
        }
    }
}
