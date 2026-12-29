package com.educore.core.security

import org.json.JSONArray
import org.json.JSONObject

object InputValidator {
    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun isSecureHttpsOrLocalDebug(url: String): Boolean {
        val lower = url.trim().lowercase()
        return lower.startsWith("https://") ||
            lower.startsWith("http://10.0.2.2") ||
            lower.startsWith("http://localhost") ||
            lower.startsWith("http://127.0.0.1")
    }

    fun requireNonBlank(value: String, label: String): String? {
        return if (value.trim().isEmpty()) "$label is required." else null
    }

    fun parsePositiveAmount(raw: String): Double? {
        val v = raw.trim().toDoubleOrNull() ?: return null
        return if (v > 0.0 && v <= 10_000_000.0) v else null
    }

    fun isIsoDate(raw: String): Boolean = Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(raw.trim())
}

fun JSONObject.optStr(key: String, fallback: String = ""): String {
    if (isNull(key)) return fallback
    val v = optString(key, fallback)
    return if (v == "null") fallback else v
}

fun JSONObject.optIntSafe(key: String, fallback: Int = 0): Int {
    if (isNull(key)) return fallback
    return when (val v = opt(key)) {
        is Number -> v.toInt()
        is String -> v.trim().toIntOrNull() ?: fallback
        else -> fallback
    }
}

fun JSONObject.optDbl(key: String, fallback: Double = 0.0): Double {
    if (isNull(key)) return fallback
    return when (val v = opt(key)) {
        is Number -> v.toDouble()
        is String -> v.trim().toDoubleOrNull() ?: fallback
        else -> fallback
    }
}

fun JSONObject.optBoolSafe(key: String, fallback: Boolean = false): Boolean {
    if (isNull(key)) return fallback
    return when (val v = opt(key)) {
        is Boolean -> v
        is Number -> v.toInt() != 0
        is String -> v.equals("true", true) || v == "1"
        else -> fallback
    }
}

fun JSONObject.optArr(key: String): JSONArray = optJSONArray(key) ?: JSONArray()
