package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.model.MaintenanceUrgency
import com.example.data.model.TripFinancialSummary
import com.example.ui.components.CompanyLockedCue
import com.example.ui.components.DriverEntryBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FrotaCard
import com.example.ui.components.MaintenanceUrgencyBadge
import com.example.ui.components.PlateTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetUiState

@Composable
fun MaintenanceScreen(
    state: FleetUiState,
    onSelectTruck: (Int?) -> Unit,
    onAddTruck: () -> Unit,
    onAddPlan: () -> Unit,
    onEditPlan: (MaintenancePlanEntity) -> Unit,
    onDeletePlan: (MaintenancePlanEntity) -> Unit,
    onCompletePlan: (MaintenancePlanEntity) -> Unit,
    onAddService: () -> Unit,
    onEditRecord: (MaintenanceRecordEntity) -> Unit = {},
    onDeleteRecord: (MaintenanceRecordEntity) -> Unit,
    onRevertMaintenanceToReminder: (MaintenanceRecordEntity) -> Unit = {},
    onOpenTripDetail: (TripFinancialSummary) -> Unit,
    isDriverMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val truckMap = remember(state.trucks) { state.trucks.associateBy { it.id } }
    val tripSummaryMap = remember(state.tripSummaries) { state.tripSummaries.associateBy { it.trip.id } }
    var detailRecord by remember { mutableStateOf<MaintenanceRecordEntity?>(null) }
    val totalMaintenanceCost = remember(state.maintenanceRecords) {
        state.maintenanceRecords.sumOf { it.cost }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.trucks.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = if (isDriverMode) "Aguardando veículo da empresa" else "Nenhum caminhão cadastrado",
                    description = if (isDriverMode) "Sincronize seu veículo em Configurações para registrar manutenções." else "Cadastre um caminhão para registrar serviços e planos preventivos de manutenção.",
                    buttonLabel = if (isDriverMode) null else "Cadastrar Caminhão",
                    onButtonClick = if (isDriverMode) null else onAddTruck,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            return@LazyColumn
        }

        // Summary + primary action card matching Despesas layout
        item {
            FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Total exibido (${state.maintenanceRecords.size})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            formatCurrency(totalMaintenanceCost),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = FrotaTheme.extra.warning
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isDriverMode) {
                            OutlinedButton(
                                onClick = onAddPlan,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .testTag("add_plan_tab_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Plano km", maxLines = 1)
                            }
                        }
                        Button(
                            onClick = onAddService,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("add_maintenance_tab_button")
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nova Manutenção", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Completed Service History
        val visibleRecords = if (isDriverMode) {
            val allTripById = state.allTrips.associateBy { it.id }
            state.maintenanceRecords.filter { com.example.ui.components.isMaintenanceVisibleForDriver(it, allTripById) }
        } else {
            state.maintenanceRecords
        }
        item {
            SectionHeader(
                title = com.example.ui.i18n.tr(
                    "Histórico de Manutenções (${visibleRecords.size})",
                    "Maintenance History (${visibleRecords.size})",
                    "Historial de Mantenimientos (${visibleRecords.size})"
                ),
                subtitle = com.example.ui.i18n.tr(
                    "Serviços realizados e custos registrados",
                    "Completed services and recorded costs",
                    "Servicios realizados y costos registrados"
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (visibleRecords.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = com.example.ui.i18n.tr("Nenhuma manutenção encontrada", "No maintenance found", "Ningún mantenimiento encontrado"),
                    description = com.example.ui.i18n.tr(
                        "Registre trocas de óleo, pneus, freios ou outros serviços da frota.",
                        "Log oil changes, tires, brakes, or other fleet services.",
                        "Registra cambios de aceite, neumáticos, frenos u otros servicios."
                    ),
                    buttonLabel = com.example.ui.i18n.tr("Registrar Manutenção", "Log Maintenance", "Registrar Mantenimiento"),
                    onButtonClick = onAddService,
                    showIllustration = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(visibleRecords, key = { "maint_rec_${it.id}" }) { rec ->
                val truck = truckMap[rec.truckId]
                val linkedTrip = if (isDriverMode) null else rec.tripId?.let { tripSummaryMap[it] }
                val canMutateRec = !isDriverMode || rec.isDriverCreated
                FrotaCard(
                    isHighlightedDriver = rec.isDriverCreated,
                    onClick = { detailRecord = rec },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .testTag("maintenance_card_${rec.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(FrotaTheme.extra.warningContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Build,
                                contentDescription = "Manutenção",
                                tint = FrotaTheme.extra.warning,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (rec.isDriverCreated) {
                                    DriverEntryBadge()
                                }
                                if (rec.categoryLabel.isNotBlank()) {
                                    StatusBadge(
                                        text = rec.categoryLabel,
                                        textColor = FrotaTheme.extra.warning,
                                        backgroundColor = FrotaTheme.extra.warningContainer
                                    )
                                }
                            }
                            Text(
                                rec.serviceTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${truck?.name ?: "Caminhão"} • ${formatKm(rec.odometerKm)} • ${formatDate(rec.dateMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (linkedTrip != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Route,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "${linkedTrip.trip.origin} → ${linkedTrip.trip.destination}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (rec.workshop.isNotBlank()) {
                                Text(
                                    rec.workshop,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!isDriverMode && canMutateRec && rec.id in state.reminderMaintenanceIds) {
                                TextButton(
                                    onClick = { onRevertMaintenanceToReminder(rec) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("revert_maintenance_to_reminder_${rec.id}")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Undo,
                                        contentDescription = "Voltar para lembrete",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Voltar p/ lembrete",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            if (rec.cost > 0) {
                                Text(
                                    "-${formatCurrency(rec.cost)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FrotaTheme.extra.loss,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (canMutateRec) {
                                Row {
                                    IconButton(
                                        onClick = { onEditRecord(rec) },
                                        modifier = Modifier.testTag("edit_maintenance_${rec.id}")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Editar manutenção",
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!isDriverMode) {
                                        IconButton(
                                            onClick = { onDeleteRecord(rec) },
                                            modifier = Modifier.testTag("delete_maintenance_${rec.id}")
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Excluir manutenção",
                                                modifier = Modifier.size(20.dp),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            } else {
                                CompanyLockedCue(modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }
        }

        // Preventive Plans Section
        if (state.maintenanceStatuses.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    title = "Planos Preventivos (${state.maintenanceStatuses.size})",
                    subtitle = "Monitorados automaticamente pelo odômetro",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(state.maintenanceStatuses, key = { "maint_plan_${it.plan.id}" }) { status ->
                val barColor = when (status.urgency) {
                    MaintenanceUrgency.OK -> FrotaTheme.extra.profit
                    MaintenanceUrgency.ATENCAO -> FrotaTheme.extra.warning
                    MaintenanceUrgency.VENCIDA -> FrotaTheme.extra.loss
                }
                val canMutatePlan = !isDriverMode
                FrotaCard(
                    isHighlightedDriver = status.plan.isDriverCreated,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (status.plan.isDriverCreated) {
                                    DriverEntryBadge(modifier = Modifier.padding(bottom = 3.dp))
                                }
                                Text(
                                    status.plan.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        status.truckName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    PlateTag(plate = status.truckPlate)
                                    StatusBadge(
                                        text = "Lembrete ativo",
                                        textColor = FrotaTheme.extra.info,
                                        backgroundColor = FrotaTheme.extra.infoContainer
                                    )
                                }
                            }
                            MaintenanceUrgencyBadge(status.urgency)
                        }

                        LinearProgressIndicator(
                            progress = { status.progressFraction },
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Próx.: ${formatKm(status.plan.nextDueKm)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (status.remainingKm <= 0L) "Venceu há ${formatKm(-status.remainingKm)}"
                                else "Faltam ${formatKm(status.remainingKm)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = barColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        status.plan.dueDateMillis?.let { dueMillis ->
                            val dateStatus = when {
                                status.remainingDays == null -> formatDate(dueMillis)
                                status.remainingDays < 0L -> "Venceu há ${-status.remainingDays} dia(s)"
                                status.remainingDays == 0L -> "Vence hoje"
                                else -> "Faltam ${status.remainingDays} dia(s)"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Data prevista: ${formatDate(dueMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    dateStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (status.remainingDays != null && status.remainingDays <= 7L) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (canMutatePlan) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onCompletePlan(status.plan) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FrotaTheme.extra.profit),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Concluir Revisão")
                                }
                                IconButton(onClick = { onEditPlan(status.plan) }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Editar plano")
                                }
                                IconButton(onClick = { onDeletePlan(status.plan) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Excluir plano",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                CompanyLockedCue()
                            }
                        }
                    }
                }
            }
        }
    }

    detailRecord?.let { rec ->
        val truck = truckMap[rec.truckId]
        val linkedTrip = if (isDriverMode) null else rec.tripId?.let { tripSummaryMap[it] }
        val canEditDetail = !isDriverMode || rec.isDriverCreated
        AlertDialog(
            onDismissRequest = { detailRecord = null },
            title = { Text(rec.serviceTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (rec.cost > 0.0) {
                        Text(
                            text = formatCurrency(rec.cost),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = FrotaTheme.extra.loss
                        )
                    }
                    if (rec.categoryLabel.isNotBlank()) {
                        Text("${com.example.ui.i18n.tr("Categoria", "Category", "Categoría")}: ${rec.categoryLabel}")
                    }
                    Text("${com.example.ui.i18n.tr("Data", "Date", "Fecha")}: ${formatDate(rec.dateMillis)}")
                    if (truck != null) {
                        Text("${com.example.ui.i18n.tr("Veículo", "Vehicle", "Vehículo")}: ${truck.name} (${truck.plate})")
                    }
                    if (rec.odometerKm > 0L) {
                        Text("${com.example.ui.i18n.tr("Odômetro", "Odometer", "Odómetro")}: ${formatKm(rec.odometerKm)}")
                    }
                    if (rec.workshop.isNotBlank()) {
                        Text("${com.example.ui.i18n.tr("Oficina", "Workshop", "Taller")}: ${rec.workshop}")
                    }
                    if (!isDriverMode && linkedTrip != null) {
                        Text("${com.example.ui.i18n.tr("Viagem", "Trip", "Viaje")}: ${linkedTrip.trip.origin} → ${linkedTrip.trip.destination}")
                    }
                    if (rec.notes.isNotBlank()) {
                        Text("${com.example.ui.i18n.tr("Observações", "Notes", "Notas")}: ${rec.notes}")
                    }
                }
            },
            confirmButton = {
                if (canEditDetail) {
                    TextButton(
                        onClick = {
                            detailRecord = null
                            onEditRecord(rec)
                        }
                    ) {
                        Text(com.example.ui.i18n.tr("Editar", "Edit", "Editar"))
                    }
                } else if (!isDriverMode && linkedTrip != null) {
                    TextButton(
                        onClick = {
                            detailRecord = null
                            onOpenTripDetail(linkedTrip)
                        }
                    ) {
                        Text(com.example.ui.i18n.tr("Ver viagem", "View trip", "Ver viaje"))
                    }
                } else {
                    TextButton(onClick = { detailRecord = null }) {
                        Text(com.example.ui.i18n.tr("Fechar", "Close", "Cerrar"))
                    }
                }
            },
            dismissButton = {
                if (canEditDetail || (!isDriverMode && linkedTrip != null)) {
                    TextButton(onClick = { detailRecord = null }) {
                        Text(com.example.ui.i18n.tr("Fechar", "Close", "Cerrar"))
                    }
                }
            }
        )
    }
}
