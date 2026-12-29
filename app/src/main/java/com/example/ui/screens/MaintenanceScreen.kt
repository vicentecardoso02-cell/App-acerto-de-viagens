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
import com.example.ui.components.MaintenanceDetailDialog
import com.example.ui.components.MaintenanceUrgencyBadge
import com.example.ui.components.PlateTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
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
    val lang = LocalAppLanguage.current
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
                    title = if (isDriverMode) tr("Aguardando veículo da empresa", "Waiting for company vehicle", "Esperando vehículo de la empresa") else tr("Nenhum caminhão cadastrado", "No trucks registered", "Ningún camión registrado"),
                    description = if (isDriverMode) tr("Sincronize seu veículo em Configurações para registrar manutenções.", "Sync your vehicle in Settings to log maintenance.", "Sincroniza tu vehículo en Ajustes para registrar mantenimientos.") else tr("Cadastre um caminhão para registrar serviços e planos preventivos de manutenção.", "Register a truck to log services and preventive maintenance plans.", "Registra un camión para registrar servicios y planes preventivos de mantenimiento."),
                    buttonLabel = if (isDriverMode) null else tr("Cadastrar Caminhão", "Register Truck", "Registrar Camión"),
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
                            tr("Total exibido (${state.maintenanceRecords.size})", "Displayed total (${state.maintenanceRecords.size})", "Total mostrado (${state.maintenanceRecords.size})"),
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
                                Text(tr("Plano km", "km Plan", "Plan km"), maxLines = 1)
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
                            Text(tr("Nova Manutenção", "New Maintenance", "Nuevo Mantenimiento"), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                contentDescription = tr("Manutenção", "Maintenance", "Mantenimiento"),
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
                                        text = AppLocale.maintenanceCategoryLabel(rec.categoryLabel, lang),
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
                                "${truck?.name ?: tr("Caminhão", "Truck", "Camión")} • ${formatKm(rec.odometerKm)} • ${formatDate(rec.dateMillis)}",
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
                                        contentDescription = tr("Voltar para lembrete", "Return to reminder", "Volver a recordatorio"),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        tr("Voltar p/ lembrete", "Back to reminder", "Volver a record."),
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
                                            contentDescription = tr("Editar manutenção", "Edit maintenance", "Editar mantenimiento"),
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
                                                contentDescription = tr("Excluir manutenção", "Delete maintenance", "Eliminar mantenimiento"),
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
                    title = tr("Planos Preventivos (${state.maintenanceStatuses.size})", "Preventive Plans (${state.maintenanceStatuses.size})", "Planes Preventivos (${state.maintenanceStatuses.size})"),
                    subtitle = tr("Monitorados automaticamente pelo odômetro", "Automatically tracked by odometer", "Monitoreados automáticamente por odómetro"),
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
                                        text = tr("Lembrete ativo", "Active reminder", "Recordatorio activo"),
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
                                "${tr("Próx.", "Next", "Próx.")}: ${formatKm(status.plan.nextDueKm)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (status.remainingKm <= 0L) tr("Venceu há ${formatKm(-status.remainingKm)}", "Overdue by ${formatKm(-status.remainingKm)}", "Venció hace ${formatKm(-status.remainingKm)}")
                                else tr("Faltam ${formatKm(status.remainingKm)}", "${formatKm(status.remainingKm)} remaining", "Faltan ${formatKm(status.remainingKm)}"),
                                style = MaterialTheme.typography.labelMedium,
                                color = barColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        status.plan.dueDateMillis?.let { dueMillis ->
                            val dateStatus = when {
                                status.remainingDays == null -> formatDate(dueMillis)
                                status.remainingDays < 0L -> tr("Venceu há ${-status.remainingDays} dia(s)", "Overdue by ${-status.remainingDays} day(s)", "Venció hace ${-status.remainingDays} día(s)")
                                status.remainingDays == 0L -> tr("Vence hoje", "Due today", "Vence hoy")
                                else -> tr("Faltam ${status.remainingDays} dia(s)", "${status.remainingDays} day(s) left", "Faltan ${status.remainingDays} día(s)")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${tr("Data prevista", "Target date", "Fecha prevista")}: ${formatDate(dueMillis)}",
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
                                    Text(tr("Concluir Revisão", "Complete Service", "Completar Revisión"))
                                }
                                IconButton(onClick = { onEditPlan(status.plan) }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = tr("Editar plano", "Edit plan", "Editar plan"))
                                }
                                IconButton(onClick = { onDeletePlan(status.plan) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = tr("Excluir plano", "Delete plan", "Eliminar plan"),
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
        val linkedTripSummary = if (isDriverMode) null else rec.tripId?.let { tripSummaryMap[it] }
        MaintenanceDetailDialog(
            record = rec,
            truck = truck,
            linkedTrip = linkedTripSummary?.trip,
            showTripInfo = !isDriverMode,
            canEdit = !isDriverMode || rec.isDriverCreated,
            onDismiss = { detailRecord = null },
            onEdit = { onEditRecord(rec) },
            onOpenTrip = if (!isDriverMode && linkedTripSummary != null) {
                { onOpenTripDetail(linkedTripSummary) }
            } else null
        )
    }
}
