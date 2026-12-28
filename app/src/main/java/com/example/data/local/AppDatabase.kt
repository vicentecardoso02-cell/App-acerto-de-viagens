package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TruckEntity::class,
        TripEntity::class,
        TripFreightEntity::class,
        ExpenseEntity::class,
        CustomExpenseCategoryEntity::class,
        CustomMaintenanceCategoryEntity::class,
        SavedPlaceEntity::class,
        SavedFuelTypeEntity::class,
        SavedRouteEntity::class,
        SavedClientEntity::class,
        SavedCargoTypeEntity::class,
        MaintenancePlanEntity::class,
        MaintenanceRecordEntity::class,
        OdometerLogEntity::class,
        ReminderEntity::class,
        SavedReminderTypeEntity::class,
        TirePositionEntity::class,
        IncomeEntity::class,
        WheelPositionEntity::class
    ],
    version = 14,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fleetDao(): FleetDao

    companion object {
        const val DEFAULT_DB_NAME = "frotacarga.db"

        private val INSTANCES = mutableMapOf<String, AppDatabase>()

        fun dbNameForSession(session: AppSession): String {
            return if (session.isAuthenticated && session.accountMode == AccountMode.TRUCKER) {
                val clean = session.login.trim().lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "default" }
                "frotacarga_trucker_$clean.db"
            } else {
                DEFAULT_DB_NAME
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `maintenance_records_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `truckId` INTEGER NOT NULL,
                        `tripId` INTEGER,
                        `planId` INTEGER,
                        `serviceTitle` TEXT NOT NULL,
                        `odometerKm` INTEGER NOT NULL,
                        `cost` REAL NOT NULL,
                        `workshop` TEXT NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        FOREIGN KEY(`truckId`) REFERENCES `trucks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `maintenance_records_new` (
                        `id`, `truckId`, `tripId`, `planId`, `serviceTitle`, `odometerKm`, `cost`, `workshop`, `dateMillis`, `notes`
                    )
                    SELECT `id`, `truckId`, NULL, `planId`, `serviceTitle`, `odometerKm`, `cost`, `workshop`, `dateMillis`, `notes`
                    FROM `maintenance_records`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `maintenance_records`")
                db.execSQL("ALTER TABLE `maintenance_records_new` RENAME TO `maintenance_records`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_maintenance_records_truckId` ON `maintenance_records` (`truckId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_maintenance_records_tripId` ON `maintenance_records` (`tripId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_maintenance_records_dateMillis` ON `maintenance_records` (`dateMillis`)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `advanceAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `advanceReceived` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `balanceReceived` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `balanceDueDateMillis` INTEGER")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `balanceReminderNote` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `direction` TEXT NOT NULL DEFAULT 'IDA'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `trip_freights` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `tripId` INTEGER NOT NULL,
                        `origin` TEXT NOT NULL,
                        `destination` TEXT NOT NULL,
                        `direction` TEXT NOT NULL DEFAULT 'VOLTA',
                        `clientName` TEXT NOT NULL DEFAULT '',
                        `cargoType` TEXT NOT NULL DEFAULT '',
                        `cargoWeightTons` REAL NOT NULL DEFAULT 0.0,
                        `freightValue` REAL NOT NULL,
                        `advanceAmount` REAL NOT NULL DEFAULT 0.0,
                        `advanceReceived` INTEGER NOT NULL DEFAULT 0,
                        `balanceReceived` INTEGER NOT NULL DEFAULT 0,
                        `balanceDueDateMillis` INTEGER,
                        `balanceReminderNote` TEXT NOT NULL DEFAULT '',
                        `notes` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trip_freights_tripId` ON `trip_freights` (`tripId`)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_expense_categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE `expenses` ADD COLUMN `customCategoryLabel` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reminders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `truckId` INTEGER NOT NULL,
                        `tripId` INTEGER,
                        `type` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `targetDateMillis` INTEGER,
                        `targetOdometerKm` INTEGER,
                        `isCompleted` INTEGER NOT NULL DEFAULT 0,
                        `createdAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`truckId`) REFERENCES `trucks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_truckId` ON `reminders` (`truckId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_tripId` ON `reminders` (`tripId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_isCompleted` ON `reminders` (`isCompleted`)")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `commissionPercent` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `commissionExpenseId` INTEGER")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `commissionPercent` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `commissionExpenseId` INTEGER")
                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `amount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `linkedExpenseId` INTEGER")
                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `linkedMaintenanceId` INTEGER")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `driverName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `defaultCommissionPercent` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `maintenance_records` ADD COLUMN `categoryLabel` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_maintenance_categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_places` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `odometerKm` INTEGER")
                db.execSQL("ALTER TABLE `expenses` ADD COLUMN `fuelEntriesJson` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `expenses` ADD COLUMN `notes` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_fuel_types` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_routes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_clients` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_cargo_types` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `axleCount` INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `dateMillis` INTEGER")
                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `kmToGo` INTEGER")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tire_positions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `truckId` INTEGER NOT NULL,
                        `axleIndex` INTEGER NOT NULL,
                        `slotCode` TEXT NOT NULL,
                        `installedDateMillis` INTEGER,
                        `installedOdometerKm` INTEGER,
                        `brandOrCode` TEXT NOT NULL DEFAULT '',
                        `notes` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`truckId`) REFERENCES `trucks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tire_positions_truckId` ON `tire_positions` (`truckId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tire_positions_truckId_axleIndex_slotCode` ON `tire_positions` (`truckId`, `axleIndex`, `slotCode`)")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `initialOdometerKm` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `trucks` SET `initialOdometerKm` = `currentOdometerKm` WHERE `initialOdometerKm` = 0")

                db.execSQL("ALTER TABLE `trips` ADD COLUMN `inssAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `sestSenatAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `irrfAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `inssExpenseId` INTEGER")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `sestSenatExpenseId` INTEGER")
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `irrfExpenseId` INTEGER")

                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `inssAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `sestSenatAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `irrfAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `inssExpenseId` INTEGER")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `sestSenatExpenseId` INTEGER")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `irrfExpenseId` INTEGER")

                db.execSQL("ALTER TABLE `maintenance_plans` ADD COLUMN `dueDateMillis` INTEGER")

                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `customTypeLabel` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_reminder_types` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL("ALTER TABLE `tire_positions` ADD COLUMN `actionsJson` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `linkedIncomeId` INTEGER")
                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `linkedPlanId` INTEGER")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `incomes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `truckId` INTEGER NOT NULL,
                        `tripId` INTEGER,
                        `amount` REAL NOT NULL,
                        `description` TEXT NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `odometerKm` INTEGER,
                        `categoryLabel` TEXT NOT NULL DEFAULT 'Diária',
                        `notes` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`truckId`) REFERENCES `trucks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_incomes_truckId` ON `incomes` (`truckId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_incomes_tripId` ON `incomes` (`tripId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_incomes_dateMillis` ON `incomes` (`dateMillis`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wheel_positions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `truckId` INTEGER NOT NULL,
                        `axleIndex` INTEGER NOT NULL,
                        `slotCode` TEXT NOT NULL,
                        `installedDateMillis` INTEGER,
                        `installedOdometerKm` INTEGER,
                        `brandOrCode` TEXT NOT NULL DEFAULT '',
                        `notes` TEXT NOT NULL DEFAULT '',
                        `actionsJson` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`truckId`) REFERENCES `trucks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wheel_positions_truckId` ON `wheel_positions` (`truckId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_wheel_positions_truckId_axleIndex_slotCode` ON `wheel_positions` (`truckId`, `axleIndex`, `slotCode`)")

                db.execSQL(
                    """
                    INSERT INTO `reminders` (
                        `truckId`, `tripId`, `type`, `title`, `notes`,
                        `targetDateMillis`, `targetOdometerKm`, `isCompleted`,
                        `createdAtMillis`, `amount`, `linkedExpenseId`,
                        `linkedMaintenanceId`, `linkedIncomeId`, `linkedPlanId`,
                        `kmToGo`, `customTypeLabel`
                    )
                    SELECT
                        `truckId`, NULL, 'MANUTENCAO', `title`, `notes`,
                        `dueDateMillis`, (`lastDoneKm` + `intervalKm`), 0,
                        ${System.currentTimeMillis()}, `estimatedCost`, NULL,
                        NULL, NULL, `id`,
                        `intervalKm`, 'Plano Preventivo'
                    FROM `maintenance_plans`
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `driverLogin` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `driverPasswordHash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `cloudShareId` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `trips` ADD COLUMN `createdByRole` TEXT NOT NULL DEFAULT 'COMPANY'")
                db.execSQL("ALTER TABLE `trip_freights` ADD COLUMN `createdByRole` TEXT NOT NULL DEFAULT 'COMPANY'")
                db.execSQL("ALTER TABLE `expenses` ADD COLUMN `createdByRole` TEXT NOT NULL DEFAULT 'COMPANY'")
                db.execSQL("ALTER TABLE `maintenance_plans` ADD COLUMN `createdByRole` TEXT NOT NULL DEFAULT 'COMPANY'")
                db.execSQL("ALTER TABLE `maintenance_records` ADD COLUMN `createdByRole` TEXT NOT NULL DEFAULT 'COMPANY'")
                db.execSQL("ALTER TABLE `reminders` ADD COLUMN `createdByRole` TEXT NOT NULL DEFAULT 'COMPANY'")
                db.execSQL("ALTER TABLE `incomes` ADD COLUMN `createdByRole` TEXT NOT NULL DEFAULT 'COMPANY'")
            }
        }

        fun getInstance(context: Context, dbName: String = DEFAULT_DB_NAME): AppDatabase {
            val safeName = dbName.ifBlank { DEFAULT_DB_NAME }
            return INSTANCES[safeName] ?: synchronized(this) {
                INSTANCES[safeName] ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    safeName
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                        MIGRATION_12_13,
                        MIGRATION_13_14
                    )
                    .build()
                    .also { INSTANCES[safeName] = it }
            }
        }
    }
}
