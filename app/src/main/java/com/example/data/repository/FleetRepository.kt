package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.CustomExpenseCategoryEntity
import com.example.data.local.CustomMaintenanceCategoryEntity
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.FreightDirection
import com.example.data.local.IncomeEntity
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.OdometerLogEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.ReminderType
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
import com.example.data.local.TruckStatus
import com.example.data.local.WheelPositionEntity
import kotlin.math.round
import kotlinx.coroutines.flow.Flow

class FleetRepository(private val database: AppDatabase) {
    private val dao = database.fleetDao()

    val trucks: Flow<List<TruckEntity>> = dao.observeTrucks()
    val trips: Flow<List<TripEntity>> = dao.observeTrips()
    val tripFreights: Flow<List<TripFreightEntity>> = dao.observeTripFreights()
    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val incomes: Flow<List<IncomeEntity>> = dao.observeIncomes()
    val customExpenseCategories: Flow<List<CustomExpenseCategoryEntity>> = dao.observeCustomExpenseCategories()
    val customMaintenanceCategories: Flow<List<CustomMaintenanceCategoryEntity>> = dao.observeCustomMaintenanceCategories()
    val savedPlaces: Flow<List<SavedPlaceEntity>> = dao.observeSavedPlaces()
    val savedFuelTypes: Flow<List<SavedFuelTypeEntity>> = dao.observeSavedFuelTypes()
    val savedRoutes: Flow<List<SavedRouteEntity>> = dao.observeSavedRoutes()
    val savedClients: Flow<List<SavedClientEntity>> = dao.observeSavedClients()
    val savedCargoTypes: Flow<List<SavedCargoTypeEntity>> = dao.observeSavedCargoTypes()
    val maintenancePlans: Flow<List<MaintenancePlanEntity>> = dao.observeMaintenancePlans()
    val maintenanceRecords: Flow<List<MaintenanceRecordEntity>> = dao.observeMaintenanceRecords()
    val odometerLogs: Flow<List<OdometerLogEntity>> = dao.observeOdometerLogs()
    val reminders: Flow<List<ReminderEntity>> = dao.observeReminders()
    val savedReminderTypes: Flow<List<SavedReminderTypeEntity>> = dao.observeSavedReminderTypes()
    val tirePositions: Flow<List<TirePositionEntity>> = dao.observeTirePositions()
    val wheelPositions: Flow<List<WheelPositionEntity>> = dao.observeWheelPositions()

    suspend fun saveTruck(truck: TruckEntity, addDefaultPlans: Boolean = false): Int {
        return database.withTransaction {
            val isNew = truck.id == 0
            val truckId = if (isNew) {
                val initKm = truck.initialOdometerKm.takeIf { it > 0L } ?: truck.currentOdometerKm
                val normalized = truck.copy(
                    initialOdometerKm = initKm,
                    currentOdometerKm = maxOf(truck.currentOdometerKm, initKm)
                )
                val id = dao.insertTruck(normalized).toInt()
                dao.insertOdometerLog(
                    OdometerLogEntity(
                        truckId = id,
                        odometerKm = initKm,
                        dateMillis = normalized.createdAtMillis,
                        source = "Cadastro Inicial"
                    )
                )
                id
            } else {
                val existing = dao.getTruckById(truck.id)
                val initKm = truck.initialOdometerKm.takeIf { it > 0L } ?: (existing?.initialOdometerKm ?: truck.currentOdometerKm)
                val updated = truck.copy(
                    initialOdometerKm = initKm,
                    currentOdometerKm = maxOf(existing?.currentOdometerKm ?: 0L, truck.currentOdometerKm, initKm)
                )
                dao.updateTruck(updated)
                truck.id
            }

            if (isNew && addDefaultPlans) {
                val baseKm = truck.initialOdometerKm.takeIf { it > 0L } ?: truck.currentOdometerKm
                val defaults = listOf(
                    MaintenancePlanEntity(
                        truckId = truckId,
                        title = "Troca de Óleo e Filtros",
                        intervalKm = 20_000L,
                        lastDoneKm = baseKm,
                        estimatedCost = 1_450.0,
                        notes = "Óleo motor diesel, filtro de óleo, diesel e ar."
                    ),
                    MaintenancePlanEntity(
                        truckId = truckId,
                        title = "Rodízio e Inspeção de Pneus",
                        intervalKm = 15_000L,
                        lastDoneKm = baseKm,
                        estimatedCost = 420.0,
                        notes = "Calibragem, desgaste de banda e alinhamento."
                    ),
                    MaintenancePlanEntity(
                        truckId = truckId,
                        title = "Revisão de Freios e Lonas",
                        intervalKm = 40_000L,
                        lastDoneKm = baseKm,
                        estimatedCost = 2_200.0,
                        notes = "Lonas, cuícas, mangueiras e válvulas pneumáticas."
                    )
                )
                defaults.forEach {
                    val planId = dao.insertMaintenancePlan(it).toInt()
                    syncPlanReminder(it.copy(id = planId))
                }
            }
            truckId
        }
    }

    suspend fun deleteTruck(truck: TruckEntity) {
        dao.deleteTruck(truck)
    }

    suspend fun findTruckByDriverCredentials(login: String, accessHashHex: String): TruckEntity? {
        val candidate = dao.findTruckByDriverLogin(login.trim()) ?: return null
        return if (candidate.driverPasswordHash.equals(accessHashHex.trim(), ignoreCase = true)) {
            candidate
        } else {
            null
        }
    }

    suspend fun findTruckByPlate(plate: String): TruckEntity? =
        dao.findTruckByPlate(plate.trim().uppercase())

