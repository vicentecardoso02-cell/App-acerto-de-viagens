package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.LocalBackupManager
import com.example.data.local.AppDatabase
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.TripEntity
import com.example.data.local.TripFreightEntity
import com.example.data.local.TripStatus
import com.example.data.local.TruckEntity
import com.example.data.model.TripFinancialSummary
import com.example.data.local.AccountMode
import com.example.data.local.UserProfile
import com.example.ui.components.ProfileSettingsDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MaintenanceScreen
import com.example.ui.screens.TripsExpensesScreen
import com.example.ui.theme.FrotaCargaTheme
import com.example.ui.viewmodel.FleetUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DriverRestrictionsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun entitiesExposeIsDriverCreatedFlagAccurately() {
        val companyTrip = TripEntity(
            truckId = 1,
            origin = "SP",
            destination = "RJ",
            clientName = "C1",
            cargoType = "Seca",
            freightValue = 1000.0,
            odometerStartKm = 1000L,
            startDateMillis = 1L
        )
        val driverTrip = companyTrip.copy(createdByRole = "DRIVER")
        assertFalse(companyTrip.isDriverCreated)
        assertTrue(driverTrip.isDriverCreated)

        val driverFreight = TripFreightEntity(
            tripId = 1, origin = "RJ", destination = "SP", freightValue = 500.0, createdByRole = "driver"
        )
        assertTrue(driverFreight.isDriverCreated)

        val companyExpense = ExpenseEntity(
            truckId = 1, category = ExpenseCategory.COMBUSTIVEL, amount = 200.0, description = "Diesel", dateMillis = 1L
        )
        val driverExpense = companyExpense.copy(createdByRole = "DRIVER")
        assertFalse(companyExpense.isDriverCreated)
        assertTrue(driverExpense.isDriverCreated)

        val driverPlan = MaintenancePlanEntity(
            truckId = 1, title = "Óleo", intervalKm = 10000L, lastDoneKm = 0L, createdByRole = "DRIVER"
        )
        assertTrue(driverPlan.isDriverCreated)

        val driverRecord = MaintenanceRecordEntity(
            truckId = 1, serviceTitle = "Troca", odometerKm = 1000L, cost = 150.0, workshop = "Oficina", dateMillis = 1L, createdByRole = "DRIVER"
        )
        assertTrue(driverRecord.isDriverCreated)

        val driverReminder = ReminderEntity(truckId = 1, title = "Revisão", createdByRole = "DRIVER")
        assertTrue(driverReminder.isDriverCreated)

        val driverIncome = IncomeEntity(truckId = 1, amount = 300.0, description = "Extra", dateMillis = 1L, createdByRole = "DRIVER")
        assertTrue(driverIncome.isDriverCreated)
    }

    @Test
    fun backupRoundTripPreservesCreatedByRole() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val sourceDb = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val targetDb = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = sourceDb.fleetDao()
            val truckId = dao.insertTruck(
                TruckEntity(name = "FH 540", plate = "ABC1D23", brand = "Volvo", year = 2024, currentOdometerKm = 10000L)
            ).toInt()
            val tripId = dao.insertTrip(
                TripEntity(
                    truckId = truckId,
                    origin = "SP",
                    destination = "BH",
                    clientName = "Acme",
                    cargoType = "Grãos",
                    freightValue = 5000.0,
                    odometerStartKm = 10000L,
                    startDateMillis = 1000L,
                    createdByRole = "COMPANY"
                )
            ).toInt()
            dao.insertTripFreight(
                TripFreightEntity(
                    tripId = tripId,
                    origin = "BH",
                    destination = "SP",
                    freightValue = 3000.0,
                    createdByRole = "COMPANY"
                )
            )
            dao.insertExpense(
                ExpenseEntity(
                    truckId = truckId,
                    tripId = tripId,
                    category = ExpenseCategory.COMBUSTIVEL,
                    amount = 800.0,
                    description = "Diesel motorista",
                    dateMillis = 2000L,
                    createdByRole = "DRIVER"
                )
            )
            dao.insertExpense(
                ExpenseEntity(
                    truckId = truckId,
                    tripId = tripId,
                    category = ExpenseCategory.PEDAGIO,
                    amount = 120.0,
                    description = "Pedágio empresa",
                    dateMillis = 2100L,
                    createdByRole = "COMPANY"
                )
            )
            dao.insertMaintenancePlan(
                MaintenancePlanEntity(
                    truckId = truckId,
                    title = "Filtro",
                    intervalKm = 20000L,
                    lastDoneKm = 0L,
                    createdByRole = "DRIVER"
                )
            )
            dao.insertMaintenanceRecord(
                MaintenanceRecordEntity(
                    truckId = truckId,
                    tripId = tripId,
                    serviceTitle = "Alinhamento",
                    odometerKm = 10100L,
                    cost = 250.0,
                    workshop = "Auto",
                    dateMillis = 2200L,
                    createdByRole = "DRIVER"
                )
            )
            dao.insertReminder(
                ReminderEntity(
                    truckId = truckId,
                    title = "Calibrar",
                    createdByRole = "DRIVER"
                )
            )
            dao.insertIncome(
                IncomeEntity(
                    truckId = truckId,
                    tripId = tripId,
                    amount = 400.0,
                    description = "Estadia",
                    dateMillis = 2300L,
                    createdByRole = "DRIVER"
                )
            )

            val (json, _) = LocalBackupManager(sourceDb).exportFullBackupJson()
            val result = LocalBackupManager(targetDb).importFullBackupJson(json)
            assertTrue(result.isSuccess)

            val tDao = targetDb.fleetDao()
            val expenses = tDao.getAllExpensesOnce()
            assertEquals("DRIVER", expenses.first { it.description == "Diesel motorista" }.createdByRole)
            assertEquals("COMPANY", expenses.first { it.description == "Pedágio empresa" }.createdByRole)
            assertEquals("COMPANY", tDao.getAllTripsOnce().first().createdByRole)
            assertEquals("DRIVER", tDao.getAllMaintenancePlansOnce().first().createdByRole)
            assertEquals("DRIVER", tDao.getAllMaintenanceRecordsOnce().first().createdByRole)
            assertEquals("DRIVER", tDao.getAllRemindersOnce().first().createdByRole)
            assertEquals("DRIVER", tDao.getAllIncomesOnce().first().createdByRole)
        } finally {
            sourceDb.close()
            targetDb.close()
        }
    }

    @Test
    fun profileDialogInDriverModeShowsOnlyAssignedTruck() {
        val truck1 = TruckEntity(id = 1, name = "Volvo FH", plate = "ABC1D23", brand = "Volvo", year = 2023, currentOdometerKm = 1000L)
        val truck2 = TruckEntity(id = 2, name = "Scania R450", plate = "XYZ9K88", brand = "Scania", year = 2024, currentOdometerKm = 2000L)
        val driverProfile = UserProfile(
            name = "João",
            company = "Transp X",
            defaultPlate = "ABC1D23",
            accountMode = AccountMode.DRIVER
        )

        composeRule.setContent {
            FrotaCargaTheme {
                ProfileSettingsDialog(
                    initialProfile = driverProfile,
                    trucks = listOf(truck1, truck2),
                    accountMode = AccountMode.DRIVER,
                    onAddTruck = {},
                    onEditTruck = {},
                    onDeleteTruck = {},
                    onDismiss = {},
                    onSave = {}
                )
            }
        }

        composeRule.onNodeWithText("Volvo FH").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Scania R450").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Todas (2)").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Todas (1)").fetchSemanticsNodes().size)
    }

    @Test
    fun dashboardInDriverModeHidesFreightCreationAndCloseTrip() {
        val truck = TruckEntity(id = 1, name = "Volvo FH", plate = "ABC1D23", brand = "Volvo", year = 2023, currentOdometerKm = 1000L)
        val trip = TripEntity(
            id = 10,
            truckId = 1,
            origin = "São Paulo",
            destination = "Curitiba",
            clientName = "Cliente",
            cargoType = "Seca",
            freightValue = 4000.0,
            odometerStartKm = 1000L,
            startDateMillis = System.currentTimeMillis(),
            status = TripStatus.EM_ANDAMENTO,
            createdByRole = "COMPANY"
        )
        val driverExpense = ExpenseEntity(
            id = 20,
            truckId = 1,
            tripId = 10,
            category = ExpenseCategory.COMBUSTIVEL,
            amount = 500.0,
            description = "Posto Estrada",
            dateMillis = System.currentTimeMillis(),
            createdByRole = "DRIVER"
        )
        val summary = TripFinancialSummary(
            trip = trip,
            truckName = truck.name,
            truckPlate = truck.plate,
            expenses = listOf(driverExpense),
            totalExpenses = 500.0,
            expensesByCategory = mapOf(ExpenseCategory.COMBUSTIVEL to 500.0),
            totalLiters = 80.0
        )
        val uiState = FleetUiState(
            trucks = listOf(truck),
            selectedTruckId = truck.id,
            allTrips = listOf(trip),
            filteredTrips = listOf(trip),
            filteredExpenses = listOf(driverExpense),
            tripSummaries = listOf(summary)
        )

        composeRule.setContent {
            FrotaCargaTheme {
                DashboardScreen(
                    state = uiState,
                    isDriverMode = true,
                    onSelectTruck = {},
                    onAddTruck = {},
                    onAddTrip = {},
                    onAddExpense = {},
                    onAddMaintenance = {},
                    onOpenTripDetail = {},
                    onToggleAdvance = {},
                    onToggleBalance = {},
                    onEditPayment = {},
                    onEditPrimaryFreight = {},
                    onToggleDirection = {},
                    onAddExtraFreight = {},
                    onEditExtraFreight = { _, _ -> },
                    onDeleteExtraFreight = {},
                    onToggleExtraAdvance = {},
                    onToggleExtraBalance = {},
                    onEditExtraPayment = {},
                    onToggleExtraDirection = {},
                    onCloseTrip = {}
                )
            }
        }

        assertEquals(0, composeRule.onAllNodesWithText("Nova Viagem").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Fechar Viagem").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("+ Frete").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Novo Lembrete").fetchSemanticsNodes().size)
        assertTrue(composeRule.onAllNodesWithText("Nova Despesa").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Novo Abast.").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Nova Manut.").fetchSemanticsNodes().isNotEmpty())

        // Driver dashboard must hide trip cards, summaries and completed trips — showing only fuelings, expenses and maintenance
        assertEquals(0, composeRule.onAllNodesWithText("São Paulo → Curitiba").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Viagens Finalizadas", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Resumo Geral", substring = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Posto Estrada").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Excluir despesa").fetchSemanticsNodes().size)
        assertTrue(composeRule.onAllNodesWithContentDescription("Editar abastecimento").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Motorista", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun completeTripUnifiesMultipleCommissionsIntoSingleExpense() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = com.example.data.repository.FleetRepository(db)
            val dao = db.fleetDao()
            val truckId = dao.insertTruck(
                TruckEntity(name = "FH 540", plate = "ABC1D23", brand = "Volvo", year = 2024, currentOdometerKm = 1000L)
            ).toInt()
            repo.saveTrip(
                TripEntity(
                    truckId = truckId,
                    origin = "SP",
                    destination = "PR",
                    clientName = "C1",
                    cargoType = "Grãos",
                    freightValue = 10000.0,
                    commissionPercent = 10.0,
                    odometerStartKm = 1000L,
                    startDateMillis = 1000L
                )
            )
            val tripId = dao.getAllTripsOnce().first().id
            repo.saveTripFreight(
                TripFreightEntity(
                    tripId = tripId,
                    origin = "PR",
                    destination = "SP",
                    freightValue = 5000.0,
                    commissionPercent = 10.0
                )
            )
            val before = dao.getExpensesForTrip(tripId).filter { it.category == ExpenseCategory.COMISSAO }
            assertEquals(2, before.size)

            val savedTrip = dao.getAllTripsOnce().first { it.id == tripId }
            repo.completeTrip(savedTrip, endOdometerKm = 2000L, endDateMillis = 5000L)

            val after = dao.getExpensesForTrip(tripId).filter { it.category == ExpenseCategory.COMISSAO }
            assertEquals(1, after.size)
            assertEquals(1500.0, after.first().amount, 0.01)
            val updatedFreights = dao.getFreightsForTrip(tripId)
            assertTrue(updatedFreights.all { it.commissionExpenseId == null })
        } finally {
            db.close()
        }
    }

    @Test
    fun truckerSessionUsesIsolatedDatabaseName() {
        val companySession = com.example.data.local.AppSession(
            isAuthenticated = true,
            login = "empresa1",
            accountMode = AccountMode.COMPANY
        )
        val driverSession = com.example.data.local.AppSession(
            isAuthenticated = true,
            login = "mot_abc",
            accountMode = AccountMode.DRIVER
        )
        val truckerSession = com.example.data.local.AppSession(
            isAuthenticated = true,
            login = "joao.silva",
            accountMode = AccountMode.TRUCKER
        )
        assertEquals(AppDatabase.DEFAULT_DB_NAME, AppDatabase.dbNameForSession(companySession))
        assertEquals(AppDatabase.DEFAULT_DB_NAME, AppDatabase.dbNameForSession(driverSession))
        assertTrue(AppDatabase.dbNameForSession(truckerSession).startsWith("frotacarga_trucker_"))
        assertTrue(AppDatabase.dbNameForSession(truckerSession) != AppDatabase.DEFAULT_DB_NAME)
    }

    @Test
    fun maintenanceAndExpensesInDriverModeAllowOnlyLaunchAndEditOwnEntries() {
        val truck = TruckEntity(id = 1, name = "Volvo FH", plate = "ABC1D23", brand = "Volvo", year = 2023, currentOdometerKm = 1000L)
        val driverMaint = MaintenanceRecordEntity(
            id = 1, truckId = 1, serviceTitle = "Troca de filtro", odometerKm = 1000L, cost = 200.0, workshop = "Oficina A", dateMillis = 1L, createdByRole = "DRIVER"
        )
        val companyMaint = MaintenanceRecordEntity(
            id = 2, truckId = 1, serviceTitle = "Revisão geral", odometerKm = 900L, cost = 1500.0, workshop = "Oficina B", dateMillis = 1L, createdByRole = "COMPANY"
        )
        val uiState = FleetUiState(
            trucks = listOf(truck),
            selectedTruckId = truck.id,
            maintenanceRecords = listOf(driverMaint, companyMaint)
        )

        composeRule.setContent {
            FrotaCargaTheme {
                MaintenanceScreen(
                    state = uiState,
                    isDriverMode = true,
                    onSelectTruck = {},
                    onAddTruck = {},
                    onAddPlan = {},
                    onEditPlan = {},
                    onDeletePlan = {},
                    onCompletePlan = {},
                    onAddService = {},
                    onEditRecord = {},
                    onDeleteRecord = {},
                    onOpenTripDetail = {}
                )
            }
        }

        assertEquals(0, composeRule.onAllNodesWithText("Plano km").fetchSemanticsNodes().size)
        assertTrue(composeRule.onAllNodesWithText("Nova Manutenção").fetchSemanticsNodes().isNotEmpty())
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Excluir manutenção").fetchSemanticsNodes().size)
        // Company maintenance is hidden; only driver-created maintenance appears and is editable
        composeRule.onNodeWithText("Troca de filtro").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Revisão geral").fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithContentDescription("Editar manutenção").fetchSemanticsNodes().size)
    }

    @Test
    fun tripsExpensesInDriverModeHidesDeleteAndShowsOnlyDriverOrClosedTripCommission() {
        val truck = TruckEntity(id = 1, name = "Volvo FH", plate = "ABC1D23", brand = "Volvo", year = 2023, currentOdometerKm = 1000L)
        val closedTrip = TripEntity(
            id = 50,
            truckId = 1,
            origin = "SP",
            destination = "RJ",
            clientName = "Acme",
            cargoType = "Seca",
            freightValue = 10000.0,
            odometerStartKm = 1000L,
            odometerEndKm = 1500L,
            startDateMillis = 1L,
            endDateMillis = 2L,
            status = TripStatus.CONCLUIDA,
            createdByRole = "COMPANY"
        )
        val driverExp = ExpenseEntity(
            id = 1, truckId = 1, category = ExpenseCategory.PEDAGIO, amount = 50.0, description = "Pedágio motorista", dateMillis = 1L, createdByRole = "DRIVER"
        )
        val companyClosedExp = ExpenseEntity(
            id = 2, truckId = 1, tripId = 50, category = ExpenseCategory.COMBUSTIVEL, amount = 900.0, description = "Diesel empresa", dateMillis = 1L, createdByRole = "COMPANY"
        )
        val closedCommission = ExpenseEntity(
            id = 3, truckId = 1, tripId = 50, category = ExpenseCategory.COMISSAO, amount = 1000.0, description = "Comissão SP → RJ", dateMillis = 2L, createdByRole = "COMPANY"
        )
        val uiState = FleetUiState(
            trucks = listOf(truck),
            selectedTruckId = truck.id,
            allTrips = listOf(closedTrip),
            filteredExpenses = listOf(driverExp, companyClosedExp, closedCommission)
        )

        composeRule.setContent {
            FrotaCargaTheme {
                TripsExpensesScreen(
                    state = uiState,
                    isDriverMode = true,
                    onSelectTruck = {},
                    onAddTruck = {},
                    onAddTrip = {},
                    onAddExpense = {},
                    onAddMaintenance = {},
                    onOpenTripDetail = {},
                    onEditExpense = {},
                    onDeleteExpense = {},
                    onDeleteMaintenance = {},
                    onAddCustomCategory = {},
                    onDeleteCustomCategory = {}
                )
            }
        }

        assertEquals(0, composeRule.onAllNodesWithContentDescription("Excluir despesa").fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithContentDescription("Editar despesa").fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Pedágio motorista").assertIsDisplayed()
        composeRule.onNodeWithText("Comissão SP → RJ").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Comissão da viagem fechada", substring = true).fetchSemanticsNodes().isNotEmpty())
        assertEquals(0, composeRule.onAllNodesWithText("Diesel empresa").fetchSemanticsNodes().size)
    }

    @Test
    fun saveCustomExpenseCategoryMirrorsToMaintenanceCategories() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = com.example.data.repository.FleetRepository(db)
            repo.saveCustomExpenseCategory("Lavagem")
            val expCats = db.fleetDao().getAllCustomExpenseCategoriesOnce()
            val maintCats = db.fleetDao().getAllCustomMaintenanceCategoriesOnce()
            assertTrue(expCats.any { it.name == "Lavagem" })
            assertTrue(maintCats.any { it.name == "Lavagem" })
        } finally {
            db.close()
        }
    }

    @Test
    fun restoreTireAndWheelSnapshotAlsoRestoresReminders() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = com.example.data.repository.FleetRepository(db)
            val dao = db.fleetDao()
            val truckId = dao.insertTruck(
                TruckEntity(name = "FH 540", plate = "ABC1D23", brand = "Volvo", year = 2024, currentOdometerKm = 1000L)
            ).toInt()
            dao.insertReminder(ReminderEntity(truckId = truckId, title = "Lembrete original"))
            val snapTires = repo.getTirePositionsSnapshot(truckId)
            val snapWheels = repo.getWheelPositionsSnapshot(truckId)
            val snapReminders = repo.getRemindersSnapshot(truckId)

            // User creates a temporary tire reminder during service edit, then cancels
            dao.insertReminder(ReminderEntity(truckId = truckId, title = "Lembrete temporário pneu"))
            assertEquals(2, dao.getRemindersForTruck(truckId).size)

            repo.restoreTireAndWheelSnapshot(truckId, snapTires, snapWheels, snapReminders)
            val restored = dao.getRemindersForTruck(truckId)
            assertEquals(1, restored.size)
            assertEquals("Lembrete original", restored.first().title)
        } finally {
            db.close()
        }
    }

    @Test
    fun driverCategoryLabelReplacesDiariaWithGorjeta() {
        assertEquals("Gorjeta", com.example.ui.components.expenseCategoryLabelForMode(ExpenseCategory.DIARIA, isDriverMode = true))
        assertEquals(ExpenseCategory.DIARIA.label, com.example.ui.components.expenseCategoryLabelForMode(ExpenseCategory.DIARIA, isDriverMode = false))
    }
}
