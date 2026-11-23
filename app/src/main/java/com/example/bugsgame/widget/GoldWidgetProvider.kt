package com.example.bugsgame.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.bugsgame.R
import com.example.bugsgame.data.GoldRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoldWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_gold)

        CoroutineScope(Dispatchers.IO).launch {
            val goldRate = GoldRepository().getCurrentGoldRate()

            withContext(Dispatchers.Main) {
                if (goldRate > 0.0) {
                    views.setTextViewText(R.id.tvGoldWidgetRate, "%.2f ₽".format(goldRate))
                } else {
                    views.setTextViewText(R.id.tvGoldWidgetRate, "Ошибка сети")
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}