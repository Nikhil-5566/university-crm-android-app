package com.university.crm.core.data

import android.os.Build
import com.university.crm.core.model.DeviceInfo
import java.util.UUID

/**
 * Generates and formats stable device fingerprints used for recognized-device OTP checks.
 */
class DeviceFingerprint(
    private val persistedDeviceIdProvider: () -> String?,
    private val persistDeviceId: (String) -> Unit,
) {
    @Volatile
    private var cachedId: String? = null

    fun currentDeviceId(): String {
        cachedId?.let { return it }
        val stored = persistedDeviceIdProvider()
        if (!stored.isNullOrBlank()) {
            cachedId = stored
            return stored
        }
        val generated = "android-${UUID.randomUUID().toString().take(12)}"
        persistDeviceId(generated)
        cachedId = generated
        return generated
    }

    fun currentDeviceInfo(): DeviceInfo {
        val manufacturer = runCatching { Build.MANUFACTURER }.getOrDefault("Android")
        val model = runCatching { Build.MODEL }.getOrDefault("Device")
        val osVersion = runCatching { Build.VERSION.RELEASE }.getOrDefault("14")
        return DeviceInfo(
            deviceId = currentDeviceId(),
            deviceName = "$manufacturer $model".trim(),
            platform = "Android",
            osVersion = osVersion,
            appVersion = "1.0.0",
        )
    }
}
