package com.sergio.myboxingapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.DayBar
import com.sergio.myboxingapp.ui.theme.MyBoxingTheme
import java.time.LocalDate

/** Iniciales de lunes a domingo (strings.xml); DayOfWeek.value va de 1 (lunes) a 7 (domingo). */
@Composable
fun weekdayInitials(): List<String> = stringArrayResource(R.array.weekday_initials).toList()

/** 7 puntos de lunes a domingo; se encienden los días entrenados. */
@Composable
fun WeekDots(trained: List<Boolean>, modifier: Modifier = Modifier) {
    val initials = weekdayInitials()
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        trained.forEachIndexed { index, isTrained ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            color = if (isTrained) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            shape = CircleShape,
                        ),
                )
                Text(
                    text = initials[index],
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Barras de los últimos 7 días. La altura es proporcional a los golpes del día;
 * un día entrenado sin golpes (domingo de descanso activo) se ve igualmente como barra baja.
 */
@Composable
fun WeeklyBarChart(days: List<DayBar>, modifier: Modifier = Modifier, chartHeight: Int = 120) {
    val initials = weekdayInitials()
    val maxPunches = days.maxOfOrNull { it.punches }?.coerceAtLeast(1) ?: 1
    Row(
        modifier = modifier.fillMaxWidth().height(chartHeight.dp + 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEach { day ->
            val fraction = when {
                day.punches > 0 -> day.punches.toFloat() / maxPunches
                day.trained -> 0.1f
                else -> 0.03f
            }
            Column(
                modifier = Modifier.fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(chartHeight.dp * fraction)
                        .background(
                            color = if (day.trained) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                        ),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = initials[day.date.dayOfWeek.value - 1],
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun WeekViewsPreview() {
    val today = LocalDate.of(2026, 12, 18)
    val punches = listOf(0, 120, 210, 0, 360, 90, 280)
    MyBoxingTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            WeekDots(listOf(true, true, false, true, true, false, false))
            WeeklyBarChart(
                punches.mapIndexed { i, p -> DayBar(today.minusDays(6L - i), p, trained = p > 0) },
            )
        }
    }
}
