package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.GoogleCloudSignInButton
import com.example.data.local.AccountMode
import com.example.data.local.TruckEntity
import com.example.ui.i18n.tr
import com.google.firebase.auth.FirebaseUser

data class ShareTruckAccessPayload(
    val truck: TruckEntity,
    val plainPassword: String? = null,
    val companyName: String = ""
)

@Composable
fun CloudSyncDialog(
    accountMode: AccountMode,
    isGoogleSignedIn: Boolean,
    googleEmail: String?,
    lastCloudSyncMillis: Long,
    isBusy: Boolean,
    statusMessage: String?,
    onGoogleSignedIn: (FirebaseUser) -> Unit,
    onGoogleError: (String) -> Unit,
    onSignOutGoogle: () -> Unit,
    onUploadNow: () -> Unit,
    onDownloadNow: () -> Unit,
    onSyncSharedVehicles: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Sincronização em Nuvem", "Cloud Sync", "Sincronización en la Nube")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = when (accountMode) {
                        AccountMode.COMPANY -> tr(
                            "Conecte sua conta Google para enviar backup da frota e sincronizar veículos compartilhados com motoristas.",
                            "Connect your Google account to back up the fleet and sync vehicles shared with drivers.",
                            "Conecta tu cuenta Google para respaldar la flota y sincronizar vehículos con conductores."
                        )
                        AccountMode.DRIVER -> tr(
                            "Conecte sua conta Google para atualizar o veículo e os dados enviados pela empresa.",
                            "Connect your Google account to update your vehicle and data sent by the company.",
                            "Conecta tu cuenta Google para actualizar el vehículo y datos enviados por la empresa."
                        )
                        else -> tr(
                            "Conecte sua conta Google para manter seus dados salvos e sincronizados em qualquer dispositivo.",
                            "Connect your Google account to keep your data backed up and synced across devices.",
                            "Conecta tu cuenta Google para mantener tus datos guardados y sincronizados."
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                GoogleCloudSignInButton(
                    isSignedIn = isGoogleSignedIn,
                    connectedEmail = googleEmail,
                    isBusy = isBusy,
                    onSignedIn = onGoogleSignedIn,
                    onError = onGoogleError,
                    testTag = "cloud_dialog_google_btn"
                )

                if (lastCloudSyncMillis > 0L) {
                    Text(
                        text = "${tr("Última sincronização", "Last sync", "Última sincronización")}: ${formatDate(lastCloudSyncMillis)} ${formatTimeShort(lastCloudSyncMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (!statusMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (isGoogleSignedIn) {
                    Button(
                        onClick = onUploadNow,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("cloud_upload_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Enviar Backup para Nuvem", "Upload Backup to Cloud", "Subir Copia a la Nube"))
                    }

                    OutlinedButton(
                        onClick = onDownloadNow,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("cloud_download_button")
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Restaurar Backup da Nuvem", "Restore Backup from Cloud", "Restaurar desde la Nube"))
                    }

                    if (accountMode == AccountMode.COMPANY || accountMode == AccountMode.DRIVER) {
                        OutlinedButton(
                            onClick = onSyncSharedVehicles,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("cloud_sync_shared_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (accountMode == AccountMode.COMPANY) {
                                    tr("Publicar Veículos Compartilhados", "Publish Shared Vehicles", "Publicar Vehículos Compartidos")
                                } else {
                                    tr("Sincronizar Veículo da Empresa", "Sync Company Vehicle", "Sincronizar Vehículo de la Empresa")
                                }
                            )
                        }
                    }

                    TextButton(
                        onClick = onSignOutGoogle,
                        enabled = !isBusy,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Desconectar Google", "Disconnect Google", "Desconectar Google"))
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
fun BackupRestoreDialog(
    lastLocalBackupMillis: Long,
    lastCloudSyncMillis: Long,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onOpenCloudSync: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Backup e Restauração", "Backup & Restore", "Copia y Restauración")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = tr(
                        "Salve uma cópia completa dos caminhões, viagens, despesas, manutenções, pneus e lembretes em arquivo JSON no seu aparelho ou no Google Drive.",
                        "Save a full copy of trucks, trips, expenses, maintenance, tires, and reminders as a JSON file on your device or Google Drive.",
                        "Guarda una copia completa de camiones, viajes, gastos, mantenimientos, neumáticos y recordatorios en JSON."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (lastLocalBackupMillis > 0L) {
                    Text(
                        text = "${tr("Último backup em arquivo", "Last file backup", "Última copia en archivo")}: ${formatDate(lastLocalBackupMillis)} ${formatTimeShort(lastLocalBackupMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onExportJson,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("backup_export_json_button")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Fazer Backup (Exportar JSON)", "Create Backup (Export JSON)", "Hacer Copia (Exportar JSON)"))
                }

                OutlinedButton(
                    onClick = onImportJson,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("backup_import_json_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Restaurar Backup (Importar JSON)", "Restore Backup (Import JSON)", "Restaurar Copia (Importar JSON)"))
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = onOpenCloudSync,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("backup_open_cloud_sync_button")
                ) {
                    Text(
                        if (lastCloudSyncMillis > 0L) {
                            tr("Sincronizar na Nuvem (atualizado)", "Sync in Cloud (up to date)", "Sincronizar en la Nube (al día)")
                        } else {
                            tr("Abrir Sincronização em Nuvem", "Open Cloud Sync", "Abrir Sincronización en la Nube")
                        }
                    )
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
fun ShareTruckAccessDialog(
    payload: ShareTruckAccessPayload,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val truck = payload.truck
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Compartilhar Acesso do Veículo", "Share Vehicle Access", "Compartir Acceso del Vehículo")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(truck.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            PlateTag(plate = truck.plate)
                        }
                        if (truck.driverLogin.isNotBlank()) {
                            Text(
                                text = "${tr("Login do Motorista", "Driver Login", "Usuario del Conductor")}: ${truck.driverLogin}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (!payload.plainPassword.isNullOrBlank()) {
                            Text(
                                text = "${tr("Senha", "Password", "Contraseña")}: ${payload.plainPassword}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else if (truck.driverLogin.isNotBlank()) {
                            Text(
                                text = tr(
                                    "Senha: definida no cadastro do veículo (edite para gerar nova senha se necessário).",
                                    "Password: set in vehicle profile (edit to generate a new one if needed).",
                                    "Contraseña: definida en el vehículo (edita para generar otra si es necesario)."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tr(
                        "Envie este acesso ao motorista pelo WhatsApp ou outro aplicativo. No aparelho do motorista, basta entrar como Motorista usando esse login e senha para receber o veículo via nuvem.",
                        "Send this access to the driver via WhatsApp or another app. On the driver's device, sign in as Driver using this login and password to receive the vehicle via cloud.",
                        "Envía este acceso al conductor por WhatsApp u otra app. En su equipo, ingresa como Conductor con este usuario y contraseña."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onShare,
                modifier = Modifier.testTag("confirm_share_truck_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Compartilhar", "Share", "Compartir"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Fechar", "Close", "Cerrar"))
            }
        }
    )
}
