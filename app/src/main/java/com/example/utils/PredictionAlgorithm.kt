package com.example.utils

import com.example.model.PeriodLog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class CycleStats(
    val activeDay: Int, // 1-based current cycle day (day + 1)
    val activePhase: String, // Regl, Foliküler, Yumurtlama, Luteal
    val daysToNextPeriod: Int,
    val pregnancyChance: String, // Düşük, Orta, Yüksek, En Yüksek
    val avgCycleLength: Int, // C_avg
    val avgPeriodLength: Int, // P_avg
    val stdDev: Double,
    val padding: Int,
    val reportText: String,
    val logDatesCount: Int,
    val activePhaseColorHex: String
)

object PredictionAlgorithm {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun calculateStats(logs: List<PeriodLog>, targetDate: LocalDate = LocalDate.now()): CycleStats {
        // Filter and sort pages that have active bleeding
        // If the user checked "Bugün Regl Kanaması Var" we save bleedingLevel != "Yok"
        val bleedingLogs = logs.filter { it.bleedingLevel != "Yok" && it.bleedingLevel.isNotEmpty() }
            .map { LocalDate.parse(it.date, formatter) }
            .sorted()

        // 1. Group period start dates into completed cycles.
        // Gaps between period dates of 3 days or less belong to the same period window.
        val periodWindows = mutableListOf<MutableList<LocalDate>>()
        for (date in bleedingLogs) {
            if (periodWindows.isEmpty()) {
                periodWindows.add(mutableListOf(date))
            } else {
                val lastWindow = periodWindows.last()
                val lastDate = lastWindow.last()
                val gap = ChronoUnit.DAYS.between(lastDate, date)
                if (gap <= 3) {
                    lastWindow.add(date)
                } else {
                    periodWindows.add(mutableListOf(date))
                }
            }
        }

        // Period windows sorted chronologically.
        // Each period window start represents a new cycle start date.
        // Let's extract cycle start dates
        val cycleStarts = periodWindows.map { it.first() }.sorted()

        // 2. Calculate the average of the LAST 6 completed cycles
        // A completed cycle is the gap between consecutive cycle start dates.
        val completedCycleLengths = mutableListOf<Long>()
        for (i in 0 until cycleStarts.size - 1) {
            val length = ChronoUnit.DAYS.between(cycleStarts[i], cycleStarts[i + 1])
            if (length > 0) {
                completedCycleLengths.add(length)
            }
        }

        // Take last 6 completed cycles
        val recentCycles = completedCycleLengths.takeLast(6)
        val cAvg = if (recentCycles.isNotEmpty()) recentCycles.average().roundToInt() else 28

        // Calculate average period length of last 6 period windows
        val recentPeriods = periodWindows.takeLast(6)
        val pAvg = if (recentPeriods.isNotEmpty()) {
            recentPeriods.map { window ->
                val span = ChronoUnit.DAYS.between(window.first(), window.last()) + 1
                span.toInt()
            }.average().roundToInt()
        } else {
            5
        }

        // 3. Compute the standard deviation (StdDev) of the last 6 cycle lengths.
        val stdDev = if (recentCycles.size >= 2) {
            val mean = recentCycles.average()
            val variance = recentCycles.map { (it - mean) * (it - mean) }.sum() / recentCycles.size
            sqrt(variance)
        } else {
            0.0
        }

        // 4. If StdDev > 3 days, expand the high-fertility window dynamically by padding it with +/- round(StdDev) days.
        val padding = if (stdDev > 3) stdDev.roundToInt() else 0

        // Find current active cycle start date
        // It is the start date of the latest period window.
        val activeCycleStart = cycleStarts.lastOrNull()

        // Determine current cycle day
        val day: Int
        val daysPassed: Long
        if (activeCycleStart != null) {
            daysPassed = ChronoUnit.DAYS.between(activeCycleStart, targetDate)
            if (daysPassed >= 0) {
                day = (daysPassed % cAvg).toInt()
            } else {
                // If before the first logged period, default to 0
                day = 0
            }
        } else {
            daysPassed = 0
            day = 0
        }

