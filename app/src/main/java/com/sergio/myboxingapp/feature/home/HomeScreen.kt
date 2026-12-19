package com.sergio.myboxingapp.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.ui.components.MonthGrid
import com.sergio.myboxingapp.ui.components.SectionCard
import com.sergio.myboxingapp.ui.components.SummaryTiles
import com.sergio.myboxingapp.ui.components.WeekDots
import com.sergio.myboxingapp.ui.components.WeeklyBarChart
import com.sergio.myboxingapp.ui.monthTitle

/** Conecta el ViewModel con la pantalla. La pantalla en sí (HomeContent) solo recibe datos. */
@Composable
fun HomeScreen(onStartSession: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Cada vez que se vuelve a la pantalla se recalcula la hora (mensaje de mañana/tarde/noche).
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    HomeContent(
        state = state,
        onStartSession = onStartSession,
        onSkipCombo = viewModel::skipCombo,
        onUndo = viewModel::undoToday,
    )
}

@Composable
private fun HomeContent(
    state: HomeState,
    onStartSession: () -> Unit,
    onSkipCombo: () -> Unit,
    onUndo: () -> Unit,
) {
    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(state.greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = stringResource(R.string.home_quote, state.quote),
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        state.dailyCombo?.let { dailyCombo ->
            item { DailyComboCard(dailyCombo) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onStartSession, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.home_start_session))
                    }
                    // El domingo no hay combo que saltar.
                    if (dailyCombo.combo != null) {
                        OutlinedButton(onClick = onSkipCombo, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.home_skip_combo))
                        }
                    }
                    if (state.trainedToday) {
                        TextButton(onClick = onUndo, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                            Icon(painterResource(R.drawable.ic_undo), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(R.string.home_undo))
                        }
                    }
                }
            }
        }
        item { SummaryTiles(state.summary) }
        item { WeekCard(state) }
        item { SectionCard(title = stringResource(R.string.last_seven_days)) { WeeklyBarChart(state.weekBars) } }
        state.month?.let { month ->
            item { SectionCard(title = monthTitle(month.month)) { MonthGrid(month) } }
        }
    }
}

/** Los 7 puntos de la semana y cuánto falta para el objetivo semanal. */
@Composable
private fun WeekCard(state: HomeState) {
    SectionCard(title = stringResource(R.string.home_this_week)) {
        WeekDots(state.weekDots)
        Text(
            text = pluralStringResource(R.plurals.home_weekly_goal, state.weeklyGoal, state.trainedThisWeek, state.weeklyGoal),
            style = MaterialTheme.typography.bodyMedium,
            color = if (state.weeklyGoalReached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.weeklyGoalReached) {
            Text(stringResource(R.string.home_weekly_goal_reached), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}
