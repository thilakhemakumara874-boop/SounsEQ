package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.ui.theme.ControlBorder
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
fun SavePresetDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelDark,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Save Custom Preset",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column {
                Text(
                    text = "Saves all 10 EQ bands, Preamp, Bass, Treble, Stereo Expand, and Reverb settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 32) name = it },
                    label = { Text("Preset name") },
                    placeholder = { Text("e.g. Sony Buds Bass") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_preset_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        unfocusedBorderColor = ControlBorder,
                        focusedLabelColor = NeonLimeBright,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = NeonLime,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onSave(name.trim())
                        onDismiss()
                    }
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonLime,
                    contentColor = VoidBlack
                ),
                modifier = Modifier.testTag("confirm_save_preset_button")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqPresetPickerSheet(
    builtInPresets: List<EqPresetModel>,
    customPresets: List<EqPresetModel>,
    activePresetName: String,
    maxGainDb: Float,
    onSelect: (EqPresetModel) -> Unit,
    onDeleteCustom: (EqPresetModel) -> Unit,
    onOpenSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PanelDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EQ Presets",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                RackPillButton(
                    text = "Save Current",
                    isToggle = false,
                    onClick = {
                        onDismiss()
                        onOpenSave()
                    },
                    testTag = "sheet_save_current_preset"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (customPresets.isNotEmpty()) {
                    item {
                        Text(
                            text = "MY PRESETS",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonLimeBright,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(customPresets, key = { "custom_${it.id}" }) { preset ->
                        PresetSheetRow(
                            preset = preset,
                            active = preset.name == activePresetName,
                            maxGainDb = maxGainDb,
                            onSelect = {
                                onSelect(preset)
                                onDismiss()
                            },
                            onDelete = { onDeleteCustom(preset) }
                        )
                    }
                }

                item {
                    Text(
                        text = "STUDIO PRESETS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                }
                items(builtInPresets, key = { "builtin_${it.id}" }) { preset ->
                    PresetSheetRow(
                        preset = preset,
                        active = preset.name == activePresetName,
                        maxGainDb = maxGainDb,
                        onSelect = {
                            onSelect(preset)
                            onDismiss()
                        },
                        onDelete = null
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetSheetRow(
    preset: EqPresetModel,
    active: Boolean,
    maxGainDb: Float,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(16.dp),
        color = if (active) PanelElevated else VoidBlack.copy(alpha = 0.55f),
        border = BorderStroke(
            width = if (active) 1.3.dp else 1.dp,
            color = if (active) NeonLime else ControlBorderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EqCurvePreview(
                bandsDb = preset.bandsDb,
                maxGainDb = maxGainDb,
                active = active,
                modifier = Modifier
                    .width(68.dp)
                    .height(34.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (active) NeonLimeBright else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${preset.category} • Preamp ${formatDb(preset.preampDb)} dB",
                    style = MaterialTheme.typography.bodySmall,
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
            if (active) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = NeonLime
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReverbPresetPickerSheet(
    presets: List<ReverbPresetModel>,
    activeName: String,
    onSelect: (ReverbPresetModel) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PanelDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Reverb Spaces",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            presets.forEach { preset ->
                val active = preset.name == activeName
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelect(preset)
                            onDismiss()
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) PanelElevated else VoidBlack.copy(alpha = 0.55f),
                    border = BorderStroke(
                        width = if (active) 1.3.dp else 1.dp,
                        color = if (active) NeonLime else ControlBorderSubtle
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (active) NeonLimeBright else TextPrimary
                            )
                            Text(
                                text = preset.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "Mix ${formatUnit(preset.settings.mix)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) NeonLime else TextMuted
                        )
                    }
                }
            }
        }
    }
}
