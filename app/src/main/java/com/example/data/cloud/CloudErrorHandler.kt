package com.example.data.cloud

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONObject

enum class OperationType { CREATE, UPDATE, DELETE, LIST, GET, WRITE }

object CloudErrorHandler {
    private const val TAG = "FirestoreSync"

    fun handleFirestoreError(
        error: Exception,
        operationType: OperationType,
        path: String
    ): String {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val errJson = JSONObject().apply {
            put("error", error.message ?: "Erro desconhecido")
            put("operationType", operationType.name)
            put("path", path)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid)
                    put("email", currentUser?.email)
                    put("displayName", currentUser?.displayName)
                }
            )
        }
        Log.e(TAG, errJson.toString())

        return when {
            error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Permissão negada na nuvem. Verifique se você está conectado com sua conta Google."
            error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Sem conexão com a nuvem no momento. Seus dados continuam salvos neste aparelho."
            error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.NOT_FOUND ->
                "Registro não encontrado na nuvem."
            else -> error.localizedMessage ?: "Falha ao sincronizar com a nuvem."
        }
    }
}
