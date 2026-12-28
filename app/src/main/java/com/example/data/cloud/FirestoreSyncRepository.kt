package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.backup.BackupSummary
import com.example.data.backup.LocalBackupManager
import com.example.data.local.AccountMode
import com.example.data.local.TruckEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

data class CloudSnapshotMeta(
    val id: String = "",
    val accountMode: String = "",
    val appLogin: String = "",
    val summaryText: String = "",
    val updatedAtMillis: Long = 0L
)

data class SharedVehicleRemote(
    val shareId: String,
    val ownerUid: String,
    val memberUids: List<String>,
    val plate: String,
    val model: String,
    val axleCount: Int,
    val driverLogin: String,
    val accessCodeHash: String,
    val truckPayloadJson: String,
    val companyName: String,
    val updatedAtMillis: Long
)

class FirestoreSyncRepository(
    context: Context,
    private val backupManager: LocalBackupManager
) {
    private val appContext = context.applicationContext

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }
    private val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    val currentUid: String?
        get() = runCatching { auth.currentUser?.uid }.getOrNull()

    val currentUserEmail: String?
        get() = runCatching { auth.currentUser?.email }.getOrNull()

    suspend fun uploadFleetSnapshot(
        accountMode: AccountMode,
        appLogin: String
    ): Result<CloudSnapshotMeta> {
        val uid = currentUid ?: return Result.failure(
            IllegalStateException("Conecte uma conta Google para sincronizar na nuvem.")
        )
        val path = "users/$uid/fleetSnapshots/latest"
        return try {
            val (payloadJson, summary: BackupSummary) = backupManager.exportFullBackupJson()
            if (payloadJson.length > 880_000) {
                return Result.failure(IllegalStateException("Backup grande demais para a nuvem. Use o backup em arquivo local."))
            }
            val ref = db.collection("users").document(uid)
                .collection("fleetSnapshots").document("latest")
            val existing = ref.get().await()
            val modeCode = when (accountMode) {
                AccountMode.COMPANY -> "company"
                AccountMode.TRUCKER -> "trucker"
                AccountMode.DRIVER -> "driver"
                AccountMode.UNSET -> "trucker"
            }
            val data = buildMap<String, Any> {
                put("ownerUid", uid)
                put("accountMode", modeCode)
                put("appLogin", appLogin.take(80))
                put("payloadJson", payloadJson)
                put("summaryText", summary.toShortText().take(240))
                put("updatedAt", FieldValue.serverTimestamp())
                if (!existing.exists()) {
                    put("createdAt", FieldValue.serverTimestamp())
                }
            }.filterValues { it != null }

            ref.set(data, SetOptions.merge()).await()
            Result.success(
                CloudSnapshotMeta(
                    id = "latest",
                    accountMode = modeCode,
                    appLogin = appLogin,
                    summaryText = summary.toShortText(),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception(CloudErrorHandler.handleFirestoreError(e, OperationType.WRITE, path), e))
        }
    }

    suspend fun downloadLatestFleetSnapshot(): Result<BackupSummary> {
        val uid = currentUid ?: return Result.failure(
            IllegalStateException("Conecte uma conta Google para restaurar da nuvem.")
        )
        val path = "users/$uid/fleetSnapshots/latest"
        return try {
            val doc = db.collection("users").document(uid)
                .collection("fleetSnapshots").document("latest")
                .get().await()
            if (!doc.exists()) {
                return Result.failure(IllegalStateException("Nenhum backup encontrado nesta conta Google."))
            }
            val payloadJson = doc.getString("payloadJson")
                ?: return Result.failure(IllegalStateException("Backup na nuvem vazio."))
            backupManager.importFullBackupJson(payloadJson)
        } catch (e: Exception) {
            Result.failure(Exception(CloudErrorHandler.handleFirestoreError(e, OperationType.GET, path), e))
        }
    }

    suspend fun getLatestSnapshotMeta(): CloudSnapshotMeta? {
        val uid = currentUid ?: return null
        return try {
            val doc = db.collection("users").document(uid)
                .collection("fleetSnapshots").document("latest")
                .get().await()
            if (!doc.exists()) return null
            CloudSnapshotMeta(
                id = doc.id,
                accountMode = doc.getString("accountMode").orEmpty(),
                appLogin = doc.getString("appLogin").orEmpty(),
                summaryText = doc.getString("summaryText").orEmpty(),
                updatedAtMillis = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toDate()?.time ?: 0L
            )
        } catch (e: Exception) {
            CloudErrorHandler.handleFirestoreError(e, OperationType.GET, "users/$uid/fleetSnapshots/latest")
            null
        }
    }

    /**
     * Publishes or updates a company-owned vehicle under /sharedVehicles/{shareId}
     * where shareId == accessCodeHash == SHA-256(driverLogin.lowercase() + ":" + password).
     * Plain-text passwords are NEVER written to Firestore.
     */
    suspend fun publishSharedVehicle(
        truck: TruckEntity,
        companyName: String,
        extraPayloadJson: String? = null
    ): Result<String> {
        val uid = currentUid ?: return Result.failure(
            IllegalStateException("Conecte sua conta Google para compartilhar este veículo pela nuvem.")
        )
        val shareId = truck.cloudShareId.trim().lowercase()
        val accessHash = truck.driverPasswordHash.trim().lowercase()
        if (shareId.length != 64 || accessHash.length != 64 || truck.driverLogin.isBlank()) {
            return Result.failure(IllegalArgumentException("Defina login e senha do motorista antes de publicar na nuvem."))
        }
        val path = "sharedVehicles/$shareId"
        return try {
            val ref = db.collection("sharedVehicles").document(shareId)
            val existing = ref.get().await()
            val existingMembers = (existing.get("memberUids") as? List<*>)
                ?.mapNotNull { it as? String }
                ?.distinct()
                ?: emptyList()
            val members = (listOf(uid) + existingMembers).distinct().take(10)

            val truckJson = extraPayloadJson ?: JSONObject().apply {
                put("truck", backupManager.truckToJson(truck))
                put("updatedAtMillis", System.currentTimeMillis())
            }.toString()

            val data = buildMap<String, Any> {
                put("ownerUid", existing.getString("ownerUid") ?: uid)
                put("memberUids", if (existing.exists()) members else listOf(uid))
                put("plate", truck.plate.trim().uppercase().take(20))
                put("model", truck.name.trim().take(80))
                put("axleCount", truck.axleCount.coerceIn(1, 12))
                put("driverLogin", truck.driverLogin.trim().take(80))
                put("accessCodeHash", accessHash)
                put("truckPayloadJson", truckJson.take(880_000))
                put("companyName", companyName.trim().take(100))
                put("updatedAt", FieldValue.serverTimestamp())
                if (!existing.exists()) {
                    put("createdAt", FieldValue.serverTimestamp())
                }
            }.filterValues { it != null }

            ref.set(data, SetOptions.merge()).await()
            Result.success(shareId)
        } catch (e: Exception) {
            Result.failure(Exception(CloudErrorHandler.handleFirestoreError(e, OperationType.WRITE, path), e))
        }
    }

    /**
     * Allows a Driver authenticated via Google Sign-In to join and fetch the vehicle
     * matching the exact shareId = SHA-256(driverLogin.lowercase() + ":" + password).
     */
    suspend fun joinAndFetchSharedVehicle(
        driverLogin: String,
        accessHashHex: String
    ): Result<SharedVehicleRemote> {
        val uid = currentUid ?: return Result.failure(
            IllegalStateException("Conecte sua conta Google para buscar o veículo da empresa na nuvem.")
        )
        val shareId = accessHashHex.trim().lowercase()
        val path = "sharedVehicles/$shareId"
        return try {
            val ref = db.collection("sharedVehicles").document(shareId)
            val doc = ref.get().await()
            if (!doc.exists()) {
                return Result.failure(IllegalStateException("Veículo não encontrado para este login e senha na nuvem."))
            }
            val remoteLogin = doc.getString("driverLogin").orEmpty()
            if (!remoteLogin.equals(driverLogin.trim(), ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Login do motorista não corresponde ao cadastro da empresa."))
            }
            val currentMembers = (doc.get("memberUids") as? List<*>)
                ?.mapNotNull { it as? String }
                ?.distinct()
                ?: emptyList()
            if (uid !in currentMembers) {
                ref.update(
                    mapOf(
                        "memberUids" to (currentMembers + uid).distinct(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            // Store private driver link under /users/{uid}/vehicleLinks
            val plate = doc.getString("plate").orEmpty()
            val linkRef = db.collection("users").document(uid)
                .collection("vehicleLinks").document(shareId.take(32))
            val linkExists = linkRef.get().await().exists()
            val linkData = buildMap<String, Any> {
                put("ownerUid", uid)
                put("shareId", shareId)
                put("plate", plate.take(20))
                put("driverLogin", remoteLogin.take(80))
                put("updatedAt", FieldValue.serverTimestamp())
                if (!linkExists) {
                    put("createdAt", FieldValue.serverTimestamp())
                }
            }
            linkRef.set(linkData, SetOptions.merge()).await()

            Result.success(
                SharedVehicleRemote(
                    shareId = shareId,
                    ownerUid = doc.getString("ownerUid").orEmpty(),
                    memberUids = (currentMembers + uid).distinct(),
                    plate = plate,
                    model = doc.getString("model").orEmpty(),
                    axleCount = (doc.getLong("axleCount") ?: 3L).toInt(),
                    driverLogin = remoteLogin,
                    accessCodeHash = doc.getString("accessCodeHash").orEmpty(),
                    truckPayloadJson = doc.getString("truckPayloadJson").orEmpty(),
                    companyName = doc.getString("companyName").orEmpty(),
                    updatedAtMillis = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.toDate()?.time ?: System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception(CloudErrorHandler.handleFirestoreError(e, OperationType.GET, path), e))
        }
    }

    /**
     * Pushes an updated payload (e.g. driver odometer/trips/expenses summary) to an already-joined shared vehicle.
     */
    suspend fun pushSharedVehicleUpdate(shareId: String, truckPayloadJson: String): Result<Unit> {
        val uid = currentUid ?: return Result.failure(
            IllegalStateException("Conecte uma conta Google para enviar atualizações.")
        )
        val cleanId = shareId.trim().lowercase()
        val path = "sharedVehicles/$cleanId"
        return try {
            db.collection("sharedVehicles").document(cleanId)
                .update(
                    mapOf(
                        "truckPayloadJson" to truckPayloadJson.take(880_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(CloudErrorHandler.handleFirestoreError(e, OperationType.UPDATE, path), e))
        }
    }

    suspend fun fetchMySharedVehicles(): Result<List<SharedVehicleRemote>> {
        val uid = currentUid ?: return Result.failure(
            IllegalStateException("Conecte uma conta Google para listar veículos sincronizados.")
        )
        val path = "sharedVehicles"
        return try {
            val snap = db.collection("sharedVehicles")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
            val list = snap.documents.map { doc ->
                SharedVehicleRemote(
                    shareId = doc.id,
                    ownerUid = doc.getString("ownerUid").orEmpty(),
                    memberUids = (doc.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    plate = doc.getString("plate").orEmpty(),
                    model = doc.getString("model").orEmpty(),
                    axleCount = (doc.getLong("axleCount") ?: 3L).toInt(),
                    driverLogin = doc.getString("driverLogin").orEmpty(),
                    accessCodeHash = doc.getString("accessCodeHash").orEmpty(),
                    truckPayloadJson = doc.getString("truckPayloadJson").orEmpty(),
                    companyName = doc.getString("companyName").orEmpty(),
                    updatedAtMillis = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.toDate()?.time ?: 0L
                )
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(Exception(CloudErrorHandler.handleFirestoreError(e, OperationType.LIST, path), e))
        }
    }
}
