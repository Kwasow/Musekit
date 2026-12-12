package com.kwasow.musekit.ui.screens.worklog

import android.text.format.DateUtils
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.HourglassFull
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices.PHONE
import androidx.compose.ui.tooling.preview.Devices.TABLET
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kwasow.musekit.R
import com.kwasow.musekit.extensions.musekitHeader
import com.kwasow.musekit.extensions.musekitItems
import com.kwasow.musekit.room.PracticeSession
import com.kwasow.musekit.ui.components.ListEntry
import com.kwasow.musekit.ui.components.MusekitLazyGrid
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import kotlin.collections.forEach

// ====== Public composables
@Composable
fun WorklogScreen(navigateBack: () -> Unit) {
    val viewModel = koinViewModel<WorklogScreenViewModel>()
    val practiceSessions by viewModel.practiceSessions.collectAsState()

    WorklogScreen(
        practiceSessions = practiceSessions,
        navigateBack = navigateBack,
    )
}

// ====== Private composables
@Composable
private fun WorklogScreen(
    practiceSessions: List<MonthPracticeSessions>,
    navigateBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBar(navigateBack = navigateBack) },
    ) { paddingValues ->
        MainView(
            paddingValues = paddingValues,
            practiceSessions = practiceSessions,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(navigateBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text(text = stringResource(id = R.string.practice_history)) },
        navigationIcon = {
            IconButton(onClick = { navigateBack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription =
                        stringResource(
                            id = R.string.contentDescription_back_arrow,
                        ),
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    )
}

@Composable
private fun MainView(
    paddingValues: PaddingValues,
    practiceSessions: List<MonthPracticeSessions>,
) {
    val locale = LocalLocale.current.platformLocale

    MusekitLazyGrid(
        columns = GridCells.Adaptive(minSize = 240.dp),
        modifier =
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
    ) {
        practiceSessions.forEach {
            val year = it.year
            val monthName =
                Month
                    .of(it.month)
                    .getDisplayName(TextStyle.FULL_STANDALONE, locale)

            musekitHeader("$monthName $year")
            musekitItems(items = it.sessions) { _, session ->
                PracticeEntry(session = session)
            }
        }
    }
}

@Composable
private fun PracticeEntry(session: PracticeSession) {
    val iconLittlePractice = rememberVectorPainter(Icons.Outlined.HourglassEmpty)
    val iconSomePractice = rememberVectorPainter(Icons.Outlined.HourglassBottom)
    val iconFullPractice = rememberVectorPainter(Icons.Outlined.HourglassFull)

    val (icon, percent) =
        if (session.length < 30 * 60) {
            Pair(iconLittlePractice, 0)
        } else if (session.length < 60 * 60) {
            Pair(iconSomePractice, 50)
        } else {
            Pair(iconFullPractice, 100)
        }

    ListEntry(
        icon = icon,
        iconDescription = stringResource(id = R.string.contentDescription_hourglass, percent),
        header = DateUtils.formatElapsedTime(session.length),
        description = session.date.toString(),
        onClick = null,
    )
}

// ====== Previews
@Composable
@Preview(showSystemUi = true, device = PHONE)
private fun PhonePortraitPreview() {
    val monthlySessions =
        listOf(
            MonthPracticeSessions(
                year = 2026,
                month = 4,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 6),
                            length = 768,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 5),
                            length = 1890,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 3),
                            length = 544,
                        ),
                    ),
            ),
            MonthPracticeSessions(
                year = 2026,
                month = 3,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 22),
                            length = 3865,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 21),
                            length = 153,
                        ),
                    ),
            ),
        )

    WorklogScreen(practiceSessions = monthlySessions, navigateBack = {})
}

@Composable
@Preview(showSystemUi = true, device = "$PHONE,orientation=landscape")
private fun PhoneLandscapePreview() {
    val monthlySessions =
        listOf(
            MonthPracticeSessions(
                year = 2026,
                month = 4,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 6),
                            length = 768,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 5),
                            length = 1890,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 3),
                            length = 544,
                        ),
                    ),
            ),
            MonthPracticeSessions(
                year = 2026,
                month = 3,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 22),
                            length = 3865,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 21),
                            length = 153,
                        ),
                    ),
            ),
        )

    WorklogScreen(practiceSessions = monthlySessions, navigateBack = {})
}

@Composable
@Preview(showSystemUi = true, device = "$TABLET,orientation=portrait")
private fun TabletPortraitPreview() {
    val monthlySessions =
        listOf(
            MonthPracticeSessions(
                year = 2026,
                month = 4,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 6),
                            length = 768,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 5),
                            length = 1890,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 3),
                            length = 544,
                        ),
                    ),
            ),
            MonthPracticeSessions(
                year = 2026,
                month = 3,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 22),
                            length = 3865,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 21),
                            length = 153,
                        ),
                    ),
            ),
        )

    WorklogScreen(practiceSessions = monthlySessions, navigateBack = {})
}

@Composable
@Preview(showSystemUi = true, device = TABLET)
private fun TabletLandscapePreview() {
    val monthlySessions =
        listOf(
            MonthPracticeSessions(
                year = 2026,
                month = 4,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 6),
                            length = 768,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 5),
                            length = 1890,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 4, 3),
                            length = 544,
                        ),
                    ),
            ),
            MonthPracticeSessions(
                year = 2026,
                month = 3,
                sessions =
                    listOf(
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 22),
                            length = 3865,
                        ),
                        PracticeSession(
                            date = LocalDate.of(2026, 3, 21),
                            length = 153,
                        ),
                    ),
            ),
        )

    WorklogScreen(practiceSessions = monthlySessions, navigateBack = {})
}
