package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TruckStatus(val label: String) {
    DISPONIVEL("Disponível"),
    EM_VIAGEM("Em Viagem"),
    MANUTENCAO("Manutenção")
}

enum class TripStatus(val label: String) {
    EM_ANDAMENTO("Em Andamento"),
    CONCLUIDA("Concluída"),
    CANCELADA("Cancelada")
}

enum class FreightDirection(val label: String) {
    IDA("Ida"),
    VOLTA("Volta")
}

enum class ExpenseCategory(val label: String) {
    COMBUSTIVEL("Combustível"),
    PEDAGIO("Pedágio"),
    MANUTENCAO("Manutenção"),
    DIARIA("Diária/Alim."),
    COMISSAO("Comissão"),
    PNEUS("Pneus"),
    SEGURO("Seguro/IPVA"),
    OUTROS("Outros")
}

@Entity(tableName = "custom_expense_categories")
data class CustomExpenseCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "trucks")
data class TruckEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val plate: String,
    val brand: String,
    val year: Int,
    val currentOdometerKm: Long,
    val targetKmPerLiter: Double = 2.5,
    val status: TruckStatus = TruckStatus.DISPONIVEL,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''")
    val driverName: String = "",
    @ColumnInfo(defaultValue = "0.0")
    val defaultCommissionPercent: Double = 0.0,
    @ColumnInfo(defaultValue = "3")
    val axleCount: Int = 3,
    @ColumnInfo(defaultValue = "0")
    val initialOdometerKm: Long = 0L,
    @ColumnInfo(defaultValue = "''")
    val driverLogin: String = "",
    @ColumnInfo(defaultValue = "''")
    val driverPasswordHash: String = "",
    @ColumnInfo(defaultValue = "''")
    val cloudShareId: String = ""
)

@Entity(
    tableName = "trips",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("truckId"), Index("status"), Index("startDateMillis")]
)
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val origin: String,
    val destination: String,
    val clientName: String,
    val cargoType: String,
    val cargoWeightTons: Double = 0.0,
    val freightValue: Double,
    val odometerStartKm: Long,
    val odometerEndKm: Long? = null,
    val startDateMillis: Long,
    val endDateMillis: Long? = null,
    val status: TripStatus = TripStatus.EM_ANDAMENTO,
    val notes: String = "",
    @ColumnInfo(defaultValue = "0.0")
    val advanceAmount: Double = 0.0,
    @ColumnInfo(defaultValue = "0")
    val advanceReceived: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val balanceReceived: Boolean = false,
    val balanceDueDateMillis: Long? = null,
    @ColumnInfo(defaultValue = "''")
    val balanceReminderNote: String = "",
    @ColumnInfo(defaultValue = "'IDA'")
    val direction: FreightDirection = FreightDirection.IDA,
    @ColumnInfo(defaultValue = "0.0")
    val commissionPercent: Double = 0.0,
    val commissionExpenseId: Int? = null,
    @ColumnInfo(defaultValue = "0.0")
    val inssAmount: Double = 0.0,
    @ColumnInfo(defaultValue = "0.0")
    val sestSenatAmount: Double = 0.0,
    @ColumnInfo(defaultValue = "0.0")
    val irrfAmount: Double = 0.0,
    val inssExpenseId: Int? = null,
    val sestSenatExpenseId: Int? = null,
    val irrfExpenseId: Int? = null,
    @ColumnInfo(defaultValue = "'COMPANY'")
    val createdByRole: String = "COMPANY"
) {
    val isDriverCreated: Boolean
        get() = createdByRole.equals("DRIVER", ignoreCase = true)

    val distanceKm: Long
        get() = if (odometerEndKm != null && odometerEndKm >= odometerStartKm) {
            odometerEndKm - odometerStartKm
        } else 0L

    val safeAdvanceAmount: Double
        get() = advanceAmount.coerceIn(0.0, freightValue.coerceAtLeast(0.0))

    val balanceAmount: Double
        get() = (freightValue - safeAdvanceAmount).coerceAtLeast(0.0)

    val totalReceivedAmount: Double
        get() = (if (advanceReceived) safeAdvanceAmount else 0.0) +
            (if (balanceReceived) balanceAmount else 0.0)

    val pendingBalanceAmount: Double
        get() = if (balanceReceived) 0.0 else balanceAmount

    val pendingAdvanceAmount: Double
        get() = if (advanceReceived) 0.0 else safeAdvanceAmount

    val paymentProgressFraction: Float
        get() = if (freightValue > 0.0) {
            (totalReceivedAmount / freightValue).toFloat().coerceIn(0f, 1f)
        } else 0f
}

