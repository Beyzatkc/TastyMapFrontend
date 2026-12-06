package org.beem.tastymap.core.local

import com.russhwolf.settings.Settings
import com.russhwolf.settings.get
import com.russhwolf.settings.set
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.beem.tastymap.getPlatform

interface SettingsManager {
    val isDarkMode: StateFlow<Boolean?>
    fun setDarkMode(isEnabled: Boolean)

    val languageCode: StateFlow<String>
    fun setLanguageCode(code: String)

    val isNotificationsEnabled: StateFlow<Boolean?>
    fun setNotificationsEnabled(isEnabled: Boolean)
    fun getLastSyncedFcmToken(): String?
    fun saveLastSyncedFcmToken(token: String)
    fun clearLastSyncedFcmToken()
}

class SettingsManagerImpl(private val settings: Settings) : SettingsManager {
    companion object {
        private const val KEY_DARK_MODE = "is_dark_mode"
        private const val KEY_LANGUAGE = "selected_language_code"
        private const val KEY_NOTIFICATIONS = "is_notifications_enabled"
        private const val DEFAULT_LANGUAGE = "tr"
        private const val KEY_LAST_FCM_TOKEN = "last_synced_fcm_token"
    }

    private val _isDarkMode = MutableStateFlow<Boolean?>(settings[KEY_DARK_MODE])
    override val isDarkMode: StateFlow<Boolean?> = _isDarkMode.asStateFlow()

    private val _languageCode = MutableStateFlow(
        settings[KEY_LANGUAGE] ?: DEFAULT_LANGUAGE
    )
    override val languageCode: StateFlow<String> = _languageCode.asStateFlow()

    private val _isNotificationsEnabled = MutableStateFlow<Boolean?>(settings[KEY_NOTIFICATIONS])

    override val isNotificationsEnabled: StateFlow<Boolean?> = _isNotificationsEnabled.asStateFlow()

    override fun setLanguageCode(code: String) {
        settings[KEY_LANGUAGE] = code
        _languageCode.value = code
    }

    override fun setDarkMode(isEnabled: Boolean) {
        settings[KEY_DARK_MODE] = isEnabled
        _isDarkMode.value = isEnabled
    }

    override fun setNotificationsEnabled(isEnabled: Boolean) {
        settings[KEY_NOTIFICATIONS] = isEnabled
        _isNotificationsEnabled.value = isEnabled
    }
    override fun getLastSyncedFcmToken(): String? = settings[KEY_LAST_FCM_TOKEN]

    override fun saveLastSyncedFcmToken(token: String) {
        settings[KEY_LAST_FCM_TOKEN] = token
    }

    override fun clearLastSyncedFcmToken() {
        settings.remove(KEY_LAST_FCM_TOKEN)
    }
}
