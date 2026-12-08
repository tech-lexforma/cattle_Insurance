package com.example.cattleinsurance.utils

import android.util.Base64
import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionUtils {

    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    // 16-byte secret key and IV for local offline sensitive data encryption
    private val SECRET_KEY = "CattleInsure#2026".toByteArray(StandardCharsets.UTF_8)
    private val INIT_VECTOR = "1234567890123456".toByteArray(StandardCharsets.UTF_8)

    fun encrypt(value: String?): String {
        if (value.isNullOrEmpty()) return ""
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val keySpec = SecretKeySpec(SECRET_KEY, "AES")
            val ivSpec = IvParameterSpec(INIT_VECTOR)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
            val encrypted = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
        } catch (e: Exception) {
            value
        }
    }

    fun decrypt(encryptedValue: String?): String {
        if (encryptedValue.isNullOrEmpty()) return ""
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val keySpec = SecretKeySpec(SECRET_KEY, "AES")
            val ivSpec = IvParameterSpec(INIT_VECTOR)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
            val decodedBytes = Base64.decode(encryptedValue, Base64.NO_WRAP)
            val decrypted = cipher.doFinal(decodedBytes)
            String(decrypted, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            encryptedValue
        }
    }
}
