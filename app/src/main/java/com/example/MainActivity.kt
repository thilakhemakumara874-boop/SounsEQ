package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.EqualizerViewModel
import com.example.ui.MainDestination
import com.example.ui.RackPage
import com.example.ui.components.EqPresetPickerSheet
import com.example.ui.components.HorizontalRackPillBar
import com.example.ui.components.MediaOutputDock
import com.example.ui.components.ReverbPresetPickerSheet
import com.example.ui.components.SavePresetDialog
import com.example.ui.components.VerticalRackPillRail
import com.example.ui.screens.EqualizerRackPanel
import com.example.ui.screens.OutputScreen
import com.example.ui.screens.PresetsScreen
import com.example.ui.screens.ReverbRackPanel
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToneVolumeRackPanel
import com.example.ui.theme.NeonLimeBright
import com.example.ui.theme.PanelElevated
import com.example.ui.theme.SonusEqTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBlack

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )
        setContent {
            SonusEqTheme {
                SonusEqApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (application as? SonusEqApplication)?.container?.audioEngine?.refreshVolume()
    }
}

@Composable
private fun SonusEqApp(viewModel: EqualizerViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val destination by viewModel.activeDestination.collectAsStateWithLifecycle()
    val rackPage by viewModel.activeRackPage.collectAsStateWithLifecycle()
    val customPresets by viewModel.customPresets.collectAsStateWithLifecycle()
    val dspStatus by viewModel.dspStatus.collectAsStateWithLifecycle()
    val outputDevice by viewModel.outputDevice.collectAsStateWithLifecycle()
    val mediaVolumePercent by viewModel.mediaVolumePercent.collectAsStateWithLifecycle()
    val spectrumBands by viewModel.spectrumBands.collectAsStateWithLifecycle()
    val peakLevel by viewModel.peakLevel.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showSaveDialog by remember { mutableStateOf(false) }
    var showEqPresetSheet by remember { mutableStateOf(false) }
    var showReverbPresetSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearToast()
        }
    }

    // Navigate back to Rack before closing app from secondary tabs
    BackHandler(enabled = destination != MainDestination.RACK) {
        viewModel.selectDestination(MainDestination.RACK)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        containerColor = VoidBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = PanelElevated,
                    contentColor = TextPrimary,
                    actionColor = NeonLimeBright
                )
            }
        },
        bottomBar = {
            MediaOutputDock(
                activeDestination = destination,
                onSelectDestination = viewModel::selectDestination,
                outputDevice = outputDevice,
                dspStatus = dspStatus,
                masterEnabled = settings.masterEnabled,
                activePresetName = settings.activePresetName,
                spectrumBands = spectrumBands,
                onToggleMaster = viewModel::toggleMaster,
                onClickStatusBar = { viewModel.selectDestination(MainDestination.OUTPUT) }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 600.dp

            AnimatedContent(
                targetState = destination,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mainDestination"
            ) { currentDest ->
                when (currentDest) {
                    MainDestination.RACK -> {
                        if (isWide) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VerticalRackPillRail(
                                    activePage = rackPage,
                                    onSelectPage = viewModel::selectRackPage
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    RackContent(
                                        rackPage = rackPage,
                                        settings = settings,
                                        mediaVolumePercent = mediaVolumePercent,
                                        spectrumBands = spectrumBands,
                                        isWide = true,
                                        viewModel = viewModel,
                                        onOpenEqPresets = { showEqPresetSheet = true },
                                        onOpenReverbPresets = { showReverbPresetSheet = true },
                                        onOpenSavePreset = { showSaveDialog = true }
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 6.dp)
                            ) {
                                HorizontalRackPillBar(
                                    activePage = rackPage,
                                    onSelectPage = viewModel::selectRackPage,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    RackContent(
                                        rackPage = rackPage,
                                        settings = settings,
                                        mediaVolumePercent = mediaVolumePercent,
                                        spectrumBands = spectrumBands,
                                        isWide = false,
                                        viewModel = viewModel,
                                        onOpenEqPresets = { showEqPresetSheet = true },
                                        onOpenReverbPresets = { showReverbPresetSheet = true },
                                        onOpenSavePreset = { showSaveDialog = true }
                                    )
                                }
                            }
                        }
                    }

                    MainDestination.PRESETS -> {
                        PresetsScreen(
                            builtInPresets = viewModel.builtInEqPresets,
                            customPresets = customPresets,
                            reverbPresets = viewModel.reverbPresets,
                            activePresetName = settings.activePresetName,
                            activeReverbPresetName = settings.activeReverbPresetName,
                            maxGainDb = settings.maxGainDb,
                            isWide = isWide,
                            onSelectEqPreset = viewModel::applyEqPreset,
                            onDeleteCustomPreset = viewModel::deleteCustomPreset,
                            onSelectReverbPreset = viewModel::applyReverbPreset,
                            onOpenSaveDialog = { showSaveDialog = true }
                        )
                    }

                    MainDestination.OUTPUT -> {
                        OutputScreen(
                            outputDevice = outputDevice,
                            dspStatus = dspStatus,
                            masterEnabled = settings.masterEnabled,
                            spectrumBands = spectrumBands,
                            peakLevel = peakLevel,
                            onToggleTestAudio = viewModel::toggleTestAudio,
                            onReattachDsp = viewModel::reattachDsp,
                            onRefreshPermissions = viewModel::refreshAudioState
                        )
                    }

                    MainDestination.SETTINGS -> {
                        SettingsScreen(
                            settings = settings,
                            onToggleKeepAlive = viewModel::setKeepAliveService,
                            onMaxGainChange = viewModel::setMaxGainDb,
                            onLimiterStrengthChange = viewModel::setLimiterStrength,
                            onResetFlat = viewModel::resetEqualizerFlat,
                            onResetToneOutput = viewModel::resetToneAndOutput,
                            onResetReverb = viewModel::resetReverb
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        SavePresetDialog(
            onDismiss = { showSaveDialog = false },
            onSave = viewModel::saveCustomPreset
        )
    }

    if (showEqPresetSheet) {
        EqPresetPickerSheet(
            builtInPresets = viewModel.builtInEqPresets,
            customPresets = customPresets,
            activePresetName = settings.activePresetName,
            maxGainDb = settings.maxGainDb,
            onSelect = viewModel::applyEqPreset,
            onDeleteCustom = viewModel::deleteCustomPreset,
            onOpenSave = { showSaveDialog = true },
            onDismiss = { showEqPresetSheet = false }
        )
    }

    if (showReverbPresetSheet) {
        ReverbPresetPickerSheet(
            presets = viewModel.reverbPresets,
            activeName = settings.activeReverbPresetName,
            onSelect = viewModel::applyReverbPreset,
            onDismiss = { showReverbPresetSheet = false }
        )
    }
}

@Composable
private fun RackContent(
    rackPage: RackPage,
    settings: com.example.data.EqualizerSettings,
    mediaVolumePercent: Float,
    spectrumBands: FloatArray,
    isWide: Boolean,
    viewModel: EqualizerViewModel,
    onOpenEqPresets: () -> Unit,
    onOpenReverbPresets: () -> Unit,
    onOpenSavePreset: () -> Unit
) {
    AnimatedContent(
        targetState = rackPage,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "rackPage"
    ) { page ->
        when (page) {
            RackPage.EQUALIZER -> {
                EqualizerRackPanel(
                    settings = settings,
                    spectrumBands = spectrumBands,
                    isWide = isWide,
                    onPreampChange = viewModel::setPreamp,
                    onBandChange = viewModel::setBandGain,
                    onToggleEq = viewModel::toggleEq,
                    onToggleTone = viewModel::toggleTone,
                    onToggleLimiter = viewModel::toggleLimiter,
                    onBassChange = viewModel::setBassPercent,
                    onTrebleChange = viewModel::setTreblePercent,
                    onOpenPresets = onOpenEqPresets,
                    onOpenSavePreset = onOpenSavePreset,
                    onResetFlat = viewModel::resetEqualizerFlat,
                    onClickGlowBar = { viewModel.selectDestination(MainDestination.OUTPUT) }
                )
            }

            RackPage.TONE_VOLUME -> {
                ToneVolumeRackPanel(
                    settings = settings,
                    mediaVolumePercent = mediaVolumePercent,
                    isWide = isWide,
                    onTrebleChange = viewModel::setTreblePercent,
                    onBassChange = viewModel::setBassPercent,
                    onBalanceChange = viewModel::setBalance,
                    onStereoExpandChange = viewModel::setStereoExpand,
                    onVolumeChange = viewModel::setMediaVolume,
                    onToggleMono = viewModel::toggleMono,
                    onResetToneOutput = viewModel::resetToneAndOutput
                )
            }

            RackPage.REVERB -> {
                ReverbRackPanel(
                    settings = settings,
                    isWide = isWide,
                    onToggleReverb = viewModel::toggleReverb,
                    onDampChange = { v -> viewModel.updateReverb { it.copy(damp = v) } },
                    onPreDelayChange = { v -> viewModel.updateReverb { it.copy(preDelay = v) } },
                    onFilterChange = { v -> viewModel.updateReverb { it.copy(filter = v) } },
                    onPreDelayMixChange = { v -> viewModel.updateReverb { it.copy(preDelayMix = v) } },
                    onFadeChange = { v -> viewModel.updateReverb { it.copy(fade = v) } },
                    onSizeChange = { v -> viewModel.updateReverb { it.copy(size = v) } },
                    onMixChange = { v -> viewModel.updateReverb { it.copy(mix = v) } },
                    onOpenReverbPresets = onOpenReverbPresets,
                    onOpenSavePreset = onOpenSavePreset,
                    onResetReverb = viewModel::resetReverb
                )
            }
        }
    }
}
