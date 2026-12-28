package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FreightDirection
import com.example.data.local.TripFreightEntity
import com.example.data.model.DateHelpers
import com.example.ui.theme.FrotaTheme
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripFreightFormSheet(
    tripId: Int,
    tripRouteLabel: String,
    suggestedOrigin: String = "",
    suggestedDestination: String = "",
    suggestedDirection: FreightDirection = FreightDirection.VOLTA,
    defaultCommissionPercent: Double = 0.0,
    lastRecordedOdometerKm: Long? = null,
    recentOrigins: List<String> = emptyList(),
    recentDestinations: List<String> = emptyList(),
    recentClients: List<String> = emptyList(),
    recentCargoTypes: List<String> = emptyList(),
    existingFreight: TripFreightEntity? = null,
    onAddRoute: (String) -> Unit = {},
    onAddClient: (String) -> Unit = {},
    onAddCargoType: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (TripFreightEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var direction by remember {
        mutableStateOf(existingFreight?.direction ?: suggestedDirection)
    }
    var origin by remember { mutableStateOf(existingFreight?.origin ?: suggestedOrigin) }
    var destination by remember { mutableStateOf(existingFreight?.destination ?: suggestedDestination) }
    var client by remember { mutableStateOf(existingFreight?.clientName ?: "") }
    var cargoType by remember { mutableStateOf(existingFreight?.cargoType ?: "") }
    var weightText by remember {
        mutableStateOf(
            existingFreight?.cargoWeightTons?.takeIf { it > 0.0 }?.toString()?.replace(".", ",") ?: ""
        )
    }
    var freightText by remember {
        mutableStateOf(
            existingFreight?.freightValue?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var commissionText by remember {
        val initialPct = existingFreight?.commissionPercent ?: defaultCommissionPercent
        mutableStateOf(
            if (initialPct > 0.0) formatPercentLabel(initialPct) else ""
        )
    }
    var advanceText by remember {
        mutableStateOf(
            existingFreight?.advanceAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var inssText by remember {
        mutableStateOf(
            existingFreight?.inssAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var sestSenatText by remember {
        mutableStateOf(
            existingFreight?.sestSenatAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var irrfText by remember {
        mutableStateOf(
            existingFreight?.irrfAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var advanceReceived by remember { mutableStateOf(existingFreight?.advanceReceived ?: false) }
    var balanceReceived by remember { mutableStateOf(existingFreight?.balanceReceived ?: false) }
    var balanceDueDateMillis by remember { mutableStateOf(existingFreight?.balanceDueDateMillis) }
    var balanceReminderNote by remember { mutableStateOf(existingFreight?.balanceReminderNote ?: "") }
    var dateMillis by remember {
        mutableStateOf(existingFreight?.dateMillis ?: DateHelpers.todayNoonMillis())
    }
    var notes by remember { mutableStateOf(existingFreight?.notes ?: "") }
    var odoText by remember {
        mutableStateOf(existingFreight?.odometerKm?.takeIf { it > 0L }?.toString() ?: "")
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedFreightPreview = parseDecimalInput(freightText) ?: 0.0
    val parsedCommissionPreview = (parseDecimalInput(commissionText) ?: 0.0).coerceIn(0.0, 100.0)
    val computedCommissionValue = parsedFreightPreview * (parsedCommissionPreview / 100.0)
    val parsedAdvancePreview = (parseDecimalInput(advanceText) ?: 0.0).coerceIn(0.0, parsedFreightPreview)
    val computedBalancePreview = (parsedFreightPreview - parsedAdvancePreview).coerceAtLeast(0.0)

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
                text = if (existingFreight == null) "Novo Frete / Destino" else "Editar Frete",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Viagem: $tripRouteLabel",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Text("Sentido do Frete", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FreightDirection.entries.forEach { dir ->
                    val icon = if (dir == FreightDirection.IDA) {
                        Icons.AutoMirrored.Rounded.ArrowForward
                    } else {
                        Icons.AutoMirrored.Rounded.ArrowBack
                    }
                    FilterChip(
                        selected = direction == dir,
                        onClick = { direction = dir },
                        leadingIcon = {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(dir.label) },
                        modifier = Modifier.testTag("freight_direction_${dir.name.lowercase()}")
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectableCatalogField(
                    label = "Origem",
                    value = origin,
                    placeholder = "Curitiba/PR",
                    dialogTitle = "Origem",
                    options = recentOrigins,
                    onValueSelected = { origin = it; errorMsg = null },
                    onRegisterNew = { onAddRoute(it) },
                    testTag = "extra_freight_origin_input",
                    modifier = Modifier.weight(1f)
                )
                SelectableCatalogField(
                    label = "Destino",
                    value = destination,
                    placeholder = "São Paulo/SP",
                    dialogTitle = "Destino",
                    options = recentDestinations,
                    onValueSelected = { destination = it; errorMsg = null },
                    onRegisterNew = { onAddRoute(it) },
                    testTag = "extra_freight_dest_input",
                    modifier = Modifier.weight(1f)
                )
            }

            SelectableCatalogField(
                label = "Cliente / Transportadora (opcional)",
                value = client,
                placeholder = "Selecionar ou cadastrar",
                dialogTitle = "Cliente / Transportadora",
                options = recentClients,
                onValueSelected = { client = it },
                onRegisterNew = { onAddClient(it) },
                testTag = "extra_freight_client_input"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                SelectableCatalogField(
                    label = "Carga (opcional)",
                    value = cargoType,
                    placeholder = "Selecionar ou cadastrar",
                    dialogTitle = "Tipo de Carga",
                    options = recentCargoTypes,
                    onValueSelected = { cargoType = it },
                    onRegisterNew = { onAddCargoType(it) },
                    testTag = "extra_freight_cargo_input",
                    modifier = Modifier.weight(1.25f)
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Peso (t)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.75f)
                )
            }

            DateSelectorField(
                label = "Data do Frete",
                dateMillis = dateMillis,
                onDateSelected = { dateMillis = it }
            )

            Column {
                OutlinedTextField(
                    value = odoText,
                    onValueChange = { odoText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Quilometragem (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("extra_freight_odometer_input")
                )
                LastOdometerHint(lastKm = lastRecordedOdometerKm)
            }

            OutlinedTextField(
                value = freightText,
                onValueChange = { freightText = it; errorMsg = null },
                label = { Text("Valor do Frete (R$)") },
                placeholder = { Text("0,00") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("extra_freight_value_input")
            )

            OutlinedTextField(
                value = commissionText,
                onValueChange = { commissionText = it; errorMsg = null },
                label = { Text("Comissão (%)") },
                placeholder = { Text("Ex: 10") },
                supportingText = if (parsedFreightPreview > 0.0 && parsedCommissionPreview > 0.0) {
                    {
                        Text(
                            "Despesa automática de comissão: ${formatCurrency(computedCommissionValue)}",
                            color = FrotaTheme.extra.warning,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    { Text("Cria automaticamente a despesa de comissão vinculada ao frete.") }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("extra_freight_commission_input")
            )

            val taxFocus = LocalFocusManager.current
            Text("Descontos / Impostos automáticos (opcional)", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = inssText,
                    onValueChange = { inssText = it; errorMsg = null },
                    label = { Text("INSS", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Right) }),
                    modifier = Modifier.weight(1f).testTag("extra_freight_inss_input")
                )
                OutlinedTextField(
                    value = sestSenatText,
                    onValueChange = { sestSenatText = it; errorMsg = null },
                    label = { Text("Sest Senat", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Right) }),
                    modifier = Modifier.weight(1f).testTag("extra_freight_sest_senat_input")
                )
                OutlinedTextField(
                    value = irrfText,
                    onValueChange = { irrfText = it; errorMsg = null },
                    label = { Text("IRF", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier.weight(1f).testTag("extra_freight_irrf_input")
                )
            }
            Text(
                text = "Valores informados entram automaticamente como despesa da viagem.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Adiantamento e Saldo", style = MaterialTheme.typography.labelLarge)
            if (parsedFreightPreview > 0.0) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(50, 70, 80, 90, 100).forEach { pct ->
                        val target = parsedFreightPreview * (pct / 100.0)
                        FilterChip(
                            selected = advanceText.isNotBlank() && kotlin.math.abs(parsedAdvancePreview - target) < 0.05,
                            onClick = {
                                advanceText = "%.2f".format(target).replace(".", ",")
                                errorMsg = null
                            },
                            label = { Text("$pct%") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = advanceText,
                onValueChange = { advanceText = it; errorMsg = null },
                label = { Text("Adiantamento (R$)") },
                placeholder = { Text("0,00") },
                supportingText = if (parsedFreightPreview > 0.0) {
                    { Text("Saldo restante: ${formatCurrency(computedBalancePreview)}") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("extra_freight_advance_input")
            )

            if (parsedAdvancePreview > 0.0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = advanceReceived, onCheckedChange = { advanceReceived = it })
                    Text("Adiantamento já recebido", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (computedBalancePreview > 0.0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = balanceReceived, onCheckedChange = { balanceReceived = it })
                    Text("Saldo já recebido (quitado)", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (!balanceReceived && computedBalancePreview > 0.0) {
                Text("Lembrete do Saldo", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateSelectorField(
                        label = "Lembrete do Saldo",
                        dateMillis = balanceDueDateMillis ?: DateHelpers.todayNoonMillis(),
                        onDateSelected = { balanceDueDateMillis = it },
                        modifier = Modifier.weight(1f)
                    )
                    if (balanceDueDateMillis != null) {
                        IconButton(onClick = { balanceDueDateMillis = null }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Limpar data do lembrete")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Hoje", 3 to "+3 dias", 7 to "+7 dias", 15 to "+15 dias").forEach { (days, label) ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val cal = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, 12)
                                    set(Calendar.MINUTE, 0)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                    add(Calendar.DAY_OF_MONTH, days)
                                }
                                balanceDueDateMillis = cal.timeInMillis
                            },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = balanceReminderNote,
                    onValueChange = { balanceReminderNote = it },
                    label = { Text("Nota do lembrete (opcional)") },
                    placeholder = { Text("Ex: Pagar após entrega") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Observações (opcional)") },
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
                        val freightVal = parseDecimalInput(freightText)
                        val commissionPct = if (commissionText.isBlank()) 0.0 else parseDecimalInput(commissionText)
                        val advVal = if (advanceText.isBlank()) 0.0 else parseDecimalInput(advanceText)
                        when {
                            origin.isBlank() || destination.isBlank() -> errorMsg = "Informe origem e destino."
                            freightVal == null || freightVal <= 0.0 -> errorMsg = "Informe o valor do frete."
                            commissionPct == null || commissionPct < 0.0 || commissionPct > 100.0 ->
                                errorMsg = "Informe uma comissão entre 0% e 100%."
                            advVal == null || advVal < 0.0 -> errorMsg = "Informe um adiantamento válido."
                            advVal > freightVal -> errorMsg = "O adiantamento não pode ser maior que o valor do frete."
                            else -> {
                                val entity = (existingFreight ?: TripFreightEntity(
                                    tripId = tripId,
                                    origin = "",
                                    destination = "",
                                    freightValue = 0.0
                                )).copy(
                                    tripId = tripId,
                                    origin = origin.trim(),
                                    destination = destination.trim(),
                                    direction = direction,
                                    clientName = client.trim(),
                                    cargoType = cargoType.trim(),
                                    cargoWeightTons = parseDecimalInput(weightText) ?: 0.0,
                                    freightValue = freightVal,
                                    advanceAmount = advVal,
                                    advanceReceived = if (advVal > 0.0) advanceReceived else false,
                                    balanceReceived = balanceReceived,
                                    balanceDueDateMillis = balanceDueDateMillis,
                                    balanceReminderNote = balanceReminderNote.trim(),
                                    notes = notes.trim(),
                                    commissionPercent = commissionPct,
                                    odometerKm = parseLongInput(odoText)?.takeIf { it > 0L },
                                    dateMillis = dateMillis,
                                    inssAmount = (parseDecimalInput(inssText) ?: 0.0).coerceAtLeast(0.0),
                                    sestSenatAmount = (parseDecimalInput(sestSenatText) ?: 0.0).coerceAtLeast(0.0),
                                    irrfAmount = (parseDecimalInput(irrfText) ?: 0.0).coerceAtLeast(0.0)
                                )
                                onSave(entity)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_extra_freight_button")
                ) {
                    Text("Salvar Frete")
                }
            }
        }
    }
}
