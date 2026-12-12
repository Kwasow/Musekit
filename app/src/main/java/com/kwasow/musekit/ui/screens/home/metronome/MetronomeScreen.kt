package com.kwasow.musekit.ui.screens.home.metronome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kwasow.musekit.R
import com.kwasow.musekit.extensions.allowSleep
import com.kwasow.musekit.extensions.preventSleep
import com.kwasow.musekit.ui.components.PlayPauseButton
import com.kwasow.musekit.ui.dialogs.SetBeatDialog
import com.kwasow.musekit.utils.ScreenUtils
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

// ======= Public composables
@Composable
fun MetronomeScreen(navigateToWorklog: () -> Unit) {
    val viewModel = koinViewModel<MetronomeScreenViewModel>()
    val bpm by viewModel.metronomeBpm.collectAsState()

    val context = LocalContext.current

    var showSetBeatDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        context.preventSleep()
        onDispose {
            context.allowSleep()
        }
    }

    Box(modifier = Modifier.safeDrawingPadding()) {
        if (ScreenUtils.isWide()) {
            WideView(
                onOpenSetBeatDialog = { showSetBeatDialog = true },
                navigateToWorklog = navigateToWorklog,
            )
        } else {
            DefaultView(
                onOpenSetBeatDialog = { showSetBeatDialog = true },
                navigateToWorklog = navigateToWorklog,
            )
        }
    }

    if (showSetBeatDialog) {
        SetBeatDialog(
            initialValue = bpm ?: 60,
            onDismiss = { showSetBeatDialog = false },
            onSet = { viewModel.setBpm(it) },
        )
    }
}

// ====== Private composables
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DefaultView(
    onOpenSetBeatDialog: () -> Unit,
    navigateToWorklog: () -> Unit,
) {
    val scaffoldState = rememberBottomSheetScaffoldState()
    val coroutineScope = rememberCoroutineScope()

    BottomSheetScaffold(
        sheetContent = {
            MetronomeSettings(onOpenSetBeatDialog = onOpenSetBeatDialog)
        },
        scaffoldState = scaffoldState,
        sheetPeekHeight = 148.dp,
    ) {
        MainView(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            closeBottomSheet = {
                coroutineScope.launch {
                    scaffoldState.bottomSheetState.partialExpand()
                }
            },
            navigateToWorklog = navigateToWorklog,
        )
    }
}

@Composable
private fun WideView(
    onOpenSetBeatDialog: () -> Unit,
    navigateToWorklog: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MainView(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp),
            closeBottomSheet = {},
            navigateToWorklog = navigateToWorklog,
        )

        MetronomeSettings(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(all = 16.dp),
            onOpenSetBeatDialog = onOpenSetBeatDialog,
        )
    }
}

@Composable
private fun MainView(
    closeBottomSheet: () -> Unit,
    modifier: Modifier = Modifier,
    navigateToWorklog: () -> Unit,
) {
    Box(modifier = modifier) {
        TopBar(navigateToWorklog = navigateToWorklog)

        Column(
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BeatIndicator()
            PlayPause(
                closeBottomSheet = closeBottomSheet,
            )
        }
    }
}

@Composable
private fun TopBar(navigateToWorklog: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TempoDisplay()

        IconButton(onClick = { navigateToWorklog() }) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription =
                    stringResource(
                        id = R.string.contentDescription_practice_history,
                    ),
            )
        }
    }
}

@Composable
private fun TempoDisplay(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<MetronomeScreenViewModel>()
    val currentTempo by viewModel.metronomeBpm.collectAsState()

    val text =
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append("♪ ${stringResource(id = R.string.tempo)} = ")
            }
            append(currentTempo?.toString() ?: "")
        }

    Text(
        text = text,
        fontSize = 20.sp,
        modifier = modifier,
    )
}

@Composable
private fun BeatIndicator() {
    val viewModel = koinViewModel<MetronomeScreenViewModel>()

    val isPlaying by viewModel.isPlaying.collectAsState()
    val totalBeats by viewModel.metronomeNumberOfBeats.collectAsState()
    val currentBeat by viewModel.currentBeat.collectAsState()

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        totalBeats?.let { beats ->
            (1..beats).forEach { index ->
                val active = isPlaying && currentBeat == index
                val color =
                    if (active) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }

                Canvas(
                    modifier =
                        Modifier
                            .size(30.dp)
                            .padding(2.dp),
                ) {
                    drawCircle(color = color)
                }
            }
        }
    }
}

@Composable
private fun PlayPause(closeBottomSheet: () -> Unit) {
    val viewModel = koinViewModel<MetronomeScreenViewModel>()

    val isPlaying by viewModel.isPlaying.collectAsState()

    PlayPauseButton(
        isPlaying = isPlaying,
        onChange = {
            viewModel.startStopMetronome()

            if (!isPlaying) {
                closeBottomSheet()
            }
        },
    )
}
