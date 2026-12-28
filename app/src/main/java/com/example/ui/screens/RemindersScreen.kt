package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import com.example.data.local.ReminderEntity
import com.example.data.local.ReminderType
import com.example.data.local.SavedReminderTypeEntity
import com.example.data.local.TripStatus
import com.example.data.local.TruckEntity
import com.example.data.model.DateHelpers
import com.example.ui.components.CompanyLockedCue
import com.example.ui.components.DateSelectorField
import com.example.ui.components.DriverEntryBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FrotaCard
import com.example.ui.components.LastOdometerHint
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectableCatalogField
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.components.parseDecimalInput
import com.example.ui.components.parseLongInput
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetUiState

@Composable
fun RemindersScreen(
    state: FleetUiState,
    onSelectTruck: (Int?) -> Unit,
    onAddTruck: () -> Unit,
    onSaveReminder: (ReminderEntity) -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onAddReminderType: (String) -> Unit = {},
    isDriverMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val truckMap = remember(state.trucks) { state.trucks.associateBy { it.id } }
    val activeTrip = remember(state.allTrips, state.selectedTruckId) {
        state.allTrips.firstOrNull { trip ->
            trip.status == TripStatus.EM_ANDAMENTO &&
                (state.selectedTruckId == null || trip.truckId == state.selectedTruckId)
        }
    }

    var showForm by remember { mutableStateOf(state.reminders.isEmpty()) }
    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var selectedTruckId by remember(state.selectedTruckId, state.trucks) {
        mutableIntStateOf(
            activeTrip?.truckId
                ?: state.selectedTruckId
                ?: state.trucks.firstOrNull()?.id
                ?: 0
        )
    }
    var selectedType by remember { mutableStateOf(ReminderType.GERAL) }
    var customTypeLabel by remember { mutableStateOf("") }
    var showTypePicker by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var useDate by remember { mutableStateOf(true) }
    var targetDateMillis by remember { mutableLongStateOf(DateHelpers.todayNoonMillis()) }
    var useOdometer by remember { mutableStateOf(false) }
    val selectedTruck = state.trucks.firstOrNull { it.id == selectedTruckId }
    var kmToGoText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun resetFormForNew() {
        editingReminder = null
        selectedType = ReminderType.GERAL
        customTypeLabel = ""
        title = ""
        amountText = ""
        notes = ""
        useDate = true
        targetDateMillis = DateHelpers.todayNoonMillis()
        useOdometer = false
        kmToGoText = ""
        errorMsg = null
    }

    fun startEditing(rem: ReminderEntity) {
        editingReminder = rem
        selectedTruckId = rem.truckId
        selectedType = rem.type
        customTypeLabel = rem.customTypeLabel
        title = rem.title
        amountText = if (rem.amount > 0.0) "%.2f".format(rem.amount).replace(".", ",") else ""
        notes = rem.notes
        useDate = rem.targetDateMillis != null
        targetDateMillis = rem.targetDateMillis ?: DateHelpers.todayNoonMillis()
        useOdometer = rem.kmToGo != null || rem.targetOdometerKm != null
        kmToGoText = rem.kmToGo?.toString()
            ?: run {
                val target = rem.targetOdometerKm
                val cur = state.trucks.firstOrNull { it.id == rem.truckId }?.currentOdometerKm
                if (target != null && cur != null && target > cur) (target - cur).toString() else ""
            }
        errorMsg = null
        showForm = true
    }

    val pendingReminders = remember(state.reminders) { state.reminders.filter { !it.isCompleted } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.trucks.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = if (isDriverMode) "Aguardando veículo da empresa" else "Nenhum caminhão cadastrado",
                    description = if (isDriverMode) "Sincronize seu veículo em Configurações para criar lembretes." else "Cadastre um caminhão para criar lembretes por data e quilometragem.",
                    buttonLabel = if (isDriverMode) null else "Cadastrar Caminhão",
                    onButtonClick = if (isDriverMode) null else onAddTruck,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            return@LazyColumn
        }

        // Pure Reminders summary + add button (NO expense or maintenance registration buttons)
        item {
            FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Lembretes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (pendingReminders.isEmpty()) "Nenhum lembrete pendente"
                                else "${pendingReminders.size} pendente(s) por data ou km",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!showForm) {
                            Button(
                                onClick = {
                                    resetFormForNew()
                                    showForm = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("open_add_reminder_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Novo Lembrete")
                            }
                        }
                    }
                }
            }
        }

        if (showForm) {
            item {
                FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            if (editingReminder == null) "Adicionar Lembrete" else "Editar Lembrete",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        val displayTypeLabel = customTypeLabel.trim().ifBlank { selectedType.label }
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
                                .clickable { showTypePicker = true }
                                .testTag("reminder_type_selector_box")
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
                                        text = "Tipo de lembrete",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = displayTypeLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Selecionar tipo de lembrete",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        SelectableCatalogField(
                            label = "O que lembrar?",
                            value = title,
                            placeholder = when (selectedType) {
                                ReminderType.DESPESA -> "Ex: Pagar seguro, pedágio"
                                ReminderType.MANUTENCAO -> "Ex: Troca de óleo e filtros"
                                ReminderType.DIARIA -> "Ex: Diária de espera / descarga"
                                ReminderType.GERAL -> "Ex: Cobrar saldo do frete"
                            },
                            dialogTitle = "O que lembrar?",
                            options = state.recentReminderTitles,
                            onValueSelected = {
                                title = it
                                errorMsg = null
                            },
                            onRegisterNew = {
                                title = it
                                errorMsg = null
                            },
                            testTag = "reminder_title_input"
                        )

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it; errorMsg = null },
                            label = { Text("Valor estimado (R$)") },
                            placeholder = { Text("0,00") },
                            supportingText = {
                                Text(
                                    when (selectedType) {
                                        ReminderType.DESPESA -> "Ao concluir, entra automaticamente como despesa nos cálculos."
                                        ReminderType.MANUTENCAO -> "Ao concluir, entra automaticamente em manutenção e nos cálculos."
                                        ReminderType.DIARIA -> "Ao concluir, entra automaticamente como renda nos cálculos."
                                        ReminderType.GERAL -> "Ao concluir, entra automaticamente como despesa nos cálculos."
                                    }
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reminder_amount_input")
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = useDate,
                                onCheckedChange = { useDate = it; errorMsg = null }
                            )
                            Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lembrar por data", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (useDate) {
                            DateSelectorField(
                                label = "Data do Lembrete",
                                dateMillis = targetDateMillis,
                                onDateSelected = { targetDateMillis = it }
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = useOdometer,
                                onCheckedChange = { useOdometer = it; errorMsg = null }
                            )
                            Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lembrar por quilometragem (km)", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (useOdometer) {
                            OutlinedTextField(
                                value = kmToGoText,
                                onValueChange = {
                                    kmToGoText = it.filter { ch -> ch.isDigit() || ch == '.' }
                                    errorMsg = null
                                },
                                label = { Text("Quilometragem a fazer para avisar (km)") },
                                placeholder = { Text("Ex: 5000") },
                                supportingText = {
                                    val delta = parseLongInput(kmToGoText)
                                    val baseKm = selectedTruck?.currentOdometerKm ?: 0L
                                    if (delta != null && delta > 0L) {
                                        Text("Avisará ao atingir ${formatKm(baseKm + delta)}")
                                    } else {
                                        Text("Informe quantos km faltam para o aviso.")
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reminder_km_input")
                            )
                            LastOdometerHint(
                                lastKm = state.lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm
                            )
                        }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Observação (opcional)") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (errorMsg != null) {
                            Text(
                                errorMsg!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.reminders.isNotEmpty() || editingReminder != null) {
                                OutlinedButton(
                                    onClick = {
                                        resetFormForNew()
                                        showForm = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("Cancelar")
                                }
                            }
                            Button(
                                onClick = {
                                    val kmToGoVal = if (useOdometer) parseLongInput(kmToGoText) else null
                                    val amountVal = if (amountText.isBlank()) 0.0 else parseDecimalInput(amountText)
                                    val currentTruckKm = selectedTruck?.currentOdometerKm ?: 0L
                                    when {
                                        selectedTruckId == 0 -> errorMsg = "Cadastre um caminhão primeiro."
                                        title.isBlank() -> errorMsg = "Informe o título do lembrete."
                                        amountVal == null || amountVal < 0.0 -> errorMsg = "Informe um valor válido."
                                        !useDate && !useOdometer -> errorMsg = "Escolha lembrar por data, quilometragem ou ambos."
                                        useOdometer && (kmToGoVal == null || kmToGoVal <= 0L) ->
                                            errorMsg = "Informe a quilometragem a fazer (maior que zero)."
                                        else -> {
                                            val current = editingReminder
                                            val computedTargetKm = if (useOdometer && kmToGoVal != null) {
                                                currentTruckKm + kmToGoVal
                                            } else {
                                                null
                                            }
                                            val saved = (current ?: ReminderEntity(
                                                truckId = selectedTruckId,
                                                title = ""
                                            )).copy(
                                                truckId = selectedTruckId,
                                                tripId = current?.tripId
                                                    ?: activeTrip?.takeIf { it.truckId == selectedTruckId }?.id,
                                                type = selectedType,
                                                customTypeLabel = customTypeLabel.trim(),
                                                title = title.trim(),
                                                notes = notes.trim(),
                                                targetDateMillis = if (useDate) targetDateMillis else null,
                                                targetOdometerKm = computedTargetKm,
                                                kmToGo = if (useOdometer) kmToGoVal else null,
                                                amount = amountVal
                                            )
                                            onSaveReminder(saved)
                                            resetFormForNew()
                                            showForm = false
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("save_reminder_button")
                            ) {
                                Text(if (editingReminder == null) "Salvar Lembrete" else "Salvar Alteração")
                            }
                        }
                    }
                }
            }
        }

        if (pendingReminders.isEmpty() && !showForm) {
            item {
                EmptyStatePanel(
                    title = "Nenhum lembrete pendente",
                    description = "Crie lembretes por data ou quilometragem a fazer. Ao concluir, eles saem daqui e continuam em Despesas ou Manutenção.",
                    buttonLabel = "Adicionar Lembrete",
                    onButtonClick = { showForm = true },
                    showIllustration = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        if (pendingReminders.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Pendentes (${pendingReminders.size})",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(pendingReminders, key = { "rem_pending_${it.id}" }) { rem ->
                ReminderCardItem(
                    reminder = rem,
                    truck = truckMap[rem.truckId],
                    canMutate = !isDriverMode || rem.isDriverCreated,
                    onToggle = { onToggleReminder(rem) },
                    onEdit = { startEditing(rem) },
                    onDelete = {
                        if (editingReminder?.id == rem.id) {
                            resetFormForNew()
                            showForm = false
                        }
                        onDeleteReminder(rem)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (showTypePicker) {
        var newTypeText by remember { mutableStateOf("") }
        var newTypeError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showTypePicker = false },
            title = { Text("Tipo de lembrete") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newTypeText,
                        onValueChange = { newTypeText = it; newTypeError = null },
                        label = { Text("Novo tipo") },
                        placeholder = { Text("Ex: Seguro, Licenciamento...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        isError = newTypeError != null,
                        supportingText = newTypeError?.let { msg -> { Text(msg) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_new_type_input")
                    )
                    Button(
                        onClick = {
                            val trimmed = newTypeText.trim()
                            if (trimmed.isBlank()) {
                                newTypeError = "Informe um nome para cadastrar."
                            } else {
                                val matchesBuiltIn = ReminderType.entries.firstOrNull {
                                    it.label.equals(trimmed, ignoreCase = true) ||
                                        (it == ReminderType.DIARIA && trimmed.equals("diaria", ignoreCase = true))
                                }
                                if (matchesBuiltIn != null) {
                                    selectedType = matchesBuiltIn
                                    customTypeLabel = ""
                                } else {
                                    val existsCustom = state.savedReminderTypes.any {
                                        it.name.equals(trimmed, ignoreCase = true)
                                    }
                                    if (!existsCustom) {
                                        onAddReminderType(trimmed)
                                    }
                                    selectedType = ReminderType.GERAL
                                    customTypeLabel = trimmed
                                }
                                showTypePicker = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reminder_register_type_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cadastrar novo")
                    }

                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.6f))
                    Text(
                        text = "Tipos disponíveis",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ReminderType.entries.forEach { rt ->
                        val isSelected = customTypeLabel.isBlank() && selectedType == rt
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedType = rt
                                    customTypeLabel = ""
                                    showTypePicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rt.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selecionado",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    state.savedReminderTypes.forEach { custom ->
                        val isSelected = customTypeLabel.equals(custom.name, ignoreCase = true)
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val isDiariaCustom = custom.name.equals("diária", ignoreCase = true) ||
                                        custom.name.equals("diaria", ignoreCase = true)
                                    selectedType = if (isDiariaCustom) ReminderType.DIARIA else ReminderType.GERAL
                                    customTypeLabel = custom.name
                                    showTypePicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = custom.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selecionado",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTypePicker = false }) {
                    Text("Fechar")
                }
            }
        )
    }
}

@Composable
private fun ReminderCardItem(
    reminder: ReminderEntity,
    truck: TruckEntity?,
    canMutate: Boolean = true,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val dateOverdue = !reminder.isCompleted &&
        reminder.targetDateMillis != null &&
        reminder.targetDateMillis < now - 43_200_000L
    val kmReached = !reminder.isCompleted &&
        reminder.targetOdometerKm != null &&
        truck != null &&
        truck.currentOdometerKm >= reminder.targetOdometerKm
    val alertActive = dateOverdue || kmReached

    val (typeBg, typeFg) = when (reminder.type) {
        ReminderType.DESPESA -> FrotaTheme.extra.lossContainer to FrotaTheme.extra.loss
        ReminderType.MANUTENCAO -> FrotaTheme.extra.warningContainer to FrotaTheme.extra.warning
        ReminderType.DIARIA -> FrotaTheme.extra.profitContainer to FrotaTheme.extra.profit
        ReminderType.GERAL -> FrotaTheme.extra.infoContainer to FrotaTheme.extra.info
    }

    FrotaCard(
        isHighlightedDriver = reminder.isDriverCreated,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = reminder.isCompleted,
                onCheckedChange = { if (canMutate) onToggle() },
                enabled = canMutate
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (reminder.isDriverCreated) {
                        DriverEntryBadge()
                    }
                    StatusBadge(text = reminder.typeDisplayLabel, textColor = typeFg, backgroundColor = typeBg)
                    if (reminder.linkedPlanId != null && reminder.customTypeLabel != "Plano Preventivo") {
                        StatusBadge(
                            text = "Plano Preventivo",
                            textColor = FrotaTheme.extra.warning,
                            backgroundColor = FrotaTheme.extra.warningContainer
                        )
                    }
                    if (reminder.linkedExpenseId != null || reminder.linkedMaintenanceId != null || reminder.linkedIncomeId != null) {
                        StatusBadge(
                            text = if (reminder.linkedIncomeId != null) "Renda" else "No cálculo",
                            textColor = FrotaTheme.extra.profit,
                            backgroundColor = FrotaTheme.extra.profitContainer
                        )
                    } else if (alertActive) {
                        StatusBadge(
                            text = if (kmReached) "KM atingido" else "Vencido",
                            textColor = MaterialTheme.colorScheme.error,
                            backgroundColor = MaterialTheme.colorScheme.errorContainer
                        )
                    }
                }
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else null,
                    color = if (reminder.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildList {
                    truck?.let { add("${it.name} (${it.plate})") }
                    if (reminder.amount > 0.0) add(formatCurrency(reminder.amount))
                    reminder.targetDateMillis?.let { add("Data: ${formatDate(it)}") }
                    reminder.kmToGo?.takeIf { it > 0L }?.let { add("A fazer: ${formatKm(it)}") }
                    reminder.targetOdometerKm?.let { target ->
                        val remaining = truck?.let { (target - it.currentOdometerKm).coerceAtLeast(0L) }
                        if (remaining != null && remaining > 0L) {
                            add("Faltam: ${formatKm(remaining)} (alvo ${formatKm(target)})")
                        } else {
                            add("Alvo: ${formatKm(target)}")
                        }
                    }
                }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (alertActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (reminder.notes.isNotBlank()) {
                    Text(
                        text = reminder.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (canMutate) {
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_reminder_${reminder.id}")
                    ) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Editar lembrete",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_reminder_${reminder.id}")
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Excluir lembrete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                CompanyLockedCue(modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}
