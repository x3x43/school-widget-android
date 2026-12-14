package ru.lotjason.schoolwidget.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ru.lotjason.schoolwidget.Prefs
import ru.lotjason.schoolwidget.buildUiState
import java.util.concurrent.TimeUnit

private const val UNIQUE_WORK = "school-widget-refresh"

suspend fun refreshWidgets(context: Context) {
    SchoolWidget().updateAll(context)
}

/** Обновление в момент ближайшего звонка, как refreshAfterDate в оригинале. */
fun scheduleWidgetRefresh(context: Context, delayMillis: Long) {
    val request = OneTimeWorkRequestBuilder<WidgetRefreshWorker>()
        .setInitialDelay(maxOf(60_000L, delayMillis), TimeUnit.MILLISECONDS)
        .build()
    WorkManager.getInstance(context.applicationContext)
        .enqueueUniqueWork(UNIQUE_WORK, ExistingWorkPolicy.REPLACE, request)
}

class WidgetRefreshWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val prefs = Prefs(applicationContext)
        val now = System.currentTimeMillis()
        refreshWidgets(applicationContext)
        val state = buildUiState(
            now = now,
            parsed = prefs.parsedWeek(),
            accentHex = prefs.accent,
            monochrome = prefs.monochrome,
        )
        scheduleWidgetRefresh(applicationContext, state.refreshAt - now)
        Result.success()
    } catch (_: Exception) {
        Result.retry()
    }
}
