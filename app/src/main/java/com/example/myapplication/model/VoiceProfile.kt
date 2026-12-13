package com.example.myapplication.model

import java.util.UUID

data class VoiceProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val accent: String = "عربي فصيح",
    val gender: String = "رجل",
    val sampleAudioPath: String? = null,
    val pitch: Float = 1.0f,
    val speed: Float = 1.0f,
    val stability: Float = 0.75f,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val isPreset: Boolean = false
) {
    companion object {
        fun getDefaultPresets(): List<VoiceProfile> {
            return listOf(
                VoiceProfile(
                    id = "preset_rawi_1",
                    name = "الراوي العربي الفصيح",
                    accent = "عربي فصيح",
                    gender = "رجل",
                    pitch = 0.95f,
                    speed = 0.9f,
                    stability = 0.85f,
                    description = "نبرة صوت عميقة ومناسبة لقراءة المقالات والسرد التوثيقي",
                    isPreset = true,
                    isFavorite = true
                ),
                VoiceProfile(
                    id = "preset_female_news",
                    name = "مذيعة الأخبار الرسمية",
                    accent = "عربي فصيح",
                    gender = "امرأة",
                    pitch = 1.1f,
                    speed = 1.0f,
                    stability = 0.90f,
                    description = "صوت واضح ورسمي بالنطق الفصيح الصحيح",
                    isPreset = true,
                    isFavorite = true
                ),
                VoiceProfile(
                    id = "preset_khaleeji",
                    name = "نبرة خليجية دافئة",
                    accent = "خليجي",
                    gender = "رجل",
                    pitch = 1.0f,
                    speed = 0.95f,
                    stability = 0.80f,
                    description = "نبرة صوتية ودية بلمسة خليجية مميزة",
                    isPreset = true
                ),
                VoiceProfile(
                    id = "preset_masri",
                    name = "نبرة مصرية تعبيرية",
                    accent = "مصري",
                    gender = "رجل",
                    pitch = 1.05f,
                    speed = 1.05f,
                    stability = 0.70f,
                    description = "نبرة حيوية مليئة بالتعبير والنشاط",
                    isPreset = true
                )
            )
        }
    }
}
