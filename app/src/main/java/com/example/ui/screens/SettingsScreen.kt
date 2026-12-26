package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EqualizerSettings
import com.example.ui.components.RackPillButton
import com.example.ui.theme.ControlBorder
import com.example.ui.theme.ControlBorderSubtle
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeBright
import com.example.ui.theme.PanelDark
import com.example.ui.theme.PanelElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun SettingsScreen(
    settings: EqualizerSettings,
    onToggleKeepAlive: (Boolean) -> Unit,
    onMaxGainChange: (Float) -> Unit,
    onLimiterStrengthChange: (Float) -> Unit,
    onResetFlat: () -> Unit,
    onResetToneOutput: () -> Unit,
    onResetReverb: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        // Service can still run on Android 13+; notification appears if allowed.
        onToggleKeepAlive(true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Engine behavior, headroom & background persistence",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // Background Keep-Alive Foreground Service Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = PanelDark,
            border = BorderStroke(1.dp, ControlBorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Keep Active in Background",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Runs a quiet media playback service so your EQ stays active across Spotify, YouTube, and other apps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = settings.keepAliveService,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onToggleKeepAlive(enable)
                        }
                    },
                    modifier = Modifier.testTag("switch_keep_alive"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VoidBlack,
                        checkedTrackColor = NeonLime,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = PanelElevated,
                        uncheckedBorderColor = ControlBorder
                    )
                )
            }
        }

        // EQ Headroom Range Card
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
                Text(
                    text = "EQ Band Range",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Choose finer precision (±12 dB) or full console range (±15 dB).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RackPillButton(
                        text = "±12 dB",
                        active = settings.maxGainDb <= 12f,
                        onClick = { onMaxGainChange(12f) },
                        modifier = Modifier.weight(1f),
                        testTag = "range_12db"
                    )
                    RackPillButton(
                        text = "±15 dB",
                        active = settings.maxGainDb > 12f,
                        onClick = { onMaxGainChange(15f) },
                        modifier = Modifier.weight(1f),
                        testTag = "range_15db"
                    )
                }
            }
        }

        // Limiter Strength Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = PanelDark,
            border = BorderStroke(1.dp, ControlBorderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Limiter Strength",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${(settings.limiterStrength * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonLimeBright
                    )
                }
                Text(
                    text = "Prevents digital clipping when boosting bass or preamp gain.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Slider(
                    value = settings.limiterStrength,
                    onValueChange = onLimiterStrengthChange,
                    modifier = Modifier.testTag("slider_limiter_strength"),
                    colors = SliderDefaults.colors(
                        thumbColor = NeonLimeBright,
                        activeTrackColor = NeonLime,
                        inactiveTrackColor = PanelElevated
                    )
                )
            }
        }

        // Quick Console Resets Card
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
                Text(
                    text = "Reset Modules",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RackPillButton(
                        text = "Flat EQ",
                        isToggle = false,
                        onClick = onResetFlat,
                        modifier = Modifier.weight(1f),
                        testTag = "settings_reset_eq"
                    )
                    RackPillButton(
                        text = "Tone/Stereo",
                        isToggle = false,
                        onClick = onResetToneOutput,
                        modifier = Modifier.weight(1f),
                        testTag = "settings_reset_tone"
                    )
                    RackPillButton(
                        text = "Reverb",
                        isToggle = false,
                        onClick = onResetReverb,
                        modifier = Modifier.weight(1f),
                        testTag = "settings_reset_reverb"
                    )
                }
            }
        }

        // About Note
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = VoidBlack,
            border = BorderStroke(1.dp, ControlBorderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Sonus EQ • Media Output Processor",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Double-tap any fader or rotary knob to reset it to neutral. Playback Tempo control is intentionally excluded so processing remains phase-locked to real-time system media output.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}
