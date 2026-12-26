package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BluetoothAudio
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SpeakerGroup
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.DspEngineStatus
import com.example.audio.OutputDeviceInfo
import com.example.ui.MainDestination
import com.example.ui.RackPage
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.ControlBorderSubtle
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeBright
import com.example.ui.theme.PanelDark
import com.example.ui.theme.PanelElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Floating vertical pill navigation rail matching Poweramp's left-edge rack switcher
 * (Equalizer sliders / Rotary Knob / Concentric Reverb icon).
 */
@Composable
fun VerticalRackPillRail(
    activePage: RackPage,
    onSelectPage: (RackPage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(36.dp),
        color = PanelDark.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, ControlBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RackRailIcon(
                selected = activePage == RackPage.EQUALIZER,
                icon = Icons.Rounded.Tune,
                contentDesc = stringResource(R.string.rack_tab_eq),
                testTag = "rack_tab_eq",
                onClick = { onSelectPage(RackPage.EQUALIZER) }
            )
            RackRailIcon(
                selected = activePage == RackPage.TONE_VOLUME,
                icon = if (activePage == RackPage.TONE_VOLUME) Icons.Rounded.RadioButtonChecked else Icons.Outlined.RadioButtonChecked,
                contentDesc = stringResource(R.string.rack_tab_tone),
                testTag = "rack_tab_tone",
                onClick = { onSelectPage(RackPage.TONE_VOLUME) }
            )
            RackRailIcon(
                selected = activePage == RackPage.REVERB,
                icon = if (activePage == RackPage.REVERB) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq,
                contentDesc = stringResource(R.string.rack_tab_reverb),
                testTag = "rack_tab_reverb",
                onClick = { onSelectPage(RackPage.REVERB) }
            )
        }
    }
}

/**
 * Horizontal segmented pill bar for switching rack pages in Portrait mode.
 */
@Composable
fun HorizontalRackPillBar(
    activePage: RackPage,
    onSelectPage: (RackPage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = PanelDark,
        border = BorderStroke(1.dp, ControlBorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RackSegmentItem(
                label = stringResource(R.string.rack_tab_eq),
                icon = Icons.Rounded.Tune,
                selected = activePage == RackPage.EQUALIZER,
                testTag = "rack_tab_eq",
                modifier = Modifier.weight(1f),
                onClick = { onSelectPage(RackPage.EQUALIZER) }
            )
            RackSegmentItem(
                label = stringResource(R.string.rack_tab_tone),
                icon = Icons.Rounded.RadioButtonChecked,
                selected = activePage == RackPage.TONE_VOLUME,
                testTag = "rack_tab_tone",
                modifier = Modifier.weight(1f),
                onClick = { onSelectPage(RackPage.TONE_VOLUME) }
            )
            RackSegmentItem(
                label = stringResource(R.string.rack_tab_reverb),
                icon = Icons.Rounded.GraphicEq,
                selected = activePage == RackPage.REVERB,
                testTag = "rack_tab_reverb",
                modifier = Modifier.weight(1f),
                onClick = { onSelectPage(RackPage.REVERB) }
            )
        }
    }
}

@Composable
private fun RackRailIcon(
    selected: Boolean,
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) PanelElevated else Color.Transparent,
        animationSpec = tween(160),
        label = "railBg"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) TextPrimary else TextMuted,
        animationSpec = tween(160),
        label = "railTint"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = NeonLime),
                onClick = onClick
            )
            .semantics { contentDescription = contentDesc }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(NeonLime)
            )
        }
    }
}

@Composable
private fun RackSegmentItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) PanelElevated else Color.Transparent,
        animationSpec = tween(160),
        label = "segBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) NeonLimeBright else TextSecondary,
        animationSpec = tween(160),
        label = "segColor"
    )
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = if (selected) BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Floating bottom media output status dock + 4-tab navigation replacing Poweramp's file player bar.
 */
