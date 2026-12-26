package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EqPresetModel
import com.example.data.ReverbPresetModel
import com.example.ui.components.EqCurvePreview
import com.example.ui.components.RackPillButton
import com.example.ui.components.formatDb
import com.example.ui.components.formatUnit
import com.example.ui.theme.ControlBorderSubtle
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeBright
import com.example.ui.theme.PanelDark
import com.example.ui.theme.PanelElevated
import com.example.ui.theme.PeakRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun PresetsScreen(
    builtInPresets: List<EqPresetModel>,
    customPresets: List<EqPresetModel>,
    reverbPresets: List<ReverbPresetModel>,
    activePresetName: String,
    activeReverbPresetName: String,
    maxGainDb: Float,
    isWide: Boolean,
    onSelectEqPreset: (EqPresetModel) -> Unit,
    onDeleteCustomPreset: (EqPresetModel) -> Unit,
    onSelectReverbPreset: (ReverbPresetModel) -> Unit,
    onOpenSaveDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf("All", "Custom", "Bass", "Genre", "Device", "Voice")
    var selectedFilter by remember { mutableStateOf("All") }

    val allEq = remember(builtInPresets, customPresets) {
        customPresets + builtInPresets
    }

    val filteredPresets = remember(allEq, selectedFilter) {
        when (selectedFilter) {
            "All" -> allEq
            "Custom" -> allEq.filter { !it.isBuiltIn }
            else -> allEq.filter { it.category.equals(selectedFilter, ignoreCase = true) }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(if (isWide) 3 else 2),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Presets",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Active: $activePresetName",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonLimeBright
                    )
                }
                Surface(
                    onClick = onOpenSaveDialog,
                    modifier = Modifier.testTag("presets_save_button"),
                    shape = RoundedCornerShape(50),
                    color = PanelElevated,
                    border = BorderStroke(1.2.dp, NeonLime.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = NeonLimeBright
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Save Current",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonLimeBright
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { chip ->
                    RackPillButton(
                        text = chip,
                        active = selectedFilter == chip,
                        onClick = { selectedFilter = chip },
                        testTag = "preset_filter_$chip"
                    )
                }
            }
        }

        if (filteredPresets.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = PanelDark,
                    border = BorderStroke(1.dp, ControlBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No custom presets yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Dial in your preferred 10-band EQ, Bass, Treble, and Reverb curve, then tap Save Current.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredPresets, key = { "${it.isBuiltIn}_${it.id}_${it.name}" }) { preset ->
                val active = preset.name == activePresetName
                EqPresetCard(
                    preset = preset,
                    active = active,
                    maxGainDb = maxGainDb,
                    onClick = { onSelectEqPreset(preset) },
                    onDelete = if (!preset.isBuiltIn) ({ onDeleteCustomPreset(preset) }) else null
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "Reverb Spaces",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
            )
        }

        items(reverbPresets, key = { "rev_${it.name}" }) { rev ->
            val active = rev.name == activeReverbPresetName
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectReverbPreset(rev) }
                    .testTag("reverb_preset_card_${rev.name}"),
                shape = RoundedCornerShape(18.dp),
                color = if (active) PanelElevated else PanelDark,
                border = BorderStroke(
                    if (active) 1.4.dp else 1.dp,
                    if (active) NeonLime else ControlBorderSubtle
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rev.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (active) NeonLimeBright else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatUnit(rev.settings.mix),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) NeonLime else TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rev.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EqPresetCard(
    preset: EqPresetModel,
    active: Boolean,
    maxGainDb: Float,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("eq_preset_card_${preset.name}"),
        shape = RoundedCornerShape(20.dp),
        color = if (active) PanelElevated else PanelDark,
        border = BorderStroke(
            if (active) 1.5.dp else 1.dp,
            if (active) NeonLime else ControlBorderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) NeonLimeBright else TextMuted
                )
                if (active) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = NeonLime,
                        modifier = Modifier.height(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            EqCurvePreview(
                bandsDb = preset.bandsDb,
                maxGainDb = maxGainDb,
                active = active,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preset.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Preamp ${formatDb(preset.preampDb)} dB",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_preset),
                            tint = PeakRed.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}
