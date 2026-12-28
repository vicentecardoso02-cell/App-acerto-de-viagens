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
            exp.category != ExpenseCategory.MANUTENCAO &&
                (!isDriverMode || com.example.ui.components.isExpenseVisibleForDriver(exp, allTripById))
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
                    title = if (isDriverMode) "Aguardando veículo da empresa" else "Nenhum caminhão cadastrado",
                    description = if (isDriverMode) "Sincronize seu veículo em Configurações para lançar despesas." else "Cadastre um caminhão para lançar despesas e acompanhar os custos da frota.",
                    buttonLabel = if (isDriverMode) null else "Cadastrar Caminhão",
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
                        expenseCategoryFilter != null -> com.example.ui.components.expenseCategoryLabelForMode(expenseCategoryFilter!!, isDriverMode)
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
                                        text = "Categoria",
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
                                contentDescription = "Abrir categorias de despesa",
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
                            title = "Nenhuma despesa encontrada",
                            description = "Lance abastecimentos, pedágios, diárias ou outros gastos vinculados à viagem ativa.",
                            buttonLabel = "Registrar Despesa",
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
                            Text("Novo Abastecimento")
                        }
                    }
                } else {
                    item {
                        val fuelTotals = remember(visibleExpenses) {
                            val map = linkedMapOf<String, Pair<Double, Double>>() // type -> (liters, amount)
                            visibleExpenses
                                .filter { it.category == ExpenseCategory.COMBUSTIVEL }
                                .forEach { exp ->
                                    val entries = exp.fuelEntries
                                    if (entries.isNotEmpty()) {
                                        entries.forEach { entry ->
                                            val key = entry.fuelType.trim().ifBlank { "Diesel" }
                                            val prev = map[key] ?: (0.0 to 0.0)
                                            map[key] = (prev.first + entry.liters) to (prev.second + entry.totalValue)
                                        }
                                    } else {
                                        val key = "Diesel / Geral"
                                        val prev = map[key] ?: (0.0 to 0.0)
                                        map[key] = (prev.first + (exp.liters ?: 0.0)) to (prev.second + exp.amount)
                                    }
                                }
                            map.toList()
                        }
                        FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (fuelTotals.isNotEmpty()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                com.example.ui.i18n.tr(
                                                    "Total de abastecimento por combustível",
                                                    "Refueling total by fuel type",
                                                    "Total de combustible por tipo"
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            fuelTotals.forEach { (fuelName, pair) ->
                                                val (liters, amount) = pair
                                                val avgPrice = if (liters > 0.0) amount / liters else 0.0
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            fuelName,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        val detail = buildList {
                                                            if (liters > 0.0) add("${"%.2f".format(liters).replace(".", ",")} L")
                                                            if (avgPrice > 0.0) {
                                                                val avgWord = com.example.ui.i18n.tr("Med/Preço", "Avg/Price", "Prom/Precio")
                                                                add("$avgWord R$ ${"%.3f".format(avgPrice).replace(".", ",")}/L")
                                                            }
                                                        }.joinToString(" • ")
                                                        if (detail.isNotBlank()) {
                                                            Text(
                                                                detail,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        formatCurrency(amount),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = FrotaTheme.extra.loss
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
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
                                        Text("Nova Despesa", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                        Text("Abastec.", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    items(visibleExpenses, key = { "exp_${it.id}" }) { exp ->
                        val truck = truckMap[exp.truckId]
                        val linkedTrip = exp.tripId?.let { tripSummaryMap[it] }
                        val color = categoryColor(exp.category)
                        val canMutate = !isDriverMode || exp.isDriverCreated
                        val closedNote = if (isDriverMode) com.example.ui.components.closedTripCommissionNote(exp, allTripById) else null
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
                                        contentDescription = exp.categoryDisplayLabel,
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
                                        "${com.example.ui.components.expenseDisplayLabelForMode(exp, isDriverMode)} • ${truck?.name ?: com.example.ui.i18n.tr("Caminhão", "Truck", "Camión")} • ${formatDate(exp.dateMillis)}",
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
                                                add(entry.fuelType.ifBlank { "Combustível" })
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
                                                    contentDescription = "Editar despesa",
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
                                                        contentDescription = "Excluir despesa",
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
            title = { Text("Categorias de despesa") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CategoryPickerRow(
                        label = "Todas as categorias",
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
                                label = com.example.ui.components.expenseCategoryLabelForMode(cat, isDriverMode),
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
                            text = "Suas categorias",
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
                            Text("Gerenciar / Nova categoria")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCategoryPicker = false }) {
                    Text("Fechar")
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
        val closedNote = if (isDriverMode) com.example.ui.components.closedTripCommissionNote(exp, allTripById) else null
        val canEditDetail = !isDriverMode || exp.isDriverCreated
        AlertDialog(
            onDismissRequest = { detailExpense = null },
            title = { Text(exp.description.ifBlank { com.example.ui.components.expenseDisplayLabelForMode(exp, isDriverMode) }) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = formatCurrency(exp.amount),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = FrotaTheme.extra.loss
                    )
                    Text("${com.example.ui.i18n.tr("Categoria", "Category", "Categoría")}: ${com.example.ui.components.expenseDisplayLabelForMode(exp, isDriverMode)}")
                    Text("${com.example.ui.i18n.tr("Data", "Date", "Fecha")}: ${formatDate(exp.dateMillis)}")
                    if (truck != null) {
                        Text("${com.example.ui.i18n.tr("Veículo", "Vehicle", "Vehículo")}: ${truck.name} (${truck.plate})")
                    }
                    exp.odometerKm?.takeIf { it > 0L }?.let { km ->
                        Text("${com.example.ui.i18n.tr("Odômetro", "Odometer", "Odómetro")}: ${formatKm(km)}")
                    }
                    if (closedNote != null) {
                        Text(
                            text = closedNote,
                            color = FrotaTheme.extra.info,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else if (linkedTrip != null) {
                        Text("${com.example.ui.i18n.tr("Viagem", "Trip", "Viaje")}: ${linkedTrip.origin} → ${linkedTrip.destination}")
                    }
                    if (exp.category == ExpenseCategory.COMBUSTIVEL && exp.fuelEntries.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        exp.fuelEntries.forEach { fe ->
                            val details = buildList {
                                add(fe.fuelType.ifBlank { "Combustível" })
                                if (fe.liters > 0.0) add("${"%.2f".format(fe.liters).replace(".", ",")} L")
                                if (fe.pricePerLiter > 0.0) add("R$ ${"%.3f".format(fe.pricePerLiter).replace(".", ",")}/L")
                                add(formatCurrency(fe.totalValue))
                            }.joinToString(" • ")
                            Text(details, style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        exp.liters?.takeIf { it > 0.0 }?.let { l ->
                            Text("${com.example.ui.i18n.tr("Litros", "Liters", "Litros")}: ${"%.2f".format(l).replace(".", ",")} L")
                        }
                    }
                }
            },
            confirmButton = {
                if (canEditDetail) {
                    TextButton(
                        onClick = {
                            detailExpense = null
                            onEditExpense(exp)
                        }
                    ) {
                        Text(com.example.ui.i18n.tr("Editar", "Edit", "Editar"))
                    }
                } else {
                    TextButton(onClick = { detailExpense = null }) {
                        Text(com.example.ui.i18n.tr("Fechar", "Close", "Cerrar"))
                    }
                }
            },
            dismissButton = {
                if (canEditDetail) {
                    TextButton(onClick = { detailExpense = null }) {
                        Text(com.example.ui.i18n.tr("Fechar", "Close", "Cerrar"))
                    }
                }
            }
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
                    contentDescription = "Selecionada",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
