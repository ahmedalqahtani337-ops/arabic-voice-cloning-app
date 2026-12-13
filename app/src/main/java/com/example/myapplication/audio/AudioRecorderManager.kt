package com.example.myapplication.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException

class AudioRecorderManager(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var currentFile: File? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    fun startRecording(outputFileName: String = "voice_sample_${System.currentTimeMillis()}.mp4"): File? {
        try {
            val audioDir = File(context.filesDir, "audio_samples").apply {
                if (!exists()) mkdirs()
            }
            val outputFile = File(audioDir, outputFileName)
            currentFile = outputFile

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            _isRecording.value = true
            Log.d("AudioRecorderManager", "Started recording to ${outputFile.absolutePath}")
            return outputFile
        } catch (e: Exception) {
            Log.e("AudioRecorderManager", "Failed to start recording", e)
            stopRecording()
            return null
        }
    }

    fun updateAmplitude() {
        if (_isRecording.value) {
            mediaRecorder?.let { recorder ->
                try {
                    val maxAmp = recorder.maxAmplitude
                    // Normalize amplitude to 0.0 .. 1.0 range
                    val normalized = (maxAmp / 32767f).coerceIn(0f, 1f)
                    _amplitude.value = normalized
                } catch (e: Exception) {
                    _amplitude.value = 0f
                }
            }
        }
    }

    fun stopRecording(): File? {
        if (!_isRecording.value && mediaRecorder == null) return currentFile

        try {
            mediaRecorder?.apply {
                try {
                    stop()
                } catch (e: RuntimeException) {
                    // Recording was stopped immediately after start
                    currentFile?.delete()
                }
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderManager", "Error stopping recorder", e)
        } finally {
            mediaRecorder = null
            _isRecording.value = false
            _amplitude.value = 0f
        }

        val result = currentFile
        Log.d("AudioRecorderManager", "Stopped recording, file: ${result?.absolutePath}")
        return result
    }

    fun cancelRecording() {
        stopRecording()
        currentFile?.delete()
        currentFile = null
    }
}
