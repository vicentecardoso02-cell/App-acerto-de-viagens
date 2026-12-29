package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TruckEntity
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme

val DEFAULT_FUEL_TYPES = listOf(
    "Diesel S10",
    "Diesel S500",
    "Arla 32",
    "Gasolina",
    "Etanol"
)

data class SimpleCatalogItem(
    val id: Int,
    val name: String
)

@Composable
fun LastOdometerHint(
    lastKm: Long?,
    modifier: Modifier = Modifier
) {
    val lastLabel = com.example.ui.i18n.tr("Última km", "Last km", "Último km")
    val label = if (lastKm != null && lastKm > 0L) {
        "$lastLabel: ${formatKm(lastKm)}"
    } else {
        "$lastLabel: 0 km"
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .padding(start = 4.dp, top = 2.dp)
            .testTag("last_odometer_hint")
    )
}

@Composable
fun RecentSuggestionsChips(
    options: List<String>,
    currentValue: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    maxItems: Int = 10
) {
    val clean = remember(options) {
        options.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(maxItems)
    }
    if (clean.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            clean.forEach { option ->
                FilterChip(
                    selected = currentValue.equals(option, ignoreCase = true),
                    onClick = { onSelect(option) },
                    label = {
                        Text(
                            text = option,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SimpleCatalogManagerDialog(
    title: String,
    description: String,
    inputLabel: String,
    placeholder: String,
    emptyMessage: String,
    itemIcon: ImageVector,
    items: List<SimpleCatalogItem>,
    builtInDefaults: List<String> = emptyList(),
    testTagPrefix: String = "catalog",
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit,
    onUpdate: (SimpleCatalogItem, String) -> Unit,
    onDelete: (SimpleCatalogItem) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var editingItem by remember { mutableStateOf<SimpleCatalogItem?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val errInvalid = tr("Informe um nome válido.", "Enter a valid name.", "Ingresa un nombre válido.")
    val errTooLong = tr("Use até 48 caracteres.", "Use up to 48 characters.", "Usa hasta 48 caracteres.")
    val errDup = tr("Esse item já está cadastrado.", "This item is already registered.", "Este elemento ya está registrado.")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nameText,
                    onValueChange = {
                        nameText = it
                        errorMsg = null
                    },
                    label = { Text(if (editingItem == null) inputLabel else tr("Editar nome", "Edit name", "Editar nombre")) },
                    placeholder = { Text(placeholder) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${testTagPrefix}_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (editingItem != null) {
                        OutlinedButton(
                            onClick = {
                                editingItem = null
                                nameText = ""
                                errorMsg = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(tr("Cancelar", "Cancel", "Cancelar"))
                        }
                    }
                    Button(
                        onClick = {
                            val trimmed = nameText.trim()
                            val current = editingItem
                            val dupBuiltIn = builtInDefaults.any { it.equals(trimmed, ignoreCase = true) }
                            val dupCustom = items.any {
                                it.id != current?.id && it.name.equals(trimmed, ignoreCase = true)
                            }
                            when {
                                trimmed.isBlank() -> errorMsg = errInvalid
                                trimmed.length > 48 -> errorMsg = errTooLong
                                dupBuiltIn || dupCustom -> errorMsg = errDup
                                current != null -> {
                                    onUpdate(current, trimmed)
                                    editingItem = null
                                    nameText = ""
                                    errorMsg = null
                                }
                                else -> {
                                    onAdd(trimmed)
                                    nameText = ""
                                    errorMsg = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("${testTagPrefix}_save_button")
                    ) {
                        Icon(
                            imageVector = if (editingItem == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (editingItem == null) tr("Cadastrar", "Add", "Registrar") else tr("Salvar Alteração", "Save Changes", "Guardar Cambio"))
                    }
                }

                if (builtInDefaults.isNotEmpty()) {
                    Text(
                        text = tr("Padrões disponíveis", "Default options", "Opciones predeterminadas"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        builtInDefaults.forEach { def ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = def,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                if (items.isEmpty()) {
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = tr("Cadastrados (${items.size})", "Registered (${items.size})", "Registrados (${items.size})"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items.forEach { item ->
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
                                            imageVector = itemIcon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingItem = item
                                            nameText = item.name
                                            errorMsg = null
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "${tr("Editar", "Edit", "Editar")} ${item.name}",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(onClick = {
                                            if (editingItem?.id == item.id) {
                                                editingItem = null
                                                nameText = ""
                                            }
                                            onDelete(item)
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "${tr("Excluir", "Delete", "Eliminar")} ${item.name}",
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
                Text(tr("Fechar", "Close", "Cerrar"))
            }
        }
    )
}

@Composable
fun SelectActivePlateDialog(
    trucks: List<TruckEntity>,
    currentTruckId: Int?,
    canAddMoreTrucks: Boolean = true,
    onSelectTruck: (TruckEntity) -> Unit,
    onAddTruck: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.LocalShipping,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text(com.example.ui.i18n.tr("Qual placa está em uso?", "Which plate is in use?", "¿Qué matrícula está en uso?")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = com.example.ui.i18n.tr(
                        "Escolha a placa para exibir os fretes, despesas, manutenções e lembretes correspondentes.",
                        "Choose a plate to filter trips, expenses, maintenance and reminders.",
                        "Elige la matrícula para filtrar viajes, gastos, mantenimientos y recordatorios."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                trucks.forEach { truck ->
                    val isSelected = currentTruckId == truck.id
                    Surface(
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else FrotaTheme.extra.borderSubtle,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectTruck(truck) }
                            .testTag("startup_plate_${truck.plate.uppercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PlateTag(plate = truck.plate)
                                    Text(
                                        text = truck.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val details = buildList {
                                    if (truck.driverName.isNotBlank()) add(truck.driverName)
                                    add(formatKm(truck.currentOdometerKm))
                                }.joinToString(" • ")
                                Text(
                                    text = details,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = tr("Selecionada", "Selected", "Seleccionada"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                if (canAddMoreTrucks) {
                    OutlinedButton(
                        onClick = onAddTruck,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("startup_add_truck_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(com.example.ui.i18n.tr("Cadastrar Nova Placa", "Register New Plate", "Registrar Nueva Matrícula"))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(com.example.ui.i18n.tr("Fechar", "Close", "Cerrar"))
            }
        }
    )
}

@Composable
fun SelectableCatalogField(
    label: String,
    value: String,
    placeholder: String,
    dialogTitle: String,
    options: List<String>,
    onValueSelected: (String) -> Unit,
    onRegisterNew: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "catalog_select_field",
    allowClear: Boolean = false
) {
    var showPicker by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable { showPicker = true }
            .testTag(testTag)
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
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (value.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                    color = if (value.isNotBlank()) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = "${tr("Selecionar", "Select", "Seleccionar")} $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showPicker) {
        var newEntryText by remember { mutableStateOf(value) }
        var errorMsg by remember { mutableStateOf<String?>(null) }
        val cleanOptions = remember(options) {
            options.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
        }

        val pickerFocus = LocalFocusManager.current
        val errBlankName = tr("Informe um nome para cadastrar.", "Enter a name to add.", "Ingresa un nombre para registrar.")
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(dialogTitle) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newEntryText,
                        onValueChange = {
                            newEntryText = it
                            errorMsg = null
                        },
                        label = { Text(tr("Novo ou buscar", "New or search", "Nuevo o buscar")) },
                        placeholder = { Text(placeholder) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { pickerFocus.clearFocus() }),
                        isError = errorMsg != null,
                        supportingText = errorMsg?.let { msg -> { Text(msg) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("${testTag}_dialog_input")
                    )
                    Button(
                        onClick = {
                            val trimmed = newEntryText.trim()
                            if (trimmed.isBlank()) {
                                errorMsg = errBlankName
                            } else {
                                if (cleanOptions.none { it.equals(trimmed, ignoreCase = true) }) {
                                    onRegisterNew(trimmed)
                                }
                                onValueSelected(trimmed)
                                showPicker = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("${testTag}_register_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Cadastrar", "Add", "Registrar"))
                    }
                    if (allowClear) {
                        OutlinedButton(
                            onClick = {
                                onValueSelected("")
                                showPicker = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("${testTag}_clear_button")
                        ) {
                            Text(tr("Deixar vazio", "Leave empty", "Dejar vacío"))
                        }
                    }

                    val filtered = if (newEntryText.isBlank() || newEntryText.equals(value, ignoreCase = true)) {
                        cleanOptions
                    } else {
                        cleanOptions.filter { it.contains(newEntryText.trim(), ignoreCase = true) }
                    }

                    if (filtered.isEmpty()) {
                        Text(
                            text = tr(
                                "Nenhuma opção cadastrada ainda. Digite acima e toque em Cadastrar.",
                                "No options yet. Type above and tap Add.",
                                "Aún no hay opciones. Escribe arriba y toca Registrar."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = tr("Opções disponíveis (${filtered.size})", "Available options (${filtered.size})", "Opciones disponibles (${filtered.size})"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        filtered.forEach { opt ->
                            val selected = value.equals(opt, ignoreCase = true)
                            Surface(
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onValueSelected(opt)
                                        showPicker = false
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
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = tr("Selecionado", "Selected", "Seleccionado"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(tr("Fechar", "Close", "Cerrar"))
                }
            }
        )
    }
}
