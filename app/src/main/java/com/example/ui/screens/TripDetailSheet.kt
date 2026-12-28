package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.MaintenancePlanEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.TripFreightEntity
import com.example.data.local.TripStatus
import com.example.data.model.MaintenancePlanStatus
import com.example.data.model.MaintenanceUrgency
import com.example.data.model.TripFinancialSummary
import com.example.ui.components.CompanyLockedCue
import com.example.ui.components.DriverEntryBadge
import com.example.ui.components.ExtraFreightPaymentPartitionsCard
import com.example.ui.components.MaintenanceUrgencyBadge
import com.example.ui.components.MetricMiniTile
import com.example.ui.components.PlateTag
import com.example.ui.components.StatusBadge
import com.example.ui.components.TripPaymentPartitionsCard
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.driverHighlightRow
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDate
import com.example.ui.components.formatKm
import com.example.ui.theme.FrotaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailSheet(
    summary: TripFinancialSummary,
    truckPlans: List<MaintenancePlanStatus>,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onComplete: () -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onAddMaintenance: () -> Unit,
    onEditMaintenance: (MaintenanceRecordEntity) -> Unit = {},
    onCompletePlanInTrip: (MaintenancePlanEntity) -> Unit,
    onDeleteMaintenance: (MaintenanceRecordEntity) -> Unit,
    onToggleAdvance: () -> Unit,
    onToggleBalance: () -> Unit,
    onEditPayment: () -> Unit,
    onToggleDirection: () -> Unit,
    onAddExtraFreight: () -> Unit,
    onEditExtraFreight: (TripFreightEntity) -> Unit,
    onDeleteExtraFreight: (TripFreightEntity) -> Unit,
    onToggleExtraAdvance: (TripFreightEntity) -> Unit,
    onToggleExtraBalance: (TripFreightEntity) -> Unit,
    onEditExtraPayment: (TripFreightEntity) -> Unit,
    onToggleExtraDirection: (TripFreightEntity) -> Unit,
    onDelete: () -> Unit,
    isDriverMode: Boolean = false
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Resumo, 1 = Despesas, 2 = Manutenção

    val trip = summary.trip
    val profitColor = if (summary.netProfit >= 0.0) FrotaTheme.extra.profit else FrotaTheme.extra.loss

    val (badgeBg, badgeFg) = when (trip.status) {
        TripStatus.EM_ANDAMENTO -> FrotaTheme.extra.infoContainer to FrotaTheme.extra.info
        TripStatus.CONCLUIDA -> FrotaTheme.extra.profitContainer to FrotaTheme.extra.profit
        TripStatus.CANCELADA -> FrotaTheme.extra.lossContainer to FrotaTheme.extra.loss
    }

    val operationalExpenses = summary.expenses.filter { it.category != ExpenseCategory.MANUTENCAO }
    val maintenanceTotalDisplay = summary.effectiveMaintenanceTotal

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StatusBadge(text = trip.status.label, textColor = badgeFg, backgroundColor = badgeBg)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${trip.origin} → ${trip.destination}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            summary.truckName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (summary.truckPlate.isNotBlank()) PlateTag(plate = summary.truckPlate)
                    }
                }
                if (!isDriverMode) {
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_trip_detail_btn")) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar viagem")
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_trip_detail_btn")) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Excluir viagem",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                } else {
                    CompanyLockedCue(modifier = Modifier.padding(top = 4.dp))
                }
            }

            // Centralized Financial Hero Card: Frete / Despesas / Manutenção / Lucro
            Surface(
                color = MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "LUCRO LÍQUIDO DA VIAGEM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f)
                            )
                            Text(
                                formatCurrency(summary.netProfit),
                                style = MaterialTheme.typography.displaySmall,
                                color = if (summary.netProfit >= 0) Color(0xFF34D399) else Color(0xFFF87171),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                "${"%.1f".format(summary.marginPercent)}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (summary.totalFreightsCount > 1) "Fretes (${summary.totalFreightsCount})" else "Frete",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.65f)
                            )
                            Text(
                                formatCurrency(summary.totalFreightValue),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Despesas",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.65f)
                            )
                            Text(
                                formatCurrency(summary.operationalExpensesTotal),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFF87171),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                "Manutenção",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.65f)
                            )
                            Text(
                                formatCurrency(maintenanceTotalDisplay),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFBBF24),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Direct Trip Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAddExpense,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("trip_hub_add_expense_btn")
                ) {
                    Icon(Icons.Rounded.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Despesa", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onAddMaintenance,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("trip_hub_add_maintenance_btn")
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Manut.", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (!isDriverMode && trip.status == TripStatus.EM_ANDAMENTO) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = FrotaTheme.extra.profit),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("complete_trip_from_detail_btn")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Fechar", maxLines = 1)
                    }
                }
            }

            // Centralized Hub Tabs: Resumo | Despesas | Manutenção
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("trip_hub_tab_resumo")
                ) {
                    Text("Resumo", maxLines = 1)
                }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("trip_hub_tab_despesas")
                ) {
                    Text("Desp (${operationalExpenses.size})", maxLines = 1)
                }
                SegmentedButton(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("trip_hub_tab_manutencao")
                ) {
                    Text("Manut (${summary.maintenanceRecords.size})", maxLines = 1)
                }
            }

            when (activeTab) {
                0 -> {
                    // Adiantamento e Saldo + Lembrete (Primary + Extra Freights)
                    TripPaymentPartitionsCard(
                        trip = trip,
                        headerLabel = "Frete 1",
                        onToggleAdvance = onToggleAdvance,
                        onToggleBalance = onToggleBalance,
                        onEditPayment = onEditPayment,
                        onEditFreight = onEdit,
                        onToggleDirection = onToggleDirection,
                        readOnly = isDriverMode
                    )

                    summary.extraFreights.forEachIndexed { idx, ef ->
                        ExtraFreightPaymentPartitionsCard(
                            freight = ef,
                            indexNumber = idx + 2,
                            onToggleAdvance = { onToggleExtraAdvance(ef) },
                            onToggleBalance = { onToggleExtraBalance(ef) },
                            onEditPayment = { onEditExtraPayment(ef) },
                            onEditFreight = { onEditExtraFreight(ef) },
                            onToggleDirection = { onToggleExtraDirection(ef) },
                            onDeleteFreight = { onDeleteExtraFreight(ef) },
                            readOnly = isDriverMode
                        )
                    }

                    if (!isDriverMode) {
                        OutlinedButton(
                            onClick = onAddExtraFreight,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("trip_hub_add_extra_freight_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Adicionar Mais Frete / Destino (Ida ou Volta)")
                        }
                    }

                    // Resumo / Frete & KPIs
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricMiniTile(
                            label = "Distância",
                            value = if (summary.distanceKm > 0) formatKm(summary.distanceKm) else "Em aberto",
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniTile(
                            label = "Receita / km",
                            value = if (summary.distanceKm > 0) formatCurrency(summary.revenuePerKm) else "—",
                            valueColor = profitColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricMiniTile(
                            label = "Custo Total / km",
                            value = if (summary.distanceKm > 0) formatCurrency(summary.costPerKm) else "—",
                            valueColor = FrotaTheme.extra.loss,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniTile(
                            label = "Consumo",
                            value = if (summary.avgKmPerLiter > 0) "${"%.2f".format(summary.avgKmPerLiter)} km/L" else "—",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            InfoLine("Cliente", trip.clientName)
                            InfoLine("Carga", "${trip.cargoType}${if (trip.cargoWeightTons > 0) " (${trip.cargoWeightTons} t)" else ""}")
                            InfoLine("Saída", "${formatDate(trip.startDateMillis)} • ${formatKm(trip.odometerStartKm)}")
                            if (trip.endDateMillis != null && trip.odometerEndKm != null) {
                                InfoLine("Chegada", "${formatDate(trip.endDateMillis)} • ${formatKm(trip.odometerEndKm)}")
                            }
                            InfoLine("Despesas totais", formatCurrency(summary.totalExpenses))
                            if (trip.notes.isNotBlank()) {
                                InfoLine("Obs.", trip.notes)
                            }
                        }
                    }

                    // Breakdown by category bar list
                    if (summary.expensesByCategory.isNotEmpty()) {
                        Text("Composição de Custos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        summary.expensesByCategory.entries
                            .sortedByDescending { it.value }
                            .forEach { (cat, amt) ->
                                val frac = if (summary.totalExpenses > 0) (amt / summary.totalExpenses).toFloat().coerceIn(0f, 1f) else 0f
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(cat.label, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            "${formatCurrency(amt)} (${(frac * 100).toInt()}%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { frac },
                                        color = categoryColor(cat),
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                    )
                                }
                            }
                    }
                }
                1 -> {
                    // Despesas vinculadas à viagem
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Despesas desta Viagem",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            formatCurrency(operationalExpenses.sumOf { it.amount }),
                            style = MaterialTheme.typography.titleSmall,
                            color = FrotaTheme.extra.loss,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (operationalExpenses.isEmpty()) {
                        EmptyInlineNote(
                            text = "Nenhuma despesa vinculada a esta viagem ainda.",
                            actionLabel = "Lançar Despesa",
                            onAction = onAddExpense
                        )
                    } else {
                        operationalExpenses.forEach { exp ->
                            val canMutateExp = !isDriverMode || exp.isDriverCreated
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .driverHighlightRow(exp.isDriverCreated),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(categoryColor(exp.category).copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        categoryIcon(exp.category),
                                        contentDescription = null,
                                        tint = categoryColor(exp.category),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (exp.isDriverCreated) {
                                        DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                    }
                                    Text(exp.description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${exp.categoryDisplayLabel} • ${formatDate(exp.dateMillis)}${exp.liters?.let { " • ${"%.1f".format(it)} L" } ?: ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "-${formatCurrency(exp.amount)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = FrotaTheme.extra.loss,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (canMutateExp) {
                                        Row {
                                            IconButton(onClick = { onEditExpense(exp) }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Editar despesa", modifier = Modifier.size(18.dp))
                                            }
                                            if (!isDriverMode) {
                                                IconButton(onClick = { onDeleteExpense(exp) }) {
                                                    Icon(
                                                        Icons.Rounded.DeleteOutline,
                                                        contentDescription = "Excluir despesa",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        CompanyLockedCue(modifier = Modifier.padding(top = 2.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onAddExpense,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("trip_detail_add_expense_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nova Despesa")
                        }
                    }
                }
                2 -> {
                    // Manutenção vinculada à viagem + alertas preventivos do caminhão
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Serviços desta Viagem",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            formatCurrency(summary.maintenanceRecordsTotal),
                            style = MaterialTheme.typography.titleSmall,
                            color = FrotaTheme.extra.warning,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (summary.maintenanceRecords.isEmpty()) {
                        EmptyInlineNote(
                            text = "Nenhuma manutenção registrada nesta viagem.",
                            actionLabel = "Registrar Serviço",
                            onAction = onAddMaintenance
                        )
                    } else {
                        summary.maintenanceRecords.forEach { rec ->
                            val canMutateRec = !isDriverMode || rec.isDriverCreated
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .driverHighlightRow(rec.isDriverCreated),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(FrotaTheme.extra.warningContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Build,
                                        contentDescription = null,
                                        tint = FrotaTheme.extra.warning,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (rec.isDriverCreated) {
                                        DriverEntryBadge(modifier = Modifier.padding(bottom = 2.dp))
                                    }
                                    Text(rec.serviceTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${formatKm(rec.odometerKm)} • ${formatDate(rec.dateMillis)}${if (rec.workshop.isNotBlank()) " • ${rec.workshop}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        formatCurrency(rec.cost),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = FrotaTheme.extra.loss,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (canMutateRec) {
                                        Row {
                                            IconButton(onClick = { onEditMaintenance(rec) }) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = "Editar manutenção",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            if (!isDriverMode) {
                                                IconButton(onClick = { onDeleteMaintenance(rec) }) {
                                                    Icon(
                                                        Icons.Rounded.DeleteOutline,
                                                        contentDescription = "Excluir serviço",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        CompanyLockedCue(modifier = Modifier.padding(top = 2.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.5f))
                        }
                    }

                    // Preventive plans for this trip's truck with 1-tap complete in trip
                    if (truckPlans.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Planos Preventivos do Caminhão",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        truckPlans.forEach { st ->
                            val barColor = when (st.urgency) {
                                MaintenanceUrgency.OK -> FrotaTheme.extra.profit
                                MaintenanceUrgency.ATENCAO -> FrotaTheme.extra.warning
                                MaintenanceUrgency.VENCIDA -> FrotaTheme.extra.loss
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(st.plan.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        MaintenanceUrgencyBadge(st.urgency)
                                    }
                                    LinearProgressIndicator(
                                        progress = { st.progressFraction },
                                        color = barColor,
                                        trackColor = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp))
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            if (st.remainingKm <= 0) "Venceu há ${formatKm(-st.remainingKm)}"
                                            else "Faltam ${formatKm(st.remainingKm)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = barColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!isDriverMode) {
                                            OutlinedButton(
                                                onClick = { onCompletePlanInTrip(st.plan) },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Realizar na viagem")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun EmptyInlineNote(
    text: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}
