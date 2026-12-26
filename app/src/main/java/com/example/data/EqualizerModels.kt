package com.example.data

val EQ_BAND_LABELS = listOf("31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K")
val EQ_BAND_FREQS_HZ = floatArrayOf(
    31.25f, 62.5f, 125f, 250f, 500f,
    1000f, 2000f, 4000f, 8000f, 16000f
)

data class ReverbSettings(
    val damp: Float = 0f,
    val preDelay: Float = 0f,
    val filter: Float = 0f,
    val preDelayMix: Float = 0f,
    val fade: Float = 0f,
    val size: Float = 0f,
    val mix: Float = 0f
)

data class EqualizerSettings(
    val masterEnabled: Boolean = true,
    val eqEnabled: Boolean = true,
    val toneEnabled: Boolean = true,
    val limiterEnabled: Boolean = true,
    val reverbEnabled: Boolean = false,
    val monoEnabled: Boolean = false,
    val preampDb: Float = 0f,
    val bandsDb: List<Float> = List(10) { 0f },
    val bassPercent: Float = 0f,
    val treblePercent: Float = 0f,
    val balance: Float = 0f,
    val stereoExpandPercent: Float = 0f,
    val reverb: ReverbSettings = ReverbSettings(),
    val maxGainDb: Float = 15f,
    val keepAliveService: Boolean = false,
    val limiterStrength: Float = 0.7f,
    val activePresetName: String = "Flat",
    val activeReverbPresetName: String = "Off"
)

data class EqPresetModel(
    val id: Long = 0L,
    val name: String,
    val category: String,
    val preampDb: Float,
    val bandsDb: List<Float>,
    val bassPercent: Float = 0f,
    val treblePercent: Float = 0f,
    val stereoExpandPercent: Float = 0f,
    val reverb: ReverbSettings = ReverbSettings(),
    val reverbEnabled: Boolean = false,
    val isBuiltIn: Boolean = false
)

data class ReverbPresetModel(
    val name: String,
    val description: String,
    val settings: ReverbSettings
)

object BuiltInPresets {
    val eqPresets: List<EqPresetModel> = listOf(
        EqPresetModel(
            id = -1, name = "Flat", category = "Reference",
            preampDb = 0f,
            bandsDb = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -2, name = "Bass & Treble", category = "Signature",
            preampDb = -2.5f,
            bandsDb = listOf(6.5f, 5.5f, 3.0f, 0.5f, -1.5f, -1.0f, 1.5f, 3.5f, 5.5f, 6.0f),
            bassPercent = 35f, treblePercent = 25f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -3, name = "Deep Bass", category = "Bass",
            preampDb = -3.0f,
            bandsDb = listOf(8.5f, 7.5f, 5.5f, 2.5f, 0.0f, -1.0f, -0.5f, 0.5f, 1.0f, 1.0f),
            bassPercent = 55f, treblePercent = 10f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -4, name = "Rock", category = "Genre",
            preampDb = -2.0f,
            bandsDb = listOf(5.0f, 4.0f, 2.0f, -1.0f, -2.5f, -1.0f, 2.0f, 4.0f, 5.0f, 4.5f),
            stereoExpandPercent = 15f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -5, name = "EDM / Club", category = "Genre",
            preampDb = -3.5f,
            bandsDb = listOf(7.5f, 6.5f, 3.5f, 0.0f, -2.0f, -0.5f, 2.0f, 4.5f, 6.0f, 6.5f),
            bassPercent = 45f, treblePercent = 30f, stereoExpandPercent = 35f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -6, name = "Vocal Clarity", category = "Voice",
            preampDb = -1.0f,
            bandsDb = listOf(-3.0f, -2.5f, -1.0f, 1.0f, 3.5f, 4.5f, 4.0f, 2.5f, 1.0f, -0.5f),
            treblePercent = 15f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -7, name = "Acoustic", category = "Genre",
            preampDb = -1.5f,
            bandsDb = listOf(3.0f, 2.5f, 1.5f, 0.5f, 1.5f, 2.0f, 3.0f, 3.5f, 2.5f, 2.0f),
            stereoExpandPercent = 20f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -8, name = "Hip-Hop", category = "Bass",
            preampDb = -3.0f,
            bandsDb = listOf(7.0f, 6.0f, 3.0f, 0.5f, -1.0f, -0.5f, 1.0f, 2.0f, 3.5f, 4.0f),
            bassPercent = 40f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -9, name = "Jazz", category = "Genre",
            preampDb = -1.0f,
            bandsDb = listOf(2.5f, 2.0f, 1.0f, 1.5f, -1.0f, -1.0f, 1.0f, 2.5f, 3.5f, 3.0f),
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -10, name = "Classical", category = "Genre",
            preampDb = -1.5f,
            bandsDb = listOf(3.0f, 2.5f, 1.5f, 0.0f, -0.5f, 0.0f, 1.5f, 3.0f, 3.5f, 4.0f),
            stereoExpandPercent = 25f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -11, name = "Phone Speaker Boost", category = "Device",
            preampDb = 2.0f,
            bandsDb = listOf(-4.0f, -2.0f, 2.5f, 3.5f, 3.0f, 2.5f, 3.5f, 4.0f, 3.0f, 1.5f),
            treblePercent = 20f,
            isBuiltIn = true
        ),
        EqPresetModel(
            id = -12, name = "Headphone Wide", category = "Device",
            preampDb = -2.0f,
            bandsDb = listOf(4.5f, 4.0f, 2.0f, 0.0f, -0.5f, 0.5f, 2.0f, 3.5f, 4.5f, 4.0f),
            stereoExpandPercent = 50f,
            isBuiltIn = true
        )
    )

