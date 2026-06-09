package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.PeriodLog
import com.example.utils.CycleStats
import com.example.utils.GeminiClient
import com.example.utils.PreferencesManager
import com.example.utils.PredictionAlgorithm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class ChatMessage(
    val sender: String, // "user" or "ai"
    val text: String
)

class PeriodViewModel(application: Application) : AndroidViewModel(application) {
    private val ctx: Context = application.applicationContext
    private val prefs = PreferencesManager(ctx)
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // UI state
    val selectedTab = MutableStateFlow(0)
    val logs = MutableStateFlow<List<PeriodLog>>(emptyList())
    val stats = MutableStateFlow<CycleStats?>(null)

    // User configurations
    val partnerName = MutableStateFlow("Esin")
    val userName = MutableStateFlow("Melih")
    val customApiKey = MutableStateFlow("")

    // Selector form on Calendar tab
    val selectedDate = MutableStateFlow<LocalDate>(LocalDate.now())
    val isBleedingToday = MutableStateFlow(false)
    val bleedingIntensity = MutableStateFlow("Yok") // Yok, Lekelenme, Hafif, Orta, Yoğun
    val partnerMood = MutableStateFlow("")
    val notes = MutableStateFlow("")

    // AI advice specifically for partners (Tab 2)
    val partnerAiAdvice = MutableStateFlow("")
    val isPartnerAiLoading = MutableStateFlow(false)

