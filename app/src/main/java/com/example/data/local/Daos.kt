package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FleetDao {

    // Trucks
    @Query("SELECT * FROM trucks ORDER BY name ASC")
    fun observeTrucks(): Flow<List<TruckEntity>>

    @Query("SELECT * FROM trucks WHERE id = :id LIMIT 1")
    suspend fun getTruckById(id: Int): TruckEntity?

    @Query("SELECT * FROM trucks ORDER BY name ASC")
    suspend fun getAllTrucksOnce(): List<TruckEntity>

    @Query("SELECT * FROM trucks WHERE LOWER(driverLogin) = LOWER(:login) LIMIT 1")
    suspend fun findTruckByDriverLogin(login: String): TruckEntity?

    @Query("SELECT * FROM trucks WHERE UPPER(plate) = UPPER(:plate) LIMIT 1")
    suspend fun findTruckByPlate(plate: String): TruckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTruck(truck: TruckEntity): Long

    @Update
    suspend fun updateTruck(truck: TruckEntity)

    @Delete
    suspend fun deleteTruck(truck: TruckEntity)

    @Query("UPDATE trucks SET currentOdometerKm = :newKm WHERE id = :truckId AND currentOdometerKm < :newKm")
    suspend fun bumpTruckOdometer(truckId: Int, newKm: Long)

    @Query("UPDATE trucks SET status = :status WHERE id = :truckId")
    suspend fun updateTruckStatus(truckId: Int, status: TruckStatus)

    @Query("UPDATE trucks SET axleCount = :axleCount WHERE id = :truckId")
    suspend fun updateTruckAxleCount(truckId: Int, axleCount: Int)

    // Trips
    @Query("SELECT * FROM trips ORDER BY startDateMillis DESC, id DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE id = :id LIMIT 1")
    suspend fun getTripById(id: Int): TripEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity): Long

    @Update
    suspend fun updateTrip(trip: TripEntity)

    @Delete
    suspend fun deleteTrip(trip: TripEntity)

    // Trip Freights (additional destinations / ida & volta legs)
    @Query("SELECT * FROM trip_freights ORDER BY id ASC")
    fun observeTripFreights(): Flow<List<TripFreightEntity>>

    @Query("SELECT * FROM trip_freights WHERE tripId = :tripId")
    suspend fun getFreightsForTrip(tripId: Int): List<TripFreightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripFreight(freight: TripFreightEntity): Long

    @Update
    suspend fun updateTripFreight(freight: TripFreightEntity)

    @Delete
    suspend fun deleteTripFreight(freight: TripFreightEntity)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC, id DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getExpenseById(id: Int): ExpenseEntity?

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Int)

    @Query("SELECT * FROM expenses WHERE tripId = :tripId ORDER BY id ASC")
    suspend fun getExpensesForTrip(tripId: Int): List<ExpenseEntity>

    // Incomes (Diárias e rendas extras)
    @Query("SELECT * FROM incomes ORDER BY dateMillis DESC, id DESC")
    fun observeIncomes(): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes WHERE id = :id LIMIT 1")
    suspend fun getIncomeById(id: Int): IncomeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: IncomeEntity): Long

    @Update
    suspend fun updateIncome(income: IncomeEntity)

    @Delete
    suspend fun deleteIncome(income: IncomeEntity)

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteIncomeById(id: Int)

    // Custom Expense Categories
    @Query("SELECT * FROM custom_expense_categories ORDER BY name COLLATE NOCASE ASC")
    fun observeCustomExpenseCategories(): Flow<List<CustomExpenseCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomExpenseCategory(category: CustomExpenseCategoryEntity): Long

    @Update
    suspend fun updateCustomExpenseCategory(category: CustomExpenseCategoryEntity)

    @Delete
    suspend fun deleteCustomExpenseCategory(category: CustomExpenseCategoryEntity)

    // Custom Maintenance Categories
    @Query("SELECT * FROM custom_maintenance_categories ORDER BY name COLLATE NOCASE ASC")
    fun observeCustomMaintenanceCategories(): Flow<List<CustomMaintenanceCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomMaintenanceCategory(category: CustomMaintenanceCategoryEntity): Long

    @Update
    suspend fun updateCustomMaintenanceCategory(category: CustomMaintenanceCategoryEntity)

    @Delete
    suspend fun deleteCustomMaintenanceCategory(category: CustomMaintenanceCategoryEntity)

    // Saved Places (postos, mecânicas, borracharias, etc.)
    @Query("SELECT * FROM saved_places ORDER BY name COLLATE NOCASE ASC")
    fun observeSavedPlaces(): Flow<List<SavedPlaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedPlace(place: SavedPlaceEntity): Long

    @Update
    suspend fun updateSavedPlace(place: SavedPlaceEntity)

    @Delete
    suspend fun deleteSavedPlace(place: SavedPlaceEntity)

    // Saved Fuel Types
    @Query("SELECT * FROM saved_fuel_types ORDER BY name COLLATE NOCASE ASC")
    fun observeSavedFuelTypes(): Flow<List<SavedFuelTypeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedFuelType(fuelType: SavedFuelTypeEntity): Long

    @Update
    suspend fun updateSavedFuelType(fuelType: SavedFuelTypeEntity)

    @Delete
    suspend fun deleteSavedFuelType(fuelType: SavedFuelTypeEntity)

    // Saved Routes (Origem e Destino)
    @Query("SELECT * FROM saved_routes ORDER BY name COLLATE NOCASE ASC")
    fun observeSavedRoutes(): Flow<List<SavedRouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedRoute(route: SavedRouteEntity): Long

    @Update
    suspend fun updateSavedRoute(route: SavedRouteEntity)

    @Delete
    suspend fun deleteSavedRoute(route: SavedRouteEntity)

    // Saved Clients (Cliente e Transportadora)
    @Query("SELECT * FROM saved_clients ORDER BY name COLLATE NOCASE ASC")
    fun observeSavedClients(): Flow<List<SavedClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedClient(client: SavedClientEntity): Long

    @Update
    suspend fun updateSavedClient(client: SavedClientEntity)

    @Delete
    suspend fun deleteSavedClient(client: SavedClientEntity)

    // Saved Cargo Types (Tipo de Carga)
    @Query("SELECT * FROM saved_cargo_types ORDER BY name COLLATE NOCASE ASC")
    fun observeSavedCargoTypes(): Flow<List<SavedCargoTypeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCargoType(cargoType: SavedCargoTypeEntity): Long

    @Update
    suspend fun updateSavedCargoType(cargoType: SavedCargoTypeEntity)

    @Delete
    suspend fun deleteSavedCargoType(cargoType: SavedCargoTypeEntity)

    // Maintenance Plans
    @Query("SELECT * FROM maintenance_plans ORDER BY (lastDoneKm + intervalKm) ASC")
    fun observeMaintenancePlans(): Flow<List<MaintenancePlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenancePlan(plan: MaintenancePlanEntity): Long

    @Update
    suspend fun updateMaintenancePlan(plan: MaintenancePlanEntity)

    @Delete
    suspend fun deleteMaintenancePlan(plan: MaintenancePlanEntity)

    @Query("DELETE FROM maintenance_plans WHERE id = :id")
    suspend fun deleteMaintenancePlanById(id: Int)

    // Maintenance Records
    @Query("SELECT * FROM maintenance_records ORDER BY dateMillis DESC, id DESC")
    fun observeMaintenanceRecords(): Flow<List<MaintenanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceRecord(record: MaintenanceRecordEntity): Long

    @Update
    suspend fun updateMaintenanceRecord(record: MaintenanceRecordEntity)

    @Query("SELECT * FROM maintenance_records WHERE id = :id LIMIT 1")
    suspend fun getMaintenanceRecordById(id: Int): MaintenanceRecordEntity?

    @Delete
    suspend fun deleteMaintenanceRecord(record: MaintenanceRecordEntity)

    @Query("DELETE FROM maintenance_records WHERE id = :id")
    suspend fun deleteMaintenanceRecordById(id: Int)

    // Odometer Logs
    @Query("SELECT * FROM odometer_logs ORDER BY dateMillis DESC, id DESC")
    fun observeOdometerLogs(): Flow<List<OdometerLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOdometerLog(log: OdometerLogEntity): Long

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, id DESC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders WHERE isCompleted = 0 ORDER BY id DESC")
    suspend fun getAllPendingReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE linkedExpenseId = :expenseId LIMIT 1")
    suspend fun getReminderByLinkedExpenseId(expenseId: Int): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE linkedMaintenanceId = :maintenanceId LIMIT 1")
    suspend fun getReminderByLinkedMaintenanceId(maintenanceId: Int): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE linkedIncomeId = :incomeId LIMIT 1")
    suspend fun getReminderByLinkedIncomeId(incomeId: Int): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE linkedPlanId = :planId LIMIT 1")
    suspend fun getReminderByLinkedPlanId(planId: Int): ReminderEntity?

    @Query("DELETE FROM reminders WHERE linkedPlanId = :planId")
    suspend fun deleteReminderByLinkedPlanId(planId: Int)

    // Saved Reminder Types
    @Query("SELECT * FROM saved_reminder_types ORDER BY name COLLATE NOCASE ASC")
    fun observeSavedReminderTypes(): Flow<List<SavedReminderTypeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedReminderType(type: SavedReminderTypeEntity): Long

    @Update
    suspend fun updateSavedReminderType(type: SavedReminderTypeEntity)

    @Delete
    suspend fun deleteSavedReminderType(type: SavedReminderTypeEntity)

    // Tire Positions
    @Query("SELECT * FROM tire_positions ORDER BY truckId ASC, axleIndex ASC, slotCode ASC")
    fun observeTirePositions(): Flow<List<TirePositionEntity>>

    @Query("SELECT * FROM tire_positions WHERE truckId = :truckId AND axleIndex = :axleIndex AND slotCode = :slotCode LIMIT 1")
    suspend fun getTirePosition(truckId: Int, axleIndex: Int, slotCode: String): TirePositionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTirePosition(position: TirePositionEntity): Long

    @Query("DELETE FROM tire_positions WHERE truckId = :truckId AND axleIndex = :axleIndex AND slotCode = :slotCode")
    suspend fun deleteTirePosition(truckId: Int, axleIndex: Int, slotCode: String)

    @Query("DELETE FROM tire_positions WHERE truckId = :truckId AND axleIndex >= :maxAxleExclusive")
    suspend fun deleteTirePositionsAboveAxle(truckId: Int, maxAxleExclusive: Int)

    // Wheel Positions (revisão de rodas separada dos pneus)
    @Query("SELECT * FROM wheel_positions ORDER BY truckId ASC, axleIndex ASC, slotCode ASC")
    fun observeWheelPositions(): Flow<List<WheelPositionEntity>>

    @Query("SELECT * FROM wheel_positions WHERE truckId = :truckId AND axleIndex = :axleIndex AND slotCode = :slotCode LIMIT 1")
    suspend fun getWheelPosition(truckId: Int, axleIndex: Int, slotCode: String): WheelPositionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWheelPosition(position: WheelPositionEntity): Long

    @Query("DELETE FROM wheel_positions WHERE truckId = :truckId AND axleIndex = :axleIndex AND slotCode = :slotCode")
    suspend fun deleteWheelPosition(truckId: Int, axleIndex: Int, slotCode: String)

    @Query("DELETE FROM wheel_positions WHERE truckId = :truckId AND axleIndex >= :maxAxleExclusive")
    suspend fun deleteWheelPositionsAboveAxle(truckId: Int, maxAxleExclusive: Int)

    @Query("DELETE FROM tire_positions WHERE truckId = :truckId")
    suspend fun deleteTirePositionsForTruck(truckId: Int)

    @Query("DELETE FROM wheel_positions WHERE truckId = :truckId")
    suspend fun deleteWheelPositionsForTruck(truckId: Int)

    @Query("SELECT * FROM tire_positions WHERE truckId = :truckId ORDER BY axleIndex ASC, slotCode ASC")
    suspend fun getTirePositionsForTruck(truckId: Int): List<TirePositionEntity>

    @Query("SELECT * FROM wheel_positions WHERE truckId = :truckId ORDER BY axleIndex ASC, slotCode ASC")
    suspend fun getWheelPositionsForTruck(truckId: Int): List<WheelPositionEntity>

    @Query("SELECT * FROM reminders WHERE truckId = :truckId ORDER BY id ASC")
    suspend fun getRemindersForTruck(truckId: Int): List<ReminderEntity>

    @Query("DELETE FROM reminders WHERE truckId = :truckId")
    suspend fun deleteRemindersForTruck(truckId: Int)

    // Snapshot / Backup helpers
    @Query("SELECT * FROM trips ORDER BY id ASC")
    suspend fun getAllTripsOnce(): List<TripEntity>

    @Query("SELECT * FROM trip_freights ORDER BY id ASC")
    suspend fun getAllTripFreightsOnce(): List<TripFreightEntity>

    @Query("SELECT * FROM expenses ORDER BY id ASC")
    suspend fun getAllExpensesOnce(): List<ExpenseEntity>

    @Query("SELECT * FROM incomes ORDER BY id ASC")
    suspend fun getAllIncomesOnce(): List<IncomeEntity>

    @Query("SELECT * FROM custom_expense_categories ORDER BY id ASC")
    suspend fun getAllCustomExpenseCategoriesOnce(): List<CustomExpenseCategoryEntity>

    @Query("SELECT * FROM custom_maintenance_categories ORDER BY id ASC")
    suspend fun getAllCustomMaintenanceCategoriesOnce(): List<CustomMaintenanceCategoryEntity>

    @Query("SELECT * FROM saved_places ORDER BY id ASC")
    suspend fun getAllSavedPlacesOnce(): List<SavedPlaceEntity>

    @Query("SELECT * FROM saved_fuel_types ORDER BY id ASC")
    suspend fun getAllSavedFuelTypesOnce(): List<SavedFuelTypeEntity>

    @Query("SELECT * FROM saved_routes ORDER BY id ASC")
    suspend fun getAllSavedRoutesOnce(): List<SavedRouteEntity>

    @Query("SELECT * FROM saved_clients ORDER BY id ASC")
    suspend fun getAllSavedClientsOnce(): List<SavedClientEntity>

    @Query("SELECT * FROM saved_cargo_types ORDER BY id ASC")
    suspend fun getAllSavedCargoTypesOnce(): List<SavedCargoTypeEntity>

    @Query("SELECT * FROM maintenance_plans ORDER BY id ASC")
    suspend fun getAllMaintenancePlansOnce(): List<MaintenancePlanEntity>

    @Query("SELECT * FROM maintenance_records ORDER BY id ASC")
    suspend fun getAllMaintenanceRecordsOnce(): List<MaintenanceRecordEntity>

    @Query("SELECT * FROM odometer_logs ORDER BY id ASC")
    suspend fun getAllOdometerLogsOnce(): List<OdometerLogEntity>

    @Query("SELECT * FROM reminders ORDER BY id ASC")
    suspend fun getAllRemindersOnce(): List<ReminderEntity>

    @Query("SELECT * FROM saved_reminder_types ORDER BY id ASC")
    suspend fun getAllSavedReminderTypesOnce(): List<SavedReminderTypeEntity>

    @Query("SELECT * FROM tire_positions ORDER BY id ASC")
    suspend fun getAllTirePositionsOnce(): List<TirePositionEntity>

    @Query("SELECT * FROM wheel_positions ORDER BY id ASC")
    suspend fun getAllWheelPositionsOnce(): List<WheelPositionEntity>

    @Query("DELETE FROM wheel_positions")
    suspend fun clearWheelPositions()

    @Query("DELETE FROM tire_positions")
    suspend fun clearTirePositions()

    @Query("DELETE FROM reminders")
    suspend fun clearReminders()

    @Query("DELETE FROM odometer_logs")
    suspend fun clearOdometerLogs()

    @Query("DELETE FROM maintenance_records")
    suspend fun clearMaintenanceRecords()

    @Query("DELETE FROM maintenance_plans")
    suspend fun clearMaintenancePlans()

    @Query("DELETE FROM incomes")
    suspend fun clearIncomes()

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    @Query("DELETE FROM trip_freights")
    suspend fun clearTripFreights()

    @Query("DELETE FROM trips")
    suspend fun clearTrips()

    @Query("DELETE FROM trucks")
    suspend fun clearTrucks()

    @Query("DELETE FROM custom_expense_categories")
    suspend fun clearCustomExpenseCategories()

    @Query("DELETE FROM custom_maintenance_categories")
    suspend fun clearCustomMaintenanceCategories()

    @Query("DELETE FROM saved_places")
    suspend fun clearSavedPlaces()

    @Query("DELETE FROM saved_fuel_types")
    suspend fun clearSavedFuelTypes()

    @Query("DELETE FROM saved_routes")
    suspend fun clearSavedRoutes()

    @Query("DELETE FROM saved_clients")
    suspend fun clearSavedClients()

    @Query("DELETE FROM saved_cargo_types")
    suspend fun clearSavedCargoTypes()

    @Query("DELETE FROM saved_reminder_types")
    suspend fun clearSavedReminderTypes()
}