@Entity(
    tableName = "trip_freights",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tripId")]
)
data class TripFreightEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tripId: Int,
    val origin: String,
    val destination: String,
    @ColumnInfo(defaultValue = "'VOLTA'")
    val direction: FreightDirection = FreightDirection.VOLTA,
    @ColumnInfo(defaultValue = "''")
    val clientName: String = "",
    @ColumnInfo(defaultValue = "''")
    val cargoType: String = "",
    @ColumnInfo(defaultValue = "0.0")
    val cargoWeightTons: Double = 0.0,
    val freightValue: Double,
    @ColumnInfo(defaultValue = "0.0")
    val advanceAmount: Double = 0.0,
    @ColumnInfo(defaultValue = "0")
    val advanceReceived: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val balanceReceived: Boolean = false,
    val balanceDueDateMillis: Long? = null,
    @ColumnInfo(defaultValue = "''")
    val balanceReminderNote: String = "",
    @ColumnInfo(defaultValue = "''")
    val notes: String = "",
    @ColumnInfo(defaultValue = "0.0")
    val commissionPercent: Double = 0.0,
    val commissionExpenseId: Int? = null,
    val odometerKm: Long? = null,
    val dateMillis: Long? = null,
    @ColumnInfo(defaultValue = "0.0")
    val inssAmount: Double = 0.0,
    @ColumnInfo(defaultValue = "0.0")
    val sestSenatAmount: Double = 0.0,
    @ColumnInfo(defaultValue = "0.0")
    val irrfAmount: Double = 0.0,
    val inssExpenseId: Int? = null,
    val sestSenatExpenseId: Int? = null,
    val irrfExpenseId: Int? = null,
    @ColumnInfo(defaultValue = "'COMPANY'")
    val createdByRole: String = "COMPANY"
) {
    val isDriverCreated: Boolean
        get() = createdByRole.equals("DRIVER", ignoreCase = true)

    val safeAdvanceAmount: Double
        get() = advanceAmount.coerceIn(0.0, freightValue.coerceAtLeast(0.0))

    val balanceAmount: Double
        get() = (freightValue - safeAdvanceAmount).coerceAtLeast(0.0)

    val totalReceivedAmount: Double
        get() = (if (advanceReceived) safeAdvanceAmount else 0.0) +
            (if (balanceReceived) balanceAmount else 0.0)

    val pendingBalanceAmount: Double
        get() = if (balanceReceived) 0.0 else balanceAmount

    val pendingAdvanceAmount: Double
        get() = if (advanceReceived) 0.0 else safeAdvanceAmount

    val paymentProgressFraction: Float
        get() = if (freightValue > 0.0) {
            (totalReceivedAmount / freightValue).toFloat().coerceIn(0f, 1f)
        } else 0f
}

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("truckId"), Index("tripId"), Index("dateMillis"), Index("category")]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val tripId: Int? = null,
    val category: ExpenseCategory,
    val amount: Double,
    val description: String,
    val dateMillis: Long,
    val liters: Double? = null,
    val odometerKm: Long? = null,
    @ColumnInfo(defaultValue = "''")
    val customCategoryLabel: String = "",
    @ColumnInfo(defaultValue = "''")
    val fuelEntriesJson: String = "",
    @ColumnInfo(defaultValue = "''")
    val notes: String = "",
    @ColumnInfo(defaultValue = "'COMPANY'")
    val createdByRole: String = "COMPANY"
) {
    val isDriverCreated: Boolean
        get() = createdByRole.equals("DRIVER", ignoreCase = true)

    val categoryDisplayLabel: String
        get() = customCategoryLabel.trim().ifBlank { category.label }

    val fuelEntries: List<FuelEntry>
        get() = FuelEntryCodec.decode(fuelEntriesJson)
}

