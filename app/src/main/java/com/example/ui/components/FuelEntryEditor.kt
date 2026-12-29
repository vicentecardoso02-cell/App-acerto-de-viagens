package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FuelEntry
import com.example.ui.i18n.tr
import com.example.ui.theme.FrotaTheme

data class FuelRowState(
    val id: Int,
    val fuelType: String = "Diesel S10",
    val valueText: String = "",
    val litersText: String = "",
    val pricePerLiterText: String = "",
    val editedFields: List<String> = emptyList()
) {
    fun toFuelEntry(): FuelEntry? {
        val total = parseDecimalInput(valueText) ?: 0.0
        val liters = parseDecimalInput(litersText) ?: 0.0
        val ppl = parseDecimalInput(pricePerLiterText) ?: 0.0
        val computedTotal = when {
            total > 0.0 -> total
            liters > 0.0 && ppl > 0.0 -> liters * ppl
            else -> 0.0
        }
        val computedLiters = when {
            liters > 0.0 -> liters
            computedTotal > 0.0 && ppl > 0.0 -> computedTotal / ppl
            else -> 0.0
        }
        val computedPpl = when {
            ppl > 0.0 -> ppl
            computedTotal > 0.0 && computedLiters > 0.0 -> computedTotal / computedLiters
            else -> 0.0
        }
        if (computedTotal <= 0.0 && computedLiters <= 0.0) return null
        return FuelEntry(
            fuelType = fuelType.trim().ifBlank { "Diesel S10" },
            totalValue = computedTotal,
            liters = computedLiters,
            pricePerLiter = computedPpl
        )
    }
}

private fun updateFuelField(row: FuelRowState, field: String, newText: String): FuelRowState {
    val updatedRow = when (field) {
        "value" -> row.copy(valueText = newText)
        "liters" -> row.copy(litersText = newText)
        else -> row.copy(pricePerLiterText = newText)
    }
    val parsed = parseDecimalInput(newText)
    val isValid = parsed != null && parsed > 0.0
    val newHistory = row.editedFields.filter { it != field }.toMutableList()
    if (isValid) {
        newHistory.add(field)
        while (newHistory.size > 2) newHistory.removeAt(0)
    }
    val valParsed = parseDecimalInput(updatedRow.valueText)?.takeIf { it > 0.0 }
    val litersParsed = parseDecimalInput(updatedRow.litersText)?.takeIf { it > 0.0 }
    val pplParsed = parseDecimalInput(updatedRow.pricePerLiterText)?.takeIf { it > 0.0 }

    val activePairs = buildSet {
        if (valParsed != null && "value" in newHistory) add("value")
        if (litersParsed != null && "liters" in newHistory) add("liters")
        if (pplParsed != null && "price" in newHistory) add("price")
    }

    if (activePairs.size < 2) {
        return updatedRow.copy(editedFields = newHistory)
    }

    return when {
        "value" in activePairs && "liters" in activePairs && valParsed != null && litersParsed != null -> {
            updatedRow.copy(
                pricePerLiterText = formatFuelDecimal(valParsed / litersParsed, 3),
                editedFields = newHistory
            )
        }
        "liters" in activePairs && "price" in activePairs && litersParsed != null && pplParsed != null -> {
            updatedRow.copy(
                valueText = formatFuelDecimal(litersParsed * pplParsed, 2),
                editedFields = newHistory
            )
        }
        "value" in activePairs && "price" in activePairs && valParsed != null && pplParsed != null -> {
            updatedRow.copy(
                litersText = formatFuelDecimal(valParsed / pplParsed, 2),
                editedFields = newHistory
            )
        }
        else -> updatedRow.copy(editedFields = newHistory)
    }
}

private fun formatFuelDecimal(value: Double, decimals: Int = 2): String {
    if (value <= 0.0 || value.isNaN() || value.isInfinite()) return ""
    return "%.${decimals}f".format(value).replace(".", ",")
}

