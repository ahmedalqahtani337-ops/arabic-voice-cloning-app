package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.audio.AudioPlayerManager
import com.example.myapplication.audio.AudioRecorderManager
import com.example.myapplication.audio.VoiceCloningApiClient
import com.example.myapplication.data.VoiceLibraryRepository
import com.example.myapplication.model.VoiceProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed interface SynthesisState {
    object Idle : SynthesisState
    object Generating : SynthesisState
    data class Success(val audioFile: File) : SynthesisState
    data class Error(val message: String) : SynthesisState
}

sealed interface CloningState {
    object Idle : CloningState
    object Analyzing : CloningState
    data class Success(val profile: VoiceProfile) : CloningState
    data class Error(val message: String) : CloningState
}

class VoiceAppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VoiceLibraryRepository(application)
    val recorderManager = AudioRecorderManager(application)
    val playerManager = AudioPlayerManager(application)
    private val apiClient = VoiceCloningApiClient(application)

    val voices: StateFlow<List<VoiceProfile>> = repository.voices

    private val _selectedVoice = MutableStateFlow<VoiceProfile?>(null)
    val selectedVoice: StateFlow<VoiceProfile?> = _selectedVoice.asStateFlow()

    private val _synthesisState = MutableStateFlow<SynthesisState>(SynthesisState.Idle)
    val synthesisState: StateFlow<SynthesisState> = _synthesisState.asStateFlow()

    private val _cloningState = MutableStateFlow<CloningState>(CloningState.Idle)
    val cloningState: StateFlow<CloningState> = _cloningState.asStateFlow()

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private var amplitudeJob: Job? = null
    private var progressJob: Job? = null

    init {
        viewModelScope.launch {
            voices.collect { list ->
                if (_selectedVoice.value == null && list.isNotEmpty()) {
                    _selectedVoice.value = list.first()
                }
            }
        }
    }

    fun selectVoice(profile: VoiceProfile) {
        _selectedVoice.value = profile
    }

    fun setApiKey(key: String) {
        _apiKey.value = key
    }

    fun toggleFavorite(voiceId: String) {
        repository.toggleFavorite(voiceId)
    }

    fun deleteVoice(voiceId: String) {
        repository.deleteVoiceProfile(voiceId)
    }

    fun startRecording() {
        val file = recorderManager.startRecording()
        if (file != null) {
            amplitudeJob?.cancel()
            amplitudeJob = viewModelScope.launch {
                while (recorderManager.isRecording.value) {
                    recorderManager.updateAmplitude()
                    delay(50)
                }
            }
        }
    }

    fun stopRecording(): File? {
        amplitudeJob?.cancel()
        return recorderManager.stopRecording()
    }

    fun cancelRecording() {
        amplitudeJob?.cancel()
        recorderManager.cancelRecording()
    }

    fun cloneVoice(
        recordedFile: File,
        name: String,
        accent: String,
        gender: String,
        description: String
    ) {
        viewModelScope.launch {
            _cloningState.value = CloningState.Analyzing
            val result = apiClient.analyzeAndExtractVoiceProfile(
                recordedFile = recordedFile,
                voiceName = name.ifEmpty { "نبرتي المستنسخة" },
                accent = accent,
                gender = gender,
                description = description
            )

            result.onSuccess { profile ->
                repository.addVoiceProfile(profile)
                _selectedVoice.value = profile
                _cloningState.value = CloningState.Success(profile)
            }.onFailure { err ->
                _cloningState.value = CloningState.Error(err.localizedMessage ?: "فشل استنساخ الصوت")
            }
        }
    }

    fun resetCloningState() {
        _cloningState.value = CloningState.Idle
    }

    fun generateSpeech(text: String) {
        val voice = _selectedVoice.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            _synthesisState.value = SynthesisState.Generating
            val result = apiClient.generateArabicSpeech(
                text = text,
                profile = voice,
                apiKey = _apiKey.value.ifBlank { null }
            )

            result.onSuccess { file ->
                _synthesisState.value = SynthesisState.Success(file)
                playAudio(file.absolutePath)
            }.onFailure { err ->
                _synthesisState.value = SynthesisState.Error(err.localizedMessage ?: "فشل توليد الكلام العربي")
            }
        }
    }

    fun playAudio(path: String) {
        playerManager.playAudio(path) {
            progressJob?.cancel()
        }

        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (playerManager.isPlaying.value) {
                playerManager.updateProgress()
                delay(100)
            }
        }
    }

    fun stopAudio() {
        progressJob?.cancel()
        playerManager.stopAudio()
    }

    override fun onCleared() {
        super.onCleared()
        amplitudeJob?.cancel()
        progressJob?.cancel()
        playerManager.stopAudio()
        apiClient.shutdown()
    }
}
