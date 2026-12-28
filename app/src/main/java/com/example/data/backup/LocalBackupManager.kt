package com.example.data.backup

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
import com.example.data.local.PlaceType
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupSummary(
    val truckCount: Int,
    val tripCount: Int,
    val expenseCount: Int,
    val maintenanceCount: Int,
    val reminderCount: Int
) {
    fun toShortText(): String =
        "$truckCount caminhão(ões), $tripCount viagem(ns), $expenseCount despesa(s), $maintenanceCount manutenção(ões)"
}

class LocalBackupManager(private val db: AppDatabase) {

    private val dao = db.fleetDao()

    suspend fun exportFullBackupJson(): Pair<String, BackupSummary> = withContext(Dispatchers.IO) {
        val trucks = dao.getAllTrucksOnce()
        val trips = dao.getAllTripsOnce()
        val freights = dao.getAllTripFreightsOnce()
        val expenses = dao.getAllExpensesOnce()
        val incomes = dao.getAllIncomesOnce()
        val expCats = dao.getAllCustomExpenseCategoriesOnce()
        val maintCats = dao.getAllCustomMaintenanceCategoriesOnce()
        val places = dao.getAllSavedPlacesOnce()
        val fuels = dao.getAllSavedFuelTypesOnce()
        val routes = dao.getAllSavedRoutesOnce()
        val clients = dao.getAllSavedClientsOnce()
        val cargos = dao.getAllSavedCargoTypesOnce()
        val plans = dao.getAllMaintenancePlansOnce()
        val records = dao.getAllMaintenanceRecordsOnce()
        val odoLogs = dao.getAllOdometerLogsOnce()
        val reminders = dao.getAllRemindersOnce()
        val reminderTypes = dao.getAllSavedReminderTypesOnce()
        val tires = dao.getAllTirePositionsOnce()
        val wheels = dao.getAllWheelPositionsOnce()

        val root = JSONObject().apply {
            put("schemaVersion", 14)
            put("exportedAtMillis", System.currentTimeMillis())
            put("trucks", trucks.toJsonArray(::truckToJson))
            put("trips", trips.toJsonArray(::tripToJson))
            put("tripFreights", freights.toJsonArray(::freightToJson))
            put("expenses", expenses.toJsonArray(::expenseToJson))
            put("incomes", incomes.toJsonArray(::incomeToJson))
            put("customExpenseCategories", expCats.toJsonArray { JSONObject().put("id", it.id).put("name", it.name) })
            put("customMaintenanceCategories", maintCats.toJsonArray { JSONObject().put("id", it.id).put("name", it.name) })
            put("savedPlaces", places.toJsonArray { JSONObject().put("id", it.id).put("name", it.name).put("type", it.type.name) })
            put("savedFuelTypes", fuels.toJsonArray { JSONObject().put("id", it.id).put("name", it.name) })
            put("savedRoutes", routes.toJsonArray { JSONObject().put("id", it.id).put("name", it.name) })
            put("savedClients", clients.toJsonArray { JSONObject().put("id", it.id).put("name", it.name) })
            put("savedCargoTypes", cargos.toJsonArray { JSONObject().put("id", it.id).put("name", it.name) })
            put("maintenancePlans", plans.toJsonArray(::planToJson))
            put("maintenanceRecords", records.toJsonArray(::recordToJson))
            put("odometerLogs", odoLogs.toJsonArray(::odoToJson))
            put("reminders", reminders.toJsonArray(::reminderToJson))
            put("savedReminderTypes", reminderTypes.toJsonArray { JSONObject().put("id", it.id).put("name", it.name) })
            put("tirePositions", tires.toJsonArray(::tireToJson))
            put("wheelPositions", wheels.toJsonArray(::wheelToJson))
        }
        val summary = BackupSummary(
            truckCount = trucks.size,
            tripCount = trips.size,
            expenseCount = expenses.size,
            maintenanceCount = records.size,
            reminderCount = reminders.size
        )
        root.toString() to summary
    }

