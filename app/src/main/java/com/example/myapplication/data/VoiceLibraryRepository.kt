package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences
import com.example.myapplication.model.VoiceProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class VoiceLibraryRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("voice_library_prefs", Context.MODE_PRIVATE)

    private val _voices = MutableStateFlow<List<VoiceProfile>>(emptyList())
    val voices: StateFlow<List<VoiceProfile>> = _voices.asStateFlow()

    init {
        loadVoices()
    }

    fun loadVoices() {
        val savedJson = prefs.getString("saved_voices", null)
        val list = mutableListOf<VoiceProfile>()

        // Always include default presets
        list.addAll(VoiceProfile.getDefaultPresets())

        if (!savedJson.isNullOrEmpty()) {
            try {
                val jsonArray = JSONArray(savedJson)
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val profile = VoiceProfile(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        accent = obj.optString("accent", "عربي فصيح"),
                        gender = obj.optString("gender", "رجل"),
                        sampleAudioPath = obj.optString("sampleAudioPath").takeIf { it.isNotEmpty() },
                        pitch = obj.optDouble("pitch", 1.0).toFloat(),
                        speed = obj.optDouble("speed", 1.0).toFloat(),
                        stability = obj.optDouble("stability", 0.75).toFloat(),
                        description = obj.optString("description"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        isFavorite = obj.optBoolean("isFavorite", false),
                        isPreset = false
                    )
                    list.add(profile)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        _voices.value = list
    }

    fun addVoiceProfile(profile: VoiceProfile) {
        val current = _voices.value.toMutableList()
        current.add(0, profile) // Add at top
        _voices.value = current
        saveCustomVoices(current.filter { !it.isPreset })
    }

    fun toggleFavorite(voiceId: String) {
        val updated = _voices.value.map { profile ->
            if (profile.id == voiceId) {
                profile.copy(isFavorite = !profile.isFavorite)
            } else {
                profile
            }
        }
        _voices.value = updated
        saveCustomVoices(updated.filter { !it.isPreset })
    }

    fun deleteVoiceProfile(voiceId: String) {
        val updated = _voices.value.filter { it.id != voiceId || it.isPreset }
        _voices.value = updated
        saveCustomVoices(updated.filter { !it.isPreset })
    }

    private fun saveCustomVoices(customList: List<VoiceProfile>) {
        try {
            val jsonArray = JSONArray()
            for (profile in customList) {
                val obj = JSONObject().apply {
                    put("id", profile.id)
                    put("name", profile.name)
                    put("accent", profile.accent)
                    put("gender", profile.gender)
                    put("sampleAudioPath", profile.sampleAudioPath ?: "")
                    put("pitch", profile.pitch)
                    put("speed", profile.speed)
                    put("stability", profile.stability)
                    put("description", profile.description)
                    put("createdAt", profile.createdAt)
                    put("isFavorite", profile.isFavorite)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString("saved_voices", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
