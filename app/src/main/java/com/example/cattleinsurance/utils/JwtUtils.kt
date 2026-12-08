package com.example.cattleinsurance.utils

import android.util.Base64
import android.util.Log
import org.json.JSONObject
import java.nio.charset.StandardCharsets

object JwtUtils {

    fun isValidJwt(token: String?): Boolean {
        if (token.isNullOrBlank()) return false
        val cleaned = token.trim().replace(Regex("^Bearer\\s+", RegexOption.IGNORE_CASE), "")
        val parts = cleaned.split(".")
        return parts.size == 3
    }

    fun isJwtExpired(token: String?): Boolean {
        if (!isValidJwt(token)) return true
        val cleaned = token!!.trim().replace(Regex("^Bearer\\s+", RegexOption.IGNORE_CASE), "")
        val parts = cleaned.split(".")
        return try {
            val payloadJsonStr = String(
                Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP),
                StandardCharsets.UTF_8
            )
            val jsonObject = JSONObject(payloadJsonStr)
            if (jsonObject.has("exp")) {
                val expSeconds = jsonObject.getLong("exp")
                val currentSeconds = System.currentTimeMillis() / 1000
                currentSeconds >= expSeconds
            } else {
                false
            }
        } catch (_: Exception) {
            true
        }
    }

    fun validateAndLogToken(token: String?): Boolean {
        val isPresent = !token.isNullOrBlank()
        val isValidFormat = isValidJwt(token)
        val isExpired = isJwtExpired(token)

        Log.d("JwtUtils", "Token present: $isPresent, validFormat: $isValidFormat, expired: $isExpired")

        return isPresent && isValidFormat && !isExpired
    }
}