    suspend fun upsertSharedTruck(remoteTruck: TruckEntity): TruckEntity {
        return database.withTransaction {
            val existing = dao.findTruckByPlate(remoteTruck.plate.trim().uppercase())
            if (existing != null) {
                val merged = existing.copy(
                    name = remoteTruck.name.ifBlank { existing.name },
                    brand = remoteTruck.brand.ifBlank { existing.brand },
                    year = remoteTruck.year.takeIf { it > 1950 } ?: existing.year,
                    axleCount = remoteTruck.axleCount.coerceIn(2, 9),
                    currentOdometerKm = maxOf(existing.currentOdometerKm, remoteTruck.currentOdometerKm),
                    initialOdometerKm = existing.initialOdometerKm.takeIf { it > 0L } ?: remoteTruck.initialOdometerKm,
                    targetKmPerLiter = remoteTruck.targetKmPerLiter.takeIf { it > 0.0 } ?: existing.targetKmPerLiter,
                    driverName = remoteTruck.driverName.ifBlank { existing.driverName },
                    defaultCommissionPercent = remoteTruck.defaultCommissionPercent,
                    driverLogin = remoteTruck.driverLogin.ifBlank { existing.driverLogin },
                    driverPasswordHash = remoteTruck.driverPasswordHash.ifBlank { existing.driverPasswordHash },
                    cloudShareId = remoteTruck.cloudShareId.ifBlank { existing.cloudShareId }
                )
                dao.updateTruck(merged)
                merged
            } else {
                val clean = remoteTruck.copy(
                    id = 0,
                    plate = remoteTruck.plate.trim().uppercase()
                )
                val newId = dao.insertTruck(clean).toInt()
                clean.copy(id = newId)
            }
        }
    }

    suspend fun updateTruckOdometer(truckId: Int, newKm: Long, source: String = "Leitura Manual") {
        database.withTransaction {
            val truck = dao.getTruckById(truckId) ?: return@withTransaction
            if (newKm > truck.currentOdometerKm) {
                dao.updateTruck(truck.copy(currentOdometerKm = newKm))
            }
            dao.insertOdometerLog(
                OdometerLogEntity(
                    truckId = truckId,
                    odometerKm = newKm,
                    dateMillis = System.currentTimeMillis(),
                    source = source
                )
            )
        }
    }

    suspend fun saveTrip(trip: TripEntity) {
        database.withTransaction {
            val id = if (trip.id == 0) {
                dao.insertTrip(trip).toInt()
            } else {
                dao.updateTrip(trip)
                trip.id
            }

            val savedTrip = trip.copy(id = id)
            val routeLabel = "${savedTrip.origin} → ${savedTrip.destination}"
            val pctLabel = formatPercentCompact(savedTrip.commissionPercent)
            val commissionId = syncCommissionExpense(
                truckId = savedTrip.truckId,
                tripId = id,
                freightValue = savedTrip.freightValue,
                commissionPercent = savedTrip.commissionPercent,
                existingExpenseId = savedTrip.commissionExpenseId,
                description = "Comissão ($pctLabel%) — $routeLabel",
                dateMillis = savedTrip.startDateMillis
            )
            val inssId = syncAutoTaxExpense(
                truckId = savedTrip.truckId,
                tripId = id,
                amount = savedTrip.inssAmount,
                existingExpenseId = savedTrip.inssExpenseId,
                label = "INSS",
                description = "INSS — $routeLabel",
                dateMillis = savedTrip.startDateMillis
            )
            val sestSenatId = syncAutoTaxExpense(
                truckId = savedTrip.truckId,
                tripId = id,
                amount = savedTrip.sestSenatAmount,
                existingExpenseId = savedTrip.sestSenatExpenseId,
                label = "Sest Senat",
                description = "Sest Senat — $routeLabel",
                dateMillis = savedTrip.startDateMillis
            )
            val irrfId = syncAutoTaxExpense(
                truckId = savedTrip.truckId,
                tripId = id,
                amount = savedTrip.irrfAmount,
                existingExpenseId = savedTrip.irrfExpenseId,
                label = "IRF",
                description = "IRF — $routeLabel",
                dateMillis = savedTrip.startDateMillis
            )
            if (commissionId != savedTrip.commissionExpenseId ||
                inssId != savedTrip.inssExpenseId ||
                sestSenatId != savedTrip.sestSenatExpenseId ||
                irrfId != savedTrip.irrfExpenseId
            ) {
                dao.updateTrip(
                    savedTrip.copy(
                        commissionExpenseId = commissionId,
                        inssExpenseId = inssId,
                        sestSenatExpenseId = sestSenatId,
                        irrfExpenseId = irrfId
                    )
                )
            }

            // Keep truck odometer and status synced with active/completed trip
            val maxKm = listOfNotNull(trip.odometerStartKm, trip.odometerEndKm).maxOrNull()
            if (maxKm != null && maxKm > 0L) {
                dao.bumpTruckOdometer(trip.truckId, maxKm)
            }
            when (trip.status) {
                TripStatus.EM_ANDAMENTO -> {
                    dao.updateTruckStatus(trip.truckId, TruckStatus.EM_VIAGEM)
                }
                TripStatus.CONCLUIDA -> {
                    dao.updateTruckStatus(trip.truckId, TruckStatus.DISPONIVEL)
                    if (trip.odometerEndKm != null) {
                        dao.insertOdometerLog(
                            OdometerLogEntity(
                                truckId = trip.truckId,
                                odometerKm = trip.odometerEndKm,
                                dateMillis = trip.endDateMillis ?: System.currentTimeMillis(),
                                source = "Viagem #$id concluída"
                            )
                        )
                    }
                }
                TripStatus.CANCELADA -> {
                    dao.updateTruckStatus(trip.truckId, TruckStatus.DISPONIVEL)
                }
            }
        }
    }

