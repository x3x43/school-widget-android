package ru.lotjason.schoolwidget.widget

import androidx.glance.appwidget.GlanceAppWidgetReceiver

class SchoolWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = SchoolWidget()
}
