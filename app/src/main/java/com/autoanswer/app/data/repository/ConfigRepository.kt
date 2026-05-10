package com.autoanswer.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.autoanswer.app.data.model.AppConfig
import com.autoanswer.app.data.model.CaptureRegion
import com.google.gson.Gson

class ConfigRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getConfig(): AppConfig {
        return AppConfig(
            apiKey = prefs.getString(KEY_API_KEY, "") ?: "",
            baseUrl = prefs.getString(KEY_BASE_URL, "https://api.deepseek.com/v1") ?: "https://api.deepseek.com/v1",
            model = prefs.getString(KEY_MODEL, "deepseek-chat") ?: "deepseek-chat",
            enableSearch = prefs.getBoolean(KEY_ENABLE_SEARCH, true),
            scanInterval = prefs.getFloat(KEY_SCAN_INTERVAL, 1.0f),
            captureRegion = getCaptureRegion()
        )
    }

    fun saveConfig(config: AppConfig) {
        prefs.edit().apply {
            putString(KEY_API_KEY, config.apiKey)
            putString(KEY_BASE_URL, config.baseUrl)
            putString(KEY_MODEL, config.model)
            putBoolean(KEY_ENABLE_SEARCH, config.enableSearch)
            putFloat(KEY_SCAN_INTERVAL, config.scanInterval)
            putString(KEY_CAPTURE_REGION, gson.toJson(config.captureRegion))
            apply()
        }
    }

    fun getCaptureRegion(): CaptureRegion {
        val json = prefs.getString(KEY_CAPTURE_REGION, null)
        return if (json != null) {
            try {
                gson.fromJson(json, CaptureRegion::class.java)
            } catch (e: Exception) {
                CaptureRegion()
            }
        } else {
            CaptureRegion()
        }
    }

    fun saveCaptureRegion(region: CaptureRegion) {
        prefs.edit().putString(KEY_CAPTURE_REGION, gson.toJson(region)).apply()
    }

    fun hasValidApiKey(): Boolean {
        val key = prefs.getString(KEY_API_KEY, "") ?: ""
        return key.isNotBlank() && !key.contains("your-key")
    }

    companion object {
        private const val PREFS_NAME = "autoanswer_config"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_MODEL = "model"
        private const val KEY_ENABLE_SEARCH = "enable_search"
        private const val KEY_SCAN_INTERVAL = "scan_interval"
        private const val KEY_CAPTURE_REGION = "capture_region"
    }
}
