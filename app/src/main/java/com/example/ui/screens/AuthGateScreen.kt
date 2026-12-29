package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.cloud.GoogleCloudSignInButton
import com.example.data.local.AccountMode
import com.example.ui.i18n.tr
import com.example.ui.theme.BarlowCondensed
import com.google.firebase.auth.FirebaseUser

@Composable
fun AuthGateScreen(
    initialMode: AccountMode,
    isGoogleSignedIn: Boolean,
    googleEmail: String?,
    isBusy: Boolean,
    errorMessage: String?,
    statusMessage: String?,
    onClearMessages: () -> Unit,
    onLoginSubmit: (mode: AccountMode, login: String, password: String) -> Unit,
    onRegisterSubmit: (mode: AccountMode, login: String, password: String, displayName: String, companyName: String) -> Unit,
    onGoogleSignedIn: (FirebaseUser) -> Unit,
    onGoogleError: (String) -> Unit
) {
    var selectedMode by rememberSaveable {
        mutableStateOf(
            when (initialMode) {
                AccountMode.COMPANY -> AccountMode.COMPANY
                AccountMode.TRUCKER -> AccountMode.TRUCKER
                AccountMode.DRIVER -> AccountMode.DRIVER
                AccountMode.UNSET -> AccountMode.TRUCKER
            }
        )
    }
    // 0 = Entrar, 1 = Cadastrar (Motorista forces 0 always)
    var authTab by rememberSaveable { mutableIntStateOf(0) }
    val effectiveTab = if (selectedMode == AccountMode.DRIVER) 0 else authTab

    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var displayName by rememberSaveable { mutableStateOf("") }
    var companyName by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val shownError = localError ?: errorMessage
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))

            // Brand header
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_clean),
                        contentDescription = "Acerto de Viagem",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "ACERTO DE VIAGEM",
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = tr(
                    "Gestão de fretes, abastecimentos e frota",
                    "Freight, fuel and fleet management",
                    "Gestión de fletes, combustible y flota"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = tr("Selecione seu perfil", "Select your profile", "Selecciona tu perfil"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AuthRoleChip(
                            label = tr("Empresa", "Company", "Empresa"),
                            icon = Icons.Rounded.Business,
                            selected = selectedMode == AccountMode.COMPANY,
                            onClick = {
                                selectedMode = AccountMode.COMPANY
                                localError = null
                                onClearMessages()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_role_company")
                        )
                        AuthRoleChip(
                            label = tr("Caminhoneiro", "Trucker", "Camionero"),
                            icon = Icons.Rounded.LocalShipping,
                            selected = selectedMode == AccountMode.TRUCKER,
                            onClick = {
                                selectedMode = AccountMode.TRUCKER
                                localError = null
                                onClearMessages()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_role_trucker")
                        )
                        AuthRoleChip(
                            label = tr("Motorista", "Driver", "Conductor"),
                            icon = Icons.Rounded.Badge,
                            selected = selectedMode == AccountMode.DRIVER,
                            onClick = {
                                selectedMode = AccountMode.DRIVER
                                authTab = 0
                                localError = null
                                onClearMessages()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_role_driver")
                        )
                    }

                    val roleDescription = when (selectedMode) {
                        AccountMode.COMPANY -> tr(
                            "Cadastre vários caminhões, crie login e senha para cada motorista e compartilhe o acesso pela nuvem.",
                            "Register multiple trucks, create login and password for each driver, and share access via cloud.",
                            "Registra varios camiones, crea acceso para cada conductor y comparte por la nube."
                        )
                        AccountMode.TRUCKER -> tr(
                            "Autônomo: cadastre 1 caminhão e controle suas viagens, abastecimentos e despesas.",
                            "Owner-operator: register 1 truck and track your trips, fueling, and expenses.",
                            "Autónomo: registra 1 camión y controla tus viajes, combustible y gastos."
                        )
                        AccountMode.DRIVER -> tr(
                            "Entre apenas com o login e a senha disponibilizados pela empresa. O veículo já aparecerá cadastrado.",
                            "Sign in only with the login and password provided by the company. Your vehicle will appear automatically.",
                            "Ingresa solo con el usuario y contraseña dados por la empresa. Tu vehículo aparecerá listo."
                        )
                        AccountMode.UNSET -> ""
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = roleDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Show Entrar / Cadastrar tabs ONLY for Empresa and Caminhoneiro.
                    // Motorista NEVER sees registration option.
                    if (selectedMode != AccountMode.DRIVER) {
                        TabRow(
                            selectedTabIndex = effectiveTab,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        ) {
                            Tab(
                                selected = effectiveTab == 0,
                                onClick = {
                                    authTab = 0
                                    localError = null
                                    onClearMessages()
                                },
                                text = { Text(tr("Entrar", "Sign In", "Entrar"), fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("auth_tab_login")
                            )
                            Tab(
                                selected = effectiveTab == 1,
                                onClick = {
                                    authTab = 1
                                    localError = null
                                    onClearMessages()
                                },
                                text = { Text(tr("Cadastrar", "Register", "Registrar"), fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("auth_tab_register")
                            )
                        }
                    }

                    AnimatedVisibility(visible = effectiveTab == 1 && selectedMode != AccountMode.DRIVER) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = {
                                    Text(
                                        if (selectedMode == AccountMode.COMPANY) {
                                            tr("Nome do responsável", "Manager name", "Nombre del responsable")
                                        } else {
                                            tr("Seu nome", "Your name", "Tu nombre")
                                        }
                                    )
                                },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_display_name_input")
                            )
                            if (selectedMode == AccountMode.COMPANY) {
                                OutlinedTextField(
                                    value = companyName,
                                    onValueChange = { companyName = it },
                                    label = { Text(tr("Nome da empresa / transportadora", "Company / carrier name", "Nombre de empresa / transportista")) },
                                    leadingIcon = { Icon(Icons.Rounded.Business, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_company_name_input")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = login,
                        onValueChange = {
                            login = it
                            localError = null
                            onClearMessages()
                        },
                        label = {
                            Text(
                                if (selectedMode == AccountMode.DRIVER) {
                                    tr("Login fornecido pela empresa", "Login provided by company", "Usuario dado por la empresa")
                                } else {
                                    tr("Login", "Login", "Usuario")
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_login_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                            onClearMessages()
                        },
                        label = { Text(tr("Senha", "Password", "Contraseña")) },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) {
                                        tr("Ocultar senha", "Hide password", "Ocultar contraseña")
                                    } else {
                                        tr("Mostrar senha", "Show password", "Mostrar contraseña")
                                    }
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (effectiveTab == 1 && selectedMode != AccountMode.DRIVER) ImeAction.Next else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    AnimatedVisibility(visible = effectiveTab == 1 && selectedMode != AccountMode.DRIVER) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                localError = null
                                onClearMessages()
                            },
                            label = { Text(tr("Confirmar senha", "Confirm password", "Confirmar contraseña")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_confirm_password_input")
                        )
                    }

                    AnimatedVisibility(visible = !shownError.isNullOrBlank(), enter = fadeIn(), exit = fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = shownError.orEmpty(),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = !statusMessage.isNullOrBlank(), enter = fadeIn(), exit = fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    val emptyCredsErr = tr("Informe login e senha para continuar.", "Enter login and password to continue.", "Ingresa usuario y contraseña para continuar.")
                    val mismatchPassErr = tr("As senhas não conferem.", "Passwords do not match.", "Las contraseñas no coinciden.")
                    Button(
                        onClick = {
                            val cleanLogin = login.trim()
                            val cleanPass = password.trim()
                            if (cleanLogin.isBlank() || cleanPass.isBlank()) {
                                localError = emptyCredsErr
                                return@Button
                            }
                            if (effectiveTab == 1 && selectedMode != AccountMode.DRIVER) {
                                if (cleanPass != confirmPassword.trim()) {
                                    localError = mismatchPassErr
                                    return@Button
                                }
                                onRegisterSubmit(
                                    selectedMode,
                                    cleanLogin,
                                    cleanPass,
                                    displayName.trim(),
                                    companyName.trim()
                                )
                            } else {
                                onLoginSubmit(selectedMode, cleanLogin, cleanPass)
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(tr("Verificando...", "Checking...", "Verificando..."))
                        } else {
                            Icon(
                                imageVector = if (effectiveTab == 1 && selectedMode != AccountMode.DRIVER) {
                                    Icons.Rounded.PersonAdd
                                } else {
                                    Icons.Rounded.Login
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (effectiveTab == 1 && selectedMode != AccountMode.DRIVER) {
                                    tr("Criar Conta e Entrar", "Create Account & Sign In", "Crear Cuenta y Entrar")
                                } else {
                                    tr("Entrar", "Sign In", "Entrar")
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    androidx.compose.material3.HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (selectedMode == AccountMode.DRIVER) {
                                tr("Conectar e-mail para sincronizar veículo", "Connect email to sync vehicle", "Conectar correo para sincronizar vehículo")
                            } else {
                                tr("Conectar e-mail para nuvem (opcional)", "Connect email for cloud (optional)", "Conectar correo para la nube (opcional)")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    GoogleCloudSignInButton(
                        isSignedIn = isGoogleSignedIn,
                        connectedEmail = googleEmail,
                        isBusy = isBusy,
                        onSignedIn = onGoogleSignedIn,
                        onError = onGoogleError,
                        testTag = "auth_google_signin_button"
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AuthRoleChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier.heightIn(min = 68.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
