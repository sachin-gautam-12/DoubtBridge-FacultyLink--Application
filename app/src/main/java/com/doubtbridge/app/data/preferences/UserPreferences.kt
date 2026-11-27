package com.doubtbridge.app.data.preferences

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Small persisted-state store for everything that is *not* relational data:
 * the signed-in user, the theme flag and the notification flag.
 *
 * Each value is exposed as a [StateFlow] so Compose (and ViewModels) can react to changes live.
 */
class UserPreferences(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /* --------------------------- Signed-in user --------------------------- */

    private val _currentUserId = MutableStateFlow(prefs.getString(KEY_CURRENT_USER_ID, null))
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    /* ------------------------------- Theme ------------------------------- */

    private val _darkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK_THEME, true))
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    /* --------------------------- Notifications --------------------------- */

    private val _notificationsEnabled = MutableStateFlow(prefs.getBoolean(KEY_NOTIFICATIONS, true))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    /* ---------------------------- Housekeeping --------------------------- */

    private val _lastOpenedConversation = MutableStateFlow(prefs.getString(KEY_LAST_CONVERSATION, null))
    val lastOpenedConversation: StateFlow<String?> = _lastOpenedConversation.asStateFlow()

    fun saveCurrentUserId(userId: String?) {
        prefs.edit {
            if (userId == null) remove(KEY_CURRENT_USER_ID) else putString(KEY_CURRENT_USER_ID, userId)
        }
        _currentUserId.value = userId
    }

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_DARK_THEME, enabled) }
        _darkTheme.value = enabled
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_NOTIFICATIONS, enabled) }
        _notificationsEnabled.value = enabled
    }

    fun rememberConversation(conversationId: String) {
        prefs.edit { putString(KEY_LAST_CONVERSATION, conversationId) }
        _lastOpenedConversation.value = conversationId
    }

    /** Wipes every stored preference (used when an account is deleted). */
    fun clear() {
        prefs.edit { clear() }
        _currentUserId.value = null
        _darkTheme.value = true
        _notificationsEnabled.value = true
        _lastOpenedConversation.value = null
    }

    companion object {
        private const val PREFS_NAME = "doubtbridge_preferences"
        private const val KEY_CURRENT_USER_ID = "key_current_user_id"
        private const val KEY_DARK_THEME = "key_dark_theme"
        private const val KEY_NOTIFICATIONS = "key_notifications_enabled"
        private const val KEY_LAST_CONVERSATION = "key_last_conversation"
    }
}