    suspend fun completeTrip(
        trip: TripEntity,
        endOdometerKm: Long,
        endDateMillis: Long
    ) {
        database.withTransaction {
            val extraFreights = dao.getFreightsForTrip(trip.id)
            val tripExpenses = dao.getExpensesForTrip(trip.id)
            val linkedCommissionIds = buildSet {
                trip.commissionExpenseId?.let(::add)
                extraFreights.forEach { it.commissionExpenseId?.let(::add) }
            }
            val commissionExpenses = tripExpenses.filter {
                it.category == ExpenseCategory.COMISSAO || it.id in linkedCommissionIds
            }
            var consolidatedCommissionId: Int? = trip.commissionExpenseId
            if (commissionExpenses.size > 1) {
                val totalCommission = round(commissionExpenses.sumOf { it.amount } * 100.0) / 100.0
                val primary = commissionExpenses.firstOrNull { it.id == trip.commissionExpenseId }
                    ?: commissionExpenses.first()
                dao.updateExpense(
                    primary.copy(
                        amount = totalCommission,
                        category = ExpenseCategory.COMISSAO,
                        description = "Comissão unificada (${trip.origin} → ${trip.destination})",
                        dateMillis = endDateMillis,
                        odometerKm = endOdometerKm
                    )
                )
                commissionExpenses.filter { it.id != primary.id }.forEach { dup ->
                    dao.deleteExpenseById(dup.id)
                }
                extraFreights.filter { it.commissionExpenseId != null }.forEach { ef ->
                    dao.updateTripFreight(ef.copy(commissionExpenseId = null))
                }
                consolidatedCommissionId = primary.id
            } else if (commissionExpenses.size == 1) {
                val single = commissionExpenses.first()
                consolidatedCommissionId = single.id
            }

            val updated = trip.copy(
                odometerEndKm = endOdometerKm,
                endDateMillis = endDateMillis,
                status = TripStatus.CONCLUIDA,
                commissionExpenseId = consolidatedCommissionId
            )
            dao.updateTrip(updated)
            dao.bumpTruckOdometer(trip.truckId, endOdometerKm)
            dao.updateTruckStatus(trip.truckId, TruckStatus.DISPONIVEL)
            dao.insertOdometerLog(
                OdometerLogEntity(
                    truckId = trip.truckId,
                    odometerKm = endOdometerKm,
                    dateMillis = endDateMillis,
                    source = "Conclusão: ${trip.origin} → ${trip.destination}"
                )
            )
        }
    }

    suspend fun deleteTrip(trip: TripEntity) {
        database.withTransaction {
            // Remove linked commission and tax expenses for primary trip and extra freights before cascade delete
            listOfNotNull(
                trip.commissionExpenseId,
                trip.inssExpenseId,
                trip.sestSenatExpenseId,
                trip.irrfExpenseId
            ).forEach { dao.deleteExpenseById(it) }
            dao.getFreightsForTrip(trip.id).forEach { freight ->
                listOfNotNull(
                    freight.commissionExpenseId,
                    freight.inssExpenseId,
                    freight.sestSenatExpenseId,
                    freight.irrfExpenseId
                ).forEach { dao.deleteExpenseById(it) }
            }
            dao.deleteTrip(trip)
            if (trip.status == TripStatus.EM_ANDAMENTO) {
                dao.updateTruckStatus(trip.truckId, TruckStatus.DISPONIVEL)
            }
        }
    }

    suspend fun updateTripPayment(
        trip: TripEntity,
        advanceAmount: Double,
        advanceReceived: Boolean,
        balanceReceived: Boolean,
        balanceDueDateMillis: Long?,
        balanceReminderNote: String
    ) {
        val clampedAdvance = advanceAmount.coerceIn(0.0, trip.freightValue.coerceAtLeast(0.0))
        dao.updateTrip(
            trip.copy(
                advanceAmount = clampedAdvance,
                advanceReceived = advanceReceived,
                balanceReceived = balanceReceived,
                balanceDueDateMillis = balanceDueDateMillis,
                balanceReminderNote = balanceReminderNote.trim()
            )
        )
    }

    suspend fun updateTripDirection(trip: TripEntity, direction: FreightDirection) {
        dao.updateTrip(trip.copy(direction = direction))
    }

    suspend fun saveTripFreight(freight: TripFreightEntity) {
        database.withTransaction {
            val clamped = freight.copy(
                advanceAmount = freight.advanceAmount.coerceIn(0.0, freight.freightValue.coerceAtLeast(0.0)),
                commissionPercent = freight.commissionPercent.coerceIn(0.0, 100.0)
            )
            val id = if (clamped.id == 0) {
                dao.insertTripFreight(clamped).toInt()
            } else {
                dao.updateTripFreight(clamped)
                clamped.id
            }

            val savedFreight = clamped.copy(id = id)
            val parentTrip = dao.getTripById(savedFreight.tripId)
            if (parentTrip != null) {
                val routeLabel = "${savedFreight.origin} → ${savedFreight.destination}"
                val freightDate = savedFreight.dateMillis ?: parentTrip.startDateMillis
                val pctLabel = formatPercentCompact(savedFreight.commissionPercent)
                val commissionId = syncCommissionExpense(
                    truckId = parentTrip.truckId,
                    tripId = parentTrip.id,
                    freightValue = savedFreight.freightValue,
                    commissionPercent = savedFreight.commissionPercent,
                    existingExpenseId = savedFreight.commissionExpenseId,
                    description = "Comissão ($pctLabel%) — $routeLabel",
                    dateMillis = freightDate
                )
                val inssId = syncAutoTaxExpense(
                    truckId = parentTrip.truckId,
                    tripId = parentTrip.id,
                    amount = savedFreight.inssAmount,
                    existingExpenseId = savedFreight.inssExpenseId,
                    label = "INSS",
                    description = "INSS — $routeLabel",
                    dateMillis = freightDate
                )
                val sestSenatId = syncAutoTaxExpense(
                    truckId = parentTrip.truckId,
                    tripId = parentTrip.id,
                    amount = savedFreight.sestSenatAmount,
                    existingExpenseId = savedFreight.sestSenatExpenseId,
                    label = "Sest Senat",
                    description = "Sest Senat — $routeLabel",
                    dateMillis = freightDate
                )
                val irrfId = syncAutoTaxExpense(
                    truckId = parentTrip.truckId,
                    tripId = parentTrip.id,
                    amount = savedFreight.irrfAmount,
                    existingExpenseId = savedFreight.irrfExpenseId,
                    label = "IRF",
                    description = "IRF — $routeLabel",
                    dateMillis = freightDate
                )
                if (commissionId != savedFreight.commissionExpenseId ||
                    inssId != savedFreight.inssExpenseId ||
                    sestSenatId != savedFreight.sestSenatExpenseId ||
                    irrfId != savedFreight.irrfExpenseId
                ) {
                    dao.updateTripFreight(
                        savedFreight.copy(
                            commissionExpenseId = commissionId,
                            inssExpenseId = inssId,
                            sestSenatExpenseId = sestSenatId,
                            irrfExpenseId = irrfId
                        )
                    )
                }
                if (savedFreight.odometerKm != null && savedFreight.odometerKm > 0L) {
                    dao.bumpTruckOdometer(parentTrip.truckId, savedFreight.odometerKm)
                }
            }
        }
    }

