package com.example.utils

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun getGeminiResponse(
        prompt: String,
        userApiKey: String,
        systemInstruction: String = ""
    ): String = withContext(Dispatchers.IO) {
        val apiKey = if (userApiKey.trim().isNotEmpty()) {
            userApiKey.trim()
        } else {
            BuildConfig.GEMINI_API_KEY
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Hata: Gemini API anahtarı eklenmemiş. Lütfen Ayarlar sayfasından kendi API anahtarınızı girin."
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

        val jsonRequest = JSONObject()

        // Build contents
        val contentsArray = JSONArray()
        val contentObj = JSONObject()
        contentObj.put("role", "user")
        val partsArray = JSONArray()
        val partObj = JSONObject()
        partObj.put("text", prompt)
        partsArray.put(partObj)
        contentObj.put("parts", partsArray)
        contentsArray.put(contentObj)
        jsonRequest.put("contents", contentsArray)

        // Build systemInstruction if present
        if (systemInstruction.isNotEmpty()) {
            val systemInstructionObj = JSONObject()
            val sysPartsArray = JSONArray()
            val sysPartObj = JSONObject()
            sysPartObj.put("text", systemInstruction)
            sysPartsArray.put(sysPartObj)
            systemInstructionObj.put("parts", sysPartsArray)
            jsonRequest.put("systemInstruction", systemInstructionObj)
        }

        val requestBody = jsonRequest.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            val response = client.newCall(request).execute()
            val bodyString = response.body?.string() ?: ""
            if (response.isSuccessful) {
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "Cevap formatı çözülemedi.")
                        }
                    }
                }
                "Yapay zekadan boş yanıt geldi."
            } else {
                Log.e("GeminiClient", "API call failed: Code ${response.code}, Body: $bodyString")
                if (response.code == 400 || response.code == 403) {
                    "Hata: Geçersiz Gemini API anahtarı veya yetkilendirme sorunu (Kod ${response.code}). Lütfen ayarlarınızdan geçerli bir anahtar girildiğinden emin olun."
                } else {
                    "Bağlantı Hatası: Gemini API isteği başarısız oldu (Kod ${response.code})."
                }
            }
        } catch (e: Exception) {
            Log.e("GeminiClient", "Exception during API call", e)
            "Ağ Hatası: Yapay zekaya bağlanılamadı. Lütfen internet bağlantınızı kontrol edin."
        }
    }
}
