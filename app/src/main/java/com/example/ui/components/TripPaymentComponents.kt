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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.FreightDirection
import com.example.data.local.TripEntity
import com.example.data.local.TripFreightEntity
import com.example.data.model.DateHelpers
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme
import java.util.Calendar
import java.util.concurrent.TimeUnit

private enum class BalanceReminderTone {
    SETTLED, OVERDUE, DUE_TODAY, UPCOMING, UNSET
}

private data class BalanceReminderInfo(
    val tone: BalanceReminderTone,
    val title: String,
    val subtitle: String
)

private fun resolveBalanceReminder(
    balanceAmount: Double,
    balanceReceived: Boolean,
    balanceDueDateMillis: Long?,
    lang: AppLanguage
): BalanceReminderInfo {
    if (balanceReceived || balanceAmount <= 0.0) {
        return BalanceReminderInfo(
            tone = BalanceReminderTone.SETTLED,
            title = AppLocale.tr(lang, "Saldo quitado", "Balance settled", "Saldo liquidado"),
            subtitle = AppLocale.tr(lang, "Valor total do frete já recebido", "Total freight amount received", "Monto total del flete recibido")
        )
    }
    val dueMillis = balanceDueDateMillis
        ?: return BalanceReminderInfo(
            tone = BalanceReminderTone.UNSET,
            title = AppLocale.tr(lang, "Lembrete do saldo sem data", "Balance reminder has no date", "Recordatorio de saldo sin fecha"),
            subtitle = AppLocale.tr(lang, "Toque para definir previsão de pagamento do saldo", "Tap to set balance payment date", "Toque para definir fecha de pago del saldo")
        )

    val todayCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val dueCal = Calendar.getInstance().apply {
        timeInMillis = dueMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val diffDays = TimeUnit.MILLISECONDS.toDays(dueCal.timeInMillis - todayCal.timeInMillis)
    val dateLabel = formatDate(dueMillis)

    return when {
        diffDays < 0 -> BalanceReminderInfo(
            tone = BalanceReminderTone.OVERDUE,
            title = AppLocale.tr(
                lang,
                "Saldo atrasado há ${-diffDays} dia${if (-diffDays == 1L) "" else "s"}",
                "Balance overdue by ${-diffDays} day${if (-diffDays == 1L) "" else "s"}",
                "Saldo vencido hace ${-diffDays} día${if (-diffDays == 1L) "" else "s"}"
            ),
            subtitle = AppLocale.tr(lang, "Previsto para $dateLabel • ${formatCurrency(balanceAmount)}", "Due $dateLabel • ${formatCurrency(balanceAmount)}", "Previsto $dateLabel • ${formatCurrency(balanceAmount)}")
        )
        diffDays == 0L -> BalanceReminderInfo(
            tone = BalanceReminderTone.DUE_TODAY,
            title = AppLocale.tr(lang, "Recebimento do saldo hoje!", "Balance due today!", "¡Saldo vence hoy!"),
            subtitle = AppLocale.tr(lang, "Data: $dateLabel • ${formatCurrency(balanceAmount)}", "Date: $dateLabel • ${formatCurrency(balanceAmount)}", "Fecha: $dateLabel • ${formatCurrency(balanceAmount)}")
        )
        diffDays <= 3L -> BalanceReminderInfo(
            tone = BalanceReminderTone.DUE_TODAY,
            title = AppLocale.tr(lang, "Saldo em $diffDays dia${if (diffDays == 1L) "" else "s"}", "Balance due in $diffDays day${if (diffDays == 1L) "" else "s"}", "Saldo en $diffDays día${if (diffDays == 1L) "" else "s"}"),
            subtitle = AppLocale.tr(lang, "Lembrete: $dateLabel • ${formatCurrency(balanceAmount)}", "Reminder: $dateLabel • ${formatCurrency(balanceAmount)}", "Aviso: $dateLabel • ${formatCurrency(balanceAmount)}")
        )
        else -> BalanceReminderInfo(
            tone = BalanceReminderTone.UPCOMING,
            title = AppLocale.tr(lang, "Lembrete em $diffDays dias", "Reminder in $diffDays days", "Aviso en $diffDays días"),
            subtitle = AppLocale.tr(lang, "Previsto para $dateLabel • ${formatCurrency(balanceAmount)}", "Due $dateLabel • ${formatCurrency(balanceAmount)}", "Previsto $dateLabel • ${formatCurrency(balanceAmount)}")
        )
    }
}

@Composable
fun FreightDirectionBadge(
    direction: FreightDirection,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (direction) {
        FreightDirection.IDA -> Triple(
            FrotaTheme.extra.infoContainer,
            FrotaTheme.extra.info,
            Icons.AutoMirrored.Rounded.ArrowForward
        )
        FreightDirection.VOLTA -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.AutoMirrored.Rounded.ArrowBack
        )
    }

    val pill: @Composable () -> Unit = {
        Surface(
            color = bg,
            shape = RoundedCornerShape(999.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                val dirLabel = AppLocale.freightDirectionLabel(direction, LocalAppLanguage.current)
                Icon(
                    imageVector = icon,
                    contentDescription = dirLabel,
                    tint = fg,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = dirLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }

    if (onClick != null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        ) {
            pill()
        }
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        ) {
            pill()
        }
    }
}

@Composable
fun TripPaymentPartitionsCard(
    trip: TripEntity,
    onToggleAdvance: () -> Unit,
    onToggleBalance: () -> Unit,
    onEditPayment: () -> Unit,
    onEditFreight: (() -> Unit)? = null,
    onToggleDirection: (() -> Unit)? = null,
    headerLabel: String = tr("Frete Principal", "Main Freight", "Flete Principal"),
    readOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    FreightPaymentPartitionCardContent(
        tagPrefix = "trip_${trip.id}",
        headerLabel = headerLabel,
        routeText = "${trip.origin} → ${trip.destination}",
        direction = trip.direction,
        freightValue = trip.freightValue,
        advanceAmount = trip.safeAdvanceAmount,
        balanceAmount = trip.balanceAmount,
        totalReceivedAmount = trip.totalReceivedAmount,
        paymentProgressFraction = trip.paymentProgressFraction,
        advanceReceived = trip.advanceReceived,
        balanceReceived = trip.balanceReceived,
        balanceDueDateMillis = trip.balanceDueDateMillis,
        balanceReminderNote = trip.balanceReminderNote,
        subtitleMeta = listOfNotNull(
            trip.clientName.takeIf { it.isNotBlank() && it != "Cliente Direto" },
            trip.cargoType.takeIf { it.isNotBlank() && it != "Carga Geral" },
            trip.odometerStartKm.takeIf { it > 0L }?.let { formatKm(it) }
        ).joinToString(" • ").ifBlank { null },
        onToggleAdvance = onToggleAdvance,
        onToggleBalance = onToggleBalance,
        onEditPayment = onEditPayment,
        onEditFreight = onEditFreight,
        onToggleDirection = onToggleDirection,
        onDelete = null,
        readOnly = readOnly,
        modifier = modifier
    )
}

@Composable
fun ExtraFreightPaymentPartitionsCard(
    freight: TripFreightEntity,
    indexNumber: Int,
    onToggleAdvance: () -> Unit,
    onToggleBalance: () -> Unit,
    onEditPayment: () -> Unit,
    onEditFreight: () -> Unit,
    onToggleDirection: () -> Unit,
    onDeleteFreight: () -> Unit,
    readOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    FreightPaymentPartitionCardContent(
        tagPrefix = "extra_freight_${freight.id}",
        headerLabel = tr("Frete $indexNumber", "Freight $indexNumber", "Flete $indexNumber"),
        routeText = "${freight.origin} → ${freight.destination}",
        direction = freight.direction,
        freightValue = freight.freightValue,
        advanceAmount = freight.safeAdvanceAmount,
        balanceAmount = freight.balanceAmount,
        totalReceivedAmount = freight.totalReceivedAmount,
        paymentProgressFraction = freight.paymentProgressFraction,
        advanceReceived = freight.advanceReceived,
        balanceReceived = freight.balanceReceived,
        balanceDueDateMillis = freight.balanceDueDateMillis,
        balanceReminderNote = freight.balanceReminderNote,
        subtitleMeta = listOfNotNull(
            freight.dateMillis?.let { formatDate(it) },
            freight.clientName.takeIf { it.isNotBlank() },
            freight.cargoType.takeIf { it.isNotBlank() },
            freight.odometerKm?.takeIf { it > 0L }?.let { formatKm(it) }
        ).joinToString(" • ").ifBlank { null },
        onToggleAdvance = onToggleAdvance,
        onToggleBalance = onToggleBalance,
        onEditPayment = onEditPayment,
        onEditFreight = onEditFreight,
        onToggleDirection = onToggleDirection,
        onDelete = onDeleteFreight,
        readOnly = readOnly,
        modifier = modifier
    )
}

@Composable
private fun FreightPaymentPartitionCardContent(
    tagPrefix: String,
    headerLabel: String,
    routeText: String,
    direction: FreightDirection,
    freightValue: Double,
    advanceAmount: Double,
    balanceAmount: Double,
    totalReceivedAmount: Double,
    paymentProgressFraction: Float,
    advanceReceived: Boolean,
    balanceReceived: Boolean,
    balanceDueDateMillis: Long?,
    balanceReminderNote: String,
    subtitleMeta: String?,
    onToggleAdvance: () -> Unit,
    onToggleBalance: () -> Unit,
    onEditPayment: () -> Unit,
    onEditFreight: (() -> Unit)? = null,
    onToggleDirection: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    readOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val advPct = if (freightValue > 0.0) ((advanceAmount / freightValue) * 100).toInt() else 0
    val balPct = (100 - advPct).coerceIn(0, 100)
    val reminder = remember(balanceAmount, balanceReceived, balanceDueDateMillis, lang) {
        resolveBalanceReminder(balanceAmount, balanceReceived, balanceDueDateMillis, lang)
    }

    val (remBg, remFg, remIcon) = when (reminder.tone) {
        BalanceReminderTone.SETTLED -> Triple(
            FrotaTheme.extra.profitContainer,
            FrotaTheme.extra.profit,
            Icons.Rounded.EventAvailable
        )
        BalanceReminderTone.OVERDUE -> Triple(
            FrotaTheme.extra.lossContainer,
            FrotaTheme.extra.loss,
            Icons.Rounded.NotificationsActive
        )
        BalanceReminderTone.DUE_TODAY -> Triple(
            FrotaTheme.extra.warningContainer,
            FrotaTheme.extra.warning,
            Icons.Rounded.NotificationsActive
        )
        BalanceReminderTone.UPCOMING -> Triple(
            FrotaTheme.extra.infoContainer,
            FrotaTheme.extra.info,
            Icons.Rounded.Schedule
        )
        BalanceReminderTone.UNSET -> Triple(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Schedule
        )
    }

    FrotaCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Top badge row: Ida/Volta + Label + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    FreightDirectionBadge(
                        direction = direction,
                        onClick = if (readOnly) null else onToggleDirection,
                        testTag = "direction_badge_$tagPrefix"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routeText,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val metaLine = listOfNotNull(
                            headerLabel,
                            subtitleMeta
                        ).joinToString(" • ")
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (readOnly) {
                    CompanyLockedCue(modifier = Modifier.padding(end = 6.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEditFreight ?: onEditPayment,
                            modifier = Modifier.testTag("edit_$tagPrefix")
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = tr("Editar frete", "Edit freight", "Editar flete"),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (onDelete != null) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.testTag("delete_$tagPrefix")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = tr("Remover frete", "Remove freight", "Quitar flete"),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Received summary line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = tr(
                            "Recebido ${formatCurrency(totalReceivedAmount)} de ${formatCurrency(freightValue)}",
                            "Received ${formatCurrency(totalReceivedAmount)} of ${formatCurrency(freightValue)}",
                            "Recibido ${formatCurrency(totalReceivedAmount)} de ${formatCurrency(freightValue)}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${(paymentProgressFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (paymentProgressFraction >= 1f) FrotaTheme.extra.profit else MaterialTheme.colorScheme.primary
                )
            }

            // Payment Progress Bar
            LinearProgressIndicator(
                progress = { paymentProgressFraction },
                color = if (paymentProgressFraction >= 1f) FrotaTheme.extra.profit else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            // Two Partitions: Adiantamento | Saldo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PaymentPartitionTile(
                    title = tr("Adiantamento ($advPct%)", "Advance ($advPct%)", "Anticipo ($advPct%)"),
                    amount = formatCurrency(advanceAmount),
                    isReceived = advanceReceived,
                    pendingLabel = if (advanceAmount <= 0.0) tr("Não definido", "Not set", "No definido") else tr("Pendente", "Pending", "Pendiente"),
                    onToggle = onToggleAdvance,
                    enabled = !readOnly && advanceAmount > 0.0,
                    testTag = "toggle_advance_$tagPrefix",
                    modifier = Modifier.weight(1f)
                )
                PaymentPartitionTile(
                    title = tr("Saldo ($balPct%)", "Balance ($balPct%)", "Saldo ($balPct%)"),
                    amount = formatCurrency(balanceAmount),
                    isReceived = balanceReceived || balanceAmount <= 0.0,
                    pendingLabel = tr("A receber", "Receivable", "Por cobrar"),
                    onToggle = onToggleBalance,
                    enabled = !readOnly && balanceAmount > 0.0,
                    testTag = "toggle_balance_$tagPrefix",
                    modifier = Modifier.weight(1f)
                )
            }

            // Balance Reminder Strip
            Surface(
                color = remBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .then(if (!readOnly) Modifier.clickable(onClick = onEditPayment) else Modifier)
                    .testTag("balance_reminder_banner_$tagPrefix")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(remFg.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            remIcon,
                            contentDescription = null,
                            tint = remFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = remFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = reminder.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = remFg.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (balanceReminderNote.isNotBlank() && !balanceReceived) {
                            Text(
                                text = balanceReminderNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = remFg.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (!balanceReceived && balanceAmount > 0.0) {
                        Text(
                            text = tr("Lembrete", "Reminder", "Aviso"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = remFg,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentPartitionTile(
    title: String,
    amount: String,
    isReceived: Boolean,
    pendingLabel: String,
    onToggle: () -> Unit,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isReceived) FrotaTheme.extra.profit.copy(alpha = 0.45f) else FrotaTheme.extra.borderSubtle
    val bgColor = if (isReceived) FrotaTheme.extra.profitContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val statusColor = if (isReceived) FrotaTheme.extra.profit else FrotaTheme.extra.warning

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onToggle)
            .padding(12.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isReceived) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (isReceived) tr("Recebido", "Received", "Recibido") else pendingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripPaymentSheet(
    trip: TripEntity,
    onDismiss: () -> Unit,
    onSave: (
        advanceAmount: Double,
        advanceReceived: Boolean,
        balanceReceived: Boolean,
        balanceDueDateMillis: Long?,
        balanceReminderNote: String
    ) -> Unit
) {
    PaymentFormSheet(
        routeSubtitle = "${trip.origin} → ${trip.destination} (${com.example.ui.i18n.AppLocale.freightDirectionLabel(trip.direction, com.example.ui.i18n.LocalAppLanguage.current)})",
        freightValue = trip.freightValue,
        initialAdvanceAmount = trip.advanceAmount,
        initialAdvanceReceived = trip.advanceReceived,
        initialBalanceReceived = trip.balanceReceived,
        initialDueDateMillis = trip.balanceDueDateMillis,
        initialReminderNote = trip.balanceReminderNote,
        onDismiss = onDismiss,
        onSave = onSave
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtraFreightPaymentSheet(
    freight: TripFreightEntity,
    onDismiss: () -> Unit,
    onSave: (
        advanceAmount: Double,
        advanceReceived: Boolean,
        balanceReceived: Boolean,
        balanceDueDateMillis: Long?,
        balanceReminderNote: String
    ) -> Unit
) {
    PaymentFormSheet(
        routeSubtitle = "${freight.origin} → ${freight.destination} (${com.example.ui.i18n.AppLocale.freightDirectionLabel(freight.direction, com.example.ui.i18n.LocalAppLanguage.current)})",
        freightValue = freight.freightValue,
        initialAdvanceAmount = freight.advanceAmount,
        initialAdvanceReceived = freight.advanceReceived,
        initialBalanceReceived = freight.balanceReceived,
        initialDueDateMillis = freight.balanceDueDateMillis,
        initialReminderNote = freight.balanceReminderNote,
        onDismiss = onDismiss,
        onSave = onSave
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentFormSheet(
    routeSubtitle: String,
    freightValue: Double,
    initialAdvanceAmount: Double,
    initialAdvanceReceived: Boolean,
    initialBalanceReceived: Boolean,
    initialDueDateMillis: Long?,
    initialReminderNote: String,
    onDismiss: () -> Unit,
    onSave: (
        advanceAmount: Double,
        advanceReceived: Boolean,
        balanceReceived: Boolean,
        balanceDueDateMillis: Long?,
        balanceReminderNote: String
    ) -> Unit
) {
    val lang = LocalAppLanguage.current
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var advanceText by remember {
        mutableStateOf(
            if (initialAdvanceAmount > 0.0) "%.2f".format(initialAdvanceAmount).replace(".", ",") else ""
        )
    }
    var advanceReceived by remember { mutableStateOf(initialAdvanceReceived) }
    var balanceReceived by remember { mutableStateOf(initialBalanceReceived) }
    var dueDateMillis by remember { mutableStateOf(initialDueDateMillis) }
    var reminderNote by remember { mutableStateOf(initialReminderNote) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedAdvance = (parseDecimalInput(advanceText) ?: 0.0).coerceIn(0.0, freightValue)
    val computedBalance = (freightValue - parsedAdvance).coerceAtLeast(0.0)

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
                text = tr("Adiantamento e Lembrete do Saldo", "Advance & Balance Reminder", "Anticipo y Recordatorio de Saldo"),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "$routeSubtitle • ${tr("Frete", "Freight", "Flete")}: ${formatCurrency(freightValue)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Text(tr("Percentual Rápido do Adiantamento", "Quick Advance Percentage", "Porcentaje Rápido del Anticipo"), style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 70, 80, 90, 100).forEach { pct ->
                    val target = freightValue * (pct / 100.0)
                    FilterChip(
                        selected = kotlin.math.abs(parsedAdvance - target) < 0.05 && advanceText.isNotBlank(),
                        onClick = {
                            advanceText = "%.2f".format(target).replace(".", ",")
                            errorMsg = null
                        },
                        label = { Text("$pct%") }
                    )
                }
            }

            OutlinedTextField(
                value = advanceText,
                onValueChange = { advanceText = it; errorMsg = null },
                label = { Text(tr("Valor do Adiantamento (R$)", "Advance Amount ($)", "Monto del Anticipo ($)")) },
                placeholder = { Text("0,00") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = if (!balanceReceived && computedBalance > 0.0) ImeAction.Next else ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Next) },
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier.fillMaxWidth().testTag("payment_advance_input")
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tr("Saldo restante", "Remaining balance", "Saldo restante"), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        formatCurrency(computedBalance),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (balanceReceived || computedBalance <= 0.0) FrotaTheme.extra.profit else FrotaTheme.extra.warning
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = advanceReceived, onCheckedChange = { advanceReceived = it })
                Text(tr("Adiantamento já recebido", "Advance already received", "Anticipo ya recibido"), style = MaterialTheme.typography.bodyMedium)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = balanceReceived, onCheckedChange = { balanceReceived = it })
                Text(tr("Saldo já recebido (frete quitado)", "Balance received (freight settled)", "Saldo ya recibido (flete liquidado)"), style = MaterialTheme.typography.bodyMedium)
            }

            if (!balanceReceived && computedBalance > 0.0) {
                Text(tr("Lembrete de Recebimento do Saldo", "Balance Payment Reminder", "Recordatorio de Cobro del Saldo"), style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateSelectorField(
                        label = if (dueDateMillis == null) tr("Definir data do lembrete", "Set reminder date", "Definir fecha del aviso") else tr("Lembrete do Saldo", "Balance Reminder", "Aviso de Saldo"),
                        dateMillis = dueDateMillis ?: DateHelpers.todayNoonMillis(),
                        onDateSelected = { dueDateMillis = it },
                        modifier = Modifier.weight(1f)
                    )
                    if (dueDateMillis != null) {
                        IconButton(onClick = { dueDateMillis = null }) {
                            Icon(Icons.Rounded.Clear, contentDescription = tr("Limpar data do lembrete", "Clear reminder date", "Limpiar fecha del aviso"))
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
                                dueDateMillis = cal.timeInMillis
                            },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = reminderNote,
                    onValueChange = { reminderNote = it },
                    label = { Text(tr("Observação do lembrete (opcional)", "Reminder note (optional)", "Nota del aviso (opcional)")) },
                    placeholder = { Text(tr("Ex: Pagar após envio do canhoto", "E.g.: Pay after delivery receipt", "Ej: Pagar tras enviar comprobante")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth().testTag("payment_reminder_note_input")
                )
            }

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
                    Text(tr("Cancelar", "Cancel", "Cancelar"))
                }
                Button(
                    onClick = {
                        val rawAdv = if (advanceText.isBlank()) 0.0 else parseDecimalInput(advanceText)
                        when {
                            rawAdv == null || rawAdv < 0.0 -> errorMsg = AppLocale.tr(lang, "Informe um valor de adiantamento válido.", "Enter a valid advance amount.", "Ingrese un monto de anticipo válido.")
                            rawAdv > freightValue -> errorMsg = AppLocale.tr(lang, "O adiantamento não pode ser maior que o valor do frete.", "Advance cannot exceed freight value.", "El anticipo no puede superar el valor del flete.")
                            else -> onSave(rawAdv, advanceReceived, balanceReceived, dueDateMillis, reminderNote)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_payment_button")
                ) {
                    Text(tr("Salvar", "Save", "Guardar"))
                }
            }
        }
    }
}