    suspend fun deleteTripFreight(freight: TripFreightEntity) {
        database.withTransaction {
            listOfNotNull(
                freight.commissionExpenseId,
                freight.inssExpenseId,
                freight.sestSenatExpenseId,
                freight.irrfExpenseId
            ).forEach { dao.deleteExpenseById(it) }
            dao.deleteTripFreight(freight)
        }
    }

    suspend fun updateTripFreightPayment(
        freight: TripFreightEntity,
        advanceAmount: Double,
        advanceReceived: Boolean,
        balanceReceived: Boolean,
        balanceDueDateMillis: Long?,
        balanceReminderNote: String
    ) {
        val clampedAdvance = advanceAmount.coerceIn(0.0, freight.freightValue.coerceAtLeast(0.0))
        dao.updateTripFreight(
            freight.copy(
                advanceAmount = clampedAdvance,
                advanceReceived = advanceReceived,
                balanceReceived = balanceReceived,
                balanceDueDateMillis = balanceDueDateMillis,
                balanceReminderNote = balanceReminderNote.trim()
            )
        )
    }

    suspend fun updateTripFreightDirection(freight: TripFreightEntity, direction: FreightDirection) {
        dao.updateTripFreight(freight.copy(direction = direction))
    }

    suspend fun saveExpense(expense: ExpenseEntity) {
        database.withTransaction {
            if (expense.id == 0) {
                dao.insertExpense(expense)
            } else {
                dao.updateExpense(expense)
            }
            if (expense.odometerKm != null && expense.odometerKm > 0L) {
                dao.bumpTruckOdometer(expense.truckId, expense.odometerKm)
            }
        }
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        dao.deleteExpense(expense)
    }

    suspend fun saveIncome(income: IncomeEntity) {
        database.withTransaction {
            if (income.id == 0) {
                dao.insertIncome(income)
            } else {
                dao.updateIncome(income)
            }
            if (income.odometerKm != null && income.odometerKm > 0L) {
                dao.bumpTruckOdometer(income.truckId, income.odometerKm)
            }
        }
    }

    suspend fun deleteIncome(income: IncomeEntity) {
        dao.deleteIncome(income)
    }

