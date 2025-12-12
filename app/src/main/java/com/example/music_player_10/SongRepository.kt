package com.example.music_player_10

import java.io.File
import android.util.Log

/**
 * Data abstraction layer.
 */
interface SongRepository {
    fun getAllSongs(): List<Song>
    fun getAllSongIds(): List<String>
    fun addSong(song: Song)
    fun search(keyword: String, artist: String?): List<Song>
    fun getSongById(id: String): Song?
    fun refreshLibrary()
}

object InMemorySongRepository : SongRepository {
    private val songs = ArrayList<Song>()

    // 初始时不加载，等待权限授予后调用 refreshLibrary()
    init {
        // 可以保留一个空的或者默认的，但为了响应你的需求“直接读取”，我们主要依赖 refreshLibrary
    }

    override fun refreshLibrary() {
        songs.clear()
        val musicDirPath = "/storage/emulated/0/Music/"
        val musicDir = File(musicDirPath)
        
        Log.d("SongRepository", "Scanning music directory: $musicDirPath")
        
        if (musicDir.exists() && musicDir.isDirectory) {
            val files = musicDir.listFiles()
            if (files != null) {
                for (file in files) {
                    if (file.isFile && file.name.endsWith(".mp3", true)) {
                        // 简单的元数据提取：文件名作为标题，未知歌手
                        // 实际开发中可以使用 MediaMetadataRetriever 解析 ID3 标签
                        val title = file.nameWithoutExtension
                        val song = Song(
                            id = file.absolutePath.hashCode().toString(), // 使用路径哈希作为唯一ID
                            title = title,
                            artist = "本地音乐", 
                            filePath = file.absolutePath
                        )
                        songs.add(song)
                        Log.d("SongRepository", "Loaded song: ${song.title} path: ${song.filePath}")
                    }
                }
            }
        } else {
            Log.e("SongRepository", "Music directory not found or is not a directory.")
        }
    }

    override fun getAllSongs(): List<Song> {
        return ArrayList(songs)
    }

    override fun getAllSongIds(): List<String> {
        return songs.map { it.id }
    }

    override fun addSong(song: Song) {
        songs.add(song)
    }

    override fun search(keyword: String, artist: String?): List<Song> {
        return songs.filter { song ->
            val titleMatch = song.title.contains(keyword, ignoreCase = true)
            // 如果本地文件没有歌手信息，忽略歌手匹配或只匹配"本地音乐"
            // 这里逻辑放宽：只要标题匹配即可，除非强制要求歌手
            val artistMatch = if (artist != null) song.artist.contains(artist, ignoreCase = true) else true
            titleMatch && artistMatch
        }
    }

    override fun getSongById(id: String): Song? {
        return songs.find { it.id == id }
    }
}
