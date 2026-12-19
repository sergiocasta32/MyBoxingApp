package com.sergio.myboxingapp.feature.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.MonthCalendar
import com.sergio.myboxingapp.domain.Session
import com.sergio.myboxingapp.ui.components.MonthGrid
import com.sergio.myboxingapp.ui.components.SectionCard
import com.sergio.myboxingapp.ui.components.SummaryTiles
import com.sergio.myboxingapp.ui.components.WeeklyBarChart
import com.sergio.myboxingapp.ui.monthTitle
import kotlinx.coroutines.launch

@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletedMessage = stringResource(R.string.stats_session_deleted)
    val undoLabel = stringResource(R.string.home_undo)

    // Borra al momento y ofrece "Deshacer" unos segundos. Si se pulsa, la sesión vuelve.
    val onDelete: (Session) -> Unit = { session ->
        viewModel.deleteSession(session)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(deletedMessage, actionLabel = undoLabel, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) viewModel.restoreSession(session)
        }
    }

    Box(Modifier.fillMaxSize()) {
        StatsContent(state, onPreviousMonth = viewModel::previousMonth, onNextMonth = viewModel::nextMonth, onDelete = onDelete)
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun StatsContent(
    state: StatsState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDelete: (Session) -> Unit,
) {
    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { SummaryTiles(state.summary) }
        state.month?.let { month ->
            item { MonthCard(month, state.canGoToNextMonth, onPreviousMonth, onNextMonth) }
        }
        item { SectionCard(title = stringResource(R.string.last_seven_days)) { WeeklyBarChart(state.weekBars) } }
        item { Text(stringResource(R.string.stats_history), style = MaterialTheme.typography.titleMedium) }
        if (state.sessions.isEmpty()) {
            item { Text(stringResource(R.string.stats_no_sessions), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            item {
                Text(
                    text = stringResource(R.string.stats_history_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // key: Compose reconoce cada fila por su id y no la redibuja si solo se añade otra arriba.
        items(state.sessions, key = { it.id }) { session -> SessionHistoryRow(session, onDelete) }
    }
}

@Composable
private fun MonthCard(month: MonthCalendar, canGoNext: Boolean, onPrevious: () -> Unit, onNext: () -> Unit) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious) {
                Icon(painterResource(R.drawable.ic_chevron_left), contentDescription = stringResource(R.string.stats_previous_month))
            }
            Text(
                text = monthTitle(month.month),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onNext, enabled = canGoNext) {
                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = stringResource(R.string.stats_next_month))
            }
        }
        MonthGrid(month)
    }
}
