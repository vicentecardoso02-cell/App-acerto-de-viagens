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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ReportPeriodType
import com.example.data.model.TripFinancialSummary
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.FrotaCard
import com.example.ui.components.MetricMiniTile
import com.example.ui.components.ProfitTrendAreaChart
import com.example.ui.components.RevenueExpenseBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.TruckComparisonBars
import com.example.ui.components.categoryColor
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatKm
import com.example.ui.theme.FrotaTheme
import com.example.ui.viewmodel.FleetUiState

@Composable
fun ReportsScreen(
    state: FleetUiState,
    onSelectTruck: (Int?) -> Unit,
    onSelectPeriodType: (ReportPeriodType) -> Unit,
    onStepPeriod: (Int) -> Unit,
    onShareReport: () -> Unit,
    onShareTrip: (TripFinancialSummary) -> Unit = {},
    onOpenTripDetail: (TripFinancialSummary) -> Unit,
    onAddTrip: () -> Unit,
    isDriverMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val summary = state.reportSummary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Report Type Selector (Semanal / Mensal / Anual / Por Viagem)
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                ReportPeriodType.entries.forEachIndexed { idx, type ->
                    SegmentedButton(
                        selected = state.reportPeriodType == type,
                        onClick = { onSelectPeriodType(type) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = ReportPeriodType.entries.size),
                        modifier = Modifier.testTag("report_tab_${type.name.lowercase()}")
                    ) {
                        val lang = com.example.ui.i18n.LocalAppLanguage.current
                        Text(com.example.ui.i18n.AppLocale.reportPeriodLabel(type, lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Period Navigation Bar (for Semanal, Mensal, Anual)
        if (state.reportPeriodType != ReportPeriodType.POR_VIAGEM) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onStepPeriod(-1) },
                            modifier = Modifier.testTag("report_prev_period")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = com.example.ui.i18n.tr("Período anterior", "Previous period", "Período anterior")
                            )
                        }
                        Text(
                            text = state.reportPeriodLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { onStepPeriod(1) },
                            modifier = Modifier.testTag("report_next_period")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = com.example.ui.i18n.tr("Próximo período", "Next period", "Próximo período")
                            )
                        }
                    }
                }
            }
        }

        // Main Summary Hero Card
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(FrotaTheme.extra.heroStart, FrotaTheme.extra.heroEnd)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = when (state.reportPeriodType) {
                                    ReportPeriodType.POR_VIAGEM -> com.example.ui.i18n.tr("RESULTADO • VIAGEM EM ABERTO", "RESULT • OPEN TRIP", "RESULTADO • VIAJE ABIERTO")
                                    ReportPeriodType.ANUAL -> com.example.ui.i18n.tr("RESULTADO • ANO VIGENTE", "RESULT • CURRENT YEAR", "RESULTADO • AÑO ACTUAL")
                                    ReportPeriodType.MENSAL -> com.example.ui.i18n.tr("RESULTADO • MÊS VIGENTE", "RESULT • CURRENT MONTH", "RESULTADO • MES ACTUAL")
                                    ReportPeriodType.SEMANAL -> com.example.ui.i18n.tr("RESULTADO • SEMANA VIGENTE", "RESULT • CURRENT WEEK", "RESULTADO • SEMANA ACTUAL")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1)
                            )
                            Text(
                                text = formatCurrency(summary.netProfit),
                                style = MaterialTheme.typography.displayMedium,
                                color = if (summary.netProfit >= 0) Color(0xFF34D399) else Color(0xFFF87171)
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${"%.1f".format(summary.marginPercent)}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                com.example.ui.i18n.tr("Receita Bruta", "Gross Revenue", "Ingresos Brutos"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Text(formatCurrency(summary.revenue), style = MaterialTheme.typography.titleMedium, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                com.example.ui.i18n.tr("Despesas Totais", "Total Expenses", "Gastos Totales"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Text(formatCurrency(summary.expenses), style = MaterialTheme.typography.titleMedium, color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // KPI Metrics Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricMiniTile(
                        label = if (state.reportPeriodType == ReportPeriodType.POR_VIAGEM) {
                            com.example.ui.i18n.tr("Viagens em Aberto", "Open Trips", "Viajes Abiertos")
                        } else {
                            com.example.ui.i18n.tr("Viagens no Período", "Trips in Period", "Viajes en el Período")
                        },
                        value = "${summary.completedTripsCount}",
                        icon = Icons.Rounded.Route,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        label = com.example.ui.i18n.tr("Km Rodados", "Km Driven", "Km Recorridos"),
                        value = if (summary.totalKm > 0) formatKm(summary.totalKm) else "0 km",
                        icon = Icons.Rounded.Speed,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricMiniTile(
                        label = com.example.ui.i18n.tr("Receita / km", "Revenue / km", "Ingresos / km"),
                        value = if (summary.totalKm > 0) formatCurrency(summary.revenuePerKm) else "—",
                        valueColor = FrotaTheme.extra.profit,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        label = com.example.ui.i18n.tr("Custo / km", "Cost / km", "Costo / km"),
                        value = if (summary.totalKm > 0) formatCurrency(summary.costPerKm) else "—",
                        valueColor = FrotaTheme.extra.loss,
                        modifier = Modifier.weight(1f)
                    )
                }
                val fuelMetricPairs = buildList {
                    addAll(summary.fuelBreakdown)
                    if (summary.fuelBreakdown.isEmpty()) {
                        add(com.example.data.model.FuelTypeBreakdown("Diesel", 0.0, 0.0))
                        add(com.example.data.model.FuelTypeBreakdown("Arla 32", 0.0, 0.0))
                    } else if (summary.fuelBreakdown.size == 1) {
                        val existing = summary.fuelBreakdown.first().fuelType
                        if (existing.contains("arla", ignoreCase = true)) {
                            add(0, com.example.data.model.FuelTypeBreakdown("Diesel", 0.0, 0.0))
                        } else {
                            add(com.example.data.model.FuelTypeBreakdown("Arla 32", 0.0, 0.0))
                        }
                    }
                }
                fuelMetricPairs.forEachIndexed { idx, fb ->
                    val kmPerLiter = if (summary.totalKm > 0L && fb.liters > 0.0) {
                        summary.totalKm.toDouble() / fb.liters
                    } else 0.0
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricMiniTile(
                            label = com.example.ui.i18n.tr(
                                "Média • ${fb.fuelType} (km/L)",
                                "Avg • ${fb.fuelType} (km/L)",
                                "Prom • ${fb.fuelType} (km/L)"
                            ),
                            value = if (kmPerLiter > 0.0) {
                                "${"%.2f".format(kmPerLiter).replace(".", ",")} km/L"
                            } else {
                                "—"
                            },
                            valueColor = if (idx == 0) MaterialTheme.colorScheme.primary else FrotaTheme.extra.info,
                            icon = Icons.Rounded.LocalGasStation,
                            modifier = Modifier
                                .weight(1f)
                                .testTag(if (idx == 0) "report_avg_km_per_liter" else "report_avg_fuel_$idx")
                        )
                        MetricMiniTile(
                            label = com.example.ui.i18n.tr(
                                "Total • ${fb.fuelType} (L)",
                                "Total • ${fb.fuelType} (L)",
                                "Total • ${fb.fuelType} (L)"
                            ),
                            value = if (fb.liters > 0.0) {
                                "${"%.2f".format(fb.liters).replace(".", ",")} L"
                            } else {
                                "0 L"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("report_total_fuel_$idx")
                        )
                    }
                }
                if (summary.fuelBreakdown.isNotEmpty()) {
                    FrotaCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocalGasStation,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    com.example.ui.i18n.tr("Abastecimento por Combustível", "Refueling by Fuel Type", "Combustible por Tipo"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            summary.fuelBreakdown.forEach { fb ->
                                val avgPrice = if (fb.liters > 0.0) fb.amount / fb.liters else 0.0
                                val avgWord = com.example.ui.i18n.tr("Med/Preço", "Avg/Price", "Prom/Precio")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            fb.fuelType,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (fb.liters > 0.0) {
                                            Text(
                                                "${"%.2f".format(fb.liters).replace(".", ",")} L",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (avgPrice > 0.0) {
                                            Text(
                                                "$avgWord R$ ${"%.3f".format(avgPrice).replace(".", ",")}/L",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        formatCurrency(fb.amount),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = FrotaTheme.extra.loss
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Share Report Button
        item {
            val lang = com.example.ui.i18n.LocalAppLanguage.current
            Button(
                onClick = onShareReport,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_report_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                val lang = com.example.ui.i18n.LocalAppLanguage.current
                Text(
                    com.example.ui.i18n.tr(
                        "Compartilhar Relatório (${com.example.ui.i18n.AppLocale.reportPeriodLabel(state.reportPeriodType, lang)})",
                        "Share Report (${com.example.ui.i18n.AppLocale.reportPeriodLabel(state.reportPeriodType, lang)})",
                        "Compartir Informe (${com.example.ui.i18n.AppLocale.reportPeriodLabel(state.reportPeriodType, lang)})"
                    )
                )
            }
        }

        // Bar Chart for Selected Report
        item {
            val chartTitle = when (state.reportPeriodType) {
                ReportPeriodType.SEMANAL -> com.example.ui.i18n.tr("Receita vs Despesas (Dias da Semana)", "Revenue vs Expenses (Days)", "Ingresos vs Gastos (Días)")
                ReportPeriodType.MENSAL -> com.example.ui.i18n.tr("Receita vs Despesas (Semanas do Mês)", "Revenue vs Expenses (Weeks)", "Ingresos vs Gastos (Semanas)")
                ReportPeriodType.ANUAL -> com.example.ui.i18n.tr("Receita vs Despesas (Meses do Ano)", "Revenue vs Expenses (Months)", "Ingresos vs Gastos (Meses)")
                ReportPeriodType.POR_VIAGEM -> com.example.ui.i18n.tr("Viagens em Aberto", "Open Trips", "Viajes Abiertos")
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(title = chartTitle)
                Spacer(Modifier.height(8.dp))
                FrotaCard {
                    RevenueExpenseBarChart(points = state.reportSeries)
                }
            }
        }

        // Profit Trend Line
        if (state.reportPeriodType != ReportPeriodType.POR_VIAGEM) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = com.example.ui.i18n.tr("Evolução do Lucro", "Profit Trend", "Evolución de Ganancia"),
                        subtitle = when (state.reportPeriodType) {
                            ReportPeriodType.SEMANAL -> com.example.ui.i18n.tr("Saldo diário", "Daily balance", "Saldo diario")
                            ReportPeriodType.MENSAL -> com.example.ui.i18n.tr("Saldo semanal", "Weekly balance", "Saldo semanal")
                            ReportPeriodType.ANUAL -> com.example.ui.i18n.tr("Saldo mensal", "Monthly balance", "Saldo mensual")
                            ReportPeriodType.POR_VIAGEM -> ""
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    FrotaCard {
                        ProfitTrendAreaChart(points = state.reportSeries)
                    }
                }
            }
        }

        // Category Breakdown Donut + Detailed List
        if (summary.categoryBreakdown.isNotEmpty()) {
            item {
                val lang = com.example.ui.i18n.LocalAppLanguage.current
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(title = com.example.ui.i18n.tr("Distribuição de Despesas", "Expense Breakdown", "Distribución de Gastos"))
                    Spacer(Modifier.height(8.dp))
                    FrotaCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            ExpenseDonutChart(
                                breakdown = summary.categoryBreakdown,
                                totalExpenses = summary.expenses
                            )
                            summary.categoryBreakdown.forEach { cat ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(categoryColor(cat.category))
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(com.example.ui.i18n.AppLocale.expenseCategoryLabel(cat.category, lang), style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Text(
                                        "${formatCurrency(cat.amount)} (${(cat.fraction * 100).toInt()}%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Truck Performance Comparison (when inspecting whole fleet with multiple trucks)
        if (state.selectedTruckId == null && state.truckPerformances.size > 1) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = com.example.ui.i18n.tr("Rentabilidade por Caminhão", "Profitability by Truck", "Rentabilidad por Camión"),
                        subtitle = com.example.ui.i18n.tr("Lucro líquido acumulado na frota", "Accumulated fleet net profit", "Ganancia neta acumulada de la flota")
                    )
                    Spacer(Modifier.height(8.dp))
                    FrotaCard {
                        TruckComparisonBars(performances = state.truckPerformances)
                    }
                }
            }
        }

        // Trips Breakdown Section
        item {
            SectionHeader(
                title = if (state.reportPeriodType == ReportPeriodType.POR_VIAGEM) {
                    com.example.ui.i18n.tr("Viagens em Aberto (${state.reportCompletedTrips.size})", "Open Trips (${state.reportCompletedTrips.size})", "Viajes Abiertos (${state.reportCompletedTrips.size})")
                } else {
                    com.example.ui.i18n.tr("Viagens do Período (${state.reportCompletedTrips.size})", "Trips in Period (${state.reportCompletedTrips.size})", "Viajes del Período (${state.reportCompletedTrips.size})")
                },
                subtitle = if (state.reportPeriodType == ReportPeriodType.POR_VIAGEM) {
                    com.example.ui.i18n.tr("Cálculo da viagem em andamento", "Active trip calculation", "Cálculo del viaje en curso")
                } else {
                    com.example.ui.i18n.tr("Inclui despesas, manutenções e diárias avulsas nos totais acima", "Totals above include standalone expenses, maintenance and daily income", "Los totales incluyen gastos, mantenimientos y viáticos sueltos")
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (state.reportCompletedTrips.isEmpty()) {
            val hasStandaloneTotals = summary.revenue > 0.0 || summary.expenses > 0.0
            item {
                EmptyStatePanel(
                    title = if (state.reportPeriodType == ReportPeriodType.POR_VIAGEM) {
                        com.example.ui.i18n.tr("Nenhuma viagem em aberto", "No open trips", "Ningún viaje abierto")
                    } else if (hasStandaloneTotals) {
                        com.example.ui.i18n.tr("Lançamentos avulsos contabilizados", "Standalone entries counted", "Registros sueltos contabilizados")
                    } else {
                        com.example.ui.i18n.tr("Nenhuma viagem neste período", "No trips in this period", "Ningún viaje en este período")
                    },
                    description = if (state.reportPeriodType == ReportPeriodType.POR_VIAGEM) {
                        com.example.ui.i18n.tr(
                            "Abra uma nova viagem para acompanhar o cálculo em tempo real.",
                            "Open a new trip to track live calculations.",
                            "Abre un nuevo viaje para ver el cálculo en tiempo real."
                        )
                    } else if (hasStandaloneTotals) {
                        com.example.ui.i18n.tr(
                            "Não há viagens neste período, mas todas as despesas, manutenções e diárias lançadas já estão somadas nos totais acima.",
                            "No trips in this period, but all logged expenses, maintenance and daily income are included in the totals above.",
                            "No hay viajes en este período, pero todos los gastos, mantenimientos y viáticos están sumados arriba."
                        )
                    } else {
                        com.example.ui.i18n.tr(
                            "Registre viagens, despesas, manutenções ou diárias para ver o relatório financeiro consolidado.",
                            "Log trips, expenses, maintenance or daily income to see your consolidated report.",
                            "Registra viajes, gastos, mantenimientos o viáticos para ver el informe consolidado."
                        )
                    },
                    buttonLabel = if (!isDriverMode && state.trucks.isNotEmpty()) com.example.ui.i18n.tr("Registrar Frete", "Log Freight", "Registrar Flete") else null,
                    onButtonClick = if (!isDriverMode && state.trucks.isNotEmpty()) onAddTrip else null,
                    showIllustration = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(state.reportCompletedTrips, key = { "rep_trip_${it.trip.id}" }) { ts ->
                TripSummaryRowCard(
                    summary = ts,
                    onClick = { onOpenTripDetail(ts) },
                    onShare = if (ts.trip.status == com.example.data.local.TripStatus.CONCLUIDA ||
                        ts.trip.status == com.example.data.local.TripStatus.EM_ANDAMENTO
                    ) {
                        { onShareTrip(ts) }
                    } else null,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
