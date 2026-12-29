package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.backup.LocalBackupManager
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.cloud.signOutGoogleAndFirebase
import com.example.data.local.AccountMode
import com.example.data.local.AppDatabase
import com.example.data.local.AppLanguage
import com.example.data.local.AppPreferences
import com.example.data.local.CredentialHasher
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.TripEntity
import com.example.data.local.TripFreightEntity
import com.example.data.local.TruckEntity
import com.example.data.model.TripFinancialSummary
import com.example.data.repository.FleetRepository
import com.example.ui.components.BackupRestoreDialog
import com.example.ui.components.CloudSyncDialog
import com.example.ui.components.CompleteTripSheet
import com.example.ui.components.CustomCategoryManagerDialog
import com.example.ui.components.ExitConfirmDialog
import com.example.ui.components.ExpenseFormSheet
import com.example.ui.components.ExtraFreightPaymentSheet
import com.example.ui.components.LanguageSettingsDialog
import com.example.ui.components.MaintenanceCategoryManagerDialog
import com.example.ui.components.MaintenancePlanSheet
import com.example.ui.components.OdometerUpdateSheet
import com.example.ui.components.PinLockScreen
import com.example.ui.components.PlateTag
import com.example.ui.components.ProfileSettingsDialog
import com.example.ui.components.RegisterServiceSheet
import com.example.ui.components.ServiceFormDraft
import com.example.ui.components.DEFAULT_FUEL_TYPES
import com.example.ui.components.SavedPlacesManagerDialog
import com.example.ui.components.SecuritySettingsDialog
import com.example.ui.components.SelectActivePlateDialog
import com.example.ui.components.SettingsDrawerSheet
import com.example.ui.components.ShareTruckAccessDialog
import com.example.ui.components.ShareTruckAccessPayload
import com.example.ui.components.SimpleCatalogItem
import com.example.ui.components.SimpleCatalogManagerDialog
import com.example.ui.components.TelemetrySettingsDialog
import com.example.ui.components.TripFormSheet
import com.example.ui.components.TripFreightFormSheet
import com.example.ui.components.TripPaymentSheet
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.components.TirePanelMode
import com.example.ui.components.TruckFormSheet
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MaintenanceScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.TiresScreen
import com.example.ui.screens.TripDetailSheet
import com.example.ui.screens.TripsExpensesScreen
import com.example.ui.theme.FrotaCargaTheme
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetViewModel
import com.example.widget.QuickEntryWidgetProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private enum class AppDestination(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PAINEL(Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_painel"),
    DESPESAS(Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_despesas"),
    MANUTENCAO(Icons.Rounded.Build, Icons.Outlined.Build, "nav_manutencao"),
    PNEUS(Icons.Rounded.DonutLarge, Icons.Outlined.DonutLarge, "nav_pneus"),
    LEMBRETES(Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive, "nav_lembretes"),
    RELATORIOS(Icons.Rounded.Assessment, Icons.Outlined.Assessment, "nav_relatorios");

    fun label(lang: AppLanguage): String = when (this) {
        PAINEL -> AppLocale.tr(lang, "Painel", "Dashboard", "Panel")
        DESPESAS -> AppLocale.tr(lang, "Despesas", "Expenses", "Gastos")
        MANUTENCAO -> AppLocale.tr(lang, "Manutenção", "Maintenance", "Mantenimiento")
        PNEUS -> AppLocale.tr(lang, "Pneus", "Tires", "Neumáticos")
        LEMBRETES -> AppLocale.tr(lang, "Lembretes", "Reminders", "Recordatorios")
        RELATORIOS -> AppLocale.tr(lang, "Relatórios", "Reports", "Informes")
    }

    fun shortLabel(lang: AppLanguage): String = when (this) {
        PAINEL -> AppLocale.tr(lang, "Painel", "Home", "Panel")
        DESPESAS -> AppLocale.tr(lang, "Desp.", "Exp.", "Gast.")
        MANUTENCAO -> AppLocale.tr(lang, "Manut.", "Maint.", "Mant.")
        PNEUS -> AppLocale.tr(lang, "Pneus", "Tires", "Neum.")
        LEMBRETES -> AppLocale.tr(lang, "Lembr.", "Alerts", "Avis.")
        RELATORIOS -> AppLocale.tr(lang, "Relat.", "Report", "Inf.")
    }
}

private sealed class ActiveSheet {
    data class TruckForm(val existing: TruckEntity? = null, val returnToProfile: Boolean = false) : ActiveSheet()
    data class OdometerPicker(val trucks: List<TruckEntity>) : ActiveSheet()
    data class OdometerForm(val truck: TruckEntity) : ActiveSheet()
    data class TripForm(val existing: TripEntity? = null) : ActiveSheet()
    data class CompleteTripForm(val summary: TripFinancialSummary) : ActiveSheet()
    data class PaymentForm(val trip: TripEntity, val returnToTripId: Int? = null) : ActiveSheet()
    data class ExtraFreightForm(
        val tripId: Int,
        val tripRouteLabel: String,
        val suggestedOrigin: String = "",
        val suggestedDirection: com.example.data.local.FreightDirection = com.example.data.local.FreightDirection.VOLTA,
        val existing: TripFreightEntity? = null,
        val returnToTripId: Int? = null
    ) : ActiveSheet()
    data class ExtraFreightPaymentForm(
        val freight: TripFreightEntity,
        val returnToTripId: Int? = null
    ) : ActiveSheet()
    data class ExpenseForm(
        val existing: ExpenseEntity? = null,
        val truckId: Int? = null,
        val tripId: Int? = null,
        val returnToTripId: Int? = null,
        val initialCategory: ExpenseCategory = ExpenseCategory.PEDAGIO,
        val isFueling: Boolean = false
    ) : ActiveSheet()
    data class PlanForm(
        val existing: MaintenancePlanEntity? = null,
        val returnToServiceDraft: ServiceFormDraft? = null,
        val initialTitle: String = ""
    ) : ActiveSheet()
    data class ServiceForm(
        val planToComplete: MaintenancePlanEntity? = null,
        val existing: MaintenanceRecordEntity? = null,
        val truckId: Int? = null,
        val tripId: Int? = null,
        val returnToTripId: Int? = null,
        val draft: ServiceFormDraft? = null
    ) : ActiveSheet()
    data class TripDetail(val tripId: Int) : ActiveSheet()
}

private sealed class DeleteConfirmation {
    fun localizedTitle(lang: AppLanguage): String = when (this) {
        is Truck -> AppLocale.tr(lang, "Excluir caminhão?", "Delete truck?", "¿Eliminar camión?")
        is Trip -> AppLocale.tr(lang, "Excluir viagem?", "Delete trip?", "¿Eliminar viaje?")
        is ExtraFreight -> AppLocale.tr(lang, "Remover frete?", "Remove freight?", "¿Quitar flete?")
        is Expense -> AppLocale.tr(lang, "Excluir despesa?", "Delete expense?", "¿Eliminar gasto?")
        is Plan -> AppLocale.tr(lang, "Excluir plano preventivo?", "Delete preventive plan?", "¿Eliminar plan preventivo?")
        is Record -> AppLocale.tr(lang, "Excluir registro?", "Delete record?", "¿Eliminar registro?")
    }

    fun localizedMessage(lang: AppLanguage): String = when (this) {
        is Truck -> AppLocale.tr(
            lang,
            "Todas as viagens, despesas e manutenções vinculadas a ${item.name} (${item.plate}) serão removidas.",
            "All trips, expenses, and maintenance records linked to ${item.name} (${item.plate}) will be removed.",
            "Todos los viajes, gastos y mantenimientos vinculados a ${item.name} (${item.plate}) serán eliminados."
        )
        is Trip -> AppLocale.tr(
            lang,
            "O frete ${item.origin} → ${item.destination} será excluído. As despesas ficarão salvas como gerais.",
            "Freight ${item.origin} → ${item.destination} will be deleted. Expenses will remain saved as general.",
            "El flete ${item.origin} → ${item.destination} será eliminado. Los gastos quedarán como generales."
        )
        is ExtraFreight -> AppLocale.tr(
            lang,
            "O frete ${item.origin} → ${item.destination} (${AppLocale.freightDirectionLabel(item.direction, lang)}) será removido desta viagem.",
            "Freight ${item.origin} → ${item.destination} (${AppLocale.freightDirectionLabel(item.direction, lang)}) will be removed from this trip.",
            "El flete ${item.origin} → ${item.destination} (${AppLocale.freightDirectionLabel(item.direction, lang)}) será quitado de este viaje."
        )
        is Expense -> AppLocale.tr(
            lang,
            "A despesa \"${item.description}\" será removida dos relatórios.",
            "Expense \"${item.description}\" will be removed from reports.",
            "El gasto \"${item.description}\" será eliminado de los informes."
        )
        is Plan -> AppLocale.tr(
            lang,
            "O alerta \"${item.title}\" será removido.",
            "Alert \"${item.title}\" will be removed.",
            "La alerta \"${item.title}\" será eliminada."
        )
        is Record -> AppLocale.tr(
            lang,
            "O registro de serviço \"${item.serviceTitle}\" será removido do histórico.",
            "Service record \"${item.serviceTitle}\" will be removed from history.",
            "El registro de servicio \"${item.serviceTitle}\" será eliminado del historial."
        )
    }

    data class Truck(val item: TruckEntity) : DeleteConfirmation()
    data class Trip(val item: TripEntity) : DeleteConfirmation()
    data class ExtraFreight(val item: TripFreightEntity) : DeleteConfirmation()
    data class Expense(val item: ExpenseEntity) : DeleteConfirmation()
    data class Plan(val item: MaintenancePlanEntity) : DeleteConfirmation()
    data class Record(val item: MaintenanceRecordEntity) : DeleteConfirmation()
}

private enum class SettingsDialog {
    CATEGORIES,
    MAINTENANCE_CATEGORIES,
    SAVED_PLACES,
    FUEL_TYPES,
    ROUTES,
    CLIENTS,
    CARGO_TYPES,
    PROFILE,
    TELEMETRY,
    SECURITY,
    CLOUD_SYNC,
    BACKUP,
    LANGUAGE,
    EXIT
}

class MainActivity : ComponentActivity() {
    private val pendingWidgetActionState = mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        val lang = AppPreferences(newBase).getLanguage()
        val locale = AppLocale.javaLocale(lang)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration).apply {
            setLocale(locale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractWidgetAction(intent)?.let { action ->
            pendingWidgetActionState.value = action
        }
    }

    private fun extractWidgetAction(intent: Intent?): String? {
        val raw = intent?.getStringExtra(QuickEntryWidgetProvider.EXTRA_QUICK_ACTION) ?: return null
        return raw.takeIf { it != QuickEntryWidgetProvider.ACTION_OPEN_APP }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingWidgetActionState.value = extractWidgetAction(intent)

        val preferences = AppPreferences(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkOverride by remember { mutableStateOf<Boolean?>(null) }
            val darkTheme = isDarkOverride ?: systemDark
            var currentLanguage by remember { mutableStateOf(preferences.getLanguage()) }
            var currentDbName by remember {
                mutableStateOf(AppDatabase.dbNameForSession(preferences.getSession()))
            }

            val database = remember(currentDbName) {
                AppDatabase.getInstance(applicationContext, currentDbName)
            }
            val repository = remember(database) { FleetRepository(database) }
            val backupManager = remember(database) { LocalBackupManager(database) }
            val cloudSyncRepo = remember(backupManager) {
                FirestoreSyncRepository(applicationContext, backupManager)
            }

            FrotaCargaTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalAppLanguage provides currentLanguage) {
                    key(currentDbName) {
                        val viewModel: FleetViewModel = viewModel(
                            key = "fleet_vm_$currentDbName",
                            factory = FleetViewModel.Factory(repository)
                        )
                        val pendingWidgetAction by pendingWidgetActionState
                        FrotaCargaAppRoot(
                            viewModel = viewModel,
                            preferences = preferences,
                            backupManager = backupManager,
                            cloudSyncRepo = cloudSyncRepo,
                            isDarkTheme = darkTheme,
                            pendingWidgetAction = pendingWidgetAction,
                            onWidgetActionConsumed = {
                                pendingWidgetActionState.value = null
                                intent?.removeExtra(QuickEntryWidgetProvider.EXTRA_QUICK_ACTION)
                            },
                            onToggleTheme = { isDarkOverride = !darkTheme },
                            onSessionScopeChanged = {
                                val targetDb = AppDatabase.dbNameForSession(preferences.getSession())
                                if (targetDb != currentDbName) {
                                    currentDbName = targetDb
                                }
                                QuickEntryWidgetProvider.updateAll(applicationContext)
                            },
                            onLanguageApplied = { selected ->
                                currentLanguage = selected
                                QuickEntryWidgetProvider.updateAll(applicationContext)
                                recreate()
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FrotaCargaAppRoot(
    viewModel: FleetViewModel,
    preferences: AppPreferences,
    backupManager: LocalBackupManager,
    cloudSyncRepo: FirestoreSyncRepository,
    isDarkTheme: Boolean,
    pendingWidgetAction: String? = null,
    onWidgetActionConsumed: () -> Unit = {},
    onToggleTheme: () -> Unit,
    onSessionScopeChanged: () -> Unit = {},
    onLanguageApplied: (AppLanguage) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(AppDestination.PAINEL) }
    var activeSheet by remember { mutableStateOf<ActiveSheet?>(null) }
    var deleteConfirmation by remember { mutableStateOf<DeleteConfirmation?>(null) }

    var session by remember { mutableStateOf(preferences.getSession()) }
    var profile by remember { mutableStateOf(preferences.getProfile()) }
    var security by remember { mutableStateOf(preferences.getSecuritySettings()) }
    var language by remember { mutableStateOf(preferences.getLanguage()) }
    var telemetryEnabled by remember { mutableStateOf(preferences.isTelemetryEnabled()) }
    var isUnlocked by remember { mutableStateOf(!security.pinEnabled) }
    var activeSettingsDialog by remember { mutableStateOf<SettingsDialog?>(null) }
    var appliedInitialPlate by remember { mutableStateOf(false) }
    var askedStartupPlate by remember { mutableStateOf(false) }
    var showStartupPlateDialog by remember { mutableStateOf(false) }
    var pendingServiceDraft by remember { mutableStateOf<ServiceFormDraft?>(null) }
    var pendingCreatedPlanId by remember { mutableStateOf<Int?>(null) }
    var pendingTireWheelSnapshot by remember {
        mutableStateOf<Pair<Int, Triple<List<com.example.data.local.TirePositionEntity>, List<com.example.data.local.WheelPositionEntity>, List<com.example.data.local.ReminderEntity>>>?>(null)
    }
    var serviceReturnTab by remember { mutableStateOf<AppDestination?>(null) }
    var activeTireMode by remember { mutableStateOf(TirePanelMode.PNEUS) }
    var askedNotificationPermission by remember { mutableStateOf(false) }
    var returnHomeAfterWidgetSave by remember { mutableStateOf(false) }

    val brandScope = "${session.accountMode.code}_${session.login.ifBlank { "default" }}"
    var savedBrands by remember(brandScope) { mutableStateOf(preferences.getSavedBrands(brandScope)) }
    var customTireActions by remember(brandScope) { mutableStateOf(preferences.getCustomTireActions(brandScope)) }
    var customWheelActions by remember(brandScope) { mutableStateOf(preferences.getCustomWheelActions(brandScope)) }

    fun rollbackPendingTireWheelChanges() {
        val snap = pendingTireWheelSnapshot
        pendingTireWheelSnapshot = null
        if (snap != null) {
            val (tires, wheels, reminders) = snap.second
            viewModel.restoreTireWheelSnapshot(snap.first, tires, wheels, reminders)
        }
    }

    // Auth & Cloud Sync state
    var firebaseUser by remember {
        mutableStateOf(runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull())
    }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var authStatus by remember { mutableStateOf<String?>(null) }
    var cloudBusy by remember { mutableStateOf(false) }
    var cloudStatusMsg by remember { mutableStateOf<String?>(null) }
    var lastCloudSyncMillis by remember { mutableStateOf(preferences.getLastCloudSyncMillis()) }
    var lastLocalBackupMillis by remember { mutableStateOf(preferences.getLastLocalBackupMillis()) }
    var shareTruckPayload by remember { mutableStateOf<ShareTruckAccessPayload?>(null) }

    fun showToast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun finishWidgetSaveIfNeeded(msg: String) {
        if (returnHomeAfterWidgetSave) {
            returnHomeAfterWidgetSave = false
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            (context as? Activity)?.moveTaskToBack(true)
        } else {
            showToast(msg)
        }
    }

    val isDriverMode = profile.accountMode == AccountMode.DRIVER
    val assignedPlate = session.assignedTruckPlate.ifBlank { profile.defaultPlate }
    val currentRoleTag = if (isDriverMode) "DRIVER" else "COMPANY"
    val visibleDestinations = remember(isDriverMode) {
        if (isDriverMode) {
            listOf(AppDestination.PAINEL, AppDestination.DESPESAS, AppDestination.MANUTENCAO)
        } else {
            AppDestination.entries.toList()
        }
    }

    fun canMutateEntry(createdByRole: String): Boolean =
        !isDriverMode || createdByRole.equals("DRIVER", ignoreCase = true)

    fun blockIfDriver(actionName: String): Boolean {
        if (isDriverMode) {
            showToast("Acesso restrito: somente a empresa pode $actionName.")
            return true
        }
        return false
    }

    LaunchedEffect(profile.accountMode, session.assignedTruckPlate, profile.defaultPlate, language) {
        viewModel.setAccountContext(
            mode = profile.accountMode,
            assignedPlate = session.assignedTruckPlate.ifBlank { profile.defaultPlate }
        )
        QuickEntryWidgetProvider.updateAll(context)
    }

    LaunchedEffect(isDriverMode) {
        if (isDriverMode && currentTab !in visibleDestinations) {
            currentTab = AppDestination.PAINEL
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val (json, summary) = backupManager.exportFullBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Não foi possível gravar o arquivo selecionado.")
                    }
                    summary
                }
                result.onSuccess { summary ->
                    val now = System.currentTimeMillis()
                    preferences.setLastLocalBackupMillis(now)
                    lastLocalBackupMillis = now
                    showToast("Backup salvo: ${summary.toShortText()}")
                }.onFailure { err ->
                    showToast("Erro ao salvar backup: ${err.message ?: "falha"}")
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val jsonText = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull()
                }
                if (jsonText.isNullOrBlank()) {
                    showToast("Não foi possível ler o arquivo de backup.")
                    return@launch
                }
                backupManager.importFullBackupJson(jsonText)
                    .onSuccess { summary ->
                        val now = System.currentTimeMillis()
                        preferences.setLastLocalBackupMillis(now)
                        lastLocalBackupMillis = now
                        showToast("Backup restaurado: ${summary.toShortText()}")
                    }
                    .onFailure { err ->
                        showToast("Arquivo inválido: ${err.message ?: "falha ao restaurar"}")
                    }
            }
        }
    }

    fun launchShareTruckIntent(payload: ShareTruckAccessPayload) {
        val truck = payload.truck
        val passLine = when {
            !payload.plainPassword.isNullOrBlank() -> "Senha: ${payload.plainPassword}"
            truck.driverLogin.isNotBlank() -> "Senha: (definida pela empresa)"
            else -> ""
        }
        val text = buildString {
            appendLine("Acesso ao Veículo — Acerto de Viagem")
            if (payload.companyName.isNotBlank()) appendLine("Empresa: ${payload.companyName}")
            appendLine("Veículo: ${truck.name}")
            appendLine("Placa: ${truck.plate.uppercase()}")
            if (truck.driverLogin.isNotBlank()) {
                appendLine("Login do Motorista: ${truck.driverLogin}")
                if (passLine.isNotBlank()) appendLine(passLine)
                appendLine()
                appendLine("No app Acerto de Viagem, escolha o perfil Motorista, conecte sua conta Google para nuvem e entre com o login e senha acima.")
            }
        }.trim()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Acesso ${truck.plate.uppercase()} — Acerto de Viagem")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Compartilhar acesso do veículo"))
    }

    fun canAddMoreTrucks(): Boolean {
        return when (profile.accountMode) {
            AccountMode.COMPANY -> true
            AccountMode.TRUCKER -> state.trucks.isEmpty()
            AccountMode.DRIVER -> false
            AccountMode.UNSET -> state.trucks.isEmpty()
        }
    }

    fun openNewTruckForm(returnToProfile: Boolean = false) {
        if (!canAddMoreTrucks()) {
            val msg = if (profile.accountMode == AccountMode.TRUCKER) {
                "Perfil Caminhoneiro permite cadastrar apenas 1 veículo."
            } else {
                "O veículo do Motorista é disponibilizado pela empresa."
            }
            showToast(msg)
            return
        }
        activeSheet = ActiveSheet.TruckForm(returnToProfile = returnToProfile)
    }

    // Mandatory Login / Registration Gate before opening the app
    if (!session.isAuthenticated) {
        AuthGateScreen(
            initialMode = profile.accountMode,
            isGoogleSignedIn = firebaseUser != null,
            googleEmail = firebaseUser?.email,
            isBusy = authBusy,
            errorMessage = authError,
            statusMessage = authStatus,
            onClearMessages = {
                authError = null
                authStatus = null
            },
            onGoogleSignedIn = { user ->
                firebaseUser = user
                authError = null
                authStatus = "Conta Google conectada: ${user.email ?: "pronto para nuvem"}"
            },
            onGoogleError = { msg ->
                authError = msg
            },
            onRegisterSubmit = { mode, login, password, displayName, companyName ->
                authBusy = true
                authError = null
                authStatus = null
                val result = preferences.registerAccount(
                    login = login,
                    password = password,
                    accountMode = mode,
                    displayName = displayName,
                    companyName = companyName
                )
                authBusy = false
                result.onSuccess { acc ->
                    preferences.saveSession(
                        login = acc.login,
                        accountMode = acc.accountMode
                    )
                    val freshProfile = com.example.data.local.UserProfile(
                        name = acc.displayName,
                        company = acc.companyName,
                        defaultCommissionPercent = if (acc.accountMode == AccountMode.TRUCKER) 0.0 else profile.defaultCommissionPercent,
                        defaultPlate = "",
                        accountMode = acc.accountMode
                    )
                    preferences.saveProfile(freshProfile)
                    session = preferences.getSession()
                    profile = freshProfile
                    onSessionScopeChanged()
                    viewModel.setAccountContext(acc.accountMode, "")
                    isUnlocked = !security.pinEnabled
                    showToast("Conta criada! Bem-vindo.")
                }.onFailure { err ->
                    authError = err.message ?: "Não foi possível criar a conta."
                }
            },
            onLoginSubmit = { mode, login, password ->
                authBusy = true
                authError = null
                authStatus = null
                scope.launch {
                    if (mode == AccountMode.DRIVER) {
                        val accessHash = CredentialHasher.driverAccessHash(login, password)
                        // 1) Try local Room DB first
                        var truck = viewModel.findTruckByDriverCredentials(login, accessHash)
                        // 2) If not local and signed into Google, fetch from Firestore sharedVehicles
                        if (truck == null && firebaseUser != null) {
                            val remoteResult = cloudSyncRepo.joinAndFetchSharedVehicle(login, accessHash)
                            remoteResult.onSuccess { remote ->
                                val parsedTruck = runCatching {
                                    val obj = JSONObject(remote.truckPayloadJson)
                                    val truckJson = obj.optJSONObject("truck") ?: obj
                                    backupManager.jsonToTruck(truckJson)
                                }.getOrElse {
                                    TruckEntity(
                                        name = remote.model.ifBlank { remote.plate },
                                        plate = remote.plate,
                                        brand = remote.companyName.ifBlank { "Empresa" },
                                        year = 2024,
                                        currentOdometerKm = 0L,
                                        axleCount = remote.axleCount.coerceIn(2, 9),
                                        driverLogin = remote.driverLogin,
                                        driverPasswordHash = remote.accessCodeHash,
                                        cloudShareId = remote.shareId
                                    )
                                }
                                truck = viewModel.upsertSharedTruckAndSelect(
                                    parsedTruck.copy(
                                        driverLogin = remote.driverLogin,
                                        driverPasswordHash = remote.accessCodeHash,
                                        cloudShareId = remote.shareId
                                    )
                                )
                            }.onFailure { err ->
                                authError = err.message ?: "Não foi possível localizar o veículo na nuvem."
                            }
                        }
                        authBusy = false
                        val matchedTruck = truck
                        if (matchedTruck != null) {
                            val updatedProfile = profile.copy(
                                accountMode = AccountMode.DRIVER,
                                defaultPlate = matchedTruck.plate.uppercase(),
                                name = matchedTruck.driverName.ifBlank { login }
                            )
                            preferences.saveProfile(updatedProfile)
                            preferences.saveSession(
                                login = login,
                                accountMode = AccountMode.DRIVER,
                                assignedTruckPlate = matchedTruck.plate.uppercase(),
                                cloudShareId = matchedTruck.cloudShareId
                            )
                            profile = updatedProfile
                            session = preferences.getSession()
                            onSessionScopeChanged()
                            viewModel.setAccountContext(AccountMode.DRIVER, matchedTruck.plate.uppercase())
                            viewModel.selectTruck(matchedTruck.id)
                            isUnlocked = !security.pinEnabled
                            showToast("Veículo ${matchedTruck.plate.uppercase()} carregado!")
                        } else if (authError == null) {
                            authError = if (firebaseUser == null) {
                                "Login não encontrado neste aparelho. Conecte o Google acima para buscar o veículo da empresa na nuvem."
                            } else {
                                "Login ou senha incorretos para o veículo."
                            }
                        }
                    } else {
                        val acc = preferences.authenticateLocalAccount(login, password, expectedMode = mode)
                        authBusy = false
                        if (acc != null) {
                            preferences.saveSession(
                                login = acc.login,
                                accountMode = acc.accountMode
                            )
                            val updatedProfile = profile.copy(
                                accountMode = acc.accountMode,
                                name = acc.displayName.ifBlank { if (acc.accountMode == AccountMode.TRUCKER) acc.login else profile.name },
                                company = if (acc.accountMode == AccountMode.TRUCKER) acc.companyName else acc.companyName.ifBlank { profile.company },
                                defaultPlate = if (acc.accountMode == AccountMode.TRUCKER) "" else profile.defaultPlate
                            )
                            preferences.saveProfile(updatedProfile)
                            profile = updatedProfile
                            session = preferences.getSession()
                            onSessionScopeChanged()
                            viewModel.setAccountContext(acc.accountMode, "")
                            isUnlocked = !security.pinEnabled
                        } else {
                            authError = if (!preferences.hasAnyAccountForMode(mode)) {
                                "Nenhuma conta cadastrada para este perfil. Use a aba Cadastrar."
                            } else {
                                "Login ou senha incorretos."
                            }
                        }
                    }
                }
            }
        )
        return
    }

    LaunchedEffect(language) {
        viewModel.setLanguage(language)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderNotificationHelper.syncAndNotifyIfDue(context, state.reminders, state.trucks)
            ReminderNotificationHelper.scheduleDailyCheck(context)
        }
    }

    LaunchedEffect(state.trucks, profile.defaultPlate) {
        if (!appliedInitialPlate && state.trucks.isNotEmpty()) {
            if (profile.defaultPlate.isNotBlank()) {
                val match = state.trucks.firstOrNull {
                    it.plate.equals(profile.defaultPlate, ignoreCase = true)
                }
                if (match != null) {
                    viewModel.selectTruck(match.id)
                }
            }
            appliedInitialPlate = true
        }
    }

    LaunchedEffect(isUnlocked, profile.accountMode, state.trucks) {
        if (isUnlocked && profile.accountMode != AccountMode.UNSET && !askedStartupPlate && state.trucks.isNotEmpty()) {
            showStartupPlateDialog = true
            askedStartupPlate = true
        }
    }

    LaunchedEffect(isUnlocked, state.trucks.isNotEmpty()) {
        if (isUnlocked && state.trucks.isNotEmpty() && !askedNotificationPermission) {
            askedNotificationPermission = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !ReminderNotificationHelper.hasNotificationPermission(context)
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(isUnlocked, state.reminders, state.trucks, language) {
        if (isUnlocked && state.trucks.isNotEmpty()) {
            ReminderNotificationHelper.ensureChannel(context)
            ReminderNotificationHelper.scheduleDailyCheck(context)
            ReminderNotificationHelper.syncAndNotifyIfDue(context, state.reminders, state.trucks)
        }
    }

    LaunchedEffect(pendingWidgetAction, isUnlocked, state.isLoading, profile.accountMode) {
        val action = pendingWidgetAction ?: return@LaunchedEffect
        if (!isUnlocked || state.isLoading || profile.accountMode == AccountMode.UNSET) {
            return@LaunchedEffect
        }
        askedStartupPlate = true
        showStartupPlateDialog = false
        currentTab = AppDestination.PAINEL
        val targetTruckId = state.selectedTruckId
        val activeTripId = (if (targetTruckId != null) {
            state.tripSummaries.firstOrNull {
                it.trip.truckId == targetTruckId && it.trip.status == com.example.data.local.TripStatus.EM_ANDAMENTO
            }
        } else {
            state.tripSummaries.firstOrNull {
                it.trip.status == com.example.data.local.TripStatus.EM_ANDAMENTO
            }
        })?.trip?.id
        when (action) {
            QuickEntryWidgetProvider.ACTION_NEW_FUELING -> {
                if (state.trucks.isEmpty()) {
                    returnHomeAfterWidgetSave = false
                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                } else {
                    returnHomeAfterWidgetSave = true
                    activeSheet = ActiveSheet.ExpenseForm(
                        tripId = activeTripId,
                        initialCategory = ExpenseCategory.COMBUSTIVEL,
                        isFueling = true
                    )
                }
            }
            QuickEntryWidgetProvider.ACTION_NEW_EXPENSE -> {
                if (state.trucks.isEmpty()) {
                    returnHomeAfterWidgetSave = false
                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                } else {
                    returnHomeAfterWidgetSave = true
                    activeSheet = ActiveSheet.ExpenseForm(tripId = activeTripId)
                }
            }
            QuickEntryWidgetProvider.ACTION_NEW_MAINTENANCE -> {
                if (state.trucks.isEmpty()) {
                    returnHomeAfterWidgetSave = false
                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                } else {
                    returnHomeAfterWidgetSave = true
                    activeSheet = ActiveSheet.ServiceForm(tripId = activeTripId)
                }
            }
            QuickEntryWidgetProvider.ACTION_NEW_TRIP -> {
                if (!blockIfDriver("criar fretes")) {
                    if (state.trucks.isEmpty()) {
                        returnHomeAfterWidgetSave = false
                        openNewTruckForm()
                    } else {
                        returnHomeAfterWidgetSave = true
                        activeSheet = ActiveSheet.TripForm()
                    }
                } else {
                    returnHomeAfterWidgetSave = false
                }
            }
        }
        onWidgetActionConsumed()
    }

    fun requireTruckOrOpenForm(action: () -> Unit) {
        if (state.trucks.isEmpty()) {
            openNewTruckForm()
            showToast(
                AppLocale.tr(
                    language,
                    "Cadastre um caminhão primeiro.",
                    "Register a truck first.",
                    "Registra un camión primero."
                )
            )
        } else {
            action()
        }
    }

    fun defaultActiveTripId(): Int? {
        val targetTruckId = state.selectedTruckId
        return state.allTrips.firstOrNull { trip ->
            trip.status == com.example.data.local.TripStatus.EM_ANDAMENTO &&
                (targetTruckId == null || trip.truckId == targetTruckId)
        }?.id
    }

    fun shareTrip(summary: TripFinancialSummary) {
        val text = viewModel.buildShareableTripText(summary, language)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                "${summary.trip.origin} → ${summary.trip.destination}"
            )
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(
                intent,
                AppLocale.tr(language, "Compartilhar Viagem", "Share Trip", "Compartir Viaje")
            )
        )
    }

    fun shareReport() {
        val text = viewModel.buildShareableReportText(language)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                AppLocale.tr(
                    language,
                    "Relatório Financeiro — Acerto de Viagem",
                    "Financial Report — Acerto de Viagem",
                    "Informe Financiero — Acerto de Viagem"
                )
            )
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(
                intent,
                AppLocale.tr(language, "Compartilhar Relatório", "Share Report", "Compartir Informe")
            )
        )
    }

    // Back from secondary tab returns to Painel
    BackHandler(enabled = currentTab != AppDestination.PAINEL && !drawerState.isOpen) {
        currentTab = AppDestination.PAINEL
    }
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    CompositionLocalProvider(LocalAppLanguage provides language) {
    key(firebaseUser?.uid ?: "local_session") {
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isUnlocked,
        drawerContent = {
            SettingsDrawerSheet(
                profile = profile,
                security = security,
                language = language,
                telemetryEnabled = telemetryEnabled,
                customCategoriesCount = state.customExpenseCategories.size,
                customMaintenanceCategoriesCount = state.customMaintenanceCategories.size,
                savedPlacesCount = state.savedPlaces.size,
                savedFuelTypesCount = state.savedFuelTypes.size,
                savedRoutesCount = state.savedRoutes.size,
                savedClientsCount = state.savedClients.size,
                savedCargoTypesCount = state.savedCargoTypes.size,
                onEditCategories = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.CATEGORIES
                },
                onEditMaintenanceCategories = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.MAINTENANCE_CATEGORIES
                },
                onEditSavedPlaces = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.SAVED_PLACES
                },
                onEditSavedFuelTypes = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.FUEL_TYPES
                },
                onEditSavedRoutes = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.ROUTES
                },
                onEditSavedClients = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.CLIENTS
                },
                onEditSavedCargoTypes = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.CARGO_TYPES
                },
                onOpenProfile = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.PROFILE
                },
                onOpenTelemetry = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.TELEMETRY
                },
                onOpenSecurity = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.SECURITY
                },
                onOpenLanguage = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.LANGUAGE
                },
                onSaveDataNow = {
                    scope.launch { drawerState.close() }
                    scope.launch {
                        val (_, summary) = backupManager.exportFullBackupJson()
                        val now = System.currentTimeMillis()
                        preferences.setLastLocalBackupMillis(now)
                        lastLocalBackupMillis = now
                        showToast("Dados salvos: ${summary.toShortText()}")
                    }
                },
                onOpenCloudSync = {
                    scope.launch { drawerState.close() }
                    cloudStatusMsg = null
                    activeSettingsDialog = SettingsDialog.CLOUD_SYNC
                },
                onOpenBackup = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.BACKUP
                },
                cloudSyncStatus = if (lastCloudSyncMillis > 0L) {
                    "Última: ${formatDate(lastCloudSyncMillis)}"
                } else if (firebaseUser != null) {
                    "Conectado: ${firebaseUser?.email.orEmpty()}"
                } else {
                    ""
                },
                backupStatus = if (lastLocalBackupMillis > 0L) {
                    "Último: ${formatDate(lastLocalBackupMillis)}"
                } else {
                    ""
                },
                onExitApp = {
                    scope.launch { drawerState.close() }
                    activeSettingsDialog = SettingsDialog.EXIT
                }
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_settings_drawer_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.secondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalShipping,
                                            contentDescription = "Abrir configurações",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = "Acerto de Viagem",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Storage,
                                            contentDescription = null,
                                            tint = FrotaTheme.extra.profit,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = tr("Salvo no dispositivo", "Saved on device", "Guardado en el dispositivo"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkTheme) {
                                    tr("Ativar tema claro", "Switch to light theme", "Activar tema claro")
                                } else {
                                    tr("Ativar modo noturno", "Switch to dark theme", "Activar modo oscuro")
                                }
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            visibleDestinations.forEach { dest ->
                                val selected = currentTab == dest
                                val iconColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                                val labelColor = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (dest == AppDestination.PNEUS) {
                                                activeTireMode = TirePanelMode.PNEUS
                                            }
                                            currentTab = dest
                                        }
                                        .padding(vertical = 4.dp)
                                        .testTag(dest.testTag),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                                else androidx.compose.ui.graphics.Color.Transparent
                                            )
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label(language),
                                            tint = iconColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = dest.shortLabel(language),
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = labelColor,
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
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(0.2f))
                        visibleDestinations.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (dest == AppDestination.PNEUS) {
                                        activeTireMode = TirePanelMode.PNEUS
                                    }
                                    currentTab = dest
                                },
                                icon = {
                                    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
                                    Icon(iconVector, contentDescription = dest.label(language))
                                },
                                label = { Text(dest.label(language)) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)

                    when (currentTab) {
                        AppDestination.PAINEL -> {
                            DashboardScreen(
                                state = state,
                                isDriverMode = isDriverMode,
                                onSelectTruck = viewModel::selectTruck,
                                onAddTruck = {
                                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                                },
                                onAddTrip = {
                                    if (!blockIfDriver("criar fretes")) {
                                        requireTruckOrOpenForm { activeSheet = ActiveSheet.TripForm() }
                                    }
                                },
                                onAddExpense = {
                                    requireTruckOrOpenForm {
                                        activeSheet = ActiveSheet.ExpenseForm(tripId = defaultActiveTripId())
                                    }
                                },
                                onAddFueling = {
                                    requireTruckOrOpenForm {
                                        activeSheet = ActiveSheet.ExpenseForm(
                                            tripId = defaultActiveTripId(),
                                            initialCategory = ExpenseCategory.COMBUSTIVEL,
                                            isFueling = true
                                        )
                                    }
                                },
                                onEditExpense = { exp ->
                                    if (!canMutateEntry(exp.createdByRole)) {
                                        showToast("Acesso restrito: somente a empresa pode editar este lançamento.")
                                    } else {
                                        activeSheet = ActiveSheet.ExpenseForm(existing = exp, tripId = exp.tripId)
                                    }
                                },
                                onDeleteExpense = { exp ->
                                    if (!blockIfDriver("apagar lançamentos")) {
                                        deleteConfirmation = DeleteConfirmation.Expense(exp)
                                    }
                                },
                                onRevertExpenseToReminder = { exp ->
                                    if (!blockIfDriver("alterar lembretes")) {
                                        viewModel.revertExpenseToReminder(exp)
                                        showToast("Despesa voltou para Lembretes!")
                                    }
                                },
                                onRevertIncomeToReminder = { inc ->
                                    if (!blockIfDriver("alterar rendas")) {
                                        viewModel.revertIncomeToReminder(inc)
                                        showToast("Renda voltou para Lembretes!")
                                    }
                                },
                                onAddMaintenance = {
                                    requireTruckOrOpenForm {
                                        activeSheet = ActiveSheet.ServiceForm(tripId = defaultActiveTripId())
                                    }
                                },
                                onEditMaintenance = { rec ->
                                    if (!canMutateEntry(rec.createdByRole)) {
                                        showToast("Acesso restrito: somente a empresa pode editar esta manutenção.")
                                    } else {
                                        activeSheet = ActiveSheet.ServiceForm(existing = rec, tripId = rec.tripId)
                                    }
                                },
                                onDeleteMaintenance = { rec ->
                                    if (!blockIfDriver("apagar manutenções")) {
                                        deleteConfirmation = DeleteConfirmation.Record(rec)
                                    }
                                },
                                onRevertMaintenanceToReminder = { rec ->
                                    if (!blockIfDriver("alterar lembretes")) {
                                        viewModel.revertMaintenanceToReminder(rec)
                                        showToast("Manutenção voltou para Lembretes!")
                                    }
                                },
                                onOpenTripDetail = { ts -> activeSheet = ActiveSheet.TripDetail(ts.trip.id) },
                                onToggleAdvance = { trip ->
                                    if (!blockIfDriver("alterar pagamentos de frete")) {
                                        viewModel.toggleAdvanceReceived(trip)
                                        showToast(if (!trip.advanceReceived) "Adiantamento marcado como recebido!" else "Adiantamento marcado como pendente.")
                                    }
                                },
                                onToggleBalance = { trip ->
                                    if (!blockIfDriver("alterar pagamentos de frete")) {
                                        viewModel.toggleBalanceReceived(trip)
                                        showToast(if (!trip.balanceReceived) "Saldo quitado!" else "Saldo marcado como pendente.")
                                    }
                                },
                                onEditPayment = { trip ->
                                    if (!blockIfDriver("editar pagamentos de frete")) {
                                        activeSheet = ActiveSheet.PaymentForm(trip = trip)
                                    }
                                },
                                onEditPrimaryFreight = { trip ->
                                    if (!blockIfDriver("editar fretes")) {
                                        activeSheet = ActiveSheet.TripForm(existing = trip)
                                    }
                                },
                                onToggleDirection = { trip ->
                                    if (!blockIfDriver("editar fretes")) {
                                        viewModel.toggleTripDirection(trip)
                                        val nextLabel = if (trip.direction == com.example.data.local.FreightDirection.IDA) "Volta" else "Ida"
                                        showToast("Frete alterado para $nextLabel.")
                                    }
                                },
                                onAddExtraFreight = { ts ->
                                    if (!blockIfDriver("criar fretes")) {
                                        val lastFreight = ts.extraFreights.lastOrNull()
                                        val lastDest = lastFreight?.destination ?: ts.trip.destination
                                        val lastDir = lastFreight?.direction ?: ts.trip.direction
                                        val nextDir = if (lastDir == com.example.data.local.FreightDirection.IDA) {
                                            com.example.data.local.FreightDirection.VOLTA
                                        } else {
                                            com.example.data.local.FreightDirection.IDA
                                        }
                                        activeSheet = ActiveSheet.ExtraFreightForm(
                                            tripId = ts.trip.id,
                                            tripRouteLabel = "${ts.trip.origin} → ${ts.trip.destination}",
                                            suggestedOrigin = lastDest,
                                            suggestedDirection = nextDir
                                        )
                                    }
                                },
                                onEditExtraFreight = { ts, ef ->
                                    if (!blockIfDriver("editar fretes")) {
                                        activeSheet = ActiveSheet.ExtraFreightForm(
                                            tripId = ts.trip.id,
                                            tripRouteLabel = "${ts.trip.origin} → ${ts.trip.destination}",
                                            existing = ef
                                        )
                                    }
                                },
                                onDeleteExtraFreight = { ef ->
                                    if (!blockIfDriver("apagar fretes")) {
                                        deleteConfirmation = DeleteConfirmation.ExtraFreight(ef)
                                    }
                                },
                                onToggleExtraAdvance = { ef ->
                                    if (!blockIfDriver("alterar pagamentos de frete")) {
                                        viewModel.toggleFreightAdvanceReceived(ef)
                                        showToast(if (!ef.advanceReceived) "Adiantamento recebido!" else "Adiantamento pendente.")
                                    }
                                },
                                onToggleExtraBalance = { ef ->
                                    if (!blockIfDriver("alterar pagamentos de frete")) {
                                        viewModel.toggleFreightBalanceReceived(ef)
                                        showToast(if (!ef.balanceReceived) "Saldo quitado!" else "Saldo pendente.")
                                    }
                                },
                                onEditExtraPayment = { ef ->
                                    if (!blockIfDriver("editar pagamentos de frete")) {
                                        activeSheet = ActiveSheet.ExtraFreightPaymentForm(freight = ef)
                                    }
                                },
                                onToggleExtraDirection = { ef ->
                                    if (!blockIfDriver("editar fretes")) {
                                        viewModel.toggleFreightDirection(ef)
                                        val nextLabel = if (ef.direction == com.example.data.local.FreightDirection.IDA) "Volta" else "Ida"
                                        showToast("Frete alterado para $nextLabel.")
                                    }
                                },
                                onCloseTrip = { ts ->
                                    if (!blockIfDriver("fechar viagens")) {
                                        activeSheet = ActiveSheet.CompleteTripForm(summary = ts)
                                    }
                                },
                                onDeleteTrip = { ts ->
                                    if (!blockIfDriver("excluir viagens")) {
                                        deleteConfirmation = DeleteConfirmation.Trip(ts.trip)
                                    }
                                },
                                onOpenReminders = {
                                    currentTab = AppDestination.LEMBRETES
                                },
                                modifier = contentModifier
                            )
                        }
                        AppDestination.DESPESAS -> {
                            TripsExpensesScreen(
                                state = state,
                                isDriverMode = isDriverMode,
                                onSelectTruck = viewModel::selectTruck,
                                onAddTruck = {
                                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                                },
                                onAddTrip = {
                                    if (!blockIfDriver("criar fretes")) {
                                        requireTruckOrOpenForm { activeSheet = ActiveSheet.TripForm() }
                                    }
                                },
                                onAddExpense = {
                                    requireTruckOrOpenForm {
                                        activeSheet = ActiveSheet.ExpenseForm(tripId = defaultActiveTripId())
                                    }
                                },
                                onAddFueling = {
                                    requireTruckOrOpenForm {
                                        activeSheet = ActiveSheet.ExpenseForm(
                                            tripId = defaultActiveTripId(),
                                            initialCategory = ExpenseCategory.COMBUSTIVEL,
                                            isFueling = true
                                        )
                                    }
                                },
                                onAddMaintenance = {
                                    requireTruckOrOpenForm {
                                        activeSheet = ActiveSheet.ServiceForm(tripId = defaultActiveTripId())
                                    }
                                },
                                onOpenTripDetail = { ts -> activeSheet = ActiveSheet.TripDetail(ts.trip.id) },
                                onEditExpense = { exp ->
                                    if (!canMutateEntry(exp.createdByRole)) {
                                        showToast("Acesso restrito: somente a empresa pode editar este lançamento.")
                                    } else {
                                        activeSheet = ActiveSheet.ExpenseForm(existing = exp)
                                    }
                                },
                                onDeleteExpense = { exp ->
                                    if (!blockIfDriver("apagar lançamentos")) {
                                        deleteConfirmation = DeleteConfirmation.Expense(exp)
                                    }
                                },
                                onRevertExpenseToReminder = { exp ->
                                    if (!blockIfDriver("alterar lembretes")) {
                                        viewModel.revertExpenseToReminder(exp)
                                        showToast("Despesa voltou para Lembretes!")
                                    }
                                },
                                onDeleteMaintenance = { rec ->
                                    if (!blockIfDriver("apagar manutenções")) {
                                        deleteConfirmation = DeleteConfirmation.Record(rec)
                                    }
                                },
                                onAddCustomCategory = { name ->
                                    if (!blockIfDriver("gerenciar categorias")) {
                                        viewModel.saveCustomExpenseCategory(name)
                                        showToast("Categoria \"$name\" criada!")
                                    }
                                },
                                onUpdateCustomCategory = { cat, newName ->
                                    if (!blockIfDriver("gerenciar categorias")) {
                                        viewModel.updateCustomExpenseCategory(cat, newName)
                                        showToast("Categoria atualizada!")
                                    }
                                },
                                onDeleteCustomCategory = { cat ->
                                    if (!blockIfDriver("gerenciar categorias")) {
                                        viewModel.deleteCustomExpenseCategory(cat)
                                        showToast("Categoria removida.")
                                    }
                                },
                                modifier = contentModifier
                            )
                        }
                        AppDestination.MANUTENCAO -> {
                            MaintenanceScreen(
                                state = state,
                                isDriverMode = isDriverMode,
                                onSelectTruck = viewModel::selectTruck,
                                onAddTruck = {
                                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                                },
                                onAddPlan = {
                                    if (!blockIfDriver("criar planos preventivos")) {
                                        requireTruckOrOpenForm { activeSheet = ActiveSheet.PlanForm() }
                                    }
                                },
                                onEditPlan = { plan ->
                                    if (!blockIfDriver("editar planos preventivos")) {
                                        activeSheet = ActiveSheet.PlanForm(existing = plan)
                                    }
                                },
                                onDeletePlan = { plan ->
                                    if (!blockIfDriver("apagar planos preventivos")) {
                                        deleteConfirmation = DeleteConfirmation.Plan(plan)
                                    }
                                },
                                onCompletePlan = { plan ->
                                    if (!blockIfDriver("alterar planos preventivos")) {
                                        activeSheet = ActiveSheet.ServiceForm(
                                            planToComplete = plan,
                                            tripId = state.allTrips.firstOrNull {
                                                it.truckId == plan.truckId && it.status == com.example.data.local.TripStatus.EM_ANDAMENTO
                                            }?.id
                                        )
                                    }
                                },
                                onAddService = {
                                    requireTruckOrOpenForm {
                                        activeSheet = ActiveSheet.ServiceForm(tripId = defaultActiveTripId())
                                    }
                                },
                                onEditRecord = { rec ->
                                    if (!canMutateEntry(rec.createdByRole)) {
                                        showToast("Acesso restrito: somente a empresa pode editar esta manutenção.")
                                    } else {
                                        activeSheet = ActiveSheet.ServiceForm(existing = rec, tripId = rec.tripId)
                                    }
                                },
                                onDeleteRecord = { rec ->
                                    if (!blockIfDriver("apagar manutenções")) {
                                        deleteConfirmation = DeleteConfirmation.Record(rec)
                                    }
                                },
                                onRevertMaintenanceToReminder = { rec ->
                                    if (!blockIfDriver("alterar lembretes")) {
                                        viewModel.revertMaintenanceToReminder(rec)
                                        showToast("Manutenção voltou para Lembretes!")
                                    }
                                },
                                onOpenTripDetail = { ts -> activeSheet = ActiveSheet.TripDetail(ts.trip.id) },
                                modifier = contentModifier
                            )
                        }
                        AppDestination.PNEUS -> {
                            TiresScreen(
                                state = state,
                                onAddTruck = {
                                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                                },
                                onUpdateAxleCount = { truckId, count ->
                                    viewModel.updateTruckAxleCount(truckId, count)
                                    showToast("Eixos atualizados para $count!")
                                },
                                onSaveTire = { pos ->
                                    viewModel.saveTirePosition(pos)
                                    val draft = pendingServiceDraft
                                    if (draft != null) {
                                        val actionText = if (pos.actions.isNotEmpty()) {
                                            pos.actions.joinToString(", ") { it.name }
                                        } else {
                                            "Atualização"
                                        }
                                        val summaryLine = "Eixo ${pos.axleIndex + 1} (${pos.slotCode}): $actionText"
                                        val mergedNotes = if (draft.notes.isBlank()) summaryLine else "${draft.notes}\n$summaryLine"
                                        val mergedTitle = draft.title.ifBlank {
                                            "Pneus • Eixo ${pos.axleIndex + 1} (${pos.slotCode})"
                                        }
                                        val updatedDraft = draft.copy(
                                            title = mergedTitle,
                                            notes = mergedNotes,
                                            categoryLabel = "Pneus",
                                            odoText = pos.installedOdometerKm?.takeIf { it > 0L }?.toString() ?: draft.odoText
                                        )
                                        pendingServiceDraft = null
                                        currentTab = serviceReturnTab ?: AppDestination.MANUTENCAO
                                        serviceReturnTab = null
                                        activeSheet = ActiveSheet.ServiceForm(
                                            planToComplete = updatedDraft.planToComplete,
                                            existing = updatedDraft.existingRecord,
                                            truckId = updatedDraft.truckId,
                                            tripId = updatedDraft.tripId,
                                            returnToTripId = updatedDraft.returnToTripId,
                                            draft = updatedDraft
                                        )
                                        showToast("Pneu salvo! Voltando ao serviço.")
                                    } else {
                                        showToast("Pneu salvo!")
                                    }
                                },
                                onSwapTires = { truckId, a1, s1, a2, s2 ->
                                    viewModel.swapTirePositions(truckId, a1, s1, a2, s2)
                                    showToast("Rodízio realizado com sucesso!")
                                },
                                activeMode = activeTireMode,
                                onModeChange = { activeTireMode = it },
                                customTireActions = customTireActions,
                                customWheelActions = customWheelActions,
                                onAddCustomTireAction = { actionName ->
                                    preferences.addCustomTireAction(actionName, brandScope)
                                    customTireActions = preferences.getCustomTireActions(brandScope)
                                    showToast("Serviço \"$actionName\" cadastrado!")
                                },
                                onAddCustomWheelAction = { actionName ->
                                    preferences.addCustomWheelAction(actionName, brandScope)
                                    customWheelActions = preferences.getCustomWheelActions(brandScope)
                                    showToast("Serviço \"$actionName\" cadastrado!")
                                },
                                onSaveWheel = { pos ->
                                    viewModel.saveWheelPosition(pos)
                                    val draft = pendingServiceDraft
                                    if (draft != null) {
                                        val actionText = if (pos.actions.isNotEmpty()) {
                                            pos.actions.joinToString(", ") { it.name }
                                        } else {
                                            "Revisão"
                                        }
                                        val summaryLine = "Roda Eixo ${pos.axleIndex + 1} (${pos.slotCode}): $actionText"
                                        val mergedNotes = if (draft.notes.isBlank()) summaryLine else "${draft.notes}\n$summaryLine"
                                        val mergedTitle = draft.title.ifBlank {
                                            "Revisão de rodas • Eixo ${pos.axleIndex + 1} (${pos.slotCode})"
                                        }
                                        val updatedDraft = draft.copy(
                                            title = mergedTitle,
                                            notes = mergedNotes,
                                            categoryLabel = "Revisão de rodas",
                                            odoText = pos.installedOdometerKm?.takeIf { it > 0L }?.toString() ?: draft.odoText
                                        )
                                        pendingServiceDraft = null
                                        currentTab = serviceReturnTab ?: AppDestination.MANUTENCAO
                                        serviceReturnTab = null
                                        activeSheet = ActiveSheet.ServiceForm(
                                            planToComplete = updatedDraft.planToComplete,
                                            existing = updatedDraft.existingRecord,
                                            truckId = updatedDraft.truckId,
                                            tripId = updatedDraft.tripId,
                                            returnToTripId = updatedDraft.returnToTripId,
                                            draft = updatedDraft
                                        )
                                        showToast("Roda salva! Voltando ao serviço.")
                                    } else {
                                        showToast("Roda salva!")
                                    }
                                },
                                onDeleteWheel = { truckId, axleIndex, slotCode ->
                                    viewModel.deleteWheelPosition(truckId, axleIndex, slotCode)
                                    showToast("Registro da roda excluído!")
                                },
                                serviceReturnMode = pendingServiceDraft != null,
                                onReturnToService = {
                                    val draft = pendingServiceDraft
                                    pendingServiceDraft = null
                                    currentTab = serviceReturnTab ?: AppDestination.MANUTENCAO
                                    serviceReturnTab = null
                                    if (draft != null) {
                                        activeSheet = ActiveSheet.ServiceForm(
                                            planToComplete = draft.planToComplete,
                                            existing = draft.existingRecord,
                                            truckId = draft.truckId,
                                            tripId = draft.tripId,
                                            returnToTripId = draft.returnToTripId,
                                            draft = draft
                                        )
                                    }
                                },
                                onDeleteTire = { truckId, axleIndex, slotCode ->
                                    viewModel.deleteTirePosition(truckId, axleIndex, slotCode)
                                    showToast("Registro do pneu excluído!")
                                },
                                onCreateReminderFromTire = { reminder ->
                                    viewModel.saveReminder(reminder.copy(createdByRole = currentRoleTag))
                                    showToast("Lembrete criado para o pneu!")
                                },
                                modifier = contentModifier
                            )
                        }
                        AppDestination.LEMBRETES -> {
                            RemindersScreen(
                                state = state,
                                isDriverMode = isDriverMode,
                                onSelectTruck = viewModel::selectTruck,
                                onAddTruck = {
                                    if (!blockIfDriver("cadastrar veículos")) openNewTruckForm()
                                },
                                onSaveReminder = { reminder ->
                                    val existing = if (reminder.id != 0) {
                                        state.reminders.firstOrNull { it.id == reminder.id }
                                    } else {
                                        null
                                    }
                                    if (existing != null && !canMutateEntry(existing.createdByRole)) {
                                        showToast("Acesso restrito: somente a empresa pode editar este lembrete.")
                                    } else {
                                        val stamped = reminder.copy(
                                            createdByRole = existing?.createdByRole ?: currentRoleTag
                                        )
                                        viewModel.saveReminder(stamped)
                                        showToast("Lembrete salvo!")
                                    }
                                },
                                onToggleReminder = { reminder ->
                                    if (!canMutateEntry(reminder.createdByRole)) {
                                        showToast("Acesso restrito: somente a empresa pode alterar este lembrete.")
                                    } else {
                                        viewModel.toggleReminderCompleted(reminder)
                                    }
                                },
                                onDeleteReminder = { reminder ->
                                    if (!canMutateEntry(reminder.createdByRole)) {
                                        showToast("Acesso restrito: somente a empresa pode apagar este lembrete.")
                                    } else {
                                        viewModel.deleteReminder(reminder)
                                        showToast("Lembrete removido.")
                                    }
                                },
                                onAddReminderType = { name ->
                                    viewModel.saveSavedReminderType(name)
                                    showToast("Tipo \"$name\" cadastrado!")
                                },
                                modifier = contentModifier
                            )
                        }
                        AppDestination.RELATORIOS -> {
                            ReportsScreen(
                                state = state,
                                isDriverMode = isDriverMode,
                                onSelectTruck = viewModel::selectTruck,
                                onSelectPeriodType = viewModel::selectReportPeriod,
                                onStepPeriod = viewModel::stepPeriod,
                                onShareReport = ::shareReport,
                                onShareTrip = ::shareTrip,
                                onOpenTripDetail = { ts -> activeSheet = ActiveSheet.TripDetail(ts.trip.id) },
                                onAddTrip = {
                                    if (!blockIfDriver("criar fretes")) {
                                        requireTruckOrOpenForm { activeSheet = ActiveSheet.TripForm() }
                                    }
                                },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
    }

    // Active Modal Bottom Sheets & Dialogs
    when (val sheet = activeSheet) {
        is ActiveSheet.TruckForm -> {
            TruckFormSheet(
                existingTruck = sheet.existing,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                showDriverCredentials = profile.accountMode == AccountMode.COMPANY,
                brandOptions = savedBrands,
                onAddBrand = { newBrand ->
                    preferences.addSavedBrand(newBrand, brandScope)
                    savedBrands = preferences.getSavedBrands(brandScope)
                },
                onDismiss = {
                    activeSheet = null
                    if (sheet.returnToProfile) {
                        activeSettingsDialog = SettingsDialog.PROFILE
                    }
                },
                onSave = { truck, _ ->
                    viewModel.saveTruck(truck, false)
                    activeSheet = null
                    if (sheet.returnToProfile) {
                        activeSettingsDialog = SettingsDialog.PROFILE
                    }
                    showToast(
                        if (sheet.existing == null) {
                            AppLocale.tr(language, "Caminhão cadastrado!", "Truck registered!", "¡Camión registrado!")
                        } else {
                            AppLocale.tr(language, "Caminhão atualizado!", "Truck updated!", "¡Camión actualizado!")
                        }
                    )
                },
                onSaveWithDriverPassword = { truck, _, plainPass ->
                    scope.launch {
                        val saved = viewModel.saveTruckDirect(truck, false)
                        activeSheet = null
                        if (sheet.returnToProfile) {
                            activeSettingsDialog = SettingsDialog.PROFILE
                        }
                        if (saved.driverLogin.isNotBlank() && saved.cloudShareId.length == 64) {
                            if (firebaseUser != null) {
                                cloudSyncRepo.publishSharedVehicle(saved, profile.company)
                                    .onSuccess {
                                        val now = System.currentTimeMillis()
                                        preferences.setLastCloudSyncMillis(now)
                                        lastCloudSyncMillis = now
                                        showToast("Caminhão salvo e sincronizado na nuvem!")
                                    }
                                    .onFailure { err ->
                                        showToast("Salvo localmente. Nuvem: ${err.message ?: "falha"}")
                                    }
                            } else {
                                showToast("Caminhão salvo! Conecte o Google em Nuvem para compartilhar.")
                            }
                            if (plainPass != null || sheet.existing == null) {
                                shareTruckPayload = ShareTruckAccessPayload(
                                    truck = saved,
                                    plainPassword = plainPass,
                                    companyName = profile.company
                                )
                            }
                        } else {
                            showToast(
                                if (sheet.existing == null) "Caminhão cadastrado!"
                                else "Caminhão atualizado!"
                            )
                        }
                    }
                }
            )
        }
        is ActiveSheet.OdometerPicker -> {
            AlertDialog(
                onDismissRequest = { activeSheet = null },
                title = { Text("Selecionar caminhão") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sheet.trucks.forEach { t ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { activeSheet = ActiveSheet.OdometerForm(t) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(t.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(formatKm(t.currentOdometerKm), style = MaterialTheme.typography.bodySmall)
                                    }
                                    PlateTag(plate = t.plate)
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = { activeSheet = null }) { Text("Cancelar") } }
            )
        }
        is ActiveSheet.OdometerForm -> {
            OdometerUpdateSheet(
                truck = sheet.truck,
                odometerCheckpoints = state.odometerCheckpoints,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                onDismiss = { activeSheet = null },
                onSave = { km, src ->
                    viewModel.updateOdometer(sheet.truck.id, km, src)
                    activeSheet = null
                    showToast("Odômetro atualizado para ${formatKm(km)}")
                }
            )
        }
        is ActiveSheet.TripForm -> {
            TripFormSheet(
                trucks = state.trucks,
                defaultTruckId = state.selectedTruckId,
                existingTrip = sheet.existing,
                defaultCommissionPercent = 0.0,
                odometerCheckpoints = state.odometerCheckpoints,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                recentOrigins = state.recentOrigins,
                recentDestinations = state.recentDestinations,
                recentClients = state.recentClients,
                recentCargoTypes = state.recentCargoTypes,
                onAddRoute = { name ->
                    viewModel.saveSavedRoute(name)
                    showToast("Rota \"$name\" cadastrada!")
                },
                onAddClient = { name ->
                    viewModel.saveSavedClient(name)
                    showToast("Cliente \"$name\" cadastrado!")
                },
                onAddCargoType = { name ->
                    viewModel.saveSavedCargoType(name)
                    showToast("Carga \"$name\" cadastrada!")
                },
                onDismiss = {
                    returnHomeAfterWidgetSave = false
                    activeSheet = null
                },
                onSave = { trip ->
                    if (!blockIfDriver("salvar fretes")) {
                        viewModel.saveTrip(trip)
                        activeSheet = null
                        finishWidgetSaveIfNeeded(if (sheet.existing == null) "Frete registrado!" else "Viagem atualizada!")
                    } else {
                        returnHomeAfterWidgetSave = false
                        activeSheet = null
                    }
                }
            )
        }
        is ActiveSheet.CompleteTripForm -> {
            CompleteTripSheet(
                summary = sheet.summary,
                odometerCheckpoints = state.odometerCheckpoints,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                onDismiss = { activeSheet = null },
                onConfirm = { endKm, endDate ->
                    if (!blockIfDriver("fechar viagens")) {
                        viewModel.completeTrip(sheet.summary.trip, endKm, endDate)
                        activeSheet = null
                        showToast("Viagem fechada! Relatório atualizado.")
                    } else {
                        activeSheet = null
                    }
                }
            )
        }
        is ActiveSheet.PaymentForm -> {
            TripPaymentSheet(
                trip = sheet.trip,
                onDismiss = {
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                },
                onSave = { adv, advRec, balRec, dueMillis, note ->
                    if (!blockIfDriver("editar pagamentos de frete")) {
                        viewModel.updateTripPayment(sheet.trip, adv, advRec, balRec, dueMillis, note)
                        showToast("Adiantamento e lembrete do saldo salvos!")
                    }
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                }
            )
        }
        is ActiveSheet.ExtraFreightForm -> {
            val parentTruckCommission = state.allTrips
                .firstOrNull { it.id == sheet.tripId }
                ?.let { t -> state.trucks.firstOrNull { it.id == t.truckId }?.defaultCommissionPercent }
                ?: 0.0
            TripFreightFormSheet(
                tripId = sheet.tripId,
                tripRouteLabel = sheet.tripRouteLabel,
                suggestedOrigin = sheet.suggestedOrigin,
                suggestedDirection = sheet.suggestedDirection,
                defaultCommissionPercent = parentTruckCommission,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                recentOrigins = state.recentOrigins,
                recentDestinations = state.recentDestinations,
                recentClients = state.recentClients,
                recentCargoTypes = state.recentCargoTypes,
                existingFreight = sheet.existing,
                onAddRoute = { name ->
                    viewModel.saveSavedRoute(name)
                    showToast("Rota \"$name\" cadastrada!")
                },
                onAddClient = { name ->
                    viewModel.saveSavedClient(name)
                    showToast("Cliente \"$name\" cadastrado!")
                },
                onAddCargoType = { name ->
                    viewModel.saveSavedCargoType(name)
                    showToast("Carga \"$name\" cadastrada!")
                },
                onDismiss = {
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                },
                onSave = { freight ->
                    if (!blockIfDriver("salvar fretes")) {
                        viewModel.saveTripFreight(freight)
                        showToast(if (sheet.existing == null) "Novo frete adicionado à viagem!" else "Frete atualizado!")
                    }
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                }
            )
        }
        is ActiveSheet.ExtraFreightPaymentForm -> {
            ExtraFreightPaymentSheet(
                freight = sheet.freight,
                onDismiss = {
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                },
                onSave = { adv, advRec, balRec, dueMillis, note ->
                    if (!blockIfDriver("editar pagamentos de frete")) {
                        viewModel.updateTripFreightPayment(sheet.freight, adv, advRec, balRec, dueMillis, note)
                        showToast("Adiantamento e lembrete salvos!")
                    }
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                }
            )
        }
        is ActiveSheet.ExpenseForm -> {
            ExpenseFormSheet(
                trucks = state.trucks,
                trips = state.allTrips,
                defaultTruckId = sheet.truckId ?: state.selectedTruckId,
                defaultTripId = sheet.tripId,
                existingExpense = sheet.existing,
                initialCategory = sheet.initialCategory,
                isFueling = sheet.isFueling,
                customCategories = state.customExpenseCategories,
                savedPlaces = state.savedPlaces,
                savedFuelTypes = state.savedFuelTypes,
                odometerCheckpoints = state.odometerCheckpoints,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                recentDescriptions = state.recentExpenseDescriptions,
                expensesForSuggestions = state.filteredExpenses,
                isDriverMode = isDriverMode,
                onAddCustomCategory = { name ->
                    viewModel.saveCustomExpenseCategory(name)
                    showToast("Categoria \"$name\" criada!")
                },
                onUpdateCustomCategory = { cat, newName ->
                    if (!blockIfDriver("gerenciar categorias")) {
                        viewModel.updateCustomExpenseCategory(cat, newName)
                        showToast("Categoria atualizada!")
                    }
                },
                onDeleteCustomCategory = { cat ->
                    if (!blockIfDriver("gerenciar categorias")) {
                        viewModel.deleteCustomExpenseCategory(cat)
                        showToast("Categoria removida.")
                    }
                },
                onAddFuelType = { name ->
                    if (!blockIfDriver("gerenciar combustíveis")) {
                        viewModel.saveSavedFuelType(name)
                        showToast("Combustível \"$name\" cadastrado!")
                    }
                },
                onUpdateFuelType = { item, newName ->
                    if (!blockIfDriver("gerenciar combustíveis")) {
                        viewModel.updateSavedFuelType(item, newName)
                        showToast("Combustível atualizado!")
                    }
                },
                onDeleteFuelType = { item ->
                    if (!blockIfDriver("gerenciar combustíveis")) {
                        viewModel.deleteSavedFuelType(item)
                        showToast("Combustível removido.")
                    }
                },
                onSavePlace = { place ->
                    if (!blockIfDriver("gerenciar locais")) {
                        viewModel.saveSavedPlace(place)
                        showToast(if (place.id == 0) "Local cadastrado!" else "Local atualizado!")
                    }
                },
                onDeletePlace = { place ->
                    if (!blockIfDriver("gerenciar locais")) {
                        viewModel.deleteSavedPlace(place)
                        showToast("Local removido.")
                    }
                },
                onDismiss = {
                    returnHomeAfterWidgetSave = false
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                },
                onSave = { exp ->
                    val existingExp = sheet.existing
                    if (existingExp != null && !canMutateEntry(existingExp.createdByRole)) {
                        returnHomeAfterWidgetSave = false
                        showToast("Acesso restrito: somente a empresa pode editar este lançamento.")
                        activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                    } else {
                        val stamped = exp.copy(createdByRole = existingExp?.createdByRole ?: currentRoleTag)
                        viewModel.saveExpense(stamped)
                        val msg = when {
                            existingExp != null && stamped.category == ExpenseCategory.COMBUSTIVEL -> "Abastecimento atualizado!"
                            existingExp != null -> "Despesa atualizada!"
                            sheet.isFueling -> "Abastecimento registrado!"
                            else -> "Despesa lançada!"
                        }
                        activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                        finishWidgetSaveIfNeeded(msg)
                    }
                },
                onDelete = if (isDriverMode) {
                    null
                } else {
                    sheet.existing?.let { existing ->
                        {
                            activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                            deleteConfirmation = DeleteConfirmation.Expense(existing)
                        }
                    }
                }
            )
        }
        is ActiveSheet.PlanForm -> {
            MaintenancePlanSheet(
                trucks = state.trucks,
                defaultTruckId = sheet.returnToServiceDraft?.truckId ?: state.selectedTruckId,
                existingPlan = sheet.existing,
                initialTitle = sheet.initialTitle,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                recentServiceTitles = state.recentServiceTitles,
                onDismiss = {
                    val backDraft = sheet.returnToServiceDraft
                    if (backDraft != null) {
                        activeSheet = ActiveSheet.ServiceForm(
                            planToComplete = backDraft.planToComplete,
                            existing = backDraft.existingRecord,
                            truckId = backDraft.truckId,
                            tripId = backDraft.tripId,
                            returnToTripId = backDraft.returnToTripId,
                            draft = backDraft
                        )
                    } else {
                        activeSheet = null
                    }
                },
                onSave = { plan ->
                    val backDraft = sheet.returnToServiceDraft
                    if (backDraft != null) {
                        if (blockIfDriver(AppLocale.tr(language, "salvar planos preventivos", "save preventive plans", "guardar planes preventivos"))) {
                            activeSheet = ActiveSheet.ServiceForm(
                                planToComplete = backDraft.planToComplete,
                                existing = backDraft.existingRecord,
                                truckId = backDraft.truckId,
                                tripId = backDraft.tripId,
                                returnToTripId = backDraft.returnToTripId,
                                draft = backDraft
                            )
                        } else {
                            val existingPlan = sheet.existing
                            val stamped = plan.copy(createdByRole = existingPlan?.createdByRole ?: currentRoleTag)
                            scope.launch {
                                val savedPlan = viewModel.saveMaintenancePlanDirect(stamped)
                                preferences.addServiceCreatedPlanId(savedPlan.id)
                                pendingCreatedPlanId = savedPlan.id
                                showToast(
                                    AppLocale.tr(
                                        language,
                                        "Plano salvo! Complete o registro de serviço.",
                                        "Plan saved! Complete the service record.",
                                        "¡Plan guardado! Complete el registro del servicio."
                                    )
                                )
                                activeSheet = ActiveSheet.ServiceForm(
                                    planToComplete = savedPlan,
                                    existing = backDraft.existingRecord,
                                    truckId = backDraft.truckId ?: savedPlan.truckId,
                                    tripId = backDraft.tripId,
                                    returnToTripId = backDraft.returnToTripId,
                                    draft = backDraft.copy(
                                        planToComplete = savedPlan,
                                        title = backDraft.title.ifBlank { savedPlan.title },
                                        odoText = backDraft.odoText.ifBlank {
                                            savedPlan.lastDoneKm.takeIf { it > 0L }?.toString().orEmpty()
                                        },
                                        costText = backDraft.costText.ifBlank {
                                            savedPlan.estimatedCost.takeIf { it > 0.0 }?.let { "%.2f".format(it).replace(".", ",") }.orEmpty()
                                        }
                                    )
                                )
                            }
                        }
                    } else {
                        if (!blockIfDriver(AppLocale.tr(language, "salvar planos preventivos", "save preventive plans", "guardar planes preventivos"))) {
                            val existingPlan = sheet.existing
                            val stamped = plan.copy(createdByRole = existingPlan?.createdByRole ?: currentRoleTag)
                            viewModel.saveMaintenancePlan(stamped)
                            showToast(
                                AppLocale.tr(
                                    language,
                                    "Plano preventivo salvo e adicionado aos Lembretes!",
                                    "Preventive plan saved and added to Reminders!",
                                    "¡Plan preventivo guardado y añadido a Recordatorios!"
                                )
                            )
                        }
                        activeSheet = null
                    }
                }
            )
        }
        is ActiveSheet.ServiceForm -> {
            RegisterServiceSheet(
                trucks = state.trucks,
                trips = state.allTrips,
                defaultTruckId = sheet.truckId ?: state.selectedTruckId,
                defaultTripId = sheet.tripId,
                planToComplete = sheet.planToComplete,
                existingRecord = sheet.existing,
                initialDraft = sheet.draft,
                customMaintenanceCategories = state.customMaintenanceCategories,
                savedPlaces = state.savedPlaces,
                odometerCheckpoints = state.odometerCheckpoints,
                lastRecordedOdometerKm = state.lastRecordedOdometerKm,
                recentServiceTitles = state.recentServiceTitles,
                recentWorkshops = state.recentWorkshops,
                isDriverMode = isDriverMode,
                onAddCustomMaintenanceCategory = { name ->
                    if (!blockIfDriver(AppLocale.tr(language, "gerenciar categorias", "manage categories", "gestionar categorías"))) {
                        viewModel.saveCustomMaintenanceCategory(name)
                        showToast(AppLocale.tr(language, "Categoria \"$name\" criada!", "Category \"$name\" created!", "¡Categoría \"$name\" creada!"))
                    }
                },
                onUpdateCustomMaintenanceCategory = { cat, newName ->
                    if (!blockIfDriver(AppLocale.tr(language, "gerenciar categorias", "manage categories", "gestionar categorías"))) {
                        viewModel.updateCustomMaintenanceCategory(cat, newName)
                        showToast(AppLocale.tr(language, "Categoria atualizada!", "Category updated!", "¡Categoría actualizada!"))
                    }
                },
                onDeleteCustomMaintenanceCategory = { cat ->
                    if (!blockIfDriver(AppLocale.tr(language, "gerenciar categorias", "manage categories", "gestionar categorías"))) {
                        viewModel.deleteCustomMaintenanceCategory(cat)
                        showToast(AppLocale.tr(language, "Categoria removida.", "Category removed.", "Categoría eliminada."))
                    }
                },
                onSavePlace = { place ->
                    if (!blockIfDriver(AppLocale.tr(language, "gerenciar locais", "manage places", "gestionar lugares"))) {
                        viewModel.saveSavedPlace(place)
                        showToast(
                            if (place.id == 0) AppLocale.tr(language, "Local cadastrado!", "Place saved!", "¡Lugar registrado!")
                            else AppLocale.tr(language, "Local atualizado!", "Place updated!", "¡Lugar actualizado!")
                        )
                    }
                },
                onDeletePlace = { place ->
                    if (!blockIfDriver(AppLocale.tr(language, "gerenciar locais", "manage places", "gestionar lugares"))) {
                        viewModel.deleteSavedPlace(place)
                        showToast(AppLocale.tr(language, "Local removido.", "Place removed.", "Lugar eliminado."))
                    }
                },
                onOpenTiresForService = if (isDriverMode) {
                    null
                } else {
                    { draft, mode ->
                        val targetTruckId = draft.truckId
                        if (targetTruckId != null && pendingTireWheelSnapshot == null) {
                            scope.launch {
                                val snapshot = viewModel.captureTireWheelSnapshot(targetTruckId)
                                pendingTireWheelSnapshot = targetTruckId to snapshot
                            }
                        }
                        pendingServiceDraft = draft
                        serviceReturnTab = currentTab
                        activeTireMode = mode
                        activeSheet = null
                        currentTab = AppDestination.PNEUS
                        showToast(
                            if (mode == TirePanelMode.RODAS) AppLocale.tr(language, "Registre a roda para voltar ao serviço.", "Log the wheel to return to service.", "Registre la rueda para volver al servicio.")
                            else AppLocale.tr(language, "Registre o pneu para voltar ao serviço.", "Log the tire to return to service.", "Registre el neumático para volver al servicio.")
                        )
                    }
                },
                onOpenPlanForService = if (isDriverMode) {
                    null
                } else {
                    { draft ->
                        val suggestedTitle = draft.title.ifBlank {
                            AppLocale.tr(language, "Troca de Óleo e Filtros", "Oil & Filter Change", "Cambio de Aceite y Filtros")
                        }
                        activeSheet = ActiveSheet.PlanForm(
                            returnToServiceDraft = draft.copy(returnToTripId = sheet.returnToTripId),
                            initialTitle = suggestedTitle
                        )
                        showToast(
                            AppLocale.tr(
                                language,
                                "Cadastre o plano de Óleo e Filtros para continuar.",
                                "Save the Oil & Filters plan to continue.",
                                "Registre el plan de Aceite y Filtros para continuar."
                            )
                        )
                    }
                },
                onDismiss = {
                    returnHomeAfterWidgetSave = false
                    rollbackPendingTireWheelChanges()
                    val orphanPlanId = pendingCreatedPlanId
                    if (orphanPlanId != null) {
                        viewModel.deleteMaintenancePlanById(orphanPlanId)
                        preferences.removeServiceCreatedPlanId(orphanPlanId)
                        pendingCreatedPlanId = null
                    }
                    pendingServiceDraft = null
                    serviceReturnTab = null
                    activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                },
                onSave = { rec, planToReset, logExp ->
                    pendingTireWheelSnapshot = null
                    pendingCreatedPlanId = null
                    pendingServiceDraft = null
                    serviceReturnTab = null
                    val existingRec = sheet.existing
                    if (existingRec != null) {
                        if (!canMutateEntry(existingRec.createdByRole)) {
                            returnHomeAfterWidgetSave = false
                            showToast(AppLocale.tr(language, "Acesso restrito: somente a empresa pode editar esta manutenção.", "Restricted: only the company can edit this maintenance.", "Acceso restringido: solo la empresa puede editar este mantenimiento."))
                            activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                        } else {
                            val stamped = rec.copy(createdByRole = existingRec.createdByRole)
                            viewModel.updateMaintenanceRecord(stamped)
                            activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                            finishWidgetSaveIfNeeded(AppLocale.tr(language, "Manutenção atualizada!", "Maintenance updated!", "¡Mantenimiento actualizado!"))
                        }
                    } else {
                        val stamped = rec.copy(createdByRole = currentRoleTag)
                        viewModel.registerMaintenanceService(stamped, planToReset, logExp)
                        activeSheet = sheet.returnToTripId?.let { ActiveSheet.TripDetail(it) }
                        finishWidgetSaveIfNeeded(
                            if (stamped.tripId != null) AppLocale.tr(language, "Manutenção vinculada à viagem!", "Maintenance linked to trip!", "¡Mantenimiento vinculado al viaje!")
                            else AppLocale.tr(language, "Serviço registrado!", "Service logged!", "¡Servicio registrado!")
                        )
                    }
                }
            )
        }
        is ActiveSheet.TripDetail -> {
            val tripSummary: TripFinancialSummary? = state.tripSummaries.firstOrNull { it.trip.id == sheet.tripId }
            if (tripSummary == null) {
                activeSheet = null
            } else {
                val truckPlans = state.maintenanceStatuses.filter { it.plan.truckId == tripSummary.trip.truckId }
                TripDetailSheet(
                    summary = tripSummary,
                    truckPlans = truckPlans,
                    isDriverMode = isDriverMode,
                    onDismiss = { activeSheet = null },
                    onEdit = {
                        if (!blockIfDriver("editar fretes")) {
                            activeSheet = ActiveSheet.TripForm(existing = tripSummary.trip)
                        }
                    },
                    onComplete = {
                        if (!blockIfDriver("fechar viagens")) {
                            activeSheet = ActiveSheet.CompleteTripForm(summary = tripSummary)
                        }
                    },
                    onAddExpense = {
                        activeSheet = ActiveSheet.ExpenseForm(
                            tripId = tripSummary.trip.id,
                            returnToTripId = tripSummary.trip.id
                        )
                    },
                    onEditExpense = { exp ->
                        if (!canMutateEntry(exp.createdByRole)) {
                            showToast("Acesso restrito: somente a empresa pode editar este lançamento.")
                        } else {
                            activeSheet = ActiveSheet.ExpenseForm(
                                existing = exp,
                                tripId = tripSummary.trip.id,
                                returnToTripId = tripSummary.trip.id
                            )
                        }
                    },
                    onDeleteExpense = { exp ->
                        if (!blockIfDriver("apagar lançamentos")) {
                            deleteConfirmation = DeleteConfirmation.Expense(exp)
                        }
                    },
                    onAddMaintenance = {
                        activeSheet = ActiveSheet.ServiceForm(
                            tripId = tripSummary.trip.id,
                            returnToTripId = tripSummary.trip.id
                        )
                    },
                    onEditMaintenance = { rec ->
                        if (!canMutateEntry(rec.createdByRole)) {
                            showToast("Acesso restrito: somente a empresa pode editar esta manutenção.")
                        } else {
                            activeSheet = ActiveSheet.ServiceForm(
                                existing = rec,
                                tripId = tripSummary.trip.id,
                                returnToTripId = tripSummary.trip.id
                            )
                        }
                    },
                    onCompletePlanInTrip = { plan ->
                        if (!blockIfDriver("alterar planos preventivos")) {
                            activeSheet = ActiveSheet.ServiceForm(
                                planToComplete = plan,
                                tripId = tripSummary.trip.id,
                                returnToTripId = tripSummary.trip.id
                            )
                        }
                    },
                    onDeleteMaintenance = { rec ->
                        if (!blockIfDriver("apagar manutenções")) {
                            deleteConfirmation = DeleteConfirmation.Record(rec)
                        }
                    },
                    onToggleAdvance = {
                        if (!blockIfDriver("alterar pagamentos de frete")) {
                            viewModel.toggleAdvanceReceived(tripSummary.trip)
                            showToast(if (!tripSummary.trip.advanceReceived) "Adiantamento recebido!" else "Adiantamento pendente.")
                        }
                    },
                    onToggleBalance = {
                        if (!blockIfDriver("alterar pagamentos de frete")) {
                            viewModel.toggleBalanceReceived(tripSummary.trip)
                            showToast(if (!tripSummary.trip.balanceReceived) "Saldo quitado!" else "Saldo pendente.")
                        }
                    },
                    onEditPayment = {
                        if (!blockIfDriver("editar pagamentos de frete")) {
                            activeSheet = ActiveSheet.PaymentForm(
                                trip = tripSummary.trip,
                                returnToTripId = tripSummary.trip.id
                            )
                        }
                    },
                    onToggleDirection = {
                        if (!blockIfDriver("editar fretes")) {
                            viewModel.toggleTripDirection(tripSummary.trip)
                            val nextLabel = if (tripSummary.trip.direction == com.example.data.local.FreightDirection.IDA) "Volta" else "Ida"
                            showToast("Frete alterado para $nextLabel.")
                        }
                    },
                    onAddExtraFreight = {
                        if (!blockIfDriver("criar fretes")) {
                            val lastFreight = tripSummary.extraFreights.lastOrNull()
                            val lastDest = lastFreight?.destination ?: tripSummary.trip.destination
                            val lastDir = lastFreight?.direction ?: tripSummary.trip.direction
                            val nextDir = if (lastDir == com.example.data.local.FreightDirection.IDA) {
                                com.example.data.local.FreightDirection.VOLTA
                            } else {
                                com.example.data.local.FreightDirection.IDA
                            }
                            activeSheet = ActiveSheet.ExtraFreightForm(
                                tripId = tripSummary.trip.id,
                                tripRouteLabel = "${tripSummary.trip.origin} → ${tripSummary.trip.destination}",
                                suggestedOrigin = lastDest,
                                suggestedDirection = nextDir,
                                returnToTripId = tripSummary.trip.id
                            )
                        }
                    },
                    onEditExtraFreight = { ef ->
                        if (!blockIfDriver("editar fretes")) {
                            activeSheet = ActiveSheet.ExtraFreightForm(
                                tripId = tripSummary.trip.id,
                                tripRouteLabel = "${tripSummary.trip.origin} → ${tripSummary.trip.destination}",
                                existing = ef,
                                returnToTripId = tripSummary.trip.id
                            )
                        }
                    },
                    onDeleteExtraFreight = { ef ->
                        if (!blockIfDriver("apagar fretes")) {
                            deleteConfirmation = DeleteConfirmation.ExtraFreight(ef)
                        }
                    },
                    onToggleExtraAdvance = { ef ->
                        if (!blockIfDriver("alterar pagamentos de frete")) {
                            viewModel.toggleFreightAdvanceReceived(ef)
                            showToast(if (!ef.advanceReceived) "Adiantamento recebido!" else "Adiantamento pendente.")
                        }
                    },
                    onToggleExtraBalance = { ef ->
                        if (!blockIfDriver("alterar pagamentos de frete")) {
                            viewModel.toggleFreightBalanceReceived(ef)
                            showToast(if (!ef.balanceReceived) "Saldo quitado!" else "Saldo pendente.")
                        }
                    },
                    onEditExtraPayment = { ef ->
                        if (!blockIfDriver("editar pagamentos de frete")) {
                            activeSheet = ActiveSheet.ExtraFreightPaymentForm(
                                freight = ef,
                                returnToTripId = tripSummary.trip.id
                            )
                        }
                    },
                    onToggleExtraDirection = { ef ->
                        if (!blockIfDriver("editar fretes")) {
                            viewModel.toggleFreightDirection(ef)
                            val nextLabel = if (ef.direction == com.example.data.local.FreightDirection.IDA) "Volta" else "Ida"
                            showToast("Frete alterado para $nextLabel.")
                        }
                    },
                    onDelete = {
                        if (!blockIfDriver("apagar viagens")) {
                            activeSheet = null
                            deleteConfirmation = DeleteConfirmation.Trip(tripSummary.trip)
                        }
                    }
                )
            }
        }
        null -> Unit
    }

    // Delete Confirmation Dialog
    deleteConfirmation?.let { pending ->
        AlertDialog(
            onDismissRequest = { deleteConfirmation = null },
            title = { Text(pending.localizedTitle(language)) },
            text = { Text(pending.localizedMessage(language)) },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        val allowed = !isDriverMode
                        if (!allowed) {
                            deleteConfirmation = null
                            showToast(
                                AppLocale.tr(
                                    language,
                                    "Acesso restrito: somente a empresa pode apagar este item.",
                                    "Restricted: only the company can delete this item.",
                                    "Acceso restringido: solo la empresa puede eliminar este elemento."
                                )
                            )
                        } else {
                            when (pending) {
                                is DeleteConfirmation.Truck -> viewModel.deleteTruck(pending.item)
                                is DeleteConfirmation.Trip -> viewModel.deleteTrip(pending.item)
                                is DeleteConfirmation.ExtraFreight -> viewModel.deleteTripFreight(pending.item)
                                is DeleteConfirmation.Expense -> viewModel.deleteExpense(pending.item)
                                is DeleteConfirmation.Plan -> viewModel.deleteMaintenancePlan(pending.item)
                                is DeleteConfirmation.Record -> {
                                    viewModel.deleteMaintenanceRecord(pending.item)
                                    val linkedPlanId = pending.item.planId
                                    if (linkedPlanId != null &&
                                        (preferences.isServiceCreatedPlanId(linkedPlanId) ||
                                            AppLocale.isOilAndFiltersCategory(pending.item.categoryLabel))
                                    ) {
                                        viewModel.deleteMaintenancePlanById(linkedPlanId)
                                        preferences.removeServiceCreatedPlanId(linkedPlanId)
                                    }
                                }
                            }
                            deleteConfirmation = null
                            showToast(AppLocale.tr(language, "Item excluído.", "Item deleted.", "Elemento eliminado."))
                        }
                    }
                ) {
                    Text(AppLocale.tr(language, "Excluir", "Delete", "Eliminar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmation = null }) {
                    Text(AppLocale.tr(language, "Cancelar", "Cancel", "Cancelar"))
                }
            }
        )
    }

    // Settings Drawer Dialogs
    when (activeSettingsDialog) {
        SettingsDialog.CATEGORIES -> {
            CustomCategoryManagerDialog(
                customCategories = state.customExpenseCategories,
                onDismiss = { activeSettingsDialog = null },
                onAddCategory = { name ->
                    viewModel.saveCustomExpenseCategory(name)
                    showToast("Categoria \"$name\" criada!")
                },
                onUpdateCategory = { cat, newName ->
                    viewModel.updateCustomExpenseCategory(cat, newName)
                    showToast("Categoria atualizada!")
                },
                onDeleteCategory = { cat ->
                    viewModel.deleteCustomExpenseCategory(cat)
                    showToast("Categoria removida.")
                }
            )
        }
        SettingsDialog.MAINTENANCE_CATEGORIES -> {
            MaintenanceCategoryManagerDialog(
                customCategories = state.customMaintenanceCategories,
                onDismiss = { activeSettingsDialog = null },
                onAddCategory = { name ->
                    viewModel.saveCustomMaintenanceCategory(name)
                    showToast("Categoria \"$name\" criada!")
                },
                onUpdateCategory = { cat, newName ->
                    viewModel.updateCustomMaintenanceCategory(cat, newName)
                    showToast("Categoria atualizada!")
                },
                onDeleteCategory = { cat ->
                    viewModel.deleteCustomMaintenanceCategory(cat)
                    showToast("Categoria removida.")
                }
            )
        }
        SettingsDialog.SAVED_PLACES -> {
            SavedPlacesManagerDialog(
                places = state.savedPlaces,
                onDismiss = { activeSettingsDialog = null },
                onSavePlace = { place ->
                    viewModel.saveSavedPlace(place)
                    showToast(if (place.id == 0) "Local salvo!" else "Local atualizado!")
                },
                onDeletePlace = { place ->
                    viewModel.deleteSavedPlace(place)
                    showToast("Local removido.")
                }
            )
        }
        SettingsDialog.FUEL_TYPES -> {
            SimpleCatalogManagerDialog(
                title = "Tipos de Combustível",
                description = "Cadastre combustíveis personalizados para usar no abastecimento.",
                inputLabel = "Nome do combustível",
                placeholder = "Ex: Diesel S10 Aditivado",
                emptyMessage = "Nenhum combustível personalizado cadastrado ainda.",
                itemIcon = Icons.Rounded.LocalGasStation,
                items = state.savedFuelTypes.map { SimpleCatalogItem(it.id, it.name) },
                builtInDefaults = DEFAULT_FUEL_TYPES,
                testTagPrefix = "fuel_types",
                onDismiss = { activeSettingsDialog = null },
                onAdd = { name ->
                    viewModel.saveSavedFuelType(name)
                    showToast("Combustível \"$name\" cadastrado!")
                },
                onUpdate = { item, newName ->
                    state.savedFuelTypes.firstOrNull { it.id == item.id }?.let {
                        viewModel.updateSavedFuelType(it, newName)
                        showToast("Combustível atualizado!")
                    }
                },
                onDelete = { item ->
                    state.savedFuelTypes.firstOrNull { it.id == item.id }?.let {
                        viewModel.deleteSavedFuelType(it)
                        showToast("Combustível removido.")
                    }
                }
            )
        }
        SettingsDialog.ROUTES -> {
            SimpleCatalogManagerDialog(
                title = "Origem e Destino",
                description = "Cadastre cidades e locais frequentes para agilizar o lançamento de fretes.",
                inputLabel = "Cidade / Local",
                placeholder = "Ex: Campinas/SP",
                emptyMessage = "Nenhuma origem ou destino cadastrado ainda.",
                itemIcon = Icons.Rounded.Route,
                items = state.savedRoutes.map { SimpleCatalogItem(it.id, it.name) },
                testTagPrefix = "routes",
                onDismiss = { activeSettingsDialog = null },
                onAdd = { name ->
                    viewModel.saveSavedRoute(name)
                    showToast("Local \"$name\" cadastrado!")
                },
                onUpdate = { item, newName ->
                    state.savedRoutes.firstOrNull { it.id == item.id }?.let {
                        viewModel.updateSavedRoute(it, newName)
                        showToast("Local atualizado!")
                    }
                },
                onDelete = { item ->
                    state.savedRoutes.firstOrNull { it.id == item.id }?.let {
                        viewModel.deleteSavedRoute(it)
                        showToast("Local removido.")
                    }
                }
            )
        }
        SettingsDialog.CLIENTS -> {
            SimpleCatalogManagerDialog(
                title = "Clientes e Transportadoras",
                description = "Cadastre clientes e transportadoras para selecionar ao registrar fretes.",
                inputLabel = "Cliente / Transportadora",
                placeholder = "Ex: Transportadora Brasil",
                emptyMessage = "Nenhum cliente ou transportadora cadastrado ainda.",
                itemIcon = Icons.Rounded.Business,
                items = state.savedClients.map { SimpleCatalogItem(it.id, it.name) },
                testTagPrefix = "clients",
                onDismiss = { activeSettingsDialog = null },
                onAdd = { name ->
                    viewModel.saveSavedClient(name)
                    showToast("Cliente \"$name\" cadastrado!")
                },
                onUpdate = { item, newName ->
                    state.savedClients.firstOrNull { it.id == item.id }?.let {
                        viewModel.updateSavedClient(it, newName)
                        showToast("Cliente atualizado!")
                    }
                },
                onDelete = { item ->
                    state.savedClients.firstOrNull { it.id == item.id }?.let {
                        viewModel.deleteSavedClient(it)
                        showToast("Cliente removido.")
                    }
                }
            )
        }
        SettingsDialog.CARGO_TYPES -> {
            SimpleCatalogManagerDialog(
                title = "Tipos de Carga",
                description = "Cadastre os tipos de carga para preencher fretes mais rápido.",
                inputLabel = "Tipo de carga",
                placeholder = "Ex: Grãos, Container, Carga Seca",
                emptyMessage = "Nenhum tipo de carga cadastrado ainda.",
                itemIcon = Icons.Rounded.Inventory2,
                items = state.savedCargoTypes.map { SimpleCatalogItem(it.id, it.name) },
                testTagPrefix = "cargo_types",
                onDismiss = { activeSettingsDialog = null },
                onAdd = { name ->
                    viewModel.saveSavedCargoType(name)
                    showToast("Tipo de carga \"$name\" cadastrado!")
                },
                onUpdate = { item, newName ->
                    state.savedCargoTypes.firstOrNull { it.id == item.id }?.let {
                        viewModel.updateSavedCargoType(it, newName)
                        showToast("Tipo de carga atualizado!")
                    }
                },
                onDelete = { item ->
                    state.savedCargoTypes.firstOrNull { it.id == item.id }?.let {
                        viewModel.deleteSavedCargoType(it)
                        showToast("Tipo de carga removido.")
                    }
                }
            )
        }
        SettingsDialog.PROFILE -> {
            ProfileSettingsDialog(
                initialProfile = profile,
                trucks = state.trucks,
                accountMode = profile.accountMode,
                onAddTruck = {
                    if (!blockIfDriver("cadastrar veículos")) {
                        activeSettingsDialog = null
                        openNewTruckForm(returnToProfile = true)
                    }
                },
                onEditTruck = { truck ->
                    if (!blockIfDriver("editar veículos")) {
                        activeSettingsDialog = null
                        activeSheet = ActiveSheet.TruckForm(existing = truck, returnToProfile = true)
                    }
                },
                onDeleteTruck = { truck ->
                    if (!blockIfDriver("apagar veículos")) {
                        deleteConfirmation = DeleteConfirmation.Truck(truck)
                    }
                },
                onShareTruck = { truck ->
                    if (!blockIfDriver("compartilhar veículos")) {
                        shareTruckPayload = ShareTruckAccessPayload(
                            truck = truck,
                            plainPassword = null,
                            companyName = profile.company
                        )
                    }
                },
                onSelectPlate = { truck ->
                    if (isDriverMode) {
                        return@ProfileSettingsDialog
                    }
                    val updated = profile.copy(defaultPlate = truck?.plate?.uppercase() ?: "")
                    preferences.saveProfile(updated)
                    profile = updated
                    viewModel.selectTruck(truck?.id)
                    showToast(
                        if (truck != null) {
                            AppLocale.tr(
                                language,
                                "Exibindo dados da placa ${truck.plate.uppercase()}",
                                "Showing data for plate ${truck.plate.uppercase()}",
                                "Mostrando datos de la matrícula ${truck.plate.uppercase()}"
                            )
                        } else {
                            AppLocale.tr(language, "Exibindo toda a frota", "Showing full fleet", "Mostrando toda la flota")
                        }
                    )
                },
                onDismiss = { activeSettingsDialog = null },
                onSave = { updated ->
                    val withMode = if (isDriverMode) {
                        updated.copy(
                            accountMode = AccountMode.DRIVER,
                            defaultPlate = assignedPlate.uppercase(),
                            company = profile.company
                        )
                    } else {
                        updated.copy(accountMode = profile.accountMode)
                    }
                    preferences.saveProfile(withMode)
                    profile = withMode
                    val matchId = if (withMode.defaultPlate.isBlank()) {
                        null
                    } else {
                        state.trucks.firstOrNull {
                            it.plate.equals(withMode.defaultPlate, ignoreCase = true)
                        }?.id
                    }
                    viewModel.selectTruck(matchId)
                    activeSettingsDialog = null
                    showToast(
                        if (withMode.defaultPlate.isNotBlank()) {
                            AppLocale.tr(
                                language,
                                "Perfil salvo • Placa ${withMode.defaultPlate}!",
                                "Profile saved • Plate ${withMode.defaultPlate}!",
                                "Perfil guardado • Matrícula ${withMode.defaultPlate}!"
                            )
                        } else {
                            AppLocale.tr(language, "Perfil atualizado!", "Profile updated!", "¡Perfil actualizado!")
                        }
                    )
                }
            )
        }
        SettingsDialog.TELEMETRY -> {
            TelemetrySettingsDialog(
                state = state,
                telemetryEnabled = telemetryEnabled,
                onToggleTelemetry = { enabled ->
                    preferences.setTelemetryEnabled(enabled)
                    telemetryEnabled = enabled
                },
                onDismiss = { activeSettingsDialog = null }
            )
        }
        SettingsDialog.SECURITY -> {
            SecuritySettingsDialog(
                security = security,
                onSavePin = { pin ->
                    preferences.savePin(pin)
                    security = preferences.getSecuritySettings()
                    isUnlocked = true
                    showToast(AppLocale.tr(language, "PIN de segurança salvo!", "Security PIN saved!", "¡PIN de seguridad guardado!"))
                },
                onClearPin = {
                    preferences.clearPin()
                    security = preferences.getSecuritySettings()
                    isUnlocked = true
                    showToast(AppLocale.tr(language, "PIN removido.", "PIN removed.", "PIN eliminado."))
                },
                onTogglePinEnabled = { enabled ->
                    preferences.setPinEnabled(enabled)
                    security = preferences.getSecuritySettings()
                    if (!enabled) isUnlocked = true
                },
                onToggleBiometric = { enabled ->
                    preferences.setBiometricEnabled(enabled)
                    security = preferences.getSecuritySettings()
                },
                onDismiss = { activeSettingsDialog = null }
            )
        }
        SettingsDialog.LANGUAGE -> {
            LanguageSettingsDialog(
                currentLanguage = language,
                onSelectLanguage = { selected ->
                    if (selected != language) {
                        preferences.setLanguage(selected)
                        language = selected
                        viewModel.setLanguage(selected)
                        activeSettingsDialog = null
                        onLanguageApplied(selected)
                    } else {
                        activeSettingsDialog = null
                    }
                },
                onDismiss = { activeSettingsDialog = null }
            )
        }
        SettingsDialog.CLOUD_SYNC -> {
            CloudSyncDialog(
                accountMode = profile.accountMode,
                isGoogleSignedIn = firebaseUser != null,
                googleEmail = firebaseUser?.email,
                lastCloudSyncMillis = lastCloudSyncMillis,
                isBusy = cloudBusy,
                statusMessage = cloudStatusMsg,
                onGoogleSignedIn = { user ->
                    firebaseUser = user
                    cloudStatusMsg = "Conectado como ${user.email ?: "conta Google"}."
                },
                onGoogleError = { msg -> cloudStatusMsg = msg },
                onSignOutGoogle = {
                    scope.launch {
                        signOutGoogleAndFirebase(context)
                        firebaseUser = null
                        cloudStatusMsg = "Conta Google desconectada."
                    }
                },
                onUploadNow = {
                    scope.launch {
                        cloudBusy = true
                        cloudSyncRepo.uploadFleetSnapshot(profile.accountMode, session.login)
                            .onSuccess {
                                val now = System.currentTimeMillis()
                                preferences.setLastCloudSyncMillis(now)
                                lastCloudSyncMillis = now
                                cloudStatusMsg = "Backup enviado para a nuvem com sucesso!"
                            }
                            .onFailure { err ->
                                cloudStatusMsg = err.message ?: "Falha ao enviar para a nuvem."
                            }
                        cloudBusy = false
                    }
                },
                onDownloadNow = {
                    scope.launch {
                        cloudBusy = true
                        cloudSyncRepo.downloadLatestFleetSnapshot()
                            .onSuccess { summary ->
                                val now = System.currentTimeMillis()
                                preferences.setLastCloudSyncMillis(now)
                                lastCloudSyncMillis = now
                                cloudStatusMsg = "Restaurado: ${summary.toShortText()}"
                            }
                            .onFailure { err ->
                                cloudStatusMsg = err.message ?: "Falha ao restaurar da nuvem."
                            }
                        cloudBusy = false
                    }
                },
                onSyncSharedVehicles = {
                    scope.launch {
                        cloudBusy = true
                        if (profile.accountMode == AccountMode.COMPANY) {
                            val shareable = state.trucks.filter { it.driverLogin.isNotBlank() && it.cloudShareId.length == 64 }
                            if (shareable.isEmpty()) {
                                cloudStatusMsg = "Cadastre login e senha do motorista em um veículo primeiro."
                            } else {
                                var okCount = 0
                                var lastErr: String? = null
                                shareable.forEach { t ->
                                    cloudSyncRepo.publishSharedVehicle(t, profile.company)
                                        .onSuccess { okCount++ }
                                        .onFailure { lastErr = it.message }
                                }
                                if (okCount > 0) {
                                    val now = System.currentTimeMillis()
                                    preferences.setLastCloudSyncMillis(now)
                                    lastCloudSyncMillis = now
                                }
                                cloudStatusMsg = if (lastErr == null) {
                                    "$okCount veículo(s) publicado(s) na nuvem!"
                                } else {
                                    "$okCount publicado(s). Aviso: $lastErr"
                                }
                            }
                        } else {
                            cloudSyncRepo.fetchMySharedVehicles()
                                .onSuccess { list ->
                                    if (list.isEmpty()) {
                                        cloudStatusMsg = "Nenhum veículo compartilhado encontrado para esta conta Google."
                                    } else {
                                        var updated = 0
                                        list.forEach { remote ->
                                            val parsed = runCatching {
                                                val obj = JSONObject(remote.truckPayloadJson)
                                                val tObj = obj.optJSONObject("truck") ?: obj
                                                backupManager.jsonToTruck(tObj)
                                            }.getOrNull()
                                            if (parsed != null) {
                                                viewModel.upsertSharedTruckAndSelect(
                                                    parsed.copy(
                                                        driverLogin = remote.driverLogin,
                                                        driverPasswordHash = remote.accessCodeHash,
                                                        cloudShareId = remote.shareId
                                                    )
                                                )
                                                updated++
                                            }
                                        }
                                        val now = System.currentTimeMillis()
                                        preferences.setLastCloudSyncMillis(now)
                                        lastCloudSyncMillis = now
                                        cloudStatusMsg = "$updated veículo(s) sincronizado(s)!"
                                    }
                                }
                                .onFailure { err ->
                                    cloudStatusMsg = err.message ?: "Falha ao sincronizar veículo."
                                }
                        }
                        cloudBusy = false
                    }
                },
                onDismiss = { activeSettingsDialog = null }
            )
        }
        SettingsDialog.BACKUP -> {
            BackupRestoreDialog(
                lastLocalBackupMillis = lastLocalBackupMillis,
                lastCloudSyncMillis = lastCloudSyncMillis,
                onExportJson = {
                    val fileName = "acerto_viagem_backup_${System.currentTimeMillis()}.json"
                    exportBackupLauncher.launch(fileName)
                },
                onImportJson = {
                    importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                onOpenCloudSync = {
                    cloudStatusMsg = null
                    activeSettingsDialog = SettingsDialog.CLOUD_SYNC
                },
                onDismiss = { activeSettingsDialog = null }
            )
        }
        SettingsDialog.EXIT -> {
            ExitConfirmDialog(
                onConfirmExit = {
                    activeSettingsDialog = null
                    viewModel.setAccountContext(AccountMode.UNSET, "")
                    preferences.clearSession()
                    session = preferences.getSession()
                    onSessionScopeChanged()
                    isUnlocked = !security.pinEnabled
                    (context as? Activity)?.finishAffinity()
                },
                onDismiss = { activeSettingsDialog = null }
            )
        }
        null -> Unit
    }

    shareTruckPayload?.let { payload ->
        ShareTruckAccessDialog(
            payload = payload,
            onShare = { launchShareTruckIntent(payload) },
            onDismiss = { shareTruckPayload = null }
        )
    }

    // Startup Active Plate Selection Dialog (only for Company when multiple trucks exist)
    if (showStartupPlateDialog && isUnlocked && profile.accountMode == AccountMode.COMPANY &&
        state.trucks.size > 1 && activeSettingsDialog == null && activeSheet == null
    ) {
        SelectActivePlateDialog(
            trucks = state.trucks,
            currentTruckId = state.selectedTruckId,
            canAddMoreTrucks = canAddMoreTrucks(),
            onSelectTruck = { truck ->
                val updated = profile.copy(defaultPlate = truck.plate.uppercase())
                preferences.saveProfile(updated)
                profile = updated
                viewModel.selectTruck(truck.id)
                showStartupPlateDialog = false
                showToast(
                    AppLocale.tr(
                        language,
                        "Placa em uso: ${truck.plate.uppercase()}",
                        "Active plate: ${truck.plate.uppercase()}",
                        "Matrícula en uso: ${truck.plate.uppercase()}"
                    )
                )
            },
            onAddTruck = {
                showStartupPlateDialog = false
                openNewTruckForm()
            },
            onDismiss = {
                showStartupPlateDialog = false
            }
        )
    }

    // PIN / Biometric Lock Overlay
    if (security.pinEnabled && !isUnlocked) {
        PinLockScreen(
            security = security,
            onVerifyPin = preferences::verifyPin,
            onUnlocked = { isUnlocked = true }
        )
    }
    }
    }
}

@Composable
private fun QuickMenuOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
