package com.example.data.model

import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.FreightDirection
import com.example.data.local.IncomeEntity
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.TripEntity
import com.example.data.local.TripFreightEntity
import com.example.data.local.TruckEntity
import java.util.Calendar

enum class MaintenanceUrgency(val label: String) {
    OK("Em Dia"),
    ATENCAO("Próxima"),
    VENCIDA("Vencida")
}

data class MaintenancePlanStatus(
    val plan: MaintenancePlanEntity,
    val truckName: String,
    val truckPlate: String,
    val currentOdometerKm: Long,
    val remainingKm: Long,
    val progressFraction: Float,
    val urgency: MaintenanceUrgency,
    val remainingDays: Long? = null
)

data class TripFinancialSummary(
    val trip: TripEntity,
    val truckName: String,
    val truckPlate: String,
    val extraFreights: List<TripFreightEntity> = emptyList(),
    val expenses: List<ExpenseEntity>,
    val maintenanceRecords: List<MaintenanceRecordEntity> = emptyList(),
    val incomes: List<IncomeEntity> = emptyList(),
    val totalExpenses: Double,
    val expensesByCategory: Map<ExpenseCategory, Double>,
    val totalLiters: Double
) {
    val totalFreightsCount: Int get() = 1 + extraFreights.size
    val idaFreightsCount: Int
        get() = (if (trip.direction == FreightDirection.IDA) 1 else 0) +
            extraFreights.count { it.direction == FreightDirection.IDA }
    val voltaFreightsCount: Int
        get() = (if (trip.direction == FreightDirection.VOLTA) 1 else 0) +
            extraFreights.count { it.direction == FreightDirection.VOLTA }
    val totalFreightValue: Double
        get() = trip.freightValue + extraFreights.sumOf { it.freightValue }
    val totalAdvanceAmount: Double
        get() = trip.safeAdvanceAmount + extraFreights.sumOf { it.safeAdvanceAmount }
    val totalBalanceAmount: Double
        get() = trip.balanceAmount + extraFreights.sumOf { it.balanceAmount }
    val totalReceivedAmount: Double
        get() = trip.totalReceivedAmount + extraFreights.sumOf { it.totalReceivedAmount }
    val totalPendingBalanceAmount: Double
        get() = trip.pendingBalanceAmount + extraFreights.sumOf { it.pendingBalanceAmount }
    val totalPendingAdvanceAmount: Double
        get() = trip.pendingAdvanceAmount + extraFreights.sumOf { it.pendingAdvanceAmount }
    val hasPendingPayments: Boolean
        get() = totalPendingAdvanceAmount > 0.01 || totalPendingBalanceAmount > 0.01
    val maintenanceExpensesTotal: Double
        get() = expensesByCategory[ExpenseCategory.MANUTENCAO] ?: 0.0
    val operationalExpensesTotal: Double
        get() = (totalExpenses - maintenanceExpensesTotal).coerceAtLeast(0.0)
    val maintenanceRecordsTotal: Double
        get() = maintenanceRecords.sumOf { it.cost }
    val effectiveMaintenanceTotal: Double
        get() = maxOf(maintenanceExpensesTotal, maintenanceRecordsTotal)
    val effectiveTotalExpenses: Double
        get() = operationalExpensesTotal + effectiveMaintenanceTotal
    val extraIncomeTotal: Double
        get() = incomes.sumOf { it.amount }
    val totalRevenue: Double
        get() = totalFreightValue + extraIncomeTotal
    val netProfit: Double get() = totalRevenue - effectiveTotalExpenses
    val marginPercent: Double
        get() = if (totalRevenue > 0.0) (netProfit / totalRevenue) * 100.0 else 0.0
    val distanceKm: Long get() = trip.distanceKm
    val revenuePerKm: Double
        get() = if (distanceKm > 0L) totalRevenue / distanceKm else 0.0
    val costPerKm: Double
        get() = if (distanceKm > 0L) effectiveTotalExpenses / distanceKm else 0.0
    val profitPerKm: Double
        get() = if (distanceKm > 0L) netProfit / distanceKm else 0.0
    val avgKmPerLiter: Double
        get() = if (totalLiters > 0.0 && distanceKm > 0L) distanceKm / totalLiters else 0.0
    val fuelBreakdown: List<FuelTypeBreakdown>
        get() = computeFuelBreakdown(expenses)
}

