package com.example.data.local

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

enum class AccountMode(val code: String) {
    UNSET(""),
    DRIVER("driver"),
    TRUCKER("trucker"),
    COMPANY("company");

    companion object {
        fun fromCode(code: String?): AccountMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UNSET
    }
}

data class UserProfile(
    val name: String = "",
    val company: String = "",
    val defaultCommissionPercent: Double = 0.0,
    val defaultPlate: String = "",
    val accountMode: AccountMode = AccountMode.UNSET
)

data class AppSecuritySettings(
    val hasPin: Boolean = false,
    val pinEnabled: Boolean = false,
    val biometricEnabled: Boolean = false
)

data class AppSession(
    val isAuthenticated: Boolean = false,
    val login: String = "",
    val accountMode: AccountMode = AccountMode.UNSET,
    val assignedTruckPlate: String = "",
    val cloudShareId: String = ""
)

data class LocalAccount(
    val login: String,
    val passwordSaltB64: String,
    val passwordHashB64: String,
    val accountMode: AccountMode,
    val displayName: String = "",
    val companyName: String = ""
)

enum class AppLanguage(val code: String, val label: String) {
    PT("pt", "Português (Brasil)"),
    EN("en", "English"),
    ES("es", "Español");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PT
    }
}

object CredentialHasher {
    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun driverAccessHash(login: String, password: String): String {
        return sha256Hex("${login.trim().lowercase()}:${password.trim()}")
    }
}

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "acerto_de_viagem_prefs",
        Context.MODE_PRIVATE
    )

    fun getProfile(): UserProfile = UserProfile(
        name = prefs.getString(KEY_PROFILE_NAME, "") ?: "",
        company = prefs.getString(KEY_PROFILE_COMPANY, "") ?: "",
        defaultCommissionPercent = prefs.getFloat(KEY_DEFAULT_COMMISSION, 0f).toDouble(),
        defaultPlate = prefs.getString(KEY_DEFAULT_PLATE, "") ?: "",
        accountMode = AccountMode.fromCode(prefs.getString(KEY_ACCOUNT_MODE, ""))
    )

    fun saveProfile(profile: UserProfile) {
        prefs.edit()
            .putString(KEY_PROFILE_NAME, profile.name.trim())
            .putString(KEY_PROFILE_COMPANY, profile.company.trim())
            .putFloat(KEY_DEFAULT_COMMISSION, profile.defaultCommissionPercent.coerceIn(0.0, 100.0).toFloat())
            .putString(KEY_DEFAULT_PLATE, profile.defaultPlate.trim().uppercase())
            .putString(KEY_ACCOUNT_MODE, profile.accountMode.code)
            .apply()
    }

    fun getAccountMode(): AccountMode = AccountMode.fromCode(prefs.getString(KEY_ACCOUNT_MODE, ""))

    fun setAccountMode(mode: AccountMode) {
        prefs.edit().putString(KEY_ACCOUNT_MODE, mode.code).apply()
    }

    // --- App-level Auth Gate (Login / Cadastro / Sessão) ---
    fun getSession(): AppSession {
        val authenticated = prefs.getBoolean(KEY_SESSION_AUTHENTICATED, false)
        return AppSession(
            isAuthenticated = authenticated,
            login = prefs.getString(KEY_SESSION_LOGIN, "") ?: "",
            accountMode = AccountMode.fromCode(prefs.getString(KEY_SESSION_MODE, prefs.getString(KEY_ACCOUNT_MODE, ""))),
            assignedTruckPlate = prefs.getString(KEY_SESSION_TRUCK_PLATE, "") ?: "",
            cloudShareId = prefs.getString(KEY_SESSION_SHARE_ID, "") ?: ""
        )
    }

    fun saveSession(
        login: String,
        accountMode: AccountMode,
        assignedTruckPlate: String = "",
        cloudShareId: String = ""
    ) {
        prefs.edit()
            .putBoolean(KEY_SESSION_AUTHENTICATED, true)
            .putString(KEY_SESSION_LOGIN, login.trim())
            .putString(KEY_SESSION_MODE, accountMode.code)
            .putString(KEY_ACCOUNT_MODE, accountMode.code)
            .putString(KEY_SESSION_TRUCK_PLATE, assignedTruckPlate.trim().uppercase())
            .putString(KEY_SESSION_SHARE_ID, cloudShareId.trim())
            .apply()
    }

    fun clearSession() {
        prefs.edit()
            .putBoolean(KEY_SESSION_AUTHENTICATED, false)
            .remove(KEY_SESSION_LOGIN)
            .remove(KEY_SESSION_MODE)
            .remove(KEY_SESSION_TRUCK_PLATE)
            .remove(KEY_SESSION_SHARE_ID)
            .apply()
    }

    fun registerAccount(
        login: String,
        password: String,
        accountMode: AccountMode,
        displayName: String = "",
        companyName: String = ""
    ): Result<LocalAccount> {
        val cleanLogin = login.trim().lowercase()
        val cleanPass = password.trim()
        if (cleanLogin.length < 3) {
            return Result.failure(IllegalArgumentException("O login deve ter pelo menos 3 caracteres."))
        }
        if (cleanPass.length < 4) {
            return Result.failure(IllegalArgumentException("A senha deve ter pelo menos 4 caracteres."))
        }
        if (accountMode == AccountMode.DRIVER || accountMode == AccountMode.UNSET) {
            return Result.failure(IllegalArgumentException("Motorista não realiza cadastro. Use o login fornecido pela empresa."))
        }
        val accounts = loadLocalAccounts().toMutableList()
        if (accounts.any { it.login.equals(cleanLogin, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Este login já está cadastrado neste aparelho."))
        }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = hashWithSalt(cleanPass, salt)
        val account = LocalAccount(
            login = cleanLogin,
            passwordSaltB64 = saltB64,
            passwordHashB64 = hashB64,
            accountMode = accountMode,
            displayName = displayName.trim(),
            companyName = companyName.trim()
        )
        accounts.add(account)
        persistLocalAccounts(accounts)
        val currentProfile = getProfile()
        saveProfile(
            currentProfile.copy(
                name = displayName.trim().ifBlank { currentProfile.name },
                company = companyName.trim().ifBlank { currentProfile.company },
                accountMode = accountMode
            )
        )
        return Result.success(account)
    }

    fun authenticateLocalAccount(
        login: String,
        password: String,
        expectedMode: AccountMode? = null
    ): LocalAccount? {
        val cleanLogin = login.trim().lowercase()
        val cleanPass = password.trim()
        val matched = loadLocalAccounts().firstOrNull { it.login.equals(cleanLogin, ignoreCase = true) }
            ?: return null
        if (expectedMode != null && expectedMode != AccountMode.UNSET && matched.accountMode != expectedMode) {
            return null
        }
        val salt = try {
            Base64.decode(matched.passwordSaltB64, Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return null
        }
        return if (hashWithSalt(cleanPass, salt) == matched.passwordHashB64) matched else null
    }

    fun hasAnyAccountForMode(mode: AccountMode): Boolean {
        return loadLocalAccounts().any { it.accountMode == mode }
    }

    private fun loadLocalAccounts(): List<LocalAccount> {
        val raw = prefs.getString(KEY_LOCAL_ACCOUNTS_JSON, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val mode = AccountMode.fromCode(obj.optString("mode", ""))
                    if (mode == AccountMode.UNSET) continue
                    add(
                        LocalAccount(
                            login = obj.optString("login", ""),
                            passwordSaltB64 = obj.optString("salt", ""),
                            passwordHashB64 = obj.optString("hash", ""),
                            accountMode = mode,
                            displayName = obj.optString("displayName", ""),
                            companyName = obj.optString("companyName", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persistLocalAccounts(accounts: List<LocalAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            val obj = JSONObject()
            obj.put("login", acc.login)
            obj.put("salt", acc.passwordSaltB64)
            obj.put("hash", acc.passwordHashB64)
            obj.put("mode", acc.accountMode.code)
            obj.put("displayName", acc.displayName)
            obj.put("companyName", acc.companyName)
            arr.put(obj)
        }
        prefs.edit().putString(KEY_LOCAL_ACCOUNTS_JSON, arr.toString()).apply()
    }

    // --- Backup / Sync timestamps ---
    fun getLastCloudSyncMillis(): Long = prefs.getLong(KEY_LAST_CLOUD_SYNC, 0L)

    fun setLastCloudSyncMillis(millis: Long) {
        prefs.edit().putLong(KEY_LAST_CLOUD_SYNC, millis).apply()
    }

    // --- Saved truck brands (scoped by account) ---
    fun getSavedBrands(scope: String = "default"): List<String> {
        val raw = prefs.getString("${KEY_SAVED_BRANDS_PREFIX}${sanitizeScope(scope)}", null)
        val custom = if (raw.isNullOrBlank()) emptyList() else runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i, "").trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }.getOrDefault(emptyList())
        return (DEFAULT_TRUCK_BRANDS + custom).distinctBy { it.lowercase() }
    }

    fun addSavedBrand(brand: String, scope: String = "default") {
        val clean = brand.trim()
        if (clean.isEmpty()) return
        val key = "${KEY_SAVED_BRANDS_PREFIX}${sanitizeScope(scope)}"
        val current = getSavedBrands(scope)
        if (current.any { it.equals(clean, ignoreCase = true) }) return
        val raw = prefs.getString(key, null)
        val custom = if (raw.isNullOrBlank()) mutableListOf() else runCatching {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { arr.optString(it, "").trim() }.filter { it.isNotEmpty() }.toMutableList()
        }.getOrDefault(mutableListOf())
        custom.add(clean)
        val arr = JSONArray().apply { custom.forEach { put(it) } }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    // --- Saved custom tire & wheel actions (scoped by account) ---
    fun getCustomTireActions(scope: String = "default"): List<String> =
        readStringList("${KEY_CUSTOM_TIRE_ACTIONS_PREFIX}${sanitizeScope(scope)}")

    fun addCustomTireAction(name: String, scope: String = "default") {
        appendStringList("${KEY_CUSTOM_TIRE_ACTIONS_PREFIX}${sanitizeScope(scope)}", name)
    }

    fun getCustomWheelActions(scope: String = "default"): List<String> =
        readStringList("${KEY_CUSTOM_WHEEL_ACTIONS_PREFIX}${sanitizeScope(scope)}")

    fun addCustomWheelAction(name: String, scope: String = "default") {
        appendStringList("${KEY_CUSTOM_WHEEL_ACTIONS_PREFIX}${sanitizeScope(scope)}", name)
    }

    private fun readStringList(key: String): List<String> {
        val raw = prefs.getString(key, null)
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i, "").trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun appendStringList(key: String, value: String) {
        val clean = value.trim()
        if (clean.isEmpty()) return
        val current = readStringList(key).toMutableList()
        if (current.any { it.equals(clean, ignoreCase = true) }) return
        current.add(clean)
        val arr = JSONArray().apply { current.forEach { put(it) } }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun sanitizeScope(scope: String): String =
        scope.trim().lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "default" }

    fun getLastLocalBackupMillis(): Long = prefs.getLong(KEY_LAST_LOCAL_BACKUP, 0L)

    fun setLastLocalBackupMillis(millis: Long) {
        prefs.edit().putLong(KEY_LAST_LOCAL_BACKUP, millis).apply()
    }

    fun isTelemetryEnabled(): Boolean = prefs.getBoolean(KEY_TELEMETRY_ENABLED, true)

    fun setTelemetryEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TELEMETRY_ENABLED, enabled).apply()
    }

    fun getLanguage(): AppLanguage = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.PT.code))

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun getSecuritySettings(): AppSecuritySettings {
        val hasPin = !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank()
        return AppSecuritySettings(
            hasPin = hasPin,
            pinEnabled = hasPin && prefs.getBoolean(KEY_PIN_ENABLED, false),
            biometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        )
    }

    fun savePin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hash = hashWithSalt(pin, salt)
        prefs.edit()
            .putString(KEY_PIN_SALT, saltB64)
            .putString(KEY_PIN_HASH, hash)
            .putBoolean(KEY_PIN_ENABLED, true)
            .apply()
    }

    fun clearPin() {
        prefs.edit()
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_HASH)
            .putBoolean(KEY_PIN_ENABLED, false)
            .putBoolean(KEY_BIOMETRIC_ENABLED, false)
            .apply()
    }

    fun setPinEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PIN_ENABLED, enabled).apply()
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun verifyPin(pin: String): Boolean {
        val saltB64 = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val expectedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val salt = try {
            Base64.decode(saltB64, Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return false
        }
        return hashWithSalt(pin, salt) == expectedHash
    }

    private fun hashWithSalt(secret: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        val bytes = digest.digest(secret.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun addServiceCreatedPlanId(planId: Int) {
        if (planId <= 0) return
        val current = getServiceCreatedPlanIds().toMutableSet()
        current.add(planId.toString())
        prefs.edit().putStringSet(KEY_SERVICE_CREATED_PLAN_IDS, current).apply()
    }

    fun removeServiceCreatedPlanId(planId: Int) {
        val current = getServiceCreatedPlanIds().toMutableSet()
        if (current.remove(planId.toString())) {
            prefs.edit().putStringSet(KEY_SERVICE_CREATED_PLAN_IDS, current).apply()
        }
    }

    fun isServiceCreatedPlanId(planId: Int): Boolean {
        return getServiceCreatedPlanIds().contains(planId.toString())
    }

    private fun getServiceCreatedPlanIds(): Set<String> {
        return prefs.getStringSet(KEY_SERVICE_CREATED_PLAN_IDS, emptySet()) ?: emptySet()
    }

    companion object {
        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_PROFILE_COMPANY = "profile_company"
        private const val KEY_DEFAULT_COMMISSION = "default_commission_pct"
        private const val KEY_DEFAULT_PLATE = "profile_default_plate"
        private const val KEY_ACCOUNT_MODE = "account_mode"
        private const val KEY_SESSION_AUTHENTICATED = "session_authenticated"
        private const val KEY_SESSION_LOGIN = "session_login"
        private const val KEY_SESSION_MODE = "session_mode"
        private const val KEY_SESSION_TRUCK_PLATE = "session_truck_plate"
        private const val KEY_SESSION_SHARE_ID = "session_share_id"
        private const val KEY_LOCAL_ACCOUNTS_JSON = "local_accounts_json"
        private const val KEY_LAST_CLOUD_SYNC = "last_cloud_sync_millis"
        private const val KEY_LAST_LOCAL_BACKUP = "last_local_backup_millis"
        private const val KEY_TELEMETRY_ENABLED = "telemetry_enabled"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_PIN_SALT = "security_pin_salt"
        private const val KEY_PIN_HASH = "security_pin_hash"
        private const val KEY_PIN_ENABLED = "security_pin_enabled"
        private const val KEY_BIOMETRIC_ENABLED = "security_biometric_enabled"
        private const val KEY_SAVED_BRANDS_PREFIX = "saved_brands_"
        private const val KEY_CUSTOM_TIRE_ACTIONS_PREFIX = "custom_tire_actions_"
        private const val KEY_CUSTOM_WHEEL_ACTIONS_PREFIX = "custom_wheel_actions_"
        private const val KEY_SERVICE_CREATED_PLAN_IDS = "service_created_plan_ids"
        val DEFAULT_TRUCK_BRANDS = listOf(
            "Volvo",
            "Scania",
            "Mercedes-Benz",
            "DAF",
            "Iveco",
            "MAN",
            "Volkswagen",
            "Ford"
        )
    }
}
