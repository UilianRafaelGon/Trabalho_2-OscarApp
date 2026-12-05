package com.academia.oscarapp.network

import android.content.Context
import android.content.SharedPreferences
import com.academia.oscarapp.App

object BackendConfig {

    private const val PREFS_NAME = "oscar_backend_prefs"
    private const val KEY_BASE_URL = "base_url"

    private const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/"

    private val prefs: SharedPreferences by lazy {
        App.instance.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getBaseUrl(): String {
        return prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
    }

    fun setBaseUrl(url: String) {
        val cleaned = url.trim()
        val finalUrl = if (cleaned.endsWith("/")) cleaned else "$cleaned/"
        prefs.edit().putString(KEY_BASE_URL, finalUrl).apply()
    }
}
