package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.TruckEntity
import com.example.data.local.TruckStatus
import com.example.data.model.MaintenanceUrgency
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FleetFilterStrip
import com.example.ui.components.FrotaCard
import com.example.ui.components.MaintenanceUrgencyBadge
import com.example.ui.components.PlateTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetUiState

@Composable
fun FleetMaintenanceScreen(
    state: FleetUiState,
    initialSegment: Int = 0,
    onSelectTruck: (Int?) -> Unit,
    onAddTruck: () -> Unit,
    onEditTruck: (TruckEntity) -> Unit,
    onDeleteTruck: (TruckEntity) -> Unit,
    onUpdateOdometer: (TruckEntity) -> Unit,
    onAddPlan: () -> Unit,
    onEditPlan: (MaintenancePlanEntity) -> Unit,
    onDeletePlan: (MaintenancePlanEntity) -> Unit,
    onCompletePlan: (MaintenancePlanEntity) -> Unit,
    onAddService: () -> Unit,
    onDeleteRecord: (MaintenanceRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by remember(initialSegment) { mutableIntStateOf(initialSegment) }
    val truckMap = remember(state.trucks) { state.trucks.associateBy { it.id } }
    val lang = LocalAppLanguage.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.trucks.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = tr("Nenhum caminhão cadastrado", "No trucks registered", "Ningún camión registrado"),
                    description = tr(
                        "Adicione os veículos da sua frota para acompanhar odômetro e desempenho.",
                        "Add your fleet vehicles to track odometer and performance.",
                        "Agrega los vehículos de tu flota para seguir odómetro y rendimiento."
                    ),
                    buttonLabel = tr("Cadastrar Caminhão", "Register Truck", "Registrar Camión"),
                    onButtonClick = onAddTruck,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            return@LazyColumn
        }

        item {
            FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            tr("Caminhões (${state.trucks.size})", "Trucks (${state.trucks.size})", "Camiones (${state.trucks.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            tr("Veículos cadastrados na frota", "Registered fleet vehicles", "Vehículos registrados en la flota"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onAddTruck,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_truck_tab_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Novo", "New", "Nuevo"))
                    }
                }
            }
        }

        run {
            items(state.trucks, key = { "truck_${it.id}" }) { truck ->
                val perf = state.truckPerformances.firstOrNull { it.truck.id == truck.id }
                val urgentCount = state.maintenanceStatuses.count {
                    it.plan.truckId == truck.id && it.urgency != MaintenanceUrgency.OK
                }
                val (statusBg, statusFg) = when (truck.status) {
                    TruckStatus.DISPONIVEL -> FrotaTheme.extra.profitContainer to FrotaTheme.extra.profit
                    TruckStatus.EM_VIAGEM -> FrotaTheme.extra.infoContainer to FrotaTheme.extra.info
                    TruckStatus.MANUTENCAO -> FrotaTheme.extra.lossContainer to FrotaTheme.extra.loss
                }

                FrotaCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(MaterialTheme.colorScheme.secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    truck.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PlateTag(plate = truck.plate)
                                    Text(
                                        "${truck.brand} • ${truck.year}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusBadge(text = AppLocale.truckStatusLabel(truck.status, lang), textColor = statusFg, backgroundColor = statusBg)
                        }

                        // Odometer Display Strip
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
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
                                Column {
                                    Text(
                                        tr("ODÔMETRO ATUAL", "CURRENT ODOMETER", "ODÓMETRO ACTUAL"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        formatKm(truck.currentOdometerKm),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${tr("Meta", "Target", "Meta")}: ${"%.1f".format(truck.targetKmPerLiter)} km/L",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (urgentCount > 0) {
                                        Text(
                                            tr("$urgentCount alerta(s) de revisão", "$urgentCount service alert(s)", "$urgentCount alerta(s) de revisión"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FrotaTheme.extra.loss,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Text(
                                            tr("Revisões em dia", "Maintenance up to date", "Revisiones al día"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FrotaTheme.extra.profit,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (perf != null && (perf.revenue > 0 || perf.expenses > 0)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${tr("Lucro acumulado", "Accumulated profit", "Ganancia acumulada")}: ${formatCurrency(perf.netProfit)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (perf.netProfit >= 0) FrotaTheme.extra.profit else FrotaTheme.extra.loss,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    tr("${perf.tripCount} viagens concluídas", "${perf.tripCount} completed trips", "${perf.tripCount} viajes finalizados"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onEditTruck(truck) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = tr("Editar caminhão", "Edit truck", "Editar camión"))
                            }
                            IconButton(onClick = { onDeleteTruck(truck) }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = tr("Excluir caminhão", "Delete truck", "Eliminar camión"),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
