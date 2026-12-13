package com.daksliv.mylifeos.security

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

object BiometricHelper {

    fun canAuthenticate(context: Context): Boolean {
        val bm = BiometricManager.from(context)
        return bm.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun prompt(
        activity: ComponentActivity,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val fa = activity as? FragmentActivity
        if (fa == null) {
            onFailure("Activity cast failed")
            return
        }
        val bm = BiometricManager.from(fa)
        val credOk = bm.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
        if (!credOk) {
            onFailure("No PIN, pattern or password set on device")
            return
        }
        val executor = ContextCompat.getMainExecutor(fa)
        val cb = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onFailure(errString.toString())
            }
        }
        val prompt = BiometricPrompt(fa, executor, cb)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock MyLifeOS")
            .setSubtitle("Enter your PIN, pattern or password")
            .setAllowedAuthenticators(BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()
        prompt.authenticate(info)
    }
}