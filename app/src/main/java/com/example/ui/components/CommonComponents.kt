package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ExpenseCategory
import com.example.data.local.ExpenseEntity
import com.example.data.local.MaintenanceRecordEntity
import com.example.data.local.TripEntity
import com.example.data.local.TripStatus
import com.example.data.local.TruckEntity
import com.example.data.local.AppLanguage
import com.example.data.model.MaintenanceUrgency
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
import com.example.ui.theme.CommissionOrange
import com.example.ui.theme.ExpenseCrimson
import com.example.ui.theme.FrotaTheme
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InsuranceCyan
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RouteBlue
import com.example.ui.theme.TireTeal
import com.example.ui.theme.TollViolet
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BrLocale = Locale("pt", "BR")

fun formatCurrency(value: Double): String = NumberFormat.getCurrencyInstance(BrLocale).format(value)

fun formatCompactCurrency(value: Double): String {
    val abs = kotlin.math.abs(value)
    val prefix = if (value < 0) "-R$" else "R$"
    return when {
        abs >= 1_000_000 -> "$prefix${"%.1f".format(BrLocale, abs / 1_000_000)}M"
        abs >= 1_000 -> "$prefix${"%.1f".format(BrLocale, abs / 1_000)}k"
        else -> "$prefix${"%.0f".format(BrLocale, abs)}"
    }
}

fun formatKm(value: Long): String = "${NumberFormat.getIntegerInstance(BrLocale).format(value)} km"

fun formatDate(millis: Long): String = SimpleDateFormat("dd/MM/yyyy", BrLocale).format(Date(millis))

fun formatShortDate(millis: Long): String = SimpleDateFormat("dd MMM", BrLocale).format(Date(millis)).replace(".", "")

fun categoryColor(category: ExpenseCategory): Color = when (category) {
    ExpenseCategory.COMBUSTIVEL -> HighwayAmber
    ExpenseCategory.PEDAGIO -> TollViolet
    ExpenseCategory.MANUTENCAO -> ExpenseCrimson
    ExpenseCategory.DIARIA -> RouteBlue
    ExpenseCategory.COMISSAO -> CommissionOrange
    ExpenseCategory.PNEUS -> TireTeal
    ExpenseCategory.SEGURO -> InsuranceCyan
    ExpenseCategory.OUTROS -> Color(0xFF64748B)
}

fun categoryIcon(category: ExpenseCategory): ImageVector = when (category) {
    ExpenseCategory.COMBUSTIVEL -> Icons.Rounded.LocalGasStation
    ExpenseCategory.PEDAGIO -> Icons.Rounded.Toll
    ExpenseCategory.MANUTENCAO -> Icons.Rounded.Build
    ExpenseCategory.DIARIA -> Icons.Rounded.Fastfood
    ExpenseCategory.COMISSAO -> Icons.Rounded.AccountBalanceWallet
    ExpenseCategory.PNEUS -> Icons.Rounded.TireRepair
    ExpenseCategory.SEGURO -> Icons.Rounded.Shield
    ExpenseCategory.OUTROS -> Icons.Rounded.ReceiptLong
}

@Composable
fun FrotaCard(
    modifier: Modifier = Modifier,
    isHighlightedDriver: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val bgColor = if (isHighlightedDriver) {
        FrotaTheme.extra.warningContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isHighlightedDriver) {
        FrotaTheme.extra.warning
    } else {
        FrotaTheme.extra.borderSubtle
    }
    val borderWidth = if (isHighlightedDriver) 1.5.dp else 1.dp
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(bgColor)
        .border(borderWidth, borderColor, shape)
    val finalModifier = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(modifier = finalModifier.padding(16.dp)) {
        content()
    }
}

