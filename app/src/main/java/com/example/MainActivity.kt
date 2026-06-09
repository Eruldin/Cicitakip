package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PeriodLog
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.CycleStats
import com.example.utils.PredictionAlgorithm
import com.example.viewmodel.PeriodViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.material3.NavigationBarDefaults

// Custom design color definitions directly matching the requirements
val SlateBlack = Color(0xFF0A0B0D)
val RoseGold = Color(0xFFB76E79)
val ChampagneGold = Color(0xFFC5A880)

// Tone-on-tone cycle colors
val LoggedPeriodColor = Color(0xFFB76E79)
val PredictedPeriodColor = Color(0xFF4A3135)
val FollicularGreen = Color(0xFF8F9E8B)
val OvulationBlue = Color(0xFF85A1B8)
val LutealAmber = Color(0xFFBDA68A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent() {
    val viewModel: PeriodViewModel = viewModel()
    val selectedTabState by viewModel.selectedTab.collectAsState()
    val partnerNameState by viewModel.partnerName.collectAsState()

    var showChatSheet by remember { mutableStateOf(false) }
    val chatSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize().background(SlateBlack),
        bottomBar = {
            NavigationBar(
                containerColor = Color.Black.copy(alpha = 0.4f),
                modifier = Modifier.border(width = 1.dp, color = Color.White.copy(alpha = 0.1f)),
                windowInsets = NavigationBarDefaults.windowInsets
            ) {
                val items = listOf(
                    NavigationItem("Ana Sayfa", Icons.Default.Home, 0, "home_tab"),
                    NavigationItem("Son Takip", Icons.Default.DateRange, 1, "track_tab"),
                    NavigationItem("Arşiv", Icons.Default.Archive, 2, "archive_tab"),
                    NavigationItem("Ayarlar", Icons.Default.Settings, 3, "settings_tab")
                )
                items.forEach { item ->
                    val isSelected = selectedTabState == item.index
                    val iconColor = if (isSelected) RoseGold else Color.White.copy(alpha = 0.4f)
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectedTab.value = item.index },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp).testTag("${item.tag}_icon"),
                                tint = iconColor
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                color = iconColor
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoseGold,
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            selectedTextColor = RoseGold,
                            unselectedTextColor = Color.White.copy(alpha = 0.4f),
                            indicatorColor = RoseGold.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateBlack)
                .padding(innerPadding)
        ) {
            // Radial background glow for luxury feel
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val canvasSize = size
                        // Subtle primary accent radial glow in top right
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(RoseGold.copy(alpha = 0.08f), Color.Transparent),
                                center = Offset(canvasSize.width * 0.8f, canvasSize.height * 0.2f),
                                radius = canvasSize.width * 0.7f
                            )
                        )
                        // Second subtle glow in bottom left
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ChampagneGold.copy(alpha = 0.04f), Color.Transparent),
                                center = Offset(canvasSize.width * 0.2f, canvasSize.height * 0.8f),
                                radius = canvasSize.width * 0.6f
                            )
                        )
                    }
            )

            Column(modifier = Modifier.fillMaxSize()) {
                // Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (partnerNameState.isNotEmpty()) "${partnerNameState}Care" else "CiciTakip",
                            fontFamily = FontFamily.Serif,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Light,
                            color = ChampagneGold,
                            modifier = Modifier.testTag("app_title")
                        )
                        Text(
                            text = "Premium Döngü Takipçisi",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.4f),
                            letterSpacing = 1.5.sp
                        )
                    }

                    // Floating/Top Chat Button
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(RoseGold.copy(alpha = 0.15f))
                            .border(width = 1.dp, color = RoseGold.copy(alpha = 0.3f), shape = CircleShape)
                            .clickable {
                                coroutineScope.launch { showChatSheet = true }
                            }
                            .testTag("open_chat_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "AI Sohbet",
                            tint = RoseGold,
                            modifier = Modifier.size(24.dp)
                        )
                        // Glowing dots
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = (-2).dp, y = 2.dp)
                                .background(ChampagneGold, CircleShape)
                        )
                    }
                }

                // Main body based on tab
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (selectedTabState) {
                        0 -> DashboardScreen(viewModel)
                        1 -> TrackerScreen(viewModel)
                        2 -> HistoryScreen(viewModel)
                        3 -> SettingsScreen(viewModel)
                    }
                }
            }

            // Chat bottom drawer sheet
            if (showChatSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showChatSheet = false },
                    sheetState = chatSheetState,
                    containerColor = SlateBlack,
                    scrimColor = Color.Black.copy(alpha = 0.7f),
                    dragHandle = {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .width(36.dp)
                                .height(4.dp)
                                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(2.dp))
                        )
                    }
                ) {
                    ChatAssistantScreen(viewModel = viewModel)
                }
            }
        }
    }
}