@Composable
fun MediaOutputDock(
    activeDestination: MainDestination,
    onSelectDestination: (MainDestination) -> Unit,
    outputDevice: OutputDeviceInfo,
    dspStatus: DspEngineStatus,
    masterEnabled: Boolean,
    activePresetName: String,
    spectrumBands: FloatArray,
    onToggleMaster: () -> Unit,
    onClickStatusBar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deviceIcon = when {
        outputDevice.typeLabel.contains("Wireless", ignoreCase = true) -> Icons.Rounded.BluetoothAudio
        outputDevice.typeLabel.contains("USB", ignoreCase = true) -> Icons.Rounded.Usb
        outputDevice.isExternal -> Icons.Rounded.Headphones
        else -> Icons.Rounded.Speaker
    }

    val statusDotColor = when {
        !masterEnabled -> TextMuted
        dspStatus.attachedToGlobalMix -> NeonLime
        else -> AlertAmber
    }

    val statusText = when {
        !masterEnabled -> stringResource(R.string.status_global_bypassed)
        dspStatus.attachedToGlobalMix -> stringResource(R.string.status_global_active)
        else -> stringResource(R.string.status_global_limited)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = PanelDark.copy(alpha = 0.98f),
            border = BorderStroke(1.dp, ControlBorderSubtle)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Live Media Output Status Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = NeonLime),
                            onClick = onClickStatusBar
                        )
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PanelElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = deviceIcon,
                            contentDescription = null,
                            tint = if (masterEnabled) NeonLimeBright else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusDotColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = outputDevice.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = activePresetName,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonLimeBright.copy(alpha = if (masterEnabled) 0.85f else 0.35f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    SpectrumMiniBar(
                        bands = spectrumBands,
                        active = masterEnabled && dspStatus.supportsVisualizer,
                        modifier = Modifier
                            .width(42.dp)
                            .height(20.dp)
                            .padding(end = 6.dp)
                    )

                    // Master DSP Power Toggle Button (48.dp touch target)
                    IconButton(
                        onClick = onToggleMaster,
                        modifier = Modifier.testTag("master_power_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (masterEnabled) Color(0xFF13290E) else VoidBlack
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = stringResource(R.string.cd_power_toggle),
                                tint = if (masterEnabled) NeonLime else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Subtle divider hairline
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(1.dp)
                        .background(ControlBorderSubtle)
                )

                // 4-item navigation strip mirroring Screenshot icon density
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockNavTab(
                        label = stringResource(R.string.nav_presets),
                        icon = if (activeDestination == MainDestination.PRESETS) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard,
                        selected = activeDestination == MainDestination.PRESETS,
                        testTag = "nav_presets",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectDestination(MainDestination.PRESETS) }
                    )
                    DockNavTab(
                        label = stringResource(R.string.nav_rack),
                        icon = if (activeDestination == MainDestination.RACK) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq,
                        selected = activeDestination == MainDestination.RACK,
                        testTag = "nav_rack",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectDestination(MainDestination.RACK) }
                    )
                    DockNavTab(
                        label = stringResource(R.string.nav_output),
                        icon = if (activeDestination == MainDestination.OUTPUT) Icons.Rounded.SpeakerGroup else Icons.Outlined.Speaker,
                        selected = activeDestination == MainDestination.OUTPUT,
                        testTag = "nav_output",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectDestination(MainDestination.OUTPUT) }
                    )
                    DockNavTab(
                        label = stringResource(R.string.nav_settings),
                        icon = if (activeDestination == MainDestination.SETTINGS) Icons.Rounded.Menu else Icons.Outlined.Menu,
                        selected = activeDestination == MainDestination.SETTINGS,
                        testTag = "nav_settings",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectDestination(MainDestination.SETTINGS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DockNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (selected) TextPrimary else TextMuted,
        animationSpec = tween(150),
        label = "dockTint"
    )
    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 28.dp, color = NeonLime),
                onClick = onClick
            )
            .semantics { contentDescription = label }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .width(18.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(NeonLime)
            )
        }
    }
}