    // Chat bot states
    val chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("ai", "Merhaba! Ben CiciTakip AI Sağlık Arkadaşınızım. Döngünüz, semptomlarınız veya partnerinizin ruh hali hakkında her şeyi sorabilirsiniz. Size nasıl yardımcı olabilirim?")
    ))
    val isChatLoading = MutableStateFlow(false)

    init {
        loadData()
    }

    fun loadData() {
        logs.value = prefs.getLogs()
        partnerName.value = prefs.partnerName
        userName.value = prefs.userName
        customApiKey.value = prefs.customApiKey

        recalculate()
        loadSelectedDateForm()
    }

    fun recalculate() {
        stats.value = PredictionAlgorithm.calculateStats(logs.value, LocalDate.now())
    }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
        loadSelectedDateForm()
    }

    private fun loadSelectedDateForm() {
        val dateStr = selectedDate.value.format(formatter)
        val existingLog = logs.value.find { it.date == dateStr }
        if (existingLog != null) {
            isBleedingToday.value = existingLog.bleedingLevel != "Yok"
            bleedingIntensity.value = existingLog.bleedingLevel
            partnerMood.value = existingLog.partnerMood
            notes.value = existingLog.notes
        } else {
            isBleedingToday.value = false
            bleedingIntensity.value = "Yok"
            partnerMood.value = ""
            notes.value = ""
        }
        // Load companion tips
        generatePartnerCompanionTips()
    }

    fun saveDailyLog() {
        val dateStr = selectedDate.value.format(formatter)
        val bLevel = if (isBleedingToday.value && bleedingIntensity.value == "Yok") "Orta" else if (!isBleedingToday.value) "Yok" else bleedingIntensity.value

        val newLog = PeriodLog(
            date = dateStr,
            bleedingLevel = bLevel,
            partnerMood = partnerMood.value,
            notes = notes.value
        )
        prefs.addLog(newLog)
        logs.value = prefs.getLogs()
        recalculate()
        Toast.makeText(ctx, "Günlük kayıt başarıyla eklendi.", Toast.LENGTH_SHORT).show()
        generatePartnerCompanionTips()
    }

    fun deleteLog(dateStr: String) {
        prefs.deleteLog(dateStr)
        logs.value = prefs.getLogs()
        recalculate()
        if (selectedDate.value.format(formatter) == dateStr) {
            loadSelectedDateForm()
        }
        Toast.makeText(ctx, "Kayıt silindi.", Toast.LENGTH_SHORT).show()
    }

    fun saveSettings(partner: String, user: String, apiKey: String) {
        prefs.partnerName = partner
        prefs.userName = user
        prefs.customApiKey = apiKey

        partnerName.value = partner
        userName.value = user
        customApiKey.value = apiKey

        Toast.makeText(ctx, "Ayarlar başarıyla kaydedildi.", Toast.LENGTH_SHORT).show()
        recalculate()
        generatePartnerCompanionTips()
    }

    fun exportHistory() {
        val logList = logs.value
        if (logList.isEmpty()) {
            Toast.makeText(ctx, "Dışa aktarılacak kayıt bulunmuyor.", Toast.LENGTH_SHORT).show()
            return
        }

        val currentStats = stats.value
        val sb = StringBuilder()
        sb.append("=== CiciTakip Döngü Sağlık Raporu ===\n")
        sb.append("Oluşturulma Tarihi: ${LocalDate.now()}\n")
        sb.append("Kullanıcı Adı: ${userName.value}\n")
        sb.append("Partner Adı: ${partnerName.value}\n")
        if (currentStats != null) {
            sb.append("Ortalama Döngü Süresi: ${currentStats.avgCycleLength} gün\n")
            sb.append("Ortalama Regl Süresi: ${currentStats.avgPeriodLength} gün\n")
            sb.append("Bugünkü Döngü Günü: ${currentStats.activeDay}. gün (${currentStats.activePhase})\n")
        }
        sb.append("\n=== Tarihçe Kayıtları ===\n")
        logList.sortedByDescending { it.date }.forEach { log ->
            sb.append("- Tarih: ${log.date}\n")
            sb.append("  Kanama Yoğunluğu: ${log.bleedingLevel}\n")
            if (log.partnerMood.isNotEmpty()) {
                sb.append("  Partner Ruh Hali: ${log.partnerMood}\n")
            }
            if (log.notes.isNotEmpty()) {
                sb.append("  Notlar & Belirtiler: ${log.notes}\n")
            }
            sb.append("\n")
        }

        try {
            val file = File(ctx.cacheDir, "CiciTakip_Rapor.txt")
            val writer = FileWriter(file)
            writer.write(sb.toString())
            writer.close()

            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CiciTakip Döngü Verileri")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(Intent.createChooser(intent, "Rapou Paylaş").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(ctx, "Dosya oluşturulamadı: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // AI companion actions
    private fun generatePartnerCompanionTips() {
        val currentStats = stats.value ?: return
        val currentSelectedDate = selectedDate.value
        // Let's find if the selected date has any logs
        val dateStr = currentSelectedDate.format(formatter)
        val selectedLog = logs.value.find { it.date == dateStr }

        // Calculate phase for selected date
        val daysPassed = currentStats.activeDay // Let's simplify
        val localStats = PredictionAlgorithm.calculateStats(logs.value, currentSelectedDate)

        val partnerPrompt = """
            Kullanıcı Adı: ${userName.value}
            Partnerim Adı: ${partnerName.value}
            Seçilen Tarih: ${currentSelectedDate} (Bugünkü döngü günü: ${localStats.activeDay}. gün)
            Aktif Döngü Evresi: ${localStats.activePhase}
            Kanama Yoğunluğu: ${selectedLog?.bleedingLevel ?: "Bilinmiyor/Yok"}
            Partner Ruh Hali: ${selectedLog?.partnerMood ?: "Sakin/Stabil"}
            Kişisel Notlar ve Belirtiler: ${selectedLog?.notes ?: "Belirti girilmemiş."}

            Lütfen ${partnerName.value} isimli partnerime bu evrede ve bu belirtiler karşısında nasıl davranmam gerektiği konusunda bana empatik, yapıcı ve sevgi dolu 2-3 pratik partner tavsiyesi ver. Cevap kısa, net ve Türkçe olsun.
        """.trimIndent()

        viewModelScope.launch {
            isPartnerAiLoading.value = true
            val systemInstruction = "Sen sevgi dolu, anlayışlı ve profesyonel bir ilişki ve empati rehberisin. Partnerinin döngüsüne göre erkeğe akıllıca ve duyarlı tavsiyeler verirsin."
            try {
                val response = GeminiClient.getGeminiResponse(partnerPrompt, customApiKey.value, systemInstruction)
                partnerAiAdvice.value = response
            } catch (e: Exception) {
                partnerAiAdvice.value = "Öneriler yüklenemedi. İnternet bağlantınızı kontrol edin."
            } finally {
                isPartnerAiLoading.value = false
            }
        }
    }

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        val currentMsgs = chatMessages.value.toMutableList()
        currentMsgs.add(ChatMessage("user", text))
        chatMessages.value = currentMsgs

        viewModelScope.launch {
            isChatLoading.value = true
            val currentStats = stats.value
            val contextPrompt = """
                Kullanıcı: ${userName.value}
                Partneri: ${partnerName.value}
                Bugünkü Döngü Bilgisi: ${currentStats?.activeDay ?: 1}. gün, Evresi: ${currentStats?.activePhase ?: "Foliküler"}, Hamilelik İhtimali: ${currentStats?.pregnancyChance ?: "Düşük"}
                Ortalama Döngü: ${currentStats?.avgCycleLength ?: 28} gün, Ortalama Regl: ${currentStats?.avgPeriodLength ?: 5} gün

                Kullanıcının Sorusu: $text
            """.trimIndent()

            val systemInstruction = """
                Sen premium kadın sağlığı ve regl takip uygulaması olan 'CiciTakip' uygulamasının 'AI Sağlık Arkadaşı'sın.
                Sana sorulan sorulara son derece empatik, kibar, destekleyici ve bilimsel olarak doğru cevaplar vermelisin.
                Söylediğin her kelime sıcak ve dostça olmalı.
                
                ÖNEMLİ KISITLAMALAR:
                1. Kesinlikle kendine ait fiziksel bir bedenin olduğunu veya senin de regl döngün olduğunu iddia etme. Yapay zeka sağlık arkadaşı olduğunu unutma.
                2. Her cevabının sonuna kelimesi kelimesine şu sorumluluk reddi metnini yeni bir paragraf olarak eklemelisin:
                   "Not: Bu bilgiler genel bilgilendirme amaçlıdır. Ciddi ve uzun süren belirtiler için mutlaka bir hekime danışın."
            """.trimIndent()

            try {
                val rawResponse = GeminiClient.getGeminiResponse(contextPrompt, customApiKey.value, systemInstruction)
                // Ensure disclaimer is appended if Gemini forgot it
                val disclaimer = "Not: Bu bilgiler genel bilgilendirme amaçlıdır. Ciddi ve uzun süren belirtiler için mutlaka bir hekime danışın."
                val finalResponse = if (rawResponse.contains("Not: Bu bilgiler genel")) {
                    rawResponse
                } else {
                    "$rawResponse\n\n$disclaimer"
                }

                val updatedMsgs = chatMessages.value.toMutableList()
                updatedMsgs.add(ChatMessage("ai", finalResponse))
                chatMessages.value = updatedMsgs
            } catch (e: Exception) {
                val updatedMsgs = chatMessages.value.toMutableList()
                updatedMsgs.add(ChatMessage("ai", "Sohbet sunucusuna bağlanırken bir sorun oluştu. Lütfen bağlantınızı kontrol edip tekrar deneyin.\n\nNot: Bu bilgiler genel bilgilendirme amaçlıdır. Ciddi ve uzun süren belirtiler için mutlaka bir hekime danışın."))
                chatMessages.value = updatedMsgs
            } finally {
                isChatLoading.value = false
            }
        }
    }
}