        // 5. Determine active cycle phases using 0-indexed day counter (day = days_passed % C_avg):
        // - Menstrual Phase: 0 <= day < P_avg
        // - Follicular Phase: P_avg <= day < C_avg - 15
        // - Ovulation Day: day == C_avg - 15
        // - Luteal Phase (PMS): C_avg - 14 <= day < C_avg
        val activePhase: String
        val activePhaseColorHex: String // Theme hex color
        if (day < pAvg) {
            activePhase = "Regl Dönemi"
            activePhaseColorHex = "#b76e79" // Rose Gold
        } else if (day < cAvg - 15) {
            activePhase = "Foliküler Faz"
            activePhaseColorHex = "#8f9e8b" // Eucalyptus Green
        } else if (day == cAvg - 15) {
            activePhase = "Yumurtlama Günü"
            activePhaseColorHex = "#85a1b8" // Slate Blue
        } else {
            activePhase = "Luteal Faz (PMS)"
            activePhaseColorHex = "#bda68a" // Sand Amber
        }

        // 6. High Fertility Window is defined as: [C_avg - 20 - padding, C_avg - 15 + padding].
        val fStart = cAvg - 20 - padding
        val fEnd = cAvg - 15 + padding
        val pregnancyChance = when {
            day == cAvg - 15 -> "En Yüksek"
            day in fStart..fEnd -> "Yüksek"
            day in (fStart - 2)..(fEnd + 2) -> "Orta"
            else -> "Düşük"
        }

        val daysToNextPeriod = if (activeCycleStart != null) {
            val nextExpectedStart = activeCycleStart.plusDays(((daysPassed / cAvg) + 1) * cAvg)
            ChronoUnit.DAYS.between(targetDate, nextExpectedStart).toInt()
        } else {
            14 // Default fallback
        }

        // Generate clean report comparable with historical averages
        val reportText = when {
            logs.isEmpty() -> {
                "Döngü analizinize başlamak için ilk regl kaydınızı girin. Bilgileriniz girildikten sonra kişiselleştirilmiş AI raporunuz burada görünecektir."
            }
            completedCycleLengths.isEmpty() -> {
                "İlk döngünüz kaydedildi. Döngü uzunluğunuzu ve sapmaları hassas bir şekilde analiz edebilmemiz için bir sonraki regl döneminizi kaydedin. Harika gidiyorsunuz!"
            }
            else -> {
                val diffText = if (completedCycleLengths.isNotEmpty()) {
                    val lastCycle = completedCycleLengths.last()
                    val difference = lastCycle - cAvg
                    if (difference > 0) {
                        "Geçen ay döngünüz ortalamadan $difference gün daha uzun sürdü (${lastCycle} gün)."
                    } else if (difference < 0) {
                        "Geçen ay döngünüz ortalamadan ${-difference} gün daha kısa sürdü (${lastCycle} gün)."
                    } else {
                        "Geçen ay döngünüz tam olarak ortalamanız olan $cAvg gün ile eşleşti."
                    }
                } else ""

                val phaseAdvice = when (activePhase) {
                    "Regl Dönemi" -> "Vücudunuzun dinlenme ve yenilenme dönemindesiniz. Yoğun fiziksel aktivitelerden kaçınıp bol sıvı tüketmek iyi gelecektir."
                    "Foliküler Faz" -> "Estrojen seviyeniz yükseliyor! Enerji seviyenizdeki artışı hissedebilirsiniz. Yeni hedefler ve yaratıcı projeler için mükemmel bir zamandır."
                    "Yumurtlama Günü" -> "Bugün doğurganlığınızın en yüksek olduğu yumurtlama günündesiniz. Kendinizi sosyal olarak daha aktif ve çekici hissedebilirsiniz."
                    else -> "Progesteron zirve yapıyor. Hafif şişkinlik ve hassasiyet normaldir. Bitki çayları ve hafif esneme hareketleri PMS semptomlarını hafifletebilir."
                }

                "Ortalama döngünüz $cAvg gün, ortalama regl süreniz ise $pAvg gün olarak hesaplandı. $diffText $phaseAdvice"
            }
        }

        return CycleStats(
            activeDay = day + 1,
            activePhase = activePhase,
            daysToNextPeriod = daysToNextPeriod,
            pregnancyChance = pregnancyChance,
            avgCycleLength = cAvg,
            avgPeriodLength = pAvg,
            stdDev = stdDev,
            padding = padding,
            reportText = reportText,
            logDatesCount = logs.size,
            activePhaseColorHex = activePhaseColorHex
        )
    }
}
