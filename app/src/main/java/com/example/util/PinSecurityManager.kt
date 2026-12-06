package com.example.util

import android.content.Context
import android.content.SharedPreferences

object PinSecurityManager {
    private const val PREFS_NAME = "rhr_security_prefs"
    private const val KEY_PIN_ENABLED = "key_pin_enabled"
    private const val KEY_PIN_CODE = "key_pin_code"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isPinEnabled(context: Context): Boolean {
        val prefs = getPrefs(context)
        val enabled = prefs.getBoolean(KEY_PIN_ENABLED, false)
        val code = prefs.getString(KEY_PIN_CODE, "") ?: ""
        return enabled && code.length == 4
    }

    fun setPin(context: Context, pin: String) {
        if (pin.length == 4) {
            getPrefs(context).edit()
                .putBoolean(KEY_PIN_ENABLED, true)
                .putString(KEY_PIN_CODE, pin)
                .apply()
        }
    }

    fun disablePin(context: Context) {
        getPrefs(context).edit()
            .putBoolean(KEY_PIN_ENABLED, false)
            .remove(KEY_PIN_CODE)
            .apply()
    }

    fun verifyPin(context: Context, enteredPin: String): Boolean {
        val saved = getPrefs(context).getString(KEY_PIN_CODE, "") ?: ""
        return saved.isNotEmpty() && saved == enteredPin
    }
}
