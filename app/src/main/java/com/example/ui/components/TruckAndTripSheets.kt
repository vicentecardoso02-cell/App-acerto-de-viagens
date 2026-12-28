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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.data.local.CredentialHasher
import com.example.data.local.FreightDirection
import com.example.data.local.TripEntity
import com.example.data.local.TripStatus
import com.example.data.local.TruckEntity
import com.example.data.local.TruckStatus
import com.example.data.model.DateHelpers
import com.example.data.model.OdometerCheckpoint
import com.example.data.model.OdometerValidator
import com.example.data.model.TripFinancialSummary
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.IconButton
import java.util.Calendar
import java.security.SecureRandom
import com.example.ui.theme.FrotaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TruckFormSheet(
    existingTruck: TruckEntity? = null,
    lastRecordedOdometerKm: Long? = null,
    showDriverCredentials: Boolean = false,
    brandOptions: List<String> = emptyList(),
    onAddBrand: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (TruckEntity, Boolean) -> Unit,
    onSaveWithDriverPassword: ((TruckEntity, Boolean, String?) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingTruck?.name ?: "") }
    var plate by remember { mutableStateOf(existingTruck?.plate ?: "") }
    var brand by remember { mutableStateOf(existingTruck?.brand ?: "") }
    var yearText by remember { mutableStateOf(existingTruck?.year?.toString() ?: "2024") }
    var driverName by remember { mutableStateOf(existingTruck?.driverName ?: "") }
    var driverLogin by remember { mutableStateOf(existingTruck?.driverLogin ?: "") }
    var driverPassword by remember { mutableStateOf("") }
    var driverPasswordVisible by remember { mutableStateOf(false) }
    var commissionText by remember {
        mutableStateOf(
            existingTruck?.defaultCommissionPercent?.takeIf { it > 0.0 }?.let { formatPercentLabel(it) } ?: ""
        )
    }
    var createdAtMillis by remember {
        mutableLongStateOf(existingTruck?.createdAtMillis ?: System.currentTimeMillis())
    }
    var odoText by remember {
        val initKm = existingTruck?.let { it.initialOdometerKm.takeIf { km -> km > 0L } ?: it.currentOdometerKm }
        mutableStateOf(initKm?.takeIf { it > 0L }?.toString() ?: "")
    }
    var kmLText by remember {
        mutableStateOf(
            existingTruck?.targetKmPerLiter?.toString()?.replace(".", ",") ?: "2,5"
        )
    }
    var status by remember { mutableStateOf(existingTruck?.status ?: TruckStatus.DISPONIVEL) }
    var notes by remember { mutableStateOf(existingTruck?.notes ?: "") }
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
                text = if (existingTruck == null) "Cadastrar Caminhão" else "Editar Caminhão",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            val truckFocus = LocalFocusManager.current
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Nome / Modelo (ex: FH 540)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_name_input")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = plate,
                    onValueChange = { plate = it.uppercase().take(8); errorMsg = null },
                    label = { Text("Placa") },
                    placeholder = { Text("ABC-1D23") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Right) }),
                    modifier = Modifier.weight(1f).testTag("truck_plate_input")
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Ano") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier.weight(0.8f)
                )
            }

            SelectableCatalogField(
                label = "Marca",
                value = brand,
                placeholder = "Selecionar ou cadastrar marca",
                dialogTitle = "Marca do Caminhão",
                options = brandOptions,
                onValueSelected = { brand = it },
                onRegisterNew = { newBrand ->
                    onAddBrand(newBrand)
                    brand = newBrand
                },
                testTag = "truck_brand_input"
            )

            OutlinedTextField(
                value = driverName,
                onValueChange = { driverName = it },
                label = { Text("Nome do motorista / gestor") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_driver_name_input")
            )

            OutlinedTextField(
                value = commissionText,
                onValueChange = { commissionText = it; errorMsg = null },
                label = { Text("Comissão padrão (%)") },
                placeholder = { Text("Ex: 10") },
                supportingText = { Text("Pré-preenchida nos fretes desta placa.") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_commission_input")
            )

            DateSelectorField(
                label = "Data do Cadastro",
                dateMillis = createdAtMillis,
                onDateSelected = { createdAtMillis = it }
            )

            TimeSelectorField(
                label = "Hora do Cadastro",
                timeMillis = createdAtMillis,
                onTimeSelected = { createdAtMillis = it }
            )

            OutlinedTextField(
                value = odoText,
                onValueChange = { odoText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                label = { Text("Quilometragem inicial (km)") },
                placeholder = { Text("Ex: 120000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_odometer_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Observações (opcional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (showDriverCredentials) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Acesso do Motorista (Nuvem)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Crie o login e a senha deste veículo para compartilhar com o motorista. Os dois aparelhos sincronizam pela nuvem.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = driverLogin,
                            onValueChange = { driverLogin = it.trim().take(40); errorMsg = null },
                            label = { Text("Login do motorista") },
                            placeholder = { Text("Ex: joao_${plate.lowercase().take(4).ifBlank { "abc" }}") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("truck_driver_login_input")
                        )
                        OutlinedTextField(
                            value = driverPassword,
                            onValueChange = { driverPassword = it.trim().take(32); errorMsg = null },
                            label = {
                                Text(
                                    if (!existingTruck?.driverPasswordHash.isNullOrBlank())
                                        "Nova senha (deixe vazio para manter)"
                                    else "Senha do motorista"
                                )
                            },
                            singleLine = true,
                            visualTransformation = if (driverPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { driverPasswordVisible = !driverPasswordVisible }) {
                                    Icon(
                                        imageVector = if (driverPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Mostrar ou ocultar senha"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("truck_driver_password_input")
                        )
                        TextButton(
                            onClick = {
                                val plateClean = plate.trim().lowercase().replace("-", "").ifBlank { "veic" }
                                if (driverLogin.isBlank()) {
                                    driverLogin = "mot_$plateClean"
                                }
                                val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
                                val rnd = SecureRandom()
                                driverPassword = (1..6).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
                                driverPasswordVisible = true
                                errorMsg = null
                            },
                            modifier = Modifier.testTag("truck_generate_credentials_button")
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Gerar login e senha", fontWeight = FontWeight.SemiBold)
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
                        val odo = parseLongInput(odoText)
                        val year = yearText.toIntOrNull() ?: 2024
                        val kmL = parseDecimalInput(kmLText) ?: 2.5
                        val commPct = if (commissionText.isBlank()) 0.0 else parseDecimalInput(commissionText)
                        when {
                            name.isBlank() -> errorMsg = "Informe o nome ou modelo do caminhão."
                            plate.isBlank() -> errorMsg = "Informe a placa do caminhão."
                            commPct == null || commPct < 0.0 || commPct > 100.0 ->
                                errorMsg = "Informe uma comissão entre 0% e 100%."
                            odo == null || odo < 0L -> errorMsg = "Informe um odômetro válido em km."
                            showDriverCredentials && driverPassword.isNotBlank() && driverLogin.isBlank() ->
                                errorMsg = "Informe um login para acompanhar a senha do motorista."
                            showDriverCredentials && driverLogin.isNotBlank() && driverPassword.isBlank() && existingTruck?.driverPasswordHash.isNullOrBlank() ->
                                errorMsg = "Informe uma senha (mín. 4 caracteres) para o login do motorista."
                            showDriverCredentials && driverPassword.isNotBlank() && driverPassword.length < 4 ->
                                errorMsg = "A senha do motorista deve ter pelo menos 4 caracteres."
                            else -> {
                                val cleanLogin = driverLogin.trim()
                                val plainPass = driverPassword.trim().takeIf { it.isNotEmpty() }
                                val accessHash = when {
                                    cleanLogin.isNotEmpty() && plainPass != null ->
                                        CredentialHasher.driverAccessHash(cleanLogin, plainPass)
                                    cleanLogin.isNotEmpty() && !existingTruck?.driverPasswordHash.isNullOrBlank() ->
                                        existingTruck!!.driverPasswordHash
                                    else -> ""
                                }
                                val entity = (existingTruck ?: TruckEntity(
                                    name = "", plate = "", brand = "", year = year, currentOdometerKm = 0L
                                )).copy(
                                    name = name.trim(),
                                    plate = plate.trim().uppercase(),
                                    brand = brand.trim().ifBlank { "Frota" },
                                    year = year,
                                    initialOdometerKm = odo,
                                    currentOdometerKm = maxOf(existingTruck?.currentOdometerKm ?: 0L, odo),
                                    targetKmPerLiter = kmL.coerceAtLeast(0.5),
                                    status = status,
                                    notes = notes.trim(),
                                    createdAtMillis = createdAtMillis,
                                    driverName = driverName.trim(),
                                    defaultCommissionPercent = commPct,
                                    driverLogin = cleanLogin,
                                    driverPasswordHash = accessHash,
                                    cloudShareId = accessHash
                                )
                                if (onSaveWithDriverPassword != null) {
                                    onSaveWithDriverPassword(entity, false, plainPass)
                                } else {
                                    onSave(entity, false)
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_truck_button")
                ) {
                    Text("Salvar Caminhão")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OdometerUpdateSheet(
    truck: TruckEntity,
    odometerCheckpoints: List<OdometerCheckpoint> = emptyList(),
    lastRecordedOdometerKm: Long? = null,
    onDismiss: () -> Unit,
    onSave: (Long, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newKmText by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("Leitura de Painel") }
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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Atualizar Odômetro",
                style = MaterialTheme.typography.headlineSmall
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(truck.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                PlateTag(plate = truck.plate)
            }
            Text(
                text = "Leitura atual: ${formatKm(truck.currentOdometerKm)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column {
                OutlinedTextField(
                    value = newKmText,
                    onValueChange = { newKmText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                    label = { Text("Novo odômetro (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("odometer_new_value_input")
                )
                LastOdometerHint(lastKm = lastRecordedOdometerKm ?: truck.currentOdometerKm)
            }

            OutlinedTextField(
                value = source,
                onValueChange = { source = it },
                label = { Text("Origem / Motivo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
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
                        val km = parseLongInput(newKmText)
                        val conflict = if (km != null) {
                            OdometerValidator.validateConflict(
                                truckId = truck.id,
                                dateMillis = DateHelpers.todayNoonMillis(),
                                odometerKm = km,
                                checkpoints = odometerCheckpoints
                            )
                        } else null
                        when {
                            km == null || km < truck.currentOdometerKm ->
                                errorMsg = "Informe uma leitura igual ou maior que ${formatKm(truck.currentOdometerKm)}."
                            conflict != null -> errorMsg = conflict
                            else -> onSave(km, source.trim().ifBlank { "Leitura Manual" })
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_odometer_button")
                ) {
                    Text("Atualizar km")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripFormSheet(
    trucks: List<TruckEntity>,
    defaultTruckId: Int?,
    existingTrip: TripEntity? = null,
    defaultCommissionPercent: Double = 0.0,
    odometerCheckpoints: List<OdometerCheckpoint> = emptyList(),
    lastRecordedOdometerKm: Long? = null,
    recentOrigins: List<String> = emptyList(),
    recentDestinations: List<String> = emptyList(),
    recentClients: List<String> = emptyList(),
    recentCargoTypes: List<String> = emptyList(),
    onAddRoute: (String) -> Unit = {},
    onAddClient: (String) -> Unit = {},
    onAddCargoType: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (TripEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTruckId by remember {
        mutableIntStateOf(
            existingTrip?.truckId ?: defaultTruckId ?: trucks.firstOrNull()?.id ?: 0
        )
    }
    val selectedTruck = trucks.firstOrNull { it.id == selectedTruckId }

    var origin by remember { mutableStateOf(existingTrip?.origin ?: "") }
    var destination by remember { mutableStateOf(existingTrip?.destination ?: "") }
    var client by remember { mutableStateOf(existingTrip?.clientName ?: "") }
    var cargoType by remember { mutableStateOf(existingTrip?.cargoType ?: "") }
    var weightText by remember {
        mutableStateOf(
            existingTrip?.cargoWeightTons?.takeIf { it > 0.0 }?.toString()?.replace(".", ",") ?: ""
        )
    }
    var freightText by remember {
        mutableStateOf(
            existingTrip?.freightValue?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var commissionText by remember {
        val initialPct = existingTrip?.commissionPercent
            ?: selectedTruck?.defaultCommissionPercent?.takeIf { it > 0.0 }
            ?: defaultCommissionPercent
        mutableStateOf(
            if (initialPct > 0.0) formatPercentLabel(initialPct) else ""
        )
    }
    var advanceText by remember {
        mutableStateOf(
            existingTrip?.advanceAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var inssText by remember {
        mutableStateOf(
            existingTrip?.inssAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var sestSenatText by remember {
        mutableStateOf(
            existingTrip?.sestSenatAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var irrfText by remember {
        mutableStateOf(
            existingTrip?.irrfAmount?.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") } ?: ""
        )
    }
    var advanceReceived by remember { mutableStateOf(existingTrip?.advanceReceived ?: false) }
    var balanceDueDateMillis by remember { mutableStateOf(existingTrip?.balanceDueDateMillis) }
    var balanceReminderNote by remember { mutableStateOf(existingTrip?.balanceReminderNote ?: "") }
    var odoStartText by remember {
        mutableStateOf(existingTrip?.odometerStartKm?.takeIf { it > 0L }?.toString() ?: "")
    }
    var odoEndText by remember {
        mutableStateOf(existingTrip?.odometerEndKm?.toString() ?: "")
    }
    var startDateMillis by remember {
        mutableLongStateOf(existingTrip?.startDateMillis ?: DateHelpers.todayNoonMillis())
    }
    var endDateMillis by remember {
        mutableLongStateOf(existingTrip?.endDateMillis ?: DateHelpers.todayNoonMillis())
    }
    var status by remember { mutableStateOf(existingTrip?.status ?: TripStatus.EM_ANDAMENTO) }
    var direction by remember { mutableStateOf(existingTrip?.direction ?: FreightDirection.IDA) }
    var notes by remember { mutableStateOf(existingTrip?.notes ?: "") }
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
                text = if (existingTrip == null) "Registrar Novo Frete" else "Editar Viagem",
                style = MaterialTheme.typography.headlineSmall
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
                        modifier = Modifier.testTag("trip_direction_${dir.name.lowercase()}")
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectableCatalogField(
                    label = "Origem",
                    value = origin,
                    placeholder = "São Paulo/SP",
                    dialogTitle = "Origem",
                    options = recentOrigins,
                    onValueSelected = { origin = it; errorMsg = null },
                    onRegisterNew = { onAddRoute(it) },
                    testTag = "trip_origin_input",
                    modifier = Modifier.weight(1f)
                )
                SelectableCatalogField(
                    label = "Destino",
                    value = destination,
                    placeholder = "Curitiba/PR",
                    dialogTitle = "Destino",
                    options = recentDestinations,
                    onValueSelected = { destination = it; errorMsg = null },
                    onRegisterNew = { onAddRoute(it) },
                    testTag = "trip_dest_input",
                    modifier = Modifier.weight(1f)
                )
            }

            SelectableCatalogField(
                label = "Cliente / Transportadora",
                value = client,
                placeholder = "Selecionar ou cadastrar",
                dialogTitle = "Cliente / Transportadora",
                options = recentClients,
                onValueSelected = { client = it },
                onRegisterNew = { onAddClient(it) },
                testTag = "trip_client_input"
            )

            val taxFocus = LocalFocusManager.current
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                SelectableCatalogField(
                    label = "Tipo de Carga",
                    value = cargoType,
                    placeholder = "Grãos, Paletizada...",
                    dialogTitle = "Tipo de Carga",
                    options = recentCargoTypes,
                    onValueSelected = { cargoType = it },
                    onRegisterNew = { onAddCargoType(it) },
                    testTag = "trip_cargo_input",
                    modifier = Modifier.weight(1.25f)
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Peso (t)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier.weight(0.75f)
                )
            }

            OutlinedTextField(
                value = freightText,
                onValueChange = { freightText = it; errorMsg = null },
                label = { Text("Valor do Frete (R$)") },
                placeholder = { Text("0,00") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth().testTag("trip_freight_input")
            )

            // Adiantamento e Saldo partition inside trip creation/edit form
            val parsedFreightPreview = parseDecimalInput(freightText) ?: 0.0
            val parsedCommissionPreview = (parseDecimalInput(commissionText) ?: 0.0).coerceIn(0.0, 100.0)
            val computedCommissionValue = parsedFreightPreview * (parsedCommissionPreview / 100.0)
            val parsedAdvancePreview = (parseDecimalInput(advanceText) ?: 0.0).coerceIn(0.0, parsedFreightPreview)
            val computedBalancePreview = (parsedFreightPreview - parsedAdvancePreview).coerceAtLeast(0.0)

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
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Down) }),
                modifier = Modifier.fillMaxWidth().testTag("trip_commission_input")
            )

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
                    modifier = Modifier.weight(1f).testTag("trip_inss_input")
                )
                OutlinedTextField(
                    value = sestSenatText,
                    onValueChange = { sestSenatText = it; errorMsg = null },
                    label = { Text("Sest Senat", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Right) }),
                    modifier = Modifier.weight(1f).testTag("trip_sest_senat_input")
                )
                OutlinedTextField(
                    value = irrfText,
                    onValueChange = { irrfText = it; errorMsg = null },
                    label = { Text("IRF", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier.weight(1f).testTag("trip_irrf_input")
                )
            }
            Text(
                text = "Valores informados entram automaticamente como despesa da viagem.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Adiantamento e Saldo (opcional)", style = MaterialTheme.typography.labelLarge)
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
                modifier = Modifier.fillMaxWidth().testTag("trip_advance_input")
            )
            if (parsedAdvancePreview > 0.0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = advanceReceived, onCheckedChange = { advanceReceived = it })
                    Text("Adiantamento já recebido", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (computedBalancePreview > 0.0) {
                Text("Lembrete do Saldo / Canhoto", style = MaterialTheme.typography.labelLarge)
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
                    label = { Text("Nota do lembrete (ex: após canhoto)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text("Status da Viagem", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TripStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = odoStartText,
                        onValueChange = { odoStartText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Km Saída") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LastOdometerHint(lastKm = lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm)
                }
                if (status == TripStatus.CONCLUIDA) {
                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = odoEndText,
                            onValueChange = { odoEndText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Km Chegada") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LastOdometerHint(lastKm = lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm)
                    }
                }
            }

            DateSelectorField(
                label = "Data de Saída",
                dateMillis = startDateMillis,
                onDateSelected = { startDateMillis = it }
            )
            if (status == TripStatus.CONCLUIDA) {
                DateSelectorField(
                    label = "Data de Conclusão",
                    dateMillis = endDateMillis,
                    onDateSelected = { endDateMillis = it }
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Observações (opcional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            val liveTripStartConflict = parseLongInput(odoStartText)?.let { km ->
                OdometerValidator.validateConflict(
                    truckId = selectedTruckId,
                    dateMillis = startDateMillis,
                    odometerKm = km,
                    checkpoints = odometerCheckpoints,
                    excludeKeys = existingTrip?.let { setOf("trip_${it.id}_start", "trip_${it.id}_end") } ?: emptySet()
                )
            }
            val liveTripEndConflict = if (status == TripStatus.CONCLUIDA) {
                parseLongInput(odoEndText)?.let { km ->
                    OdometerValidator.validateConflict(
                        truckId = selectedTruckId,
                        dateMillis = endDateMillis,
                        odometerKm = km,
                        checkpoints = odometerCheckpoints,
                        excludeKeys = existingTrip?.let { setOf("trip_${it.id}_start", "trip_${it.id}_end") } ?: emptySet()
                    )
                }
            } else null
            val displayError = errorMsg ?: liveTripStartConflict ?: liveTripEndConflict
            if (displayError != null) {
                Text(displayError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
                        val freight = parseDecimalInput(freightText)
                        val commissionPct = if (commissionText.isBlank()) 0.0 else parseDecimalInput(commissionText)
                        val advance = if (advanceText.isBlank()) 0.0 else parseDecimalInput(advanceText)
                        val odoStart = parseLongInput(odoStartText) ?: 0L
                        val odoEnd = if (status == TripStatus.CONCLUIDA) parseLongInput(odoEndText) else null
                        val excludeKeys = existingTrip?.let { setOf("trip_${it.id}_start", "trip_${it.id}_end") } ?: emptySet()
                        val startConflict = if (odoStart > 0L) {
                            OdometerValidator.validateConflict(
                                truckId = selectedTruckId,
                                dateMillis = startDateMillis,
                                odometerKm = odoStart,
                                checkpoints = odometerCheckpoints,
                                excludeKeys = excludeKeys
                            )
                        } else null
                        val endConflict = if (status == TripStatus.CONCLUIDA && odoEnd != null && odoEnd > 0L) {
                            OdometerValidator.validateConflict(
                                truckId = selectedTruckId,
                                dateMillis = endDateMillis,
                                odometerKm = odoEnd,
                                checkpoints = odometerCheckpoints,
                                excludeKeys = excludeKeys
                            )
                        } else null
                        when {
                            selectedTruckId == 0 -> errorMsg = "Cadastre ou selecione um caminhão."
                            origin.isBlank() || destination.isBlank() -> errorMsg = "Informe origem e destino."
                            freight == null || freight <= 0.0 -> errorMsg = "Informe o valor do frete."
                            commissionPct == null || commissionPct < 0.0 || commissionPct > 100.0 ->
                                errorMsg = "Informe uma comissão entre 0% e 100%."
                            advance == null || advance < 0.0 -> errorMsg = "Informe um adiantamento válido."
                            advance > freight -> errorMsg = "Adiantamento não pode ser maior que o valor do frete."
                            status == TripStatus.CONCLUIDA && (odoEnd == null || odoEnd < odoStart) ->
                                errorMsg = "Km de chegada deve ser igual ou maior que o km de saída."
                            status == TripStatus.CONCLUIDA && OdometerValidator.dayKey(endDateMillis) < OdometerValidator.dayKey(startDateMillis) ->
                                errorMsg = "A data de conclusão não pode ser anterior à data de saída."
                            startConflict != null -> errorMsg = startConflict
                            endConflict != null -> errorMsg = endConflict
                            else -> {
                                val entity = (existingTrip ?: TripEntity(
                                    truckId = selectedTruckId,
                                    origin = "", destination = "", clientName = "", cargoType = "",
                                    freightValue = 0.0, odometerStartKm = 0L, startDateMillis = startDateMillis
                                )).copy(
                                    truckId = selectedTruckId,
                                    origin = origin.trim(),
                                    destination = destination.trim(),
                                    clientName = client.trim().ifBlank { "Cliente Direto" },
                                    cargoType = cargoType.trim().ifBlank { "Carga Geral" },
                                    cargoWeightTons = parseDecimalInput(weightText) ?: 0.0,
                                    freightValue = freight,
                                    odometerStartKm = odoStart,
                                    odometerEndKm = odoEnd,
                                    startDateMillis = startDateMillis,
                                    endDateMillis = if (status == TripStatus.CONCLUIDA) endDateMillis else null,
                                    status = status,
                                    direction = direction,
                                    notes = notes.trim(),
                                    advanceAmount = advance,
                                    advanceReceived = if (advance > 0.0) advanceReceived else false,
                                    balanceDueDateMillis = balanceDueDateMillis,
                                    balanceReminderNote = balanceReminderNote.trim(),
                                    commissionPercent = commissionPct,
                                    inssAmount = (parseDecimalInput(inssText) ?: 0.0).coerceAtLeast(0.0),
                                    sestSenatAmount = (parseDecimalInput(sestSenatText) ?: 0.0).coerceAtLeast(0.0),
                                    irrfAmount = (parseDecimalInput(irrfText) ?: 0.0).coerceAtLeast(0.0)
                                )
                                onSave(entity)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_trip_button")
                ) {
                    Text("Salvar Frete")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteTripSheet(
    summary: TripFinancialSummary,
    odometerCheckpoints: List<OdometerCheckpoint> = emptyList(),
    lastRecordedOdometerKm: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long) -> Unit
) {
    val trip = summary.trip
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var endKmText by remember { mutableStateOf("") }
    var endDateMillis by remember { mutableLongStateOf(DateHelpers.todayNoonMillis()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedKm = parseLongInput(endKmText)
    val previewDist = if (parsedKm != null && parsedKm >= trip.odometerStartKm) {
        parsedKm - trip.odometerStartKm
    } else null
    val liveEndConflict = if (parsedKm != null && parsedKm >= trip.odometerStartKm) {
        OdometerValidator.validateConflict(
            truckId = trip.truckId,
            dateMillis = endDateMillis,
            odometerKm = parsedKm,
            checkpoints = odometerCheckpoints,
            excludeKeys = setOf("trip_${trip.id}_end")
        )
    } else null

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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Fechamento de Viagem", style = MaterialTheme.typography.headlineSmall)
            Text(
                "${trip.origin} → ${trip.destination} • ${summary.totalFreightsCount} frete(s)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Prominent closing mileage question right at the top
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Qual a quilometragem de fechamento?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Km de saída: ${formatKm(trip.odometerStartKm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = endKmText,
                        onValueChange = {
                            endKmText = it.filter { ch -> ch.isDigit() || ch == '.' }
                            errorMsg = null
                        },
                        label = { Text("Quilometragem de Fechamento (km)") },
                        placeholder = { Text("Ex: ${formatKm(trip.odometerStartKm + 500L).removeSuffix(" km")}") },
                        singleLine = true,
                        isError = errorMsg != null || liveEndConflict != null,
                        supportingText = when {
                            errorMsg != null -> {
                                { Text(errorMsg!!, color = MaterialTheme.colorScheme.error) }
                            }
                            liveEndConflict != null -> {
                                { Text(liveEndConflict, color = MaterialTheme.colorScheme.error) }
                            }
                            previewDist != null && previewDist > 0L -> {
                                {
                                    Text(
                                        "Km rodados: ${formatKm(previewDist)} • ${formatCurrency(summary.totalFreightValue / previewDist)}/km • Lucro/km: ${formatCurrency(summary.netProfit / previewDist)}",
                                        color = FrotaTheme.extra.profit,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            previewDist == 0L -> {
                                { Text("Distância percorrida: 0 km") }
                            }
                            parsedKm != null && parsedKm < trip.odometerStartKm -> {
                                {
                                    Text(
                                        "Deve ser maior ou igual a ${formatKm(trip.odometerStartKm)}",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            else -> null
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("complete_trip_km_input")
                    )
                    LastOdometerHint(lastKm = lastRecordedOdometerKm ?: trip.odometerStartKm)
                }
            }

            DateSelectorField(
                label = "Data do Fechamento",
                dateMillis = endDateMillis,
                onDateSelected = { endDateMillis = it }
            )

            // Closing Financial Summary Card
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "RESUMO DOS FRETES (${summary.idaFreightsCount} IDA • ${summary.voltaFreightsCount} VOLTA)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    // Primary freight row
                    ClosingFreightLine(
                        direction = trip.direction,
                        route = "${trip.origin} → ${trip.destination}",
                        value = trip.freightValue
                    )
                    // Extra freights rows
                    summary.extraFreights.forEach { ef ->
                        ClosingFreightLine(
                            direction = ef.direction,
                            route = "${ef.origin} → ${ef.destination}",
                            value = ef.freightValue
                        )
                    }

                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle)

                    ClosingTotalLine("Total de Fretes", formatCurrency(summary.totalFreightValue), FrotaTheme.extra.profit)
                    ClosingTotalLine("Manutenção", "-${formatCurrency(summary.effectiveMaintenanceTotal)}", FrotaTheme.extra.warning)
                    ClosingTotalLine("Despesas Operacionais", "-${formatCurrency(summary.operationalExpensesTotal)}", FrotaTheme.extra.loss)
                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Lucro Líquido Final", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            formatCurrency(summary.netProfit),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (summary.netProfit >= 0.0) FrotaTheme.extra.profit else FrotaTheme.extra.loss
                        )
                    }
                    Text(
                        "Adiantamentos: ${formatCurrency(summary.totalAdvanceAmount)} • Saldos: ${formatCurrency(summary.totalBalanceAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (summary.hasPendingPayments) {
                Surface(
                    color = FrotaTheme.extra.warningContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = FrotaTheme.extra.warning,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                "Pagamentos em aberto",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = FrotaTheme.extra.warning
                            )
                            val pendingDetails = buildList {
                                if (summary.totalPendingAdvanceAmount > 0.01) {
                                    add("Adiant.: ${formatCurrency(summary.totalPendingAdvanceAmount)}")
                                }
                                if (summary.totalPendingBalanceAmount > 0.01) {
                                    add("Saldo: ${formatCurrency(summary.totalPendingBalanceAmount)}")
                                }
                            }.joinToString(" • ")
                            Text(
                                "$pendingDetails. Eles seguirão nos lembretes após o fechamento.",
                                style = MaterialTheme.typography.bodySmall,
                                color = FrotaTheme.extra.warning
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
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
                        val endKm = parseLongInput(endKmText)
                        val dateConflict = if (OdometerValidator.dayKey(endDateMillis) < OdometerValidator.dayKey(trip.startDateMillis)) {
                            "A data de fechamento (${formatDate(endDateMillis)}) não pode ser anterior à saída (${formatDate(trip.startDateMillis)})."
                        } else null
                        val kmDateConflict = if (endKm != null && endKm >= trip.odometerStartKm) {
                            OdometerValidator.validateConflict(
                                truckId = trip.truckId,
                                dateMillis = endDateMillis,
                                odometerKm = endKm,
                                checkpoints = odometerCheckpoints,
                                excludeKeys = setOf("trip_${trip.id}_end")
                            )
                        } else null
                        when {
                            endKmText.isBlank() -> {
                                errorMsg = "Informe a quilometragem para fechar a viagem."
                            }
                            endKm == null || endKm < trip.odometerStartKm -> {
                                errorMsg = "A quilometragem deve ser igual ou maior que ${formatKm(trip.odometerStartKm)}."
                            }
                            dateConflict != null -> {
                                errorMsg = dateConflict
                            }
                            kmDateConflict != null -> {
                                errorMsg = kmDateConflict
                            }
                            else -> onConfirm(endKm, endDateMillis)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FrotaTheme.extra.profit),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("confirm_complete_trip_button")
                ) {
                    Text("Fechar Viagem")
                }
            }
        }
    }
}

@Composable
private fun ClosingFreightLine(
    direction: FreightDirection,
    route: String,
    value: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            FreightDirectionBadge(direction = direction)
            Text(
                route,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            formatCurrency(value),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ClosingTotalLine(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
    }
}
