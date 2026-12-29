package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.TripEntity
import com.example.data.local.TruckEntity
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme

@Composable
fun ExpenseDetailDialog(
    expense: ExpenseEntity,
    truck: TruckEntity?,
    linkedTrip: TripEntity?,
    closedNote: String?,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val isDriverMode = closedNote != null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                expense.description.ifBlank {
                    expenseDisplayLabelForMode(expense, isDriverMode, lang)
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = formatCurrency(expense.amount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = FrotaTheme.extra.loss
                )
                Text("${tr("Categoria", "Category", "Categoría")}: ${expenseDisplayLabelForMode(expense, isDriverMode, lang)}")
                Text("${tr("Data", "Date", "Fecha")}: ${formatDate(expense.dateMillis)}")
                if (truck != null) {
                    Text("${tr("Veículo", "Vehicle", "Vehículo")}: ${truck.name} (${truck.plate})")
                }
                expense.odometerKm?.takeIf { it > 0L }?.let { km ->
                    Text("${tr("Odômetro", "Odometer", "Odómetro")}: ${formatKm(km)}")
                }
                if (closedNote != null) {
                    Text(
                        text = closedNote,
                        color = FrotaTheme.extra.info,
                        fontWeight = FontWeight.SemiBold
                    )
                } else if (linkedTrip != null) {
                    Text("${tr("Viagem", "Trip", "Viaje")}: ${linkedTrip.origin} → ${linkedTrip.destination}")
                }
                if (expense.category == ExpenseCategory.COMBUSTIVEL && expense.fuelEntries.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    expense.fuelEntries.forEach { fe ->
                        val details = buildList {
                            add(fe.fuelType.ifBlank { tr("Combustível", "Fuel", "Combustible") })
                            if (fe.liters > 0.0) add("${"%.2f".format(fe.liters).replace(".", ",")} L")
                            if (fe.pricePerLiter > 0.0) add("R$ ${"%.3f".format(fe.pricePerLiter).replace(".", ",")}/L")
                            add(formatCurrency(fe.totalValue))
                        }.joinToString(" • ")
                        Text(details, style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    expense.liters?.takeIf { it > 0.0 }?.let { l ->
                        Text("${tr("Litros", "Liters", "Litros")}: ${"%.2f".format(l).replace(".", ",")} L")
                    }
                }
                if (expense.notes.isNotBlank()) {
                    Text("${tr("Observações", "Notes", "Notas")}: ${expense.notes}")
                }
            }
        },
        confirmButton = {
            if (canEdit) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onEdit()
                    }
                ) {
                    Text(tr("Editar", "Edit", "Editar"))
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(tr("Fechar", "Close", "Cerrar"))
                }
            }
        },
        dismissButton = {
            if (canEdit) {
                TextButton(onClick = onDismiss) {
                    Text(tr("Fechar", "Close", "Cerrar"))
                }
            }
        }
    )
}

@Composable
fun MaintenanceDetailDialog(
    record: MaintenanceRecordEntity,
    truck: TruckEntity?,
    linkedTrip: TripEntity?,
    showTripInfo: Boolean,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onOpenTrip: (() -> Unit)? = null
) {
    val lang = LocalAppLanguage.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(record.serviceTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (record.cost > 0.0) {
                    Text(
                        text = formatCurrency(record.cost),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = FrotaTheme.extra.loss
                    )
                }
                if (record.categoryLabel.isNotBlank()) {
                    Text("${tr("Categoria", "Category", "Categoría")}: ${AppLocale.maintenanceCategoryLabel(record.categoryLabel, lang)}")
                }
                Text("${tr("Data", "Date", "Fecha")}: ${formatDate(record.dateMillis)}")
                if (truck != null) {
                    Text("${tr("Veículo", "Vehicle", "Vehículo")}: ${truck.name} (${truck.plate})")
                }
                if (record.odometerKm > 0L) {
                    Text("${tr("Odômetro", "Odometer", "Odómetro")}: ${formatKm(record.odometerKm)}")
                }
                if (record.workshop.isNotBlank()) {
                    Text("${tr("Oficina", "Workshop", "Taller")}: ${record.workshop}")
                }
                if (showTripInfo && linkedTrip != null) {
                    Text("${tr("Viagem", "Trip", "Viaje")}: ${linkedTrip.origin} → ${linkedTrip.destination}")
                }
                if (record.notes.isNotBlank()) {
                    Text("${tr("Observações", "Notes", "Notas")}: ${record.notes}")
                }
            }
        },
        confirmButton = {
            if (canEdit) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onEdit()
                    }
                ) {
                    Text(tr("Editar", "Edit", "Editar"))
                }
            } else if (showTripInfo && linkedTrip != null && onOpenTrip != null) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenTrip()
                    }
                ) {
                    Text(tr("Ver viagem", "View trip", "Ver viaje"))
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(tr("Fechar", "Close", "Cerrar"))
                }
            }
        },
        dismissButton = {
            if (canEdit || (showTripInfo && linkedTrip != null && onOpenTrip != null)) {
                TextButton(onClick = onDismiss) {
                    Text(tr("Fechar", "Close", "Cerrar"))
                }
            }
        }
    )
}
