package com.example.braindump.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.braindump.MainActivity
import com.example.braindump.R

/**
 * Widget redesenhado: header com "braindump" + pílula clicável + 2 botões circulares
 * (edit → captura rápida, home → abre o app principal).
 */
class BraindumpWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) updateAppWidget(context, appWidgetManager, id)
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.braindump_widget_layout)

        // Pílula + botão edit → captura rápida (WidgetInputActivity)
        val capturePI = pendingActivity(context, WidgetInputActivity::class.java, requestCode = 0)
        views.setOnClickPendingIntent(R.id.widget_input_trigger, capturePI)
        views.setOnClickPendingIntent(R.id.widget_send_button,   capturePI)

        // Botão home → abre o app principal
        val homePI = pendingActivity(context, MainActivity::class.java, requestCode = 1)
        views.setOnClickPendingIntent(R.id.widget_open_app, homePI)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun pendingActivity(
        context: Context,
        cls: Class<*>,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, cls).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
