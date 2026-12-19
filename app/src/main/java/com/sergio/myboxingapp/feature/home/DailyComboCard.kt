package com.sergio.myboxingapp.feature.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.DailyCombo
import com.sergio.myboxingapp.domain.TrainingDay
import com.sergio.myboxingapp.ui.components.SectionCard
import com.sergio.myboxingapp.video.ComboVideoPlayer

/** La combo de hoy: lo principal es el vídeo; el texto se queda en lo justo. El domingo, las actividades. */
@Composable
fun DailyComboCard(dailyCombo: DailyCombo, modifier: Modifier = Modifier) {
    val day = dailyCombo.day
    SectionCard(modifier = modifier, title = stringResource(R.string.home_combo_of_the_day)) {
        // Nivel y mensaje del día en una sola línea ("Sesión libre · Hoy elige tu ritmo").
        Text(
            text = listOfNotNull(day.title, day.message).joinToString(" · "),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        val combo = dailyCombo.combo
        if (combo != null) {
            Text(combo.notation, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            // Los nombres de los golpes van en las píldoras de debajo del vídeo.
            ComboVideoPlayer(combo.moves)
        } else if (day is TrainingDay.ActiveRest) {
            day.activities.forEach { activity ->
                Text(stringResource(R.string.home_activity_bullet, activity), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
