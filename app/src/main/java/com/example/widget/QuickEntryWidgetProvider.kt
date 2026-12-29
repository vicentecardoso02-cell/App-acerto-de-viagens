package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AccountMode
import com.example.data.local.AppPreferences
import com.example.ui.i18n.AppLocale

class QuickEntryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            intent.action == Intent.ACTION_LOCALE_CHANGED
        ) {
            updateAll(context)
        }
    }

    companion object {
        const val EXTRA_QUICK_ACTION = "com.example.widget.EXTRA_QUICK_ACTION"
        const val ACTION_OPEN_APP = "open_app"
        const val ACTION_NEW_FUELING = "new_fueling"
        const val ACTION_NEW_EXPENSE = "new_expense"
        const val ACTION_NEW_MAINTENANCE = "new_maintenance"
        const val ACTION_NEW_TRIP = "new_trip"

        fun updateAll(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val fullComponent = ComponentName(context, QuickEntryWidgetProvider::class.java)
            appWidgetManager.getAppWidgetIds(fullComponent).forEach { id ->
                updateAppWidget(context, appWidgetManager, id)
            }
            val compactComponent = ComponentName(context, QuickEntryCompactWidgetProvider::class.java)
            appWidgetManager.getAppWidgetIds(compactComponent).forEach { id ->
                QuickEntryCompactWidgetProvider.updateCompactWidget(context, appWidgetManager, id)
            }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = AppPreferences(context)
            val lang = prefs.getLanguage()
            val profile = prefs.getProfile()
            val session = prefs.getSession()
            val isDriverMode = profile.accountMode == AccountMode.DRIVER
            val activePlate = session.assignedTruckPlate
                .ifBlank { profile.defaultPlate }
                .trim()
                .uppercase()

            val views = RemoteViews(context.packageName, R.layout.widget_quick_entry)

            views.setTextViewText(R.id.widget_title, context.getString(R.string.app_name))
            views.setTextViewText(
                R.id.widget_subtitle,
                AppLocale.tr(lang, "Lançamento rápido", "Quick entry", "Registro rápido")
            )
            views.setTextViewText(
                R.id.widget_label_fuel,
                AppLocale.tr(lang, "Abastecer", "Fuel", "Diésel")
            )
            views.setTextViewText(
                R.id.widget_label_expense,
                AppLocale.tr(lang, "Despesa", "Expense", "Gasto")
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

            if (activePlate.isNotEmpty()) {
                views.setTextViewText(R.id.widget_plate_badge, activePlate)
                views.setViewVisibility(R.id.widget_plate_badge, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_plate_badge, View.GONE)
            }

            // Drivers only see actions they are permitted to create
            views.setViewVisibility(
                R.id.widget_btn_trip,
                if (isDriverMode) View.GONE else View.VISIBLE
            )

            views.setOnClickPendingIntent(
                R.id.widget_header,
                buildLaunchIntent(context, ACTION_OPEN_APP, 100)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_fuel,
                buildLaunchIntent(context, ACTION_NEW_FUELING, 101)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_expense,
                buildLaunchIntent(context, ACTION_NEW_EXPENSE, 102)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_maintenance,
                buildLaunchIntent(context, ACTION_NEW_MAINTENANCE, 103)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_trip,
                buildLaunchIntent(context, ACTION_NEW_TRIP, 104)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        internal fun buildLaunchIntent(
            context: Context,
            quickAction: String,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.widget.ACTION_$quickAction"
                putExtra(EXTRA_QUICK_ACTION, quickAction)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
