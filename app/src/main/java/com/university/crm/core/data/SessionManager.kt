package com.university.crm.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.university.crm.core.model.AuthSession
import com.university.crm.core.model.TrustedDevice
import com.university.crm.core.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

private val Context.crmDataStore: DataStore<Preferences> by preferencesDataStore(name = "crm_session_prefs")

/**
 * Abstraction for session & trusted-device persistence (DataStore in app, in-memory in unit tests).
 */
interface SessionStore {
    val activeSession: StateFlow<AuthSession?>
    val trustedDeviceIds: StateFlow<Set<String>>
    val selectedOrgId: StateFlow<String?>

    fun getDeviceId(): String
    suspend fun isDeviceTrusted(deviceId: String): Boolean
    suspend fun trustDevice(deviceId: String)
    suspend fun revokeDevice(deviceId: String)
    suspend fun saveSession(session: AuthSession)
    suspend fun clearSession()
    suspend fun setSelectedOrgId(orgId: String?)
    fun listTrustedDevices(): List<TrustedDevice>
}

/**
 * DataStore-backed SessionManager for production Android runtime.
 */
class SessionManager(
    context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : SessionStore {
    private val dataStore = context.applicationContext.crmDataStore

    private val _activeSession = MutableStateFlow<AuthSession?>(null)
    override val activeSession: StateFlow<AuthSession?> = _activeSession.asStateFlow()

    private val _trustedDeviceIds = MutableStateFlow<Set<String>>(emptySet())
    override val trustedDeviceIds: StateFlow<Set<String>> = _trustedDeviceIds.asStateFlow()

    private val _selectedOrgId = MutableStateFlow<String?>(null)
    override val selectedOrgId: StateFlow<String?> = _selectedOrgId.asStateFlow()

    @Volatile
    private var deviceIdCache: String = "android-primary-dev"

    val sessionFlow: Flow<AuthSession?> = dataStore.data.map { prefs ->
        val raw = prefs[KEY_SESSION] ?: return@map null
        runCatching { json.decodeFromString<AuthSession>(raw) }.getOrNull()
    }

    suspend fun hydrate() {
        val prefs = dataStore.data.first()
        deviceIdCache = prefs[KEY_DEVICE_ID] ?: run {
            val id = "android-${java.util.UUID.randomUUID().toString().take(12)}"
            dataStore.edit { it[KEY_DEVICE_ID] = id }
            id
        }
        _trustedDeviceIds.value = prefs[KEY_TRUSTED_DEVICES] ?: emptySet()
        _selectedOrgId.value = prefs[KEY_SELECTED_ORG_ID]
        val rawSession = prefs[KEY_SESSION]
        _activeSession.value = rawSession?.let {
            runCatching { json.decodeFromString<AuthSession>(it) }.getOrNull()
        }
    }

    override fun getDeviceId(): String = deviceIdCache

    override suspend fun isDeviceTrusted(deviceId: String): Boolean {
        return _trustedDeviceIds.value.contains(deviceId)
    }

    override suspend fun trustDevice(deviceId: String) {
        val updated = _trustedDeviceIds.value + deviceId
        _trustedDeviceIds.value = updated
        dataStore.edit { it[KEY_TRUSTED_DEVICES] = updated }
    }

    override suspend fun revokeDevice(deviceId: String) {
        val updated = _trustedDeviceIds.value - deviceId
        _trustedDeviceIds.value = updated
        dataStore.edit { it[KEY_TRUSTED_DEVICES] = updated }
    }

    override suspend fun saveSession(session: AuthSession) {
        _activeSession.value = session
        _selectedOrgId.value = session.organization.id
        dataStore.edit { prefs ->
            prefs[KEY_SESSION] = json.encodeToString(session)
            prefs[KEY_SELECTED_ORG_ID] = session.organization.id
        }
    }

    override suspend fun clearSession() {
        _activeSession.value = null
        dataStore.edit { prefs ->
            prefs.remove(KEY_SESSION)
        }
    }

    override suspend fun setSelectedOrgId(orgId: String?) {
        _selectedOrgId.value = orgId
        dataStore.edit { prefs ->
            if (orgId == null) prefs.remove(KEY_SELECTED_ORG_ID) else prefs[KEY_SELECTED_ORG_ID] = orgId
        }
    }

    override fun listTrustedDevices(): List<TrustedDevice> {
        val current = deviceIdCache
        val now = Instant.now().toString()
        val devices = mutableListOf(
            TrustedDevice(
                deviceId = "web-chrome-desktop",
                deviceName = "Chrome on Windows Workstation",
                platform = "Web",
                lastIp = "103.21.58.14",
                lastVerifiedAt = "Today, 09:42 IST",
                isCurrent = false,
            ),
        )
        _trustedDeviceIds.value.forEach { id ->
            devices.add(
                TrustedDevice(
                    deviceId = id,
                    deviceName = if (id == current) "This Android Device" else "Trusted Android Device",
                    platform = "Android",
                    lastIp = "103.21.58.92",
                    lastVerifiedAt = if (id == current) "Just now" else now.take(16),
                    isCurrent = id == current,
                ),
            )
        }
        return devices
    }

    companion object {
        private val KEY_SESSION = stringPreferencesKey("active_session_json")
        private val KEY_TRUSTED_DEVICES = stringSetPreferencesKey("trusted_device_ids")
        private val KEY_DEVICE_ID = stringPreferencesKey("device_id")
        private val KEY_SELECTED_ORG_ID = stringPreferencesKey("selected_org_id")
    }
}

/**
 * Pure in-memory SessionStore ideal for fast JVM unit tests and previews.
 */
class InMemorySessionStore(
    private val initialDeviceId: String = "android-test-device-1",
    initialTrustedDevices: Set<String> = emptySet(),
) : SessionStore {
    private val _activeSession = MutableStateFlow<AuthSession?>(null)
    override val activeSession: StateFlow<AuthSession?> = _activeSession.asStateFlow()

    private val _trustedDeviceIds = MutableStateFlow(initialTrustedDevices)
    override val trustedDeviceIds: StateFlow<Set<String>> = _trustedDeviceIds.asStateFlow()

    private val _selectedOrgId = MutableStateFlow<String?>(null)
    override val selectedOrgId: StateFlow<String?> = _selectedOrgId.asStateFlow()

    override fun getDeviceId(): String = initialDeviceId

    override suspend fun isDeviceTrusted(deviceId: String): Boolean =
        _trustedDeviceIds.value.contains(deviceId)

    override suspend fun trustDevice(deviceId: String) {
        _trustedDeviceIds.value = _trustedDeviceIds.value + deviceId
    }

    override suspend fun revokeDevice(deviceId: String) {
        _trustedDeviceIds.value = _trustedDeviceIds.value - deviceId
    }

    override suspend fun saveSession(session: AuthSession) {
        _activeSession.value = session
        _selectedOrgId.value = session.organization.id
    }

    override suspend fun clearSession() {
        _activeSession.value = null
    }

    override suspend fun setSelectedOrgId(orgId: String?) {
        _selectedOrgId.value = orgId
    }

    override fun listTrustedDevices(): List<TrustedDevice> =
        _trustedDeviceIds.value.map { id ->
            TrustedDevice(
                deviceId = id,
                deviceName = if (id == initialDeviceId) "This Android Device" else "Trusted Device",
                platform = "Android",
                lastIp = "127.0.0.1",
                lastVerifiedAt = "Just now",
                isCurrent = id == initialDeviceId,
            )
        }
}