data class FuelEntry(
    val fuelType: String,
    val totalValue: Double,
    val liters: Double,
    val pricePerLiter: Double
)

object FuelEntryCodec {
    fun encode(entries: List<FuelEntry>): String {
        if (entries.isEmpty()) return ""
        val arr = org.json.JSONArray()
        entries.forEach { entry ->
            val obj = org.json.JSONObject()
            obj.put("fuelType", entry.fuelType)
            obj.put("totalValue", entry.totalValue)
            obj.put("liters", entry.liters)
            obj.put("pricePerLiter", entry.pricePerLiter)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decode(json: String): List<FuelEntry> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = org.json.JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        FuelEntry(
                            fuelType = obj.optString("fuelType", "").trim(),
                            totalValue = obj.optDouble("totalValue", 0.0),
                            liters = obj.optDouble("liters", 0.0),
                            pricePerLiter = obj.optDouble("pricePerLiter", 0.0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

@Entity(
    tableName = "maintenance_plans",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("truckId")]
)
data class MaintenancePlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val title: String,
    val intervalKm: Long,
    val lastDoneKm: Long,
    val estimatedCost: Double = 0.0,
    val notes: String = "",
    val dueDateMillis: Long? = null,
    @ColumnInfo(defaultValue = "'COMPANY'")
    val createdByRole: String = "COMPANY"
) {
    val isDriverCreated: Boolean
        get() = createdByRole.equals("DRIVER", ignoreCase = true)

    val nextDueKm: Long
        get() = lastDoneKm + intervalKm
}

@Entity(
    tableName = "maintenance_records",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("truckId"), Index("tripId"), Index("dateMillis")]
)
data class MaintenanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val tripId: Int? = null,
    val planId: Int? = null,
    val serviceTitle: String,
    val odometerKm: Long,
    val cost: Double,
    val workshop: String = "",
    val dateMillis: Long,
    val notes: String = "",
    @ColumnInfo(defaultValue = "''")
    val categoryLabel: String = "",
    @ColumnInfo(defaultValue = "'COMPANY'")
    val createdByRole: String = "COMPANY"
) {
    val isDriverCreated: Boolean
        get() = createdByRole.equals("DRIVER", ignoreCase = true)
}

@Entity(tableName = "custom_maintenance_categories")
data class CustomMaintenanceCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

enum class PlaceType(val label: String) {
    POSTO("Posto"),
    MECANICA("Mecânica"),
    BORRACHARIA("Borracharia"),
    PEDAGIO("Pedágio"),
    OUTROS("Outro")
}

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: PlaceType = PlaceType.OUTROS
)

@Entity(tableName = "saved_fuel_types")
data class SavedFuelTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "saved_routes")
data class SavedRouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "saved_clients")
data class SavedClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "saved_cargo_types")
data class SavedCargoTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(
    tableName = "odometer_logs",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("truckId"), Index("dateMillis")]
)
data class OdometerLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val odometerKm: Long,
    val dateMillis: Long,
    val source: String
)

enum class ReminderType(val label: String) {
    DESPESA("Despesa"),
    MANUTENCAO("Manutenção"),
    DIARIA("Diária"),
    GERAL("Geral")
}

