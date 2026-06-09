package com.example.utils

import android.content.Context
import com.example.model.PeriodLog
import org.json.JSONArray

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("cicitakip_prefs", Context.MODE_PRIVATE)

    fun getLogs(): List<PeriodLog> {
        val jsonStr = prefs.getString("period_logs", "[]") ?: "[]"
        val list = mutableListOf<PeriodLog>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                list.add(PeriodLog.fromJsonObject(arr.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list.sortedBy { it.date }
    }

    fun saveLogs(logs: List<PeriodLog>) {
        val arr = JSONArray()
        logs.sortedBy { it.date }.forEach {
            arr.put(it.toJsonObject())
        }
        prefs.edit().putString("period_logs", arr.toString()).apply()
    }

    fun addLog(log: PeriodLog) {
        val current = getLogs().filter { it.date != log.date }.toMutableList()
        current.add(log)
        saveLogs(current)
    }

    fun deleteLog(date: String) {
        val filtered = getLogs().filter { it.date != date }
        saveLogs(filtered)
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    var partnerName: String
        get() = prefs.getString("partner_name", "Esin") ?: "Esin"
        set(value) = prefs.edit().putString("partner_name", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "Melih") ?: "Melih"
        set(value) = prefs.edit().putString("user_name", value).apply()

    var customApiKey: String
        get() = prefs.getString("gemini_api_key", "") ?: ""
        set(value) = prefs.edit().putString("gemini_api_key", value).apply()
}
