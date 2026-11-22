package com.example.julioyclaudioproyecto.local

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun save(userId: Int) = prefs.edit().putInt("user_id", userId).apply()
    fun userId(): Int = prefs.getInt("user_id", -1)
    fun clear() = prefs.edit().clear().apply()
}
