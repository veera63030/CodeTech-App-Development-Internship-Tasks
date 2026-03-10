package com.fittrack.app.ui.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.fittrack.app.R
import com.fittrack.app.data.FitTrackDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

// FIX #13: StepWidgetProvider previously read TrackingService.liveState.value
// directly — only valid while the service is alive. The widget must work even
// when the app/service is not running.  Read today's step total from Room DB
// using a short-lived coroutine scope (standard pattern for AppWidgetProvider).
class StepWidgetProvider : AppWidgetProvider() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        scope.launch {
            val steps = getTodayStepsFromDb(context)
            val goalPct = ((steps.toFloat() / 10_000f) * 100).toInt().coerceIn(0, 100)

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_step_layout).apply {
                    setTextViewText(R.id.widget_steps, steps.toString())
                    setProgressBar(R.id.widget_progress, 100, goalPct, false)
                }
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }

    private suspend fun getTodayStepsFromDb(context: Context): Int {
        return try {
            val db  = FitTrackDatabase.getInstance(context)
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startMs = cal.timeInMillis
            val endMs   = startMs + 86_400_000L
            db.stepSessionDao().getTodaySteps(startMs, endMs).first() ?: 0
        } catch (e: Exception) {
            0
        }
    }
}
