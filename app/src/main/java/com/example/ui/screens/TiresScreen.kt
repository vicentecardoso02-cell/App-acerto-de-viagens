package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ReminderEntity
import com.example.data.local.ReminderType
import com.example.data.local.TireActionCodec
import com.example.data.local.TireActionEntry
import com.example.data.local.TirePositionEntity
import com.example.data.local.TruckEntity
import com.example.data.model.DateHelpers
import com.example.ui.components.DateSelectorField
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FrotaCard
import com.example.ui.components.LastOdometerHint
import com.example.ui.components.PlateTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.components.parseLongInput
import com.example.ui.theme.FrotaTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.example.data.local.WheelPositionEntity
import com.example.ui.components.TirePanelMode
import com.example.ui.viewmodel.FleetUiState

private val TIRE_ACTION_OPTIONS = listOf(
    "Pneu novo",
    "Recapagem",
    "Rodízio",
    "Conserto / Vulc.",
    "Alinhamento / Balanceamento",
    "Calibragem"
)

private val WHEEL_ACTION_OPTIONS = listOf(
    "Troca de graxa",
    "Troca de rolamento",
    "Troca de lona de freio",
    "Somente revisão",
    "Troca de aranha",
    "Troca de arruela",
    "Troca de porca",
    "Troca de retentor"
)

private data class TireSlotKey(
    val axleIndex: Int,
    val slotCode: String
)

private fun slotsForAxle(axleIndex: Int): List<String> =
    if (axleIndex == 0) listOf("E", "D") else listOf("EE", "EI", "DI", "DE")

private fun wheelSlotsForAxle(): List<String> = listOf("E", "D")

private fun normalizeWheelSlotCode(raw: String): String = when (raw.trim().uppercase()) {
    "E", "EE", "EI" -> "E"
    "D", "DI", "DE" -> "D"
    else -> raw.trim().uppercase()
}

private fun slotFullLabel(axleIndex: Int, slotCode: String): String {
    val axleLabel = "Eixo ${axleIndex + 1}"
    val posLabel = when (slotCode) {
        "E" -> "Esquerdo (Simples)"
        "D" -> "Direito (Simples)"
        "EE" -> "Esquerdo Externo"
        "EI" -> "Esquerdo Interno"
        "DI" -> "Direito Interno"
        "DE" -> "Direito Externo"
        else -> slotCode
    }
    return "$axleLabel • $posLabel"
}

private fun wheelSlotFullLabel(axleIndex: Int, slotCode: String): String {
    val axleLabel = "Eixo ${axleIndex + 1}"
    val posLabel = when (normalizeWheelSlotCode(slotCode)) {
        "E" -> "Esquerdo"
        "D" -> "Direito"
        else -> slotCode
    }
    return "$axleLabel • $posLabel"
}

