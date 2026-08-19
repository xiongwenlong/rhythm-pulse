package com.rhythmpulse.music.data.remote

import android.content.Context
import android.content.SharedPreferences

class ApiConfig(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var jamendoClientId: String
        get() = prefs.getString(KEY_JAMENDO_CLIENT_ID, "") ?: ""
        set(value) = prefs.edit().putString(KEY_JAMENDO_CLIENT_ID, value).apply()

    fun hasJamendoClientId(): Boolean = jamendoClientId.isNotBlank()

    fun clearJamendoClientId() {
        prefs.edit().remove(KEY_JAMENDO_CLIENT_ID).apply()
    }

    companion object {
        private const val PREFS_NAME = "rhythmpulse_api_config"
        private const val KEY_JAMENDO_CLIENT_ID = "jamendo_client_id"
    }
}