    val reverbPresets: List<ReverbPresetModel> = listOf(
        ReverbPresetModel(
            name = "Off",
            description = "Dry signal bypass",
            settings = ReverbSettings()
        ),
        ReverbPresetModel(
            name = "Small Room",
            description = "Tight intimate reflections",
            settings = ReverbSettings(
                damp = 0.65f, preDelay = 0.08f, filter = 0.45f,
                preDelayMix = 0.25f, fade = 0.22f, size = 0.28f, mix = 0.22f
            )
        ),
        ReverbPresetModel(
            name = "Studio",
            description = "Balanced warm control room",
            settings = ReverbSettings(
                damp = 0.52f, preDelay = 0.14f, filter = 0.35f,
                preDelayMix = 0.35f, fade = 0.36f, size = 0.42f, mix = 0.28f
            )
        ),
        ReverbPresetModel(
            name = "Plate",
            description = "Smooth bright vocal sheen",
            settings = ReverbSettings(
                damp = 0.30f, preDelay = 0.20f, filter = 0.20f,
                preDelayMix = 0.40f, fade = 0.58f, size = 0.62f, mix = 0.34f
            )
        ),
        ReverbPresetModel(
            name = "Concert Hall",
            description = "Lush wide acoustic space",
            settings = ReverbSettings(
                damp = 0.42f, preDelay = 0.36f, filter = 0.28f,
                preDelayMix = 0.52f, fade = 0.72f, size = 0.80f, mix = 0.42f
            )
        ),
        ReverbPresetModel(
            name = "Arena",
            description = "Massive live stadium decay",
            settings = ReverbSettings(
                damp = 0.48f, preDelay = 0.55f, filter = 0.40f,
                preDelayMix = 0.60f, fade = 0.88f, size = 0.94f, mix = 0.48f
            )
        ),
        ReverbPresetModel(
            name = "Deep Cave",
            description = "Dark trailing echo ambience",
            settings = ReverbSettings(
                damp = 0.75f, preDelay = 0.62f, filter = 0.68f,
                preDelayMix = 0.70f, fade = 0.95f, size = 0.96f, mix = 0.55f
            )
        )
    )
}
