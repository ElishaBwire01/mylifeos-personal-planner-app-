package com.daksliv.mylifeos.security

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoHelper {

    private const val PREFS_NAME = "mylifeos_secure_prefs"
    private const val KEY_ALIAS = "diary_aes_key"
    private const val GCM_TAG_LENGTH = 128
    private const val IV_LENGTH = 12

    private fun getSecretKey(context: Context): ByteArray {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        val prefs = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        val stored = prefs.getString(KEY_ALIAS, null)
        if (stored != null) {
            return Base64.decode(stored, Base64.NO_WRAP)
        }
        val key = ByteArray(32)
        SecureRandom().nextBytes(key)
        prefs.edit().putString(KEY_ALIAS, Base64.encodeToString(key, Base64.NO_WRAP)).apply()
        return key
    }

    fun encrypt(context: Context, plaintext: String): String {
        if (plaintext.isEmpty()) return ""
        val key = getSecretKey(context)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"))
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + ciphertext.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decrypt(context: Context, encoded: String): String {
        if (encoded.isEmpty()) return ""
        return try {
            val key = getSecretKey(context)
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            if (combined.size < IV_LENGTH) encoded
            else {
                val iv = ByteArray(IV_LENGTH)
                System.arraycopy(combined, 0, iv, 0, IV_LENGTH)
                val ct = ByteArray(combined.size - IV_LENGTH)
                System.arraycopy(combined, IV_LENGTH, ct, 0, ct.size)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_LENGTH, iv))
                String(cipher.doFinal(ct), Charsets.UTF_8)
            }
        } catch (e: Exception) {
            encoded
        }
    }
}