@Entity(tableName = "saved_reminder_types")
data class SavedReminderTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("truckId"), Index("tripId"), Index("isCompleted")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val tripId: Int? = null,
    val type: ReminderType = ReminderType.GERAL,
    val title: String,
    val notes: String = "",
    val targetDateMillis: Long? = null,
    val targetOdometerKm: Long? = null,
    @ColumnInfo(defaultValue = "0")
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0.0")
    val amount: Double = 0.0,
    val linkedExpenseId: Int? = null,
    val linkedMaintenanceId: Int? = null,
    val linkedIncomeId: Int? = null,
    val linkedPlanId: Int? = null,
    val kmToGo: Long? = null,
    @ColumnInfo(defaultValue = "''")
    val customTypeLabel: String = "",
    @ColumnInfo(defaultValue = "'COMPANY'")
    val createdByRole: String = "COMPANY"
) {
    val isDriverCreated: Boolean
        get() = createdByRole.equals("DRIVER", ignoreCase = true)

    val typeDisplayLabel: String
        get() = customTypeLabel.trim().ifBlank { type.label }
}

@Entity(
    tableName = "incomes",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("truckId"), Index("tripId"), Index("dateMillis")]
)
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val tripId: Int? = null,
    val amount: Double,
    val description: String,
    val dateMillis: Long,
    val odometerKm: Long? = null,
    @ColumnInfo(defaultValue = "'Diária'")
    val categoryLabel: String = "Diária",
    @ColumnInfo(defaultValue = "''")
    val notes: String = "",
    @ColumnInfo(defaultValue = "'COMPANY'")
    val createdByRole: String = "COMPANY"
) {
    val isDriverCreated: Boolean
        get() = createdByRole.equals("DRIVER", ignoreCase = true)
}

@Entity(
    tableName = "tire_positions",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("truckId"),
        Index(value = ["truckId", "axleIndex", "slotCode"], unique = true)
    ]
)
data class TirePositionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val axleIndex: Int,
    val slotCode: String,
    val installedDateMillis: Long? = null,
    val installedOdometerKm: Long? = null,
    @ColumnInfo(defaultValue = "''")
    val brandOrCode: String = "",
    @ColumnInfo(defaultValue = "''")
    val notes: String = "",
    @ColumnInfo(defaultValue = "''")
    val actionsJson: String = ""
) {
    val actions: List<TireActionEntry>
        get() = TireActionCodec.decode(actionsJson)
}

data class TireActionEntry(
    val name: String,
    val dateMillis: Long
)

object TireActionCodec {
    fun encode(entries: List<TireActionEntry>): String {
        if (entries.isEmpty()) return ""
        val arr = org.json.JSONArray()
        entries.forEach { entry ->
            val obj = org.json.JSONObject()
            obj.put("name", entry.name)
            obj.put("dateMillis", entry.dateMillis)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decode(json: String): List<TireActionEntry> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = org.json.JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val name = obj.optString("name", "").trim()
                    if (name.isNotEmpty()) {
                        add(
                            TireActionEntry(
                                name = name,
                                dateMillis = obj.optLong("dateMillis", 0L)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
@Entity(
    tableName = "wheel_positions",
    foreignKeys = [
        ForeignKey(
            entity = TruckEntity::class,
            parentColumns = ["id"],
            childColumns = ["truckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("truckId"),
        Index(value = ["truckId", "axleIndex", "slotCode"], unique = true)
    ]
)
data class WheelPositionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val axleIndex: Int,
    val slotCode: String,
    val installedDateMillis: Long? = null,
    val installedOdometerKm: Long? = null,
    @ColumnInfo(defaultValue = "''")
    val brandOrCode: String = "",
    @ColumnInfo(defaultValue = "''")
    val notes: String = "",
    @ColumnInfo(defaultValue = "''")
    val actionsJson: String = ""
) {
    val actions: List<TireActionEntry>
        get() = TireActionCodec.decode(actionsJson)
}
