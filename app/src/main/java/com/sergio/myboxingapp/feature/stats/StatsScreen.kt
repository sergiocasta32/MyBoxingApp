package com.sergio.myboxingapp.feature.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.sergio.myboxingapp.ui.dayLabel
import com.sergio.myboxingapp.ui.monthTitle

@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StatsContent(state, onPreviousMonth = viewModel::previousMonth, onNextMonth = viewModel::nextMonth)
}

@Composable
private fun StatsContent(state: StatsState, onPreviousMonth: () -> Unit, onNextMonth: () -> Unit) {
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
        }
        // key: Compose reconoce cada fila por su id y no la redibuja si solo se añade otra arriba.
        items(state.sessions, key = { it.id }) { session -> SessionRow(session) }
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

@Composable
private fun SessionRow(session: Session) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dayLabel(session.date), style = MaterialTheme.typography.titleSmall)
                Text(session.comboName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = pluralStringResource(R.plurals.stats_session_detail, session.totalPunches, session.totalPunches, session.durationMinutes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = if (session.completed) "✅" else "⏹",
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}
