package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("zamalek_news_session", Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow<Long?>(getSavedUserId())
    val currentUserId: StateFlow<Long?> = _currentUserId

    private fun getSavedUserId(): Long? {
        val id = prefs.getLong("user_id", -1L)
        return if (id == -1L) null else id
    }

    fun saveUserSession(userId: Long) {
        prefs.edit().putLong("user_id", userId).apply()
        _currentUserId.value = userId
    }

    fun clearSession() {
        prefs.edit().remove("user_id").apply()
        _currentUserId.value = null
    }
}
