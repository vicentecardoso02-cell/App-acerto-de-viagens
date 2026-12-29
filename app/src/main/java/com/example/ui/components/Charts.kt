package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryBreakdown
import com.example.data.model.FinancialPeriodPoint
import com.example.data.model.TruckPerformance
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme

@Composable
fun RevenueExpenseBarChart(
    points: List<FinancialPeriodPoint>,
    modifier: Modifier = Modifier
) {
    val profitColor = FrotaTheme.extra.profit
    val lossColor = FrotaTheme.extra.loss
    val gridColor = FrotaTheme.extra.borderSubtle

    val progress = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessLow))
    }

    val maxVal = remember(points) {
        points.maxOfOrNull { maxOf(it.revenue, it.expenses) }?.coerceAtLeast(100.0) ?: 100.0
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = profitColor, label = tr("Receita", "Revenue", "Ingresos"))
            ChartLegendItem(color = lossColor, label = tr("Despesas", "Expenses", "Gastos"))
        }
        Spacer(Modifier.height(12.dp))

        if (points.all { it.revenue == 0.0 && it.expenses == 0.0 }) {
            ChartEmptyPlaceholder(tr("Sem movimentação financeira neste período.", "No financial activity in this period.", "Sin movimientos financieros en este período."))
            return@Column
        }

        Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val h = size.height - 8.dp.toPx()
                val w = size.width
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                for (i in 0..3) {
                    val y = (h / 3f) * i + 4.dp.toPx()
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (i == 3) null else dash
                    )
                }

                val count = points.size.coerceAtLeast(1)
                val slotWidth = w / count
                val barWidth = (slotWidth * 0.28f).coerceIn(6.dp.toPx(), 18.dp.toPx())
                val gap = 3.dp.toPx()
                val baseY = h + 4.dp.toPx()

                points.forEachIndexed { index, pt ->
                    val centerX = slotWidth * index + slotWidth / 2f
                    val revH = ((pt.revenue / maxVal) * h * progress.value).toFloat().coerceAtLeast(0f)
                    val expH = ((pt.expenses / maxVal) * h * progress.value).toFloat().coerceAtLeast(0f)

                    if (revH > 0f) {
                        drawRoundRect(
                            color = profitColor,
                            topLeft = Offset(centerX - barWidth - gap / 2f, baseY - revH),
                            size = Size(barWidth, revH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                    if (expH > 0f) {
                        drawRoundRect(
                            color = lossColor,
                            topLeft = Offset(centerX + gap / 2f, baseY - expH),
                            size = Size(barWidth, expH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ProfitTrendAreaChart(
    points: List<FinancialPeriodPoint>,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val profitColor = FrotaTheme.extra.profit
    val lossColor = FrotaTheme.extra.loss
    val gridColor = FrotaTheme.extra.borderSubtle
    val surfaceColor = MaterialTheme.colorScheme.surface

    val progress = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessLow))
    }

    if (points.all { it.revenue == 0.0 && it.expenses == 0.0 }) {
        ChartEmptyPlaceholder(tr("Registre fretes ou despesas para acompanhar a evolução do lucro.", "Log freights or expenses to track profit trends.", "Registra fletes o gastos para seguir la evolución de las ganancias."))
        return
    }

    val minVal = remember(points) { points.minOfOrNull { it.profit }?.coerceAtMost(0.0) ?: 0.0 }
    val maxVal = remember(points) { points.maxOfOrNull { it.profit }?.coerceAtLeast(100.0) ?: 100.0 }
    val range = (maxVal - minVal).coerceAtLeast(100.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${tr("Máx", "Max", "Máx")}: ${formatCompactCurrency(maxVal)}",
                style = MaterialTheme.typography.labelSmall,
                color = profitColor
            )
            if (minVal < 0.0) {
                Text(
                    text = "${tr("Mín", "Min", "Mín")}: ${formatCompactCurrency(minVal)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = lossColor
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
        ) {
            val padY = 12.dp.toPx()
            val usableH = size.height - padY * 2
            val w = size.width
            val zeroY = padY + ((maxVal - 0.0) / range * usableH).toFloat()

            drawLine(
                color = gridColor,
                start = Offset(0f, zeroY),
                end = Offset(w, zeroY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size <= 1) w / 2f else (w / (points.size - 1)) * idx
                val rawY = padY + ((maxVal - pt.profit) / range * usableH).toFloat()
                val animY = zeroY + (rawY - zeroY) * progress.value
                Offset(x, animY)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, zeroY)
                    lineTo(coords.first().x, zeroY)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                        startY = 0f,
                        endY = size.height
                    )
                )
                drawPath(
                    path = linePath,
                    color = accent,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            coords.forEachIndexed { idx, offset ->
                val dotColor = if (points[idx].profit >= 0) profitColor else lossColor
                drawCircle(color = surfaceColor, radius = 6.dp.toPx(), center = offset)
                drawCircle(color = dotColor, radius = 4.dp.toPx(), center = offset)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ExpenseDonutChart(
    breakdown: List<CategoryBreakdown>,
    totalExpenses: Double,
    modifier: Modifier = Modifier
) {
    if (breakdown.isEmpty() || totalExpenses <= 0.0) {
        ChartEmptyPlaceholder(tr("Nenhuma despesa registrada no período.", "No expenses recorded in this period.", "Ningún gasto registrado en el período."))
        return
    }

    val progress = remember(breakdown) { Animatable(0f) }
    LaunchedEffect(breakdown) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessVeryLow))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(132.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(132.dp)) {
                val strokeWidth = 20.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                var startAngle = -90f
                val totalSweep = 360f * progress.value

                var drawn = 0f
                breakdown.forEach { item ->
                    val segSweep = (item.fraction * 360f).coerceAtMost((totalSweep - drawn).coerceAtLeast(0f))
                    if (segSweep > 0.5f) {
                        drawArc(
                            color = categoryColor(item.category),
                            startAngle = startAngle,
                            sweepAngle = (segSweep - 2f).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                    startAngle += segSweep
                    drawn += segSweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TOTAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatCompactCurrency(totalExpenses),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            breakdown.take(5).forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(categoryColor(item.category))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = com.example.ui.i18n.AppLocale.expenseCategoryLabel(item.category, com.example.ui.i18n.LocalAppLanguage.current),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${(item.fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun TruckComparisonBars(
    performances: List<TruckPerformance>,
    modifier: Modifier = Modifier
) {
    if (performances.isEmpty()) {
        ChartEmptyPlaceholder(tr("Cadastre caminhões para comparar rentabilidade.", "Register trucks to compare profitability.", "Registra camiones para comparar rentabilidad."))
        return
    }
    val maxAbs = performances.maxOfOrNull { kotlin.math.abs(it.netProfit) }?.coerceAtLeast(1.0) ?: 1.0
    val profitColor = FrotaTheme.extra.profit
    val lossColor = FrotaTheme.extra.loss

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        performances.forEach { perf ->
            val fraction = (kotlin.math.abs(perf.netProfit) / maxAbs).toFloat().coerceIn(0f, 1f)
            val barColor = if (perf.netProfit >= 0) profitColor else lossColor
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = perf.truck.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        PlateTag(plate = perf.truck.plate)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatCurrency(perf.netProfit),
                        style = MaterialTheme.typography.labelLarge,
                        color = barColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceAtLeast(if (perf.revenue > 0 || perf.expenses > 0) 0.04f else 0f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(barColor)
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = tr("${perf.tripCount} viagens", "${perf.tripCount} trips", "${perf.tripCount} viajes"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatKm(perf.totalKm),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (perf.avgKmPerLiter > 0.0) {
                        Text(
                            text = "${"%.2f".format(perf.avgKmPerLiter)} km/L",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChartEmptyPlaceholder(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
