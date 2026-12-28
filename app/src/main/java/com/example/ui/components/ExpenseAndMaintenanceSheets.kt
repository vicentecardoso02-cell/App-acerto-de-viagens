package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.LocalGasStation
import com.example.data.local.CustomExpenseCategoryEntity
import com.example.data.local.CustomMaintenanceCategoryEntity
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.FuelEntry
import com.example.data.local.FuelEntryCodec
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.PlaceType
import com.example.data.local.SavedFuelTypeEntity
import com.example.data.local.SavedPlaceEntity
import com.example.data.local.TripEntity
import com.example.data.local.TruckEntity
import com.example.data.model.DateHelpers
import com.example.data.model.OdometerCheckpoint
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.model.OdometerValidator

enum class TirePanelMode(val label: String) {
    PNEUS("PNEUS"),
    RODAS("RODAS")
}

data class ServiceFormDraft(
    val truckId: Int?,
    val tripId: Int?,
    val planToComplete: MaintenancePlanEntity? = null,
    val existingRecord: MaintenanceRecordEntity? = null,
    val returnToTripId: Int? = null,
    val title: String = "",
    val categoryLabel: String = "Pneus",
    val odoText: String = "",
    val costText: String = "",
    val workshop: String = "",
    val notes: String = "",
    val dateMillis: Long = DateHelpers.todayNoonMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormSheet(
    trucks: List<TruckEntity>,
    trips: List<TripEntity>,
    defaultTruckId: Int?,
    defaultTripId: Int? = null,
    existingExpense: ExpenseEntity? = null,
    initialCategory: ExpenseCategory = ExpenseCategory.PEDAGIO,
    isFueling: Boolean = false,
    customCategories: List<CustomExpenseCategoryEntity> = emptyList(),
    savedPlaces: List<SavedPlaceEntity> = emptyList(),
    savedFuelTypes: List<SavedFuelTypeEntity> = emptyList(),
    odometerCheckpoints: List<OdometerCheckpoint> = emptyList(),
    lastRecordedOdometerKm: Long? = null,
    recentDescriptions: List<String> = emptyList(),
    expensesForSuggestions: List<ExpenseEntity> = emptyList(),
    isDriverMode: Boolean = false,
    onAddCustomCategory: (String) -> Unit = {},
    onUpdateCustomCategory: (CustomExpenseCategoryEntity, String) -> Unit = { _, _ -> },
    onDeleteCustomCategory: (CustomExpenseCategoryEntity) -> Unit = {},
    onAddFuelType: (String) -> Unit = {},
    onUpdateFuelType: (SavedFuelTypeEntity, String) -> Unit = { _, _ -> },
    onDeleteFuelType: (SavedFuelTypeEntity) -> Unit = {},
    onSavePlace: (SavedPlaceEntity) -> Unit = {},
    onDeletePlace: (SavedPlaceEntity) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedTruckId = remember(existingExpense, defaultTripId, defaultTruckId, trucks, trips) {
        existingExpense?.truckId
            ?: defaultTripId?.let { tid -> trips.firstOrNull { it.id == tid }?.truckId }
            ?: defaultTruckId
            ?: trucks.firstOrNull()?.id
            ?: 0
    }
    var selectedTripId by remember {
        mutableStateOf(existingExpense?.tripId ?: defaultTripId)
    }
    var category by remember {
        mutableStateOf(
            when {
                existingExpense != null -> existingExpense.category
                isFueling -> ExpenseCategory.COMBUSTIVEL
                initialCategory == ExpenseCategory.MANUTENCAO -> ExpenseCategory.PEDAGIO
                else -> initialCategory
            }
        )
    }
    val fuelingMode = category == ExpenseCategory.COMBUSTIVEL
    var selectedCustomCategory by remember {
        mutableStateOf(existingExpense?.customCategoryLabel ?: "")
    }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var showTripPicker by remember { mutableStateOf(false) }
    var showFuelTypeManager by remember { mutableStateOf(false) }
    var showPlaceManager by remember { mutableStateOf(false) }
    var amountText by remember {
        mutableStateOf(existingExpense?.amount?.let { "%.2f".format(it).replace(".", ",") } ?: "")
    }
    var description by remember { mutableStateOf(existingExpense?.description ?: "") }
    var notes by remember { mutableStateOf(existingExpense?.notes ?: "") }
    var nextRowId by remember { mutableIntStateOf(1) }
    var fuelRows by remember {
        val initialEntries = existingExpense?.fuelEntries.orEmpty()
        val initialRows = when {
            initialEntries.isNotEmpty() -> initialEntries.mapIndexed { idx, entry ->
                FuelRowState(
                    id = idx,
                    fuelType = entry.fuelType.ifBlank { "Diesel S10" },
                    valueText = if (entry.totalValue > 0.0) "%.2f".format(entry.totalValue).replace(".", ",") else "",
                    litersText = if (entry.liters > 0.0) "%.2f".format(entry.liters).replace(".", ",") else "",
                    pricePerLiterText = if (entry.pricePerLiter > 0.0) "%.3f".format(entry.pricePerLiter).replace(".", ",") else "",
                    editedFields = listOf("value", "liters")
                )
            }
            existingExpense?.category == ExpenseCategory.COMBUSTIVEL -> {
                val amt = existingExpense.amount
                val lit = existingExpense.liters ?: 0.0
                val ppl = if (amt > 0.0 && lit > 0.0) amt / lit else 0.0
                listOf(
                    FuelRowState(
                        id = 0,
                        fuelType = "Diesel S10",
                        valueText = if (amt > 0.0) "%.2f".format(amt).replace(".", ",") else "",
                        litersText = if (lit > 0.0) "%.2f".format(lit).replace(".", ",") else "",
                        pricePerLiterText = if (ppl > 0.0) "%.3f".format(ppl).replace(".", ",") else "",
                        editedFields = listOf("value", "liters")
                    )
                )
            }
            else -> listOf(
                FuelRowState(id = 0, fuelType = "Diesel S10"),
                FuelRowState(id = 1, fuelType = "Arla 32")
            )
        }
        nextRowId = initialRows.size
        mutableStateOf(initialRows)
    }

    val selectedTruck = trucks.firstOrNull { it.id == selectedTruckId }
    var odoText by remember {
        mutableStateOf(existingExpense?.odometerKm?.takeIf { it > 0L }?.toString() ?: "")
    }
    var dateMillis by remember {
        mutableLongStateOf(existingExpense?.dateMillis ?: System.currentTimeMillis())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val availableTrips = trips.filter { it.truckId == selectedTruckId }
    val availableFuelTypes = remember(savedFuelTypes) {
        (DEFAULT_FUEL_TYPES + savedFuelTypes.map { it.name }).distinctBy { it.lowercase() }
    }
    val effectiveLastKm = lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when {
                    fuelingMode && existingExpense == null -> "Novo Abastecimento"
                    fuelingMode -> "Editar Abastecimento"
                    existingExpense == null -> "Nova Despesa"
                    else -> "Editar Despesa"
                },
                style = MaterialTheme.typography.headlineSmall
            )

            val activeCategoryLabel = when {
                selectedCustomCategory.isNotBlank() -> selectedCustomCategory
                category == ExpenseCategory.COMBUSTIVEL -> "Abastecimento"
                isDriverMode && category == ExpenseCategory.DIARIA -> "Gorjeta"
                else -> category.label
            }
            val activeCategoryIcon = if (selectedCustomCategory.isNotBlank()) Icons.Rounded.Label else categoryIcon(category)
            val activeCategoryTint = if (selectedCustomCategory.isNotBlank()) MaterialTheme.colorScheme.primary else categoryColor(category)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showCategoryPicker = true }
                    .testTag("expense_form_category_box")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = activeCategoryIcon,
                            contentDescription = null,
                            tint = activeCategoryTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Categoria",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = activeCategoryLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Selecionar categoria",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (fuelingMode) {
                Column {
                    OutlinedTextField(
                        value = odoText,
                        onValueChange = { odoText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                        label = { Text("Quilometragem / Odômetro (km)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth().testTag("expense_odometer_input")
                    )
                    LastOdometerHint(lastKm = effectiveLastKm)
                }

                MultiFuelEntriesSection(
                    rows = fuelRows,
                    availableFuelTypes = availableFuelTypes,
                    onUpdateRow = { idx, updated ->
                        fuelRows = fuelRows.toMutableList().also { it[idx] = updated }
                        errorMsg = null
                    },
                    onAddRow = {
                        val defaultNextFuel = availableFuelTypes.firstOrNull { cand ->
                            fuelRows.none { it.fuelType.equals(cand, ignoreCase = true) }
                        } ?: availableFuelTypes.firstOrNull() ?: "Diesel S10"
                        fuelRows = fuelRows + FuelRowState(id = nextRowId++, fuelType = defaultNextFuel)
                    },
                    onRemoveRow = { idx ->
                        if (fuelRows.size > 1) {
                            fuelRows = fuelRows.toMutableList().also { it.removeAt(idx) }
                        }
                    },
                    onOpenFuelTypeManager = { showFuelTypeManager = true }
                )
            } else {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; errorMsg = null },
                    label = { Text("Valor (R$)") },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                )

                Column {
                    OutlinedTextField(
                        value = odoText,
                        onValueChange = { odoText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                        label = { Text("Odômetro (km)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth().testTag("expense_odometer_input")
                    )
                    LastOdometerHint(lastKm = effectiveLastKm)
                }
            }

            val fuelStationPlaces = remember(savedPlaces) {
                savedPlaces.filter { it.type == PlaceType.POSTO }
            }
            val descOptions = remember(fuelStationPlaces, expensesForSuggestions, recentDescriptions, fuelingMode, category, selectedCustomCategory) {
                val base = if (fuelingMode) {
                    fuelStationPlaces.map { it.name }
                } else if (expensesForSuggestions.isNotEmpty()) {
                    val autoTaxTokens = setOf("inss", "sest senat", "irrf", "irf")
                    expensesForSuggestions
                        .filter { exp ->
                            if (selectedCustomCategory.isNotBlank()) {
                                exp.customCategoryLabel.equals(selectedCustomCategory, ignoreCase = true)
                            } else {
                                exp.category == category &&
                                    exp.customCategoryLabel.isBlank() &&
                                    exp.description.trim().lowercase().let { descLower ->
                                        autoTaxTokens.none { tok -> descLower.startsWith(tok) }
                                    }
                            }
                        }
                        .map { it.description }
                } else {
                    emptyList()
                }
                base.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
            }
            SelectableCatalogField(
                label = if (fuelingMode) "Posto" else "Descrição / Local",
                value = description,
                placeholder = if (fuelingMode) "Selecionar ou cadastrar posto" else "Pedágio, estacionamento, local...",
                dialogTitle = if (fuelingMode) "Postos cadastrados" else "Descrição / Local",
                options = descOptions,
                onValueSelected = { description = it },
                onRegisterNew = { newName ->
                    if (fuelingMode) {
                        onSavePlace(SavedPlaceEntity(name = newName, type = PlaceType.POSTO))
                    } else {
                        description = newName
                    }
                },
                allowClear = !fuelingMode,
                testTag = "expense_desc_input"
            )

            if (availableTrips.isNotEmpty()) {
                val activeTripLabel = availableTrips.firstOrNull { it.id == selectedTripId }
                    ?.let { "${it.origin} → ${it.destination}" } ?: "Geral do caminhão"
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showTripPicker = true }
                        .testTag("expense_trip_selector_box")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vincular à Viagem (opcional)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = activeTripLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Selecionar viagem",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            DateSelectorField(
                label = if (fuelingMode) "Data do Abastecimento" else "Data da Despesa",
                dateMillis = dateMillis,
                onDateSelected = { dateMillis = it }
            )

            TimeSelectorField(
                label = if (fuelingMode) "Hora do Abastecimento" else "Hora",
                timeMillis = dateMillis,
                onTimeSelected = { dateMillis = it }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Observação (opcional)") },
                maxLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().testTag("expense_notes_input")
            )

            val liveExpOdoConflict = parseLongInput(odoText)?.takeIf { it > 0L }?.let { km ->
                OdometerValidator.validateConflict(
                    truckId = selectedTruckId,
                    dateMillis = dateMillis,
                    odometerKm = km,
                    checkpoints = odometerCheckpoints,
                    excludeKeys = existingExpense?.let { setOf("expense_${it.id}") } ?: emptySet()
                )
            }
            val displayExpError = errorMsg ?: liveExpOdoConflict
            if (displayExpError != null) {
                Text(displayExpError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(
                    top = 4.dp,
                    bottom = if (existingExpense != null && onDelete != null) 0.dp else 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        val odoVal = parseLongInput(odoText)
                        val odoConflict = if (odoVal != null && odoVal > 0L) {
                            OdometerValidator.validateConflict(
                                truckId = selectedTruckId,
                                dateMillis = dateMillis,
                                odometerKm = odoVal,
                                checkpoints = odometerCheckpoints,
                                excludeKeys = existingExpense?.let { setOf("expense_${it.id}") } ?: emptySet()
                            )
                        } else null

                        if (fuelingMode) {
                            val entries = fuelRows.mapNotNull { it.toFuelEntry() }
                            val totalAmt = entries.sumOf { it.totalValue }
                            val totalLit = entries.sumOf { it.liters }
                            when {
                                selectedTruckId == 0 -> errorMsg = "Cadastre uma placa em Perfis."
                                odoVal == null || odoVal < 0L -> errorMsg = "Informe a quilometragem do abastecimento."
                                odoConflict != null -> errorMsg = odoConflict
                                entries.isEmpty() || totalAmt <= 0.0 -> errorMsg = "Informe valor e litros de pelo menos um combustível."
                                else -> {
                                    val fuelSummary = entries.joinToString(", ") { it.fuelType }
                                    val desc = description.trim().ifBlank { "Abastecimento ($fuelSummary)" }
                                    val entity = (existingExpense ?: ExpenseEntity(
                                        truckId = selectedTruckId,
                                        category = ExpenseCategory.COMBUSTIVEL,
                                        amount = 0.0,
                                        description = "",
                                        dateMillis = dateMillis
                                    )).copy(
                                        truckId = selectedTruckId,
                                        tripId = selectedTripId,
                                        category = ExpenseCategory.COMBUSTIVEL,
                                        amount = totalAmt,
                                        description = desc,
                                        dateMillis = dateMillis,
                                        liters = totalLit.takeIf { it > 0.0 },
                                        odometerKm = odoVal,
                                        customCategoryLabel = "",
                                        fuelEntriesJson = FuelEntryCodec.encode(entries),
                                        notes = notes.trim()
                                    )
                                    onSave(entity)
                                }
                            }
                        } else {
                            val amount = parseDecimalInput(amountText)
                            when {
                                selectedTruckId == 0 -> errorMsg = "Cadastre uma placa em Perfis."
                                amount == null || amount <= 0.0 -> errorMsg = "Informe um valor válido maior que zero."
                                odoVal == null || odoVal < 0L -> errorMsg = "Informe o odômetro (km) da despesa."
                                odoConflict != null -> errorMsg = odoConflict
                                else -> {
                                    val customLabel = if (category == ExpenseCategory.OUTROS) {
                                        selectedCustomCategory.trim()
                                    } else ""
                                    val entity = (existingExpense ?: ExpenseEntity(
                                        truckId = selectedTruckId,
                                        category = category,
                                        amount = 0.0,
                                        description = "",
                                        dateMillis = dateMillis
                                    )).copy(
                                        truckId = selectedTruckId,
                                        tripId = selectedTripId,
                                        category = category,
                                        amount = amount,
                                        description = description.trim().ifBlank {
                                            customLabel.ifBlank { category.label }
                                        },
                                        dateMillis = dateMillis,
                                        liters = null,
                                        odometerKm = odoVal,
                                        customCategoryLabel = customLabel,
                                        fuelEntriesJson = "",
                                        notes = notes.trim()
                                    )
                                    onSave(entity)
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_expense_button")
                ) {
                    Text(if (fuelingMode) "SALVAR" else "Salvar Despesa")
                }
            }

            if (existingExpense != null && onDelete != null) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .height(48.dp)
                        .testTag("delete_expense_sheet_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (fuelingMode) "Excluir Abastecimento" else "Excluir Despesa")
                }
            }
        }
    }

    if (showCategoryPicker) {
        AlertDialog(
            onDismissRequest = { showCategoryPicker = false },
            title = { Text("Categoria da despesa") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ExpenseCategory.entries
                        .filter { cat ->
                            cat != ExpenseCategory.MANUTENCAO &&
                                (!isDriverMode || (cat != ExpenseCategory.PNEUS && cat != ExpenseCategory.SEGURO))
                        }
                        .forEach { cat ->
                            val isSelected = selectedCustomCategory.isBlank() && category == cat
                            val catDisplayName = when {
                                cat == ExpenseCategory.COMBUSTIVEL -> "Abastecimento"
                                isDriverMode && cat == ExpenseCategory.DIARIA -> "Gorjeta"
                                else -> cat.label
                            }
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        category = cat
                                        selectedCustomCategory = ""
                                        errorMsg = null
                                        showCategoryPicker = false
                                    }
                                    .testTag("expense_cat_chip_${cat.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(cat),
                                            contentDescription = null,
                                            tint = categoryColor(cat),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = catDisplayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Selecionada",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    if (customCategories.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Categorias cadastradas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        customCategories.forEach { custom ->
                            val isSelected = selectedCustomCategory.equals(custom.name, ignoreCase = true)
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        category = ExpenseCategory.OUTROS
                                        selectedCustomCategory = custom.name
                                        errorMsg = null
                                        showCategoryPicker = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Label,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = custom.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Selecionada",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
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
                            .testTag("add_custom_category_chip")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cadastrar / Gerenciar")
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

    if (showTripPicker) {
        AlertDialog(
            onDismissRequest = { showTripPicker = false },
            title = { Text("Vincular à Viagem") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val isGeneral = selectedTripId == null
                    Surface(
                        color = if (isGeneral) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedTripId = null
                                showTripPicker = false
                            }
                    ) {
                        Text(
                            text = "Geral do caminhão",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isGeneral) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                    availableTrips.take(15).forEach { trip ->
                        val isSelected = selectedTripId == trip.id
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedTripId = trip.id
                                    showTripPicker = false
                                }
                        ) {
                            Text(
                                text = "${trip.origin} → ${trip.destination}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTripPicker = false }) {
                    Text("Fechar")
                }
            }
        )
    }

    if (showCategoryManager) {
        CustomCategoryManagerDialog(
            customCategories = customCategories,
            onDismiss = { showCategoryManager = false },
            onAddCategory = { newName ->
                onAddCustomCategory(newName)
                category = ExpenseCategory.OUTROS
                selectedCustomCategory = newName.trim()
            },
            onUpdateCategory = { cat, updatedName ->
                onUpdateCustomCategory(cat, updatedName)
                if (selectedCustomCategory.equals(cat.name, ignoreCase = true)) {
                    selectedCustomCategory = updatedName.trim()
                }
            },
            onDeleteCategory = { cat ->
                onDeleteCustomCategory(cat)
                if (selectedCustomCategory.equals(cat.name, ignoreCase = true)) {
                    selectedCustomCategory = ""
                }
            }
        )
    }

    if (showFuelTypeManager) {
        SimpleCatalogManagerDialog(
            title = "Tipos de combustível",
            description = "Cadastre, edite ou exclua combustíveis para usar no lançamento de abastecimentos.",
            inputLabel = "Nome do combustível",
            placeholder = "Ex: Diesel Aditivado",
            emptyMessage = "Nenhum tipo personalizado cadastrado ainda.",
            itemIcon = Icons.Rounded.LocalGasStation,
            items = savedFuelTypes.map { SimpleCatalogItem(it.id, it.name) },
            builtInDefaults = DEFAULT_FUEL_TYPES,
            testTagPrefix = "fuel_type_manager",
            onDismiss = { showFuelTypeManager = false },
            onAdd = { name ->
                onAddFuelType(name)
                if (fuelRows.isNotEmpty()) {
                    fuelRows = fuelRows.toMutableList().also {
                        it[it.lastIndex] = it.last().copy(fuelType = name.trim())
                    }
                }
            },
            onUpdate = { item, newName ->
                savedFuelTypes.firstOrNull { it.id == item.id }?.let { onUpdateFuelType(it, newName) }
            },
            onDelete = { item ->
                savedFuelTypes.firstOrNull { it.id == item.id }?.let { onDeleteFuelType(it) }
            }
        )
    }

    if (showPlaceManager) {
        SavedPlacesManagerDialog(
            places = savedPlaces,
            onDismiss = { showPlaceManager = false },
            onSavePlace = { place ->
                onSavePlace(place)
                if (description.isBlank()) {
                    description = place.name
                }
            },
            onDeletePlace = onDeletePlace
        )
    }
}

@Composable
fun CustomCategoryManagerDialog(
    customCategories: List<CustomExpenseCategoryEntity>,
    onDismiss: () -> Unit,
    onAddCategory: (String) -> Unit,
    onUpdateCategory: (CustomExpenseCategoryEntity, String) -> Unit = { _, _ -> },
    onDeleteCategory: (CustomExpenseCategoryEntity) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var editingCategory by remember { mutableStateOf<CustomExpenseCategoryEntity?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Categorias de despesa") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Crie, edite ou exclua tipos de despesa (ex: Borracharia, Estacionamento, Chapa/Descarga).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it
                        errorMsg = null
                    },
                    label = { Text(if (editingCategory == null) "Nome da categoria" else "Novo nome da categoria") },
                    placeholder = { Text("Ex: Borracharia") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_category_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (editingCategory != null) {
                        OutlinedButton(
                            onClick = {
                                editingCategory = null
                                nameText = ""
                                errorMsg = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Cancelar")
                        }
                    }
                    Button(
                        onClick = {
                            val trimmed = nameText.trim()
                            val currentEditing = editingCategory
                            val existsBuiltIn = ExpenseCategory.entries.any {
                                it.label.equals(trimmed, ignoreCase = true) || it.name.equals(trimmed, ignoreCase = true)
                            }
                            val existsCustom = customCategories.any {
                                it.id != currentEditing?.id && it.name.equals(trimmed, ignoreCase = true)
                            }
                            when {
                                trimmed.isBlank() -> errorMsg = "Informe um nome para a categoria."
                                trimmed.length > 28 -> errorMsg = "Use até 28 caracteres."
                                existsBuiltIn || existsCustom -> errorMsg = "Essa categoria já existe."
                                currentEditing != null -> {
                                    onUpdateCategory(currentEditing, trimmed)
                                    editingCategory = null
                                    nameText = ""
                                    errorMsg = null
                                }
                                else -> {
                                    onAddCategory(trimmed)
                                    nameText = ""
                                    errorMsg = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_custom_category_button")
                    ) {
                        Icon(
                            if (editingCategory == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (editingCategory == null) "Adicionar Categoria" else "Salvar Alteração")
                    }
                }

                if (customCategories.isNotEmpty()) {
                    Text(
                        "Suas categorias (${customCategories.size})",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        customCategories.forEach { cat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Label,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            cat.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingCategory = cat
                                            nameText = cat.name
                                            errorMsg = null
                                        }) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Editar categoria ${cat.name}",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(onClick = {
                                            if (editingCategory?.id == cat.id) {
                                                editingCategory = null
                                                nameText = ""
                                            }
                                            onDeleteCategory(cat)
                                        }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Excluir categoria ${cat.name}",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

private val BUILT_IN_MAINTENANCE_CATEGORIES = listOf(
    "Preventiva",
    "Corretiva",
    "Pneus",
    "Revisão de rodas",
    "Elétrica",
    "Freios",
    "Óleo e Filtros"
)

@Composable
fun MaintenanceCategoryManagerDialog(
    customCategories: List<CustomMaintenanceCategoryEntity>,
    onDismiss: () -> Unit,
    onAddCategory: (String) -> Unit,
    onUpdateCategory: (CustomMaintenanceCategoryEntity, String) -> Unit,
    onDeleteCategory: (CustomMaintenanceCategoryEntity) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var editingCategory by remember { mutableStateOf<CustomMaintenanceCategoryEntity?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Categorias de manutenção") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Crie, edite ou exclua categorias de manutenção (ex: Suspensão, Caixa de Câmbio, Funilaria).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it
                        errorMsg = null
                    },
                    label = { Text(if (editingCategory == null) "Nome da categoria" else "Novo nome da categoria") },
                    placeholder = { Text("Ex: Suspensão") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_maintenance_category_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (editingCategory != null) {
                        OutlinedButton(
                            onClick = {
                                editingCategory = null
                                nameText = ""
                                errorMsg = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Cancelar")
                        }
                    }
                    Button(
                        onClick = {
                            val trimmed = nameText.trim()
                            val currentEditing = editingCategory
                            val existsBuiltIn = BUILT_IN_MAINTENANCE_CATEGORIES.any {
                                it.equals(trimmed, ignoreCase = true)
                            }
                            val existsCustom = customCategories.any {
                                it.id != currentEditing?.id && it.name.equals(trimmed, ignoreCase = true)
                            }
                            when {
                                trimmed.isBlank() -> errorMsg = "Informe um nome para a categoria."
                                trimmed.length > 28 -> errorMsg = "Use até 28 caracteres."
                                existsBuiltIn || existsCustom -> errorMsg = "Essa categoria já existe."
                                currentEditing != null -> {
                                    onUpdateCategory(currentEditing, trimmed)
                                    editingCategory = null
                                    nameText = ""
                                    errorMsg = null
                                }
                                else -> {
                                    onAddCategory(trimmed)
                                    nameText = ""
                                    errorMsg = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_maintenance_category_button")
                    ) {
                        Icon(
                            if (editingCategory == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (editingCategory == null) "Adicionar Categoria" else "Salvar Alteração")
                    }
                }

                if (customCategories.isNotEmpty()) {
                    Text(
                        "Suas categorias (${customCategories.size})",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        customCategories.forEach { cat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Build,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            cat.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingCategory = cat
                                            nameText = cat.name
                                            errorMsg = null
                                        }) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Editar categoria ${cat.name}",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(onClick = {
                                            if (editingCategory?.id == cat.id) {
                                                editingCategory = null
                                                nameText = ""
                                            }
                                            onDeleteCategory(cat)
                                        }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Excluir categoria ${cat.name}",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@Composable
fun SavedPlacesManagerDialog(
    places: List<SavedPlaceEntity>,
    onDismiss: () -> Unit,
    onSavePlace: (SavedPlaceEntity) -> Unit,
    onDeletePlace: (SavedPlaceEntity) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(PlaceType.POSTO) }
    var editingPlace by remember { mutableStateOf<SavedPlaceEntity?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Locais e Estabelecimentos") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Cadastre e edite postos, mecânicas, borracharias e pedágios para seleção rápida ao lançar despesas e manutenções.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlaceType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it
                        errorMsg = null
                    },
                    label = { Text(if (editingPlace == null) "Nome do local" else "Editar nome do local") },
                    placeholder = { Text("Ex: Posto Graal, Oficina Central") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("saved_place_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (editingPlace != null) {
                        OutlinedButton(
                            onClick = {
                                editingPlace = null
                                nameText = ""
                                selectedType = PlaceType.POSTO
                                errorMsg = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Cancelar")
                        }
                    }
                    Button(
                        onClick = {
                            val trimmed = nameText.trim()
                            val current = editingPlace
                            val duplicate = places.any {
                                it.id != current?.id &&
                                    it.name.equals(trimmed, ignoreCase = true) &&
                                    it.type == selectedType
                            }
                            when {
                                trimmed.isBlank() -> errorMsg = "Informe o nome do local."
                                trimmed.length > 48 -> errorMsg = "Use até 48 caracteres."
                                duplicate -> errorMsg = "Esse local já está cadastrado."
                                else -> {
                                    onSavePlace(
                                        (current ?: SavedPlaceEntity(name = "", type = selectedType)).copy(
                                            name = trimmed,
                                            type = selectedType
                                        )
                                    )
                                    editingPlace = null
                                    nameText = ""
                                    errorMsg = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_place_button")
                    ) {
                        Icon(
                            if (editingPlace == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (editingPlace == null) "Adicionar Local" else "Salvar Alteração")
                    }
                }

                if (places.isNotEmpty()) {
                    Text(
                        "Locais cadastrados (${places.size})",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        places.forEach { place ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Place,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                place.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                place.type.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingPlace = place
                                            nameText = place.name
                                            selectedType = place.type
                                            errorMsg = null
                                        }) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Editar local ${place.name}",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(onClick = {
                                            if (editingPlace?.id == place.id) {
                                                editingPlace = null
                                                nameText = ""
                                            }
                                            onDeletePlace(place)
                                        }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Excluir local ${place.name}",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenancePlanSheet(
    trucks: List<TruckEntity>,
    defaultTruckId: Int?,
    existingPlan: MaintenancePlanEntity? = null,
    lastRecordedOdometerKm: Long? = null,
    recentServiceTitles: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (MaintenancePlanEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedTruckId = remember(existingPlan, defaultTruckId, trucks) {
        existingPlan?.truckId ?: defaultTruckId ?: trucks.firstOrNull()?.id ?: 0
    }
    val selectedTruck = trucks.firstOrNull { it.id == selectedTruckId }

    var title by remember { mutableStateOf(existingPlan?.title ?: "") }
    var intervalText by remember { mutableStateOf(existingPlan?.intervalKm?.toString() ?: "20000") }
    var lastDoneText by remember {
        mutableStateOf(existingPlan?.lastDoneKm?.toString() ?: "")
    }
    var estCostText by remember {
        mutableStateOf(
            existingPlan?.estimatedCost?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var notes by remember { mutableStateOf(existingPlan?.notes ?: "") }
    var useDate by remember { mutableStateOf(existingPlan?.dueDateMillis != null) }
    var dueDateMillis by remember { mutableLongStateOf(existingPlan?.dueDateMillis ?: DateHelpers.todayNoonMillis()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingPlan == null) "Novo Plano Preventivo" else "Editar Plano Preventivo",
                style = MaterialTheme.typography.headlineSmall
            )

            SelectableCatalogField(
                label = "Serviço",
                value = title,
                placeholder = "Ex: Troca de Óleo, Filtros",
                dialogTitle = "Serviço do plano",
                options = recentServiceTitles,
                onValueSelected = { title = it; errorMsg = null },
                onRegisterNew = { title = it; errorMsg = null },
                testTag = "plan_title_input"
            )

            Text("Intervalo Rápido (km)", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(10000L, 15000L, 20000L, 40000L).forEach { km ->
                    FilterChip(
                        selected = intervalText == km.toString(),
                        onClick = { intervalText = km.toString() },
                        label = { Text(formatKm(km)) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = intervalText,
                    onValueChange = { intervalText = it.filter(Char::isDigit) },
                    label = { Text("Intervalo (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = lastDoneText,
                        onValueChange = { lastDoneText = it.filter(Char::isDigit) },
                        label = { Text("Última troca (km)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LastOdometerHint(lastKm = lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm)
                }
            }

            OutlinedTextField(
                value = estCostText,
                onValueChange = { estCostText = it },
                label = { Text("Custo estimado (R$ - opcional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = useDate,
                    onCheckedChange = { useDate = it }
                )
                Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Lembrar por data", style = MaterialTheme.typography.bodyMedium)
            }
            if (useDate) {
                DateSelectorField(
                    label = "Data prevista do aviso",
                    dateMillis = dueDateMillis,
                    onDateSelected = { dueDateMillis = it }
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Peças / Observações") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        val interval = parseLongInput(intervalText) ?: 0L
                        val lastDone = parseLongInput(lastDoneText) ?: 0L
                        when {
                            selectedTruckId == 0 -> errorMsg = "Selecione um caminhão."
                            title.isBlank() -> errorMsg = "Informe o nome do serviço."
                            interval <= 0L -> errorMsg = "Informe um intervalo maior que zero."
                            else -> {
                                val entity = (existingPlan ?: MaintenancePlanEntity(
                                    truckId = selectedTruckId,
                                    title = "",
                                    intervalKm = interval,
                                    lastDoneKm = lastDone
                                )).copy(
                                    truckId = selectedTruckId,
                                    title = title.trim(),
                                    intervalKm = interval,
                                    lastDoneKm = lastDone,
                                    estimatedCost = parseDecimalInput(estCostText) ?: 0.0,
                                    notes = notes.trim(),
                                    dueDateMillis = if (useDate) dueDateMillis else null
                                )
                                onSave(entity)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_plan_button")
                ) {
                    Text("Salvar Plano")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterServiceSheet(
    trucks: List<TruckEntity>,
    trips: List<TripEntity> = emptyList(),
    defaultTruckId: Int?,
    defaultTripId: Int? = null,
    planToComplete: MaintenancePlanEntity? = null,
    existingRecord: MaintenanceRecordEntity? = null,
    initialDraft: ServiceFormDraft? = null,
    customMaintenanceCategories: List<CustomMaintenanceCategoryEntity> = emptyList(),
    savedPlaces: List<SavedPlaceEntity> = emptyList(),
    odometerCheckpoints: List<OdometerCheckpoint> = emptyList(),
    lastRecordedOdometerKm: Long? = null,
    recentServiceTitles: List<String> = emptyList(),
    recentWorkshops: List<String> = emptyList(),
    isDriverMode: Boolean = false,
    onAddCustomMaintenanceCategory: (String) -> Unit = {},
    onUpdateCustomMaintenanceCategory: (CustomMaintenanceCategoryEntity, String) -> Unit = { _, _ -> },
    onDeleteCustomMaintenanceCategory: (CustomMaintenanceCategoryEntity) -> Unit = {},
    onSavePlace: (SavedPlaceEntity) -> Unit = {},
    onDeletePlace: (SavedPlaceEntity) -> Unit = {},
    onOpenTiresForService: ((ServiceFormDraft, TirePanelMode) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (MaintenanceRecordEntity, MaintenancePlanEntity?, Boolean) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedTruckId = remember(existingRecord, planToComplete, initialDraft, defaultTripId, defaultTruckId, trucks, trips) {
        existingRecord?.truckId
            ?: planToComplete?.truckId
            ?: initialDraft?.truckId
            ?: defaultTripId?.let { tid -> trips.firstOrNull { it.id == tid }?.truckId }
            ?: defaultTruckId
            ?: trucks.firstOrNull()?.id
            ?: 0
    }
    var selectedTripId by remember {
        mutableStateOf(initialDraft?.tripId ?: existingRecord?.tripId ?: defaultTripId)
    }
    val selectedTruck = trucks.firstOrNull { it.id == selectedTruckId }
    val availableTrips = trips.filter { it.truckId == selectedTruckId }

    var title by remember { mutableStateOf(initialDraft?.title ?: existingRecord?.serviceTitle ?: planToComplete?.title ?: "") }
    var categoryLabel by remember { mutableStateOf(initialDraft?.categoryLabel ?: existingRecord?.categoryLabel ?: "") }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var showTripPicker by remember { mutableStateOf(false) }
    var showPlaceManager by remember { mutableStateOf(false) }
    var odoText by remember {
        mutableStateOf(initialDraft?.odoText ?: existingRecord?.odometerKm?.takeIf { it > 0L }?.toString() ?: "")
    }
    var costText by remember {
        mutableStateOf(
            initialDraft?.costText
                ?: existingRecord?.cost?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") }
                ?: planToComplete?.estimatedCost?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") }
                ?: ""
        )
    }
    var workshop by remember { mutableStateOf(initialDraft?.workshop ?: existingRecord?.workshop ?: "") }
    var notes by remember { mutableStateOf(initialDraft?.notes ?: existingRecord?.notes ?: "") }
    var dateMillis by remember {
        mutableLongStateOf(initialDraft?.dateMillis ?: existingRecord?.dateMillis ?: DateHelpers.todayNoonMillis())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val allCategoryLabels = remember(customMaintenanceCategories) {
        (BUILT_IN_MAINTENANCE_CATEGORIES + customMaintenanceCategories.map { it.name }).distinctBy { it.lowercase() }
    }
    val orderedPlaces = remember(savedPlaces) {
        savedPlaces
            .filter {
                it.type == PlaceType.MECANICA ||
                    it.type == PlaceType.BORRACHARIA ||
                    it.type == PlaceType.OUTROS
            }
            .sortedBy {
                when (it.type) {
                    PlaceType.MECANICA -> 0
                    PlaceType.BORRACHARIA -> 1
                    else -> 2
                }
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when {
                    existingRecord != null -> "Editar Manutenção"
                    planToComplete != null -> "Concluir Manutenção"
                    else -> "Registrar Serviço"
                },
                style = MaterialTheme.typography.headlineSmall
            )
            if (planToComplete != null && selectedTruck != null) {
                Text(
                    "Irá reiniciar o ciclo de ${formatKm(planToComplete.intervalKm)} para ${selectedTruck.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showCategoryPicker = true }
                    .testTag("service_form_category_box")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Build,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Categoria de manutenção",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = categoryLabel.ifBlank { "Selecionar categoria" },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Selecionar categoria de manutenção",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!isDriverMode && availableTrips.isNotEmpty()) {
                val activeTripLabel = availableTrips.firstOrNull { it.id == selectedTripId }
                    ?.let { "${it.origin} → ${it.destination}" } ?: "Geral do caminhão"
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showTripPicker = true }
                        .testTag("service_trip_selector_box")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vincular à Viagem",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = activeTripLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Selecionar viagem",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            SelectableCatalogField(
                label = "Serviço realizado",
                value = title,
                placeholder = "Selecionar ou cadastrar serviço",
                dialogTitle = "Serviço realizado",
                options = recentServiceTitles,
                onValueSelected = { title = it; errorMsg = null },
                onRegisterNew = { title = it; errorMsg = null },
                testTag = "service_title_input"
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = odoText,
                        onValueChange = { odoText = it.filter(Char::isDigit) },
                        label = { Text("Odômetro (km)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Right) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LastOdometerHint(lastKm = lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm)
                }
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Valor (R$)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier.weight(1f).testTag("service_cost_input")
                )
            }

            val workshopOptions = remember(orderedPlaces, recentWorkshops) {
                (orderedPlaces.map { it.name } + recentWorkshops)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase() }
            }
            SelectableCatalogField(
                label = "Oficina / Local (opcional)",
                value = workshop,
                placeholder = "Selecionar ou cadastrar oficina",
                dialogTitle = "Oficinas e locais",
                options = workshopOptions,
                onValueSelected = { workshop = it },
                onRegisterNew = { newName ->
                    onSavePlace(SavedPlaceEntity(name = newName, type = PlaceType.MECANICA))
                },
                testTag = "service_workshop_input"
            )

            DateSelectorField(
                label = "Data do Serviço",
                dateMillis = dateMillis,
                onDateSelected = { dateMillis = it }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Observações (opcional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            val excludeKeys = remember(existingRecord) {
                existingRecord?.let { setOf("maintenance_${it.id}") } ?: emptySet()
            }
            val liveMaintConflict = parseLongInput(odoText)?.takeIf { it > 0L }?.let { km ->
                OdometerValidator.validateConflict(
                    truckId = selectedTruckId,
                    dateMillis = dateMillis,
                    odometerKm = km,
                    checkpoints = odometerCheckpoints,
                    excludeKeys = excludeKeys
                )
            }
            val displayMaintError = errorMsg ?: liveMaintConflict
            if (displayMaintError != null) {
                Text(displayMaintError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        val km = parseLongInput(odoText)
                        val cost = parseDecimalInput(costText) ?: 0.0
                        val odoConflict = if (km != null && km > 0L) {
                            OdometerValidator.validateConflict(
                                truckId = selectedTruckId,
                                dateMillis = dateMillis,
                                odometerKm = km,
                                checkpoints = odometerCheckpoints,
                                excludeKeys = excludeKeys
                            )
                        } else null
                        when {
                            selectedTruckId == 0 -> errorMsg = "Cadastre uma placa em Perfis."
                            title.isBlank() -> errorMsg = "Informe o serviço realizado."
                            km == null || km < 0L -> errorMsg = "Informe um odômetro válido."
                            odoConflict != null -> errorMsg = odoConflict
                            else -> {
                                val entity = (existingRecord ?: MaintenanceRecordEntity(
                                    truckId = selectedTruckId,
                                    serviceTitle = "",
                                    odometerKm = km,
                                    cost = cost,
                                    dateMillis = dateMillis
                                )).copy(
                                    truckId = selectedTruckId,
                                    tripId = selectedTripId,
                                    planId = existingRecord?.planId ?: planToComplete?.id,
                                    serviceTitle = title.trim(),
                                    odometerKm = km,
                                    cost = cost,
                                    workshop = workshop.trim(),
                                    dateMillis = dateMillis,
                                    notes = notes.trim(),
                                    categoryLabel = categoryLabel.trim()
                                )
                                onSave(entity, planToComplete, false)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_service_button")
                ) {
                    Text(if (existingRecord != null) "Salvar Alteração" else "Confirmar")
                }
            }
        }
    }

    if (showCategoryPicker) {
        AlertDialog(
            onDismissRequest = { showCategoryPicker = false },
            title = { Text("Categoria de manutenção") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allCategoryLabels.forEach { label ->
                        val isSelected = categoryLabel.equals(label, ignoreCase = true)
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    categoryLabel = label
                                    showCategoryPicker = false
                                    val targetTireMode = when {
                                        label.equals("Pneus", ignoreCase = true) -> TirePanelMode.PNEUS
                                        label.equals("Revisão de rodas", ignoreCase = true) -> TirePanelMode.RODAS
                                        else -> null
                                    }
                                    if (targetTireMode != null && onOpenTiresForService != null) {
                                        onOpenTiresForService(
                                            ServiceFormDraft(
                                                truckId = selectedTruckId.takeIf { it != 0 },
                                                tripId = selectedTripId,
                                                planToComplete = planToComplete,
                                                existingRecord = existingRecord,
                                                title = title,
                                                categoryLabel = label,
                                                odoText = odoText,
                                                costText = costText,
                                                workshop = workshop,
                                                notes = notes,
                                                dateMillis = dateMillis
                                            ),
                                            targetTireMode
                                        )
                                    }
                                }
                                .testTag("maint_cat_option_${label.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        label.equals("Pneus", ignoreCase = true) && onOpenTiresForService != null ->
                                            "$label (abrir aba Pneus)"
                                        label.equals("Revisão de rodas", ignoreCase = true) && onOpenTiresForService != null ->
                                            "$label (abrir aba Rodas)"
                                        else -> label
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selecionada",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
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
                            .testTag("add_maintenance_category_chip")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cadastrar / Gerenciar")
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

    if (showTripPicker) {
        AlertDialog(
            onDismissRequest = { showTripPicker = false },
            title = { Text("Vincular à Viagem") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val isGeneral = selectedTripId == null
                    Surface(
                        color = if (isGeneral) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedTripId = null
                                showTripPicker = false
                            }
                    ) {
                        Text(
                            text = "Geral do caminhão",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isGeneral) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                    availableTrips.take(15).forEach { trip ->
                        val isSelected = selectedTripId == trip.id
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedTripId = trip.id
                                    showTripPicker = false
                                }
                        ) {
                            Text(
                                text = "${trip.origin} → ${trip.destination}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTripPicker = false }) {
                    Text("Fechar")
                }
            }
        )
    }

    if (showCategoryManager) {
        MaintenanceCategoryManagerDialog(
            customCategories = customMaintenanceCategories,
            onDismiss = { showCategoryManager = false },
            onAddCategory = { newName ->
                onAddCustomMaintenanceCategory(newName)
                categoryLabel = newName.trim()
            },
            onUpdateCategory = { cat, newName ->
                onUpdateCustomMaintenanceCategory(cat, newName)
                if (categoryLabel.equals(cat.name, ignoreCase = true)) {
                    categoryLabel = newName.trim()
                }
            },
            onDeleteCategory = { cat ->
                onDeleteCustomMaintenanceCategory(cat)
                if (categoryLabel.equals(cat.name, ignoreCase = true)) {
                    categoryLabel = ""
                }
            }
        )
    }

    if (showPlaceManager) {
        SavedPlacesManagerDialog(
            places = savedPlaces,
            onDismiss = { showPlaceManager = false },
            onSavePlace = { place ->
                onSavePlace(place)
                if (workshop.isBlank()) {
                    workshop = place.name
                }
            },
            onDeletePlace = onDeletePlace
        )
    }
}
