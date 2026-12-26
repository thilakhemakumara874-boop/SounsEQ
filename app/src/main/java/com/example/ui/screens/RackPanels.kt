package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EQ_BAND_LABELS
import com.example.data.EqualizerSettings
import com.example.ui.components.EqVerticalFader
import com.example.ui.components.HardwareRotaryKnob
import com.example.ui.components.LiveOutputGlowBar
import com.example.ui.components.RackPillButton
import com.example.ui.components.formatBalance
import com.example.ui.components.formatPercent
import com.example.ui.components.formatUnit
import com.example.ui.theme.ControlBorder
import com.example.ui.theme.ControlBorderSubtle
import com.example.ui.theme.PanelDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBlack

/**
 * Screenshot 1: 10-Band Equalizer + Preamp + Equ/Tone/Limit/Preset/⋮ + Treble/Bass knobs
 */
@Composable
fun EqualizerRackPanel(
    settings: EqualizerSettings,
    spectrumBands: FloatArray,
    isWide: Boolean,
    onPreampChange: (Float) -> Unit,
    onBandChange: (Int, Float) -> Unit,
    onToggleEq: () -> Unit,
    onToggleTone: () -> Unit,
    onToggleLimiter: () -> Unit,
    onBassChange: (Float) -> Unit,
    onTrebleChange: (Float) -> Unit,
    onOpenPresets: () -> Unit,
    onOpenSavePreset: () -> Unit,
    onResetFlat: () -> Unit,
    onClickGlowBar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val eqActive = settings.masterEnabled && settings.eqEnabled
    val toneActive = settings.masterEnabled && settings.toneEnabled
    var menuExpanded by remember { mutableStateOf(false) }

    if (isWide) {
        // Landscape Poweramp Console Layout
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Preamp + 10-Band EQ + Glow Bus Bar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EqVerticalFader(
                        label = stringResource(R.string.label_preamp),
                        value = settings.preampDb,
                        minValue = -settings.maxGainDb,
                        maxValue = settings.maxGainDb,
                        onValueChange = onPreampChange,
                        enabled = settings.masterEnabled,
                        isPreamp = true,
                        testTag = "fader_preamp",
                        modifier = Modifier
                            .width(56.dp)
                            .fillMaxHeight()
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (i in 0 until 10) {
                            EqVerticalFader(
                                label = EQ_BAND_LABELS[i],
                                value = settings.bandsDb.getOrElse(i) { 0f },
                                minValue = -settings.maxGainDb,
                                maxValue = settings.maxGainDb,
                                onValueChange = { onBandChange(i, it) },
                                enabled = eqActive,
                                testTag = "fader_band_${EQ_BAND_LABELS[i]}",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LiveOutputGlowBar(
                    bands = spectrumBands,
                    active = settings.masterEnabled,
                    onClick = onClickGlowBar,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Middle-Right: Equ / Tone / Limit / Preset + ⋮
            Column(
                modifier = Modifier
                    .width(126.dp)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RackPillButton(
                        text = stringResource(R.string.label_equ),
                        active = settings.eqEnabled,
                        onClick = onToggleEq,
                        modifier = Modifier.width(106.dp),
                        testTag = "toggle_equ"
                    )
                    RackPillButton(
                        text = stringResource(R.string.label_tone),
                        active = settings.toneEnabled,
                        onClick = onToggleTone,
                        modifier = Modifier.width(106.dp),
                        testTag = "toggle_tone"
                    )
                    RackPillButton(
                        text = stringResource(R.string.label_limit),
                        active = settings.limiterEnabled,
                        onClick = onToggleLimiter,
                        modifier = Modifier.width(106.dp),
                        testTag = "toggle_limit"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    RackPillButton(
                        text = stringResource(R.string.label_preset),
                        isToggle = false,
                        onClick = onOpenPresets,
                        modifier = Modifier.width(84.dp),
                        testTag = "open_eq_presets"
                    )
                    Box {
                        MoreOptionsCircleButton(onClick = { menuExpanded = true })
                        EqMoreMenu(
                            expanded = menuExpanded,
                            onDismiss = { menuExpanded = false },
                            onSave = onOpenSavePreset,
                            onResetFlat = onResetFlat
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Far-Right: Treble & Bass rotary knobs (matching Screenshot 1)
            Column(
                modifier = Modifier
                    .width(92.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_treble),
                    value = settings.treblePercent,
                    minValue = 0f,
                    maxValue = 100f,
                    defaultValue = 0f,
                    onValueChange = onTrebleChange,
                    valueFormatter = ::formatPercent,
                    knobSize = 66.dp,
                    enabled = toneActive,
                    showOuterArc = settings.treblePercent > 1f,
                    testTag = "knob_treble"
                )
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_bass),
                    value = settings.bassPercent,
                    minValue = 0f,
                    maxValue = 100f,
                    defaultValue = 0f,
                    onValueChange = onBassChange,
                    valueFormatter = ::formatPercent,
                    knobSize = 66.dp,
                    enabled = toneActive,
                    showOuterArc = settings.bassPercent > 1f,
                    testTag = "knob_bass"
                )
            }
        }
    } else {
        // Portrait Adaptive Layout
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top DSP toggle row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RackPillButton(
                    text = stringResource(R.string.label_equ),
                    active = settings.eqEnabled,
                    onClick = onToggleEq,
                    modifier = Modifier.weight(1f),
                    testTag = "toggle_equ"
                )
                RackPillButton(
                    text = stringResource(R.string.label_tone),
                    active = settings.toneEnabled,
                    onClick = onToggleTone,
                    modifier = Modifier.weight(1f),
                    testTag = "toggle_tone"
                )
                RackPillButton(
                    text = stringResource(R.string.label_limit),
                    active = settings.limiterEnabled,
                    onClick = onToggleLimiter,
                    modifier = Modifier.weight(1f),
                    testTag = "toggle_limit"
                )
                Box {
                    MoreOptionsCircleButton(onClick = { menuExpanded = true })
                    EqMoreMenu(
                        expanded = menuExpanded,
                        onDismiss = { menuExpanded = false },
                        onSave = onOpenSavePreset,
                        onResetFlat = onResetFlat
                    )
                }
            }

            // Tall 10-band EQ + Preamp card
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = VoidBlack,
                border = BorderStroke(1.dp, ControlBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val useScroll = maxWidth < 400.dp
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EqVerticalFader(
                                label = stringResource(R.string.label_preamp),
                                value = settings.preampDb,
                                minValue = -settings.maxGainDb,
                                maxValue = settings.maxGainDb,
                                onValueChange = onPreampChange,
                                enabled = settings.masterEnabled,
                                isPreamp = true,
                                testTag = "fader_preamp",
                                modifier = Modifier
                                    .width(50.dp)
                                    .fillMaxHeight()
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Row(
                                modifier = if (useScroll) {
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .horizontalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                },
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (i in 0 until 10) {
                                    val bandMod = if (useScroll) {
                                        Modifier
                                            .width(40.dp)
                                            .fillMaxHeight()
                                    } else {
                                        Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    }
                                    EqVerticalFader(
                                        label = EQ_BAND_LABELS[i],
                                        value = settings.bandsDb.getOrElse(i) { 0f },
                                        minValue = -settings.maxGainDb,
                                        maxValue = settings.maxGainDb,
                                        onValueChange = { onBandChange(i, it) },
                                        enabled = eqActive,
                                        testTag = "fader_band_${EQ_BAND_LABELS[i]}",
                                        modifier = bandMod
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LiveOutputGlowBar(
                        bands = spectrumBands,
                        active = settings.masterEnabled,
                        onClick = onClickGlowBar,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            // Bottom Tone & Quick Preset card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = PanelDark.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, ControlBorderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_treble),
                        value = settings.treblePercent,
                        minValue = 0f,
                        maxValue = 100f,
                        defaultValue = 0f,
                        onValueChange = onTrebleChange,
                        valueFormatter = ::formatPercent,
                        knobSize = 68.dp,
                        enabled = toneActive,
                        showOuterArc = settings.treblePercent > 1f,
                        testTag = "knob_treble"
                    )
                    RackPillButton(
                        text = stringResource(R.string.label_preset),
                        isToggle = false,
                        onClick = onOpenPresets,
                        testTag = "open_eq_presets"
                    )
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_bass),
                        value = settings.bassPercent,
                        minValue = 0f,
                        maxValue = 100f,
                        defaultValue = 0f,
                        onValueChange = onBassChange,
                        valueFormatter = ::formatPercent,
                        knobSize = 68.dp,
                        enabled = toneActive,
                        showOuterArc = settings.bassPercent > 1f,
                        testTag = "knob_bass"
                    )
                }
            }
        }
    }
}

/**
 * Screenshot 2: Treble, Bass, Balance, Stereo Expand, Hero Volume knob, Mono & Reset.
 * Explicitly NO TEMPO control per user request for phone media output processing.
 */
@Composable
fun ToneVolumeRackPanel(
    settings: EqualizerSettings,
    mediaVolumePercent: Float,
    isWide: Boolean,
    onTrebleChange: (Float) -> Unit,
    onBassChange: (Float) -> Unit,
    onBalanceChange: (Float) -> Unit,
    onStereoExpandChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMono: () -> Unit,
    onResetToneOutput: () -> Unit,
    modifier: Modifier = Modifier
) {
    val toneActive = settings.masterEnabled && settings.toneEnabled
    val spatialActive = settings.masterEnabled && !settings.monoEnabled

    if (isWide) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Column 1: Treble & Bass
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_treble),
                    value = settings.treblePercent,
                    minValue = 0f,
                    maxValue = 100f,
                    onValueChange = onTrebleChange,
                    valueFormatter = ::formatPercent,
                    knobSize = 84.dp,
                    enabled = toneActive,
                    showOuterArc = settings.treblePercent > 1f,
                    testTag = "knob_treble"
                )
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_bass),
                    value = settings.bassPercent,
                    minValue = 0f,
                    maxValue = 100f,
                    onValueChange = onBassChange,
                    valueFormatter = ::formatPercent,
                    knobSize = 84.dp,
                    enabled = toneActive,
                    showOuterArc = settings.bassPercent > 1f,
                    testTag = "knob_bass"
                )
            }

            // Column 2: Balance & Stereo Expand
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_balance),
                    value = settings.balance,
                    minValue = -1f,
                    maxValue = 1f,
                    defaultValue = 0f,
                    bipolar = true,
                    onValueChange = onBalanceChange,
                    valueFormatter = ::formatBalance,
                    knobSize = 84.dp,
                    enabled = settings.masterEnabled,
                    showOuterArc = kotlin.math.abs(settings.balance) > 0.02f,
                    testTag = "knob_balance"
                )
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_stereo_expand),
                    value = settings.stereoExpandPercent,
                    minValue = 0f,
                    maxValue = 100f,
                    onValueChange = onStereoExpandChange,
                    valueFormatter = ::formatPercent,
                    knobSize = 84.dp,
                    enabled = spatialActive,
                    showOuterArc = settings.stereoExpandPercent > 1f && spatialActive,
                    testTag = "knob_stereo_expand"
                )
            }

            // Column 3: Hero Volume Rotary Knob + Mono & Reset Pills (Tempo removed!)
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_volume),
                    value = mediaVolumePercent,
                    minValue = 0f,
                    maxValue = 100f,
                    defaultValue = 60f,
                    onValueChange = onVolumeChange,
                    valueFormatter = ::formatPercent,
                    knobSize = 148.dp,
                    enabled = true,
                    showOuterArc = true,
                    alwaysGlowArc = true,
                    testTag = "knob_volume"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    RackPillButton(
                        text = stringResource(R.string.label_mono),
                        active = settings.monoEnabled,
                        onClick = onToggleMono,
                        modifier = Modifier.width(104.dp),
                        testTag = "toggle_mono"
                    )
                    RackPillButton(
                        text = stringResource(R.string.label_reset),
                        isToggle = false,
                        onClick = onResetToneOutput,
                        modifier = Modifier.width(104.dp),
                        testTag = "reset_tone_output"
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Volume Knob
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = PanelDark.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, ControlBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_volume),
                        value = mediaVolumePercent,
                        minValue = 0f,
                        maxValue = 100f,
                        defaultValue = 60f,
                        onValueChange = onVolumeChange,
                        valueFormatter = ::formatPercent,
                        knobSize = 156.dp,
                        enabled = true,
                        showOuterArc = true,
                        alwaysGlowArc = true,
                        testTag = "knob_volume"
                    )
                }
            }

            // 2x2 Rotary Controls (Treble, Balance, Bass, Stereo Expand)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = PanelDark.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, ControlBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_treble),
                            value = settings.treblePercent,
                            minValue = 0f,
                            maxValue = 100f,
                            onValueChange = onTrebleChange,
                            valueFormatter = ::formatPercent,
                            knobSize = 86.dp,
                            enabled = toneActive,
                            showOuterArc = settings.treblePercent > 1f,
                            testTag = "knob_treble"
                        )
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_balance),
                            value = settings.balance,
                            minValue = -1f,
                            maxValue = 1f,
                            defaultValue = 0f,
                            bipolar = true,
                            onValueChange = onBalanceChange,
                            valueFormatter = ::formatBalance,
                            knobSize = 86.dp,
                            enabled = settings.masterEnabled,
                            showOuterArc = kotlin.math.abs(settings.balance) > 0.02f,
                            testTag = "knob_balance"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_bass),
                            value = settings.bassPercent,
                            minValue = 0f,
                            maxValue = 100f,
                            onValueChange = onBassChange,
                            valueFormatter = ::formatPercent,
                            knobSize = 86.dp,
                            enabled = toneActive,
                            showOuterArc = settings.bassPercent > 1f,
                            testTag = "knob_bass"
                        )
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_stereo_expand),
                            value = settings.stereoExpandPercent,
                            minValue = 0f,
                            maxValue = 100f,
                            onValueChange = onStereoExpandChange,
                            valueFormatter = ::formatPercent,
                            knobSize = 86.dp,
                            enabled = spatialActive,
                            showOuterArc = settings.stereoExpandPercent > 1f && spatialActive,
                            testTag = "knob_stereo_expand"
                        )
                    }
                }
            }

            // Action pills: Mono & Reset (NO Tempo!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                RackPillButton(
                    text = stringResource(R.string.label_mono),
                    active = settings.monoEnabled,
                    onClick = onToggleMono,
                    modifier = Modifier.weight(1f),
                    testTag = "toggle_mono"
                )
                RackPillButton(
                    text = stringResource(R.string.label_reset),
                    isToggle = false,
                    onClick = onResetToneOutput,
                    modifier = Modifier.weight(1f),
                    testTag = "reset_tone_output"
                )
            }
        }
    }
}

