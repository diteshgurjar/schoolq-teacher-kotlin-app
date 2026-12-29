package com.educore.core.network

import com.educore.core.model.AcademicSessionInfo
import com.educore.core.model.AppClientId
import com.educore.core.model.PermissionSet
import com.educore.core.model.SchoolTenantInfo
import com.educore.core.model.SessionState
import com.educore.core.model.UserProfile
import com.educore.core.security.EncryptedTokenStore
import com.educore.core.security.InputValidator
import com.educore.core.security.TokenPair
import com.educore.core.security.optArr
import com.educore.core.security.optBoolSafe
import com.educore.core.security.optIntSafe
import com.educore.core.security.optStr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Failure(
        val message: String,
        val httpCode: Int = 0,
        val isNetworkError: Boolean = false,
        val payload: JSONObject? = null
    ) : ApiResult<Nothing>()
}

class ApiClient(
    private val appClient: AppClientId,
    private val tokenStore: EncryptedTokenStore,
    private val onSessionExpired: () -> Unit = {}
) {
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val refreshMutex = Mutex()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun getJson(endpointPath: String): ApiResult<JSONObject> =
        executeWithAutoRefresh { baseUrl, token ->
            val req = Request.Builder()
                .url("$baseUrl/api/v1/$endpointPath")
                .applyStandardHeaders(token)
                .get()
                .build()
            performCall(req)
        }

    suspend fun postJson(endpointPath: String, payload: JSONObject = JSONObject()): ApiResult<JSONObject> =
        executeWithAutoRefresh { baseUrl, token ->
            val body = payload.toString().toRequestBody(jsonMediaType)
            val req = Request.Builder()
                .url("$baseUrl/api/v1/$endpointPath")
                .applyStandardHeaders(token)
                .post(body)
                .build()
            performCall(req)
        }

    suspend fun postMultipart(
        endpointPath: String,
        fields: Map<String, String>,
        fileField: String?,
        fileName: String?,
        fileBytes: ByteArray?,
        mimeType: String = "application/octet-stream"
    ): ApiResult<JSONObject> = executeWithAutoRefresh { baseUrl, token ->
        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        fields.forEach { (k, v) -> builder.addFormDataPart(k, v) }
        if (fileField != null && fileName != null && fileBytes != null && fileBytes.isNotEmpty()) {
            builder.addFormDataPart(fileField, fileName, fileBytes.toRequestBody(mimeType.toMediaType()))
        }
        val req = Request.Builder()
            .url("$baseUrl/api/v1/$endpointPath")
            .applyStandardHeaders(token)
            .post(builder.build())
            .build()
        performCall(req)
    }

    suspend fun login(
        serverUrl: String,
        identifier: String,
        password: String,
        portal: String
    ): ApiResult<SessionState> {
        val baseUrl = InputValidator.normalizeBaseUrl(serverUrl)
        if (baseUrl.isEmpty()) {
            return ApiResult.Failure("Server URL is required.")
        }
        val payload = JSONObject().apply {
            put("identifier", identifier.trim())
            put("password", password)
            put("portal", portal)
            put("app_client", appClient.wireValue)
            put("device_platform", "android")
            put("device_name", android.os.Build.MODEL ?: "Android Device")
        }
        val req = Request.Builder()
            .url("$baseUrl/api/v1/auth.php?action=login")
            .addHeader("Accept", "application/json")
            .addHeader("X-App-Client", appClient.wireValue)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        return when (val res = performCall(req)) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> persistLoginResponse(baseUrl, res.data)
        }
    }

    suspend fun verifyLoginOtp(
        serverUrl: String,
        identifier: String,
        otp: String,
        portal: String
    ): ApiResult<SessionState> {
        val baseUrl = InputValidator.normalizeBaseUrl(serverUrl)
        if (baseUrl.isEmpty()) return ApiResult.Failure("Server URL is required.")
        val payload = JSONObject().apply {
            put("identifier", identifier.trim())
            put("otp", otp.trim())
            put("portal", portal)
            put("app_client", appClient.wireValue)
            put("device_platform", "android")
            put("device_name", android.os.Build.MODEL ?: "Android Device")
        }
        val req = Request.Builder()
            .url("$baseUrl/api/v1/auth.php?action=verify_login_otp")
            .addHeader("Accept", "application/json")
            .addHeader("X-App-Client", appClient.wireValue)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        return when (val res = performCall(req)) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> persistLoginResponse(baseUrl, res.data)
        }
    }

    suspend fun publicGet(serverUrl: String, endpointPath: String): ApiResult<JSONObject> {
        val baseUrl = InputValidator.normalizeBaseUrl(serverUrl)
        if (baseUrl.isEmpty()) return ApiResult.Failure("Server URL is required.")
        val req = Request.Builder()
            .url("$baseUrl/api/v1/$endpointPath")
            .addHeader("Accept", "application/json")
            .addHeader("X-App-Client", appClient.wireValue)
            .get()
            .build()
        return performCall(req)
    }

    suspend fun publicPost(serverUrl: String, endpointPath: String, payload: JSONObject): ApiResult<JSONObject> {
        val baseUrl = InputValidator.normalizeBaseUrl(serverUrl)
        if (baseUrl.isEmpty()) return ApiResult.Failure("Server URL is required.")
        val req = Request.Builder()
            .url("$baseUrl/api/v1/$endpointPath")
            .addHeader("Accept", "application/json")
            .addHeader("X-App-Client", appClient.wireValue)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        return performCall(req)
    }

    suspend fun getExternalJson(fullUrl: String): ApiResult<JSONObject> {
        val req = Request.Builder()
            .url(fullUrl)
            .addHeader("Accept", "application/json")
            .get()
            .build()
        return performCall(req)
    }

    private fun persistLoginResponse(baseUrl: String, json: JSONObject): ApiResult<SessionState> {
        val auth = json.optJSONObject("auth") ?: JSONObject()
        val token = auth.optStr("token")
        val refresh = auth.optStr("refresh_token")
        if (token.isEmpty()) {
            return ApiResult.Failure("Server returned empty authentication token.")
        }
        tokenStore.saveServerUrl(baseUrl)
        tokenStore.saveTokens(TokenPair(token, refresh, auth.optStr("expires_at")))
        val session = parseSessionResponse(json, baseUrl)
        tokenStore.saveSessionSnapshot(session)
        return ApiResult.Success(session)
    }

    fun parseSessionResponse(json: JSONObject, serverUrl: String): SessionState {
        val u = json.optJSONObject("user") ?: JSONObject()
        val s = json.optJSONObject("school") ?: JSONObject()
        val act = json.optJSONObject("active_session") ?: JSONObject()
        val st = u.optJSONObject("staff") ?: JSONObject()
        val permsJson = u.optArr("permissions")
        val permSet = buildSet {
            for (i in 0 until permsJson.length()) {
                val item = permsJson.optString(i, "").trim()
                if (item.isNotEmpty()) add(item)
            }
        }
        val role = u.optStr("role")
        return SessionState(
            isAuthenticated = true,
            isDemoMode = false,
            serverUrl = serverUrl,
            school = SchoolTenantInfo(
                id = s.optIntSafe("id", u.optIntSafe("school_id", 1)),
                name = s.optStr("name", "EduCore School"),
                tagline = s.optStr("tagline"),
                phone = s.optStr("phone"),
                email = s.optStr("email"),
                logoUrl = s.optStr("logo_url")
            ),
            activeSession = AcademicSessionInfo(
                id = act.optIntSafe("id", 1),
                name = act.optStr("name", "2025-26"),
                startDate = act.optStr("start_date"),
                endDate = act.optStr("end_date"),
                isActive = act.optBoolSafe("is_active", true)
            ),
            user = UserProfile(
                id = u.optIntSafe("id"),
                schoolId = u.optIntSafe("school_id", 1),
                username = u.optStr("username"),
                fullName = u.optStr("full_name"),
                email = u.optStr("email"),
                phone = u.optStr("phone"),
                role = role,
                roleLabel = u.optStr("role_label", role),
                avatarUrl = u.optStr("avatar_url"),
                isStaff = u.optBoolSafe("is_staff", true),
                staffId = st.optIntSafe("staff_id"),
                employeeId = st.optStr("employee_id"),
                designation = st.optStr("designation"),
                department = st.optStr("department"),
                permissions = PermissionSet(permSet, role)
            ),
            aiConfigured = json.optBoolSafe("ai_configured", false)
        )
    }

    private suspend fun executeWithAutoRefresh(
        block: suspend (baseUrl: String, token: String) -> ApiResult<JSONObject>
    ): ApiResult<JSONObject> {
        val baseUrl = tokenStore.getServerUrl()
        if (baseUrl.isEmpty()) {
            return ApiResult.Failure("Server URL not configured.")
        }
        val currentToken = tokenStore.getAccessToken()
        val firstAttempt = block(baseUrl, currentToken)
        if (firstAttempt is ApiResult.Failure && firstAttempt.httpCode == 401) {
            val refreshedToken = tryRefreshToken(baseUrl, currentToken)
            if (refreshedToken != null) {
                return block(baseUrl, refreshedToken)
            }
            tokenStore.clearSession()
            onSessionExpired()
        }
        return firstAttempt
    }

    private suspend fun tryRefreshToken(baseUrl: String, expiredToken: String): String? =
        refreshMutex.withLock {
            val latestToken = tokenStore.getAccessToken()
            if (latestToken.isNotEmpty() && latestToken != expiredToken) {
                return@withLock latestToken
            }
            val refreshToken = tokenStore.getRefreshToken()
            if (refreshToken.isEmpty()) return@withLock null

            val payload = JSONObject().put("refresh_token", refreshToken)
            val req = Request.Builder()
                .url("$baseUrl/api/v1/auth.php?action=refresh")
                .addHeader("Accept", "application/json")
                .addHeader("X-App-Client", appClient.wireValue)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            when (val res = performCall(req)) {
                is ApiResult.Success -> {
                    val auth = res.data.optJSONObject("auth") ?: return@withLock null
                    val newAccess = auth.optStr("token")
                    val newRefresh = auth.optStr("refresh_token", refreshToken)
                    if (newAccess.isEmpty()) return@withLock null
                    tokenStore.saveTokens(TokenPair(newAccess, newRefresh, auth.optStr("expires_at")))
                    newAccess
                }
                is ApiResult.Failure -> null
            }
        }

    private fun Request.Builder.applyStandardHeaders(token: String): Request.Builder = apply {
        addHeader("Accept", "application/json")
        addHeader("X-App-Client", appClient.wireValue)
        if (token.isNotEmpty()) {
            addHeader("Authorization", "Bearer $token")
        }
    }

    private suspend fun performCall(request: Request): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            try {
                http.newCall(request).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    val json = runCatching { JSONObject(raw) }.getOrNull()
                    if (!resp.isSuccessful) {
                        val errMsg = json?.optStr("error")?.takeIf { it.isNotEmpty() }
                            ?: json?.optStr("message")?.takeIf { it.isNotEmpty() }
                            ?: "HTTP ${resp.code}: Request failed"
                        return@withContext ApiResult.Failure(errMsg, resp.code, isNetworkError = false, payload = json)
                    }
                    if (json == null) {
                        return@withContext ApiResult.Failure("Invalid server response format.", resp.code)
                    }
                    if (json.has("ok") && !json.optBoolSafe("ok", true)) {
                        return@withContext ApiResult.Failure(
                            json.optStr("error", "Operation failed"),
                            resp.code
                        )
                    }
                    ApiResult.Success(json)
                }
            } catch (io: IOException) {
                ApiResult.Failure("Network unreachable: ${io.message ?: "check connection"}", 0, isNetworkError = true)
            } catch (t: Throwable) {
                ApiResult.Failure(t.message ?: "Unexpected error")
            }
        }
}
