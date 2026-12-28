package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AccountMode
import com.example.data.local.AppLanguage
import com.example.data.local.CustomExpenseCategoryEntity
import com.example.data.local.CustomMaintenanceCategoryEntity
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.FreightDirection
import com.example.data.local.IncomeEntity
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.OdometerLogEntity
import com.example.data.local.PlaceType
import com.example.data.local.ReminderEntity
import com.example.data.local.SavedCargoTypeEntity
import com.example.data.local.SavedClientEntity
import com.example.data.local.SavedFuelTypeEntity
import com.example.data.local.SavedPlaceEntity
import com.example.data.local.SavedReminderTypeEntity
import com.example.data.local.SavedRouteEntity
import com.example.data.local.TirePositionEntity
import com.example.data.local.TripEntity
import com.example.data.local.TripFreightEntity
import com.example.data.local.TripStatus
import com.example.data.local.TruckEntity
import com.example.data.local.WheelPositionEntity
import com.example.data.model.CategoryBreakdown
import com.example.data.model.DateHelpers
import com.example.data.model.FinancialPeriodPoint
import com.example.data.model.FinancialSummary
import com.example.data.model.FuelTypeBreakdown
import com.example.data.model.MaintenancePlanStatus
import com.example.data.model.MaintenanceUrgency
import com.example.data.model.OdometerCheckpoint
import com.example.data.model.OdometerValidator
import com.example.data.model.ReportPeriodType
import com.example.data.model.TripFinancialSummary
import com.example.data.model.TruckPerformance
import com.example.data.repository.FleetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class FleetUiState(
    val isLoading: Boolean = true,
    val selectedTruckId: Int? = null,
    val reportPeriodType: ReportPeriodType = ReportPeriodType.MENSAL,
    val weekOffset: Int = 0,
    val monthOffset: Int = 0,
    val yearOffset: Int = 0,
    val trucks: List<TruckEntity> = emptyList(),
    val filteredTrips: List<TripEntity> = emptyList(),
    val allTrips: List<TripEntity> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val filteredIncomes: List<IncomeEntity> = emptyList(),
    val customExpenseCategories: List<CustomExpenseCategoryEntity> = emptyList(),
    val customMaintenanceCategories: List<CustomMaintenanceCategoryEntity> = emptyList(),
    val savedPlaces: List<SavedPlaceEntity> = emptyList(),
    val savedFuelTypes: List<SavedFuelTypeEntity> = emptyList(),
    val savedRoutes: List<SavedRouteEntity> = emptyList(),
    val savedClients: List<SavedClientEntity> = emptyList(),
    val savedCargoTypes: List<SavedCargoTypeEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val savedReminderTypes: List<SavedReminderTypeEntity> = emptyList(),
    val reminderExpenseIds: Set<Int> = emptySet(),
    val reminderMaintenanceIds: Set<Int> = emptySet(),
    val reminderIncomeIds: Set<Int> = emptySet(),
    val tirePositions: List<TirePositionEntity> = emptyList(),
    val wheelPositions: List<WheelPositionEntity> = emptyList(),
    val maintenanceStatuses: List<MaintenancePlanStatus> = emptyList(),
    val maintenanceRecords: List<MaintenanceRecordEntity> = emptyList(),
    val odometerLogs: List<OdometerLogEntity> = emptyList(),
    val tripSummaries: List<TripFinancialSummary> = emptyList(),
    val completedTripSummaries: List<TripFinancialSummary> = emptyList(),
    val currentMonthSummary: FinancialSummary = FinancialSummary(0.0, 0.0, 0L, 0, 0, 0.0, emptyList()),
    val reportSummary: FinancialSummary = FinancialSummary(0.0, 0.0, 0L, 0, 0, 0.0, emptyList()),
    val reportSeries: List<FinancialPeriodPoint> = emptyList(),
    val monthlyTrendSeries: List<FinancialPeriodPoint> = emptyList(),
    val truckPerformances: List<TruckPerformance> = emptyList(),
    val reportPeriodLabel: String = "",
    val urgentMaintenanceCount: Int = 0,
    val reportCompletedTrips: List<TripFinancialSummary> = emptyList(),
    val odometerCheckpoints: List<OdometerCheckpoint> = emptyList(),
    val lastRecordedOdometerKm: Long? = null,
    val recentOrigins: List<String> = emptyList(),
    val recentDestinations: List<String> = emptyList(),
    val recentClients: List<String> = emptyList(),
    val recentCargoTypes: List<String> = emptyList(),
    val recentExpenseDescriptions: List<String> = emptyList(),
    val recentWorkshops: List<String> = emptyList(),
    val recentServiceTitles: List<String> = emptyList(),
    val recentReminderTitles: List<String> = emptyList()
)

private data class RawFleetData(
    val trucks: List<TruckEntity>,
    val trips: List<TripEntity>,
    val tripFreights: List<TripFreightEntity>,
    val expenses: List<ExpenseEntity>,
    val incomes: List<IncomeEntity>,
    val customCategories: List<CustomExpenseCategoryEntity>,
    val customMaintenanceCategories: List<CustomMaintenanceCategoryEntity>,
    val savedPlaces: List<SavedPlaceEntity>,
    val savedFuelTypes: List<SavedFuelTypeEntity>,
    val savedRoutes: List<SavedRouteEntity>,
    val savedClients: List<SavedClientEntity>,
    val savedCargoTypes: List<SavedCargoTypeEntity>,
    val plans: List<MaintenancePlanEntity>,
    val records: List<MaintenanceRecordEntity>,
    val odometerLogs: List<OdometerLogEntity>,
    val reminders: List<ReminderEntity>,
    val savedReminderTypes: List<SavedReminderTypeEntity>,
    val tirePositions: List<TirePositionEntity>,
    val wheelPositions: List<WheelPositionEntity>
)

private data class FilterState(
    val selectedTruckId: Int?,
    val reportPeriodType: ReportPeriodType,
    val weekOffset: Int,
    val monthOffset: Int,
    val yearOffset: Int,
    val language: AppLanguage,
    val accountMode: AccountMode,
    val assignedTruckPlate: String
)

class FleetViewModel(private val repository: FleetRepository) : ViewModel() {
    private val selectedTruckId = MutableStateFlow<Int?>(null)
    private val reportPeriodType = MutableStateFlow(ReportPeriodType.MENSAL)
    private val weekOffset = MutableStateFlow(0)
    private val monthOffset = MutableStateFlow(0)
    private val yearOffset = MutableStateFlow(0)
    private val appLanguage = MutableStateFlow(AppLanguage.PT)
    private val accountMode = MutableStateFlow(AccountMode.UNSET)
    private val assignedTruckPlate = MutableStateFlow("")

    fun setLanguage(language: AppLanguage) {
        appLanguage.value = language
    }

    fun setAccountContext(mode: AccountMode, assignedPlate: String) {
        accountMode.value = mode
        assignedTruckPlate.value = assignedPlate.trim().uppercase()
    }

