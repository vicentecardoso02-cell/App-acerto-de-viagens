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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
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
    val focusManager = LocalFocusManager.current
    val lang = com.example.ui.i18n.LocalAppLanguage.current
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
                    title = if (isDriverMode) {
                        com.example.ui.i18n.tr("Aguardando veículo da empresa", "Waiting for company vehicle", "Esperando vehículo de la empresa")
                    } else {
                        com.example.ui.i18n.tr("Nenhum caminhão cadastrado", "No truck registered", "Ningún camión registrado")
                    },
                    description = if (isDriverMode) {
                        com.example.ui.i18n.tr("Sincronize seu veículo em Configurações para criar lembretes.", "Sync your vehicle in Settings to create reminders.", "Sincroniza tu vehículo en Ajustes para crear recordatorios.")
                    } else {
                        com.example.ui.i18n.tr("Cadastre um caminhão para criar lembretes por data e quilometragem.", "Register a truck to create date and odometer reminders.", "Registra un camión para crear recordatorios por fecha y km.")
                    },
                    buttonLabel = if (isDriverMode) null else com.example.ui.i18n.tr("Cadastrar Caminhão", "Register Truck", "Registrar Camión"),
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                com.example.ui.i18n.tr("Lembretes", "Reminders", "Recordatorios"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (pendingReminders.isEmpty()) {
                                    com.example.ui.i18n.tr("Nenhum lembrete pendente", "No pending reminders", "Ningún recordatorio pendiente")
                                } else {
                                    com.example.ui.i18n.tr(
                                        "${pendingReminders.size} pendente(s) por data ou km",
                                        "${pendingReminders.size} pending by date or km",
                                        "${pendingReminders.size} pendiente(s) por fecha o km"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        if (!showForm) {
                            Button(
                                onClick = {
                                    resetFormForNew()
                                    showForm = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("open_add_reminder_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    com.example.ui.i18n.tr("Novo Lembrete", "New Reminder", "Nuevo Recordat."),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible
                                )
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
                            if (editingReminder == null) {
                                com.example.ui.i18n.tr("Adicionar Lembrete", "Add Reminder", "Agregar Recordatorio")
                            } else {
                                com.example.ui.i18n.tr("Editar Lembrete", "Edit Reminder", "Editar Recordatorio")
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        val displayTypeLabel = customTypeLabel.trim().ifBlank { com.example.ui.i18n.AppLocale.reminderTypeLabel(selectedType, lang) }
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
                                        text = com.example.ui.i18n.tr("Tipo de lembrete", "Reminder type", "Tipo de recordatorio"),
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
                                    contentDescription = com.example.ui.i18n.tr("Selecionar tipo de lembrete", "Select reminder type", "Seleccionar tipo de recordatorio"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        SelectableCatalogField(
                            label = com.example.ui.i18n.tr("O que lembrar?", "What to remind?", "¿Qué recordar?"),
                            value = title,
                            placeholder = when (selectedType) {
                                ReminderType.DESPESA -> com.example.ui.i18n.tr("Ex: Pagar seguro, pedágio", "E.g.: Pay insurance, toll", "Ej: Pagar seguro, peaje")
                                ReminderType.MANUTENCAO -> com.example.ui.i18n.tr("Ex: Troca de óleo e filtros", "E.g.: Oil & filter change", "Ej: Cambio de aceite y filtros")
                                ReminderType.DIARIA -> com.example.ui.i18n.tr("Ex: Diária de espera / descarga", "E.g.: Waiting / unloading per diem", "Ej: Viático de espera / descarga")
                                ReminderType.GERAL -> com.example.ui.i18n.tr("Ex: Cobrar saldo do frete", "E.g.: Collect freight balance", "Ej: Cobrar saldo del flete")
                            },
                            dialogTitle = com.example.ui.i18n.tr("O que lembrar?", "What to remind?", "¿Qué recordar?"),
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
                            label = { Text(com.example.ui.i18n.tr("Valor estimado (R$)", "Estimated amount (R$)", "Valor estimado (R$)")) },
                            placeholder = { Text("0,00") },
                            supportingText = {
                                Text(
                                    when (selectedType) {
                                        ReminderType.DESPESA -> com.example.ui.i18n.tr("Ao concluir, entra automaticamente como despesa nos cálculos.", "When completed, it is automatically added as an expense.", "Al completar, entra automáticamente como gasto.")
                                        ReminderType.MANUTENCAO -> com.example.ui.i18n.tr("Ao concluir, entra automaticamente em manutenção e nos cálculos.", "When completed, it is automatically added to maintenance.", "Al completar, entra automáticamente en mantenimiento.")
                                        ReminderType.DIARIA -> com.example.ui.i18n.tr("Ao concluir, entra automaticamente como renda nos cálculos.", "When completed, it is automatically added as income.", "Al completar, entra automáticamente como ingreso.")
                                        ReminderType.GERAL -> com.example.ui.i18n.tr("Ao concluir, entra automaticamente como despesa nos cálculos.", "When completed, it is automatically added as an expense.", "Al completar, entra automáticamente como gasto.")
                                    }
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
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
                            Text(com.example.ui.i18n.tr("Lembrar por data", "Remind by date", "Recordar por fecha"), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (useDate) {
                            DateSelectorField(
                                label = com.example.ui.i18n.tr("Data do Lembrete", "Reminder Date", "Fecha del Recordatorio"),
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
                            Text(com.example.ui.i18n.tr("Lembrar por quilometragem (km)", "Remind by odometer (km)", "Recordar por kilometraje (km)"), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (useOdometer) {
                            OutlinedTextField(
                                value = kmToGoText,
                                onValueChange = {
                                    kmToGoText = it.filter { ch -> ch.isDigit() || ch == '.' }
                                    errorMsg = null
                                },
                                label = { Text(com.example.ui.i18n.tr("Quilometragem a fazer para avisar (km)", "Km remaining to alert (km)", "Km a recorrer para avisar (km)")) },
                                placeholder = { Text(com.example.ui.i18n.tr("Ex: 5000", "E.g.: 5000", "Ej: 5000")) },
                                supportingText = {
                                    val delta = parseLongInput(kmToGoText)
                                    val baseKm = selectedTruck?.currentOdometerKm ?: 0L
                                    if (delta != null && delta > 0L) {
                                        Text(com.example.ui.i18n.tr("Avisará ao atingir ${formatKm(baseKm + delta)}", "Will alert at ${formatKm(baseKm + delta)}", "Avisará al alcanzar ${formatKm(baseKm + delta)}"))
                                    } else {
                                        Text(com.example.ui.i18n.tr("Informe quantos km faltam para o aviso.", "Enter how many km until the alert.", "Ingresa cuántos km faltan para el aviso."))
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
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
                            label = { Text(com.example.ui.i18n.tr("Observação (opcional)", "Notes (optional)", "Notas (opcional)")) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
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
                                    Text(com.example.ui.i18n.tr("Cancelar", "Cancel", "Cancelar"))
                                }
                            }
                            Button(
                                onClick = {
                                    val kmToGoVal = if (useOdometer) parseLongInput(kmToGoText) else null
                                    val amountVal = if (amountText.isBlank()) 0.0 else parseDecimalInput(amountText)
                                    val currentTruckKm = selectedTruck?.currentOdometerKm ?: 0L
                                    when {
                                        selectedTruckId == 0 -> errorMsg = com.example.ui.i18n.AppLocale.tr(lang, "Cadastre um caminhão primeiro.", "Register a truck first.", "Registra un camión primero.")
                                        title.isBlank() -> errorMsg = com.example.ui.i18n.AppLocale.tr(lang, "Informe o título do lembrete.", "Enter the reminder title.", "Ingresa el título del recordatorio.")
                                        amountVal == null || amountVal < 0.0 -> errorMsg = com.example.ui.i18n.AppLocale.tr(lang, "Informe um valor válido.", "Enter a valid amount.", "Ingresa un valor válido.")
                                        !useDate && !useOdometer -> errorMsg = com.example.ui.i18n.AppLocale.tr(lang, "Escolha lembrar por data, quilometragem ou ambos.", "Choose date, odometer or both.", "Elige fecha, kilometraje o ambos.")
                                        useOdometer && (kmToGoVal == null || kmToGoVal <= 0L) ->
                                            errorMsg = com.example.ui.i18n.AppLocale.tr(lang, "Informe a quilometragem a fazer (maior que zero).", "Enter km remaining (greater than zero).", "Ingresa los km a recorrer (mayor que cero).")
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
                                Text(
                                    if (editingReminder == null) {
                                        com.example.ui.i18n.tr("Salvar Lembrete", "Save Reminder", "Guardar Recordatorio")
                                    } else {
                                        com.example.ui.i18n.tr("Salvar Alteração", "Save Changes", "Guardar Cambios")
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (pendingReminders.isEmpty() && !showForm) {
            item {
                EmptyStatePanel(
                    title = com.example.ui.i18n.tr("Nenhum lembrete pendente", "No pending reminders", "Ningún recordatorio pendiente"),
                    description = com.example.ui.i18n.tr(
                        "Crie lembretes por data ou quilometragem a fazer. Ao concluir, eles saem daqui e continuam em Despesas ou Manutenção.",
                        "Create reminders by date or km remaining. When completed, they move to Expenses or Maintenance.",
                        "Crea recordatorios por fecha o km restantes. Al completar, siguen en Gastos o Mantenimiento."
                    ),
                    buttonLabel = com.example.ui.i18n.tr("Adicionar Lembrete", "Add Reminder", "Agregar Recordatorio"),
                    onButtonClick = { showForm = true },
                    showIllustration = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        if (pendingReminders.isNotEmpty()) {
            item {
                SectionHeader(
                    title = com.example.ui.i18n.tr("Pendentes (${pendingReminders.size})", "Pending (${pendingReminders.size})", "Pendientes (${pendingReminders.size})"),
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
            title = { Text(com.example.ui.i18n.tr("Tipo de lembrete", "Reminder type", "Tipo de recordatorio")) },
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
                        label = { Text(com.example.ui.i18n.tr("Novo tipo", "New type", "Nuevo tipo")) },
                        placeholder = { Text(com.example.ui.i18n.tr("Ex: Seguro, Licenciamento...", "E.g.: Insurance, Registration...", "Ej: Seguro, Licencia...")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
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
                                newTypeError = com.example.ui.i18n.AppLocale.tr(lang, "Informe um nome para cadastrar.", "Enter a name to register.", "Ingresa un nombre para registrar.")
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
                        Text(com.example.ui.i18n.tr("Cadastrar novo", "Register new", "Registrar nuevo"))
                    }

                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.6f))
                    Text(
                        text = com.example.ui.i18n.tr("Tipos disponíveis", "Available types", "Tipos disponibles"),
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
                                    text = com.example.ui.i18n.AppLocale.reminderTypeLabel(rt, lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = com.example.ui.i18n.tr("Selecionado", "Selected", "Seleccionado"),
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
                                        contentDescription = com.example.ui.i18n.tr("Selecionado", "Selected", "Seleccionado"),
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
                    Text(com.example.ui.i18n.tr("Fechar", "Close", "Cerrar"))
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
                    StatusBadge(
                        text = reminder.customTypeLabel.trim().ifBlank {
                            com.example.ui.i18n.AppLocale.reminderTypeLabel(reminder.type, com.example.ui.i18n.LocalAppLanguage.current)
                        },
                        textColor = typeFg,
                        backgroundColor = typeBg
                    )
                    if (reminder.linkedPlanId != null && reminder.customTypeLabel != "Plano Preventivo") {
                        StatusBadge(
                            text = com.example.ui.i18n.tr("Plano Preventivo", "Preventive Plan", "Plan Preventivo"),
                            textColor = FrotaTheme.extra.warning,
                            backgroundColor = FrotaTheme.extra.warningContainer
                        )
                    }
                    if (reminder.linkedExpenseId != null || reminder.linkedMaintenanceId != null || reminder.linkedIncomeId != null) {
                        StatusBadge(
                            text = if (reminder.linkedIncomeId != null) {
                                com.example.ui.i18n.tr("Renda", "Income", "Ingreso")
                            } else {
                                com.example.ui.i18n.tr("No cálculo", "Counted", "En cálculo")
                            },
                            textColor = FrotaTheme.extra.profit,
                            backgroundColor = FrotaTheme.extra.profitContainer
                        )
                    } else if (alertActive) {
                        StatusBadge(
                            text = if (kmReached) {
                                com.example.ui.i18n.tr("KM atingido", "KM reached", "KM alcanzado")
                            } else {
                                com.example.ui.i18n.tr("Vencido", "Overdue", "Vencido")
                            },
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
                    reminder.targetDateMillis?.let { add("${com.example.ui.i18n.tr("Data", "Date", "Fecha")}: ${formatDate(it)}") }
                    reminder.kmToGo?.takeIf { it > 0L }?.let { add("${com.example.ui.i18n.tr("A fazer", "To go", "Por recorrer")}: ${formatKm(it)}") }
                    reminder.targetOdometerKm?.let { target ->
                        val remaining = truck?.let { (target - it.currentOdometerKm).coerceAtLeast(0L) }
                        if (remaining != null && remaining > 0L) {
                            add(com.example.ui.i18n.tr("Faltam: ${formatKm(remaining)} (alvo ${formatKm(target)})", "Remaining: ${formatKm(remaining)} (target ${formatKm(target)})", "Faltan: ${formatKm(remaining)} (meta ${formatKm(target)})"))
                        } else {
                            add("${com.example.ui.i18n.tr("Alvo", "Target", "Meta")}: ${formatKm(target)}")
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
                            contentDescription = com.example.ui.i18n.tr("Editar lembrete", "Edit reminder", "Editar recordatorio"),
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
                            contentDescription = com.example.ui.i18n.tr("Excluir lembrete", "Delete reminder", "Eliminar recordatorio"),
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
