package com.sergio.myboxingapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergio.myboxingapp.domain.MonthCalendar
import com.sergio.myboxingapp.domain.MonthDay
import com.sergio.myboxingapp.domain.monthCalendar
import com.sergio.myboxingapp.ui.theme.MyBoxingTheme
import java.time.LocalDate
import java.time.YearMonth

/**
 * Rejilla del mes "tipo GitHub": una casilla por día, coloreada si entrenó.
 * Se dibuja con filas normales (no LazyVerticalGrid) porque va dentro de una lista que ya hace scroll.
 */
@Composable
fun MonthGrid(calendar: MonthCalendar, modifier: Modifier = Modifier) {
    // Huecos (null) antes del día 1 y al final, para completar semanas de 7.
    val cells: List<MonthDay?> = List(calendar.leadingBlanks) { null } + calendar.days
    val weeks = cells.chunked(7).map { week -> week + List(7 - week.size) { null } }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            weekdayInitials().forEach { initial ->
                Text(
                    text = initial,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        weeks.forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day -> DayCell(day, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DayCell(day: MonthDay?, modifier: Modifier) {
    val shape = RoundedCornerShape(6.dp)
    val color = when {
        day == null -> Color.Transparent
        day.trained -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(color, shape)
            .then(
                if (day?.isToday == true) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, shape) else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (day != null) {
            Text(text = "${day.date.dayOfMonth}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Preview
@Composable
private fun MonthGridPreview() {
    val today = LocalDate.of(2026, 12, 18)
    val trained = setOf(1, 2, 3, 5, 8, 9, 10, 11, 15, 16, 17).map { today.withDayOfMonth(it) }.toSet()
    MyBoxingTheme {
        MonthGrid(monthCalendar(YearMonth.from(today), trained, today))
    }
}
