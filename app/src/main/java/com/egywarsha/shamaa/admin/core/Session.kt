package com.egywarsha.shamaa.admin.core

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val fullName: String?,
    val expiresAtMillis: Long,
)

class SessionStore(context: Context) {
    private val prefs: SharedPreferences = runCatching {
        val mk = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        EncryptedSharedPreferences.create(
            context,
            "shamaa_admin_session",
            mk,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        ) as SharedPreferences
    }.getOrElse {
        context.getSharedPreferences("shamaa_admin_session_plain", Context.MODE_PRIVATE)
    }

    fun load(): Session? {
        val t = prefs.getString("access", null) ?: return null
        val r = prefs.getString("refresh", null) ?: return null
        val u = prefs.getString("uid", null) ?: return null
        return Session(
            accessToken = t,
            refreshToken = r,
            userId = u,
            email = prefs.getString("email", "") ?: "",
            fullName = prefs.getString("name", null),
            expiresAtMillis = prefs.getLong("exp", 0L),
        )
    }

    fun save(s: Session) {
        prefs.edit()
            .putString("access", s.accessToken)
            .putString("refresh", s.refreshToken)
            .putString("uid", s.userId)
            .putString("email", s.email)
            .putString("name", s.fullName)
            .putLong("exp", s.expiresAtMillis)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