fun computeFuelBreakdown(expenses: List<ExpenseEntity>): List<FuelTypeBreakdown> {
    val grouped = linkedMapOf<String, Pair<Double, Double>>() // key -> (liters, amount)
    val displayNames = linkedMapOf<String, String>()
    expenses.filter { it.category == ExpenseCategory.COMBUSTIVEL }.forEach { exp ->
        val entries = exp.fuelEntries
        if (entries.isNotEmpty()) {
            entries.forEach { entry ->
                val label = entry.fuelType.trim().ifBlank { "Diesel S10" }
                val key = label.lowercase()
                displayNames.putIfAbsent(key, label)
                val cur = grouped[key] ?: (0.0 to 0.0)
                grouped[key] = (cur.first + entry.liters) to (cur.second + entry.totalValue)
            }
        } else {
            val label = "Diesel S10"
            val key = label.lowercase()
            displayNames.putIfAbsent(key, label)
            val cur = grouped[key] ?: (0.0 to 0.0)
            grouped[key] = (cur.first + (exp.liters ?: 0.0)) to (cur.second + exp.amount)
        }
    }
    return grouped.entries.map { (key, pair) ->
        FuelTypeBreakdown(
            fuelType = displayNames[key] ?: key,
            liters = pair.first,
            amount = pair.second
        )
    }.sortedByDescending { it.amount }
}

data class CategoryBreakdown(
    val category: ExpenseCategory,
    val amount: Double,
    val fraction: Float
)

data class FuelTypeBreakdown(
    val fuelType: String,
    val liters: Double,
    val amount: Double
)

data class FinancialPeriodPoint(
    val label: String,
    val revenue: Double,
    val expenses: Double
) {
    val profit: Double get() = revenue - expenses
}

data class TruckPerformance(
    val truck: TruckEntity,
    val tripCount: Int,
    val totalKm: Long,
    val revenue: Double,
    val expenses: Double,
    val totalLiters: Double
) {
    val netProfit: Double get() = revenue - expenses
    val revenuePerKm: Double get() = if (totalKm > 0L) revenue / totalKm else 0.0
    val costPerKm: Double get() = if (totalKm > 0L) expenses / totalKm else 0.0
    val avgKmPerLiter: Double
        get() = if (totalLiters > 0.0 && totalKm > 0L) totalKm / totalLiters else 0.0
}

data class FinancialSummary(
    val revenue: Double,
    val expenses: Double,
    val totalKm: Long,
    val completedTripsCount: Int,
    val activeTripsCount: Int,
    val totalLiters: Double,
    val categoryBreakdown: List<CategoryBreakdown>,
    val fuelBreakdown: List<FuelTypeBreakdown> = emptyList()
) {
    val netProfit: Double get() = revenue - expenses
    val marginPercent: Double
        get() = if (revenue > 0.0) (netProfit / revenue) * 100.0 else 0.0
    val revenuePerKm: Double
        get() = if (totalKm > 0L) revenue / totalKm else 0.0
    val costPerKm: Double
        get() = if (totalKm > 0L) expenses / totalKm else 0.0
    val avgKmPerLiter: Double
        get() = if (totalLiters > 0.0 && totalKm > 0L) totalKm / totalLiters else 0.0
}

enum class ReportPeriodType(val label: String) {
    SEMANAL("Semanal"),
    MENSAL("Mensal"),
    ANUAL("Anual"),
    POR_VIAGEM("Viagem")
}

object DateHelpers {
    fun todayNoonMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun startOfMonth(offsetMonths: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.MONTH, offsetMonths)
        return cal.timeInMillis
    }

    fun endOfMonth(offsetMonths: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        cal.add(Calendar.MONTH, offsetMonths)
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        return cal.timeInMillis
    }

    fun startOfWeek(offsetWeeks: Int): Long {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val diff = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
        cal.add(Calendar.DAY_OF_MONTH, diff + (offsetWeeks * 7))
        return cal.timeInMillis
    }

    fun endOfWeek(offsetWeeks: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startOfWeek(offsetWeeks)
        cal.add(Calendar.DAY_OF_MONTH, 6)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun startOfYear(offsetYears: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_YEAR, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.YEAR, offsetYears)
        return cal.timeInMillis
    }

    fun endOfYear(offsetYears: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.MONTH, Calendar.DECEMBER)
        cal.set(Calendar.DAY_OF_MONTH, 31)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        cal.add(Calendar.YEAR, offsetYears)
        return cal.timeInMillis
    }
}
