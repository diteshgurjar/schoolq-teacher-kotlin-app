package com.educore.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.educore.core.model.AcademicSessionInfo
import com.educore.core.model.AppClientId
import com.educore.core.model.PermissionSet
import com.educore.core.model.SchoolTenantInfo
import com.educore.core.model.SessionState
import com.educore.core.model.UserProfile

data class TokenPair(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: String = ""
)

class EncryptedTokenStore(context: Context, appClient: AppClientId) {
    private val prefsName = "educore_secure_${appClient.wireValue}"

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context.applicationContext,
            prefsName,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        context.applicationContext.getSharedPreferences("${prefsName}_fallback", Context.MODE_PRIVATE)
    }

    fun getAccessToken(): String = prefs.getString(KEY_ACCESS_TOKEN, "").orEmpty()
    fun getRefreshToken(): String = prefs.getString(KEY_REFRESH_TOKEN, "").orEmpty()
    fun getServerUrl(): String = prefs.getString(KEY_SERVER_URL, "").orEmpty()
    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, false)
    fun isPushAlertsEnabled(): Boolean = prefs.getBoolean(KEY_PUSH_ALERTS, true)
    fun isRememberMe(): Boolean = prefs.getBoolean(KEY_REMEMBER_ME, true)
    fun getRememberedIdentifier(): String = prefs.getString(KEY_REMEMBERED_ID, "").orEmpty()

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    fun setPushAlertsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PUSH_ALERTS, enabled).apply()
    }

    fun saveRememberedLogin(remember: Boolean, identifier: String) {
        prefs.edit()
            .putBoolean(KEY_REMEMBER_ME, remember)
            .putString(KEY_REMEMBERED_ID, if (remember) identifier.trim() else "")
            .apply()
    }

    fun saveOfflineCache(key: String, payload: String) {
        prefs.edit().putString("offline_cache_$key", payload).apply()
    }

    fun loadOfflineCache(key: String): String = prefs.getString("offline_cache_$key", "").orEmpty()

    fun saveServerUrl(url: String) {
        prefs.edit().putString(KEY_SERVER_URL, InputValidator.normalizeBaseUrl(url)).apply()
    }

    fun saveTokens(pair: TokenPair) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, pair.accessToken)
            .putString(KEY_REFRESH_TOKEN, pair.refreshToken)
            .putString(KEY_EXPIRES_AT, pair.expiresAt)
            .apply()
    }

    fun saveSessionSnapshot(state: SessionState) {
        prefs.edit()
            .putBoolean(KEY_IS_DEMO, state.isDemoMode)
            .putInt(KEY_SCHOOL_ID, state.school.id)
            .putString(KEY_SCHOOL_NAME, state.school.name)
            .putString(KEY_SCHOOL_TAGLINE, state.school.tagline)
            .putInt(KEY_USER_ID, state.user.id)
            .putString(KEY_USER_NAME, state.user.fullName)
            .putString(KEY_USER_ROLE, state.user.role)
            .putString(KEY_ROLE_LABEL, state.user.roleLabel)
            .putString(KEY_EMPLOYEE_ID, state.user.employeeId)
            .putString(KEY_DESIGNATION, state.user.designation)
            .putInt(KEY_STAFF_ID, state.user.staffId)
            .putStringSet(KEY_PERMISSIONS, state.user.permissions.permissions)
            .putBoolean(KEY_AI_CONFIGURED, state.aiConfigured)
            .putString(KEY_SESSION_NAME, state.activeSession.name)
            .putInt(KEY_SESSION_ID, state.activeSession.id)
            .apply()
    }

    fun loadSessionSnapshot(): SessionState? {
        val token = getAccessToken()
        val isDemo = prefs.getBoolean(KEY_IS_DEMO, false)
        if (token.isEmpty() && !isDemo) return null
        val role = prefs.getString(KEY_USER_ROLE, "").orEmpty()
        val perms = prefs.getStringSet(KEY_PERMISSIONS, emptySet()).orEmpty()
        return SessionState(
            isAuthenticated = true,
            isDemoMode = isDemo,
            serverUrl = getServerUrl(),
            school = SchoolTenantInfo(
                id = prefs.getInt(KEY_SCHOOL_ID, 1),
                name = prefs.getString(KEY_SCHOOL_NAME, "EduCore School").orEmpty(),
                tagline = prefs.getString(KEY_SCHOOL_TAGLINE, "").orEmpty()
            ),
            activeSession = AcademicSessionInfo(
                id = prefs.getInt(KEY_SESSION_ID, 1),
                name = prefs.getString(KEY_SESSION_NAME, "2025-26").orEmpty()
            ),
            user = UserProfile(
                id = prefs.getInt(KEY_USER_ID, 0),
                schoolId = prefs.getInt(KEY_SCHOOL_ID, 1),
                fullName = prefs.getString(KEY_USER_NAME, "").orEmpty(),
                role = role,
                roleLabel = prefs.getString(KEY_ROLE_LABEL, role).orEmpty(),
                staffId = prefs.getInt(KEY_STAFF_ID, 0),
                employeeId = prefs.getString(KEY_EMPLOYEE_ID, "").orEmpty(),
                designation = prefs.getString(KEY_DESIGNATION, "").orEmpty(),
                permissions = PermissionSet(perms, role)
            ),
            aiConfigured = prefs.getBoolean(KEY_AI_CONFIGURED, false)
        )
    }

    fun clearSession() {
        val savedUrl = getServerUrl()
        val dark = isDarkTheme()
        val remember = isRememberMe()
        val rememberedId = getRememberedIdentifier()
        val pushEnabled = isPushAlertsEnabled()
        prefs.edit().clear()
            .putString(KEY_SERVER_URL, savedUrl)
            .putBoolean(KEY_DARK_THEME, dark)
            .putBoolean(KEY_REMEMBER_ME, remember)
            .putString(KEY_REMEMBERED_ID, rememberedId)
            .putBoolean(KEY_PUSH_ALERTS, pushEnabled)
            .apply()
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_SERVER_URL = "server_url"
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_PUSH_ALERTS = "push_alerts"
        const val KEY_REMEMBER_ME = "remember_me"
        const val KEY_REMEMBERED_ID = "remembered_id"
        const val KEY_IS_DEMO = "is_demo"
        const val KEY_SCHOOL_ID = "school_id"
        const val KEY_SCHOOL_NAME = "school_name"
        const val KEY_SCHOOL_TAGLINE = "school_tagline"
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_NAME = "user_name"
        const val KEY_USER_ROLE = "user_role"
        const val KEY_ROLE_LABEL = "role_label"
        const val KEY_STAFF_ID = "staff_id"
        const val KEY_EMPLOYEE_ID = "employee_id"
        const val KEY_DESIGNATION = "designation"
        const val KEY_PERMISSIONS = "permissions"
        const val KEY_AI_CONFIGURED = "ai_configured"
        const val KEY_SESSION_NAME = "session_name"
        const val KEY_SESSION_ID = "session_id"
    }
}
