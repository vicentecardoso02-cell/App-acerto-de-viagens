package com.example.data.cloud

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "AuthHelper"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

suspend fun signInWithGoogleCredentialManager(
    context: Context,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
): Result<FirebaseUser> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Não foi possível abrir o login Google nesta tela."))
    val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
    if (webClientId.isNullOrBlank()) {
        return Result.failure(IllegalStateException("Configuração Google Sign-In ausente (default_web_client_id)."))
    }
    return try {
        val credentialManager = CredentialManager.create(activity)
        val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
        val result = credentialManager.getCredential(activity, request)
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
        val authResult = auth.signInWithCredential(firebaseCredential).await()
        val user = authResult.user
            ?: return Result.failure(IllegalStateException("Conta Google retornou vazia."))
        Result.success(user)
    } catch (e: GetCredentialCancellationException) {
        Result.failure(e)
    } catch (e: NoCredentialException) {
        Log.w(TAG, "No Google credential available", e)
        Result.failure(IllegalStateException("Nenhuma conta Google disponível neste dispositivo."))
    } catch (e: GetCredentialException) {
        Log.w(TAG, "CredentialManager error", e)
        Result.failure(IllegalStateException("Falha ao conectar conta Google: ${e.message ?: "tente novamente"}"))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Unexpected sign-in error", e)
        Result.failure(IllegalStateException(e.localizedMessage ?: "Erro ao conectar conta Google."))
    }
}

suspend fun signOutGoogleAndFirebase(
    context: Context,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    withContext(NonCancellable) {
        auth.signOut()
        runCatching {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }
    }
}

@Composable
fun GoogleCloudSignInButton(
    isSignedIn: Boolean,
    connectedEmail: String?,
    isBusy: Boolean,
    onSignedIn: (FirebaseUser) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "google_signin_button"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    OutlinedButton(
        onClick = {
            if (!isBusy) {
                scope.launch {
                    val result = signInWithGoogleCredentialManager(context)
                    result.onSuccess(onSignedIn)
                    result.onFailure { err ->
                        if (err !is GetCredentialCancellationException) {
                            onError(err.message ?: "Não foi possível conectar com o Google.")
                        }
                    }
                }
            }
        },
        enabled = !isBusy,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSignedIn) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(10.dp))
            Text("Conectando Google...")
        } else if (isSignedIn) {
            Icon(
                imageVector = Icons.Rounded.CloudDone,
                contentDescription = "Google conectado",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (!connectedEmail.isNullOrBlank()) "Nuvem ativa: $connectedEmail" else "Nuvem Google conectada",
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.AccountCircle,
                contentDescription = "Conectar conta Google",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Conectar Google para Nuvem",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