    suspend fun saveCustomExpenseCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            database.withTransaction {
                val existingExpense = dao.getAllCustomExpenseCategoriesOnce()
                if (existingExpense.none { it.name.equals(trimmed, ignoreCase = true) }) {
                    dao.insertCustomExpenseCategory(CustomExpenseCategoryEntity(name = trimmed))
                }
                val existingMaint = dao.getAllCustomMaintenanceCategoriesOnce()
                if (existingMaint.none { it.name.equals(trimmed, ignoreCase = true) }) {
                    dao.insertCustomMaintenanceCategory(CustomMaintenanceCategoryEntity(name = trimmed))
                }
            }
        }
    }

    suspend fun updateCustomExpenseCategory(category: CustomExpenseCategoryEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateCustomExpenseCategory(category.copy(name = trimmed))
        }
    }

    suspend fun deleteCustomExpenseCategory(category: CustomExpenseCategoryEntity) {
        dao.deleteCustomExpenseCategory(category)
    }

    suspend fun saveCustomMaintenanceCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertCustomMaintenanceCategory(CustomMaintenanceCategoryEntity(name = trimmed))
        }
    }

    suspend fun updateCustomMaintenanceCategory(category: CustomMaintenanceCategoryEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateCustomMaintenanceCategory(category.copy(name = trimmed))
        }
    }

    suspend fun deleteCustomMaintenanceCategory(category: CustomMaintenanceCategoryEntity) {
        dao.deleteCustomMaintenanceCategory(category)
    }

    suspend fun saveSavedPlace(place: SavedPlaceEntity) {
        val trimmed = place.name.trim()
        if (trimmed.isEmpty()) return
        val cleaned = place.copy(name = trimmed)
        if (cleaned.id == 0) {
            dao.insertSavedPlace(cleaned)
        } else {
            dao.updateSavedPlace(cleaned)
        }
    }

    suspend fun deleteSavedPlace(place: SavedPlaceEntity) {
        dao.deleteSavedPlace(place)
    }

    suspend fun saveSavedFuelType(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertSavedFuelType(SavedFuelTypeEntity(name = trimmed))
        }
    }

    suspend fun updateSavedFuelType(item: SavedFuelTypeEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateSavedFuelType(item.copy(name = trimmed))
        }
    }

    suspend fun deleteSavedFuelType(item: SavedFuelTypeEntity) {
        dao.deleteSavedFuelType(item)
    }

    suspend fun saveSavedRoute(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertSavedRoute(SavedRouteEntity(name = trimmed))
        }
    }

    suspend fun updateSavedRoute(item: SavedRouteEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateSavedRoute(item.copy(name = trimmed))
        }
    }

    suspend fun deleteSavedRoute(item: SavedRouteEntity) {
        dao.deleteSavedRoute(item)
    }

    suspend fun saveSavedClient(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertSavedClient(SavedClientEntity(name = trimmed))
        }
    }

    suspend fun updateSavedClient(item: SavedClientEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateSavedClient(item.copy(name = trimmed))
        }
    }

    suspend fun deleteSavedClient(item: SavedClientEntity) {
        dao.deleteSavedClient(item)
    }

    suspend fun saveSavedCargoType(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertSavedCargoType(SavedCargoTypeEntity(name = trimmed))
        }
    }

    suspend fun updateSavedCargoType(item: SavedCargoTypeEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateSavedCargoType(item.copy(name = trimmed))
        }
    }

    suspend fun deleteSavedCargoType(item: SavedCargoTypeEntity) {
        dao.deleteSavedCargoType(item)
    }

    suspend fun saveMaintenancePlan(plan: MaintenancePlanEntity) {
        saveMaintenancePlanReturning(plan)
    }

    suspend fun saveMaintenancePlanReturning(plan: MaintenancePlanEntity): MaintenancePlanEntity {
        return database.withTransaction {
            val savedId = if (plan.id == 0) {
                dao.insertMaintenancePlan(plan).toInt()
            } else {
                dao.updateMaintenancePlan(plan)
                plan.id
            }
            val savedPlan = plan.copy(id = savedId)
            syncPlanReminder(savedPlan)
            savedPlan
        }
    }

    suspend fun deleteMaintenancePlan(plan: MaintenancePlanEntity) {
        deleteMaintenancePlanById(plan.id)
    }

    suspend fun deleteMaintenancePlanById(planId: Int) {
        database.withTransaction {
            dao.deleteReminderByLinkedPlanId(planId)
            dao.deleteMaintenancePlanById(planId)
        }
    }

    suspend fun registerMaintenanceService(
        record: MaintenanceRecordEntity,
        planToReset: MaintenancePlanEntity? = null,
        logAsExpense: Boolean = false
    ) {
        database.withTransaction {
            dao.insertMaintenanceRecord(record)
            dao.bumpTruckOdometer(record.truckId, record.odometerKm)
            dao.insertOdometerLog(
                OdometerLogEntity(
                    truckId = record.truckId,
                    odometerKm = record.odometerKm,
                    dateMillis = record.dateMillis,
                    source = "Manutenção: ${record.serviceTitle}"
                )
            )
            if (planToReset != null) {
                val updatedPlan = planToReset.copy(lastDoneKm = record.odometerKm)
                dao.updateMaintenancePlan(updatedPlan)
                syncPlanReminder(updatedPlan)
            }
            if (logAsExpense && record.cost > 0.0) {
                val workshopSuffix = if (record.workshop.isNotBlank()) " — ${record.workshop}" else ""
                dao.insertExpense(
                    ExpenseEntity(
                        truckId = record.truckId,
                        tripId = record.tripId,
                        category = ExpenseCategory.MANUTENCAO,
                        amount = record.cost,
                        description = "${record.serviceTitle}$workshopSuffix",
                        dateMillis = record.dateMillis,
                        odometerKm = record.odometerKm
                    )
                )
            }
        }
    }

    suspend fun updateMaintenanceRecord(record: MaintenanceRecordEntity) {
        database.withTransaction {
            dao.updateMaintenanceRecord(record)
            if (record.odometerKm > 0L) {
                dao.bumpTruckOdometer(record.truckId, record.odometerKm)
            }
        }
    }

    suspend fun deleteMaintenanceRecord(record: MaintenanceRecordEntity) {
        dao.deleteMaintenanceRecord(record)
    }

    suspend fun saveReminder(reminder: ReminderEntity) {
        database.withTransaction {
            val normalizedType = if (isDiariaReminder(reminder)) ReminderType.DIARIA else reminder.type
            val normalized = reminder.copy(type = normalizedType)
            if (normalized.id == 0) {
                dao.insertReminder(normalized)
            } else {
                dao.updateReminder(normalized)
                // Keep linked preventive plan in sync when edited from Lembretes
                normalized.linkedPlanId?.let { planId ->
                    updatePlanFromReminder(planId, normalized)
                }
                if (normalized.isCompleted) {
                    val effectiveDate = normalized.targetDateMillis ?: System.currentTimeMillis()
                    normalized.linkedExpenseId?.let { expenseId ->
                        dao.getExpenseById(expenseId)?.let { existingExpense ->
                            if (normalized.amount > 0.0 && !isDiariaReminder(normalized)) {
                                dao.updateExpense(
                                    existingExpense.copy(
                                        truckId = normalized.truckId,
                                        tripId = normalized.tripId,
                                        category = if (normalized.type == ReminderType.MANUTENCAO) {
                                            ExpenseCategory.MANUTENCAO
                                        } else {
                                            existingExpense.category
                                        },
                                        amount = normalized.amount,
                                        description = normalized.title,
                                        dateMillis = effectiveDate,
                                        odometerKm = normalized.targetOdometerKm ?: existingExpense.odometerKm
                                    )
                                )
                            } else {
                                dao.deleteExpenseById(expenseId)
                            }
                        }
                    }
                    normalized.linkedMaintenanceId?.let { maintenanceId ->
                        dao.getMaintenanceRecordById(maintenanceId)?.let { existingRecord ->
                            if (normalized.amount > 0.0 && normalized.type == ReminderType.MANUTENCAO) {
                                dao.updateMaintenanceRecord(
                                    existingRecord.copy(
                                        truckId = normalized.truckId,
                                        tripId = normalized.tripId,
                                        serviceTitle = normalized.title,
                                        odometerKm = normalized.targetOdometerKm ?: existingRecord.odometerKm,
                                        cost = normalized.amount,
                                        dateMillis = effectiveDate,
                                        notes = normalized.notes
                                    )
                                )
                            } else {
                                dao.deleteMaintenanceRecordById(maintenanceId)
                            }
                        }
                    }
                    normalized.linkedIncomeId?.let { incomeId ->
                        dao.getIncomeById(incomeId)?.let { existingIncome ->
                            if (normalized.amount > 0.0 && isDiariaReminder(normalized)) {
                                dao.updateIncome(
                                    existingIncome.copy(
                                        truckId = normalized.truckId,
                                        tripId = normalized.tripId,
                                        amount = normalized.amount,
                                        description = normalized.title,
                                        dateMillis = effectiveDate,
                                        odometerKm = normalized.targetOdometerKm ?: existingIncome.odometerKm,
                                        categoryLabel = normalized.customTypeLabel.trim().ifBlank { "Diária" },
                                        notes = normalized.notes
                                    )
                                )
                            } else {
                                dao.deleteIncomeById(incomeId)
                            }
                        }
                    }
                }
            }
        }
    }

    suspend fun toggleReminderCompleted(reminder: ReminderEntity) {
        database.withTransaction {
            val markingDone = !reminder.isCompleted
            val isDiaria = isDiariaReminder(reminder)
            if (markingDone) {
                var linkedExpenseId: Int? = reminder.linkedExpenseId
                var linkedMaintenanceId: Int? = reminder.linkedMaintenanceId
                var linkedIncomeId: Int? = reminder.linkedIncomeId
                val effectiveDate = reminder.targetDateMillis ?: System.currentTimeMillis()
                val truckKm = dao.getTruckById(reminder.truckId)?.currentOdometerKm ?: 0L
                val effectiveKm = reminder.targetOdometerKm ?: truckKm

                if (isDiaria) {
                    // Diária é sempre lançada como RENDA, nunca como despesa
                    linkedExpenseId?.let { dao.deleteExpenseById(it) }
                    linkedMaintenanceId?.let { dao.deleteMaintenanceRecordById(it) }
                    linkedExpenseId = null
                    linkedMaintenanceId = null
                    if (reminder.amount > 0.0 && (linkedIncomeId == null || dao.getIncomeById(linkedIncomeId) == null)) {
                        linkedIncomeId = dao.insertIncome(
                            IncomeEntity(
                                truckId = reminder.truckId,
                                tripId = reminder.tripId,
                                amount = reminder.amount,
                                description = reminder.title,
                                dateMillis = effectiveDate,
                                odometerKm = reminder.targetOdometerKm,
                                categoryLabel = reminder.customTypeLabel.trim().ifBlank { "Diária" },
                                notes = reminder.notes
                            )
                        ).toInt()
                    }
                } else {
                    if (reminder.amount > 0.0) {
                        when (reminder.type) {
                            ReminderType.DESPESA, ReminderType.GERAL -> {
                                if (linkedExpenseId == null || dao.getExpenseById(linkedExpenseId) == null) {
                                    linkedExpenseId = dao.insertExpense(
                                        ExpenseEntity(
                                            truckId = reminder.truckId,
                                            tripId = reminder.tripId,
                                            category = ExpenseCategory.OUTROS,
                                            amount = reminder.amount,
                                            description = reminder.title,
                                            dateMillis = effectiveDate,
                                            odometerKm = reminder.targetOdometerKm,
                                            customCategoryLabel = reminder.customTypeLabel.trim().ifBlank { "Lembrete" }
                                        )
                                    ).toInt()
                                }
                            }
                            ReminderType.MANUTENCAO -> {
                                if (linkedMaintenanceId == null) {
                                    linkedMaintenanceId = dao.insertMaintenanceRecord(
                                        MaintenanceRecordEntity(
                                            truckId = reminder.truckId,
                                            tripId = reminder.tripId,
                                            planId = reminder.linkedPlanId,
                                            serviceTitle = reminder.title,
                                            odometerKm = effectiveKm,
                                            cost = reminder.amount,
                                            dateMillis = effectiveDate,
                                            notes = reminder.notes,
                                            categoryLabel = reminder.customTypeLabel.trim()
                                        )
                                    ).toInt()
                                }
                                // Also record matching MANUTENCAO expense so period/fleet financial summaries include it
                                // without showing in the Despesas tab or double-counting in TripFinancialSummary.
                                if (linkedExpenseId == null || dao.getExpenseById(linkedExpenseId) == null) {
                                    linkedExpenseId = dao.insertExpense(
                                        ExpenseEntity(
                                            truckId = reminder.truckId,
                                            tripId = reminder.tripId,
                                            category = ExpenseCategory.MANUTENCAO,
                                            amount = reminder.amount,
                                            description = reminder.title,
                                            dateMillis = effectiveDate,
                                            odometerKm = effectiveKm
                                        )
                                    ).toInt()
                                }
                            }
                            ReminderType.DIARIA -> Unit
                        }
                    }
                    // Advance linked preventive maintenance plan if applicable
                    reminder.linkedPlanId?.let { planId ->
                        advancePlanFromReminder(planId, effectiveKm)
                    }
                }
                dao.updateReminder(
                    reminder.copy(
                        type = if (isDiaria) ReminderType.DIARIA else reminder.type,
                        isCompleted = true,
                        linkedExpenseId = linkedExpenseId,
                        linkedMaintenanceId = linkedMaintenanceId,
                        linkedIncomeId = linkedIncomeId
                    )
                )
            } else {
                reminder.linkedExpenseId?.let { dao.deleteExpenseById(it) }
                reminder.linkedMaintenanceId?.let { dao.deleteMaintenanceRecordById(it) }
                reminder.linkedIncomeId?.let { dao.deleteIncomeById(it) }
                dao.updateReminder(
                    reminder.copy(
                        isCompleted = false,
                        linkedExpenseId = null,
                        linkedMaintenanceId = null,
                        linkedIncomeId = null
                    )
                )
            }
        }
    }

    suspend fun revertExpenseToReminder(expense: ExpenseEntity): Boolean {
        return database.withTransaction {
            val reminder = dao.getReminderByLinkedExpenseId(expense.id) ?: return@withTransaction false
            reminder.linkedExpenseId?.let { dao.deleteExpenseById(it) }
            reminder.linkedMaintenanceId?.let { dao.deleteMaintenanceRecordById(it) }
            reminder.linkedIncomeId?.let { dao.deleteIncomeById(it) }
            dao.updateReminder(
                reminder.copy(
                    isCompleted = false,
                    linkedExpenseId = null,
                    linkedMaintenanceId = null,
                    linkedIncomeId = null
                )
            )
            true
        }
    }

    suspend fun revertMaintenanceToReminder(record: MaintenanceRecordEntity): Boolean {
        return database.withTransaction {
            val reminder = dao.getReminderByLinkedMaintenanceId(record.id) ?: return@withTransaction false
            reminder.linkedExpenseId?.let { dao.deleteExpenseById(it) }
            reminder.linkedMaintenanceId?.let { dao.deleteMaintenanceRecordById(it) }
            reminder.linkedIncomeId?.let { dao.deleteIncomeById(it) }
            dao.updateReminder(
                reminder.copy(
                    isCompleted = false,
                    linkedExpenseId = null,
                    linkedMaintenanceId = null,
                    linkedIncomeId = null
                )
            )
            true
        }
    }

    suspend fun revertIncomeToReminder(income: IncomeEntity): Boolean {
        return database.withTransaction {
            val reminder = dao.getReminderByLinkedIncomeId(income.id) ?: return@withTransaction false
            reminder.linkedExpenseId?.let { dao.deleteExpenseById(it) }
            reminder.linkedMaintenanceId?.let { dao.deleteMaintenanceRecordById(it) }
            reminder.linkedIncomeId?.let { dao.deleteIncomeById(it) }
            dao.updateReminder(
                reminder.copy(
                    isCompleted = false,
                    linkedExpenseId = null,
                    linkedMaintenanceId = null,
                    linkedIncomeId = null
                )
            )
            true
        }
    }

    private fun isDiariaReminder(reminder: ReminderEntity): Boolean {
        if (reminder.type == ReminderType.DIARIA) return true
        val normalized = reminder.customTypeLabel.trim().lowercase()
        return normalized == "diária" || normalized == "diaria"
    }

    private suspend fun syncPlanReminder(plan: MaintenancePlanEntity) {
        val existing = dao.getReminderByLinkedPlanId(plan.id)
        val reminder = if (existing != null) {
            existing.copy(
                truckId = plan.truckId,
                type = ReminderType.MANUTENCAO,
                title = plan.title,
                notes = plan.notes,
                targetDateMillis = plan.dueDateMillis,
                targetOdometerKm = plan.nextDueKm,
                kmToGo = plan.intervalKm,
                amount = plan.estimatedCost,
                isCompleted = false,
                customTypeLabel = existing.customTypeLabel.ifBlank { "Plano Preventivo" }
            )
        } else {
            ReminderEntity(
                truckId = plan.truckId,
                tripId = null,
                type = ReminderType.MANUTENCAO,
                title = plan.title,
                notes = plan.notes,
                targetDateMillis = plan.dueDateMillis,
                targetOdometerKm = plan.nextDueKm,
                kmToGo = plan.intervalKm,
                isCompleted = false,
                amount = plan.estimatedCost,
                linkedPlanId = plan.id,
                customTypeLabel = "Plano Preventivo"
            )
        }
        if (existing != null) {
            dao.updateReminder(reminder)
        } else {
            dao.insertReminder(reminder)
        }
    }

    private suspend fun updatePlanFromReminder(planId: Int, reminder: ReminderEntity) {
        val sqlDb = database.openHelper.writableDatabase
        sqlDb.execSQL(
            """
            UPDATE maintenance_plans
            SET title = ?, notes = ?, estimatedCost = ?, dueDateMillis = ?,
                intervalKm = COALESCE(?, intervalKm)
            WHERE id = ?
            """.trimIndent(),
            arrayOf<Any?>(
                reminder.title,
                reminder.notes,
                reminder.amount,
                reminder.targetDateMillis,
                reminder.kmToGo?.takeIf { it > 0L },
                planId
            )
        )
    }

    private suspend fun advancePlanFromReminder(planId: Int, completedKm: Long) {
        if (completedKm <= 0L) return
        val sqlDb = database.openHelper.writableDatabase
        sqlDb.execSQL(
            """
            UPDATE maintenance_plans
            SET lastDoneKm = CASE WHEN ? > lastDoneKm THEN ? ELSE lastDoneKm END
            WHERE id = ?
            """.trimIndent(),
            arrayOf<Any?>(completedKm, completedKm, planId)
        )
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        dao.deleteReminder(reminder)
    }

    suspend fun saveSavedReminderType(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertSavedReminderType(SavedReminderTypeEntity(name = trimmed))
        }
    }

    suspend fun updateSavedReminderType(item: SavedReminderTypeEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateSavedReminderType(item.copy(name = trimmed))
        }
    }

    suspend fun deleteSavedReminderType(item: SavedReminderTypeEntity) {
        dao.deleteSavedReminderType(item)
    }

    private suspend fun syncCommissionExpense(
        truckId: Int,
        tripId: Int,
        freightValue: Double,
        commissionPercent: Double,
        existingExpenseId: Int?,
        description: String,
        dateMillis: Long
    ): Int? {
        val safePercent = commissionPercent.coerceIn(0.0, 100.0)
        val commissionAmount = round((freightValue * (safePercent / 100.0)) * 100.0) / 100.0
        return if (commissionAmount > 0.0) {
            val existing = existingExpenseId?.let { dao.getExpenseById(it) }
            if (existing != null) {
                dao.updateExpense(
                    existing.copy(
                        truckId = truckId,
                        tripId = tripId,
                        category = ExpenseCategory.COMISSAO,
                        amount = commissionAmount,
                        description = description,
                        dateMillis = dateMillis
                    )
                )
                existing.id
            } else {
                dao.insertExpense(
                    ExpenseEntity(
                        truckId = truckId,
                        tripId = tripId,
                        category = ExpenseCategory.COMISSAO,
                        amount = commissionAmount,
                        description = description,
                        dateMillis = dateMillis
                    )
                ).toInt()
            }
        } else {
            existingExpenseId?.let { dao.deleteExpenseById(it) }
            null
        }
    }

    private suspend fun syncAutoTaxExpense(
        truckId: Int,
        tripId: Int,
        amount: Double,
        existingExpenseId: Int?,
        label: String,
        description: String,
        dateMillis: Long
    ): Int? {
        val safeAmount = round(amount.coerceAtLeast(0.0) * 100.0) / 100.0
        return if (safeAmount > 0.0) {
            val existing = existingExpenseId?.let { dao.getExpenseById(it) }
            if (existing != null) {
                dao.updateExpense(
                    existing.copy(
                        truckId = truckId,
                        tripId = tripId,
                        category = ExpenseCategory.OUTROS,
                        amount = safeAmount,
                        description = description,
                        dateMillis = dateMillis,
                        customCategoryLabel = label
                    )
                )
                existing.id
            } else {
                dao.insertExpense(
                    ExpenseEntity(
                        truckId = truckId,
                        tripId = tripId,
                        category = ExpenseCategory.OUTROS,
                        amount = safeAmount,
                        description = description,
                        dateMillis = dateMillis,
                        customCategoryLabel = label
                    )
                ).toInt()
            }
        } else {
            existingExpenseId?.let { dao.deleteExpenseById(it) }
            null
        }
    }

    suspend fun updateTruckAxleCount(truckId: Int, axleCount: Int) {
        val safeAxles = axleCount.coerceIn(2, 8)
        database.withTransaction {
            dao.updateTruckAxleCount(truckId, safeAxles)
            dao.deleteTirePositionsAboveAxle(truckId, safeAxles)
            dao.deleteWheelPositionsAboveAxle(truckId, safeAxles)
        }
    }

    suspend fun saveTirePosition(position: TirePositionEntity) {
        database.withTransaction {
            val existing = dao.getTirePosition(position.truckId, position.axleIndex, position.slotCode)
            val toSave = if (existing != null && position.id == 0) {
                position.copy(id = existing.id)
            } else {
                position
            }
            dao.upsertTirePosition(toSave)
            toSave.installedOdometerKm?.takeIf { it > 0L }?.let { km ->
                dao.bumpTruckOdometer(toSave.truckId, km)
            }
        }
    }

    suspend fun deleteTirePosition(truckId: Int, axleIndex: Int, slotCode: String) {
        dao.deleteTirePosition(truckId, axleIndex, slotCode)
    }

    suspend fun saveWheelPosition(position: WheelPositionEntity) {
        database.withTransaction {
            val existing = dao.getWheelPosition(position.truckId, position.axleIndex, position.slotCode)
            val toSave = if (existing != null && position.id == 0) {
                position.copy(id = existing.id)
            } else {
                position
            }
            dao.upsertWheelPosition(toSave)
            toSave.installedOdometerKm?.takeIf { it > 0L }?.let { km ->
                dao.bumpTruckOdometer(toSave.truckId, km)
            }
        }
    }

    suspend fun deleteWheelPosition(truckId: Int, axleIndex: Int, slotCode: String) {
        dao.deleteWheelPosition(truckId, axleIndex, slotCode)
    }

    suspend fun getTirePositionsSnapshot(truckId: Int): List<TirePositionEntity> =
        dao.getTirePositionsForTruck(truckId)

    suspend fun getWheelPositionsSnapshot(truckId: Int): List<WheelPositionEntity> =
        dao.getWheelPositionsForTruck(truckId)

    suspend fun getRemindersSnapshot(truckId: Int): List<ReminderEntity> =
        dao.getRemindersForTruck(truckId)

    suspend fun restoreTireAndWheelSnapshot(
        truckId: Int,
        tires: List<TirePositionEntity>,
        wheels: List<WheelPositionEntity>,
        reminders: List<ReminderEntity>? = null
    ) {
        database.withTransaction {
            dao.deleteTirePositionsForTruck(truckId)
            dao.deleteWheelPositionsForTruck(truckId)
            tires.forEach { dao.upsertTirePosition(it) }
            wheels.forEach { dao.upsertWheelPosition(it) }
            if (reminders != null) {
                dao.deleteRemindersForTruck(truckId)
                reminders.forEach { dao.insertReminder(it) }
            }
        }
    }

    suspend fun swapTirePositions(
        truckId: Int,
        firstAxle: Int,
        firstSlot: String,
        secondAxle: Int,
        secondSlot: String
    ) {
        if (firstAxle == secondAxle && firstSlot == secondSlot) return
        database.withTransaction {
            val first = dao.getTirePosition(truckId, firstAxle, firstSlot)
                ?: TirePositionEntity(truckId = truckId, axleIndex = firstAxle, slotCode = firstSlot)
            val second = dao.getTirePosition(truckId, secondAxle, secondSlot)
                ?: TirePositionEntity(truckId = truckId, axleIndex = secondAxle, slotCode = secondSlot)

            dao.upsertTirePosition(
                first.copy(
                    installedDateMillis = second.installedDateMillis,
                    installedOdometerKm = second.installedOdometerKm,
                    brandOrCode = second.brandOrCode,
                    notes = second.notes,
                    actionsJson = second.actionsJson
                )
            )
            dao.upsertTirePosition(
                second.copy(
                    installedDateMillis = first.installedDateMillis,
                    installedOdometerKm = first.installedOdometerKm,
                    brandOrCode = first.brandOrCode,
                    notes = first.notes,
                    actionsJson = first.actionsJson
                )
            )
        }
    }

    private fun formatPercentCompact(percent: Double): String {
        val safe = percent.coerceIn(0.0, 100.0)
        return if (safe % 1.0 == 0.0) safe.toInt().toString()
        else "%.1f".format(safe).replace(".", ",")
    }
}
