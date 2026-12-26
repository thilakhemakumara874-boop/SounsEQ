package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.DspEngineStatus
import com.example.audio.OutputDeviceInfo
import com.example.ui.components.LiveOutputGlowBar
import com.example.ui.components.RackPillButton
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ControlBorderSubtle
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeBright
import com.example.ui.theme.PanelDark
import com.example.ui.theme.PanelElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OutputScreen(
    outputDevice: OutputDeviceInfo,
    dspStatus: DspEngineStatus,
    masterEnabled: Boolean,
    spectrumBands: FloatArray,
    peakLevel: Float,
    onToggleTestAudio: () -> Unit,
    onReattachDsp: () -> Unit,
    onRefreshPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onRefreshPermissions()
    }

    val deviceIcon = when {
        outputDevice.typeLabel.contains("Wireless", ignoreCase = true) -> Icons.Rounded.BluetoothAudio
        outputDevice.typeLabel.contains("USB", ignoreCase = true) -> Icons.Rounded.Usb
        outputDevice.isExternal -> Icons.Rounded.Headphones
        else -> Icons.Rounded.Speaker
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Media Output",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "System-wide Session 0 routing & live diagnostics",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            RackPillButton(
                text = "Re-Attach",
                isToggle = false,
                onClick = onReattachDsp,
                testTag = "reattach_dsp_button"
            )
        }

        // Active Output Device Hero Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = PanelDark,
            border = BorderStroke(
                1.dp,
                if (masterEnabled && dspStatus.attachedToGlobalMix) NeonLime.copy(alpha = 0.5f)
                else ControlBorderSubtle
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(PanelElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = deviceIcon,
                        contentDescription = null,
                        tint = if (masterEnabled) NeonLimeBright else TextMuted,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = outputDevice.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${outputDevice.typeLabel} • ${outputDevice.sampleRateHz} Hz • ${dspStatus.engineMode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Live Audio Spectrum Visualizer Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = PanelDark,
            border = BorderStroke(1.dp, ControlBorderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = NeonLimeBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Live Output Spectrum",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = if (dspStatus.supportsVisualizer) {
                            "Peak ${(peakLevel * 100).toInt()}%"
                        } else {
                            "Standby"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (dspStatus.supportsVisualizer) NeonLimeBright else TextMuted
                    )
                }

                LiveOutputGlowBar(
                    bands = spectrumBands,
                    active = masterEnabled && dspStatus.supportsVisualizer,
                    onClick = {
                        if (!dspStatus.hasRecordAudioPermission) {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )

                if (!dspStatus.hasRecordAudioPermission) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Grant audio permission only if you want real-time FFT visualization. EQ works without it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        RackPillButton(
                            text = "Enable",
                            isToggle = false,
                            onClick = {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            },
                            testTag = "enable_visualizer_permission"
                        )
                    }
                }
            }
        }

        // Studio Audition Signal Generator Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = PanelDark,
            border = BorderStroke(
                1.dp,
                if (dspStatus.isTestTonePlaying) NeonLime.copy(alpha = 0.6f) else ControlBorderSubtle
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Audition Reference Tone",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (dspStatus.isTestTonePlaying) {
                            "Playing broadband harmonic chord through global EQ & reverb"
                        } else {
                            "Play a gentle studio signal to hear EQ, Balance, Stereo & Reverb immediately"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    onClick = onToggleTestAudio,
                    modifier = Modifier.testTag("toggle_test_tone_button"),
                    shape = RoundedCornerShape(50),
                    color = if (dspStatus.isTestTonePlaying) NeonLime else PanelElevated,
                    border = BorderStroke(1.2.dp, NeonLime)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (dspStatus.isTestTonePlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (dspStatus.isTestTonePlaying) PanelDark else NeonLimeBright
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (dspStatus.isTestTonePlaying) "Stop" else "Test",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (dspStatus.isTestTonePlaying) PanelDark else NeonLimeBright
                        )
                    }
                }
            }
        }

        // Hardware DSP Modules Status Grid
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = PanelDark,
            border = BorderStroke(1.dp, ControlBorderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DSP Signal Chain",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DiagnosticStatusRow("10-Band EQ & Preamp", dspStatus.attachedToGlobalMix)
                DiagnosticStatusRow("Bass / Treble Shelves", dspStatus.supportsDynamicsProcessing || dspStatus.attachedToGlobalMix)
                DiagnosticStatusRow("L/R Per-Channel Balance", dspStatus.supportsDynamicsProcessing)
                DiagnosticStatusRow("Stereo Expand (Virtualizer)", dspStatus.supportsVirtualizer)
                DiagnosticStatusRow("Environmental Reverb", dspStatus.supportsReverb)
                DiagnosticStatusRow("Live FFT Visualizer", dspStatus.supportsVisualizer)

                if (!dspStatus.attachedToGlobalMix && dspStatus.lastError != null) {
                    Text(
                        text = "Note: Global audio session 0 effects are restricted on this device/emulator (${dspStatus.lastError}). On physical Android devices, audio routes directly through hardware DSP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AlertAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticStatusRow(label: String, available: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (available) NeonLime else AlertAmber)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (available) "Ready" else "Limited",
                style = MaterialTheme.typography.labelSmall,
                color = if (available) NeonLimeBright else AlertAmber
            )
        }
    }
}
