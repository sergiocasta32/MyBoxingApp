package com.sergio.myboxingapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.TrainingSummary
import com.sergio.myboxingapp.ui.theme.MyBoxingTheme

/** Las 4 cifras principales en una rejilla de 2x2. Se usa en Home y en Estadísticas. */
@Composable
fun SummaryTiles(summary: TrainingSummary, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val fire = if (summary.isOnFire) " 🔥" else ""
            StatTile(stringResource(R.string.stat_current_streak), "${summary.currentStreak}$fire", Modifier.weight(1f))
            StatTile(stringResource(R.string.stat_best_streak), "${summary.bestStreak}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile(stringResource(R.string.stat_completed_sessions), "${summary.completedSessions}", Modifier.weight(1f))
            StatTile(stringResource(R.string.stat_total_punches), "${summary.totalPunches}", Modifier.weight(1f))
        }
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun SummaryTilesPreview() {
    MyBoxingTheme {
        SummaryTiles(TrainingSummary(currentStreak = 4, bestStreak = 9, completedSessions = 23, totalPunches = 1840))
    }
}
