package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.ReminderType
import com.example.data.local.TripEntity
import com.example.data.local.TripFreightEntity
import com.example.data.local.TripStatus
import com.example.data.local.TruckEntity
import com.example.data.model.TripFinancialSummary
import com.example.notifications.ReminderAlertHelper
import com.example.ui.components.CompanyLockedCue
import com.example.ui.components.DriverEntryBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExpenseDetailDialog
import com.example.ui.components.ExtraFreightPaymentPartitionsCard
import com.example.ui.components.FrotaCard
import com.example.ui.components.MaintenanceDetailDialog
import com.example.ui.components.PlateTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TripPaymentPartitionsCard
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.closedTripCommissionNote
import com.example.ui.components.driverHighlightRow
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetUiState

@Composable
fun DashboardScreen(
    state: FleetUiState,
    onSelectTruck: (Int?) -> Unit,
    onAddTruck: () -> Unit,
    onAddTrip: () -> Unit,
    onAddExpense: () -> Unit,
    onAddFueling: () -> Unit = onAddExpense,
    onEditExpense: (ExpenseEntity) -> Unit = {},
    onDeleteExpense: (ExpenseEntity) -> Unit = {},
    onRevertExpenseToReminder: (ExpenseEntity) -> Unit = {},
    onRevertIncomeToReminder: (IncomeEntity) -> Unit = {},
    onAddMaintenance: () -> Unit,
    onEditMaintenance: (MaintenanceRecordEntity) -> Unit = {},
    onDeleteMaintenance: (MaintenanceRecordEntity) -> Unit = {},
    onRevertMaintenanceToReminder: (MaintenanceRecordEntity) -> Unit = {},
    onOpenTripDetail: (TripFinancialSummary) -> Unit,
    onToggleAdvance: (TripEntity) -> Unit,
    onToggleBalance: (TripEntity) -> Unit,
    onEditPayment: (TripEntity) -> Unit,
    onEditPrimaryFreight: (TripEntity) -> Unit,
    onToggleDirection: (TripEntity) -> Unit,
    onAddExtraFreight: (TripFinancialSummary) -> Unit,
    onEditExtraFreight: (TripFinancialSummary, TripFreightEntity) -> Unit,
    onDeleteExtraFreight: (TripFreightEntity) -> Unit,
    onToggleExtraAdvance: (TripFreightEntity) -> Unit,
    onToggleExtraBalance: (TripFreightEntity) -> Unit,
    onEditExtraPayment: (TripFreightEntity) -> Unit,
    onToggleExtraDirection: (TripFreightEntity) -> Unit,
    onCloseTrip: (TripFinancialSummary) -> Unit,
    onDeleteTrip: (TripFinancialSummary) -> Unit = {},
    onOpenReminders: () -> Unit = {},
    isDriverMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val truckMap = remember(state.trucks) { state.trucks.associateBy { it.id } }
    val tripById = remember(state.allTrips) { state.allTrips.associateBy { it.id } }
    val tripSummaryById = remember(state.tripSummaries) { state.tripSummaries.associateBy { it.trip.id } }
    var detailExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var detailMaintenance by remember { mutableStateOf<MaintenanceRecordEntity?>(null) }
    val activeTrips = state.tripSummaries.filter { it.trip.status == TripStatus.EM_ANDAMENTO }
    val primaryActiveTrip = activeTrips.firstOrNull()
    var expandedTripId by remember { mutableStateOf<Int?>(null) }
    val focusedTrip = expandedTripId?.let { id -> activeTrips.firstOrNull { it.trip.id == id } }
    if (expandedTripId != null && focusedTrip == null) {
        expandedTripId = null
    }

    BackHandler(enabled = focusedTrip != null) {
        expandedTripId = null
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // First-time Welcome Hero Banner
        if (state.trucks.isEmpty()) {
            item {
                WelcomeHeroCard(
                    onAddTruck = onAddTruck,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                EmptyStatePanel(
                    title = if (isDriverMode) {
                        tr("Aguardando veículo da empresa", "Waiting for company vehicle", "Esperando vehículo de la empresa")
                    } else {
                        tr("Sua operação começa pelo caminhão", "Your operation starts with the truck", "Tu operación comienza con el camión")
                    },
                    description = if (isDriverMode) {
                        tr(
                            "A empresa ainda não vinculou um veículo ao seu login neste dispositivo. Sincronize na nuvem em Configurações.",
                            "The company has not linked a vehicle to your login yet. Sync from cloud in Settings.",
                            "La empresa aún no vinculó un vehículo a tu acceso. Sincroniza en Ajustes."
                        )
                    } else {
                        tr(
                            "Cadastre seus veículos com odômetro atual para controlar fretes, despesas, manutenções e relatórios financeiros.",
                            "Register your vehicles with current odometer to track freights, expenses, maintenance, and financial reports.",
                            "Registra tus vehículos con odómetro actual para controlar fletes, gastos, mantenimientos e informes financieros."
                        )
                    },
                    buttonLabel = if (isDriverMode) null else tr("Cadastrar Primeiro Caminhão", "Register First Truck", "Registrar Primer Camión"),
                    onButtonClick = if (isDriverMode) null else onAddTruck,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            return@LazyColumn
        }

        // Quick action buttons above the active trip
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isDriverMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Nova Viagem", "New Trip", "Nuevo Viaje"),
                            icon = Icons.Rounded.Route,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            enabled = true,
                            onClick = onAddTrip,
                            testTag = "panel_btn_new_trip",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("+ Frete", "+ Freight", "+ Flete"),
                            icon = Icons.Rounded.Add,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            enabled = primaryActiveTrip != null,
                            onClick = { primaryActiveTrip?.let(onAddExtraFreight) },
                            testTag = "panel_btn_add_freight",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Nova Despesa", "New Expense", "Nuevo Gasto"),
                            icon = Icons.Rounded.ReceiptLong,
                            containerColor = FrotaTheme.extra.lossContainer,
                            contentColor = FrotaTheme.extra.loss,
                            enabled = true,
                            onClick = onAddExpense,
                            testTag = "panel_btn_new_expense",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Nova Manut.", "New Maint.", "Nuevo Mant."),
                            icon = Icons.Rounded.Build,
                            containerColor = FrotaTheme.extra.warningContainer,
                            contentColor = FrotaTheme.extra.warning,
                            enabled = true,
                            onClick = onAddMaintenance,
                            testTag = "panel_btn_new_maintenance",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Novo Lembrete", "New Reminder", "Nuevo Record."),
                            icon = Icons.Rounded.NotificationsActive,
                            containerColor = FrotaTheme.extra.infoContainer,
                            contentColor = FrotaTheme.extra.info,
                            enabled = true,
                            onClick = onOpenReminders,
                            testTag = "panel_btn_reminder",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Novo Abast.", "New Fuel", "Nuevo Comb."),
                            icon = Icons.Rounded.LocalGasStation,
                            containerColor = FrotaTheme.extra.profitContainer,
                            contentColor = FrotaTheme.extra.profit,
                            enabled = true,
                            onClick = onAddFueling,
                            testTag = "panel_btn_new_fueling",
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Nova Despesa", "New Expense", "Nuevo Gasto"),
                            icon = Icons.Rounded.ReceiptLong,
                            containerColor = FrotaTheme.extra.lossContainer,
                            contentColor = FrotaTheme.extra.loss,
                            enabled = true,
                            onClick = onAddExpense,
                            testTag = "panel_btn_new_expense",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Novo Abast.", "New Fuel", "Nuevo Comb."),
                            icon = Icons.Rounded.LocalGasStation,
                            containerColor = FrotaTheme.extra.profitContainer,
                            contentColor = FrotaTheme.extra.profit,
                            enabled = true,
                            onClick = onAddFueling,
                            testTag = "panel_btn_new_fueling",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardActionButton(
                            label = com.example.ui.i18n.tr("Nova Manut.", "New Maint.", "Nuevo Mant."),
                            icon = Icons.Rounded.Build,
                            containerColor = FrotaTheme.extra.warningContainer,
                            contentColor = FrotaTheme.extra.warning,
                            enabled = true,
                            onClick = onAddMaintenance,
                            testTag = "panel_btn_new_maintenance",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (isDriverMode) {
            val driverTruckFilterId = state.selectedTruckId
            val allTripById = state.allTrips.associateBy { it.id }
            val driverFuelings = state.filteredExpenses
                .filter { it.category == ExpenseCategory.COMBUSTIVEL && com.example.ui.components.isExpenseVisibleForDriver(it, allTripById) }
                .sortedByDescending { it.dateMillis }
            val driverExpenses = state.filteredExpenses
                .filter {
                    it.category != ExpenseCategory.COMBUSTIVEL &&
                        it.category != ExpenseCategory.MANUTENCAO &&
                        com.example.ui.components.isExpenseVisibleForDriver(it, allTripById)
                }
                .sortedByDescending { it.dateMillis }
            val driverMaintenances = state.maintenanceRecords
                .filter {
                    (driverTruckFilterId == null || it.truckId == driverTruckFilterId) &&
                        com.example.ui.components.isMaintenanceVisibleForDriver(it, allTripById)
                }
                .sortedByDescending { it.dateMillis }

            if (driverFuelings.isEmpty() && driverExpenses.isEmpty() && driverMaintenances.isEmpty()) {
                item(key = "driver_dashboard_empty") {
                    EmptyStatePanel(
                        title = com.example.ui.i18n.tr("Nenhum lançamento ainda", "No entries yet", "Ningún registro todavía"),
                        description = com.example.ui.i18n.tr(
                            "Use os botões acima para registrar despesas, abastecimentos ou manutenções do seu veículo.",
                            "Use the buttons above to log expenses, fuel or maintenance for your vehicle.",
                            "Usa los botones de arriba para registrar gastos, combustible o mantenimientos."
                        ),
                        showIllustration = false,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (driverFuelings.isNotEmpty()) {
                item(key = "driver_fuelings_header") {
                    SectionHeader(
                        title = tr("Abastecimentos (${driverFuelings.size})", "Fueling (${driverFuelings.size})", "Combustible (${driverFuelings.size})"),
                        subtitle = formatCurrency(driverFuelings.sumOf { it.amount }),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "driver_fuelings_card") {
                    FrotaCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("driver_fuelings_section")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            driverFuelings.forEachIndexed { idx, exp ->
                                val color = categoryColor(exp.category)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { detailExpense = exp }
                                        .driverHighlightRow(exp.isDriverCreated),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(color.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(exp.category),
                                            contentDescription = exp.customCategoryLabel.trim().ifBlank { AppLocale.expenseCategoryLabel(exp.category, lang) },
                                            tint = color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (exp.isDriverCreated) {
                                            DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                        }
                                        Text(
                                            text = exp.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val meta = buildList {
                                            add(formatDate(exp.dateMillis))
                                            exp.odometerKm?.takeIf { it > 0L }?.let { add(formatKm(it)) }
                                            exp.liters?.takeIf { it > 0 }?.let { add("${"%.2f".format(it).replace(".", ",")} L") }
                                        }.joinToString(" • ")
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "-${formatCurrency(exp.amount)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = FrotaTheme.extra.loss
                                        )
                                        if (exp.isDriverCreated) {
                                            IconButton(onClick = { onEditExpense(exp) }) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = tr("Editar abastecimento", "Edit fueling", "Editar combustible"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                                if (idx < driverFuelings.lastIndex) {
                                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }

            if (driverExpenses.isNotEmpty()) {
                item(key = "driver_expenses_header") {
                    SectionHeader(
                        title = tr("Despesas (${driverExpenses.size})", "Expenses (${driverExpenses.size})", "Gastos (${driverExpenses.size})"),
                        subtitle = formatCurrency(driverExpenses.sumOf { it.amount }),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "driver_expenses_card") {
                    FrotaCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("driver_expenses_section")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            driverExpenses.forEachIndexed { idx, exp ->
                                val color = categoryColor(exp.category)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { detailExpense = exp }
                                        .driverHighlightRow(exp.isDriverCreated),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(color.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(exp.category),
                                            contentDescription = exp.customCategoryLabel.trim().ifBlank { AppLocale.expenseCategoryLabel(exp.category, lang) },
                                            tint = color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (exp.isDriverCreated) {
                                            DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                        }
                                        Text(
                                            text = exp.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val closedNote = com.example.ui.components.closedTripCommissionNote(exp, allTripById, lang)
                                        val meta = buildList {
                                            add(com.example.ui.components.expenseDisplayLabelForMode(exp, true, lang))
                                            add(formatDate(exp.dateMillis))
                                            exp.odometerKm?.takeIf { it > 0L }?.let { add(formatKm(it)) }
                                        }.joinToString(" • ")
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (closedNote != null) {
                                            Text(
                                                text = closedNote,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = FrotaTheme.extra.info,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "-${formatCurrency(exp.amount)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = FrotaTheme.extra.loss
                                        )
                                        if (exp.isDriverCreated) {
                                            IconButton(onClick = { onEditExpense(exp) }) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = tr("Editar despesa", "Edit expense", "Editar gasto"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                                if (idx < driverExpenses.lastIndex) {
                                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }

            if (driverMaintenances.isNotEmpty()) {
                item(key = "driver_maint_header") {
                    SectionHeader(
                        title = tr("Manutenções (${driverMaintenances.size})", "Maintenance (${driverMaintenances.size})", "Mantenimientos (${driverMaintenances.size})"),
                        subtitle = formatCurrency(driverMaintenances.sumOf { it.cost }),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "driver_maint_card") {
                    FrotaCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("driver_maintenance_section")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            driverMaintenances.forEachIndexed { idx, rec ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { detailMaintenance = rec }
                                        .driverHighlightRow(rec.isDriverCreated),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(FrotaTheme.extra.warningContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Build,
                                            contentDescription = null,
                                            tint = FrotaTheme.extra.warning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (rec.isDriverCreated) {
                                            DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                        }
                                        Text(
                                            text = rec.serviceTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val meta = buildList {
                                            if (rec.odometerKm > 0L) add(formatKm(rec.odometerKm))
                                            add(formatDate(rec.dateMillis))
                                            if (rec.workshop.isNotBlank()) add(rec.workshop)
                                        }.joinToString(" • ")
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatCurrency(rec.cost),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = FrotaTheme.extra.loss
                                        )
                                        if (rec.isDriverCreated) {
                                            IconButton(onClick = { onEditMaintenance(rec) }) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = tr("Editar manutenção", "Edit maintenance", "Editar mantenimiento"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else {
                                            CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                                if (idx < driverMaintenances.lastIndex) {
                                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }
            return@LazyColumn
        }

        // Upcoming reminders summary (<= 3 days OR <= 1.500 km) above active trip (hidden when focusing a single trip)
        if (focusedTrip == null) {
            val nowMillis = System.currentTimeMillis()
            val truckById = state.trucks.associateBy { it.id }
            val upcomingReminders = ReminderAlertHelper.getUpcomingReminders(
                reminders = state.reminders,
                trucks = state.trucks,
                nowMillis = nowMillis
            )
            if (upcomingReminders.isNotEmpty()) {
                item(key = "upcoming_reminders_summary") {
                    UpcomingRemindersSummaryCard(
                        reminders = upcomingReminders,
                        truckById = truckById,
                        nowMillis = nowMillis,
                        onClick = onOpenReminders,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            item(key = "back_to_all_trips") {
                OutlinedButton(
                    onClick = { expandedTripId = null },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .height(48.dp)
                        .testTag("back_to_all_trips_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr("Voltar", "Back", "Volver"),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(com.example.ui.i18n.tr("Ver todas as viagens", "See all trips", "Ver todos los viajes"))
                }
            }
        }

        if (activeTrips.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = com.example.ui.i18n.tr("Nenhuma viagem em andamento", "No active trip", "Ningún viaje en curso"),
                    description = if (isDriverMode) {
                        com.example.ui.i18n.tr(
                            "Quando a empresa abrir uma viagem para seu veículo, ela aparecerá aqui. Você pode lançar despesas, abastecimentos e manutenções.",
                            "When the company starts a trip for your vehicle, it will show up here. You can still log expenses, fuel and maintenance.",
                            "Cuando la empresa abra un viaje para tu vehículo, aparecerá aquí. Puedes registrar gastos, combustible y mantenimientos."
                        )
                    } else {
                        com.example.ui.i18n.tr(
                            "Inicie um novo frete ou lance despesas, manutenções e diárias avulsas normalmente.",
                            "Start a new freight or log standalone expenses, maintenance and daily allowances anytime.",
                            "Inicia un nuevo flete o registra gastos, mantenimientos y viáticos sueltos cuando quieras."
                        )
                    },
                    buttonLabel = if (isDriverMode) null else com.example.ui.i18n.tr("Iniciar Viagem", "Start Trip", "Iniciar Viaje"),
                    onButtonClick = if (isDriverMode) null else onAddTrip,
                    showIllustration = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            val tripsToDisplay = if (focusedTrip != null) listOf(focusedTrip) else activeTrips
            items(tripsToDisplay, key = { "active_${it.trip.id}" }) { ts ->
                val isExpanded = expandedTripId == ts.trip.id
                val tripOperationalExpenses = ts.expenses.filter { it.category != ExpenseCategory.MANUTENCAO }
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1) Unified Active Trip Hero Summary Card (tap to expand/collapse details)
                    ActiveTripHeroCard(
                        summary = ts,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedTripId = if (isExpanded) null else ts.trip.id
                        },
                        onCloseTrip = { onCloseTrip(ts) },
                        onDeleteTrip = { onDeleteTrip(ts) },
                        showCloseButton = !isDriverMode
                    )

                    AnimatedVisibility(visible = isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // 2) Section Header for Freights & Destinations
                            SectionHeader(
                                title = tr("Fretes e Destinos (${ts.totalFreightsCount})", "Freights & Destinations (${ts.totalFreightsCount})", "Fletes y Destinos (${ts.totalFreightsCount})"),
                                subtitle = if (isDriverMode) {
                                    tr(
                                        "${ts.idaFreightsCount} Ida • ${ts.voltaFreightsCount} Volta — gerenciado pela empresa",
                                        "${ts.idaFreightsCount} Outbound • ${ts.voltaFreightsCount} Return — managed by company",
                                        "${ts.idaFreightsCount} Ida • ${ts.voltaFreightsCount} Vuelta — gestionado por la empresa"
                                    )
                                } else {
                                    tr(
                                        "${ts.idaFreightsCount} Ida • ${ts.voltaFreightsCount} Volta — toque na tag para alternar",
                                        "${ts.idaFreightsCount} Outbound • ${ts.voltaFreightsCount} Return — tap tag to toggle",
                                        "${ts.idaFreightsCount} Ida • ${ts.voltaFreightsCount} Vuelta — toca la etiqueta para alternar"
                                    )
                                }
                            )

                            // 3) Primary Freight Card (Frete 1)
                            TripPaymentPartitionsCard(
                                trip = ts.trip,
                                headerLabel = tr("Frete 1", "Freight 1", "Flete 1"),
                                onToggleAdvance = { onToggleAdvance(ts.trip) },
                                onToggleBalance = { onToggleBalance(ts.trip) },
                                onEditPayment = { onEditPayment(ts.trip) },
                                onEditFreight = { onEditPrimaryFreight(ts.trip) },
                                onToggleDirection = { onToggleDirection(ts.trip) },
                                readOnly = isDriverMode
                            )

                            // 4) Additional Freights & Destinations (Frete 2, 3...)
                            ts.extraFreights.forEachIndexed { idx, ef ->
                                ExtraFreightPaymentPartitionsCard(
                                    freight = ef,
                                    indexNumber = idx + 2,
                                    onToggleAdvance = { onToggleExtraAdvance(ef) },
                                    onToggleBalance = { onToggleExtraBalance(ef) },
                                    onEditPayment = { onEditExtraPayment(ef) },
                                    onEditFreight = { onEditExtraFreight(ts, ef) },
                                    onToggleDirection = { onToggleExtraDirection(ef) },
                                    onDeleteFreight = { onDeleteExtraFreight(ef) },
                                    readOnly = isDriverMode
                                )
                            }

                            // 5) Despesas vinculadas à viagem (sem manutenção)
                            SectionHeader(
                                title = tr("Despesas (${tripOperationalExpenses.size})", "Expenses (${tripOperationalExpenses.size})", "Gastos (${tripOperationalExpenses.size})"),
                                subtitle = formatCurrency(tripOperationalExpenses.sumOf { it.amount })
                            )

                            if (tripOperationalExpenses.isEmpty()) {
                                FrotaCard {
                                    Text(
                                        text = tr("Nenhuma despesa lançada nesta viagem ainda.", "No expenses logged on this trip yet.", "Ningún gasto registrado en este viaje todavía."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                FrotaCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        tripOperationalExpenses.forEachIndexed { idx, exp ->
                                            val color = categoryColor(exp.category)
                                            val canMutate = !isDriverMode || exp.isDriverCreated
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { detailExpense = exp }
                                                    .driverHighlightRow(exp.isDriverCreated),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(color.copy(alpha = 0.14f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = categoryIcon(exp.category),
                                                        contentDescription = exp.customCategoryLabel.trim().ifBlank { AppLocale.expenseCategoryLabel(exp.category, lang) },
                                                        tint = color,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    if (exp.isDriverCreated) {
                                                        DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                                    }
                                                    Text(
                                                        text = exp.description,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val meta = buildList {
                                                        add(exp.customCategoryLabel.trim().ifBlank { AppLocale.expenseCategoryLabel(exp.category, lang) })
                                                        add(formatDate(exp.dateMillis))
                                                        exp.odometerKm?.takeIf { it > 0L }?.let { add(formatKm(it)) }
                                                        exp.liters?.takeIf { it > 0 }?.let { add("${"%.1f".format(it)} L") }
                                                    }.joinToString(" • ")
                                                    Text(
                                                        text = meta,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (exp.category == com.example.data.local.ExpenseCategory.COMBUSTIVEL && exp.fuelEntries.isNotEmpty()) {
                                                        exp.fuelEntries.forEach { entry ->
                                                            val fuelLine = buildList {
                                                                add(entry.fuelType.ifBlank { tr("Combustível", "Fuel", "Combustible") })
                                                                if (entry.liters > 0.0) add("${"%.2f".format(entry.liters).replace(".", ",")} L")
                                                                add(formatCurrency(entry.totalValue))
                                                            }.joinToString(" • ")
                                                            Text(
                                                                text = fuelLine,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    }
                                                    if (!isDriverMode && canMutate && exp.id in state.reminderExpenseIds) {
                                                        TextButton(
                                                            onClick = { onRevertExpenseToReminder(exp) },
                                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                            modifier = Modifier.testTag("dashboard_revert_expense_${exp.id}")
                                                        ) {
                                                            Icon(
                                                                Icons.AutoMirrored.Rounded.Undo,
                                                                contentDescription = tr("Voltar para lembrete", "Return to reminder", "Volver a recordatorio"),
                                                                modifier = Modifier.size(14.dp)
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
                                                    Text(
                                                        text = "-${formatCurrency(exp.amount)}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = FrotaTheme.extra.loss
                                                    )
                                                    if (canMutate) {
                                                        Row {
                                                            IconButton(onClick = { onEditExpense(exp) }) {
                                                                Icon(
                                                                    Icons.Rounded.Edit,
                                                                    contentDescription = tr("Editar despesa", "Edit expense", "Editar gasto"),
                                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                            }
                                                            if (!isDriverMode) {
                                                                IconButton(onClick = { onDeleteExpense(exp) }) {
                                                                    Icon(
                                                                        Icons.Rounded.DeleteOutline,
                                                                        contentDescription = tr("Excluir despesa", "Delete expense", "Eliminar gasto"),
                                                                        tint = MaterialTheme.colorScheme.error,
                                                                        modifier = Modifier.size(18.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                                                    }
                                                }
                                            }
                                            if (idx < tripOperationalExpenses.lastIndex) {
                                                HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                            }
                                        }
                                    }
                                }
                            }

                            // 6) Manutenções vinculadas à viagem
                            SectionHeader(
                                title = tr("Manutenções (${ts.maintenanceRecords.size})", "Maintenance (${ts.maintenanceRecords.size})", "Mantenimientos (${ts.maintenanceRecords.size})"),
                                subtitle = formatCurrency(ts.maintenanceRecords.sumOf { it.cost })
                            )

                            if (ts.maintenanceRecords.isEmpty()) {
                                FrotaCard {
                                    Text(
                                        text = tr("Nenhuma manutenção registrada nesta viagem ainda.", "No maintenance logged on this trip yet.", "Ningún mantenimiento registrado en este viaje todavía."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                FrotaCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ts.maintenanceRecords.forEachIndexed { idx, rec ->
                                            val canMutateRec = !isDriverMode || rec.isDriverCreated
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { detailMaintenance = rec }
                                                    .driverHighlightRow(rec.isDriverCreated),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(FrotaTheme.extra.warningContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Build,
                                                        contentDescription = null,
                                                        tint = FrotaTheme.extra.warning,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    if (rec.isDriverCreated) {
                                                        DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                                    }
                                                    Text(
                                                        text = rec.serviceTitle,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val meta = buildList {
                                                        add(formatKm(rec.odometerKm))
                                                        add(formatDate(rec.dateMillis))
                                                        if (rec.workshop.isNotBlank()) add(rec.workshop)
                                                    }.joinToString(" • ")
                                                    Text(
                                                        text = meta,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (!isDriverMode && canMutateRec && rec.id in state.reminderMaintenanceIds) {
                                                        TextButton(
                                                            onClick = { onRevertMaintenanceToReminder(rec) },
                                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                            modifier = Modifier.testTag("dashboard_revert_maintenance_${rec.id}")
                                                        ) {
                                                            Icon(
                                                                Icons.AutoMirrored.Rounded.Undo,
                                                                contentDescription = tr("Voltar para lembrete", "Return to reminder", "Volver a recordatorio"),
                                                                modifier = Modifier.size(14.dp)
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
                                                    Text(
                                                        text = formatCurrency(rec.cost),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = FrotaTheme.extra.loss
                                                    )
                                                    if (canMutateRec) {
                                                        Row {
                                                            IconButton(onClick = { onEditMaintenance(rec) }) {
                                                                Icon(
                                                                    Icons.Rounded.Edit,
                                                                    contentDescription = tr("Editar manutenção", "Edit maintenance", "Editar mantenimiento"),
                                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                            }
                                                            if (!isDriverMode) {
                                                                IconButton(onClick = { onDeleteMaintenance(rec) }) {
                                                                    Icon(
                                                                        Icons.Rounded.DeleteOutline,
                                                                        contentDescription = tr("Excluir manutenção", "Delete maintenance", "Eliminar mantenimiento"),
                                                                        tint = MaterialTheme.colorScheme.error,
                                                                        modifier = Modifier.size(18.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                                                    }
                                                }
                                            }
                                            if (idx < ts.maintenanceRecords.lastIndex) {
                                                HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                            }
                                        }
                                    }
                                }
                            }

                            if (ts.incomes.isNotEmpty()) {
                                SectionHeader(
                                    title = tr("Rendas / Diárias (${ts.incomes.size})", "Income / Daily Allowance (${ts.incomes.size})", "Ingresos / Viáticos (${ts.incomes.size})"),
                                    subtitle = "${tr("Total", "Total", "Total")}: ${formatCurrency(ts.extraIncomeTotal)}"
                                )
                                FrotaCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ts.incomes.forEachIndexed { idx, inc ->
                                            val canMutateInc = !isDriverMode || inc.isDriverCreated
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .driverHighlightRow(inc.isDriverCreated),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    if (inc.isDriverCreated) {
                                                        DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                                    }
                                                    Text(
                                                        inc.description,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val incMeta = buildList {
                                                        add(inc.categoryLabel.ifBlank { tr("Diária", "Daily", "Viático") })
                                                        add(formatDate(inc.dateMillis))
                                                        inc.odometerKm?.takeIf { it > 0L }?.let { add(formatKm(it)) }
                                                    }.joinToString(" • ")
                                                    Text(
                                                        incMeta,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    if (!isDriverMode && canMutateInc && inc.id in state.reminderIncomeIds) {
                                                        TextButton(
                                                            onClick = { onRevertIncomeToReminder(inc) },
                                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                                            modifier = Modifier.testTag("revert_income_to_reminder_${inc.id}")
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
                                                    Text(
                                                        "+${formatCurrency(inc.amount)}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = FrotaTheme.extra.profit,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    if (!canMutateInc) {
                                                        CompanyLockedCue(modifier = Modifier.padding(top = 2.dp))
                                                    }
                                                }
                                            }
                                            if (idx < ts.incomes.lastIndex) {
                                                HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (focusedTrip == null && activeTrips.size > 1 && ts != activeTrips.last()) {
                        HorizontalDivider(
                            color = FrotaTheme.extra.borderSubtle,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Completed trips & standalone financial records (hidden when focusing a single active trip)
        if (focusedTrip == null) {
            val standaloneExpenses = state.filteredExpenses
                .filter { it.tripId == null && it.category != ExpenseCategory.MANUTENCAO }
                .sortedByDescending { it.dateMillis }
            val standaloneMaintenances = state.maintenanceRecords
                .filter { rec ->
                    rec.tripId == null &&
                        (state.selectedTruckId == null || rec.truckId == state.selectedTruckId)
                }
                .sortedByDescending { it.dateMillis }
            val allIncomes = state.filteredIncomes.sortedByDescending { it.dateMillis }
            val tripRevenue = state.tripSummaries.sumOf { it.totalFreightValue }
            val incomeTotal = allIncomes.sumOf { it.amount }
            val totalExpAll = state.filteredExpenses.filter { it.category != ExpenseCategory.MANUTENCAO }.sumOf { it.amount }
            val totalMaintAll = state.maintenanceRecords
                .filter { state.selectedTruckId == null || it.truckId == state.selectedTruckId }
                .sumOf { it.cost }
            val netBalanceAll = (tripRevenue + incomeTotal) - (totalExpAll + totalMaintAll)

            // Overall Financial Summary Strip (visible even with 0 trips when there is any entry)
            if (state.filteredExpenses.isNotEmpty() || standaloneMaintenances.isNotEmpty() || allIncomes.isNotEmpty() || state.tripSummaries.isNotEmpty()) {
                item(key = "dashboard_overall_summary") {
                    FrotaCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("dashboard_overall_summary_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = com.example.ui.i18n.tr(
                                    "Resumo Geral (com lançamentos avulsos)",
                                    "Overall Summary (including standalone)",
                                    "Resumen General (incluye sueltos)"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            com.example.ui.i18n.tr("Receita / Diárias", "Revenue / Daily", "Ingresos / Viáticos"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            formatCurrency(tripRevenue + incomeTotal),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = FrotaTheme.extra.profit,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            com.example.ui.i18n.tr("Desp. / Manut.", "Exp. / Maint.", "Gastos / Mant."),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            formatCurrency(totalExpAll + totalMaintAll),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = FrotaTheme.extra.loss,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.6f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        com.example.ui.i18n.tr("Saldo", "Balance", "Saldo"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        formatCurrency(netBalanceAll),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (netBalanceAll >= 0.0) FrotaTheme.extra.profit else FrotaTheme.extra.loss,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // All Rendas / Diárias on Dashboard
            if (allIncomes.isNotEmpty()) {
                item(key = "dashboard_all_incomes_header") {
                    SectionHeader(
                        title = com.example.ui.i18n.tr(
                            "Rendas / Diárias (${allIncomes.size})",
                            "Income / Daily Allowance (${allIncomes.size})",
                            "Ingresos / Viáticos (${allIncomes.size})"
                        ),
                        subtitle = formatCurrency(incomeTotal),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "dashboard_all_incomes_card") {
                    FrotaCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("dashboard_incomes_section")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            allIncomes.forEachIndexed { idx, inc ->
                                val canMutateInc = !isDriverMode || inc.isDriverCreated
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .driverHighlightRow(inc.isDriverCreated),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (inc.isDriverCreated) {
                                            DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                        }
                                        Text(
                                            text = inc.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val incMeta = buildList {
                                            add(inc.categoryLabel.ifBlank { com.example.ui.i18n.tr("Diária", "Daily", "Viático") })
                                            add(formatDate(inc.dateMillis))
                                            inc.odometerKm?.takeIf { it > 0L }?.let { add(formatKm(it)) }
                                            if (inc.tripId == null) add(com.example.ui.i18n.tr("Avulsa", "Standalone", "Suelto"))
                                        }.joinToString(" • ")
                                        Text(
                                            text = incMeta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (!isDriverMode && canMutateInc && inc.id in state.reminderIncomeIds) {
                                            TextButton(
                                                onClick = { onRevertIncomeToReminder(inc) },
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                                modifier = Modifier.testTag("dashboard_revert_income_${inc.id}")
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.Undo,
                                                    contentDescription = com.example.ui.i18n.tr("Voltar para lembrete", "Return to reminder", "Volver a recordatorio"),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    com.example.ui.i18n.tr("Voltar p/ lembrete", "Back to reminder", "Volver a record."),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "+${formatCurrency(inc.amount)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = FrotaTheme.extra.profit,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!canMutateInc) {
                                            CompanyLockedCue(modifier = Modifier.padding(top = 2.dp))
                                        }
                                    }
                                }
                                if (idx < allIncomes.lastIndex) {
                                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }

            // Standalone Expenses (without trip)
            if (standaloneExpenses.isNotEmpty()) {
                item(key = "dashboard_standalone_expenses_header") {
                    SectionHeader(
                        title = com.example.ui.i18n.tr(
                            "Despesas Avulsas (${standaloneExpenses.size})",
                            "Standalone Expenses (${standaloneExpenses.size})",
                            "Gastos Sueltos (${standaloneExpenses.size})"
                        ),
                        subtitle = formatCurrency(standaloneExpenses.sumOf { it.amount }),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "dashboard_standalone_expenses_card") {
                    FrotaCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("dashboard_standalone_expenses_section")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            standaloneExpenses.forEachIndexed { idx, exp ->
                                val color = categoryColor(exp.category)
                                val canMutateExp = !isDriverMode || exp.isDriverCreated
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { detailExpense = exp }
                                        .driverHighlightRow(exp.isDriverCreated),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(color.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(exp.category),
                                            contentDescription = exp.customCategoryLabel.trim().ifBlank { AppLocale.expenseCategoryLabel(exp.category, lang) },
                                            tint = color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (exp.isDriverCreated) {
                                            DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                        }
                                        Text(
                                            text = exp.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val meta = buildList {
                                            add(exp.customCategoryLabel.trim().ifBlank { AppLocale.expenseCategoryLabel(exp.category, lang) })
                                            add(formatDate(exp.dateMillis))
                                            exp.odometerKm?.takeIf { it > 0L }?.let { add(formatKm(it)) }
                                        }.joinToString(" • ")
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!isDriverMode && canMutateExp && exp.id in state.reminderExpenseIds) {
                                            TextButton(
                                                onClick = { onRevertExpenseToReminder(exp) },
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                modifier = Modifier.testTag("dashboard_standalone_revert_expense_${exp.id}")
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.Undo,
                                                    contentDescription = com.example.ui.i18n.tr("Voltar para lembrete", "Return to reminder", "Volver a recordatorio"),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    com.example.ui.i18n.tr("Voltar p/ lembrete", "Back to reminder", "Volver a record."),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "-${formatCurrency(exp.amount)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = FrotaTheme.extra.loss
                                        )
                                        if (canMutateExp) {
                                            Row {
                                                IconButton(onClick = { onEditExpense(exp) }) {
                                                    Icon(
                                                        Icons.Rounded.Edit,
                                                        contentDescription = com.example.ui.i18n.tr("Editar despesa", "Edit expense", "Editar gasto"),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                if (!isDriverMode) {
                                                    IconButton(onClick = { onDeleteExpense(exp) }) {
                                                        Icon(
                                                            Icons.Rounded.DeleteOutline,
                                                            contentDescription = com.example.ui.i18n.tr("Excluir despesa", "Delete expense", "Eliminar gasto"),
                                                            tint = MaterialTheme.colorScheme.error,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                                if (idx < standaloneExpenses.lastIndex) {
                                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }

            // Standalone Maintenance (without trip)
            if (standaloneMaintenances.isNotEmpty()) {
                item(key = "dashboard_standalone_maint_header") {
                    SectionHeader(
                        title = com.example.ui.i18n.tr(
                            "Manutenções Avulsas (${standaloneMaintenances.size})",
                            "Standalone Maintenance (${standaloneMaintenances.size})",
                            "Mantenimientos Sueltos (${standaloneMaintenances.size})"
                        ),
                        subtitle = formatCurrency(standaloneMaintenances.sumOf { it.cost }),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "dashboard_standalone_maint_card") {
                    FrotaCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("dashboard_standalone_maintenance_section")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            standaloneMaintenances.forEachIndexed { idx, rec ->
                                val canMutateRec = !isDriverMode || rec.isDriverCreated
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { detailMaintenance = rec }
                                        .driverHighlightRow(rec.isDriverCreated),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(FrotaTheme.extra.warningContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Build,
                                            contentDescription = null,
                                            tint = FrotaTheme.extra.warning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (rec.isDriverCreated) {
                                            DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                        }
                                        Text(
                                            text = rec.serviceTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val meta = buildList {
                                            if (rec.odometerKm > 0L) add(formatKm(rec.odometerKm))
                                            add(formatDate(rec.dateMillis))
                                            if (rec.workshop.isNotBlank()) add(rec.workshop)
                                        }.joinToString(" • ")
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!isDriverMode && canMutateRec && rec.id in state.reminderMaintenanceIds) {
                                            TextButton(
                                                onClick = { onRevertMaintenanceToReminder(rec) },
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                modifier = Modifier.testTag("dashboard_standalone_revert_maint_${rec.id}")
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.Undo,
                                                    contentDescription = com.example.ui.i18n.tr("Voltar para lembrete", "Return to reminder", "Volver a recordatorio"),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    com.example.ui.i18n.tr("Voltar p/ lembrete", "Back to reminder", "Volver a record."),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatCurrency(rec.cost),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = FrotaTheme.extra.loss
                                        )
                                        if (canMutateRec) {
                                            Row {
                                                IconButton(onClick = { onEditMaintenance(rec) }) {
                                                    Icon(
                                                        Icons.Rounded.Edit,
                                                        contentDescription = com.example.ui.i18n.tr("Editar manutenção", "Edit maintenance", "Editar mantenimiento"),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                if (!isDriverMode) {
                                                    IconButton(onClick = { onDeleteMaintenance(rec) }) {
                                                        Icon(
                                                            Icons.Rounded.DeleteOutline,
                                                            contentDescription = com.example.ui.i18n.tr("Excluir manutenção", "Delete maintenance", "Eliminar mantenimiento"),
                                                            tint = MaterialTheme.colorScheme.error,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                                if (idx < standaloneMaintenances.lastIndex) {
                                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = com.example.ui.i18n.tr(
                        "Viagens Finalizadas (${state.completedTripSummaries.size})",
                        "Completed Trips (${state.completedTripSummaries.size})",
                        "Viajes Finalizados (${state.completedTripSummaries.size})"
                    ),
                    subtitle = if (state.completedTripSummaries.isEmpty()) {
                        com.example.ui.i18n.tr("As viagens encerradas aparecerão aqui", "Closed trips will appear here", "Los viajes cerrados aparecerán aquí")
                    } else {
                        com.example.ui.i18n.tr("Toque em uma viagem para ver resumo completo", "Tap a trip to view full summary", "Toca un viaje para ver el resumen completo")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (state.completedTripSummaries.isEmpty()) {
                item {
                    FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = com.example.ui.i18n.tr("Nenhuma viagem finalizada ainda.", "No completed trips yet.", "Ningún viaje finalizado todavía."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(state.completedTripSummaries, key = { "completed_${it.trip.id}" }) { ts ->
                    TripSummaryRowCard(
                        summary = ts,
                        onClick = { onOpenTripDetail(ts) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    detailExpense?.let { exp ->
        val truck = truckMap[exp.truckId]
        val linkedTrip = exp.tripId?.let { tripById[it] }
        val closedNote = if (isDriverMode) closedTripCommissionNote(exp, tripById, lang) else null
        ExpenseDetailDialog(
            expense = exp,
            truck = truck,
            linkedTrip = linkedTrip,
            closedNote = closedNote,
            canEdit = !isDriverMode || exp.isDriverCreated,
            onDismiss = { detailExpense = null },
            onEdit = { onEditExpense(exp) }
        )
    }

    detailMaintenance?.let { rec ->
        val truck = truckMap[rec.truckId]
        val linkedTripSummary = if (isDriverMode) null else rec.tripId?.let { tripSummaryById[it] }
        MaintenanceDetailDialog(
            record = rec,
            truck = truck,
            linkedTrip = linkedTripSummary?.trip,
            showTripInfo = !isDriverMode,
            canEdit = !isDriverMode || rec.isDriverCreated,
            onDismiss = { detailMaintenance = null },
            onEdit = { onEditMaintenance(rec) },
            onOpenTrip = if (!isDriverMode && linkedTripSummary != null) {
                { onOpenTripDetail(linkedTripSummary) }
            } else null
        )
    }
}

@Composable
private fun ActiveTripHeroCard(
    summary: TripFinancialSummary,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onCloseTrip: () -> Unit,
    onDeleteTrip: () -> Unit = {},
    showCloseButton: Boolean = true
) {
    val trip = summary.trip
    val receivedFrac = if (summary.totalFreightValue > 0.0) {
        (summary.totalReceivedAmount / summary.totalFreightValue).toFloat().coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(FrotaTheme.extra.heroStart, FrotaTheme.extra.heroEnd)
                )
            )
            .clickable(onClick = onToggleExpand)
            .padding(18.dp)
            .testTag("active_trip_hero_${trip.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        summary.truckName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.truckPlate.isNotBlank()) PlateTag(plate = summary.truckPlate)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = tr("EM ANDAMENTO", "IN PROGRESS", "EN CURSO"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) tr("Recolher viagem", "Collapse trip", "Contraer viaje") else tr("Expandir viagem", "Expand trip", "Expandir viaje"),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (summary.totalFreightsCount > 1) {
                        "${trip.origin} → ${trip.destination} (+${summary.extraFreights.size})"
                    } else {
                        "${trip.origin} → ${trip.destination}"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tr("Saída", "Departure", "Salida")}: ${formatDate(trip.startDateMillis)} • ${formatKm(trip.odometerStartKm)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1)
                )
                Text(
                    text = if (isExpanded) tr("Toque para recolher", "Tap to collapse", "Toca para contraer") else tr("Toque para ver fretes, despesas e manutenções", "Tap to view freights, expenses and maintenance", "Toca para ver fletes, gastos y mantenimientos"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8)
                )
            }

            // Profit Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = tr("LUCRO ESTIMADO", "ESTIMATED PROFIT", "GANANCIA ESTIMADA"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1)
                    )
                    Text(
                        text = formatCurrency(summary.netProfit),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.netProfit >= 0.0) Color(0xFF34D399) else Color(0xFFF87171)
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "${tr("Margem", "Margin", "Margen")} ${"%.1f".format(summary.marginPercent)}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (summary.avgKmPerLiter > 0.0) {
                        Surface(
                            color = Color.White.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${tr("Média", "Avg", "Prom.")} ${"%.2f".format(summary.avgKmPerLiter).replace(".", ",")} km/L",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF93C5FD),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Totals strip: Fretes(+Rendas) | Despesas on row 1, Manutenção on row 2 (zero truncation)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val revLabel = if (summary.extraIncomeTotal > 0.0) {
                    tr("Receita (${summary.totalFreightsCount}+)", "Revenue (${summary.totalFreightsCount}+)", "Ingresos (${summary.totalFreightsCount}+)")
                } else {
                    if (summary.totalFreightsCount > 1) tr("Fretes (${summary.totalFreightsCount})", "Freights (${summary.totalFreightsCount})", "Fletes (${summary.totalFreightsCount})") else tr("Frete", "Freight", "Flete")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeroStatColumn(revLabel, formatCurrency(summary.totalRevenue), Color(0xFF34D399), Modifier.weight(1f), Alignment.Start)
                    HeroStatColumn(tr("Despesas", "Expenses", "Gastos"), formatCurrency(summary.operationalExpensesTotal), Color(0xFFF87171), Modifier.weight(1f), Alignment.End)
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("Manutenção", "Maintenance", "Mantenimiento"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1
                    )
                    Text(
                        text = formatCurrency(summary.effectiveMaintenanceTotal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFBBF24),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Consolidated Advance & Balance Progress
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${tr("Adiantamento", "Advance", "Anticipo")}: ${formatCurrency(summary.totalAdvanceAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = "${tr("Saldo", "Balance", "Saldo")}: ${formatCurrency(summary.totalBalanceAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                    Text(
                        text = "${tr("Recebido", "Received", "Recibido")} ${(receivedFrac * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (receivedFrac >= 1f) Color(0xFF34D399) else Color.White
                    )
                }
                LinearProgressIndicator(
                    progress = { receivedFrac },
                    color = if (receivedFrac >= 1f) Color(0xFF34D399) else MaterialTheme.colorScheme.primary,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp))
                )
            }

            if (showCloseButton) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onCloseTrip,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("active_trip_close_button_${trip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = com.example.ui.i18n.tr("Fechar Viagem", "Close Trip", "Cerrar Viaje"),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isExpanded) {
                        OutlinedButton(
                            onClick = onDeleteTrip,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFF87171)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFFEF4444).copy(alpha = 0.16f),
                                contentColor = Color(0xFFFECACA)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("active_trip_delete_button_${trip.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = tr("Excluir viagem", "Delete trip", "Eliminar viaje"),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr("Excluir", "Delete", "Eliminar"),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFCBD5E1),
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun DashboardActionButton(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bg = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val fg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    Surface(
        color = bg,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UpcomingRemindersSummaryCard(
    reminders: List<ReminderEntity>,
    truckById: Map<Int, TruckEntity>,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    Surface(
        color = FrotaTheme.extra.warningContainer,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("upcoming_reminders_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(FrotaTheme.extra.warning.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = tr("Lembretes próximos", "Upcoming reminders", "Recordatorios próximos"),
                            tint = FrotaTheme.extra.warning,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = com.example.ui.i18n.tr(
                            "Lembretes próximos (${reminders.size})",
                            "Upcoming reminders (${reminders.size})",
                            "Recordatorios próximos (${reminders.size})"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = com.example.ui.i18n.tr("Ver todos", "See all", "Ver todos"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = FrotaTheme.extra.warning
                )
            }

            reminders.take(3).forEach { rem ->
                val truck = truckById[rem.truckId]
                val remainingKm = if (rem.targetOdometerKm != null && truck != null) {
                    rem.targetOdometerKm - truck.currentOdometerKm
                } else null
                val remainingDays = rem.targetDateMillis?.let { target ->
                    val diff = target - nowMillis
                    if (diff < 0L) -1L else (diff / 86_400_000L)
                }
                val isOverdue = (remainingKm != null && remainingKm <= 0L) ||
                    (remainingDays != null && remainingDays < 0L)

                val triggerText = buildList {
                    if (remainingDays != null) {
                        add(
                            when {
                                remainingDays < 0L -> tr("Vencido", "Overdue", "Vencido")
                                remainingDays == 0L -> tr("Hoje", "Today", "Hoy")
                                remainingDays == 1L -> tr("Amanhã", "Tomorrow", "Mañana")
                                else -> tr("Em ${remainingDays}d", "In ${remainingDays}d", "En ${remainingDays}d")
                            }
                        )
                    }
                    if (remainingKm != null) {
                        add(
                            if (remainingKm <= 0L) tr("KM atingido", "KM reached", "KM alcanzado")
                            else tr("Faltam ${formatKm(remainingKm)}", "${formatKm(remainingKm)} remaining", "Faltan ${formatKm(remainingKm)}")
                        )
                    }
                    if (rem.amount > 0.0) {
                        add(formatCurrency(rem.amount))
                    }
                }.joinToString(" • ")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rem.title,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (triggerText.isNotBlank()) {
                            Text(
                                text = triggerText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOverdue) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(
                        text = rem.customTypeLabel.trim().ifBlank { AppLocale.reminderTypeLabel(rem.type, lang) },
                        textColor = when (rem.type) {
                            ReminderType.DESPESA -> FrotaTheme.extra.loss
                            ReminderType.MANUTENCAO -> FrotaTheme.extra.warning
                            ReminderType.GERAL -> FrotaTheme.extra.info
                            ReminderType.DIARIA -> FrotaTheme.extra.profit
                        },
                        backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                    )
                }
            }

            if (reminders.size > 3) {
                Text(
                    text = tr("+${reminders.size - 3} outro(s) lembrete(s) chegando", "+${reminders.size - 3} more upcoming reminder(s)", "+${reminders.size - 3} recordatorio(s) próximo(s)"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WelcomeHeroCard(
    onAddTruck: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_truck)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(24.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_hero_truck,
            contentDescription = tr("Caminhão rodoviário em rodovia brasileira ao amanhecer", "Highway truck on the road at sunrise", "Camión de carretera al amanecer"),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xEE0F172A),
                            Color(0xAA0F172A),
                            Color(0x220F172A)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = tr("CONTROLE DE FROTA", "FLEET CONTROL", "CONTROL DE FLOTA"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Column {
                Text(
                    text = tr("Cada km e frete sob controle", "Every km and freight under control", "Cada km y flete bajo control"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr("Lucro real por viagem, alertas de odômetro e relatórios completos.", "Real profit per trip, odometer alerts, and full reports.", "Ganancia real por viaje, alertas de odómetro e informes completos."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }
}

@Composable
fun TripSummaryRowCard(
    summary: TripFinancialSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onShare: (() -> Unit)? = null
) {
    val lang = LocalAppLanguage.current
    val trip = summary.trip
    val hasPending = trip.status == TripStatus.CONCLUIDA && summary.hasPendingPayments
    val (badgeBg, badgeFg) = when {
        hasPending -> MaterialTheme.colorScheme.error to Color.White
        trip.status == TripStatus.EM_ANDAMENTO -> FrotaTheme.extra.infoContainer to FrotaTheme.extra.info
        trip.status == TripStatus.CONCLUIDA -> FrotaTheme.extra.profitContainer to FrotaTheme.extra.profit
        else -> FrotaTheme.extra.lossContainer to FrotaTheme.extra.loss
    }
    val cardColor = if (hasPending) FrotaTheme.extra.lossContainer else MaterialTheme.colorScheme.surface
    val cardBorder = if (hasPending) {
        BorderStroke(1.5.dp, FrotaTheme.extra.loss)
    } else {
        BorderStroke(1.dp, FrotaTheme.extra.borderSubtle)
    }
    Surface(
        color = cardColor,
        shape = RoundedCornerShape(18.dp),
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(if (hasPending) "completed_trip_pending_${trip.id}" else "completed_trip_card_${trip.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${trip.origin} → ${trip.destination}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (onShare != null) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("share_trip_button_${trip.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = tr("Compartilhar viagem", "Share trip", "Compartir viaje"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    StatusBadge(
                        text = if (hasPending) tr("PENDÊNCIA", "PENDING", "PENDIENTE") else AppLocale.tripStatusLabel(trip.status, lang),
                        textColor = badgeFg,
                        backgroundColor = badgeBg
                    )
                }
            }
            if (hasPending) {
                val pendingTotal = summary.totalPendingAdvanceAmount + summary.totalPendingBalanceAmount
                Text(
                    text = "${tr("Pagamento pendente", "Pending payment", "Pago pendiente")}: ${formatCurrency(pendingTotal)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = FrotaTheme.extra.loss
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        summary.truckName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (summary.truckPlate.isNotBlank()) PlateTag(plate = summary.truckPlate)
                }
                Text(
                    formatDate(trip.endDateMillis ?: trip.startDateMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (summary.totalFreightsCount > 1) tr("Fretes (${summary.totalFreightsCount})", "Freights (${summary.totalFreightsCount})", "Fletes (${summary.totalFreightsCount})") else tr("Frete", "Freight", "Flete"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            formatCurrency(summary.totalFreightValue),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            tr("Manutenção", "Maintenance", "Mantenimiento"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            formatCurrency(summary.effectiveMaintenanceTotal),
                            style = MaterialTheme.typography.titleSmall,
                            color = FrotaTheme.extra.warning,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.55f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tr("Despesas", "Expenses", "Gastos"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            formatCurrency(summary.operationalExpensesTotal),
                            style = MaterialTheme.typography.titleSmall,
                            color = FrotaTheme.extra.loss,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(
                            tr("Lucro", "Profit", "Ganancia"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            formatCurrency(summary.netProfit),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (summary.netProfit >= 0) FrotaTheme.extra.profit else FrotaTheme.extra.loss,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val operationalCount = summary.expenses.count { it.category != ExpenseCategory.MANUTENCAO }
                val countsLabel = buildList {
                    add(tr("${summary.idaFreightsCount} Ida • ${summary.voltaFreightsCount} Volta", "${summary.idaFreightsCount} Outbound • ${summary.voltaFreightsCount} Return", "${summary.idaFreightsCount} Ida • ${summary.voltaFreightsCount} Vuelta"))
                    if (summary.distanceKm > 0L) add(formatKm(summary.distanceKm))
                    add(tr("$operationalCount desp.", "$operationalCount exp.", "$operationalCount gtos."))
                    if (summary.maintenanceRecords.isNotEmpty()) add(tr("${summary.maintenanceRecords.size} manut.", "${summary.maintenanceRecords.size} maint.", "${summary.maintenanceRecords.size} mant."))
                }.joinToString(" • ")
                Text(
                    countsLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val hasPerFuelConsumption = trip.status == TripStatus.CONCLUIDA &&
                    summary.distanceKm > 0L &&
                    summary.fuelBreakdown.isNotEmpty()
                val bottomLine = buildList {
                    add("${tr("Margem", "Margin", "Margen")} ${"%.1f".format(summary.marginPercent)}%")
                    if (summary.distanceKm > 0L) add("${formatCurrency(summary.revenuePerKm)}/km")
                    if (!hasPerFuelConsumption && summary.avgKmPerLiter > 0.0) {
                        add("${"%.2f".format(summary.avgKmPerLiter).replace(".", ",")} km/L")
                    }
                }.joinToString(" • ")
                Text(
                    bottomLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasPerFuelConsumption) {
                    val fuelConsumptionLine = summary.fuelBreakdown.mapNotNull { fb ->
                        if (fb.liters > 0.0) {
                            val kmPerL = summary.distanceKm.toDouble() / fb.liters
                            "${fb.fuelType}: ${"%.2f".format(kmPerL).replace(".", ",")} km/L"
                        } else null
                    }.joinToString(" • ")
                    if (fuelConsumptionLine.isNotEmpty()) {
                        Text(
                            fuelConsumptionLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
