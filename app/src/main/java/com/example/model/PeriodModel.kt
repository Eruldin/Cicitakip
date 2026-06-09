package com.example.model

import org.json.JSONObject

data class PeriodLog(
    val date: String, // "yyyy-MM-dd"
    val bleedingLevel: String, // Yok, Lekelenme, Hafif, Orta, Yoğun
    val partnerMood: String,
    val notes: String
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("date", date)
            put("bleedingLevel", bleedingLevel)
            put("partnerMood", partnerMood)
            put("notes", notes)
        }
    }

    companion object {
        fun fromJsonObject(json: JSONObject): PeriodLog {
            return PeriodLog(
                date = json.optString("date", ""),
                bleedingLevel = json.optString("bleedingLevel", "Yok"),
                partnerMood = json.optString("partnerMood", ""),
                notes = json.optString("notes", "")
            )
        }
    }
}