    suspend fun importFullBackupJson(jsonString: String): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonString)
            val trucks = root.optJSONArray("trucks").toList(::jsonToTruck)
            val trips = root.optJSONArray("trips").toList(::jsonToTrip)
            val freights = root.optJSONArray("tripFreights").toList(::jsonToFreight)
            val expenses = root.optJSONArray("expenses").toList(::jsonToExpense)
            val incomes = root.optJSONArray("incomes").toList(::jsonToIncome)
            val expCats = root.optJSONArray("customExpenseCategories").toList { o ->
                CustomExpenseCategoryEntity(id = o.optInt("id", 0), name = o.optString("name", ""))
            }
            val maintCats = root.optJSONArray("customMaintenanceCategories").toList { o ->
                CustomMaintenanceCategoryEntity(id = o.optInt("id", 0), name = o.optString("name", ""))
            }
            val places = root.optJSONArray("savedPlaces").toList { o ->
                val type = runCatching { PlaceType.valueOf(o.optString("type", PlaceType.OUTROS.name)) }
                    .getOrDefault(PlaceType.OUTROS)
                SavedPlaceEntity(id = o.optInt("id", 0), name = o.optString("name", ""), type = type)
            }
            val fuels = root.optJSONArray("savedFuelTypes").toList { o ->
                SavedFuelTypeEntity(id = o.optInt("id", 0), name = o.optString("name", ""))
            }
            val routes = root.optJSONArray("savedRoutes").toList { o ->
                SavedRouteEntity(id = o.optInt("id", 0), name = o.optString("name", ""))
            }
            val clients = root.optJSONArray("savedClients").toList { o ->
                SavedClientEntity(id = o.optInt("id", 0), name = o.optString("name", ""))
            }
            val cargos = root.optJSONArray("savedCargoTypes").toList { o ->
                SavedCargoTypeEntity(id = o.optInt("id", 0), name = o.optString("name", ""))
            }
            val plans = root.optJSONArray("maintenancePlans").toList(::jsonToPlan)
            val records = root.optJSONArray("maintenanceRecords").toList(::jsonToRecord)
            val odoLogs = root.optJSONArray("odometerLogs").toList(::jsonToOdo)
            val reminders = root.optJSONArray("reminders").toList(::jsonToReminder)
            val reminderTypes = root.optJSONArray("savedReminderTypes").toList { o ->
                SavedReminderTypeEntity(id = o.optInt("id", 0), name = o.optString("name", ""))
            }
            val tires = root.optJSONArray("tirePositions").toList(::jsonToTire)
            val wheels = root.optJSONArray("wheelPositions").toList(::jsonToWheel)

            db.withTransaction {
                dao.clearWheelPositions()
                dao.clearTirePositions()
                dao.clearReminders()
                dao.clearOdometerLogs()
                dao.clearMaintenanceRecords()
                dao.clearMaintenancePlans()
                dao.clearIncomes()
                dao.clearExpenses()
                dao.clearTripFreights()
                dao.clearTrips()
                dao.clearTrucks()
                dao.clearCustomExpenseCategories()
                dao.clearCustomMaintenanceCategories()
                dao.clearSavedPlaces()
                dao.clearSavedFuelTypes()
                dao.clearSavedRoutes()
                dao.clearSavedClients()
                dao.clearSavedCargoTypes()
                dao.clearSavedReminderTypes()

                trucks.forEach { dao.insertTruck(it) }
                trips.forEach { dao.insertTrip(it) }
                freights.forEach { dao.insertTripFreight(it) }
                expenses.forEach { dao.insertExpense(it) }
                incomes.forEach { dao.insertIncome(it) }
                expCats.filter { it.name.isNotBlank() }.forEach { dao.insertCustomExpenseCategory(it) }
                maintCats.filter { it.name.isNotBlank() }.forEach { dao.insertCustomMaintenanceCategory(it) }
                places.filter { it.name.isNotBlank() }.forEach { dao.insertSavedPlace(it) }
                fuels.filter { it.name.isNotBlank() }.forEach { dao.insertSavedFuelType(it) }
                routes.filter { it.name.isNotBlank() }.forEach { dao.insertSavedRoute(it) }
                clients.filter { it.name.isNotBlank() }.forEach { dao.insertSavedClient(it) }
                cargos.filter { it.name.isNotBlank() }.forEach { dao.insertSavedCargoType(it) }
                plans.forEach { dao.insertMaintenancePlan(it) }
                records.forEach { dao.insertMaintenanceRecord(it) }
                odoLogs.forEach { dao.insertOdometerLog(it) }
                reminders.forEach { dao.insertReminder(it) }
                reminderTypes.filter { it.name.isNotBlank() }.forEach { dao.insertSavedReminderType(it) }
                tires.forEach { dao.upsertTirePosition(it) }
                wheels.forEach { dao.upsertWheelPosition(it) }
            }

            BackupSummary(
                truckCount = trucks.size,
                tripCount = trips.size,
                expenseCount = expenses.size,
                maintenanceCount = records.size,
                reminderCount = reminders.size
            )
        }
    }

    fun truckToJson(t: TruckEntity): JSONObject = JSONObject().apply {
        put("id", t.id)
        put("name", t.name)
        put("plate", t.plate)
        put("brand", t.brand)
        put("year", t.year)
        put("currentOdometerKm", t.currentOdometerKm)
        put("targetKmPerLiter", t.targetKmPerLiter)
        put("status", t.status.name)
        put("notes", t.notes)
        put("createdAtMillis", t.createdAtMillis)
        put("driverName", t.driverName)
        put("defaultCommissionPercent", t.defaultCommissionPercent)
        put("axleCount", t.axleCount)
        put("initialOdometerKm", t.initialOdometerKm)
        put("driverLogin", t.driverLogin)
        put("driverPasswordHash", t.driverPasswordHash)
        put("cloudShareId", t.cloudShareId)
    }

    fun jsonToTruck(o: JSONObject): TruckEntity = TruckEntity(
        id = o.optInt("id", 0),
        name = o.optString("name", ""),
        plate = o.optString("plate", "").uppercase(),
        brand = o.optString("brand", ""),
        year = o.optInt("year", 2020),
        currentOdometerKm = o.optLong("currentOdometerKm", 0L),
        targetKmPerLiter = o.optDouble("targetKmPerLiter", 2.5),
        status = runCatching { TruckStatus.valueOf(o.optString("status", TruckStatus.DISPONIVEL.name)) }
            .getOrDefault(TruckStatus.DISPONIVEL),
        notes = o.optString("notes", ""),
        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
        driverName = o.optString("driverName", ""),
        defaultCommissionPercent = o.optDouble("defaultCommissionPercent", 0.0),
        axleCount = o.optInt("axleCount", 3).coerceIn(2, 9),
        initialOdometerKm = o.optLong("initialOdometerKm", 0L),
        driverLogin = o.optString("driverLogin", ""),
        driverPasswordHash = o.optString("driverPasswordHash", ""),
        cloudShareId = o.optString("cloudShareId", "")
    )

    private fun tripToJson(t: TripEntity): JSONObject = JSONObject().apply {
        put("id", t.id)
        put("truckId", t.truckId)
        put("origin", t.origin)
        put("destination", t.destination)
        put("clientName", t.clientName)
        put("cargoType", t.cargoType)
        put("cargoWeightTons", t.cargoWeightTons)
        put("freightValue", t.freightValue)
        put("odometerStartKm", t.odometerStartKm)
        putOptLong("odometerEndKm", t.odometerEndKm)
        put("startDateMillis", t.startDateMillis)
        putOptLong("endDateMillis", t.endDateMillis)
        put("status", t.status.name)
        put("notes", t.notes)
        put("advanceAmount", t.advanceAmount)
        put("advanceReceived", t.advanceReceived)
        put("balanceReceived", t.balanceReceived)
        putOptLong("balanceDueDateMillis", t.balanceDueDateMillis)
        put("balanceReminderNote", t.balanceReminderNote)
        put("direction", t.direction.name)
        put("commissionPercent", t.commissionPercent)
        putOptInt("commissionExpenseId", t.commissionExpenseId)
        put("inssAmount", t.inssAmount)
        put("sestSenatAmount", t.sestSenatAmount)
        put("irrfAmount", t.irrfAmount)
        putOptInt("inssExpenseId", t.inssExpenseId)
        putOptInt("sestSenatExpenseId", t.sestSenatExpenseId)
        putOptInt("irrfExpenseId", t.irrfExpenseId)
        put("createdByRole", t.createdByRole)
    }

    private fun jsonToTrip(o: JSONObject): TripEntity = TripEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        origin = o.optString("origin", ""),
        destination = o.optString("destination", ""),
        clientName = o.optString("clientName", ""),
        cargoType = o.optString("cargoType", ""),
        cargoWeightTons = o.optDouble("cargoWeightTons", 0.0),
        freightValue = o.optDouble("freightValue", 0.0),
        odometerStartKm = o.optLong("odometerStartKm", 0L),
        odometerEndKm = o.optNullableLong("odometerEndKm"),
        startDateMillis = o.optLong("startDateMillis", System.currentTimeMillis()),
        endDateMillis = o.optNullableLong("endDateMillis"),
        status = runCatching { TripStatus.valueOf(o.optString("status", TripStatus.EM_ANDAMENTO.name)) }
            .getOrDefault(TripStatus.EM_ANDAMENTO),
        notes = o.optString("notes", ""),
        advanceAmount = o.optDouble("advanceAmount", 0.0),
        advanceReceived = o.optBoolean("advanceReceived", false),
        balanceReceived = o.optBoolean("balanceReceived", false),
        balanceDueDateMillis = o.optNullableLong("balanceDueDateMillis"),
        balanceReminderNote = o.optString("balanceReminderNote", ""),
        direction = runCatching { FreightDirection.valueOf(o.optString("direction", FreightDirection.IDA.name)) }
            .getOrDefault(FreightDirection.IDA),
        commissionPercent = o.optDouble("commissionPercent", 0.0),
        commissionExpenseId = o.optNullableInt("commissionExpenseId"),
        inssAmount = o.optDouble("inssAmount", 0.0),
        sestSenatAmount = o.optDouble("sestSenatAmount", 0.0),
        irrfAmount = o.optDouble("irrfAmount", 0.0),
        inssExpenseId = o.optNullableInt("inssExpenseId"),
        sestSenatExpenseId = o.optNullableInt("sestSenatExpenseId"),
        irrfExpenseId = o.optNullableInt("irrfExpenseId"),
        createdByRole = o.optString("createdByRole", "COMPANY").ifBlank { "COMPANY" }
    )

    private fun freightToJson(f: TripFreightEntity): JSONObject = JSONObject().apply {
        put("id", f.id)
        put("tripId", f.tripId)
        put("origin", f.origin)
        put("destination", f.destination)
        put("direction", f.direction.name)
        put("clientName", f.clientName)
        put("cargoType", f.cargoType)
        put("cargoWeightTons", f.cargoWeightTons)
        put("freightValue", f.freightValue)
        put("advanceAmount", f.advanceAmount)
        put("advanceReceived", f.advanceReceived)
        put("balanceReceived", f.balanceReceived)
        putOptLong("balanceDueDateMillis", f.balanceDueDateMillis)
        put("balanceReminderNote", f.balanceReminderNote)
        put("notes", f.notes)
        put("commissionPercent", f.commissionPercent)
        putOptInt("commissionExpenseId", f.commissionExpenseId)
        putOptLong("odometerKm", f.odometerKm)
        putOptLong("dateMillis", f.dateMillis)
        put("inssAmount", f.inssAmount)
        put("sestSenatAmount", f.sestSenatAmount)
        put("irrfAmount", f.irrfAmount)
        putOptInt("inssExpenseId", f.inssExpenseId)
        putOptInt("sestSenatExpenseId", f.sestSenatExpenseId)
        putOptInt("irrfExpenseId", f.irrfExpenseId)
        put("createdByRole", f.createdByRole)
    }

    private fun jsonToFreight(o: JSONObject): TripFreightEntity = TripFreightEntity(
        id = o.optInt("id", 0),
        tripId = o.optInt("tripId", 0),
        origin = o.optString("origin", ""),
        destination = o.optString("destination", ""),
        direction = runCatching { FreightDirection.valueOf(o.optString("direction", FreightDirection.VOLTA.name)) }
            .getOrDefault(FreightDirection.VOLTA),
        clientName = o.optString("clientName", ""),
        cargoType = o.optString("cargoType", ""),
        cargoWeightTons = o.optDouble("cargoWeightTons", 0.0),
        freightValue = o.optDouble("freightValue", 0.0),
        advanceAmount = o.optDouble("advanceAmount", 0.0),
        advanceReceived = o.optBoolean("advanceReceived", false),
        balanceReceived = o.optBoolean("balanceReceived", false),
        balanceDueDateMillis = o.optNullableLong("balanceDueDateMillis"),
        balanceReminderNote = o.optString("balanceReminderNote", ""),
        notes = o.optString("notes", ""),
        commissionPercent = o.optDouble("commissionPercent", 0.0),
        commissionExpenseId = o.optNullableInt("commissionExpenseId"),
        odometerKm = o.optNullableLong("odometerKm"),
        dateMillis = o.optNullableLong("dateMillis"),
        inssAmount = o.optDouble("inssAmount", 0.0),
        sestSenatAmount = o.optDouble("sestSenatAmount", 0.0),
        irrfAmount = o.optDouble("irrfAmount", 0.0),
        inssExpenseId = o.optNullableInt("inssExpenseId"),
        sestSenatExpenseId = o.optNullableInt("sestSenatExpenseId"),
        irrfExpenseId = o.optNullableInt("irrfExpenseId"),
        createdByRole = o.optString("createdByRole", "COMPANY").ifBlank { "COMPANY" }
    )

    private fun expenseToJson(e: ExpenseEntity): JSONObject = JSONObject().apply {
        put("id", e.id)
        put("truckId", e.truckId)
        putOptInt("tripId", e.tripId)
        put("category", e.category.name)
        put("amount", e.amount)
        put("description", e.description)
        put("dateMillis", e.dateMillis)
        if (e.liters != null) put("liters", e.liters)
        putOptLong("odometerKm", e.odometerKm)
        put("customCategoryLabel", e.customCategoryLabel)
        put("fuelEntriesJson", e.fuelEntriesJson)
        put("notes", e.notes)
        put("createdByRole", e.createdByRole)
    }

    private fun jsonToExpense(o: JSONObject): ExpenseEntity = ExpenseEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        tripId = o.optNullableInt("tripId"),
        category = runCatching { ExpenseCategory.valueOf(o.optString("category", ExpenseCategory.OUTROS.name)) }
            .getOrDefault(ExpenseCategory.OUTROS),
        amount = o.optDouble("amount", 0.0),
        description = o.optString("description", ""),
        dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
        liters = if (o.has("liters") && !o.isNull("liters")) o.optDouble("liters") else null,
        odometerKm = o.optNullableLong("odometerKm"),
        customCategoryLabel = o.optString("customCategoryLabel", ""),
        fuelEntriesJson = o.optString("fuelEntriesJson", ""),
        notes = o.optString("notes", ""),
        createdByRole = o.optString("createdByRole", "COMPANY").ifBlank { "COMPANY" }
    )

    private fun incomeToJson(i: IncomeEntity): JSONObject = JSONObject().apply {
        put("id", i.id)
        put("truckId", i.truckId)
        putOptInt("tripId", i.tripId)
        put("amount", i.amount)
        put("description", i.description)
        put("dateMillis", i.dateMillis)
        putOptLong("odometerKm", i.odometerKm)
        put("categoryLabel", i.categoryLabel)
        put("notes", i.notes)
        put("createdByRole", i.createdByRole)
    }

    private fun jsonToIncome(o: JSONObject): IncomeEntity = IncomeEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        tripId = o.optNullableInt("tripId"),
        amount = o.optDouble("amount", 0.0),
        description = o.optString("description", ""),
        dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
        odometerKm = o.optNullableLong("odometerKm"),
        categoryLabel = o.optString("categoryLabel", "Diária"),
        notes = o.optString("notes", ""),
        createdByRole = o.optString("createdByRole", "COMPANY").ifBlank { "COMPANY" }
    )

    private fun planToJson(p: MaintenancePlanEntity): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("truckId", p.truckId)
        put("title", p.title)
        put("intervalKm", p.intervalKm)
        put("lastDoneKm", p.lastDoneKm)
        put("estimatedCost", p.estimatedCost)
        put("notes", p.notes)
        putOptLong("dueDateMillis", p.dueDateMillis)
        put("createdByRole", p.createdByRole)
    }

    private fun jsonToPlan(o: JSONObject): MaintenancePlanEntity = MaintenancePlanEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        title = o.optString("title", ""),
        intervalKm = o.optLong("intervalKm", 10000L),
        lastDoneKm = o.optLong("lastDoneKm", 0L),
        estimatedCost = o.optDouble("estimatedCost", 0.0),
        notes = o.optString("notes", ""),
        dueDateMillis = o.optNullableLong("dueDateMillis"),
        createdByRole = o.optString("createdByRole", "COMPANY").ifBlank { "COMPANY" }
    )

    private fun recordToJson(r: MaintenanceRecordEntity): JSONObject = JSONObject().apply {
        put("id", r.id)
        put("truckId", r.truckId)
        putOptInt("tripId", r.tripId)
        putOptInt("planId", r.planId)
        put("serviceTitle", r.serviceTitle)
        put("odometerKm", r.odometerKm)
        put("cost", r.cost)
        put("workshop", r.workshop)
        put("dateMillis", r.dateMillis)
        put("notes", r.notes)
        put("categoryLabel", r.categoryLabel)
        put("createdByRole", r.createdByRole)
    }

    private fun jsonToRecord(o: JSONObject): MaintenanceRecordEntity = MaintenanceRecordEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        tripId = o.optNullableInt("tripId"),
        planId = o.optNullableInt("planId"),
        serviceTitle = o.optString("serviceTitle", ""),
        odometerKm = o.optLong("odometerKm", 0L),
        cost = o.optDouble("cost", 0.0),
        workshop = o.optString("workshop", ""),
        dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
        notes = o.optString("notes", ""),
        categoryLabel = o.optString("categoryLabel", ""),
        createdByRole = o.optString("createdByRole", "COMPANY").ifBlank { "COMPANY" }
    )

    private fun odoToJson(l: OdometerLogEntity): JSONObject = JSONObject().apply {
        put("id", l.id)
        put("truckId", l.truckId)
        put("odometerKm", l.odometerKm)
        put("dateMillis", l.dateMillis)
        put("source", l.source)
    }

    private fun jsonToOdo(o: JSONObject): OdometerLogEntity = OdometerLogEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        odometerKm = o.optLong("odometerKm", 0L),
        dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
        source = o.optString("source", "")
    )

    private fun reminderToJson(r: ReminderEntity): JSONObject = JSONObject().apply {
        put("id", r.id)
        put("truckId", r.truckId)
        putOptInt("tripId", r.tripId)
        put("type", r.type.name)
        put("title", r.title)
        put("notes", r.notes)
        putOptLong("targetDateMillis", r.targetDateMillis)
        putOptLong("targetOdometerKm", r.targetOdometerKm)
        put("isCompleted", r.isCompleted)
        put("createdAtMillis", r.createdAtMillis)
        put("amount", r.amount)
        putOptInt("linkedExpenseId", r.linkedExpenseId)
        putOptInt("linkedMaintenanceId", r.linkedMaintenanceId)
        putOptInt("linkedIncomeId", r.linkedIncomeId)
        putOptInt("linkedPlanId", r.linkedPlanId)
        putOptLong("kmToGo", r.kmToGo)
        put("customTypeLabel", r.customTypeLabel)
        put("createdByRole", r.createdByRole)
    }

    private fun jsonToReminder(o: JSONObject): ReminderEntity = ReminderEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        tripId = o.optNullableInt("tripId"),
        type = runCatching { ReminderType.valueOf(o.optString("type", ReminderType.GERAL.name)) }
            .getOrDefault(ReminderType.GERAL),
        title = o.optString("title", ""),
        notes = o.optString("notes", ""),
        targetDateMillis = o.optNullableLong("targetDateMillis"),
        targetOdometerKm = o.optNullableLong("targetOdometerKm"),
        isCompleted = o.optBoolean("isCompleted", false),
        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
        amount = o.optDouble("amount", 0.0),
        linkedExpenseId = o.optNullableInt("linkedExpenseId"),
        linkedMaintenanceId = o.optNullableInt("linkedMaintenanceId"),
        linkedIncomeId = o.optNullableInt("linkedIncomeId"),
        linkedPlanId = o.optNullableInt("linkedPlanId"),
        kmToGo = o.optNullableLong("kmToGo"),
        customTypeLabel = o.optString("customTypeLabel", ""),
        createdByRole = o.optString("createdByRole", "COMPANY").ifBlank { "COMPANY" }
    )

    private fun tireToJson(t: TirePositionEntity): JSONObject = JSONObject().apply {
        put("id", t.id)
        put("truckId", t.truckId)
        put("axleIndex", t.axleIndex)
        put("slotCode", t.slotCode)
        putOptLong("installedDateMillis", t.installedDateMillis)
        putOptLong("installedOdometerKm", t.installedOdometerKm)
        put("brandOrCode", t.brandOrCode)
        put("notes", t.notes)
        put("actionsJson", t.actionsJson)
    }

    private fun jsonToTire(o: JSONObject): TirePositionEntity = TirePositionEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        axleIndex = o.optInt("axleIndex", 0),
        slotCode = o.optString("slotCode", "E"),
        installedDateMillis = o.optNullableLong("installedDateMillis"),
        installedOdometerKm = o.optNullableLong("installedOdometerKm"),
        brandOrCode = o.optString("brandOrCode", ""),
        notes = o.optString("notes", ""),
        actionsJson = o.optString("actionsJson", "")
    )

    private fun wheelToJson(w: WheelPositionEntity): JSONObject = JSONObject().apply {
        put("id", w.id)
        put("truckId", w.truckId)
        put("axleIndex", w.axleIndex)
        put("slotCode", w.slotCode)
        putOptLong("installedDateMillis", w.installedDateMillis)
        putOptLong("installedOdometerKm", w.installedOdometerKm)
        put("brandOrCode", w.brandOrCode)
        put("notes", w.notes)
        put("actionsJson", w.actionsJson)
    }

    private fun jsonToWheel(o: JSONObject): WheelPositionEntity = WheelPositionEntity(
        id = o.optInt("id", 0),
        truckId = o.optInt("truckId", 0),
        axleIndex = o.optInt("axleIndex", 0),
        slotCode = o.optString("slotCode", "E"),
        installedDateMillis = o.optNullableLong("installedDateMillis"),
        installedOdometerKm = o.optNullableLong("installedOdometerKm"),
        brandOrCode = o.optString("brandOrCode", ""),
        notes = o.optString("notes", ""),
        actionsJson = o.optString("actionsJson", "")
    )

    private inline fun <T> List<T>.toJsonArray(mapper: (T) -> JSONObject): JSONArray {
        val arr = JSONArray()
        forEach { arr.put(mapper(it)) }
        return arr
    }

    private inline fun <T> JSONArray?.toList(mapper: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                optJSONObject(i)?.let { add(mapper(it)) }
            }
        }
    }

    private fun JSONObject.putOptLong(key: String, value: Long?) {
        if (value != null) put(key, value)
    }

    private fun JSONObject.putOptInt(key: String, value: Int?) {
        if (value != null) put(key, value)
    }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (has(key) && !isNull(key)) optLong(key) else null

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (has(key) && !isNull(key)) optInt(key) else null
}
