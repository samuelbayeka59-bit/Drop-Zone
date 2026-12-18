package com.example.data.network

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import java.security.MessageDigest

object DeviceIdProvider {
    @SuppressLint("HardwareIds")
    fun getPersistentDeviceId(context: Context): String {
        val rawAndroidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ).orEmpty()

        val cleaned = rawAndroidId.replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        if (cleaned.length >= 6) {
            return "dz_${cleaned.take(64)}"
        }

        val fallbackSeed = "${android.os.Build.BRAND}_${android.os.Build.MODEL}_${context.packageName}"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(fallbackSeed.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return "dz_$digest"
    }
}
