package com.example.data.model

import com.example.data.local.ExpenseEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.OdometerLogEntity
import com.example.data.local.TripEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class OdometerCheckpoint(
    val truckId: Int,
    val dateMillis: Long,
    val odometerKm: Long,
    val source: String,
    val key: String
)

object OdometerValidator {
    private val ptBrLocale = Locale.forLanguageTag("pt-BR")

    fun dayKey(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) * 10000 +
            (cal.get(Calendar.MONTH) + 1) * 100 +
            cal.get(Calendar.DAY_OF_MONTH)
    }

    private fun fmtDate(millis: Long): String {
        return SimpleDateFormat("dd/MM/yyyy", ptBrLocale).format(Date(millis))
    }

    private fun fmtKm(km: Long): String {
        return "${NumberFormat.getIntegerInstance(ptBrLocale).format(km)} km"
    }

    fun buildCheckpoints(
        trips: List<TripEntity>,
        expenses: List<ExpenseEntity>,
        maintenanceRecords: List<MaintenanceRecordEntity>,
        odometerLogs: List<OdometerLogEntity>
    ): List<OdometerCheckpoint> {
        val list = mutableListOf<OdometerCheckpoint>()

        trips.forEach { t ->
            if (t.odometerStartKm > 0L) {
                list.add(
                    OdometerCheckpoint(
                        truckId = t.truckId,
                        dateMillis = t.startDateMillis,
                        odometerKm = t.odometerStartKm,
                        source = "saída da viagem",
                        key = "trip_${t.id}_start"
                    )
                )
            }
            val endKm = t.odometerEndKm
            val endDate = t.endDateMillis
            if (endKm != null && endKm > 0L && endDate != null) {
                list.add(
                    OdometerCheckpoint(
                        truckId = t.truckId,
                        dateMillis = endDate,
                        odometerKm = endKm,
                        source = "fechamento da viagem",
                        key = "trip_${t.id}_end"
                    )
                )
            }
        }

        expenses.forEach { e ->
            val km = e.odometerKm
            if (km != null && km > 0L) {
                list.add(
                    OdometerCheckpoint(
                        truckId = e.truckId,
                        dateMillis = e.dateMillis,
                        odometerKm = km,
                        source = if (e.description.isNotBlank()) e.description else e.categoryDisplayLabel,
                        key = "expense_${e.id}"
                    )
                )
            }
        }

        maintenanceRecords.forEach { m ->
            if (m.odometerKm > 0L) {
                list.add(
                    OdometerCheckpoint(
                        truckId = m.truckId,
                        dateMillis = m.dateMillis,
                        odometerKm = m.odometerKm,
                        source = if (m.serviceTitle.isNotBlank()) m.serviceTitle else "manutenção",
                        key = "maint_${m.id}"
                    )
                )
            }
        }

        odometerLogs.forEach { l ->
            if (l.odometerKm > 0L) {
                list.add(
                    OdometerCheckpoint(
                        truckId = l.truckId,
                        dateMillis = l.dateMillis,
                        odometerKm = l.odometerKm,
                        source = if (l.source.isNotBlank()) l.source else "odômetro",
                        key = "odo_${l.id}"
                    )
                )
            }
        }

        return list
    }

    /**
     * Checks whether [odometerKm] on [dateMillis] conflicts chronologically with existing
     * records for [truckId].
     *
     * Returns a Portuguese error message when:
     * - An earlier date already has a higher odometer reading than [odometerKm].
     * - A later date already has a lower odometer reading than [odometerKm].
     */
    fun validateConflict(
        truckId: Int,
        dateMillis: Long,
        odometerKm: Long,
        checkpoints: List<OdometerCheckpoint>,
        excludeKeys: Set<String> = emptySet()
    ): String? {
        if (truckId == 0 || odometerKm <= 0L) return null
        val targetDay = dayKey(dateMillis)
        val relevant = checkpoints.filter { it.truckId == truckId && it.key !in excludeKeys }

        val earlierConflict = relevant
            .filter { dayKey(it.dateMillis) < targetDay && it.odometerKm > odometerKm }
            .maxWithOrNull(compareBy<OdometerCheckpoint> { it.odometerKm }.thenBy { it.dateMillis })

        if (earlierConflict != null) {
            return "Conflito: em ${fmtDate(earlierConflict.dateMillis)} (${earlierConflict.source}) foi registrado ${fmtKm(earlierConflict.odometerKm)}. A quilometragem de ${fmtDate(dateMillis)} não pode ser menor que a data anterior."
        }

        val laterConflict = relevant
            .filter { dayKey(it.dateMillis) > targetDay && it.odometerKm < odometerKm }
            .minWithOrNull(compareBy<OdometerCheckpoint> { it.odometerKm }.thenBy { it.dateMillis })

        if (laterConflict != null) {
            return "Conflito: em ${fmtDate(laterConflict.dateMillis)} (${laterConflict.source}) foi registrado ${fmtKm(laterConflict.odometerKm)}. A quilometragem de ${fmtDate(dateMillis)} está acima dessa data posterior."
        }

        return null
    }
}