@Composable
fun MultiFuelEntriesSection(
    rows: List<FuelRowState>,
    availableFuelTypes: List<String>,
    onUpdateRow: (Int, FuelRowState) -> Unit,
    onAddRow: () -> Unit,
    onRemoveRow: (Int) -> Unit,
    onOpenFuelTypeManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var pickingFuelForRowIndex by remember { mutableStateOf<Int?>(null) }

    val totalValue = rows.sumOf { it.toFuelEntry()?.totalValue ?: 0.0 }
    val totalLiters = rows.sumOf { it.toFuelEntry()?.liters ?: 0.0 }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("Combustíveis (${rows.size})", "Fuels (${rows.size})", "Combustibles (${rows.size})"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        rows.forEachIndexed { index, row ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, FrotaTheme.extra.borderSubtle, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (rows.size > 1) tr("Combustível ${index + 1}", "Fuel ${index + 1}", "Combustible ${index + 1}") else tr("Tipo de combustível", "Fuel type", "Tipo de combustible"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (rows.size > 1) {
                            IconButton(
                                onClick = { onRemoveRow(index) },
                                modifier = Modifier.testTag("remove_fuel_row_$index")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = tr("Remover combustível ${index + 1}", "Remove fuel ${index + 1}", "Quitar combustible ${index + 1}"),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Clickable fuel type box
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, FrotaTheme.extra.borderSubtle, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { pickingFuelForRowIndex = index }
                            .testTag("fuel_type_selector_$index")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.LocalGasStation,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = row.fuelType.ifBlank { tr("Selecionar combustível", "Select fuel", "Seleccionar combustible") },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = tr("Escolher combustível", "Choose fuel", "Elegir combustible"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = row.valueText,
                            onValueChange = { newText ->
                                onUpdateRow(index, updateFuelField(row, "value", newText))
                            },
                            label = { Text(tr("Valor (R$)", "Amount ($)", "Monto ($)")) },
                            placeholder = { Text("0,00") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                            modifier = Modifier.weight(1f).testTag("fuel_value_input_$index")
                        )
                        OutlinedTextField(
                            value = row.litersText,
                            onValueChange = { newText ->
                                onUpdateRow(index, updateFuelField(row, "liters", newText))
                            },
                            label = { Text(tr("Litros", "Liters", "Litros")) },
                            placeholder = { Text("0,0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                            modifier = Modifier.weight(0.9f).testTag("fuel_liters_input_$index")
                        )
                    }

                    OutlinedTextField(
                        value = row.pricePerLiterText,
                        onValueChange = { newText ->
                            onUpdateRow(index, updateFuelField(row, "price", newText))
                        },
                        label = { Text(tr("Preço por litro (R$/L)", "Price per liter ($/L)", "Precio por litro ($/L)")) },
                        placeholder = { Text("0,000") },
                        supportingText = {
                            Text(tr("Preencha 2 campos para calcular o 3º automaticamente.", "Fill 2 fields to calculate the 3rd automatically.", "Complete 2 campos para calcular el 3º automáticamente."))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                        modifier = Modifier.fillMaxWidth().testTag("fuel_price_input_$index")
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onAddRow,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("add_another_fuel_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr("Adicionar outro combustível", "Add another fuel", "Agregar otro combustible"))
        }

        val validEntries = rows.mapNotNull { it.toFuelEntry() }
        if (validEntries.isNotEmpty()) {
            val grouped = validEntries.groupBy { it.fuelType.trim().lowercase() }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr("Resumo por combustível", "Summary by fuel", "Resumen por combustible"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    grouped.values.forEach { items ->
                        val fuelName = items.first().fuelType
                        val fuelLiters = items.sumOf { it.liters }
                        val fuelVal = items.sumOf { it.totalValue }
                        val avgPpl = if (fuelLiters > 0.0) fuelVal / fuelLiters else 0.0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fuelName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                val detail = buildList {
                                    if (fuelLiters > 0.0) add("${"%.2f".format(fuelLiters).replace(".", ",")} L")
                                    if (avgPpl > 0.0) add("R$ ${"%.3f".format(avgPpl).replace(".", ",")}/L")
                                }.joinToString(" • ")
                                if (detail.isNotBlank()) {
                                    Text(
                                        text = detail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Text(
                                text = formatCurrency(fuelVal),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    if (grouped.size > 1) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("Total Geral", "Grand Total", "Total General"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = formatCurrency(totalValue),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }

    pickingFuelForRowIndex?.let { rowIdx ->
        val currentRow = rows.getOrNull(rowIdx)
        if (currentRow != null) {
            AlertDialog(
                onDismissRequest = { pickingFuelForRowIndex = null },
                title = { Text(tr("Escolher combustível", "Choose fuel", "Elegir combustible")) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableFuelTypes.forEach { fuel ->
                            val selected = currentRow.fuelType.equals(fuel, ignoreCase = true)
                            Surface(
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateRow(rowIdx, currentRow.copy(fuelType = fuel))
                                        pickingFuelForRowIndex = null
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fuel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = tr("Selecionado", "Selected", "Seleccionado"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Button(
                            onClick = {
                                pickingFuelForRowIndex = null
                                onOpenFuelTypeManager()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("fuel_picker_register_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Cadastrar combustível", "Add fuel type", "Agregar combustible"))
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { pickingFuelForRowIndex = null }) {
                        Text(tr("Fechar", "Close", "Cerrar"))
                    }
                }
            )
        } else {
            pickingFuelForRowIndex = null
        }
    }
}
