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
        title = { Text("Sincronização em Nuvem") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = when (accountMode) {
                        AccountMode.COMPANY ->
                            "Conecte sua conta Google para enviar backup da frota e sincronizar veículos compartilhados com motoristas."
                        AccountMode.DRIVER ->
                            "Conecte sua conta Google para atualizar o veículo e os dados enviados pela empresa."
                        else ->
                            "Conecte sua conta Google para manter seus dados salvos e sincronizados em qualquer dispositivo."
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
                        text = "Última sincronização: ${formatDate(lastCloudSyncMillis)} ${formatTimeShort(lastCloudSyncMillis)}",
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
                        Text("Enviar Backup para Nuvem")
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
                        Text("Restaurar Backup da Nuvem")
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
                                if (accountMode == AccountMode.COMPANY) "Publicar Veículos Compartilhados"
                                else "Sincronizar Veículo da Empresa"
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
                        Text("Desconectar Google")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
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
        title = { Text("Backup e Restauração") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Salve uma cópia completa dos caminhões, viagens, despesas, manutenções, pneus e lembretes em arquivo JSON no seu aparelho ou no Google Drive.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (lastLocalBackupMillis > 0L) {
                    Text(
                        text = "Último backup em arquivo: ${formatDate(lastLocalBackupMillis)} ${formatTimeShort(lastLocalBackupMillis)}",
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
                    Text("Fazer Backup (Exportar JSON)")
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
                    Text("Restaurar Backup (Importar JSON)")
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
                        if (lastCloudSyncMillis > 0L) "Sincronizar na Nuvem (atualizado)"
                        else "Abrir Sincronização em Nuvem"
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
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
        title = { Text("Compartilhar Acesso do Veículo") },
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
                                text = "Login do Motorista: ${truck.driverLogin}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (!payload.plainPassword.isNullOrBlank()) {
                            Text(
                                text = "Senha: ${payload.plainPassword}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else if (truck.driverLogin.isNotBlank()) {
                            Text(
                                text = "Senha: definida no cadastro do veículo (edite para gerar nova senha se necessário).",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Envie este acesso ao motorista pelo WhatsApp ou outro aplicativo. No aparelho do motorista, basta entrar como Motorista usando esse login e senha para receber o veículo via nuvem.",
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
                Text("Compartilhar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}
