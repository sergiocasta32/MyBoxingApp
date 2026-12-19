package com.sergio.myboxingapp.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.sergio.myboxingapp.MainActivity
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.summarize
import com.sergio.myboxingapp.domain.trainedDays
import com.sergio.myboxingapp.ui.theme.BoxingRed
import com.sergio.myboxingapp.ui.theme.Night
import com.sergio.myboxingapp.ui.theme.TextPrimary
import com.sergio.myboxingapp.ui.theme.TextSecondary
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/** Lo que pinta el widget, ya calculado. */
private data class WidgetData(val todayLabel: String, val headline: String, val streakLine: String)

/**
 * Widget de la pantalla de inicio con la combo de hoy y la racha. Glance se parece a Compose,
 * pero sus componentes son otros (androidx.glance.*): al final se convierten en RemoteViews,
 * que es lo único que el launcher sabe pintar.
 */
class TrainingWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = loadData(context)
        provideContent { WidgetContent(data) }
    }

    private suspend fun loadData(context: Context): WidgetData {
        val deps = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val today = LocalDate.now(deps.clock())
        val daily = deps.comboRepository().ensureTodayCombo(today)
        val sessions = deps.sessionRepository().sessions.first()
        val streak = summarize(sessions, today).currentStreak
        val trainedToday = today in trainedDays(sessions)
        return WidgetData(
            todayLabel = context.getString(R.string.widget_today),
            headline = daily.combo?.notation ?: daily.day.message.orEmpty(),
            streakLine = if (trainedToday) {
                context.resources.getQuantityString(R.plurals.widget_trained_today, streak, streak)
            } else {
                context.resources.getQuantityString(R.plurals.widget_streak, streak, streak)
            },
        )
    }
}

@Composable
private fun WidgetContent(data: WidgetData) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Night)
            .cornerRadius(16.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Text(data.todayLabel, style = TextStyle(color = ColorProvider(TextSecondary), fontSize = 13.sp))
        Text(
            text = data.headline,
            style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 24.sp, fontWeight = FontWeight.Bold),
            maxLines = 2,
        )
        Spacer(GlanceModifier.height(8.dp))
        Text(data.streakLine, style = TextStyle(color = ColorProvider(BoxingRed), fontSize = 14.sp, fontWeight = FontWeight.Bold))
    }
}