    private val rawData = combine(
        repository.trucks,
        repository.trips,
        repository.tripFreights,
        repository.expenses,
        repository.customExpenseCategories,
        repository.maintenancePlans,
        repository.maintenanceRecords,
        repository.odometerLogs,
        repository.reminders,
        repository.customMaintenanceCategories,
        repository.savedPlaces,
        repository.savedFuelTypes,
        repository.savedRoutes,
        repository.savedClients,
        repository.savedCargoTypes,
        repository.tirePositions,
        repository.savedReminderTypes,
        repository.incomes,
        repository.wheelPositions
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        RawFleetData(
            trucks = arr[0] as List<TruckEntity>,
            trips = arr[1] as List<TripEntity>,
            tripFreights = arr[2] as List<TripFreightEntity>,
            expenses = arr[3] as List<ExpenseEntity>,
            customCategories = arr[4] as List<CustomExpenseCategoryEntity>,
            plans = arr[5] as List<MaintenancePlanEntity>,
            records = arr[6] as List<MaintenanceRecordEntity>,
            odometerLogs = arr[7] as List<OdometerLogEntity>,
            reminders = arr[8] as List<ReminderEntity>,
            customMaintenanceCategories = arr[9] as List<CustomMaintenanceCategoryEntity>,
            savedPlaces = arr[10] as List<SavedPlaceEntity>,
            savedFuelTypes = arr[11] as List<SavedFuelTypeEntity>,
            savedRoutes = arr[12] as List<SavedRouteEntity>,
            savedClients = arr[13] as List<SavedClientEntity>,
            savedCargoTypes = arr[14] as List<SavedCargoTypeEntity>,
            tirePositions = arr[15] as List<TirePositionEntity>,
            savedReminderTypes = arr[16] as List<SavedReminderTypeEntity>,
            incomes = arr[17] as List<IncomeEntity>,
            wheelPositions = arr[18] as List<WheelPositionEntity>
        )
    }

    private val accountContext = combine(accountMode, assignedTruckPlate) { m, p -> m to p }

    private val filterState = combine(
        combine(selectedTruckId, reportPeriodType, weekOffset) { t, p, w -> Triple(t, p, w) },
        combine(monthOffset, yearOffset, appLanguage) { m, y, l -> Triple(m, y, l) },
        accountContext
    ) { left, right, ctx ->
        FilterState(
            selectedTruckId = left.first,
            reportPeriodType = left.second,
            weekOffset = left.third,
            monthOffset = right.first,
            yearOffset = right.second,
            language = right.third,
            accountMode = ctx.first,
            assignedTruckPlate = ctx.second
        )
    }

