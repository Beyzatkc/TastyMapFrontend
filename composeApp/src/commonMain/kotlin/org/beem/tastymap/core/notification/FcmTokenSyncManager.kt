package org.beem.tastymap.core.notification

import org.beem.tastymap.core.local.SettingsManager
import org.beem.tastymap.core.network.ResultWrapper
import org.beem.tastymap.core.provider.DeviceInfoProvider
import org.beem.tastymap.data.repository.UserDeviceRepository

class FcmTokenSyncManager(
    private val deviceInfoProvider: DeviceInfoProvider,
    private val settingsManager: SettingsManager,
    private val userDeviceRepository: UserDeviceRepository
) {
    suspend fun syncIfNeeded() {
        val currentToken = deviceInfoProvider.getFcmTokenSilently()
        if (currentToken.isNullOrBlank()) return

        val lastSyncedToken = settingsManager.getLastSyncedFcmToken()
        if (currentToken == lastSyncedToken) return

        val result = userDeviceRepository.updateFcmToken(currentToken)
        if (result is ResultWrapper.Success) {
            settingsManager.saveLastSyncedFcmToken(currentToken)
        }
    }

    suspend fun syncToken(newToken: String) {
        if (newToken.isBlank()) return
        val result = userDeviceRepository.updateFcmToken(newToken)
        if (result is ResultWrapper.Success) {
            settingsManager.saveLastSyncedFcmToken(newToken)
        }
    }

    fun clearCache() {
        settingsManager.clearLastSyncedFcmToken()
    }
}