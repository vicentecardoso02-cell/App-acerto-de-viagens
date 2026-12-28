package com.example.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromTruckStatus(status: TruckStatus): String = status.name

    @TypeConverter
    fun toTruckStatus(value: String): TruckStatus =
        TruckStatus.entries.firstOrNull { it.name == value } ?: TruckStatus.DISPONIVEL

    @TypeConverter
    fun fromTripStatus(status: TripStatus): String = status.name

    @TypeConverter
    fun toTripStatus(value: String): TripStatus =
        TripStatus.entries.firstOrNull { it.name == value } ?: TripStatus.EM_ANDAMENTO

    @TypeConverter
    fun fromExpenseCategory(category: ExpenseCategory): String = category.name

    @TypeConverter
    fun toExpenseCategory(value: String): ExpenseCategory =
        ExpenseCategory.entries.firstOrNull { it.name == value } ?: ExpenseCategory.OUTROS

    @TypeConverter
    fun fromFreightDirection(direction: FreightDirection): String = direction.name

    @TypeConverter
    fun toFreightDirection(value: String): FreightDirection =
        FreightDirection.entries.firstOrNull { it.name == value } ?: FreightDirection.IDA

    @TypeConverter
    fun fromReminderType(type: ReminderType): String = type.name

    @TypeConverter
    fun toReminderType(value: String): ReminderType =
        ReminderType.entries.firstOrNull { it.name == value } ?: ReminderType.GERAL

    @TypeConverter
    fun fromPlaceType(type: PlaceType): String = type.name

    @TypeConverter
    fun toPlaceType(value: String): PlaceType =
        PlaceType.entries.firstOrNull { it.name == value } ?: PlaceType.OUTROS
}
