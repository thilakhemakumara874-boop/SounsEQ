package com.example.audio

data class OutputDeviceInfo(
    val name: String = "Phone Speaker",
    val typeLabel: String = "Built-in",
    val isExternal: Boolean = false,
    val sampleRateHz: Int = 48000
)

data class DspEngineStatus(
    val engineMode: String = "DynamicsProcessing (10-Band)",
    val attachedToGlobalMix: Boolean = false,
    val supportsDynamicsProcessing: Boolean = false,
    val supportsVirtualizer: Boolean = false,
    val supportsReverb: Boolean = false,
    val supportsVisualizer: Boolean = false,
    val hasRecordAudioPermission: Boolean = false,
    val isTestTonePlaying: Boolean = false,
    val sessionId: Int = 0,
    val lastError: String? = null
)