    val uiState: StateFlow<FleetUiState> = combine(rawData, filterState) { data, filter ->
        computeUiState(data, filter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FleetUiState()
    )

    fun selectTruck(truckId: Int?) {
        selectedTruckId.value = truckId
    }

    fun selectReportPeriod(type: ReportPeriodType) {
        reportPeriodType.value = type
    }

    fun stepPeriod(delta: Int) {
        when (reportPeriodType.value) {
            ReportPeriodType.SEMANAL -> weekOffset.value += delta
            ReportPeriodType.MENSAL -> monthOffset.value += delta
            ReportPeriodType.ANUAL -> yearOffset.value += delta
            ReportPeriodType.POR_VIAGEM -> Unit
        }
    }

    fun resetPeriodToCurrent() {
        when (reportPeriodType.value) {
            ReportPeriodType.SEMANAL -> weekOffset.value = 0
            ReportPeriodType.MENSAL -> monthOffset.value = 0
            ReportPeriodType.ANUAL -> yearOffset.value = 0
            ReportPeriodType.POR_VIAGEM -> Unit
        }
    }

    fun saveTruck(
        truck: TruckEntity,
        addDefaultPlans: Boolean,
        onSaved: ((TruckEntity) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val savedId = repository.saveTruck(truck, addDefaultPlans)
            onSaved?.invoke(truck.copy(id = savedId))
        }
    }

    suspend fun saveTruckDirect(truck: TruckEntity, addDefaultPlans: Boolean): TruckEntity {
        val savedId = repository.saveTruck(truck, addDefaultPlans)
        return truck.copy(id = savedId)
    }

    suspend fun findTruckByDriverCredentials(login: String, accessHashHex: String): TruckEntity? {
        return repository.findTruckByDriverCredentials(login, accessHashHex)
    }

    suspend fun upsertSharedTruckAndSelect(truck: TruckEntity): TruckEntity {
        val saved = repository.upsertSharedTruck(truck)
        selectedTruckId.value = saved.id
        return saved
    }

    fun deleteTruck(truck: TruckEntity) {
        viewModelScope.launch {
            if (selectedTruckId.value == truck.id) {
                selectedTruckId.value = null
            }
            repository.deleteTruck(truck)
        }
    }

    fun updateOdometer(truckId: Int, newKm: Long, source: String = "Leitura Manual") {
        viewModelScope.launch {
            repository.updateTruckOdometer(truckId, newKm, source)
        }
    }

    fun saveTrip(trip: TripEntity) {
        viewModelScope.launch {
            repository.saveTrip(trip)
        }
    }

    fun completeTrip(trip: TripEntity, endOdometerKm: Long, endDateMillis: Long) {
        viewModelScope.launch {
            repository.completeTrip(trip, endOdometerKm, endDateMillis)
        }
    }

    fun deleteTrip(trip: TripEntity) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
        }
    }

    fun updateTripPayment(
        trip: TripEntity,
        advanceAmount: Double,
        advanceReceived: Boolean,
        balanceReceived: Boolean,
        balanceDueDateMillis: Long?,
        balanceReminderNote: String
    ) {
        viewModelScope.launch {
            repository.updateTripPayment(
                trip = trip,
                advanceAmount = advanceAmount,
                advanceReceived = advanceReceived,
                balanceReceived = balanceReceived,
                balanceDueDateMillis = balanceDueDateMillis,
                balanceReminderNote = balanceReminderNote
            )
        }
    }

    fun toggleAdvanceReceived(trip: TripEntity) {
        viewModelScope.launch {
            repository.updateTripPayment(
                trip = trip,
                advanceAmount = trip.advanceAmount,
                advanceReceived = !trip.advanceReceived,
                balanceReceived = trip.balanceReceived,
                balanceDueDateMillis = trip.balanceDueDateMillis,
                balanceReminderNote = trip.balanceReminderNote
            )
        }
    }

    fun toggleBalanceReceived(trip: TripEntity) {
        viewModelScope.launch {
            repository.updateTripPayment(
                trip = trip,
                advanceAmount = trip.advanceAmount,
                advanceReceived = trip.advanceReceived,
                balanceReceived = !trip.balanceReceived,
                balanceDueDateMillis = trip.balanceDueDateMillis,
                balanceReminderNote = trip.balanceReminderNote
            )
        }
    }

    fun toggleTripDirection(trip: TripEntity) {
        val next = if (trip.direction == FreightDirection.IDA) FreightDirection.VOLTA else FreightDirection.IDA
        viewModelScope.launch {
            repository.updateTripDirection(trip, next)
        }
    }

    fun saveTripFreight(freight: TripFreightEntity) {
        viewModelScope.launch {
            repository.saveTripFreight(freight)
        }
    }

    fun deleteTripFreight(freight: TripFreightEntity) {
        viewModelScope.launch {
            repository.deleteTripFreight(freight)
        }
    }

    fun updateTripFreightPayment(
        freight: TripFreightEntity,
        advanceAmount: Double,
        advanceReceived: Boolean,
        balanceReceived: Boolean,
        balanceDueDateMillis: Long?,
        balanceReminderNote: String
    ) {
        viewModelScope.launch {
            repository.updateTripFreightPayment(
                freight = freight,
                advanceAmount = advanceAmount,
                advanceReceived = advanceReceived,
                balanceReceived = balanceReceived,
                balanceDueDateMillis = balanceDueDateMillis,
                balanceReminderNote = balanceReminderNote
            )
        }
    }

    fun toggleFreightAdvanceReceived(freight: TripFreightEntity) {
        viewModelScope.launch {
            repository.updateTripFreightPayment(
                freight = freight,
                advanceAmount = freight.advanceAmount,
                advanceReceived = !freight.advanceReceived,
                balanceReceived = freight.balanceReceived,
                balanceDueDateMillis = freight.balanceDueDateMillis,
                balanceReminderNote = freight.balanceReminderNote
            )
        }
    }

    fun toggleFreightBalanceReceived(freight: TripFreightEntity) {
        viewModelScope.launch {
            repository.updateTripFreightPayment(
                freight = freight,
                advanceAmount = freight.advanceAmount,
                advanceReceived = freight.advanceReceived,
                balanceReceived = !freight.balanceReceived,
                balanceDueDateMillis = freight.balanceDueDateMillis,
                balanceReminderNote = freight.balanceReminderNote
            )
        }
    }

    fun toggleFreightDirection(freight: TripFreightEntity) {
        val next = if (freight.direction == FreightDirection.IDA) FreightDirection.VOLTA else FreightDirection.IDA
        viewModelScope.launch {
            repository.updateTripFreightDirection(freight, next)
        }
    }

    fun saveExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.saveExpense(expense)
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun saveCustomExpenseCategory(name: String) {
        viewModelScope.launch {
            repository.saveCustomExpenseCategory(name)
        }
    }

    fun updateCustomExpenseCategory(category: CustomExpenseCategoryEntity, newName: String) {
        viewModelScope.launch {
            repository.updateCustomExpenseCategory(category, newName)
        }
    }

    fun deleteCustomExpenseCategory(category: CustomExpenseCategoryEntity) {
        viewModelScope.launch {
            repository.deleteCustomExpenseCategory(category)
        }
    }

    fun saveCustomMaintenanceCategory(name: String) {
        viewModelScope.launch {
            repository.saveCustomMaintenanceCategory(name)
        }
    }

    fun updateCustomMaintenanceCategory(category: CustomMaintenanceCategoryEntity, newName: String) {
        viewModelScope.launch {
            repository.updateCustomMaintenanceCategory(category, newName)
        }
    }

    fun deleteCustomMaintenanceCategory(category: CustomMaintenanceCategoryEntity) {
        viewModelScope.launch {
            repository.deleteCustomMaintenanceCategory(category)
        }
    }

    fun saveSavedPlace(place: SavedPlaceEntity) {
        viewModelScope.launch {
            repository.saveSavedPlace(place)
        }
    }

    fun deleteSavedPlace(place: SavedPlaceEntity) {
        viewModelScope.launch {
            repository.deleteSavedPlace(place)
        }
    }

    fun saveSavedFuelType(name: String) {
        viewModelScope.launch { repository.saveSavedFuelType(name) }
    }

    fun updateSavedFuelType(item: SavedFuelTypeEntity, newName: String) {
        viewModelScope.launch { repository.updateSavedFuelType(item, newName) }
    }

    fun deleteSavedFuelType(item: SavedFuelTypeEntity) {
        viewModelScope.launch { repository.deleteSavedFuelType(item) }
    }

    fun saveSavedRoute(name: String) {
        viewModelScope.launch { repository.saveSavedRoute(name) }
    }

    fun updateSavedRoute(item: SavedRouteEntity, newName: String) {
        viewModelScope.launch { repository.updateSavedRoute(item, newName) }
    }

    fun deleteSavedRoute(item: SavedRouteEntity) {
        viewModelScope.launch { repository.deleteSavedRoute(item) }
    }

    fun saveSavedClient(name: String) {
        viewModelScope.launch { repository.saveSavedClient(name) }
    }

    fun updateSavedClient(item: SavedClientEntity, newName: String) {
        viewModelScope.launch { repository.updateSavedClient(item, newName) }
    }

    fun deleteSavedClient(item: SavedClientEntity) {
        viewModelScope.launch { repository.deleteSavedClient(item) }
    }

    fun saveSavedCargoType(name: String) {
        viewModelScope.launch { repository.saveSavedCargoType(name) }
    }

    fun updateSavedCargoType(item: SavedCargoTypeEntity, newName: String) {
        viewModelScope.launch { repository.updateSavedCargoType(item, newName) }
    }

    fun deleteSavedCargoType(item: SavedCargoTypeEntity) {
        viewModelScope.launch { repository.deleteSavedCargoType(item) }
    }

    fun saveMaintenancePlan(plan: MaintenancePlanEntity) {
        viewModelScope.launch {
            repository.saveMaintenancePlan(plan)
        }
    }

    fun deleteMaintenancePlan(plan: MaintenancePlanEntity) {
        viewModelScope.launch {
            repository.deleteMaintenancePlan(plan)
        }
    }

    fun registerMaintenanceService(
        record: MaintenanceRecordEntity,
        planToReset: MaintenancePlanEntity? = null,
        logAsExpense: Boolean = false
    ) {
        viewModelScope.launch {
            repository.registerMaintenanceService(record, planToReset, logAsExpense)
        }
    }

    fun updateMaintenanceRecord(record: MaintenanceRecordEntity) {
        viewModelScope.launch {
            repository.updateMaintenanceRecord(record)
        }
    }

    fun deleteMaintenanceRecord(record: MaintenanceRecordEntity) {
        viewModelScope.launch {
            repository.deleteMaintenanceRecord(record)
        }
    }

    fun saveReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.saveReminder(reminder)
        }
    }

    fun toggleReminderCompleted(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.toggleReminderCompleted(reminder)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun revertExpenseToReminder(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.revertExpenseToReminder(expense)
        }
    }

    fun revertMaintenanceToReminder(record: MaintenanceRecordEntity) {
        viewModelScope.launch {
            repository.revertMaintenanceToReminder(record)
        }
    }

    fun revertIncomeToReminder(income: IncomeEntity) {
        viewModelScope.launch {
            repository.revertIncomeToReminder(income)
        }
    }

    fun saveIncome(income: IncomeEntity) {
        viewModelScope.launch {
            repository.saveIncome(income)
        }
    }

    fun deleteIncome(income: IncomeEntity) {
        viewModelScope.launch {
            repository.deleteIncome(income)
        }
    }

    fun saveSavedReminderType(name: String) {
        viewModelScope.launch {
            repository.saveSavedReminderType(name)
        }
    }

    fun updateSavedReminderType(item: SavedReminderTypeEntity, newName: String) {
        viewModelScope.launch {
            repository.updateSavedReminderType(item, newName)
        }
    }

    fun deleteSavedReminderType(item: SavedReminderTypeEntity) {
        viewModelScope.launch {
            repository.deleteSavedReminderType(item)
        }
    }

    fun updateTruckAxleCount(truckId: Int, axleCount: Int) {
        viewModelScope.launch {
            repository.updateTruckAxleCount(truckId, axleCount)
        }
    }

    fun saveTirePosition(position: TirePositionEntity) {
        viewModelScope.launch {
            repository.saveTirePosition(position)
        }
    }

    fun deleteTirePosition(truckId: Int, axleIndex: Int, slotCode: String) {
        viewModelScope.launch {
            repository.deleteTirePosition(truckId, axleIndex, slotCode)
        }
    }

    fun saveWheelPosition(position: WheelPositionEntity) {
        viewModelScope.launch {
            repository.saveWheelPosition(position)
        }
    }

    fun deleteWheelPosition(truckId: Int, axleIndex: Int, slotCode: String) {
        viewModelScope.launch {
            repository.deleteWheelPosition(truckId, axleIndex, slotCode)
        }
    }

    fun swapTirePositions(
        truckId: Int,
        firstAxle: Int,
        firstSlot: String,
        secondAxle: Int,
        secondSlot: String
    ) {
        viewModelScope.launch {
            repository.swapTirePositions(truckId, firstAxle, firstSlot, secondAxle, secondSlot)
        }
    }

    suspend fun captureTireWheelSnapshot(
        truckId: Int
    ): Triple<List<TirePositionEntity>, List<WheelPositionEntity>, List<ReminderEntity>> {
        return Triple(
            repository.getTirePositionsSnapshot(truckId),
            repository.getWheelPositionsSnapshot(truckId),
            repository.getRemindersSnapshot(truckId)
        )
    }

    fun restoreTireWheelSnapshot(
        truckId: Int,
        tires: List<TirePositionEntity>,
        wheels: List<WheelPositionEntity>,
        reminders: List<ReminderEntity>? = null
    ) {
        viewModelScope.launch {
            repository.restoreTireAndWheelSnapshot(truckId, tires, wheels, reminders)
        }
    }

    fun buildShareableTripText(
        summary: TripFinancialSummary,
        language: AppLanguage = appLanguage.value
    ): String {
        val locale = com.example.ui.i18n.AppLocale.javaLocale(language)
        val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        val num = NumberFormat.getIntegerInstance(locale)
        val dateFmt = SimpleDateFormat("dd/MM/yyyy", locale)
        val t = { pt: String, en: String, es: String -> com.example.ui.i18n.AppLocale.tr(language, pt, en, es) }
        val trip = summary.trip
        return buildString {
            appendLine(t("Resumo da Viagem — Acerto de Viagem", "Trip Summary — Acerto de Viagem", "Resumen del Viaje — Acerto de Viagem"))
            appendLine("────────────────────────────")
            appendLine("${trip.origin} → ${trip.destination}")
            appendLine("${t("Veículo", "Vehicle", "Vehículo")}: ${summary.truckName} (${summary.truckPlate})")
            appendLine("${t("Saída", "Departure", "Salida")}: ${dateFmt.format(Date(trip.startDateMillis))} • ${num.format(trip.odometerStartKm)} km")
            if (trip.endDateMillis != null && trip.odometerEndKm != null) {
                appendLine("${t("Chegada", "Arrival", "Llegada")}: ${dateFmt.format(Date(trip.endDateMillis))} • ${num.format(trip.odometerEndKm)} km")
            }
            if (summary.distanceKm > 0L) {
                appendLine("${t("Distância", "Distance", "Distancia")}: ${num.format(summary.distanceKm)} km")
            }
            if (summary.avgKmPerLiter > 0.0) {
                appendLine("${t("Média km/L", "Avg km/L", "Promedio km/L")}: ${"%.2f".format(locale, summary.avgKmPerLiter)} km/L")
            }
            appendLine()
            appendLine("${t("Fretes", "Freights", "Fletes")} (${summary.totalFreightsCount}): ${currency.format(summary.totalFreightValue)}")
            val postedCommission = summary.expenses
                .filter { it.category == ExpenseCategory.COMISSAO }
                .sumOf { it.amount }
            val extraFreightsCommission = summary.extraFreights.sumOf {
                if (it.commissionPercent > 0.0) it.freightValue * (it.commissionPercent / 100.0) else 0.0
            }
            val mainTripCommission = if (trip.commissionPercent > 0.0) {
                trip.freightValue * (trip.commissionPercent / 100.0)
            } else 0.0
            val estimatedCommission = mainTripCommission + extraFreightsCommission
            val commissionToShow = if (postedCommission > 0.0) postedCommission else estimatedCommission
            val isEstimated = postedCommission <= 0.0 && estimatedCommission > 0.0
            val commissionLabel = if (isEstimated) {
                t("Comissão (prevista)", "Commission (est.)", "Comisión (prev.)")
            } else {
                t("Comissão", "Commission", "Comisión")
            }
            appendLine("$commissionLabel: ${currency.format(commissionToShow)}")
            appendLine("${t("Despesas", "Expenses", "Gastos")}: ${currency.format(summary.operationalExpensesTotal)}")
            appendLine("${t("Manutenções", "Maintenance", "Mantenimientos")}: ${currency.format(summary.effectiveMaintenanceTotal)}")
            appendLine("${t("Lucro Líquido", "Net Profit", "Ganancia Neta")}: ${currency.format(summary.netProfit)}")
            appendLine("${t("Margem", "Margin", "Margen")}: ${"%.1f".format(locale, summary.marginPercent)}%")
            if (summary.distanceKm > 0L) {
                appendLine("${t("Receita/km", "Revenue/km", "Ingresos/km")}: ${currency.format(summary.revenuePerKm)} | ${t("Custo/km", "Cost/km", "Costo/km")}: ${currency.format(summary.costPerKm)}")
            }
            appendLine("────────────────────────────")
            appendLine(t("Gerado no app Acerto de Viagem", "Generated in Acerto de Viagem app", "Generado en la app Acerto de Viagem"))
        }
    }

    fun buildShareableReportText(language: AppLanguage = appLanguage.value): String {
        val state = uiState.value
        val locale = com.example.ui.i18n.AppLocale.javaLocale(language)
        val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        val num = NumberFormat.getIntegerInstance(locale)
        val dateFmt = SimpleDateFormat("dd/MM/yyyy", locale)
        val t = { pt: String, en: String, es: String -> com.example.ui.i18n.AppLocale.tr(language, pt, en, es) }

        val truckLabel = if (state.selectedTruckId == null) {
            t(
                "Toda a Frota (${state.trucks.size} veículos)",
                "All Fleet (${state.trucks.size} vehicles)",
                "Toda la Flota (${state.trucks.size} vehículos)"
            )
        } else {
            state.trucks.firstOrNull { it.id == state.selectedTruckId }?.let {
                "${it.name} (${it.plate})"
            } ?: t("Veículo selecionado", "Selected vehicle", "Vehículo seleccionado")
        }

        return buildString {
            appendLine(t("📊 RELATÓRIO FINANCEIRO — ACERTO DE VIAGEM", "📊 FINANCIAL REPORT — TRIP SETTLEMENT", "📊 INFORME FINANCIERO — LIQUIDACIÓN DE VIAJE"))
            appendLine("${t("Frota", "Fleet", "Flota")}: $truckLabel")
            appendLine("${t("Tipo", "Type", "Tipo")}: ${com.example.ui.i18n.AppLocale.reportPeriodLabel(state.reportPeriodType, language)} (${state.reportPeriodLabel})")
            appendLine("────────────────────────────")
            when (state.reportPeriodType) {
                ReportPeriodType.POR_VIAGEM -> {
                    val openTrips = state.reportCompletedTrips
                    if (openTrips.isEmpty()) {
                        appendLine(t("Nenhuma viagem em aberto no momento.", "No open trips at the moment.", "Ningún viaje abierto por ahora."))
                    } else {
                        val s = state.reportSummary
                        appendLine("${t("Viagens em Aberto", "Open Trips", "Viajes Abiertos")}: ${openTrips.size}")
                        appendLine("${t("Receita Total", "Total Revenue", "Ingresos Totales")}: ${currency.format(s.revenue)}")
                        appendLine("${t("Despesas Totais", "Total Expenses", "Gastos Totales")}: ${currency.format(s.expenses)}")
                        appendLine("${t("Lucro Líquido", "Net Profit", "Ganancia Neta")}: ${currency.format(s.netProfit)}")
                        appendLine("${t("Km Rodados", "Km Driven", "Km Recorridos")}: ${num.format(s.totalKm)} km")
                        appendLine()
                        openTrips.forEach { ts ->
                            val dateStr = dateFmt.format(Date(ts.trip.startDateMillis))
                            appendLine("• ${ts.trip.origin} → ${ts.trip.destination} (${t("Saída", "Departure", "Salida")}: $dateStr)")
                            appendLine("  ${t("Veículo", "Vehicle", "Vehículo")}: ${ts.truckName} (${ts.truckPlate}) • ${ts.totalFreightsCount} (${ts.idaFreightsCount} / ${ts.voltaFreightsCount})")
                            appendLine("  ${t("Fretes", "Freights", "Fletes")}: ${currency.format(ts.totalFreightValue)} | ${t("Desp", "Exp", "Gastos")}: ${currency.format(ts.operationalExpensesTotal)} | ${t("Manut", "Maint", "Mant")}: ${currency.format(ts.effectiveMaintenanceTotal)} | ${t("Lucro", "Profit", "Ganancia")}: ${currency.format(ts.netProfit)}")
                            appendLine("  ${t("Margem", "Margin", "Margen")}: ${"%.1f".format(locale, ts.marginPercent)}%")
                            appendLine()
                        }
                    }
                }
                else -> {
                    val s = state.reportSummary
                    appendLine("${t("Receita Bruta", "Gross Revenue", "Ingresos Brutos")}: ${currency.format(s.revenue)}")
                    appendLine("${t("Despesas Totais", "Total Expenses", "Gastos Totales")}: ${currency.format(s.expenses)}")
                    appendLine("${t("Lucro Líquido", "Net Profit", "Ganancia Neta")}: ${currency.format(s.netProfit)}")
                    appendLine("${t("Margem", "Margin", "Margen")}: ${"%.1f".format(locale, s.marginPercent)}%")
                    appendLine("${t("Viagens no Período", "Trips in Period", "Viajes del Período")}: ${s.completedTripsCount}")
                    appendLine("${t("Km Rodados", "Km Driven", "Km Recorridos")}: ${num.format(s.totalKm)} km")
                    if (s.totalKm > 0L) {
                        appendLine("${t("Receita/km", "Revenue/km", "Ingresos/km")}: ${currency.format(s.revenuePerKm)} | ${t("Custo/km", "Cost/km", "Costo/km")}: ${currency.format(s.costPerKm)}")
                    }
                    if (s.avgKmPerLiter > 0.0) {
                        appendLine("${t("Consumo Médio", "Avg Consumption", "Consumo Promedio")}: ${"%.2f".format(locale, s.avgKmPerLiter)} km/L")
                    }
                    if (s.categoryBreakdown.isNotEmpty()) {
                        appendLine()
                        appendLine(t("Despesas por Categoria:", "Expenses by Category:", "Gastos por Categoría:"))
                        s.categoryBreakdown.forEach { cat ->
                            appendLine("• ${com.example.ui.i18n.AppLocale.expenseCategoryLabel(cat.category, language)}: ${currency.format(cat.amount)} (${"%.0f".format(locale, cat.fraction * 100)}%)")
                        }
                    }
                }
            }
            appendLine("────────────────────────────")
            appendLine(t("Gerado no app Acerto de Viagem", "Generated in Acerto de Viagem app", "Generado en la app Acerto de Viagem"))
        }
    }

    private fun computeUiState(raw: RawFleetData, filter: FilterState): FleetUiState {
        val brLocale = com.example.ui.i18n.AppLocale.javaLocale(filter.language)
        val isDriverRestricted = filter.accountMode == AccountMode.DRIVER
        val visibleTrucks = if (isDriverRestricted) {
            val plate = filter.assignedTruckPlate.trim()
            if (plate.isNotBlank()) {
                raw.trucks.filter { it.plate.equals(plate, ignoreCase = true) }
            } else {
                emptyList()
            }
        } else {
            raw.trucks
        }
        val visibleTruckIds = visibleTrucks.map { it.id }.toSet()
        val scopedTrucksMap = visibleTrucks.associateBy { it.id }

        val validTruckId = if (isDriverRestricted) {
            visibleTrucks.firstOrNull()?.id
        } else {
            filter.selectedTruckId?.takeIf { scopedTrucksMap.containsKey(it) }
        }

        val scopedTrips = if (isDriverRestricted) raw.trips.filter { it.truckId in visibleTruckIds } else raw.trips
        val scopedExpenses = if (isDriverRestricted) raw.expenses.filter { it.truckId in visibleTruckIds } else raw.expenses
        val scopedIncomes = if (isDriverRestricted) raw.incomes.filter { it.truckId in visibleTruckIds } else raw.incomes
        val scopedPlans = if (isDriverRestricted) raw.plans.filter { it.truckId in visibleTruckIds } else raw.plans
        val scopedRecords = if (isDriverRestricted) raw.records.filter { it.truckId in visibleTruckIds } else raw.records
        val scopedLogs = if (isDriverRestricted) raw.odometerLogs.filter { it.truckId in visibleTruckIds } else raw.odometerLogs
        val scopedReminders = if (isDriverRestricted) raw.reminders.filter { it.truckId in visibleTruckIds } else raw.reminders
        val scopedTires = if (isDriverRestricted) raw.tirePositions.filter { it.truckId in visibleTruckIds } else raw.tirePositions
        val scopedWheels = if (isDriverRestricted) raw.wheelPositions.filter { it.truckId in visibleTruckIds } else raw.wheelPositions
        val truckMap = scopedTrucksMap

        val filteredTrips = if (validTruckId == null) scopedTrips else scopedTrips.filter { it.truckId == validTruckId }
        val filteredExpenses = if (validTruckId == null) scopedExpenses else scopedExpenses.filter { it.truckId == validTruckId }
        val filteredIncomes = if (validTruckId == null) scopedIncomes else scopedIncomes.filter { it.truckId == validTruckId }
        val filteredPlans = if (validTruckId == null) scopedPlans else scopedPlans.filter { it.truckId == validTruckId }
        val filteredRecords = if (validTruckId == null) scopedRecords else scopedRecords.filter { it.truckId == validTruckId }
        val filteredLogs = if (validTruckId == null) scopedLogs else scopedLogs.filter { it.truckId == validTruckId }

        val freightsByTrip = raw.tripFreights.groupBy { it.tripId }
        val expensesByTrip = filteredExpenses.filter { it.tripId != null }.groupBy { it.tripId!! }
        val maintenanceByTrip = filteredRecords.filter { it.tripId != null }.groupBy { it.tripId!! }
        val incomesByTrip = filteredIncomes.filter { it.tripId != null }.groupBy { it.tripId!! }

        val tripSummaries = filteredTrips.map { trip ->
            val truck = truckMap[trip.truckId]
            val extraFreights = freightsByTrip[trip.id].orEmpty()
            val linkedExpenses = expensesByTrip[trip.id].orEmpty()
            val linkedMaintenance = maintenanceByTrip[trip.id].orEmpty()
            val linkedIncomes = incomesByTrip[trip.id].orEmpty()
            TripFinancialSummary(
                trip = trip,
                truckName = truck?.name ?: "Caminhão",
                truckPlate = truck?.plate ?: "",
                extraFreights = extraFreights,
                expenses = linkedExpenses,
                maintenanceRecords = linkedMaintenance,
                incomes = linkedIncomes,
                totalExpenses = linkedExpenses.sumOf { it.amount },
                expensesByCategory = linkedExpenses.groupBy { it.category }
                    .mapValues { (_, list) -> list.sumOf { it.amount } },
                totalLiters = linkedExpenses.filter { it.category == ExpenseCategory.COMBUSTIVEL }
                    .sumOf { it.liters ?: 0.0 }
            )
        }

        val completedTripSummaries = tripSummaries
            .filter { it.trip.status == TripStatus.CONCLUIDA }
            .sortedByDescending { it.trip.endDateMillis ?: it.trip.startDateMillis }

        // Maintenance statuses ordered by urgency
        val todayStartMs = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val maintenanceStatuses = filteredPlans.mapNotNull { plan ->
            val truck = truckMap[plan.truckId] ?: return@mapNotNull null
            val remaining = plan.nextDueKm - truck.currentOdometerKm
            val elapsed = (truck.currentOdometerKm - plan.lastDoneKm).coerceAtLeast(0L)
            val progress = if (plan.intervalKm > 0L) {
                (elapsed.toFloat() / plan.intervalKm.toFloat()).coerceIn(0f, 1.2f)
            } else 0f
            val remainingDays = plan.dueDateMillis?.let { due ->
                val dueCal = Calendar.getInstance().apply {
                    timeInMillis = due
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                ((dueCal - todayStartMs) / 86_400_000L)
            }
            val urgency = when {
                remaining <= 0L || (remainingDays != null && remainingDays <= 0L) -> MaintenanceUrgency.VENCIDA
                remaining <= 2_500L || progress >= 0.85f || (remainingDays != null && remainingDays <= 7L) -> MaintenanceUrgency.ATENCAO
                else -> MaintenanceUrgency.OK
            }
            MaintenancePlanStatus(
                plan = plan,
                truckName = truck.name,
                truckPlate = truck.plate,
                currentOdometerKm = truck.currentOdometerKm,
                remainingKm = remaining,
                progressFraction = progress.coerceIn(0f, 1f),
                urgency = urgency,
                remainingDays = remainingDays
            )
        }.sortedWith(compareBy({ it.urgency.ordinal * -1 }, { it.remainingKm }))

        val urgentCount = maintenanceStatuses.count { it.urgency != MaintenanceUrgency.OK }

        // Helper so periodic charts & summaries always include unlinked maintenance records without double-counting
        fun effectiveExpensesForWindow(s: Long, e: Long): Double {
            val exps = filteredExpenses.filter { it.dateMillis in s..e }
            val expMaint = exps.filter { it.category == ExpenseCategory.MANUTENCAO }.sumOf { it.amount }
            val recMaint = filteredRecords.filter { it.dateMillis in s..e }.sumOf { it.cost }
            return exps.sumOf { it.amount } + (recMaint - expMaint).coerceAtLeast(0.0)
        }

        // Current month summary (for Dashboard)
        val curMonthStart = DateHelpers.startOfMonth(0)
        val curMonthEnd = DateHelpers.endOfMonth(0)
        val currentMonthSummary = computeSummaryForWindow(
            trips = filteredTrips,
            freightsByTrip = freightsByTrip,
            expenses = filteredExpenses,
            maintenanceRecords = filteredRecords,
            incomes = filteredIncomes,
            startMillis = curMonthStart,
            endMillis = curMonthEnd
        )

        // Trailing 6 months chart (for Dashboard + Monthly report)
        val monthShortFmt = SimpleDateFormat("MMM", brLocale)
        val monthlyTrendSeries = (-5..0).map { offset ->
            val s = DateHelpers.startOfMonth(offset)
            val e = DateHelpers.endOfMonth(offset)
            val label = monthShortFmt.format(Date(s)).replace(".", "")
                .replaceFirstChar { it.uppercaseChar() }
            val rev = filteredTrips.filter {
                it.status != TripStatus.CANCELADA && tripEffectiveDate(it) in s..e
            }.sumOf { tripRevenue(it, freightsByTrip) } +
                filteredIncomes.filter { it.dateMillis in s..e }.sumOf { it.amount }
            val exp = effectiveExpensesForWindow(s, e)
            FinancialPeriodPoint(label = label, revenue = rev, expenses = exp)
        }

        // Report window calculation
        val dayMonthFmt = SimpleDateFormat("dd MMM", brLocale)
        val fullMonthFmt = SimpleDateFormat("MMMM yyyy", brLocale)

        val (reportSummary, reportSeries, reportLabel, reportCompletedTrips) = when (filter.reportPeriodType) {
            ReportPeriodType.SEMANAL -> {
                val wStart = DateHelpers.startOfWeek(filter.weekOffset)
                val wEnd = DateHelpers.endOfWeek(filter.weekOffset)
                val label = "${dayMonthFmt.format(Date(wStart))} – ${dayMonthFmt.format(Date(wEnd))}"
                val summary = computeSummaryForWindow(filteredTrips, freightsByTrip, filteredExpenses, filteredRecords, filteredIncomes, wStart, wEnd)
                val dayLabels = when (filter.language) {
                    AppLanguage.EN -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    AppLanguage.ES -> listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
                    AppLanguage.PT -> listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
                }
                val series = (0..6).map { dayIdx ->
                    val dCal = Calendar.getInstance().apply {
                        timeInMillis = wStart
                        add(Calendar.DAY_OF_MONTH, dayIdx)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val ds = dCal.timeInMillis
                    val de = ds + 86_399_999L
                    val rev = filteredTrips.filter {
                        it.status != TripStatus.CANCELADA && tripEffectiveDate(it) in ds..de
                    }.sumOf { tripRevenue(it, freightsByTrip) } +
                        filteredIncomes.filter { it.dateMillis in ds..de }.sumOf { it.amount }
                    val exp = effectiveExpensesForWindow(ds, de)
                    FinancialPeriodPoint(dayLabels[dayIdx], rev, exp)
                }
                val tripsInWindow = tripSummaries.filter {
                    it.trip.status != TripStatus.CANCELADA && tripEffectiveDate(it.trip) in wStart..wEnd
                }
                Quadruple(summary, series, label, tripsInWindow)
            }
            ReportPeriodType.MENSAL -> {
                val mStart = DateHelpers.startOfMonth(filter.monthOffset)
                val mEnd = DateHelpers.endOfMonth(filter.monthOffset)
                val label = fullMonthFmt.format(Date(mStart)).replaceFirstChar { it.uppercaseChar() }
                val summary = computeSummaryForWindow(filteredTrips, freightsByTrip, filteredExpenses, filteredRecords, filteredIncomes, mStart, mEnd)
                val cal = Calendar.getInstance().apply { timeInMillis = mStart }
                val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val ranges = listOf(1..7, 8..14, 15..21, 22..maxDays)
                val weekPrefix = if (filter.language == AppLanguage.EN) "W" else "S"
                val series = ranges.mapIndexed { idx, dayRange ->
                    val bs = Calendar.getInstance().apply {
                        timeInMillis = mStart
                        set(Calendar.DAY_OF_MONTH, dayRange.first)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    val be = Calendar.getInstance().apply {
                        timeInMillis = mStart
                        set(Calendar.DAY_OF_MONTH, dayRange.last)
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    }.timeInMillis
                    val rev = filteredTrips.filter {
                        it.status != TripStatus.CANCELADA && tripEffectiveDate(it) in bs..be
                    }.sumOf { tripRevenue(it, freightsByTrip) } +
                        filteredIncomes.filter { it.dateMillis in bs..be }.sumOf { it.amount }
                    val exp = effectiveExpensesForWindow(bs, be)
                    FinancialPeriodPoint("$weekPrefix${idx + 1}", rev, exp)
                }
                val tripsInWindow = tripSummaries.filter {
                    it.trip.status != TripStatus.CANCELADA && tripEffectiveDate(it.trip) in mStart..mEnd
                }
                Quadruple(summary, series, label, tripsInWindow)
            }
            ReportPeriodType.ANUAL -> {
                val yStart = DateHelpers.startOfYear(filter.yearOffset)
                val yEnd = DateHelpers.endOfYear(filter.yearOffset)
                val yearCal = Calendar.getInstance().apply { timeInMillis = yStart }
                val label = yearCal.get(Calendar.YEAR).toString()
                val summary = computeSummaryForWindow(filteredTrips, freightsByTrip, filteredExpenses, filteredRecords, filteredIncomes, yStart, yEnd)
                val monthLabels = when (filter.language) {
                    AppLanguage.EN -> listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                    AppLanguage.ES -> listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
                    AppLanguage.PT -> listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")
                }
                val series = (0..11).map { monthIdx ->
                    val ms = Calendar.getInstance().apply {
                        timeInMillis = yStart
                        set(Calendar.MONTH, monthIdx)
                        set(Calendar.DAY_OF_MONTH, 1)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val startMs = ms.timeInMillis
                    ms.set(Calendar.DAY_OF_MONTH, ms.getActualMaximum(Calendar.DAY_OF_MONTH))
                    ms.set(Calendar.HOUR_OF_DAY, 23)
                    ms.set(Calendar.MINUTE, 59)
                    ms.set(Calendar.SECOND, 59)
                    ms.set(Calendar.MILLISECOND, 999)
                    val endMs = ms.timeInMillis
                    val rev = filteredTrips.filter {
                        it.status != TripStatus.CANCELADA && tripEffectiveDate(it) in startMs..endMs
                    }.sumOf { tripRevenue(it, freightsByTrip) } +
                        filteredIncomes.filter { it.dateMillis in startMs..endMs }.sumOf { it.amount }
                    val exp = effectiveExpensesForWindow(startMs, endMs)
                    FinancialPeriodPoint(monthLabels[monthIdx], rev, exp)
                }
                val tripsInWindow = tripSummaries.filter {
                    it.trip.status != TripStatus.CANCELADA && tripEffectiveDate(it.trip) in yStart..yEnd
                }
                Quadruple(summary, series, label, tripsInWindow)
            }
            ReportPeriodType.POR_VIAGEM -> {
                val openTripSummaries = tripSummaries.filter { it.trip.status == TripStatus.EM_ANDAMENTO }
                val totalRev = openTripSummaries.sumOf { it.totalRevenue }
                val totalExp = openTripSummaries.sumOf { it.effectiveTotalExpenses }
                val totalKm = openTripSummaries.sumOf { it.distanceKm }
                val totalLiters = openTripSummaries.sumOf { it.totalLiters }
                val allLinkedExpenses = openTripSummaries.flatMap { it.expenses }
                val catTotals = allLinkedExpenses.groupBy { it.category }
                    .mapValues { (_, list) -> list.sumOf { it.amount } }
                val catBreakdown = catTotals.entries
                    .sortedByDescending { it.value }
                    .map { (cat, amt) ->
                        CategoryBreakdown(
                            category = cat,
                            amount = amt,
                            fraction = if (totalExp > 0.0) (amt / totalExp).toFloat() else 0f
                        )
                    }
                val fuelBreakdown = computeFuelBreakdown(allLinkedExpenses)
                val summary = FinancialSummary(
                    revenue = totalRev,
                    expenses = totalExp,
                    totalKm = totalKm,
                    completedTripsCount = openTripSummaries.size,
                    activeTripsCount = openTripSummaries.size,
                    totalLiters = totalLiters,
                    categoryBreakdown = catBreakdown,
                    fuelBreakdown = fuelBreakdown
                )
                val series = openTripSummaries.take(6).reversed().map { ts ->
                    val shortRoute = "${ts.trip.origin.take(3).uppercase()}→${ts.trip.destination.take(3).uppercase()}"
                    FinancialPeriodPoint(shortRoute, ts.totalRevenue, ts.effectiveTotalExpenses)
                }
                val label = when (openTripSummaries.size) {
                    0 -> com.example.ui.i18n.AppLocale.tr(filter.language, "Nenhuma viagem em aberto", "No open trips", "Ningún viaje abierto")
                    1 -> "${openTripSummaries.first().trip.origin} → ${openTripSummaries.first().trip.destination}"
                    else -> com.example.ui.i18n.AppLocale.tr(filter.language, "${openTripSummaries.size} viagens em aberto", "${openTripSummaries.size} open trips", "${openTripSummaries.size} viajes abiertos")
                }
                Quadruple(summary, series, label, openTripSummaries)
            }
        }

        // Fleet performance comparison filtered strictly to the active plate when selected
        val trucksForPerformance = if (validTruckId == null) {
            visibleTrucks
        } else {
            visibleTrucks.filter { it.id == validTruckId }
        }
        val truckPerformances = trucksForPerformance.map { truck ->
            val tTrips = scopedTrips.filter { it.truckId == truck.id && it.status != TripStatus.CANCELADA }
            val tExpenses = scopedExpenses.filter { it.truckId == truck.id }
            val tRecords = scopedRecords.filter { it.truckId == truck.id }
            val tIncomes = scopedIncomes.filter { it.truckId == truck.id }
            val km = tTrips.filter { it.status == TripStatus.CONCLUIDA }.sumOf { it.distanceKm }
            val liters = tExpenses.filter { it.category == ExpenseCategory.COMBUSTIVEL }
                .sumOf { it.liters ?: 0.0 }
            val expMaint = tExpenses.filter { it.category == ExpenseCategory.MANUTENCAO }.sumOf { it.amount }
            val recMaint = tRecords.sumOf { it.cost }
            val totalExp = tExpenses.sumOf { it.amount } + (recMaint - expMaint).coerceAtLeast(0.0)
            TruckPerformance(
                truck = truck,
                tripCount = tTrips.count { it.status == TripStatus.CONCLUIDA },
                totalKm = km,
                revenue = tTrips.sumOf { tripRevenue(it, freightsByTrip) } + tIncomes.sumOf { it.amount },
                expenses = totalExp,
                totalLiters = liters
            )
        }.sortedByDescending { it.netProfit }

        val filteredTripIds = filteredTrips.map { it.id }.toSet()
        val filteredFreights = raw.tripFreights.filter { it.tripId in filteredTripIds }
        val activeTrucksForKm = if (validTruckId == null) visibleTrucks else visibleTrucks.filter { it.id == validTruckId }
        val lastRecordedOdometerKm = buildList {
            activeTrucksForKm.forEach { if (it.currentOdometerKm > 0L) add(it.currentOdometerKm) }
            filteredLogs.forEach { if (it.odometerKm > 0L) add(it.odometerKm) }
            filteredTrips.forEach {
                if (it.odometerStartKm > 0L) add(it.odometerStartKm)
                it.odometerEndKm?.let { end -> if (end > 0L) add(end) }
            }
            filteredFreights.forEach { it.odometerKm?.let { km -> if (km > 0L) add(km) } }
            filteredExpenses.forEach { it.odometerKm?.let { km -> if (km > 0L) add(km) } }
            filteredRecords.forEach { if (it.odometerKm > 0L) add(it.odometerKm) }
        }.maxOrNull()

        fun distinctClean(items: Iterable<String>): List<String> =
            items.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }

        val recentOrigins = distinctClean(
            raw.savedRoutes.map { it.name } +
                scopedTrips.map { it.origin } +
                filteredFreights.map { it.origin }
        )
        val recentDestinations = distinctClean(
            raw.savedRoutes.map { it.name } +
                scopedTrips.map { it.destination } +
                filteredFreights.map { it.destination }
        )
        val recentClients = distinctClean(
            raw.savedClients.map { it.name } +
                scopedTrips.map { it.clientName } +
                filteredFreights.map { it.clientName }
        )
        val recentCargoTypes = distinctClean(
            raw.savedCargoTypes.map { it.name } +
                scopedTrips.map { it.cargoType } +
                filteredFreights.map { it.cargoType }
        )
        val recentExpenseDescriptions = distinctClean(
            scopedExpenses.filter {
                it.category != ExpenseCategory.COMISSAO &&
                    it.category != ExpenseCategory.MANUTENCAO &&
                    it.category != ExpenseCategory.COMBUSTIVEL
            }.map { it.description }
        )
        val recentWorkshops = distinctClean(
            raw.savedPlaces
                .filter {
                    it.type == PlaceType.MECANICA ||
                        it.type == PlaceType.BORRACHARIA ||
                        it.type == PlaceType.OUTROS
                }
                .map { it.name } +
                scopedRecords.map { it.workshop }
        )
        val recentServiceTitles = distinctClean(
            scopedPlans.map { it.title } +
                scopedRecords.map { it.serviceTitle }
        )
        val recentReminderTitles = distinctClean(
            scopedReminders.map { it.title }
        )

        val autoExpenseLabels = setOf("inss", "sest senat", "irrf", "irf", "comissão", "comissao")
        val autoReminderLabels = setOf("lembrete", "plano preventivo")
        val isolatedExpenseCats = raw.customCategories.filter {
            it.name.trim().lowercase() !in autoExpenseLabels
        }
        val isolatedMaintCats = raw.customMaintenanceCategories.filter {
            it.name.trim().lowercase() !in autoExpenseLabels
        }
        val isolatedReminderTypes = raw.savedReminderTypes.filter {
            it.name.trim().lowercase() !in autoReminderLabels
        }

        return FleetUiState(
            isLoading = false,
            selectedTruckId = validTruckId,
            reportPeriodType = filter.reportPeriodType,
            weekOffset = filter.weekOffset,
            monthOffset = filter.monthOffset,
            yearOffset = filter.yearOffset,
            trucks = visibleTrucks,
            filteredTrips = filteredTrips,
            allTrips = scopedTrips,
            filteredExpenses = filteredExpenses,
            filteredIncomes = filteredIncomes,
            customExpenseCategories = isolatedExpenseCats,
            customMaintenanceCategories = isolatedMaintCats,
            savedPlaces = raw.savedPlaces,
            savedFuelTypes = raw.savedFuelTypes,
            savedRoutes = raw.savedRoutes,
            savedClients = raw.savedClients,
            savedCargoTypes = raw.savedCargoTypes,
            reminders = if (validTruckId == null) scopedReminders else scopedReminders.filter { it.truckId == validTruckId },
            savedReminderTypes = isolatedReminderTypes,
            reminderExpenseIds = scopedReminders.filter { it.isCompleted }.mapNotNull { it.linkedExpenseId }.toSet(),
            reminderMaintenanceIds = scopedReminders.filter { it.isCompleted }.mapNotNull { it.linkedMaintenanceId }.toSet(),
            reminderIncomeIds = scopedReminders.filter { it.isCompleted }.mapNotNull { it.linkedIncomeId }.toSet(),
            tirePositions = if (validTruckId == null) scopedTires else scopedTires.filter { it.truckId == validTruckId },
            wheelPositions = if (validTruckId == null) scopedWheels else scopedWheels.filter { it.truckId == validTruckId },
            maintenanceStatuses = maintenanceStatuses,
            maintenanceRecords = filteredRecords,
            odometerLogs = filteredLogs,
            tripSummaries = tripSummaries,
            completedTripSummaries = completedTripSummaries,
            currentMonthSummary = currentMonthSummary,
            reportSummary = reportSummary,
            reportSeries = reportSeries,
            monthlyTrendSeries = monthlyTrendSeries,
            truckPerformances = truckPerformances,
            reportPeriodLabel = reportLabel,
            urgentMaintenanceCount = urgentCount,
            reportCompletedTrips = reportCompletedTrips,
            odometerCheckpoints = OdometerValidator.buildCheckpoints(
                trips = filteredTrips,
                expenses = filteredExpenses,
                maintenanceRecords = filteredRecords,
                odometerLogs = filteredLogs
            ),
            lastRecordedOdometerKm = lastRecordedOdometerKm,
            recentOrigins = recentOrigins,
            recentDestinations = recentDestinations,
            recentClients = recentClients,
            recentCargoTypes = recentCargoTypes,
            recentExpenseDescriptions = recentExpenseDescriptions,
            recentWorkshops = recentWorkshops,
            recentServiceTitles = recentServiceTitles,
            recentReminderTitles = recentReminderTitles
        )
    }

    private fun tripEffectiveDate(trip: TripEntity): Long {
        return trip.endDateMillis ?: trip.startDateMillis
    }

    private fun tripRevenue(trip: TripEntity, freightsByTrip: Map<Int, List<TripFreightEntity>>): Double {
        return trip.freightValue + freightsByTrip[trip.id].orEmpty().sumOf { it.freightValue }
    }

    private fun computeSummaryForWindow(
        trips: List<TripEntity>,
        freightsByTrip: Map<Int, List<TripFreightEntity>>,
        expenses: List<ExpenseEntity>,
        maintenanceRecords: List<MaintenanceRecordEntity>,
        incomes: List<IncomeEntity>,
        startMillis: Long,
        endMillis: Long
    ): FinancialSummary {
        val windowTrips = trips.filter {
            it.status != TripStatus.CANCELADA && tripEffectiveDate(it) in startMillis..endMillis
        }
        val windowExpenses = expenses.filter { it.dateMillis in startMillis..endMillis }
        val windowRecords = maintenanceRecords.filter { it.dateMillis in startMillis..endMillis }
        val windowIncomes = incomes.filter { it.dateMillis in startMillis..endMillis }

        val revenue = windowTrips.sumOf { tripRevenue(it, freightsByTrip) } + windowIncomes.sumOf { it.amount }
        val expMaintTotal = windowExpenses.filter { it.category == ExpenseCategory.MANUTENCAO }.sumOf { it.amount }
        val recMaintTotal = windowRecords.sumOf { it.cost }
        val effectiveMaintTotal = maxOf(expMaintTotal, recMaintTotal)
        val extraMaintCost = (recMaintTotal - expMaintTotal).coerceAtLeast(0.0)
        val totalExpenses = windowExpenses.sumOf { it.amount } + extraMaintCost

        val completedTrips = windowTrips.filter { it.status == TripStatus.CONCLUIDA }
        val totalKm = completedTrips.sumOf { it.distanceKm }
        val totalLiters = windowExpenses
            .filter { it.category == ExpenseCategory.COMBUSTIVEL }
            .sumOf { it.liters ?: 0.0 }

        val categoryTotals = windowExpenses
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .toMutableMap()
        if (effectiveMaintTotal > 0.0) {
            categoryTotals[ExpenseCategory.MANUTENCAO] = effectiveMaintTotal
        }

        val breakdown = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (cat, amt) ->
                CategoryBreakdown(
                    category = cat,
                    amount = amt,
                    fraction = if (totalExpenses > 0.0) (amt / totalExpenses).toFloat() else 0f
                )
            }

        val fuelBreakdown = computeFuelBreakdown(windowExpenses)

        return FinancialSummary(
            revenue = revenue,
            expenses = totalExpenses,
            totalKm = totalKm,
            completedTripsCount = windowTrips.size,
            activeTripsCount = trips.count { it.status == TripStatus.EM_ANDAMENTO },
            totalLiters = totalLiters,
            categoryBreakdown = breakdown,
            fuelBreakdown = fuelBreakdown
        )
    }

    private fun computeFuelBreakdown(expenses: List<ExpenseEntity>): List<FuelTypeBreakdown> {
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

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    class Factory(private val repository: FleetRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FleetViewModel(repository) as T
        }
    }
}
