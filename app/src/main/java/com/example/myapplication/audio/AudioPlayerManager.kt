package com.example.myapplication.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class AudioPlayerManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPath = MutableStateFlow<String?>(null)
    val currentPath: StateFlow<String?> = _currentPath.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f)
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    fun playAudio(audioPath: String, onComplete: () -> Unit = {}) {
        stopAudio()

        try {
            val player = MediaPlayer().apply {
                if (audioPath.startsWith("http://") || audioPath.startsWith("https://")) {
                    setDataSource(audioPath)
                } else if (audioPath.startsWith("content://")) {
                    setDataSource(context, Uri.parse(audioPath))
                } else {
                    val file = File(audioPath)
                    if (file.exists()) {
                        setDataSource(file.absolutePath)
                    } else {
                        Log.e("AudioPlayerManager", "File does not exist: $audioPath")
                        return
                    }
                }

                setOnCompletionListener {
                    _isPlaying.value = false
                    _playbackProgress.value = 1.0f
                    onComplete()
                }

                setOnErrorListener { _, what, extra ->
                    Log.e("AudioPlayerManager", "MediaPlayer error: what=$what extra=$extra")
                    _isPlaying.value = false
                    true
                }

                prepare()
                start()
            }

            mediaPlayer = player
            _currentPath.value = audioPath
            _isPlaying.value = true
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Error playing audio from $audioPath", e)
            _isPlaying.value = false
        }
    }

    fun updateProgress() {
        mediaPlayer?.let { player ->
            if (player.isPlaying && player.duration > 0) {
                _playbackProgress.value = player.currentPosition.toFloat() / player.duration.toFloat()
            }
        }
    }

    fun pauseAudio() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
                _isPlaying.value = false
            }
        }
    }

    fun resumeAudio() {
        mediaPlayer?.let { player ->
            if (!player.isPlaying) {
                player.start()
                _isPlaying.value = true
            }
        }
    }

    fun stopAudio() {
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            } catch (e: Exception) {
                Log.e("AudioPlayerManager", "Error releasing player", e)
            }
        }
        mediaPlayer = null
        _isPlaying.value = false
        _playbackProgress.value = 0f
    }
}
