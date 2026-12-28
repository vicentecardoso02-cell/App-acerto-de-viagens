package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.AppLanguage
import com.example.data.local.AppPreferences
import com.example.data.local.ReminderEntity
import com.example.data.local.TruckEntity
import com.example.ui.i18n.AppLocale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.NumberFormat

object ReminderAlertHelper {
    const val ALERT_WINDOW_DAYS_MS: Long = 3L * 24L * 60L * 60L * 1000L
    const val ALERT_WINDOW_KM: Long = 1_500L

    fun getUpcomingReminders(
        reminders: List<ReminderEntity>,
        trucks: List<TruckEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ReminderEntity> {
        val truckById = trucks.associateBy { it.id }
        val maxAlertDate = nowMillis + ALERT_WINDOW_DAYS_MS
        return reminders.filter { r ->
            if (r.isCompleted) return@filter false
            val dateMatch = r.targetDateMillis != null && r.targetDateMillis <= maxAlertDate
            val truckKm = truckById[r.truckId]?.currentOdometerKm ?: 0L
            val kmMatch = r.targetOdometerKm != null && (r.targetOdometerKm - truckKm) <= ALERT_WINDOW_KM
            dateMatch || kmMatch
        }.sortedWith(
            compareBy<ReminderEntity>(
                { it.targetDateMillis ?: Long.MAX_VALUE },
                { it.targetOdometerKm ?: Long.MAX_VALUE }
            )
        )
    }
}

object ReminderNotificationHelper {
    const val CHANNEL_ID = "acerto_viagem_reminders"
    private const val PREFS_NAME = "reminder_notification_prefs"
    private const val KEY_PREFIX = "last_notified_"
    const val DAY_MS: Long = 24L * 60L * 60L * 1000L
    const val REPEAT_INTERVAL_MS: Long = 12L * 60L * 60L * 1000L
    private const val ALARM_REQUEST_CODE = 4201

    fun ensureChannel(context: Context, language: AppLanguage = AppPreferences(context).getLanguage()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channelName = AppLocale.tr(
                language,
                "Lembretes Acerto de Viagem",
                "Acerto de Viagem Reminders",
                "Recordatorios Acerto de Viagem"
            )
            val channelDesc = AppLocale.tr(
                language,
                "Alertas a cada 12 horas de lembretes e planos preventivos próximos.",
                "Alerts every 12 hours for upcoming reminders and preventive plans.",
                "Alertas cada 12 horas de recordatorios y planes preventivos próximos."
            )
            val channel = NotificationChannel(
                CHANNEL_ID,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = channelDesc
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleDailyCheck(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + REPEAT_INTERVAL_MS
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_HALF_DAY,
            pendingIntent
        )
    }

    fun buildNotificationDetails(
        reminder: ReminderEntity,
        truck: TruckEntity?,
        language: AppLanguage,
        nowMillis: Long
    ): String {
        val numFmt = NumberFormat.getIntegerInstance(AppLocale.javaLocale(language))
        val typeLabel = reminder.customTypeLabel.trim().ifBlank {
            AppLocale.reminderTypeLabel(reminder.type, language)
        }
        return buildString {
            append(typeLabel)
            reminder.targetOdometerKm?.let { targetKm ->
                val currentKm = truck?.currentOdometerKm ?: 0L
                val remaining = targetKm - currentKm
                if (remaining <= 0L) {
                    append(
                        AppLocale.tr(
                            language,
                            " • KM vencido (${numFmt.format(targetKm)} km)",
                            " • KM overdue (${numFmt.format(targetKm)} km)",
                            " • KM vencido (${numFmt.format(targetKm)} km)"
                        )
                    )
                } else {
                    append(
                        AppLocale.tr(
                            language,
                            " • Faltam ${numFmt.format(remaining)} km",
                            " • ${numFmt.format(remaining)} km left",
                            " • Faltan ${numFmt.format(remaining)} km"
                        )
                    )
                }
            }
            reminder.targetDateMillis?.let { targetMs ->
                val diffDays = ((targetMs - nowMillis) / DAY_MS)
                when {
                    diffDays < 0L -> append(
                        AppLocale.tr(language, " • Atrasado", " • Overdue", " • Atrasado")
                    )
                    diffDays == 0L -> append(
                        AppLocale.tr(language, " • Vence hoje", " • Due today", " • Vence hoy")
                    )
                    else -> append(
                        AppLocale.tr(
                            language,
                            " • Em $diffDays dia(s)",
                            " • In $diffDays day(s)",
                            " • En $diffDays día(s)"
                        )
                    )
                }
            }
        }
    }

    fun syncAndNotifyIfDue(
        context: Context,
        reminders: List<ReminderEntity>,
        trucks: List<TruckEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val language = AppPreferences(context).getLanguage()
        ensureChannel(context, language)
        if (!hasNotificationPermission(context)) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val upcoming = ReminderAlertHelper.getUpcomingReminders(reminders, trucks, nowMillis)
        val upcomingIds = upcoming.map { it.id }.toSet()

        val editor = prefs.edit()
        prefs.all.keys
            .filter { it.startsWith(KEY_PREFIX) }
            .forEach { key ->
                val id = key.removePrefix(KEY_PREFIX).toIntOrNull()
                if (id == null || id !in upcomingIds) {
                    editor.remove(key)
                }
            }

        val truckById = trucks.associateBy { it.id }
        val manager = NotificationManagerCompat.from(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        upcoming.forEach { reminder ->
            val key = "$KEY_PREFIX${reminder.id}"
            val lastSent = prefs.getLong(key, 0L)
            if (nowMillis - lastSent < REPEAT_INTERVAL_MS) return@forEach

            val truck = truckById[reminder.truckId]
            val plateSuffix = truck?.plate?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
            val details = buildNotificationDetails(reminder, truck, language, nowMillis)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("${reminder.title}$plateSuffix")
                .setContentText(details)
                .setStyle(NotificationCompat.BigTextStyle().bigText(details))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build()

            try {
                manager.notify(10_000 + reminder.id, notification)
                editor.putLong(key, nowMillis)
            } catch (_: SecurityException) {
                // Permission revoked dynamically
            }
        }
        editor.apply()
    }
}

class ReminderNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderNotificationHelper.scheduleDailyCheck(appContext)
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val session = AppPreferences(appContext).getSession()
                val dbName = AppDatabase.dbNameForSession(session)
                val dao = AppDatabase.getInstance(appContext, dbName).fleetDao()
                val reminders = dao.getAllPendingReminders()
                val trucks = dao.getAllTrucksOnce()
                ReminderNotificationHelper.syncAndNotifyIfDue(appContext, reminders, trucks)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