/**
 * Screenshot 3: 6-knob Reverb Matrix (Damp, Pre-Delay, Filter, Pre-Delay Mix, Fade, Size)
 * + Reverb / Preset / Save / Reset + Hero Mix rotary knob.
 */
@Composable
fun ReverbRackPanel(
    settings: EqualizerSettings,
    isWide: Boolean,
    onToggleReverb: () -> Unit,
    onDampChange: (Float) -> Unit,
    onPreDelayChange: (Float) -> Unit,
    onFilterChange: (Float) -> Unit,
    onPreDelayMixChange: (Float) -> Unit,
    onFadeChange: (Float) -> Unit,
    onSizeChange: (Float) -> Unit,
    onMixChange: (Float) -> Unit,
    onOpenReverbPresets: () -> Unit,
    onOpenSavePreset: () -> Unit,
    onResetReverb: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = settings.masterEnabled && settings.reverbEnabled
    val r = settings.reverb

    if (isWide) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // 2 x 3 Matrix of Reverb Knobs
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_damp),
                        value = r.damp,
                        onValueChange = onDampChange,
                        valueFormatter = ::formatUnit,
                        knobSize = 58.dp,
                        enabled = active,
                        testTag = "knob_reverb_damp"
                    )
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_pre_delay),
                        value = r.preDelay,
                        onValueChange = onPreDelayChange,
                        valueFormatter = ::formatUnit,
                        knobSize = 58.dp,
                        enabled = active,
                        testTag = "knob_reverb_predelay"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_filter),
                        value = r.filter,
                        onValueChange = onFilterChange,
                        valueFormatter = ::formatUnit,
                        knobSize = 58.dp,
                        enabled = active,
                        testTag = "knob_reverb_filter"
                    )
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_pre_delay_mix),
                        value = r.preDelayMix,
                        onValueChange = onPreDelayMixChange,
                        valueFormatter = ::formatUnit,
                        knobSize = 58.dp,
                        enabled = active,
                        testTag = "knob_reverb_predelay_mix"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_fade),
                        value = r.fade,
                        onValueChange = onFadeChange,
                        valueFormatter = ::formatUnit,
                        knobSize = 58.dp,
                        enabled = active,
                        testTag = "knob_reverb_fade"
                    )
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_size),
                        value = r.size,
                        onValueChange = onSizeChange,
                        valueFormatter = ::formatUnit,
                        knobSize = 58.dp,
                        enabled = active,
                        testTag = "knob_reverb_size"
                    )
                }
            }

            // Middle-right Action Column: Reverb toggle, Preset, Save, Reset
            Column(
                modifier = Modifier
                    .width(126.dp)
                    .fillMaxHeight()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RackPillButton(
                    text = stringResource(R.string.label_reverb),
                    active = settings.reverbEnabled,
                    onClick = onToggleReverb,
                    modifier = Modifier.width(110.dp),
                    testTag = "toggle_reverb"
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RackPillButton(
                        text = stringResource(R.string.label_preset),
                        isToggle = false,
                        onClick = onOpenReverbPresets,
                        modifier = Modifier.width(110.dp),
                        testTag = "open_reverb_presets"
                    )
                    RackPillButton(
                        text = stringResource(R.string.label_save),
                        isToggle = false,
                        onClick = onOpenSavePreset,
                        modifier = Modifier.width(110.dp),
                        testTag = "reverb_save_preset"
                    )
                    RackPillButton(
                        text = stringResource(R.string.label_reset),
                        isToggle = false,
                        onClick = onResetReverb,
                        modifier = Modifier.width(110.dp),
                        testTag = "reset_reverb"
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Hero Mix Knob
            Box(
                modifier = Modifier.fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                HardwareRotaryKnob(
                    label = stringResource(R.string.label_mix),
                    value = r.mix,
                    onValueChange = onMixChange,
                    valueFormatter = ::formatUnit,
                    knobSize = 144.dp,
                    enabled = active,
                    showOuterArc = true,
                    testTag = "knob_reverb_mix"
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RackPillButton(
                    text = stringResource(R.string.label_reverb),
                    active = settings.reverbEnabled,
                    onClick = onToggleReverb,
                    modifier = Modifier.weight(1.1f),
                    testTag = "toggle_reverb"
                )
                RackPillButton(
                    text = stringResource(R.string.label_preset),
                    isToggle = false,
                    onClick = onOpenReverbPresets,
                    modifier = Modifier.weight(1f),
                    testTag = "open_reverb_presets"
                )
                RackPillButton(
                    text = stringResource(R.string.label_save),
                    isToggle = false,
                    onClick = onOpenSavePreset,
                    modifier = Modifier.weight(0.9f),
                    testTag = "reverb_save_preset"
                )
                RackPillButton(
                    text = stringResource(R.string.label_reset),
                    isToggle = false,
                    onClick = onResetReverb,
                    modifier = Modifier.weight(0.95f),
                    testTag = "reset_reverb"
                )
            }

            // Hero Mix dial
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = PanelDark.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, ControlBorderSubtle)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HardwareRotaryKnob(
                        label = stringResource(R.string.label_mix),
                        value = r.mix,
                        onValueChange = onMixChange,
                        valueFormatter = ::formatUnit,
                        knobSize = 132.dp,
                        enabled = active,
                        showOuterArc = true,
                        testTag = "knob_reverb_mix"
                    )
                }
            }

            // 2 x 3 Matrix Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = PanelDark.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, ControlBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_damp),
                            value = r.damp,
                            onValueChange = onDampChange,
                            valueFormatter = ::formatUnit,
                            knobSize = 72.dp,
                            enabled = active,
                            testTag = "knob_reverb_damp"
                        )
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_pre_delay),
                            value = r.preDelay,
                            onValueChange = onPreDelayChange,
                            valueFormatter = ::formatUnit,
                            knobSize = 72.dp,
                            enabled = active,
                            testTag = "knob_reverb_predelay"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_filter),
                            value = r.filter,
                            onValueChange = onFilterChange,
                            valueFormatter = ::formatUnit,
                            knobSize = 72.dp,
                            enabled = active,
                            testTag = "knob_reverb_filter"
                        )
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_pre_delay_mix),
                            value = r.preDelayMix,
                            onValueChange = onPreDelayMixChange,
                            valueFormatter = ::formatUnit,
                            knobSize = 72.dp,
                            enabled = active,
                            testTag = "knob_reverb_predelay_mix"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_fade),
                            value = r.fade,
                            onValueChange = onFadeChange,
                            valueFormatter = ::formatUnit,
                            knobSize = 72.dp,
                            enabled = active,
                            testTag = "knob_reverb_fade"
                        )
                        HardwareRotaryKnob(
                            label = stringResource(R.string.label_size),
                            value = r.size,
                            onValueChange = onSizeChange,
                            valueFormatter = ::formatUnit,
                            knobSize = 72.dp,
                            enabled = active,
                            testTag = "knob_reverb_size"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreOptionsCircleButton(onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = VoidBlack,
        border = BorderStroke(1.2.dp, ControlBorder)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag("eq_more_options")
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.cd_more_options),
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EqMoreMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onResetFlat: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = PanelDark
    ) {
        DropdownMenuItem(
            text = { Text("Save Preset", color = TextPrimary) },
            onClick = {
                onDismiss()
                onSave()
            }
        )
        DropdownMenuItem(
            text = { Text("Reset Flat (0.0 dB)", color = TextPrimary) },
            onClick = {
                onDismiss()
                onResetFlat()
            }
        )
    }
}
