package com.yourname.stageconnect

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun save(id: Int, name: String, role: String) =
        prefs.edit().putInt("id", id).putString("name", name).putString("role", role).apply()

    val userId get() = prefs.getInt("id", -1)
    val userName get() = prefs.getString("name", "") ?: ""
    val role get() = prefs.getString("role", "") ?: ""
    val isLoggedIn get() = userId != -1
    fun clear() = prefs.edit().clear().apply()
}