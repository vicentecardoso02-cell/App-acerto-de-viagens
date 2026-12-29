package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.CustomExpenseCategoryEntity
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.TripStatus
import com.example.data.model.TripFinancialSummary
import com.example.ui.components.CompanyLockedCue
import com.example.ui.components.CustomCategoryManagerDialog
import com.example.ui.components.DriverEntryBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FrotaCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetUiState

@Composable
fun TripsExpensesScreen(
    state: FleetUiState,
    onSelectTruck: (Int?) -> Unit,
    onAddTruck: () -> Unit,
    onAddTrip: () -> Unit,
    onAddExpense: () -> Unit,
    onAddFueling: () -> Unit = {},
    onAddMaintenance: () -> Unit,
    onOpenTripDetail: (TripFinancialSummary) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onRevertExpenseToReminder: (ExpenseEntity) -> Unit = {},
    onDeleteMaintenance: (MaintenanceRecordEntity) -> Unit,
    onAddCustomCategory: (String) -> Unit,
    onUpdateCustomCategory: (CustomExpenseCategoryEntity, String) -> Unit = { _, _ -> },
    onDeleteCustomCategory: (CustomExpenseCategoryEntity) -> Unit,
    isDriverMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lang = com.example.ui.i18n.LocalAppLanguage.current
    var expenseCategoryFilter by remember { mutableStateOf<ExpenseCategory?>(null) }
    var customCategoryFilter by remember { mutableStateOf<String?>(null) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var detailExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    val truckMap = remember(state.trucks) { state.trucks.associateBy { it.id } }
    val allTripById = remember(state.allTrips) { state.allTrips.associateBy { it.id } }
    val tripSummaryMap = remember(state.tripSummaries) { state.tripSummaries.associateBy { it.trip.id } }
    val nonMaintenanceExpenses = remember(state.filteredExpenses, allTripById, isDriverMode) {
        state.filteredExpenses.filter { exp ->
            val trip = exp.tripId?.let { allTripById[it] }
            val isCompletedTripExpense = trip != null && trip.status == TripStatus.CONCLUIDA
            exp.category != ExpenseCategory.MANUTENCAO && (
                if (isDriverMode) {
                    com.example.ui.components.isExpenseVisibleForDriver(exp, allTripById)
                } else {
                    !isCompletedTripExpense
                }
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.trucks.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = if (isDriverMode) {
                        com.example.ui.i18n.tr("Aguardando veículo da empresa", "Waiting for company vehicle", "Esperando vehículo de la empresa")
                    } else {
                        com.example.ui.i18n.tr("Nenhum caminhão cadastrado", "No truck registered", "Ningún camión registrado")
                    },
                    description = if (isDriverMode) {
                        com.example.ui.i18n.tr("Sincronize seu veículo em Configurações para lançar despesas.", "Sync your vehicle in Settings to log expenses.", "Sincroniza tu vehículo en Ajustes para registrar gastos.")
                    } else {
                        com.example.ui.i18n.tr("Cadastre um caminhão para lançar despesas e acompanhar os custos da frota.", "Register a truck to log expenses and track fleet costs.", "Registra un camión para registrar gastos y seguir costos.")
                    },
                    buttonLabel = if (isDriverMode) null else com.example.ui.i18n.tr("Cadastrar Caminhão", "Register Truck", "Registrar Camión"),
                    onButtonClick = if (isDriverMode) null else onAddTruck,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            return@LazyColumn
        }

        run {
                item {
                    val activeLabel = when {
                        customCategoryFilter != null -> customCategoryFilter!!
                        expenseCategoryFilter != null -> com.example.ui.components.expenseCategoryLabelForMode(expenseCategoryFilter!!, isDriverMode, lang)
                        else -> com.example.ui.i18n.tr("Todas as categorias", "All categories", "Todas las categorías")
                    }
                    val activeIcon = when {
                        customCategoryFilter != null -> Icons.Rounded.Label
                        expenseCategoryFilter != null -> categoryIcon(expenseCategoryFilter!!)
                        else -> Icons.Rounded.Label
                    }
                    val activeTint = when {
                        expenseCategoryFilter != null -> categoryColor(expenseCategoryFilter!!)
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, FrotaTheme.extra.borderSubtle, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showCategoryPicker = true }
                            .testTag("expense_category_box_selector")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(activeTint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = activeIcon,
                                        contentDescription = null,
                                        tint = activeTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = com.example.ui.i18n.tr("Categoria", "Category", "Categoría"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = activeLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = com.example.ui.i18n.tr("Abrir categorias de despesa", "Open expense categories", "Abrir categorías de gastos"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                val visibleExpenses = when {
                    customCategoryFilter != null -> nonMaintenanceExpenses.filter {
                        it.customCategoryLabel.equals(customCategoryFilter, ignoreCase = true)
                    }
                    expenseCategoryFilter != null -> nonMaintenanceExpenses.filter {
                        it.customCategoryLabel.isBlank() && it.category == expenseCategoryFilter
                    }
                    else -> nonMaintenanceExpenses
                }

                if (visibleExpenses.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            title = com.example.ui.i18n.tr("Nenhuma despesa encontrada", "No expenses found", "Ningún gasto encontrado"),
                            description = com.example.ui.i18n.tr(
                                "Lance abastecimentos, pedágios, diárias ou outros gastos vinculados à viagem ativa.",
                                "Log refueling, tolls, per diems or other expenses linked to the active trip.",
                                "Registra combustible, peajes, viáticos u otros gastos del viaje activo."
                            ),
                            buttonLabel = com.example.ui.i18n.tr("Registrar Despesa", "Log Expense", "Registrar Gasto"),
                            onButtonClick = onAddExpense,
                            showIllustration = false,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = onAddFueling,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(48.dp)
                                .testTag("add_fueling_empty_button")
                        ) {
                            Icon(
                                Icons.Rounded.LocalGasStation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(com.example.ui.i18n.tr("Novo Abastecimento", "New Refueling", "Nuevo Combustible"))
                        }
                    }
                } else {
                    item {
                        FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onAddExpense,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_expense_tab_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        com.example.ui.i18n.tr("Nova Despesa", "New Expense", "Nuevo Gasto"),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = onAddFueling,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_fueling_tab_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.LocalGasStation,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        com.example.ui.i18n.tr("Abastec.", "Fueling", "Combust."),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    items(visibleExpenses, key = { "exp_${it.id}" }) { exp ->
                        val truck = truckMap[exp.truckId]
                        val linkedTrip = exp.tripId?.let { tripSummaryMap[it] }
                        val color = categoryColor(exp.category)
                        val canMutate = !isDriverMode || exp.isDriverCreated
                        val closedNote = if (isDriverMode) com.example.ui.components.closedTripCommissionNote(exp, allTripById, lang) else null
                        FrotaCard(
                            isHighlightedDriver = exp.isDriverCreated,
                            onClick = { detailExpense = exp },
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .testTag("expense_card_${exp.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        categoryIcon(exp.category),
                                        contentDescription = com.example.ui.components.expenseDisplayLabelForMode(exp, isDriverMode, lang),
                                        tint = color,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (exp.isDriverCreated) {
                                        DriverEntryBadge()
                                    }
                                    Text(
                                        exp.description,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${com.example.ui.components.expenseDisplayLabelForMode(exp, isDriverMode, lang)} • ${truck?.name ?: com.example.ui.i18n.tr("Caminhão", "Truck", "Camión")} • ${formatDate(exp.dateMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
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
                                    if (linkedTrip != null && (!isDriverMode || closedNote == null)) {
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
                                    val fuelEntries = exp.fuelEntries
                                    if (exp.category == ExpenseCategory.COMBUSTIVEL && fuelEntries.isNotEmpty()) {
                                        fuelEntries.forEach { entry ->
                                            val entryLine = buildList {
                                                add(entry.fuelType.ifBlank { com.example.ui.i18n.tr("Combustível", "Fuel", "Combustible") })
                                                if (entry.liters > 0.0) add("${"%.2f".format(entry.liters).replace(".", ",")} L")
                                                if (entry.pricePerLiter > 0.0) add("R$ ${"%.3f".format(entry.pricePerLiter).replace(".", ",")}/L")
                                                add(formatCurrency(entry.totalValue))
                                            }.joinToString(" • ")
                                            Text(
                                                entryLine,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        exp.odometerKm?.takeIf { it > 0 }?.let { km ->
                                            Text(
                                                formatKm(km),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        val extraMeta = buildList {
                                            exp.liters?.takeIf { it > 0 }?.let { add("${"%.1f".format(it)} L") }
                                            exp.odometerKm?.takeIf { it > 0 }?.let { add(formatKm(it)) }
                                        }.joinToString(" • ")
                                        if (extraMeta.isNotBlank()) {
                                            Text(
                                                extraMeta,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (!isDriverMode && canMutate && exp.id in state.reminderExpenseIds) {
                                        TextButton(
                                            onClick = { onRevertExpenseToReminder(exp) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                            modifier = Modifier.testTag("revert_expense_to_reminder_${exp.id}")
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.Undo,
                                                contentDescription = com.example.ui.i18n.tr("Voltar para lembrete", "Back to reminder", "Volver a recordatorio"),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                com.example.ui.i18n.tr("Voltar p/ lembrete", "Back to reminder", "Volver a aviso"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "-${formatCurrency(exp.amount)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = FrotaTheme.extra.loss
                                    )
                                    if (canMutate) {
                                        Row {
                                            IconButton(onClick = { onEditExpense(exp) }) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = com.example.ui.i18n.tr("Editar despesa", "Edit expense", "Editar gasto"),
                                                    modifier = Modifier.size(18.dp),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (!isDriverMode) {
                                                IconButton(
                                                    onClick = { onDeleteExpense(exp) },
                                                    modifier = Modifier.testTag("delete_expense_${exp.id}")
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.DeleteOutline,
                                                        contentDescription = com.example.ui.i18n.tr("Excluir despesa", "Delete expense", "Eliminar gasto"),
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
            }
        }

    if (showCategoryPicker) {
        AlertDialog(
            onDismissRequest = { showCategoryPicker = false },
            title = { Text(com.example.ui.i18n.tr("Categorias de despesa", "Expense categories", "Categorías de gastos")) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CategoryPickerRow(
                        label = com.example.ui.i18n.tr("Todas as categorias", "All categories", "Todas las categorías"),
                        icon = Icons.Rounded.Label,
                        tint = MaterialTheme.colorScheme.primary,
                        selected = expenseCategoryFilter == null && customCategoryFilter == null,
                        onClick = {
                            expenseCategoryFilter = null
                            customCategoryFilter = null
                            showCategoryPicker = false
                        }
                    )
                    HorizontalDivider(
                        color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    ExpenseCategory.entries
                        .filter { cat ->
                            cat != ExpenseCategory.MANUTENCAO &&
                                (!isDriverMode || (cat != ExpenseCategory.PNEUS && cat != ExpenseCategory.SEGURO))
                        }
                        .forEach { cat ->
                            CategoryPickerRow(
                                label = com.example.ui.components.expenseCategoryLabelForMode(cat, isDriverMode, lang),
                                icon = categoryIcon(cat),
                                tint = categoryColor(cat),
                                selected = customCategoryFilter == null && expenseCategoryFilter == cat,
                                onClick = {
                                    expenseCategoryFilter = cat
                                    customCategoryFilter = null
                                    showCategoryPicker = false
                                }
                            )
                        }
                    if (state.customExpenseCategories.isNotEmpty()) {
                        HorizontalDivider(
                            color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.6f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Text(
                            text = com.example.ui.i18n.tr("Suas categorias", "Your categories", "Tus categorías"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        state.customExpenseCategories.forEach { custom ->
                            CategoryPickerRow(
                                label = custom.name,
                                icon = Icons.Rounded.Label,
                                tint = MaterialTheme.colorScheme.primary,
                                selected = customCategoryFilter.equals(custom.name, ignoreCase = true),
                                onClick = {
                                    expenseCategoryFilter = null
                                    customCategoryFilter = custom.name
                                    showCategoryPicker = false
                                }
                            )
                        }
                    }
                    if (!isDriverMode) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                showCategoryPicker = false
                                showCategoryManager = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("manage_categories_chip")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(com.example.ui.i18n.tr("Gerenciar / Nova categoria", "Manage / New category", "Gestionar / Nueva categoría"))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCategoryPicker = false }) {
                    Text(com.example.ui.i18n.tr("Fechar", "Close", "Cerrar"))
                }
            }
        )
    }

    if (showCategoryManager) {
        CustomCategoryManagerDialog(
            customCategories = state.customExpenseCategories,
            onDismiss = { showCategoryManager = false },
            onAddCategory = onAddCustomCategory,
            onUpdateCategory = { cat, newName ->
                onUpdateCustomCategory(cat, newName)
                if (customCategoryFilter.equals(cat.name, ignoreCase = true)) {
                    customCategoryFilter = newName.trim()
                }
            },
            onDeleteCategory = { cat ->
                onDeleteCustomCategory(cat)
                if (customCategoryFilter.equals(cat.name, ignoreCase = true)) {
                    customCategoryFilter = null
                }
            }
        )
    }

    detailExpense?.let { exp ->
        val truck = truckMap[exp.truckId]
        val linkedTrip = exp.tripId?.let { allTripById[it] }
        val closedNote = if (isDriverMode) com.example.ui.components.closedTripCommissionNote(exp, allTripById, lang) else null
        val canEditDetail = !isDriverMode || exp.isDriverCreated
        com.example.ui.components.ExpenseDetailDialog(
            expense = exp,
            truck = truck,
            linkedTrip = linkedTrip,
            closedNote = closedNote,
            canEdit = canEditDetail,
            onDismiss = { detailExpense = null },
            onEdit = { onEditExpense(exp) }
        )
    }
}

@Composable
private fun CategoryPickerRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = com.example.ui.i18n.tr("Selecionada", "Selected", "Seleccionada"),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
