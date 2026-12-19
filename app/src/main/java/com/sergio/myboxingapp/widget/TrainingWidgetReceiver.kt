package com.sergio.myboxingapp.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/** Lo que el sistema conoce del widget (está en el AndroidManifest): le dice qué GlanceAppWidget pintar. */
class TrainingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TrainingWidget()
}