@Composable
fun TiresScreen(
    state: FleetUiState,
    onAddTruck: () -> Unit,
    onUpdateAxleCount: (Int, Int) -> Unit,
    onSaveTire: (TirePositionEntity) -> Unit,
    onSwapTires: (Int, Int, String, Int, String) -> Unit,
    activeMode: TirePanelMode = TirePanelMode.PNEUS,
    onModeChange: (TirePanelMode) -> Unit = {},
    onSaveWheel: (WheelPositionEntity) -> Unit = {},
    onDeleteWheel: (Int, Int, String) -> Unit = { _, _, _ -> },
    serviceReturnMode: Boolean = false,
    onReturnToService: () -> Unit = {},
    onDeleteTire: (Int, Int, String) -> Unit = { _, _, _ -> },
    onCreateReminderFromTire: (ReminderEntity) -> Unit = {},
    customTireActions: List<String> = emptyList(),
    customWheelActions: List<String> = emptyList(),
    onAddCustomTireAction: (String) -> Unit = {},
    onAddCustomWheelAction: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeTruck = remember(state.trucks, state.selectedTruckId) {
        state.selectedTruckId?.let { id -> state.trucks.firstOrNull { it.id == id } }
            ?: state.trucks.firstOrNull()
    }
    val truckTires = remember(state.tirePositions, activeTruck?.id) {
        if (activeTruck == null) emptyList() else state.tirePositions.filter { it.truckId == activeTruck.id }
    }
    val tireBySlot = remember(truckTires) {
        truckTires.associateBy { TireSlotKey(it.axleIndex, it.slotCode) }
    }
    val truckWheels = remember(state.wheelPositions, activeTruck?.id) {
        if (activeTruck == null) emptyList() else state.wheelPositions.filter { it.truckId == activeTruck.id }
    }
    val wheelBySlot = remember(truckWheels) {
        buildMap<TireSlotKey, WheelPositionEntity> {
            truckWheels.forEach { w ->
                val normSlot = normalizeWheelSlotCode(w.slotCode)
                val key = TireSlotKey(w.axleIndex, normSlot)
                val prev = this[key]
                if (prev == null || w.slotCode == normSlot) {
                    put(key, w.copy(slotCode = normSlot))
                }
            }
        }
    }

    var editingSlot by remember { mutableStateOf<TireSlotKey?>(null) }
    var editingWheelSlot by remember { mutableStateOf<TireSlotKey?>(null) }
    var rotationSource by remember { mutableStateOf<TireSlotKey?>(null) }

    val isWheelMode = activeMode == TirePanelMode.RODAS

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (activeTruck == null) {
            item {
                EmptyStatePanel(
                    title = com.example.ui.i18n.tr("Nenhum caminhão cadastrado", "No truck registered", "Ningún camión registrado"),
                    description = com.example.ui.i18n.tr(
                        "Cadastre um caminhão para visualizar os eixos, registrar trocas de pneus, rodízio e revisão de rodas.",
                        "Register a truck to view axles, log tire changes, rotation, and wheel inspections.",
                        "Registra un camión para ver los ejes, cambios de neumáticos, rotación y revisión de ruedas."
                    ),
                    buttonLabel = com.example.ui.i18n.tr("Cadastrar Caminhão", "Register Truck", "Registrar Camión"),
                    onButtonClick = onAddTruck,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            return@LazyColumn
        }

        val axleCount = activeTruck.axleCount.coerceIn(2, 8)
        val totalTireSlots = 2 + (axleCount - 1) * 4
        val totalWheelSlots = axleCount * 2
        val totalSlots = if (isWheelMode) totalWheelSlots else totalTireSlots
        val filledTireSlots = (0 until axleCount).sumOf { axle ->
            slotsForAxle(axle).count { slot ->
                val p = tireBySlot[TireSlotKey(axle, slot)]
                p != null && (
                    p.installedDateMillis != null ||
                        p.installedOdometerKm != null ||
                        p.brandOrCode.isNotBlank() ||
                        p.actions.isNotEmpty()
                    )
            }
        }
        val filledWheelSlots = (0 until axleCount).sumOf { axle ->
            wheelSlotsForAxle().count { slot ->
                val w = wheelBySlot[TireSlotKey(axle, slot)]
                w != null && (
                    w.installedDateMillis != null ||
                        w.installedOdometerKm != null ||
                        w.brandOrCode.isNotBlank() ||
                        w.actions.isNotEmpty()
                    )
            }
        }

        // Exclusive Mode Toggle: PNEUS vs RODAS
        item(key = "tire_wheel_mode_toggle") {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                TirePanelMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = activeMode == mode,
                        onClick = {
                            if (activeMode != mode) {
                                rotationSource = null
                                editingSlot = null
                                editingWheelSlot = null
                                onModeChange(mode)
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = TirePanelMode.entries.size
                        ),
                        modifier = Modifier.testTag("mode_tab_${mode.name.lowercase()}")
                    ) {
                        val modeLabel = if (mode == TirePanelMode.PNEUS) {
                            com.example.ui.i18n.tr("Pneus", "Tires", "Neumáticos")
                        } else {
                            com.example.ui.i18n.tr("Rodas", "Wheels", "Ruedas")
                        }
                        Text(modeLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Return-to-service banner when opened from Registrar Serviço ("Pneus" or "Revisão de rodas")
        if (serviceReturnMode) {
            item(key = "service_return_banner") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("service_return_banner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isWheelMode) {
                                com.example.ui.i18n.tr("Registrando revisão de rodas", "Logging wheel inspection", "Registrando revisión de ruedas")
                            } else {
                                com.example.ui.i18n.tr("Registrando serviço de pneus", "Logging tire service", "Registrando servicio de neumáticos")
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isWheelMode) {
                                com.example.ui.i18n.tr(
                                    "Toque em uma roda abaixo para registrar e salvar. Você voltará automaticamente ao serviço de onde parou.",
                                    "Tap a wheel below to record and save. You will return to the service form automatically.",
                                    "Toca una rueda abajo para registrar y guardar. Volverás automáticamente al servicio."
                                )
                            } else {
                                com.example.ui.i18n.tr(
                                    "Toque em um pneu abaixo para registrar e salvar. Você voltará automaticamente ao serviço de onde parou.",
                                    "Tap a tire below to record and save. You will return to the service form automatically.",
                                    "Toca un neumático abajo para registrar y guardar. Volverás automáticamente al servicio."
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        OutlinedButton(
                            onClick = onReturnToService,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("return_to_service_banner_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(com.example.ui.i18n.tr("Voltar ao serviço", "Back to service", "Volver al servicio"))
                        }
                    }
                }
            }
        }

        val activeFilledCount = if (isWheelMode) filledWheelSlots else filledTireSlots

        // Truck & Axle Count Editor Card
        item {
            FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isWheelMode) {
                                    com.example.ui.i18n.tr("Revisão de Rodas", "Wheel Inspection", "Revisión de Ruedas")
                                } else {
                                    com.example.ui.i18n.tr("Pneus e Rodízio", "Tires & Rotation", "Neumáticos y Rotación")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${activeTruck.name} • ${formatKm(activeTruck.currentOdometerKm)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (activeTruck.plate.isNotBlank()) {
                            PlateTag(plate = activeTruck.plate)
                        }
                    }

                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = com.example.ui.i18n.tr("Quantidade de eixos", "Number of axles", "Cantidad de ejes"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isWheelMode) {
                                    com.example.ui.i18n.tr(
                                        "Cada eixo: esquerdo e direito ($totalSlots rodas)",
                                        "Each axle: left and right ($totalSlots wheels)",
                                        "Cada eje: izquierdo y derecho ($totalSlots ruedas)"
                                    )
                                } else {
                                    com.example.ui.i18n.tr(
                                        "1º eixo simples • demais duplos ($totalSlots pneus)",
                                        "1st axle single • others dual ($totalSlots tires)",
                                        "1º eje simple • demás dobles ($totalSlots neumáticos)"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (axleCount > 2) {
                                        rotationSource = null
                                        onUpdateAxleCount(activeTruck.id, axleCount - 1)
                                    }
                                },
                                enabled = axleCount > 2,
                                modifier = Modifier.testTag("axle_decrement_button")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = com.example.ui.i18n.tr("Remover eixo", "Remove axle", "Quitar eje"))
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "$axleCount",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                        .testTag("axle_count_value")
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (axleCount < 8) {
                                        onUpdateAxleCount(activeTruck.id, axleCount + 1)
                                    }
                                },
                                enabled = axleCount < 8,
                                modifier = Modifier.testTag("axle_increment_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = com.example.ui.i18n.tr("Adicionar eixo", "Add axle", "Agregar eje"))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = com.example.ui.i18n.tr(
                                "$activeFilledCount / $totalSlots registrados",
                                "$activeFilledCount / $totalSlots recorded",
                                "$activeFilledCount / $totalSlots registrados"
                            ),
                            textColor = if (activeFilledCount == totalSlots) FrotaTheme.extra.profit else MaterialTheme.colorScheme.primary,
                            backgroundColor = if (activeFilledCount == totalSlots) FrotaTheme.extra.profitContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        )
                        if (!isWheelMode) {
                            OutlinedButton(
                                onClick = {
                                    rotationSource = if (rotationSource != null) null else TireSlotKey(0, "E")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("toggle_tire_rotation_mode")
                            ) {
                                Icon(
                                    Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (rotationSource != null) {
                                        com.example.ui.i18n.tr("Cancelar Rodízio", "Cancel Rotation", "Cancelar Rotación")
                                    } else {
                                        com.example.ui.i18n.tr("Rodízio", "Rotate", "Rotación")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!isWheelMode) {
            // Active Rotation Mode Banner (Tires only)
            rotationSource?.let { src ->
                item {
                    Surface(
                        color = FrotaTheme.extra.warningContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("tire_rotation_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = com.example.ui.i18n.tr("Modo Rodízio", "Rotation Mode", "Modo Rotación"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = FrotaTheme.extra.warning
                                )
                                Text(
                                    text = com.example.ui.i18n.tr(
                                        "Origem: ${slotFullLabel(src.axleIndex, src.slotCode)}. Toque em outro pneu para trocar as posições.",
                                        "Source: ${slotFullLabel(src.axleIndex, src.slotCode)}. Tap another tire to swap positions.",
                                        "Origen: ${slotFullLabel(src.axleIndex, src.slotCode)}. Toca otro neumático para intercambiar."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FrotaTheme.extra.warning
                                )
                            }
                            IconButton(onClick = { rotationSource = null }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = com.example.ui.i18n.tr("Cancelar rodízio", "Cancel rotation", "Cancelar rotación"),
                                    tint = FrotaTheme.extra.warning
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Under-Truck Chassis & Tires Diagram
            item(key = "tire_diagram_card") {
                FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = com.example.ui.i18n.tr("Vista inferior do caminhão — Pneus", "Under-truck view — Tires", "Vista inferior del camión — Neumáticos"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = com.example.ui.i18n.tr(
                                "Toque em qualquer pneu para lançar data, km inicial e serviços realizados",
                                "Tap any tire to log date, initial odometer and services performed",
                                "Toca cualquier neumático para registrar fecha, km inicial y servicios"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))

                        UnderTruckDiagram(
                            axleCount = axleCount,
                            filledBySlot = (0 until axleCount).flatMap { axle ->
                                slotsForAxle(axle).mapNotNull { slot ->
                                    val key = TireSlotKey(axle, slot)
                                    val pos = tireBySlot[key]
                                    val hasData = pos != null && (
                                        pos.installedDateMillis != null ||
                                            pos.installedOdometerKm != null ||
                                            pos.brandOrCode.isNotBlank() ||
                                            pos.actions.isNotEmpty()
                                        )
                                    if (hasData) key to true else null
                                }
                            }.toMap(),
                            rotationSource = rotationSource,
                            slotTestTagPrefix = "tire_slot",
                            filledColor = FrotaTheme.extra.profit,
                            isWheelMode = false,
                            onSlotClick = { clicked ->
                                val src = rotationSource
                                if (src != null) {
                                    if (src == clicked) {
                                        rotationSource = null
                                    } else {
                                        onSwapTires(
                                            activeTruck.id,
                                            src.axleIndex,
                                            src.slotCode,
                                            clicked.axleIndex,
                                            clicked.slotCode
                                        )
                                        rotationSource = null
                                    }
                                } else {
                                    editingSlot = clicked
                                }
                            }
                        )

                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendChip(color = FrotaTheme.extra.profit, label = com.example.ui.i18n.tr("Registrado", "Recorded", "Registrado"))
                            Spacer(Modifier.width(12.dp))
                            LegendChip(color = MaterialTheme.colorScheme.outlineVariant, label = com.example.ui.i18n.tr("Sem registro", "No record", "Sin registro"))
                            Spacer(Modifier.width(12.dp))
                            LegendChip(color = FrotaTheme.extra.warning, label = com.example.ui.i18n.tr("Rodízio", "Rotation", "Rotación"))
                        }
                    }
                }
            }

            // Registered Tire Details by Axle
            item(key = "tire_records_header") {
                SectionHeader(
                    title = com.example.ui.i18n.tr("Registros de Pneus por Eixo", "Tire Records by Axle", "Registros de Neumáticos por Eje"),
                    subtitle = com.example.ui.i18n.tr("Quilometragem inicial, data e serviços de cada pneu", "Initial odometer, date and services for each tire", "Kilometraje inicial, fecha y servicios de cada neumático"),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            (0 until axleCount).forEach { axleIndex ->
                item(key = "tire_axle_card_$axleIndex") {
                    val axleSlots = slotsForAxle(axleIndex)
                    FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (axleIndex == 0) {
                                    com.example.ui.i18n.tr("Eixo 1 — Rodagem Simples", "Axle 1 — Single Wheel", "Eje 1 — Rodado Simple")
                                } else {
                                    com.example.ui.i18n.tr("Eixo ${axleIndex + 1} — Rodagem Dupla", "Axle ${axleIndex + 1} — Dual Wheel", "Eje ${axleIndex + 1} — Rodado Doble")
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            axleSlots.forEach { slotCode ->
                                val key = TireSlotKey(axleIndex, slotCode)
                                val pos = tireBySlot[key]
                                val hasData = pos != null && (
                                    pos.installedDateMillis != null ||
                                        pos.installedOdometerKm != null ||
                                        pos.brandOrCode.isNotBlank() ||
                                        pos.actions.isNotEmpty()
                                    )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .clickable { editingSlot = key }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = slotFullLabel(axleIndex, slotCode).substringAfter("• "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (hasData && pos != null) {
                                            val details = buildList {
                                                pos.installedDateMillis?.let { add(formatDate(it)) }
                                                pos.installedOdometerKm?.let { add("${com.example.ui.i18n.tr("Km inicial", "Initial km", "Km inicial")}: ${formatKm(it)}") }
                                                if (pos.brandOrCode.isNotBlank()) add(pos.brandOrCode)
                                            }.joinToString(" • ")
                                            if (details.isNotBlank()) {
                                                Text(
                                                    text = details,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (pos.actions.isNotEmpty()) {
                                                val actionsSummary = pos.actions.joinToString(" • ") {
                                                    if (it.dateMillis > 0L) "${it.name} (${formatDate(it.dateMillis)})" else it.name
                                                }
                                                Text(
                                                    text = actionsSummary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = com.example.ui.i18n.tr("Toque para registrar", "Tap to record", "Toca para registrar"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusBadge(
                                        text = slotCode,
                                        textColor = if (hasData) FrotaTheme.extra.profit else MaterialTheme.colorScheme.onSurfaceVariant,
                                        backgroundColor = if (hasData) FrotaTheme.extra.profitContainer else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Interactive Under-Truck Chassis & Wheels Diagram (COMPLETELY SEPARATE from Tires)
            item(key = "wheel_diagram_card") {
                FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = com.example.ui.i18n.tr("Vista inferior do caminhão — Rodas", "Under-truck view — Wheels", "Vista inferior del camión — Ruedas"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = com.example.ui.i18n.tr(
                                "Toque em qualquer roda para registrar troca de graxa, rolamento, lona, revisão e demais itens",
                                "Tap any wheel to record grease, bearing, brake lining, inspection and other items",
                                "Toca cualquier rueda para registrar grasa, rodamiento, zapata de freno, revisión y demás"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))

                        UnderTruckDiagram(
                            axleCount = axleCount,
                            filledBySlot = (0 until axleCount).flatMap { axle ->
                                wheelSlotsForAxle().mapNotNull { slot ->
                                    val key = TireSlotKey(axle, slot)
                                    val pos = wheelBySlot[key]
                                    val hasData = pos != null && (
                                        pos.installedDateMillis != null ||
                                            pos.installedOdometerKm != null ||
                                            pos.brandOrCode.isNotBlank() ||
                                            pos.actions.isNotEmpty()
                                        )
                                    if (hasData) key to true else null
                                }
                            }.toMap(),
                            rotationSource = null,
                            slotTestTagPrefix = "wheel_slot",
                            filledColor = FrotaTheme.extra.info,
                            isWheelMode = true,
                            onSlotClick = { clicked ->
                                editingWheelSlot = clicked
                            }
                        )

                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendChip(color = FrotaTheme.extra.info, label = com.example.ui.i18n.tr("Roda revisada", "Inspected wheel", "Rueda revisada"))
                            Spacer(Modifier.width(12.dp))
                            LegendChip(color = MaterialTheme.colorScheme.outlineVariant, label = com.example.ui.i18n.tr("Sem registro", "No record", "Sin registro"))
                        }
                    }
                }
            }

            // Registered Wheel Details by Axle
            item(key = "wheel_records_header") {
                SectionHeader(
                    title = com.example.ui.i18n.tr("Registros de Rodas por Eixo", "Wheel Records by Axle", "Registros de Ruedas por Eje"),
                    subtitle = com.example.ui.i18n.tr("Graxa, rolamento, lona de freio, aranha, arruela, porca, retentor", "Grease, bearing, brake lining, spider, washer, nut, seal", "Grasa, rodamiento, zapata, araña, arandela, tuerca, retén"),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            (0 until axleCount).forEach { axleIndex ->
                item(key = "wheel_axle_card_$axleIndex") {
                    val axleSlots = wheelSlotsForAxle()
                    FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = com.example.ui.i18n.tr(
                                    "Eixo ${axleIndex + 1} — Esquerdo e Direito",
                                    "Axle ${axleIndex + 1} — Left & Right",
                                    "Eje ${axleIndex + 1} — Izquierdo y Derecho"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = FrotaTheme.extra.info
                            )
                            axleSlots.forEach { slotCode ->
                                val key = TireSlotKey(axleIndex, slotCode)
                                val pos = wheelBySlot[key]
                                val hasData = pos != null && (
                                    pos.installedDateMillis != null ||
                                        pos.installedOdometerKm != null ||
                                        pos.brandOrCode.isNotBlank() ||
                                        pos.actions.isNotEmpty()
                                    )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .clickable { editingWheelSlot = key }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = wheelSlotFullLabel(axleIndex, slotCode).substringAfter("• "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (hasData && pos != null) {
                                            val details = buildList {
                                                pos.installedDateMillis?.let { add(formatDate(it)) }
                                                pos.installedOdometerKm?.let { add("${com.example.ui.i18n.tr("Km inicial", "Initial km", "Km inicial")}: ${formatKm(it)}") }
                                            }.joinToString(" • ")
                                            if (details.isNotBlank()) {
                                                Text(
                                                    text = details,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (pos.actions.isNotEmpty()) {
                                                val actionsSummary = pos.actions.joinToString(" • ") {
                                                    if (it.dateMillis > 0L) "${it.name} (${formatDate(it.dateMillis)})" else it.name
                                                }
                                                Text(
                                                    text = actionsSummary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = FrotaTheme.extra.info,
                                                    maxLines = 4,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = com.example.ui.i18n.tr("Toque para registrar", "Tap to record", "Toca para registrar"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusBadge(
                                        text = slotCode,
                                        textColor = if (hasData) FrotaTheme.extra.info else MaterialTheme.colorScheme.onSurfaceVariant,
                                        backgroundColor = if (hasData) FrotaTheme.extra.infoContainer else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingSlot?.let { slotKey ->
        if (activeTruck != null && !isWheelMode) {
            val existing = tireBySlot[slotKey]
            TirePositionEditSheet(
                truck = activeTruck,
                slotKey = slotKey,
                existing = existing,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm ?: activeTruck.currentOdometerKm,
                customActions = customTireActions,
                onAddCustomAction = onAddCustomTireAction,
                onDismiss = { editingSlot = null },
                onStartRotation = {
                    editingSlot = null
                    rotationSource = slotKey
                },
                onDelete = {
                    onDeleteTire(activeTruck.id, slotKey.axleIndex, slotKey.slotCode)
                    editingSlot = null
                },
                onCreateReminder = onCreateReminderFromTire,
                onSave = { updated ->
                    onSaveTire(updated)
                    editingSlot = null
                }
            )
        }
    }

    editingWheelSlot?.let { slotKey ->
        if (activeTruck != null && isWheelMode) {
            val existing = wheelBySlot[slotKey]
            WheelPositionEditSheet(
                truck = activeTruck,
                slotKey = slotKey,
                existing = existing,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm ?: activeTruck.currentOdometerKm,
                customActions = customWheelActions,
                onAddCustomAction = onAddCustomWheelAction,
                onDismiss = { editingWheelSlot = null },
                onDelete = {
                    onDeleteWheel(activeTruck.id, slotKey.axleIndex, slotKey.slotCode)
                    editingWheelSlot = null
                },
                onCreateReminder = onCreateReminderFromTire,
                onSave = { updated ->
                    onSaveWheel(updated)
                    editingWheelSlot = null
                }
            )
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun UnderTruckDiagram(
    axleCount: Int,
    filledBySlot: Map<TireSlotKey, Boolean>,
    rotationSource: TireSlotKey?,
    slotTestTagPrefix: String,
    filledColor: Color,
    isWheelMode: Boolean = false,
    onSlotClick: (TireSlotKey) -> Unit
) {
    val railColor = MaterialTheme.colorScheme.outline
    val cabColor = MaterialTheme.colorScheme.surfaceVariant
    val axleColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Under-truck chassis frame drawn behind the interactive axle rows
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height((76 + axleCount * 88).dp)
        ) {
            val centerX = size.width / 2f
            val railOffset = (size.width * 0.08f).coerceAtLeast(24f)
            val topY = 58.dp.toPx()
            val bottomY = size.height - 22.dp.toPx()

            // Front cab / bumper silhouette
            val cabW = (size.width * 0.56f).coerceAtMost(210.dp.toPx())
            drawRoundRect(
                color = cabColor,
                topLeft = Offset(centerX - cabW / 2f, 8.dp.toPx()),
                size = Size(cabW, 56.dp.toPx()),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
            )
            drawRoundRect(
                color = railColor.copy(alpha = 0.55f),
                topLeft = Offset(centerX - cabW / 2f, 8.dp.toPx()),
                size = Size(cabW, 56.dp.toPx()),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )

            // Longitudinal chassis rails (left and right)
            val railWidth = 8.dp.toPx()
            drawRoundRect(
                color = railColor.copy(alpha = 0.65f),
                topLeft = Offset(centerX - railOffset - railWidth / 2f, topY),
                size = Size(railWidth, (bottomY - topY).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = railColor.copy(alpha = 0.65f),
                topLeft = Offset(centerX + railOffset - railWidth / 2f, topY),
                size = Size(railWidth, (bottomY - topY).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )

            // Crossbars & axle bars
            for (i in 0 until axleCount) {
                val axleY = (76 + i * 88 + 38).dp.toPx()
                val halfSpan = (size.width * 0.36f).coerceAtMost(148.dp.toPx())
                drawLine(
                    color = axleColor,
                    start = Offset(centerX - halfSpan, axleY),
                    end = Offset(centerX + halfSpan, axleY),
                    strokeWidth = 6.dp.toPx()
                )
                // Differential housing on rear axles
                if (i >= 1) {
                    drawCircle(
                        color = railColor.copy(alpha = 0.8f),
                        radius = 10.dp.toPx(),
                        center = Offset(centerX, axleY)
                    )
                }
            }
        }

        // Foreground labels & clickable slots
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .height(64.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = com.example.ui.i18n.tr("▲ FRENTE", "▲ FRONT", "▲ FRENTE"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))

            for (axleIndex in 0 until axleCount) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (axleIndex == 0) {
                            com.example.ui.i18n.tr("Eixo 1 • Simples", "Axle 1 • Single", "Eje 1 • Simple")
                        } else {
                            com.example.ui.i18n.tr("Eixo ${axleIndex + 1} • Dupla", "Axle ${axleIndex + 1} • Dual", "Eje ${axleIndex + 1} • Doble")
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    if (axleIndex == 0 || isWheelMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(Modifier.width(12.dp))
                            SlotButton(
                                slotKey = TireSlotKey(axleIndex, "E"),
                                hasData = filledBySlot[TireSlotKey(axleIndex, "E")] == true,
                                isRotationSource = rotationSource == TireSlotKey(axleIndex, "E"),
                                isRotationActive = rotationSource != null,
                                filledColor = filledColor,
                                isDual = false,
                                isWheelMode = isWheelMode,
                                testTagPrefix = slotTestTagPrefix,
                                onClick = { onSlotClick(TireSlotKey(axleIndex, "E")) }
                            )
                            Spacer(Modifier.weight(1f))
                            SlotButton(
                                slotKey = TireSlotKey(axleIndex, "D"),
                                hasData = filledBySlot[TireSlotKey(axleIndex, "D")] == true,
                                isRotationSource = rotationSource == TireSlotKey(axleIndex, "D"),
                                isRotationActive = rotationSource != null,
                                filledColor = filledColor,
                                isDual = false,
                                isWheelMode = isWheelMode,
                                testTagPrefix = slotTestTagPrefix,
                                onClick = { onSlotClick(TireSlotKey(axleIndex, "D")) }
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                    } else {
                        // Two clearly separated dual tires/wheels per side
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                SlotButton(
                                    slotKey = TireSlotKey(axleIndex, "EE"),
                                    hasData = filledBySlot[TireSlotKey(axleIndex, "EE")] == true,
                                    isRotationSource = rotationSource == TireSlotKey(axleIndex, "EE"),
                                    isRotationActive = rotationSource != null,
                                    filledColor = filledColor,
                                    isDual = true,
                                    isWheelMode = isWheelMode,
                                    testTagPrefix = slotTestTagPrefix,
                                    onClick = { onSlotClick(TireSlotKey(axleIndex, "EE")) }
                                )
                                SlotButton(
                                    slotKey = TireSlotKey(axleIndex, "EI"),
                                    hasData = filledBySlot[TireSlotKey(axleIndex, "EI")] == true,
                                    isRotationSource = rotationSource == TireSlotKey(axleIndex, "EI"),
                                    isRotationActive = rotationSource != null,
                                    filledColor = filledColor,
                                    isDual = true,
                                    isWheelMode = isWheelMode,
                                    testTagPrefix = slotTestTagPrefix,
                                    onClick = { onSlotClick(TireSlotKey(axleIndex, "EI")) }
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                SlotButton(
                                    slotKey = TireSlotKey(axleIndex, "DI"),
                                    hasData = filledBySlot[TireSlotKey(axleIndex, "DI")] == true,
                                    isRotationSource = rotationSource == TireSlotKey(axleIndex, "DI"),
                                    isRotationActive = rotationSource != null,
                                    filledColor = filledColor,
                                    isDual = true,
                                    isWheelMode = isWheelMode,
                                    testTagPrefix = slotTestTagPrefix,
                                    onClick = { onSlotClick(TireSlotKey(axleIndex, "DI")) }
                                )
                                SlotButton(
                                    slotKey = TireSlotKey(axleIndex, "DE"),
                                    hasData = filledBySlot[TireSlotKey(axleIndex, "DE")] == true,
                                    isRotationSource = rotationSource == TireSlotKey(axleIndex, "DE"),
                                    isRotationActive = rotationSource != null,
                                    filledColor = filledColor,
                                    isDual = true,
                                    isWheelMode = isWheelMode,
                                    testTagPrefix = slotTestTagPrefix,
                                    onClick = { onSlotClick(TireSlotKey(axleIndex, "DE")) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotButton(
    slotKey: TireSlotKey,
    hasData: Boolean,
    isRotationSource: Boolean,
    isRotationActive: Boolean,
    filledColor: Color,
    isDual: Boolean,
    isWheelMode: Boolean,
    testTagPrefix: String,
    onClick: () -> Unit
) {
    val bgColor = when {
        isRotationSource -> FrotaTheme.extra.warning
        hasData -> filledColor
        else -> Color(0xFF334155)
    }
    val borderColor = when {
        isRotationSource -> Color.White
        isRotationActive -> FrotaTheme.extra.warning
        hasData -> Color.White.copy(alpha = 0.85f)
        else -> Color(0xFF64748B)
    }
    // Keep 48dp accessible hit area while making dual tire/wheel visuals narrower
    // so each side visibly shows two distinct separated tires/wheels (~16dp visual gap).
    val visualWidth = if (isDual) 34.dp else 42.dp
    val visualHeight = if (isDual) 58.dp else 60.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 48.dp, height = 64.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("${testTagPrefix}_${slotKey.axleIndex}_${slotKey.slotCode}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = visualWidth, height = visualHeight)
                .clip(RoundedCornerShape(if (isWheelMode) 12.dp else 8.dp))
                .background(bgColor)
                .border(
                    width = if (isRotationSource || isRotationActive) 2.dp else 1.5.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(if (isWheelMode) 12.dp else 8.dp)
                )
        ) {
            if (isWheelMode) {
                // Draw subtle wheel hub ring inside each wheel slot
                Canvas(modifier = Modifier.size(width = visualWidth, height = visualHeight)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(cx, 6.dp.toPx()),
                        end = Offset(cx, size.height - 6.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.28f),
                        radius = 8.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            } else {
                // Subtle tire tread lines
                Canvas(modifier = Modifier.size(width = visualWidth, height = visualHeight)) {
                    val lines = 3
                    for (k in 1..lines) {
                        val y = size.height * k / (lines + 1f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.14f),
                            start = Offset(4.dp.toPx(), y),
                            end = Offset(size.width - 4.dp.toPx(), y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(1.dp)
            ) {
                Text(
                    text = slotKey.slotCode,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isDual) 10.sp else 11.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                if (hasData) {
                    Text(
                        text = "OK",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TirePositionEditSheet(
    truck: TruckEntity,
    slotKey: TireSlotKey,
    existing: TirePositionEntity?,
    lastRecordedOdometerKm: Long?,
    customActions: List<String> = emptyList(),
    onAddCustomAction: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onStartRotation: () -> Unit,
    onDelete: () -> Unit,
    onCreateReminder: (ReminderEntity) -> Unit,
    onSave: (TirePositionEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dateMillis by remember {
        mutableLongStateOf(existing?.installedDateMillis ?: DateHelpers.todayNoonMillis())
    }
    var odoText by remember {
        mutableStateOf(existing?.installedOdometerKm?.takeIf { it > 0L }?.toString() ?: "")
    }
    var brandOrCode by remember { mutableStateOf(existing?.brandOrCode ?: "") }

    val initialActions = remember(existing) {
        existing?.actions?.associate { it.name to it.dateMillis } ?: emptyMap()
    }
    var newTireActionText by remember { mutableStateOf("") }
    var localAddedTireActions by remember(existing) { mutableStateOf<List<String>>(emptyList()) }
    val actionChecked = remember(existing) {
        mutableStateMapOf<String, Boolean>().apply {
            (TIRE_ACTION_OPTIONS + customActions).forEach { put(it, initialActions.containsKey(it)) }
            initialActions.keys.forEach { put(it, true) }
        }
    }
    val allActionOptions = remember(existing, customActions, localAddedTireActions) {
        (TIRE_ACTION_OPTIONS + customActions + localAddedTireActions + initialActions.keys)
            .distinctBy { it.lowercase() }
    }

    var createReminder by remember { mutableStateOf(false) }
    var reminderTitle by remember {
        mutableStateOf("Revisar pneu ${slotKey.slotCode} (Eixo ${slotKey.axleIndex + 1})")
    }
    var reminderByDate by remember { mutableStateOf(true) }
    var reminderDateMillis by remember {
        mutableLongStateOf(DateHelpers.todayNoonMillis() + 30L * 86_400_000L)
    }
    var reminderKmToGoText by remember { mutableStateOf("") }

    var showDeleteConfirm by remember { mutableStateOf(false) }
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = slotFullLabel(slotKey.axleIndex, slotKey.slotCode),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "${truck.name} (${truck.plate})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            DateSelectorField(
                label = "Data do registro / troca",
                dateMillis = dateMillis,
                onDateSelected = { dateMillis = it }
            )

            Column {
                OutlinedTextField(
                    value = odoText,
                    onValueChange = {
                        odoText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        errorMsg = null
                    },
                    label = { Text("Quilometragem inicial do pneu (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tire_odometer_input")
                )
                LastOdometerHint(lastKm = lastRecordedOdometerKm)
            }

            OutlinedTextField(
                value = brandOrCode,
                onValueChange = { brandOrCode = it },
                label = { Text("Marca / Nº de fogo (opcional)") },
                placeholder = { Text("Ex: Michelin / Fogo 104") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tire_brand_input")
            )

            // Checkboxes for what was done with individual dates
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "O que foi feito neste pneu",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    allActionOptions.forEach { actionName ->
                        val checked = actionChecked[actionName] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { actionChecked[actionName] = !checked }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { actionChecked[actionName] = it },
                                modifier = Modifier.testTag("tire_action_check_$actionName")
                            )
                            Text(
                                text = actionName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newTireActionText,
                            onValueChange = { newTireActionText = it },
                            placeholder = { Text("Novo serviço de pneu") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tire_new_action_input")
                        )
                        Button(
                            onClick = {
                                val clean = newTireActionText.trim()
                                if (clean.isNotEmpty()) {
                                    onAddCustomAction(clean)
                                    if (allActionOptions.none { it.equals(clean, ignoreCase = true) }) {
                                        localAddedTireActions = localAddedTireActions + clean
                                    }
                                    actionChecked[clean] = true
                                    newTireActionText = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("tire_add_action_button")
                        ) {
                            Text("Cadastrar")
                        }
                    }
                }
            }

            // Optional Reminder creation directly from Tire sheet
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { createReminder = !createReminder },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = createReminder,
                            onCheckedChange = { createReminder = it },
                            modifier = Modifier.testTag("tire_create_reminder_checkbox")
                        )
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Criar lembrete para este pneu",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (createReminder) {
                        OutlinedTextField(
                            value = reminderTitle,
                            onValueChange = { reminderTitle = it },
                            label = { Text("Título do lembrete") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tire_reminder_title_input")
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { reminderByDate = !reminderByDate },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = reminderByDate,
                                onCheckedChange = { reminderByDate = it }
                            )
                            Text("Lembrar por data", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (reminderByDate) {
                            DateSelectorField(
                                label = "Data do lembrete",
                                dateMillis = reminderDateMillis,
                                onDateSelected = { reminderDateMillis = it }
                            )
                        }
                        Column {
                            OutlinedTextField(
                                value = reminderKmToGoText,
                                onValueChange = { reminderKmToGoText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Km a fazer para avisar (opcional)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tire_reminder_km_input")
                            )
                            LastOdometerHint(lastKm = lastRecordedOdometerKm)
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedButton(
                onClick = onStartRotation,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("tire_start_rotation_button")
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Fazer Rodízio com outro pneu")
            }

            if (existing != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_tire_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Excluir registro deste pneu")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        val kmVal = if (odoText.isBlank()) null else parseLongInput(odoText)
                        val reminderKmToGo = if (reminderKmToGoText.isBlank()) null else parseLongInput(reminderKmToGoText)
                        if (odoText.isNotBlank() && (kmVal == null || kmVal <= 0L)) {
                            errorMsg = "Informe uma quilometragem inicial válida."
                        } else if (createReminder && !reminderByDate && (reminderKmToGo == null || reminderKmToGo <= 0L)) {
                            errorMsg = "Para criar lembrete, defina uma data ou quilometragem a fazer."
                        } else {
                            val selectedActions = allActionOptions
                                .filter { actionChecked[it] == true }
                                .map { name ->
                                    TireActionEntry(
                                        name = name,
                                        dateMillis = dateMillis
                                    )
                                }
                            onSave(
                                TirePositionEntity(
                                    id = existing?.id ?: 0,
                                    truckId = truck.id,
                                    axleIndex = slotKey.axleIndex,
                                    slotCode = slotKey.slotCode,
                                    installedDateMillis = dateMillis,
                                    installedOdometerKm = kmVal,
                                    brandOrCode = brandOrCode.trim(),
                                    notes = "",
                                    actionsJson = TireActionCodec.encode(selectedActions)
                                )
                            )
                            if (createReminder) {
                                val baseKm = kmVal ?: lastRecordedOdometerKm ?: truck.currentOdometerKm
                                val targetKm = reminderKmToGo?.takeIf { it > 0L }?.let { baseKm + it }
                                onCreateReminder(
                                    ReminderEntity(
                                        truckId = truck.id,
                                        type = ReminderType.MANUTENCAO,
                                        title = reminderTitle.trim().ifBlank {
                                            "Revisar pneu ${slotKey.slotCode} (Eixo ${slotKey.axleIndex + 1})"
                                        },
                                        targetDateMillis = if (reminderByDate) reminderDateMillis else null,
                                        targetOdometerKm = targetKm,
                                        kmToGo = reminderKmToGo?.takeIf { it > 0L }
                                    )
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("save_tire_button")
                ) {
                    Text("Salvar Pneu")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Excluir registro do pneu?") },
            text = { Text("Os dados registrados em ${slotFullLabel(slotKey.axleIndex, slotKey.slotCode)} serão apagados e o pneu voltará para \"Sem registro\".") },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WheelPositionEditSheet(
    truck: TruckEntity,
    slotKey: TireSlotKey,
    existing: WheelPositionEntity?,
    lastRecordedOdometerKm: Long?,
    customActions: List<String> = emptyList(),
    onAddCustomAction: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onCreateReminder: (ReminderEntity) -> Unit,
    onSave: (WheelPositionEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dateMillis by remember {
        mutableLongStateOf(existing?.installedDateMillis ?: DateHelpers.todayNoonMillis())
    }
    var odoText by remember {
        mutableStateOf(existing?.installedOdometerKm?.takeIf { it > 0L }?.toString() ?: "")
    }

    val initialActions = remember(existing) {
        existing?.actions?.associate { it.name to it.dateMillis } ?: emptyMap()
    }
    var newWheelActionText by remember { mutableStateOf("") }
    var localAddedWheelActions by remember(existing) { mutableStateOf<List<String>>(emptyList()) }
    val actionChecked = remember(existing) {
        mutableStateMapOf<String, Boolean>().apply {
            (WHEEL_ACTION_OPTIONS + customActions).forEach { put(it, initialActions.containsKey(it)) }
            initialActions.keys.forEach { put(it, true) }
        }
    }
    val allActionOptions = remember(existing, customActions, localAddedWheelActions) {
        (WHEEL_ACTION_OPTIONS + customActions + localAddedWheelActions + initialActions.keys)
            .distinctBy { it.lowercase() }
    }

    var createReminder by remember { mutableStateOf(false) }
    var reminderTitle by remember {
        mutableStateOf("Revisar roda ${slotKey.slotCode} (Eixo ${slotKey.axleIndex + 1})")
    }
    var reminderByDate by remember { mutableStateOf(true) }
    var reminderDateMillis by remember {
        mutableLongStateOf(DateHelpers.todayNoonMillis() + 30L * 86_400_000L)
    }
    var reminderKmToGoText by remember { mutableStateOf("") }

    var showDeleteConfirm by remember { mutableStateOf(false) }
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Roda • ${slotFullLabel(slotKey.axleIndex, slotKey.slotCode)}",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "${truck.name} (${truck.plate})",
                style = MaterialTheme.typography.bodyMedium,
                color = FrotaTheme.extra.info,
                fontWeight = FontWeight.SemiBold
            )

            DateSelectorField(
                label = "Data da revisão / troca",
                dateMillis = dateMillis,
                onDateSelected = { dateMillis = it }
            )

            Column {
                OutlinedTextField(
                    value = odoText,
                    onValueChange = {
                        odoText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        errorMsg = null
                    },
                    label = { Text("Quilometragem inicial da roda (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wheel_odometer_input")
                )
                LastOdometerHint(lastKm = lastRecordedOdometerKm)
            }

            // 8 wheel service checkboxes with individual dates
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "O que foi feito nesta roda",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    allActionOptions.forEach { actionName ->
                        val checked = actionChecked[actionName] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { actionChecked[actionName] = !checked }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { actionChecked[actionName] = it },
                                modifier = Modifier.testTag("wheel_action_check_$actionName")
                            )
                            Text(
                                text = actionName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newWheelActionText,
                            onValueChange = { newWheelActionText = it },
                            placeholder = { Text("Novo serviço de roda") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wheel_new_action_input")
                        )
                        Button(
                            onClick = {
                                val clean = newWheelActionText.trim()
                                if (clean.isNotEmpty()) {
                                    onAddCustomAction(clean)
                                    if (allActionOptions.none { it.equals(clean, ignoreCase = true) }) {
                                        localAddedWheelActions = localAddedWheelActions + clean
                                    }
                                    actionChecked[clean] = true
                                    newWheelActionText = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("wheel_add_action_button")
                        ) {
                            Text("Cadastrar")
                        }
                    }
                }
            }

            // Optional Reminder creation directly from Wheel sheet
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { createReminder = !createReminder },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = createReminder,
                            onCheckedChange = { createReminder = it },
                            modifier = Modifier.testTag("wheel_create_reminder_checkbox")
                        )
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = FrotaTheme.extra.info,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Criar lembrete para esta roda",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (createReminder) {
                        OutlinedTextField(
                            value = reminderTitle,
                            onValueChange = { reminderTitle = it },
                            label = { Text("Título do lembrete") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wheel_reminder_title_input")
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { reminderByDate = !reminderByDate },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = reminderByDate,
                                onCheckedChange = { reminderByDate = it }
                            )
                            Text("Lembrar por data", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (reminderByDate) {
                            DateSelectorField(
                                label = "Data do lembrete",
                                dateMillis = reminderDateMillis,
                                onDateSelected = { reminderDateMillis = it }
                            )
                        }
                        Column {
                            OutlinedTextField(
                                value = reminderKmToGoText,
                                onValueChange = { reminderKmToGoText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Km a fazer para avisar (opcional)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wheel_reminder_km_input")
                            )
                            LastOdometerHint(lastKm = lastRecordedOdometerKm)
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (existing != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_wheel_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Excluir registro desta roda")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        val kmVal = if (odoText.isBlank()) null else parseLongInput(odoText)
                        val reminderKmToGo = if (reminderKmToGoText.isBlank()) null else parseLongInput(reminderKmToGoText)
                        if (odoText.isNotBlank() && (kmVal == null || kmVal <= 0L)) {
                            errorMsg = "Informe uma quilometragem inicial válida."
                        } else if (createReminder && !reminderByDate && (reminderKmToGo == null || reminderKmToGo <= 0L)) {
                            errorMsg = "Para criar lembrete, defina uma data ou quilometragem a fazer."
                        } else {
                            val selectedActions = allActionOptions
                                .filter { actionChecked[it] == true }
                                .map { name ->
                                    TireActionEntry(
                                        name = name,
                                        dateMillis = dateMillis
                                    )
                                }
                            onSave(
                                WheelPositionEntity(
                                    id = existing?.id ?: 0,
                                    truckId = truck.id,
                                    axleIndex = slotKey.axleIndex,
                                    slotCode = slotKey.slotCode,
                                    installedDateMillis = dateMillis,
                                    installedOdometerKm = kmVal,
                                    brandOrCode = "",
                                    notes = "",
                                    actionsJson = TireActionCodec.encode(selectedActions)
                                )
                            )
                            if (createReminder) {
                                val baseKm = kmVal ?: lastRecordedOdometerKm ?: truck.currentOdometerKm
                                val targetKm = reminderKmToGo?.takeIf { it > 0L }?.let { baseKm + it }
                                onCreateReminder(
                                    ReminderEntity(
                                        truckId = truck.id,
                                        type = ReminderType.MANUTENCAO,
                                        title = reminderTitle.trim().ifBlank {
                                            "Revisar roda ${slotKey.slotCode} (Eixo ${slotKey.axleIndex + 1})"
                                        },
                                        targetDateMillis = if (reminderByDate) reminderDateMillis else null,
                                        targetOdometerKm = targetKm,
                                        kmToGo = reminderKmToGo?.takeIf { it > 0L }
                                    )
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("save_wheel_button")
                ) {
                    Text("Salvar Roda")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Excluir registro da roda?") },
            text = { Text("Os dados registrados em ${slotFullLabel(slotKey.axleIndex, slotKey.slotCode)} serão apagados e a roda voltará para \"Sem registro\".") },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