// Data class helper for bottom navigation item
data class NavigationItem(
    val label: String,
    val icon: ImageVector,
    val index: Int,
    val tag: String
)

// === TAB 1: DASHBOARD (ANA SAYFA) ===
@Composable
fun DashboardScreen(viewModel: PeriodViewModel) {
    val statsState by viewModel.stats.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        val currentStats = statsState
        if (currentStats != null) {
            // Elegant circular progress ring area
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .testTag("dashboard_progress_section"),
                contentAlignment = Alignment.Center
            ) {
                val dayPercentage = (currentStats.activeDay.toFloat() / currentStats.avgCycleLength.toFloat()).coerceAtMost(1f)
                val phaseColor = Color(android.graphics.Color.parseColor(currentStats.activePhaseColorHex))

                // Progress animation
                val animatedProgress by animateFloatAsState(
                    targetValue = dayPercentage,
                    animationSpec = tween(durationMillis = 1000)
                )

                // Background Ring Layers
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 8.dp.toPx()
                    // Outer fine decorative circle
                    drawCircle(
                        color = RoseGold.copy(alpha = 0.08f),
                        radius = size.width / 2,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Mid dashed spacer ring
                    drawCircle(
                        color = ChampagneGold.copy(alpha = 0.12f),
                        radius = size.width / 2 - 12.dp.toPx(),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    // Main tracking container track background
                    drawCircle(
                        color = Color.White.copy(alpha = 0.04f),
                        radius = size.width / 2 - 24.dp.toPx(),
                        style = Stroke(width = strokeWidth)
                    )
                    // Real active color arc indicator
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        topLeft = Offset(24.dp.toPx(), 24.dp.toPx()),
                        size = Size(size.width - 48.dp.toPx(), size.height - 48.dp.toPx()),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Ring interior content
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text(
                        text = "DÖNGÜ GÜNÜ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.5f),
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${currentStats.activeDay}.",
                        fontSize = 54.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentStats.activePhase,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = phaseColor
                    )
                    Text(
                        text = "%${(dayPercentage * 100).roundToInt()} Tamamlandı",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Stats Row: Grid of 3 sophisticated indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_stats_row"),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Stat 1: Tahmini başlangıç
                DashboardStatCard(
                    title = "TAHMİNİ BAŞLANGIÇ",
                    value = "${currentStats.daysToNextPeriod} Gün",
                    subtitle = "Sonra Başlar",
                    color = ChampagneGold,
                    modifier = Modifier.weight(1f)
                )

                // Stat 2: Hamilelik İhtimali
                val chanceColor = when (currentStats.pregnancyChance) {
                    "En Yüksek" -> RoseGold
                    "Yüksek" -> RoseGold.copy(alpha = 0.8f)
                    "Orta" -> LutealAmber
                    else -> FollicularGreen
                }
                DashboardStatCard(
                    title = "GEBELİK İHTİMALİ",
                    value = currentStats.pregnancyChance,
                    subtitle = "Semptom & Dönem",
                    color = chanceColor,
                    isAccent = true,
                    modifier = Modifier.weight(1.1f)
                )

                // Stat 3: Ortalama Uzunluklar
                DashboardStatCard(
                    title = "ORTALAMA DÖNGÜ",
                    value = "${currentStats.avgCycleLength} / ${currentStats.avgPeriodLength}",
                    subtitle = "Döngü / Regl",
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Son Döngü Raporu Card - Scrollable generated diagnostic health text
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .testTag("report_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(ChampagneGold, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "SON DÖNGÜ RAPORU",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = currentStats.reportText,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 22.sp,
                        style = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Start)
                    )
                }
            }
        } else {
            // Loading state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = RoseGold)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun DashboardStatCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    isAccent: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isAccent) RoseGold.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAccent) RoseGold.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.4f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.3f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// === TAB 2: GÜNLÜK TAKİP (DAILY LOGGER SCREEN WITH CUSTOM CALENDAR) ===
@Composable
fun TrackerScreen(viewModel: PeriodViewModel) {
    val selectedDateState by viewModel.selectedDate.collectAsState()
    val isBleedingTodayState by viewModel.isBleedingToday.collectAsState()
    val bleedingIntensityState by viewModel.bleedingIntensity.collectAsState()
    val partnerMoodState by viewModel.partnerMood.collectAsState()
    val notesState by viewModel.notes.collectAsState()
    val partnerAiAdviceState by viewModel.partnerAiAdvice.collectAsState()
    val isPartnerAiLoadingState by viewModel.isPartnerAiLoading.collectAsState()
    val logsListState by viewModel.logs.collectAsState()

    var currentCalendarMonth by remember { mutableStateOf(YearMonth.now()) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Premium Interactive Calendar View
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Calendar header with Month navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { currentCalendarMonth = currentCalendarMonth.minusMonths(1) },
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(imageVector = Icons.Default.NavigateBefore, contentDescription = "Önceki Ay", tint = ChampagneGold)
                    }

                    Text(
                        text = "${currentCalendarMonth.month.getDisplayName(TextStyle.FULL, Locale("tr")).uppercase()} ${currentCalendarMonth.year}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold,
                        letterSpacing = 1.sp
                    )

                    IconButton(
                        onClick = { currentCalendarMonth = currentCalendarMonth.plusMonths(1) },
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(imageVector = Icons.Default.NavigateNext, contentDescription = "Sonraki Ay", tint = ChampagneGold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Week days column titles Pzt, Sal...
                Row(modifier = Modifier.fillMaxWidth()) {
                    val daysOfWeek = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
                    daysOfWeek.forEach { dayName ->
                        Text(
                            text = dayName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.3f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Days Grid Calculation
                val firstDay = LocalDate.of(currentCalendarMonth.year, currentCalendarMonth.monthValue, 1)
                val dayOfWeekVal = firstDay.dayOfWeek.value // 1 (Mon) to 7 (Sun)
                val totalDays = firstDay.lengthOfMonth()
                val emptySlots = dayOfWeekVal - 1

                val totalSlots = emptySlots + totalDays
                val rows = (totalSlots / 7) + (if (totalSlots % 7 != 0) 1 else 0)

                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until 7) {
                            val slotIndex = r * 7 + c
                            if (slotIndex in emptySlots until totalSlots) {
                                val dayNum = slotIndex - emptySlots + 1
                                val checkDate = LocalDate.of(currentCalendarMonth.year, currentCalendarMonth.monthValue, dayNum)
                                val isSelected = checkDate == selectedDateState

                                // Run Prediction check for this day dot indicator
                                val checkStats = PredictionAlgorithm.calculateStats(logsListState, checkDate)
                                val loggedLog = logsListState.find { it.date == checkDate.toString() }
                                val isLoggedBleeding = loggedLog != null && loggedLog.bleedingLevel != "Yok"

                                // Correct cycle phase design colors based on calculated stats
                                val phaseColor = when {
                                    isLoggedBleeding -> LoggedPeriodColor
                                    checkStats.activePhase == "Regl Dönemi" -> PredictedPeriodColor
                                    checkStats.activePhase == "Foliküler Faz" -> FollicularGreen
                                    checkStats.activePhase == "Yumurtlama Günü" -> OvulationBlue
                                    else -> LutealAmber
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) RoseGold.copy(alpha = 0.2f) else Color.Transparent
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) RoseGold else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.selectDate(checkDate) }
                                        .testTag("day_$dayNum"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        // Tiny dot showing phase background
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .background(phaseColor, CircleShape)
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Selected Date Label
        Text(
            text = "${selectedDateState.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr")))} Kaydı",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = ChampagneGold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp)
        )

        // Form fields Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Checkbox Regl Kanaması Var
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isBleedingTodayState,
                        onCheckedChange = { viewModel.isBleedingToday.value = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = RoseGold,
                            uncheckedColor = Color.White.copy(alpha = 0.3f),
                            checkmarkColor = SlateBlack
                        ),
                        modifier = Modifier.testTag("bleeding_checkbox")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bugün Regl Kanaması Var 🩸",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }

                AnimatedVisibility(visible = isBleedingTodayState) {
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        Text(
                            text = "Kanama Yoğunluğu",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val options = listOf("Yok", "Lekelenme", "Hafif", "Orta", "Yoğun")
                            options.forEach { opt ->
                                val active = bleedingIntensityState == opt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (active) RoseGold else Color.White.copy(alpha = 0.05f)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (active) RoseGold else Color.White.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.bleedingIntensity.value = opt }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = opt,
                                        fontSize = 10.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        color = if (active) SlateBlack else Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Partner Ruh Hali Textfield
                Text(
                    text = "Partner Ruh Hali",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                OutlinedTextField(
                    value = partnerMoodState,
                    onValueChange = { viewModel.partnerMood.value = it },
                    placeholder = { Text("Partnerinizin durumunu yazın (örn: Neşeli, Hassas, Alıngan)", fontSize = 12.sp, color = Color.White.copy(alpha = 0.3f)) },
                    modifier = Modifier.fillMaxWidth().testTag("partner_mood_field"),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoseGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        cursorColor = RoseGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Notlar & Belirtiler Textfield
                Text(
                    text = "Notlar & Belirtiler",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                OutlinedTextField(
                    value = notesState,
                    onValueChange = { viewModel.notes.value = it },
                    placeholder = { Text("Kişisel notlarınızı veya fiziksel belirtilerinizi girin", fontSize = 12.sp, color = Color.White.copy(alpha = 0.3f)) },
                    modifier = Modifier.fillMaxWidth().testTag("notes_field"),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoseGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        cursorColor = RoseGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(20.dp))

                // "Günlük Kaydı Kaydet" Button
                Button(
                    onClick = { viewModel.saveDailyLog() },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_log_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoseGold,
                        contentColor = SlateBlack
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Günlük Kaydı Kaydet 🩸", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Partnerinize öneriler (AI Card)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = RoseGold.copy(alpha = 0.2f), shape = RoundedCornerShape(24.dp))
                .testTag("partner_advice_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = RoseGold.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "AI",
                        tint = RoseGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Partner Önerileri (AI)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoseGold,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isPartnerAiLoadingState) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearProgressIndicator(color = RoseGold, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Partnerinize özel akıllı öneriler oluşturuluyor...", fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f))
                    }
                } else {
                    Text(
                        text = partnerAiAdviceState.ifEmpty { "Seçilen güne ve partnerinizin belirtilerine göre ona nasıl davranmanız gerektiğine dair empatik öneriler almak için günlüğünüzü doldurun." },
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Serif,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 20.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// === TAB 3: KAYIT ARŞİVİ (HISTORY) ===
@Composable
fun HistoryScreen(viewModel: PeriodViewModel) {
    val logsListState by viewModel.logs.collectAsState()
    val statsState by viewModel.stats.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Summary Statistics Row Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("KAYIT SAYISI", fontSize = 9.sp, color = Color.White.copy(alpha = 0.4f), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${logsListState.size} Gün", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
                }

                Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.1f)))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ORTALAMA DÖNGÜ", fontSize = 9.sp, color = Color.White.copy(alpha = 0.4f), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${statsState?.avgCycleLength ?: 28} Gün", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
                }

                Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.1f)))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("REGL SÜRESİ", fontSize = 9.sp, color = Color.White.copy(alpha = 0.4f), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${statsState?.avgPeriodLength ?: 5} Gün", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Export data shareable text file Button
        Button(
            onClick = { viewModel.exportHistory() },
            colors = ButtonDefaults.buttonColors(
                containerColor = RoseGold.copy(alpha = 0.15f),
                contentColor = RoseGold
            ),
            modifier = Modifier.fillMaxWidth().height(42.dp).border(width = 1.dp, color = RoseGold.copy(alpha = 0.4f), shape = RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Verileri ve Sağlık Raporunu Dışa Aktar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reverse-chronological logs list
        if (logsListState.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = "Yok", tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Kayıt Arşivi Boş", fontSize = 14.sp, color = Color.White.copy(alpha = 0.4f), fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Günlük Takip sayfasından eklediğiniz kayıtlar burada listelenir.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.3f), textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Latest logs on top
                items(logsListState.sortedByDescending { it.date }) { log ->
                    LogArchiveItem(log, onDelete = { viewModel.deleteLog(log.date) })
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun LogArchiveItem(log: PeriodLog, onDelete: () -> Unit) {
    val showIntensity = log.bleedingLevel != "Yok" && log.bleedingLevel.isNotEmpty()
    val isBleeding = log.bleedingLevel != "Yok" && log.bleedingLevel.isNotEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.08f), shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = log.date,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    if (isBleeding) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(RoseGold.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("🩸 REGL", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = RoseGold)
                        }
                    }
                }

                if (showIntensity) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kanama Yoğunluğu: ${log.bleedingLevel}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                if (log.partnerMood.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Partner Durumu: ${log.partnerMood}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }

                if (log.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Notlar & Belirtiler: ${log.notes}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.4f),
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_log_${log.date}")
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Kayıt Sil", tint = Color.Red.copy(alpha = 0.6f))
            }
        }
    }
}

// === TAB 4: AYARLAR (SETTINGS SCREEN) ===
@Composable
fun SettingsScreen(viewModel: PeriodViewModel) {
    val partnerNameState by viewModel.partnerName.collectAsState()
    val userNameState by viewModel.userName.collectAsState()
    val customApiKeyState by viewModel.customApiKey.collectAsState()

    var tempPartnerName by remember { mutableStateOf(partnerNameState) }
    var tempUserName by remember { mutableStateOf(userNameState) }
    var tempApiKey by remember { mutableStateOf(customApiKeyState) }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Branding Logo and Settings Intro
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ChampagneGold.copy(alpha = 0.1f))
                .border(width = 1.dp, color = ChampagneGold.copy(alpha = 0.2f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Settings, contentDescription = "Branding Settings", tint = ChampagneGold, modifier = Modifier.size(32.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Kullanıcı & Partner Profili",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "CiciTakip uygulamasını partnerinize göre özelleştirin, bildirim ve yapay zeka parametrelerini yönetin.",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.4f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                // Partner Adı Input Field
                Text("Partnerin Adı", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 6.dp))
                OutlinedTextField(
                    value = tempPartnerName,
                    onValueChange = { tempPartnerName = it },
                    placeholder = { Text("Esin") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_partner_field"),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoseGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        cursorColor = RoseGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Kullanıcı Adı Input Field
                Text("Kullanıcı Adı", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 6.dp))
                OutlinedTextField(
                    value = tempUserName,
                    onValueChange = { tempUserName = it },
                    placeholder = { Text("Melih") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_username_field"),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoseGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        cursorColor = RoseGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Gemini API Key Input (Secure Password format)
                Text("Özel Gemini API Anahtarı", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 6.dp))
                OutlinedTextField(
                    value = tempApiKey,
                    onValueChange = { tempApiKey = it },
                    placeholder = { Text("AI asistanı için isteğe bağlı özel API anahtarı") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_apikey_field"),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoseGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        cursorColor = RoseGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )
                Text(
                    text = "Boş bırakılırsa, sistemin dahili güvenli anahtarı otomatik olarak kullanılacaktır.",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // "Tüm Ayarları Kaydet" Button
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.saveSettings(tempPartnerName, tempUserName, tempApiKey)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_settings_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoseGold,
                        contentColor = SlateBlack
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tüm Ayarları Kaydet", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// === SLIDE-UP DRAWER: AI SAĞLIK ARKADAŞI (AI CHAT PANEL) ===
@Composable
fun ChatAssistantScreen(viewModel: PeriodViewModel) {
    val chatMessagesState by viewModel.chatMessages.collectAsState()
    val isChatLoadingState by viewModel.isChatLoading.collectAsState()

    var msgText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    // Scroll to the latest chat message automatically
    remember(chatMessagesState.size) {
        coroutineScope.launch {
            if (chatMessagesState.isNotEmpty()) {
                listState.animateScrollToItem(chatMessagesState.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .background(SlateBlack)
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        // Chat screen header block
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(RoseGold, CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "AI Sağlık Arkadaşı",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneGold
                )
                Text(
                    text = "CiciTakip akıllı yapay zeka paneli",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.4f)
                )
            }
        }

        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(bottom = 12.dp))

        // Bubble chatbot display
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatMessagesState) { msg ->
                val isUser = msg.sender == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                )
                            )
                            .background(
                                if (isUser) RoseGold.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isUser) RoseGold.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = if (isUser) "Siz" else "CiciTakip AI",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUser) RoseGold else ChampagneGold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = msg.text,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            if (isChatLoadingState) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(color = RoseGold, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("CiciTakip düşüncelerini topluyor...", fontSize = 12.sp, color = Color.White.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Warning disclaimer text at chat input bottom
        Text(
            text = "AI yanıtları genel bilgilendirme niteliğindedir. Tıbbi teşhis/tedavi yerine geçmez.",
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.3f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        // Text input bar with Send Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = msgText,
                onValueChange = { msgText = it },
                placeholder = { Text("Sorunuzu yazın...", fontSize = 13.sp, color = Color.White.copy(alpha = 0.3f)) },
                modifier = Modifier.weight(1f).testTag("chat_input_field"),
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoseGold,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    cursorColor = RoseGold
                ),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (msgText.trim().isNotEmpty() && !isChatLoadingState) {
                        viewModel.sendChatMessage(msgText)
                        msgText = ""
                        focusManager.clearFocus()
                    }
                })
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Round custom luxury send button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (msgText.isNotEmpty() && !isChatLoadingState) RoseGold else Color.White.copy(alpha = 0.05f))
                    .clickable(enabled = msgText.isNotEmpty() && !isChatLoadingState) {
                        viewModel.sendChatMessage(msgText)
                        msgText = ""
                        focusManager.clearFocus()
                    }
                    .testTag("send_chat_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Gönder",
                    tint = if (msgText.isNotEmpty() && !isChatLoadingState) SlateBlack else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// Simple Divider Composable replacement for compatibility
@Composable
fun Divider(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

// Border helper for compatibility
fun BorderStroke(width: androidx.compose.ui.unit.Dp, color: Color) = androidx.compose.foundation.BorderStroke(width, color)
