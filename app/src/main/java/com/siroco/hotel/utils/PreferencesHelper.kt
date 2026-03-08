package com.siroco.hotel.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesHelper(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveUserSession(userId: String, isAdmin: Boolean = false) {
        prefs.edit().apply {
            putString(Constants.KEY_USER_ID, userId)
            putBoolean(Constants.KEY_IS_LOGGED_IN, true)
            putBoolean(Constants.KEY_IS_ADMIN, isAdmin)
            apply()
        }
    }

    fun clearUserSession() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false)

    fun isAdmin(): Boolean = prefs.getBoolean(Constants.KEY_IS_ADMIN, false)

    fun getUserId(): String? = prefs.getString(Constants.KEY_USER_ID, null)
}