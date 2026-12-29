package com.example.ui.components

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AccountMode
import com.example.data.local.AppLanguage
import com.example.data.local.AppSecuritySettings
import com.example.data.local.TripStatus
import com.example.data.local.TruckEntity
import com.example.data.local.TruckStatus
import com.example.data.local.UserProfile
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetUiState

@Composable
fun SettingsDrawerSheet(
    profile: UserProfile,
    security: AppSecuritySettings,
    language: AppLanguage,
    telemetryEnabled: Boolean,
    customCategoriesCount: Int,
    customMaintenanceCategoriesCount: Int = 0,
    savedPlacesCount: Int = 0,
    savedFuelTypesCount: Int = 0,
    savedRoutesCount: Int = 0,
    savedClientsCount: Int = 0,
    savedCargoTypesCount: Int = 0,
    onEditCategories: () -> Unit,
    onEditMaintenanceCategories: () -> Unit = {},
    onEditSavedPlaces: () -> Unit = {},
    onEditSavedFuelTypes: () -> Unit = {},
    onEditSavedRoutes: () -> Unit = {},
    onEditSavedClients: () -> Unit = {},
    onEditSavedCargoTypes: () -> Unit = {},
    onOpenProfile: () -> Unit,
    onOpenTelemetry: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenLanguage: () -> Unit,
    onSaveDataNow: () -> Unit = {},
    onOpenCloudSync: () -> Unit = {},
    onOpenBackup: () -> Unit = {},
    cloudSyncStatus: String = "",
    backupStatus: String = "",
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalDrawerSheet(
        modifier = modifier.width(304.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Drawer Header
            Surface(
                color = MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Acerto de Viagem",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val modeLabel = when (profile.accountMode) {
                            AccountMode.DRIVER -> tr("Motorista", "Driver", "Conductor")
                            AccountMode.TRUCKER -> tr("Caminhoneiro", "Trucker", "Camionero")
                            AccountMode.COMPANY -> tr("Empresa", "Company", "Empresa")
                            AccountMode.UNSET -> tr("Configurações", "Settings", "Ajustes")
                        }
                        Text(
                            text = profile.company.ifBlank { modeLabel },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = tr("CONFIGURAÇÕES", "SETTINGS", "AJUSTES"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            DrawerMenuItem(
                title = tr("Perfis", "Profiles", "Perfiles"),
                subtitle = if (profile.defaultPlate.isNotBlank()) {
                    tr("Placa ativa: ${profile.defaultPlate}", "Active plate: ${profile.defaultPlate}", "Matrícula activa: ${profile.defaultPlate}")
                } else {
                    profile.company.ifBlank { tr("Frota, placas e cadastro", "Fleet, plates and setup", "Flota, matrículas y registro") }
                },
                icon = Icons.Rounded.Person,
                tint = MaterialTheme.colorScheme.primary,
                onClick = onOpenProfile,
                testTag = "drawer_profile_item"
            )

            if (profile.accountMode != AccountMode.DRIVER) {
                DrawerMenuItem(
                    title = tr("Categorias de Despesa", "Expense Categories", "Categorías de Gasto"),
                    subtitle = if (customCategoriesCount > 0) {
                        tr("$customCategoriesCount personalizada(s)", "$customCategoriesCount custom", "$customCategoriesCount personalizada(s)")
                    } else {
                        tr("Criar, editar ou excluir", "Create, edit or delete", "Crear, editar o eliminar")
                    },
                    icon = Icons.Rounded.Category,
                    tint = FrotaTheme.extra.info,
                    onClick = onEditCategories,
                    testTag = "drawer_categories_item"
                )

                DrawerMenuItem(
                    title = tr("Categorias de Manutenção", "Maintenance Categories", "Categorías de Mantenimiento"),
                    subtitle = if (customMaintenanceCategoriesCount > 0) {
                        tr("$customMaintenanceCategoriesCount personalizada(s)", "$customMaintenanceCategoriesCount custom", "$customMaintenanceCategoriesCount personalizada(s)")
                    } else {
                        tr("Criar, editar ou excluir", "Create, edit or delete", "Crear, editar o eliminar")
                    },
                    icon = Icons.Rounded.Build,
                    tint = FrotaTheme.extra.warning,
                    onClick = onEditMaintenanceCategories,
                    testTag = "drawer_maintenance_categories_item"
                )

                DrawerMenuItem(
                    title = tr("Locais e Estabelecimentos", "Places & Workshops", "Lugares y Talleres"),
                    subtitle = if (savedPlacesCount > 0) {
                        tr("$savedPlacesCount local(is) cadastrado(s)", "$savedPlacesCount saved place(s)", "$savedPlacesCount lugar(es)")
                    } else {
                        tr("Postos, mecânicas e borracharias", "Gas stations, shops & tire shops", "Estaciones, talleres y gomerías")
                    },
                    icon = Icons.Rounded.Place,
                    tint = FrotaTheme.extra.profit,
                    onClick = onEditSavedPlaces,
                    testTag = "drawer_saved_places_item"
                )

                DrawerMenuItem(
                    title = tr("Tipos de Combustível", "Fuel Types", "Tipos de Combustible"),
                    subtitle = if (savedFuelTypesCount > 0) {
                        tr("$savedFuelTypesCount tipo(s) cadastrado(s)", "$savedFuelTypesCount saved type(s)", "$savedFuelTypesCount tipo(s)")
                    } else {
                        tr("Diesel S10, Arla 32 e outros", "Diesel S10, DEF and others", "Diesel S10, AdBlue y otros")
                    },
                    icon = Icons.Rounded.LocalGasStation,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onEditSavedFuelTypes,
                    testTag = "drawer_fuel_types_item"
                )

                DrawerMenuItem(
                    title = tr("Origem e Destino", "Origin & Destination", "Origen y Destino"),
                    subtitle = if (savedRoutesCount > 0) {
                        tr("$savedRoutesCount cidade(s)/local(is)", "$savedRoutesCount saved route(s)", "$savedRoutesCount ciudad(es)")
                    } else {
                        tr("Cadastrar cidades e rotas", "Register cities and routes", "Registrar ciudades y rutas")
                    },
                    icon = Icons.Rounded.Route,
                    tint = FrotaTheme.extra.info,
                    onClick = onEditSavedRoutes,
                    testTag = "drawer_routes_item"
                )

                DrawerMenuItem(
                    title = tr("Clientes e Transportadoras", "Clients & Carriers", "Clientes y Transportistas"),
                    subtitle = if (savedClientsCount > 0) {
                        tr("$savedClientsCount cadastro(s)", "$savedClientsCount saved", "$savedClientsCount registro(s)")
                    } else {
                        tr("Cadastrar e editar nomes", "Register and edit names", "Registrar y editar nombres")
                    },
                    icon = Icons.Rounded.Business,
                    tint = FrotaTheme.extra.warning,
                    onClick = onEditSavedClients,
                    testTag = "drawer_clients_item"
                )

                DrawerMenuItem(
                    title = tr("Tipos de Carga", "Cargo Types", "Tipos de Carga"),
                    subtitle = if (savedCargoTypesCount > 0) {
                        tr("$savedCargoTypesCount tipo(s) cadastrado(s)", "$savedCargoTypesCount saved type(s)", "$savedCargoTypesCount tipo(s)")
                    } else {
                        tr("Grãos, container, secos, etc.", "Grain, container, dry cargo, etc.", "Granos, contenedor, secos, etc.")
                    },
                    icon = Icons.Rounded.Inventory2,
                    tint = MaterialTheme.colorScheme.tertiary,
                    onClick = onEditSavedCargoTypes,
                    testTag = "drawer_cargo_types_item"
                )

                DrawerMenuItem(
                    title = tr("Telemetria", "Telemetry", "Telemetría"),
                    subtitle = if (telemetryEnabled) {
                        tr("Ativa • indicadores da frota", "Active • fleet indicators", "Activa • indicadores de flota")
                    } else {
                        tr("Desativada", "Disabled", "Desactivada")
                    },
                    icon = Icons.Rounded.Speed,
                    tint = FrotaTheme.extra.profit,
                    onClick = onOpenTelemetry,
                    testTag = "drawer_telemetry_item"
                )
            }

            DrawerMenuItem(
                title = tr("Senha e Biometria", "PIN & Biometrics", "Contraseña y Biometría"),
                subtitle = when {
                    security.pinEnabled && security.biometricEnabled -> tr("PIN e biometria ativos", "PIN & biometrics active", "PIN y biometría activos")
                    security.pinEnabled -> tr("PIN ativo", "PIN active", "PIN activo")
                    else -> tr("Proteger acesso ao app", "Protect app access", "Proteger acceso a la app")
                },
                icon = Icons.Rounded.Lock,
                tint = FrotaTheme.extra.warning,
                onClick = onOpenSecurity,
                testTag = "drawer_security_item"
            )

            DrawerMenuItem(
                title = tr("Salvar Dados", "Save Data", "Guardar Datos"),
                subtitle = tr("Gravar alterações no dispositivo agora", "Commit all changes now", "Guardar cambios ahora"),
                icon = Icons.Rounded.Save,
                tint = FrotaTheme.extra.profit,
                onClick = onSaveDataNow,
                testTag = "drawer_save_data_item"
            )

            DrawerMenuItem(
                title = tr("Sincronização em Nuvem", "Cloud Sync", "Sincronización en la Nube"),
                subtitle = cloudSyncStatus.ifBlank {
                    tr("Sincronizar empresa e motorista", "Sync company and driver", "Sincronizar empresa y conductor")
                },
                icon = Icons.Rounded.CloudSync,
                tint = FrotaTheme.extra.info,
                onClick = onOpenCloudSync,
                testTag = "drawer_cloud_sync_item"
            )

            DrawerMenuItem(
                title = tr("Backup e Restauração", "Backup & Restore", "Copia y Restauración"),
                subtitle = backupStatus.ifBlank {
                    tr("Exportar ou restaurar arquivo JSON", "Export or restore JSON file", "Exportar o restaurar JSON")
                },
                icon = Icons.Rounded.Backup,
                tint = MaterialTheme.colorScheme.primary,
                onClick = onOpenBackup,
                testTag = "drawer_backup_item"
            )

            DrawerMenuItem(
                title = tr("Idioma", "Language", "Idioma"),
                subtitle = language.label,
                icon = Icons.Rounded.Language,
                tint = MaterialTheme.colorScheme.tertiary,
                onClick = onOpenLanguage,
                testTag = "drawer_language_item"
            )

            HorizontalDivider(
                color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            DrawerMenuItem(
                title = tr("Sair do App", "Exit App", "Salir de la App"),
                subtitle = tr("Encerrar sessão (pedirá login novamente)", "Log out (login required next time)", "Cerrar sesión"),
                icon = Icons.AutoMirrored.Rounded.ExitToApp,
                tint = MaterialTheme.colorScheme.error,
                onClick = onExitApp,
                testTag = "drawer_exit_item"
            )

            Spacer(Modifier.weight(1f))
            Text(
                text = tr(
                    "Dados salvos automaticamente no dispositivo.",
                    "Data auto-saved on this device.",
                    "Datos guardados automáticamente en el dispositivo."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun DrawerMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ProfileSettingsDialog(
    initialProfile: UserProfile,
    trucks: List<TruckEntity>,
    accountMode: AccountMode = initialProfile.accountMode,
    onAddTruck: () -> Unit,
    onEditTruck: (TruckEntity) -> Unit,
    onDeleteTruck: (TruckEntity) -> Unit,
    onShareTruck: (TruckEntity) -> Unit = {},
    onSelectPlate: (TruckEntity?) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    val isDriverMode = accountMode == AccountMode.DRIVER
    val displayedTrucks = remember(trucks, initialProfile.defaultPlate, isDriverMode) {
        if (isDriverMode) {
            if (initialProfile.defaultPlate.isNotBlank()) {
                trucks.filter { it.plate.equals(initialProfile.defaultPlate, ignoreCase = true) }
            } else {
                emptyList()
            }
        } else {
            trucks
        }
    }
    var company by remember { mutableStateOf(initialProfile.company) }
    var selectedPlate by remember(displayedTrucks, initialProfile.defaultPlate, isDriverMode) {
        val valid = initialProfile.defaultPlate.takeIf { saved ->
            saved.isNotBlank() && displayedTrucks.any { it.plate.equals(saved, ignoreCase = true) }
        } ?: if (isDriverMode) displayedTrucks.firstOrNull()?.plate.orEmpty() else ""
        mutableStateOf(valid)
    }
    val canAddMoreTrucks = when (accountMode) {
        AccountMode.COMPANY -> true
        AccountMode.TRUCKER -> displayedTrucks.isEmpty()
        AccountMode.DRIVER -> false
        AccountMode.UNSET -> displayedTrucks.isEmpty()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Perfis e Frota", "Profiles & Fleet", "Perfiles y Flota")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val modeText = when (accountMode) {
                        AccountMode.DRIVER -> tr(
                            "Perfil: Motorista (veículo enviado pela empresa)",
                            "Profile: Driver (vehicle assigned by company)",
                            "Perfil: Conductor (vehículo asignado por empresa)"
                        )
                        AccountMode.TRUCKER -> tr(
                            "Perfil: Caminhoneiro (1 veículo)",
                            "Profile: Trucker (1 vehicle)",
                            "Perfil: Camionero (1 vehículo)"
                        )
                        AccountMode.COMPANY -> tr(
                            "Perfil: Empresa (placas ilimitadas e login de motorista)",
                            "Profile: Company (unlimited plates & driver login)",
                            "Perfil: Empresa (matrículas ilimitadas y acceso conductor)"
                        )
                        AccountMode.UNSET -> tr("Perfil não definido", "Profile not set", "Perfil no definido")
                    }
                    Text(
                        text = modeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                if (!isDriverMode) {
                    Text(
                        tr(
                            "Cadastre sua frota com motorista, comissão, data e hora. Ao tocar em uma placa, o app exibirá somente os dados dela.",
                            "Register your fleet with driver, commission, date and time. Tap a plate to filter the entire app.",
                            "Registra tu flota con conductor, comisión, fecha y hora. Toca una matrícula para filtrar toda la app."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val profileFocus = LocalFocusManager.current
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text(tr("Transportadora / Empresa (opcional)", "Carrier / Company (optional)", "Transportista / Empresa (opcional)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { profileFocus.clearFocus() }),
                        modifier = Modifier.fillMaxWidth().testTag("profile_company_input")
                    )
                } else {
                    Text(
                        tr(
                            "Abaixo está apenas o veículo destinado ao seu login de motorista.",
                            "Below is only the vehicle assigned to your driver login.",
                            "Abajo está solo el vehículo asignado a tu usuario de conductor."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(
                    color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Text(
                    text = tr("Frota e Placa", "Fleet & Plate", "Flota y Matrícula"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                if (canAddMoreTrucks) {
                    OutlinedButton(
                        onClick = onAddTruck,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_add_truck_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Cadastrar Frota / Placa", "Register Fleet / Plate", "Registrar Flota / Matrícula"))
                    }
                } else {
                    Text(
                        text = if (accountMode == AccountMode.TRUCKER) {
                            tr(
                                "No perfil Caminhoneiro você pode cadastrar apenas 1 veículo.",
                                "Trucker mode allows up to 1 registered vehicle.",
                                "En modo Camionero solo puedes registrar 1 vehículo."
                            )
                        } else {
                            tr(
                                "O veículo do Motorista é disponibilizado pela empresa.",
                                "Driver vehicle is managed by the company.",
                                "El vehículo del conductor es gestionado por la empresa."
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (displayedTrucks.isEmpty()) {
                    Text(
                        text = if (isDriverMode) {
                            tr(
                                "Nenhum veículo destinado ao seu login foi sincronizado ainda.",
                                "No vehicle assigned to your login has been synced yet.",
                                "Aún no se sincronizó ningún vehículo asignado a tu usuario."
                            )
                        } else {
                            tr(
                                "Cadastre um caminhão acima para depois escolher a placa.",
                                "Register a truck above to select its plate.",
                                "Registra un camión arriba para elegir la matrícula."
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    if (!isDriverMode) {
                        Text(
                            text = tr("Escolha a placa ativa", "Choose active plate", "Elige la matrícula activa"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedPlate.isBlank(),
                                onClick = {
                                    selectedPlate = ""
                                    onSelectPlate(null)
                                },
                                label = { Text(tr("Todas (${displayedTrucks.size})", "All (${displayedTrucks.size})", "Todas (${displayedTrucks.size})")) },
                                modifier = Modifier.testTag("profile_plate_all")
                            )
                            displayedTrucks.forEach { truck ->
                                FilterChip(
                                    selected = selectedPlate.equals(truck.plate, ignoreCase = true),
                                    onClick = {
                                        selectedPlate = truck.plate.uppercase()
                                        onSelectPlate(truck)
                                    },
                                    label = { Text(truck.plate.uppercase()) },
                                    modifier = Modifier.testTag("profile_plate_${truck.plate.uppercase()}")
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isDriverMode) {
                            tr("Seu veículo destinado", "Your assigned vehicle", "Tu vehículo asignado")
                        } else {
                            tr("Caminhões cadastrados (${displayedTrucks.size})", "Registered trucks (${displayedTrucks.size})", "Camiones registrados (${displayedTrucks.size})")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        displayedTrucks.forEach { truck ->
                            val isSelected = selectedPlate.equals(truck.plate, ignoreCase = true)
                            Surface(
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .then(
                                        if (!isDriverMode) {
                                            Modifier.clickable {
                                                selectedPlate = truck.plate.uppercase()
                                                onSelectPlate(truck)
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("profile_truck_card_${truck.plate.uppercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = truck.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            PlateTag(plate = truck.plate)
                                            val initKm = truck.initialOdometerKm.takeIf { it > 0L } ?: truck.currentOdometerKm
                                            Text(
                                                text = "${tr("Km inicial", "Initial km", "Km inicial")}: ${formatKm(initKm)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        val commWord = tr("Comissão", "Commission", "Comisión")
                                        val meta = buildList {
                                            if (truck.driverName.isNotBlank()) add(truck.driverName)
                                            if (truck.defaultCommissionPercent > 0.0) {
                                                add("$commWord ${formatPercentLabel(truck.defaultCommissionPercent)}%")
                                            }
                                        }.joinToString(" • ")
                                        if (meta.isNotBlank()) {
                                            Text(
                                                text = meta,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${tr("Cadastrado", "Registered", "Registrado")}: ${formatDate(truck.createdAtMillis)} ${formatTimeShort(truck.createdAtMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!isDriverMode) {
                                        Row {
                                            if (accountMode == AccountMode.COMPANY) {
                                                IconButton(
                                                    onClick = { onShareTruck(truck) },
                                                    modifier = Modifier.testTag("profile_share_truck_${truck.plate.uppercase()}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Share,
                                                        contentDescription = "${tr("Compartilhar", "Share", "Compartir")} ${truck.plate}",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { onEditTruck(truck) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "${tr("Editar", "Edit", "Editar")} ${truck.plate}",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(onClick = { onDeleteTruck(truck) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "${tr("Excluir", "Delete", "Eliminar")} ${truck.plate}",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        CompanyLockedCue(modifier = Modifier.padding(end = 8.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initialProfile.copy(
                            company = company.trim(),
                            defaultPlate = selectedPlate.trim().uppercase()
                        )
                    )
                },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text(tr("Salvar", "Save", "Guardar"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancelar", "Cancel", "Cancelar"))
            }
        }
    )
}

@Composable
fun TelemetrySettingsDialog(
    state: FleetUiState,
    telemetryEnabled: Boolean,
    onToggleTelemetry: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val scopedTrucks = state.selectedTruckId?.let { id ->
        state.trucks.filter { it.id == id }
    } ?: state.trucks
    val activeTrucksCount = scopedTrucks.count { it.status == TruckStatus.EM_VIAGEM }
    val completedTrips = state.filteredTrips.filter { it.status == TripStatus.CONCLUIDA }
    val totalKm = completedTrips.sumOf { it.distanceKm }
    val totalRevenue = state.truckPerformances.sumOf { it.revenue }
    val totalExpenses = state.truckPerformances.sumOf { it.expenses }
    val totalLiters = state.truckPerformances.sumOf { it.totalLiters }
    val avgKmPerLiter = if (totalLiters > 0.0 && totalKm > 0L) totalKm / totalLiters else 0.0
    val revenuePerKm = if (totalKm > 0L) totalRevenue / totalKm else 0.0
    val costPerKm = if (totalKm > 0L) totalExpenses / totalKm else 0.0

    val noData = tr("Sem dados", "No data", "Sin datos")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Telemetria da Frota", "Fleet Telemetry", "Telemetría de la Flota")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("Coleta de indicadores", "Metrics collection", "Recopilación de indicadores"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                tr("Calculados localmente a partir das viagens", "Calculated locally from trips", "Calculados localmente desde los viajes"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = telemetryEnabled,
                            onCheckedChange = onToggleTelemetry,
                            modifier = Modifier.testTag("telemetry_switch")
                        )
                    }
                }

                if (telemetryEnabled) {
                    TelemetryStatRow(tr("Veículos exibidos", "Vehicles shown", "Vehículos mostrados"), "${scopedTrucks.size}")
                    TelemetryStatRow(tr("Caminhões em viagem", "Trucks on trip", "Camiones en viaje"), "$activeTrucksCount")
                    TelemetryStatRow(tr("Km rodados (concluídas)", "Distance (completed)", "Km recorridos (finalizados)"), formatKm(totalKm))
                    TelemetryStatRow(tr("Registros de odômetro", "Odometer entries", "Registros de odómetro"), "${state.odometerLogs.size}")
                    TelemetryStatRow(
                        tr("Consumo médio", "Average consumption", "Consumo medio"),
                        if (avgKmPerLiter > 0.0) "${"%.2f".format(avgKmPerLiter)} km/L" else noData
                    )
                    TelemetryStatRow(
                        tr("Receita por km", "Revenue per km", "Ingreso por km"),
                        if (revenuePerKm > 0.0) "${formatCurrency(revenuePerKm)}/km" else noData
                    )
                    TelemetryStatRow(
                        tr("Custo por km", "Cost per km", "Costo por km"),
                        if (costPerKm > 0.0) "${formatCurrency(costPerKm)}/km" else noData
                    )
                } else {
                    Text(
                        tr(
                            "Telemetria desativada. Ative acima para exibir indicadores de km, consumo e custo.",
                            "Telemetry disabled. Enable above to show km, consumption and cost metrics.",
                            "Telemetría desactivada. Activa arriba para mostrar indicadores de km, consumo y costo."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(tr("Fechar", "Close", "Cerrar"))
            }
        }
    )
}

@Composable
private fun TelemetryStatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SecuritySettingsDialog(
    security: AppSecuritySettings,
    onSavePin: (String) -> Unit,
    onClearPin: () -> Unit,
    onTogglePinEnabled: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val biometricAvailable = remember(context) { isBiometricAvailable(context) }

    var showPinEditor by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val secFocus = LocalFocusManager.current
    val errPinLen = tr("O PIN deve ter exatamente 4 dígitos.", "PIN must be exactly 4 digits.", "El PIN debe tener exactamente 4 dígitos.")
    val errPinMatch = tr("Os PINs não coincidem.", "PINs do not match.", "Los PIN no coinciden.")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Senha e Biometria", "PIN & Biometrics", "Contraseña y Biometría")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (security.hasPin) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Bloqueio por senha (PIN)", "PIN lock", "Bloqueo por PIN"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(tr("Exigir PIN de 4 dígitos ao abrir", "Require 4-digit PIN on open", "Pedir PIN de 4 dígitos al abrir"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = security.pinEnabled,
                                onCheckedChange = onTogglePinEnabled
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Desbloqueio biométrico", "Biometric unlock", "Desbloqueo biométrico"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (biometricAvailable) tr("Digital ou reconhecimento facial", "Fingerprint or face unlock", "Huella o reconocimiento facial")
                                    else tr("Indisponível neste dispositivo", "Unavailable on this device", "No disponible en este equipo"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = security.biometricEnabled && biometricAvailable,
                                enabled = security.pinEnabled && biometricAvailable,
                                onCheckedChange = onToggleBiometric
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showPinEditor = !showPinEditor; errorMsg = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(tr("Alterar PIN", "Change PIN", "Cambiar PIN"))
                        }
                        TextButton(
                            onClick = onClearPin,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(tr("Remover", "Remove", "Eliminar"))
                        }
                    }
                } else {
                    Text(
                        tr(
                            "Crie uma senha PIN de 4 dígitos para proteger o acesso ao aplicativo e liberar a opção de biometria.",
                            "Create a 4-digit PIN to protect app access and enable biometric unlock.",
                            "Crea un PIN de 4 dígitos para proteger la app y activar la biometría."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!security.hasPin || showPinEditor) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it.filter(Char::isDigit).take(4); errorMsg = null },
                        label = { Text(tr("Novo PIN (4 dígitos)", "New PIN (4 digits)", "Nuevo PIN (4 dígitos)")) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { secFocus.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier.fillMaxWidth().testTag("security_new_pin_input")
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { confirmPin = it.filter(Char::isDigit).take(4); errorMsg = null },
                        label = { Text(tr("Confirmar PIN", "Confirm PIN", "Confirmar PIN")) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { secFocus.clearFocus() }),
                        modifier = Modifier.fillMaxWidth().testTag("security_confirm_pin_input")
                    )
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            when {
                                newPin.length != 4 -> errorMsg = errPinLen
                                newPin != confirmPin -> errorMsg = errPinMatch
                                else -> {
                                    onSavePin(newPin)
                                    newPin = ""
                                    confirmPin = ""
                                    showPinEditor = false
                                    errorMsg = null
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_pin_button")
                    ) {
                        Text(if (security.hasPin) tr("Atualizar PIN", "Update PIN", "Actualizar PIN") else tr("Ativar PIN", "Enable PIN", "Activar PIN"))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Fechar", "Close", "Cerrar"))
            }
        }
    )
}

@Composable
fun LanguageSettingsDialog(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Idioma", "Language", "Idioma")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else FrotaTheme.extra.borderSubtle,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectLanguage(lang) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = tr("Selecionado", "Selected", "Seleccionado"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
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
fun ExitConfirmDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Sair do App", "Exit App", "Salir de la App")) },
        text = {
            Text(
                tr(
                    "Deseja sair do Acerto de Viagem? Sua sessão será encerrada e será necessário entrar com login e senha novamente ao abrir o aplicativo. Seus dados permanecem salvos.",
                    "Do you want to log out? Your session will end and you will need to sign in again next time. Your data stays saved.",
                    "¿Deseas salir? Tu sesión se cerrará y deberás iniciar sesión nuevamente. Tus datos permanecen guardados."
                )
            )
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = onConfirmExit,
                modifier = Modifier.testTag("confirm_exit_app_button")
            ) {
                Text(tr("Sair", "Log Out", "Salir"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancelar", "Cancel", "Cancelar"))
            }
        }
    )
}

@Composable
fun PinLockScreen(
    security: AppSecuritySettings,
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val biometricReady = remember(context, security.biometricEnabled) {
        security.biometricEnabled && isBiometricAvailable(context)
    }
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun triggerBiometric() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && biometricReady) {
            showPlatformBiometricPrompt(
                context = context,
                onSuccess = onUnlocked,
                onError = { msg -> errorMsg = msg }
            )
        }
    }

    LaunchedEffect(biometricReady) {
        if (biometricReady) {
            triggerBiometric()
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Acerto de Viagem",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tr("Digite seu PIN para continuar", "Enter your PIN to continue", "Ingresa tu PIN para continuar"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { index ->
                    val filled = index < entered.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (filled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }

            if (errorMsg != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Spacer(Modifier.height(28.dp))
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("BIO", "0", "DEL")
            )
            val errWrongPin = tr("PIN incorreto. Tente novamente.", "Incorrect PIN. Try again.", "PIN incorrecto. Intenta de nuevo.")
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "BIO" -> {
                                    if (biometricReady) {
                                        PinPadCircleButton(onClick = ::triggerBiometric) {
                                            Icon(
                                                imageVector = Icons.Rounded.Fingerprint,
                                                contentDescription = tr("Usar biometria", "Use biometrics", "Usar biometría"),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    } else {
                                        Spacer(Modifier.size(64.dp))
                                    }
                                }
                                "DEL" -> {
                                    PinPadCircleButton(onClick = {
                                        if (entered.isNotEmpty()) {
                                            entered = entered.dropLast(1)
                                            errorMsg = null
                                        }
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Backspace,
                                            contentDescription = tr("Apagar dígito", "Delete digit", "Borrar dígito")
                                        )
                                    }
                                }
                                else -> {
                                    PinPadCircleButton(onClick = {
                                        if (entered.length < 4) {
                                            entered += key
                                            errorMsg = null
                                            if (entered.length == 4) {
                                                if (onVerifyPin(entered)) {
                                                    onUnlocked()
                                                } else {
                                                    errorMsg = errWrongPin
                                                    entered = ""
                                                }
                                            }
                                        }
                                    }) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinPadCircleButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = CircleShape,
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

private fun isBiometricAvailable(context: Context): Boolean {
    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
            val bm = context.getSystemService(BiometricManager::class.java)
            bm?.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            ) == BiometricManager.BIOMETRIC_SUCCESS
        }
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
            val bm = context.getSystemService(BiometricManager::class.java)
            @Suppress("DEPRECATION")
            bm?.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS
        }
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
        }
        else -> false
    }
}

private fun showPlatformBiometricPrompt(
    context: Context,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
    val cancellation = CancellationSignal()
    val prompt = BiometricPrompt.Builder(context)
        .setTitle("Desbloquear Acerto de Viagem")
        .setSubtitle("Confirme sua biometria para acessar")
        .setNegativeButton("Usar PIN", context.mainExecutor) { _, _ -> }
        .build()

    prompt.authenticate(
        cancellation,
        context.mainExecutor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                onSuccess()
            }

            override fun onAuthenticationFailed() {
                onError("Biometria não reconhecida.")
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                ) {
                    onError(errString?.toString() ?: "Erro na autenticação biométrica.")
                }
            }
        }
    )
}

fun formatPercentLabel(value: Double): String {
    val safe = value.coerceIn(0.0, 100.0)
    return if (safe % 1.0 == 0.0) safe.toInt().toString()
    else "%.1f".format(safe).replace(".", ",")
}
