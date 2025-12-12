package com.example.music_player_10

import java.util.ArrayList

object MusicQueueManager {

    private val playlistIds = ArrayList<String>()
    private var currentSongIndex = -1
    
    // Dependency on Repository (Abstraction)
    private val repository: SongRepository = InMemorySongRepository

    fun playNext(): Song? {
        // 每次切歌前，检查一下曲库是否有更新
        val allRepoIds = repository.getAllSongIds()
        if (allRepoIds.size != playlistIds.size) {
            syncPlaylist(allRepoIds)
        }

        if (playlistIds.isEmpty()) return null
        
        // 环形队列逻辑
        currentSongIndex = (currentSongIndex + 1) % playlistIds.size
        
        val nextSongId = playlistIds[currentSongIndex]
        return repository.getSongById(nextSongId)
    }
    
    fun playPrevious(): Song? {
         val allRepoIds = repository.getAllSongIds()
         if (allRepoIds.size != playlistIds.size) {
             syncPlaylist(allRepoIds)
         }

         if (playlistIds.isEmpty()) return null
         
         currentSongIndex--
         // 环形队列逻辑
         if (currentSongIndex < 0) {
             currentSongIndex = playlistIds.size - 1
         }
         
         val prevSongId = playlistIds[currentSongIndex]
         return repository.getSongById(prevSongId)
    }

    private fun syncPlaylist(allIds: List<String>) {
        val currentId = if (currentSongIndex >= 0 && currentSongIndex < playlistIds.size) {
            playlistIds[currentSongIndex]
        } else null

        playlistIds.clear()
        playlistIds.addAll(allIds)

        // 尝试恢复索引位置
        if (currentId != null) {
            val newIndex = playlistIds.indexOf(currentId)
            if (newIndex != -1) {
                currentSongIndex = newIndex
            } else {
                currentSongIndex = -1
            }
        } else {
            currentSongIndex = -1
        }
    }

    fun getCurrentSong(): Song? {
        if (currentSongIndex in playlistIds.indices) {
             val id = playlistIds[currentSongIndex]
             return repository.getSongById(id)
        }
        return null
    }

    fun searchAndPlay(keyword: String, artist: String? = null): Song? {
        val matches = repository.search(keyword, artist)
            .sortedByDescending { 
                if (artist != null && it.artist.equals(artist, ignoreCase = true)) 2 else 1
            }

        if (matches.isNotEmpty()) {
            playlistIds.clear()
            matches.forEach { playlistIds.add(it.id) }
            currentSongIndex = 0
            return matches[0]
        }
        return null
    }
    
    fun resetQueue() {
        playlistIds.clear()
        currentSongIndex = -1
    }
    
    fun addNewSongToLibrary(song: Song) {
        repository.addSong(song)
    }
}
