package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.R
import com.example.data.local.AccountMode
import com.example.data.local.AppPreferences
import com.example.ui.i18n.AppLocale

class QuickEntryCompactWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateCompactWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            intent.action == Intent.ACTION_LOCALE_CHANGED
        ) {
            QuickEntryWidgetProvider.updateAll(context)
        }
    }

    companion object {
        internal fun updateCompactWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = AppPreferences(context)
            val lang = prefs.getLanguage()
            val isDriverMode = prefs.getProfile().accountMode == AccountMode.DRIVER

            val views = RemoteViews(context.packageName, R.layout.widget_quick_entry_4x1)

            views.setTextViewText(
                R.id.widget_label_fuel,
                AppLocale.tr(lang, "Abast.", "Fuel", "Diésel")
            )
            views.setTextViewText(
                R.id.widget_label_expense,
                AppLocale.tr(lang, "Desp.", "Exp.", "Gasto")
            )
            views.setTextViewText(
                R.id.widget_label_maintenance,
                AppLocale.tr(lang, "Manut.", "Maint.", "Mant.")
            )
            views.setTextViewText(
                R.id.widget_label_trip,
                AppLocale.tr(lang, "Frete", "Trip", "Flete")
            )

            views.setContentDescription(
                R.id.widget_btn_fuel,
                AppLocale.tr(lang, "Novo abastecimento", "New fueling", "Nuevo combustible")
            )
            views.setContentDescription(
                R.id.widget_btn_expense,
                AppLocale.tr(lang, "Nova despesa", "New expense", "Nuevo gasto")
            )
            views.setContentDescription(
                R.id.widget_btn_maintenance,
                AppLocale.tr(lang, "Nova manutenção", "New maintenance", "Nuevo mantenimiento")
            )
            views.setContentDescription(
                R.id.widget_btn_trip,
                AppLocale.tr(lang, "Novo frete", "New trip", "Nuevo flete")
            )

            views.setViewVisibility(
                R.id.widget_btn_trip,
                if (isDriverMode) View.GONE else View.VISIBLE
            )

            views.setOnClickPendingIntent(
                R.id.widget_header,
                QuickEntryWidgetProvider.buildLaunchIntent(context, QuickEntryWidgetProvider.ACTION_OPEN_APP, 200)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_fuel,
                QuickEntryWidgetProvider.buildLaunchIntent(context, QuickEntryWidgetProvider.ACTION_NEW_FUELING, 201)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_expense,
                QuickEntryWidgetProvider.buildLaunchIntent(context, QuickEntryWidgetProvider.ACTION_NEW_EXPENSE, 202)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_maintenance,
                QuickEntryWidgetProvider.buildLaunchIntent(context, QuickEntryWidgetProvider.ACTION_NEW_MAINTENANCE, 203)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_trip,
                QuickEntryWidgetProvider.buildLaunchIntent(context, QuickEntryWidgetProvider.ACTION_NEW_TRIP, 204)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
