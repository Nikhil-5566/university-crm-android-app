package com.university.crm.core.data

import android.content.Context
import com.university.crm.core.network.ApiClient

/**
 * Simple manual DI container exposed from `CrmApplication.container`.
 */
class AppContainer(context: Context) {
    val sessionManager: SessionManager = SessionManager(context.applicationContext)

    val deviceFingerprint: DeviceFingerprint = DeviceFingerprint(
        persistedDeviceIdProvider = { sessionManager.getDeviceId() },
        persistDeviceId = { /* persisted via SessionManager DataStore */ },
    )

    val apiClient: ApiClient = ApiClient(
        baseUrl = ApiClient.DEFAULT_BASE_URL,
        tokenProvider = { sessionManager.activeSession.value?.accessToken },
        deviceIdProvider = { sessionManager.getDeviceId() },
        organizationIdProvider = { sessionManager.selectedOrgId.value },
    )

    val repository: CrmRepository = DefaultCrmRepository(
        sessionStore = sessionManager,
        apiService = apiClient.service,
    )

    suspend fun initialize() {
        sessionManager.hydrate()
    }
}
