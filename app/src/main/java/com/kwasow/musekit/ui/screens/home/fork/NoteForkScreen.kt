package com.kwasow.musekit.ui.screens.home.fork

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kwasow.musekit.R
import com.kwasow.musekit.extensions.allowSleep
import com.kwasow.musekit.extensions.preventSleep
import com.kwasow.musekit.ui.components.PilledTabItem
import com.kwasow.musekit.ui.components.PilledTabRow
import com.kwasow.musekit.ui.screens.home.error.ErrorScreen
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

// ====== Public composables
@Composable
fun NoteForkScreen() {
    val viewModel = koinViewModel<NoteForkScreenViewModel>()
    val context = LocalContext.current
    val pagerState =
        rememberPagerState(
            pageCount = { 2 },
            initialPage = viewModel.noteForkMode,
        )

    val pages =
        listOf<Pair<Int, @Composable () -> Unit>>(
            Pair(R.string.note_fork_automatic, { NoteForkAutoScreen() }),
            Pair(R.string.note_fork_manual, { NoteForkManualScreen() }),
        )

    DisposableEffect(Unit) {
        context.preventSleep()
        onDispose {
            context.allowSleep()
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(top = 8.dp),
    ) {
        Navigation(
            pages = pages,
            pagerState = pagerState,
        )

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            contentPadding = PaddingValues(vertical = 12.dp),
        ) { page ->
            val content = pages.getOrNull(page)?.second ?: { ErrorScreen() }
            content()
        }
    }
}

// ====== Private composables
@Composable
private fun Navigation(
    pages: List<Pair<Int, @Composable (() -> Unit)>>,
    pagerState: PagerState,
) {
    val viewModel = koinViewModel<NoteForkScreenViewModel>()
    val coroutineScope = rememberCoroutineScope()

    PilledTabRow(modifier = Modifier.padding(horizontal = 24.dp)) {
        pages.forEachIndexed { index, (first) ->
            val selected = pagerState.currentPage == index

            PilledTabItem(
                text = stringResource(id = first),
                isSelected = selected,
                onClick = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                        viewModel.setNoteForkMode(index)
                    }
                },
            )
        }
    }
}