@Composable
fun DriverEntryBadge(modifier: Modifier = Modifier) {
    StatusBadge(
        text = tr("Motorista", "Driver", "Conductor"),
        textColor = FrotaTheme.extra.warning,
        backgroundColor = FrotaTheme.extra.warningContainer,
        modifier = modifier.border(1.dp, FrotaTheme.extra.warning.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
    )
}

@Composable
fun CompanyLockedCue(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = tr("Lançado pela empresa (somente leitura)", "Added by company (read-only)", "Registrado por la empresa (solo lectura)"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = tr("Empresa", "Company", "Empresa"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun Modifier.driverHighlightRow(isDriverCreated: Boolean): Modifier {
    if (!isDriverCreated) return this
    val shape = RoundedCornerShape(14.dp)
    return this
        .clip(shape)
        .background(FrotaTheme.extra.warningContainer.copy(alpha = 0.55f))
        .border(1.dp, FrotaTheme.extra.warning, shape)
        .padding(horizontal = 10.dp, vertical = 8.dp)
}

@Composable
fun FleetFilterStrip(
    trucks: List<TruckEntity>,
    selectedTruckId: Int?,
    onSelectTruck: (Int?) -> Unit,
    isDriverMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (trucks.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    val selectedTruck = remember(trucks, selectedTruckId, isDriverMode) {
        if (isDriverMode) trucks.firstOrNull { it.id == selectedTruckId } ?: trucks.firstOrNull()
        else trucks.firstOrNull { it.id == selectedTruckId }
    }

    Box(
        modifier = modifier
            .padding(horizontal = 16.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondary,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .then(if (!isDriverMode) Modifier.clickable { expanded = true } else Modifier)
                .testTag("filter_all_fleet")
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalShipping,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (selectedTruck == null) {
                        tr("Frota(${trucks.size})", "Fleet(${trucks.size})", "Flota(${trucks.size})")
                    } else {
                        selectedTruck.plate.uppercase()
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isDriverMode) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = tr("Selecionar veículo", "Select vehicle", "Seleccionar vehículo"),
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (!isDriverMode) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = 240.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = tr("Toda a Frota (${trucks.size})", "All Fleet (${trucks.size})", "Toda la Flota (${trucks.size})"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selectedTruckId == null) FontWeight.Bold else FontWeight.Medium
                        )
                        if (selectedTruckId == null) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = tr("Selecionado", "Selected", "Seleccionado"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.LocalShipping,
                        contentDescription = null,
                        tint = if (selectedTruckId == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                },
                onClick = {
                    onSelectTruck(null)
                    expanded = false
                }
            )
            HorizontalDivider(color = FrotaTheme.extra.borderSubtle.copy(alpha = 0.6f))
            trucks.forEach { truck ->
                val isSelected = selectedTruckId == truck.id
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = truck.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                PlateTag(plate = truck.plate)
                            }
                            if (isSelected) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = tr("Selecionado", "Selected", "Seleccionado"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelectTruck(truck.id)
                        expanded = false
                    },
                    modifier = Modifier.testTag("filter_truck_${truck.id}")
                )
            }
        }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PlateTag(plate: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier.border(1.dp, FrotaTheme.extra.borderSubtle, RoundedCornerShape(6.dp))
    ) {
        Text(
            text = plate.uppercase(),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun MaintenanceUrgencyBadge(urgency: MaintenanceUrgency) {
    val (bg, fg) = when (urgency) {
        MaintenanceUrgency.OK -> FrotaTheme.extra.profitContainer to FrotaTheme.extra.profit
        MaintenanceUrgency.ATENCAO -> FrotaTheme.extra.warningContainer to FrotaTheme.extra.warning
        MaintenanceUrgency.VENCIDA -> FrotaTheme.extra.lossContainer to FrotaTheme.extra.loss
    }
    StatusBadge(text = AppLocale.urgencyLabel(urgency, LocalAppLanguage.current), textColor = fg, backgroundColor = bg)
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("section_action_$title")
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun MetricMiniTile(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    description: String,
    buttonLabel: String? = null,
    onButtonClick: (() -> Unit)? = null,
    showIllustration: Boolean = true,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_road)
    } else {
        null
    }

    FrotaCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showIllustration) {
                AsyncImage(
                    model = R.drawable.img_empty_road,
                    contentDescription = tr("Ilustração de estrada aberta", "Open road illustration", "Ilustración de carretera abierta"),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(Modifier.height(16.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.DirectionsCar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (buttonLabel != null && onButtonClick != null) {
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onButtonClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("empty_state_cta")
                ) {
                    Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

fun isExpenseVisibleForDriver(
    expense: ExpenseEntity,
    tripById: Map<Int, TripEntity>
): Boolean {
    val trip = expense.tripId?.let { tripById[it] }
    return if (trip != null && trip.status == TripStatus.CONCLUIDA) {
        expense.category == ExpenseCategory.COMISSAO
    } else {
        expense.isDriverCreated
    }
}

fun isMaintenanceVisibleForDriver(
    record: MaintenanceRecordEntity,
    tripById: Map<Int, TripEntity>
): Boolean {
    val trip = record.tripId?.let { tripById[it] }
    return if (trip != null && trip.status == TripStatus.CONCLUIDA) {
        false
    } else {
        record.isDriverCreated
    }
}

fun closedTripCommissionNote(
    expense: ExpenseEntity,
    tripById: Map<Int, TripEntity>,
    lang: AppLanguage = AppLanguage.PT
): String? {
    if (expense.category != ExpenseCategory.COMISSAO) return null
    val trip = expense.tripId?.let { tripById[it] } ?: return null
    if (trip.status != TripStatus.CONCLUIDA) return null
    return AppLocale.tr(
        lang,
        "Comissão da viagem fechada (${trip.origin} → ${trip.destination})",
        "Closed trip commission (${trip.origin} → ${trip.destination})",
        "Comisión del viaje cerrado (${trip.origin} → ${trip.destination})"
    )
}

fun expenseCategoryLabelForMode(
    category: ExpenseCategory,
    isDriverMode: Boolean,
    lang: AppLanguage = AppLanguage.PT
): String =
    if (isDriverMode && category == ExpenseCategory.DIARIA) {
        AppLocale.tr(lang, "Gorjeta", "Tip", "Propina")
    } else {
        AppLocale.expenseCategoryLabel(category, lang)
    }

fun expenseDisplayLabelForMode(
    expense: ExpenseEntity,
    isDriverMode: Boolean,
    lang: AppLanguage = AppLanguage.PT
): String =
    if (expense.customCategoryLabel.isNotBlank()) expense.customCategoryLabel
    else expenseCategoryLabelForMode(expense.category, isDriverMode, lang)

