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
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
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
                text = if (existingTruck == null) {
                    tr("Cadastrar Caminhão", "Register Truck", "Registrar Camión")
                } else {
                    tr("Editar Caminhão", "Edit Truck", "Editar Camión")
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            val truckFocus = LocalFocusManager.current
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text(tr("Nome / Modelo (ex: FH 540)", "Name / Model (e.g. FH 540)", "Nombre / Modelo (ej: FH 540)")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Next) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_name_input")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = plate,
                    onValueChange = { plate = it.uppercase().take(8); errorMsg = null },
                    label = { Text(tr("Placa", "Plate", "Matrícula")) },
                    placeholder = { Text("ABC-1D23") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.weight(1f).testTag("truck_plate_input")
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text(tr("Ano", "Year", "Año")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.weight(0.8f)
                )
            }

            SelectableCatalogField(
                label = tr("Marca", "Brand", "Marca"),
                value = brand,
                placeholder = tr("Selecionar ou cadastrar marca", "Select or add brand", "Seleccionar o registrar marca"),
                dialogTitle = tr("Marca do Caminhão", "Truck Brand", "Marca del Camión"),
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
                label = { Text(tr("Nome do motorista / gestor", "Driver / manager name", "Nombre del conductor / gestor")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Next) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_driver_name_input")
            )

            OutlinedTextField(
                value = commissionText,
                onValueChange = { commissionText = it; errorMsg = null },
                label = { Text(tr("Comissão padrão (%)", "Default commission (%)", "Comisión predeterminada (%)")) },
                placeholder = { Text(tr("Ex: 10", "e.g. 10", "Ej: 10")) },
                supportingText = { Text(tr("Pré-preenchida nos fretes desta placa.", "Pre-filled on freights for this plate.", "Prellenada en los fletes de esta matrícula.")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Next) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_commission_input")
            )

            DateSelectorField(
                label = tr("Data do Cadastro", "Registration Date", "Fecha de Registro"),
                dateMillis = createdAtMillis,
                onDateSelected = { createdAtMillis = it }
            )

            TimeSelectorField(
                label = tr("Hora do Cadastro", "Registration Time", "Hora de Registro"),
                timeMillis = createdAtMillis,
                onTimeSelected = { createdAtMillis = it }
            )

            OutlinedTextField(
                value = odoText,
                onValueChange = { odoText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                label = { Text(tr("Quilometragem inicial (km)", "Initial mileage (km)", "Kilometraje inicial (km)")) },
                placeholder = { Text(tr("Ex: 120000", "e.g. 120000", "Ej: 120000")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Next) }),
                modifier = Modifier.fillMaxWidth().testTag("truck_odometer_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(tr("Observações (opcional)", "Notes (optional)", "Notas (opcional)")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = if (showDriverCredentials) ImeAction.Next else ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onNext = { truckFocus.moveFocus(FocusDirection.Next) },
                    onDone = { truckFocus.clearFocus() }
                ),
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
                                text = tr("Acesso do Motorista (Nuvem)", "Driver Access (Cloud)", "Acceso del Conductor (Nube)"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = tr(
                                "Crie o login e a senha deste veículo para compartilhar com o motorista. Os dois aparelhos sincronizam pela nuvem.",
                                "Create the login and password for this vehicle to share with the driver. Both devices sync via cloud.",
                                "Crea el usuario y contraseña de este vehículo para compartir con el conductor. Ambos se sincronizan en la nube."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = driverLogin,
                            onValueChange = { driverLogin = it.trim().take(40); errorMsg = null },
                            label = { Text(tr("Login do motorista", "Driver login", "Usuario del conductor")) },
                            placeholder = { Text("Ex: joao_${plate.lowercase().take(4).ifBlank { "abc" }}") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { truckFocus.moveFocus(FocusDirection.Next) }),
                            modifier = Modifier.fillMaxWidth().testTag("truck_driver_login_input")
                        )
                        OutlinedTextField(
                            value = driverPassword,
                            onValueChange = { driverPassword = it.trim().take(32); errorMsg = null },
                            label = {
                                Text(
                                    if (!existingTruck?.driverPasswordHash.isNullOrBlank()) {
                                        tr("Nova senha (deixe vazio para manter)", "New password (leave blank to keep)", "Nueva contraseña (vacío para mantener)")
                                    } else {
                                        tr("Senha do motorista", "Driver password", "Contraseña del conductor")
                                    }
                                )
                            },
                            singleLine = true,
                            visualTransformation = if (driverPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { truckFocus.clearFocus() }),
                            trailingIcon = {
                                IconButton(onClick = { driverPasswordVisible = !driverPasswordVisible }) {
                                    Icon(
                                        imageVector = if (driverPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = tr("Mostrar ou ocultar senha", "Show or hide password", "Mostrar u ocultar contraseña")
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
                            Text(tr("Gerar login e senha", "Generate login & password", "Generar usuario y contraseña"), fontWeight = FontWeight.SemiBold)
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

            val errTruckName = tr("Informe o nome ou modelo do caminhão.", "Enter the truck name or model.", "Ingresa el nombre o modelo del camión.")
            val errTruckPlate = tr("Informe a placa do caminhão.", "Enter the truck plate.", "Ingresa la matrícula del camión.")
            val errTruckComm = tr("Informe uma comissão entre 0% e 100%.", "Enter a commission between 0% and 100%.", "Ingresa una comisión entre 0% y 100%.")
            val errTruckOdo = tr("Informe um odômetro válido em km.", "Enter a valid odometer in km.", "Ingresa un odómetro válido en km.")
            val errDrvLogin = tr("Informe um login para acompanhar a senha do motorista.", "Enter a login for the driver password.", "Ingresa un usuario para la contraseña del conductor.")
            val errDrvPassReq = tr("Informe uma senha (mín. 4 caracteres) para o login do motorista.", "Enter a password (min. 4 chars) for the driver login.", "Ingresa una contraseña (mín. 4 caracteres) para el conductor.")
            val errDrvPassLen = tr("A senha do motorista deve ter pelo menos 4 caracteres.", "Driver password must be at least 4 characters.", "La contraseña debe tener al menos 4 caracteres.")
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(tr("Cancelar", "Cancel", "Cancelar"))
                }
                Button(
                    onClick = {
                        val odo = parseLongInput(odoText)
                        val year = yearText.toIntOrNull() ?: 2024
                        val kmL = parseDecimalInput(kmLText) ?: 2.5
                        val commPct = if (commissionText.isBlank()) 0.0 else parseDecimalInput(commissionText)
                        when {
                            name.isBlank() -> errorMsg = errTruckName
                            plate.isBlank() -> errorMsg = errTruckPlate
                            commPct == null || commPct < 0.0 || commPct > 100.0 ->
                                errorMsg = errTruckComm
                            odo == null || odo < 0L -> errorMsg = errTruckOdo
                            showDriverCredentials && driverPassword.isNotBlank() && driverLogin.isBlank() ->
                                errorMsg = errDrvLogin
                            showDriverCredentials && driverLogin.isNotBlank() && driverPassword.isBlank() && existingTruck?.driverPasswordHash.isNullOrBlank() ->
                                errorMsg = errDrvPassReq
                            showDriverCredentials && driverPassword.isNotBlank() && driverPassword.length < 4 ->
                                errorMsg = errDrvPassLen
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
                    Text(tr("Salvar Caminhão", "Save Truck", "Guardar Camión"))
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
            val odoFocus = LocalFocusManager.current
            Text(
                text = tr("Atualizar Odômetro", "Update Odometer", "Actualizar Odómetro"),
                style = MaterialTheme.typography.headlineSmall
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(truck.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                PlateTag(plate = truck.plate)
            }
            Text(
                text = "${tr("Leitura atual", "Current reading", "Lectura actual")}: ${formatKm(truck.currentOdometerKm)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column {
                OutlinedTextField(
                    value = newKmText,
                    onValueChange = { newKmText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                    label = { Text(tr("Novo odômetro (km)", "New odometer (km)", "Nuevo odómetro (km)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { odoFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.fillMaxWidth().testTag("odometer_new_value_input")
                )
                LastOdometerHint(lastKm = lastRecordedOdometerKm ?: truck.currentOdometerKm)
            }

            OutlinedTextField(
                value = source,
                onValueChange = { source = it },
                label = { Text(tr("Origem / Motivo", "Source / Reason", "Origen / Motivo")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { odoFocus.clearFocus() }),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            val errMinOdo = tr(
                "Informe uma leitura igual ou maior que ${formatKm(truck.currentOdometerKm)}.",
                "Enter a reading equal to or greater than ${formatKm(truck.currentOdometerKm)}.",
                "Ingresa una lectura igual o mayor a ${formatKm(truck.currentOdometerKm)}."
            )
            val defaultManualSrc = tr("Leitura Manual", "Manual Reading", "Lectura Manual")
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(tr("Cancelar", "Cancel", "Cancelar"))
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
                                errorMsg = errMinOdo
                            conflict != null -> errorMsg = conflict
                            else -> onSave(km, source.trim().ifBlank { defaultManualSrc })
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_odometer_button")
                ) {
                    Text(tr("Atualizar km", "Update km", "Actualizar km"))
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
            val lang = LocalAppLanguage.current
            Text(
                text = if (existingTrip == null) {
                    tr("Registrar Novo Frete", "Register New Freight", "Registrar Nuevo Flete")
                } else {
                    tr("Editar Viagem", "Edit Trip", "Editar Viaje")
                },
                style = MaterialTheme.typography.headlineSmall
            )

            Text(tr("Sentido do Frete", "Freight Direction", "Sentido del Flete"), style = MaterialTheme.typography.labelLarge)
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
                        label = { Text(AppLocale.freightDirectionLabel(dir, lang)) },
                        modifier = Modifier.testTag("trip_direction_${dir.name.lowercase()}")
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectableCatalogField(
                    label = tr("Origem", "Origin", "Origen"),
                    value = origin,
                    placeholder = "São Paulo/SP",
                    dialogTitle = tr("Origem", "Origin", "Origen"),
                    options = recentOrigins,
                    onValueSelected = { origin = it; errorMsg = null },
                    onRegisterNew = { onAddRoute(it) },
                    testTag = "trip_origin_input",
                    modifier = Modifier.weight(1f)
                )
                SelectableCatalogField(
                    label = tr("Destino", "Destination", "Destino"),
                    value = destination,
                    placeholder = "Curitiba/PR",
                    dialogTitle = tr("Destino", "Destination", "Destino"),
                    options = recentDestinations,
                    onValueSelected = { destination = it; errorMsg = null },
                    onRegisterNew = { onAddRoute(it) },
                    testTag = "trip_dest_input",
                    modifier = Modifier.weight(1f)
                )
            }

            SelectableCatalogField(
                label = tr("Cliente / Transportadora", "Client / Carrier", "Cliente / Transportista"),
                value = client,
                placeholder = tr("Selecionar ou cadastrar", "Select or add", "Seleccionar o registrar"),
                dialogTitle = tr("Cliente / Transportadora", "Client / Carrier", "Cliente / Transportista"),
                options = recentClients,
                onValueSelected = { client = it },
                onRegisterNew = { onAddClient(it) },
                testTag = "trip_client_input"
            )

            val taxFocus = LocalFocusManager.current
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                SelectableCatalogField(
                    label = tr("Tipo de Carga", "Cargo Type", "Tipo de Carga"),
                    value = cargoType,
                    placeholder = tr("Grãos, Paletizada...", "Grain, Palletized...", "Granos, Paletizada..."),
                    dialogTitle = tr("Tipo de Carga", "Cargo Type", "Tipo de Carga"),
                    options = recentCargoTypes,
                    onValueSelected = { cargoType = it },
                    onRegisterNew = { onAddCargoType(it) },
                    testTag = "trip_cargo_input",
                    modifier = Modifier.weight(1.25f)
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text(tr("Peso (t)", "Weight (t)", "Peso (t)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.weight(0.75f)
                )
            }

            OutlinedTextField(
                value = freightText,
                onValueChange = { freightText = it; errorMsg = null },
                label = { Text(tr("Valor do Frete (R$)", "Freight Value (R$)", "Valor del Flete (R$)")) },
                placeholder = { Text("0,00") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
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
                label = { Text(tr("Comissão (%)", "Commission (%)", "Comisión (%)")) },
                placeholder = { Text(tr("Ex: 10", "e.g. 10", "Ej: 10")) },
                supportingText = if (parsedFreightPreview > 0.0 && parsedCommissionPreview > 0.0) {
                    {
                        Text(
                            "${tr("Despesa automática de comissão", "Auto commission expense", "Gasto automático de comisión")}: ${formatCurrency(computedCommissionValue)}",
                            color = FrotaTheme.extra.warning,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    { Text(tr("Cria automaticamente a despesa de comissão vinculada ao frete.", "Automatically creates the commission expense linked to this freight.", "Crea automáticamente el gasto de comisión vinculado al flete.")) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                modifier = Modifier.fillMaxWidth().testTag("trip_commission_input")
            )

            Text(tr("Descontos / Impostos automáticos (opcional)", "Automatic discounts / taxes (optional)", "Descuentos / Impuestos automáticos (opcional)"), style = MaterialTheme.typography.labelLarge)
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
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.weight(1f).testTag("trip_inss_input")
                )
                OutlinedTextField(
                    value = sestSenatText,
                    onValueChange = { sestSenatText = it; errorMsg = null },
                    label = { Text("Sest Senat", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.weight(1f).testTag("trip_sest_senat_input")
                )
                OutlinedTextField(
                    value = irrfText,
                    onValueChange = { irrfText = it; errorMsg = null },
                    label = { Text("IRF", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.weight(1f).testTag("trip_irrf_input")
                )
            }
            Text(
                text = tr("Valores informados entram automaticamente como despesa da viagem.", "Entered values are automatically added as trip expenses.", "Los valores ingresados se agregan automáticamente como gasto del viaje."),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(tr("Adiantamento e Saldo (opcional)", "Advance & Balance (optional)", "Anticipo y Saldo (opcional)"), style = MaterialTheme.typography.labelLarge)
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
                label = { Text(tr("Adiantamento (R$)", "Advance (R$)", "Anticipo (R$)")) },
                placeholder = { Text("0,00") },
                supportingText = if (parsedFreightPreview > 0.0) {
                    { Text("${tr("Saldo restante", "Remaining balance", "Saldo restante")}: ${formatCurrency(computedBalancePreview)}") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                modifier = Modifier.fillMaxWidth().testTag("trip_advance_input")
            )
            if (parsedAdvancePreview > 0.0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = advanceReceived, onCheckedChange = { advanceReceived = it })
                    Text(tr("Adiantamento já recebido", "Advance already received", "Anticipo ya recibido"), style = MaterialTheme.typography.bodySmall)
                }
            }
            if (computedBalancePreview > 0.0) {
                Text(tr("Lembrete do Saldo / Canhoto", "Balance / Receipt Reminder", "Recordatorio de Saldo / Comprobante"), style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateSelectorField(
                        label = tr("Lembrete do Saldo", "Balance Reminder", "Recordatorio de Saldo"),
                        dateMillis = balanceDueDateMillis ?: DateHelpers.todayNoonMillis(),
                        onDateSelected = { balanceDueDateMillis = it },
                        modifier = Modifier.weight(1f)
                    )
                    if (balanceDueDateMillis != null) {
                        IconButton(onClick = { balanceDueDateMillis = null }) {
                            Icon(Icons.Rounded.Clear, contentDescription = tr("Limpar data do lembrete", "Clear reminder date", "Limpiar fecha del recordatorio"))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        0 to tr("Hoje", "Today", "Hoy"),
                        3 to tr("+3 dias", "+3 days", "+3 días"),
                        7 to tr("+7 dias", "+7 days", "+7 días"),
                        15 to tr("+15 dias", "+15 days", "+15 días")
                    ).forEach { (days, label) ->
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
                    label = { Text(tr("Nota do lembrete (ex: após canhoto)", "Reminder note (e.g. after POD)", "Nota del recordatorio (ej: tras comprobante)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(tr("Status da Viagem", "Trip Status", "Estado del Viaje"), style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TripStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(AppLocale.tripStatusLabel(st, lang)) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = odoStartText,
                        onValueChange = { odoStartText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(tr("Km Saída", "Start Km", "Km Salida")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LastOdometerHint(lastKm = lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm)
                }
                if (status == TripStatus.CONCLUIDA) {
                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = odoEndText,
                            onValueChange = { odoEndText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(tr("Km Chegada", "End Km", "Km Llegada")) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { taxFocus.moveFocus(FocusDirection.Next) }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LastOdometerHint(lastKm = lastRecordedOdometerKm ?: selectedTruck?.currentOdometerKm)
                    }
                }
            }

            DateSelectorField(
                label = tr("Data de Saída", "Start Date", "Fecha de Salida"),
                dateMillis = startDateMillis,
                onDateSelected = { startDateMillis = it }
            )
            if (status == TripStatus.CONCLUIDA) {
                DateSelectorField(
                    label = tr("Data de Conclusão", "Completion Date", "Fecha de Finalización"),
                    dateMillis = endDateMillis,
                    onDateSelected = { endDateMillis = it }
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(tr("Observações (opcional)", "Notes (optional)", "Notas (opcional)")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { taxFocus.clearFocus() }),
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

            val errSelectTruck = tr("Cadastre ou selecione um caminhão.", "Register or select a truck.", "Registra o selecciona un camión.")
            val errOriginDest = tr("Informe origem e destino.", "Enter origin and destination.", "Ingresa origen y destino.")
            val errFreightVal = tr("Informe o valor do frete.", "Enter the freight value.", "Ingresa el valor del flete.")
            val errCommVal = tr("Informe uma comissão entre 0% e 100%.", "Enter a commission between 0% and 100%.", "Ingresa una comisión entre 0% y 100%.")
            val errAdvVal = tr("Informe um adiantamento válido.", "Enter a valid advance amount.", "Ingresa un anticipo válido.")
            val errAdvGtFreight = tr("Adiantamento não pode ser maior que o valor do frete.", "Advance cannot exceed freight value.", "El anticipo no puede superar el valor del flete.")
            val errEndKm = tr("Km de chegada deve ser igual ou maior que o km de saída.", "End km must be equal to or greater than start km.", "El km de llegada debe ser igual o mayor al de salida.")
            val errEndDate = tr("A data de conclusão não pode ser anterior à data de saída.", "Completion date cannot precede start date.", "La fecha de finalización no puede ser anterior a la de salida.")
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(tr("Cancelar", "Cancel", "Cancelar"))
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
                            selectedTruckId == 0 -> errorMsg = errSelectTruck
                            origin.isBlank() || destination.isBlank() -> errorMsg = errOriginDest
                            freight == null || freight <= 0.0 -> errorMsg = errFreightVal
                            commissionPct == null || commissionPct < 0.0 || commissionPct > 100.0 ->
                                errorMsg = errCommVal
                            advance == null || advance < 0.0 -> errorMsg = errAdvVal
                            advance > freight -> errorMsg = errAdvGtFreight
                            status == TripStatus.CONCLUIDA && (odoEnd == null || odoEnd < odoStart) ->
                                errorMsg = errEndKm
                            status == TripStatus.CONCLUIDA && OdometerValidator.dayKey(endDateMillis) < OdometerValidator.dayKey(startDateMillis) ->
                                errorMsg = errEndDate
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
                    Text(tr("Salvar Frete", "Save Freight", "Guardar Flete"))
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
            val closeFocus = LocalFocusManager.current
            Text(tr("Fechamento de Viagem", "Trip Closing", "Cierre de Viaje"), style = MaterialTheme.typography.headlineSmall)
            Text(
                "${trip.origin} → ${trip.destination} • ${summary.totalFreightsCount} ${tr("frete(s)", "freight(s)", "flete(s)")}",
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
                            text = tr("Qual a quilometragem de fechamento?", "What is the closing odometer?", "¿Cuál es el kilometraje de cierre?"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${tr("Km de saída", "Start km", "Km de salida")}: ${formatKm(trip.odometerStartKm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val kmDrivenLabel = tr("Km rodados", "Distance", "Km recorridos")
                    val profitPerKmLabel = tr("Lucro/km", "Profit/km", "Ganancia/km")
                    val zeroDistLabel = tr("Distância percorrida: 0 km", "Distance traveled: 0 km", "Distancia recorrida: 0 km")
                    val mustBeGteLabel = tr("Deve ser maior ou igual a", "Must be greater than or equal to", "Debe ser mayor o igual a")
                    OutlinedTextField(
                        value = endKmText,
                        onValueChange = {
                            endKmText = it.filter { ch -> ch.isDigit() || ch == '.' }
                            errorMsg = null
                        },
                        label = { Text(tr("Quilometragem de Fechamento (km)", "Closing Mileage (km)", "Kilometraje de Cierre (km)")) },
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
                                        "$kmDrivenLabel: ${formatKm(previewDist)} • ${formatCurrency(summary.totalFreightValue / previewDist)}/km • $profitPerKmLabel: ${formatCurrency(summary.netProfit / previewDist)}",
                                        color = FrotaTheme.extra.profit,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            previewDist == 0L -> {
                                { Text(zeroDistLabel) }
                            }
                            parsedKm != null && parsedKm < trip.odometerStartKm -> {
                                {
                                    Text(
                                        "$mustBeGteLabel ${formatKm(trip.odometerStartKm)}",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            else -> null
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { closeFocus.clearFocus() }),
                        modifier = Modifier.fillMaxWidth().testTag("complete_trip_km_input")
                    )
                    LastOdometerHint(lastKm = lastRecordedOdometerKm ?: trip.odometerStartKm)
                }
            }

            DateSelectorField(
                label = tr("Data do Fechamento", "Closing Date", "Fecha de Cierre"),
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
                        tr(
                            "RESUMO DOS FRETES (${summary.idaFreightsCount} IDA • ${summary.voltaFreightsCount} VOLTA)",
                            "FREIGHT SUMMARY (${summary.idaFreightsCount} OUT • ${summary.voltaFreightsCount} RET)",
                            "RESUMEN DE FLETES (${summary.idaFreightsCount} IDA • ${summary.voltaFreightsCount} VUELTA)"
                        ),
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

                    ClosingTotalLine(tr("Total de Fretes", "Total Freight", "Total de Fletes"), formatCurrency(summary.totalFreightValue), FrotaTheme.extra.profit)
                    ClosingTotalLine(tr("Manutenção", "Maintenance", "Mantenimiento"), "-${formatCurrency(summary.effectiveMaintenanceTotal)}", FrotaTheme.extra.warning)
                    ClosingTotalLine(tr("Despesas Operacionais", "Operating Expenses", "Gastos Operativos"), "-${formatCurrency(summary.operationalExpensesTotal)}", FrotaTheme.extra.loss)
                    HorizontalDivider(color = FrotaTheme.extra.borderSubtle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Lucro Líquido Final", "Final Net Profit", "Ganancia Neta Final"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            formatCurrency(summary.netProfit),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (summary.netProfit >= 0.0) FrotaTheme.extra.profit else FrotaTheme.extra.loss
                        )
                    }
                    Text(
                        "${tr("Adiantamentos", "Advances", "Anticipos")}: ${formatCurrency(summary.totalAdvanceAmount)} • ${tr("Saldos", "Balances", "Saldos")}: ${formatCurrency(summary.totalBalanceAmount)}",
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
                                tr("Pagamentos em aberto", "Open payments", "Pagos pendientes"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = FrotaTheme.extra.warning
                            )
                            val advShort = tr("Adiant.", "Adv.", "Antic.")
                            val balShort = tr("Saldo", "Bal.", "Saldo")
                            val pendingDetails = buildList {
                                if (summary.totalPendingAdvanceAmount > 0.01) {
                                    add("$advShort: ${formatCurrency(summary.totalPendingAdvanceAmount)}")
                                }
                                if (summary.totalPendingBalanceAmount > 0.01) {
                                    add("$balShort: ${formatCurrency(summary.totalPendingBalanceAmount)}")
                                }
                            }.joinToString(" • ")
                            Text(
                                "$pendingDetails. ${tr("Eles seguirão nos lembretes após o fechamento.", "They will stay in reminders after closing.", "Seguirán en los recordatorios tras el cierre.")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FrotaTheme.extra.warning
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            val errCloseDate = tr(
                "A data de fechamento (${formatDate(endDateMillis)}) não pode ser anterior à saída (${formatDate(trip.startDateMillis)}).",
                "Closing date (${formatDate(endDateMillis)}) cannot precede start date (${formatDate(trip.startDateMillis)}).",
                "La fecha de cierre (${formatDate(endDateMillis)}) no puede ser anterior a la salida (${formatDate(trip.startDateMillis)})."
            )
            val errCloseKmReq = tr("Informe a quilometragem para fechar a viagem.", "Enter the closing mileage to close the trip.", "Ingresa el kilometraje para cerrar el viaje.")
            val errCloseKmMin = tr(
                "A quilometragem deve ser igual ou maior que ${formatKm(trip.odometerStartKm)}.",
                "Mileage must be equal to or greater than ${formatKm(trip.odometerStartKm)}.",
                "El kilometraje debe ser igual o mayor a ${formatKm(trip.odometerStartKm)}."
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(tr("Cancelar", "Cancel", "Cancelar"))
                }
                Button(
                    onClick = {
                        val endKm = parseLongInput(endKmText)
                        val dateConflict = if (OdometerValidator.dayKey(endDateMillis) < OdometerValidator.dayKey(trip.startDateMillis)) {
                            errCloseDate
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
                                errorMsg = errCloseKmReq
                            }
                            endKm == null || endKm < trip.odometerStartKm -> {
                                errorMsg = errCloseKmMin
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
                    Text(tr("Fechar Viagem", "Close Trip", "Cerrar Viaje"))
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
