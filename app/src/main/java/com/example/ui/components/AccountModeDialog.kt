package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.AccountMode
import com.example.ui.i18n.tr

@Composable
fun AccountModeOnboardingDialog(
    onSelectMode: (AccountMode) -> Unit
) {
    AlertDialog(
        onDismissRequest = { /* Mandatory first-run choice */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = {
            Text(
                text = tr(
                    pt = "Como você usa o app?",
                    en = "How do you use the app?",
                    es = "¿Cómo usas la app?"
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = tr(
                        pt = "Escolha seu perfil de uso. Você poderá consultar essa opção em Configurações.",
                        en = "Choose your usage profile. You can view this option later in Settings.",
                        es = "Elige tu perfil de uso. Podrás ver esta opción en Ajustes."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AccountModeOptionCard(
                    title = tr(pt = "Motorista", en = "Driver", es = "Conductor"),
                    subtitle = tr(
                        pt = "Uso individual — cadastro de até 1 placa de veículo.",
                        en = "Individual use — register up to 1 vehicle plate.",
                        es = "Uso individual — registro de hasta 1 matrícula."
                    ),
                    icon = Icons.Outlined.LocalShipping,
                    testTag = "account_mode_driver_card",
                    onClick = { onSelectMode(AccountMode.DRIVER) }
                )

                AccountModeOptionCard(
                    title = tr(pt = "Empresa", en = "Company", es = "Empresa"),
                    subtitle = tr(
                        pt = "Gestão de frota — cadastre quantas placas precisar.",
                        en = "Fleet management — register as many plates as needed.",
                        es = "Gestión de flota — registra todas las matrículas que necesites."
                    ),
                    icon = Icons.Outlined.Business,
                    testTag = "account_mode_company_card",
                    onClick = { onSelectMode(AccountMode.COMPANY) }
                )
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun AccountModeOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
