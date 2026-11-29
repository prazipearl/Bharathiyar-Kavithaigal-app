package com.bulkpe.bharathi.presentation.screens.streak

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bulkpe.bharathi.presentation.viewmodel.ReadingStreakViewModel
import com.bulkpe.bharathi.ui.language.isTamil
import com.bulkpe.bharathi.ui.language.s
import com.bulkpe.bharathi.ui.theme.AgedParchment
import com.bulkpe.bharathi.ui.theme.AntiqueGold
import com.bulkpe.bharathi.ui.theme.BurntSaffron
import com.bulkpe.bharathi.ui.theme.DeepHeritageGreen
import com.bulkpe.bharathi.ui.theme.RusticMaroon
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingStreakScreen(
    onBack: () -> Unit,
    viewModel: ReadingStreakViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = s("படிப்பு சாதனை", "Reading Streak"),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgedParchment
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AgedParchment
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = RusticMaroon)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Streak stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StreakStatCard(
                    value = uiState.currentStreak.toString(),
                    label = s("தற்போதைய", "Current"),
                    emoji = "🔥",
                    modifier = Modifier.weight(1f)
                )
                StreakStatCard(
                    value = uiState.longestStreak.toString(),
                    label = s("சிறந்த", "Longest"),
                    emoji = "🏆",
                    modifier = Modifier.weight(1f)
                )
                StreakStatCard(
                    value = uiState.totalDays.toString(),
                    label = s("மொத்தம்", "Total"),
                    emoji = "📖",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Calendar
            Text(
                text = s("இந்த மாதம்", "This Month"),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = RusticMaroon,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            MonthCalendar(readingDates = uiState.readingDates)

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.currentStreak > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepHeritageGreen.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = if (uiState.currentStreak >= 7)
                            s(
                                "அருமை! ${uiState.currentStreak} நாட்கள் தொடர்ச்சியாகப் படிக்கிறீர்கள்! 🎉",
                                "Amazing! ${uiState.currentStreak} day reading streak! 🎉"
                            )
                        else
                            s(
                                "நன்றாகப் படிக்கிறீர்கள்! தொடருங்கள்! 💪",
                                "Great reading! Keep going! 💪"
                            ),
                        fontSize = 14.sp,
                        color = DeepHeritageGreen,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun StreakStatCard(value: String, label: String, emoji: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = RusticMaroon
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = AntiqueGold,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun MonthCalendar(readingDates: List<String>) {
    val today = LocalDate.now()
    val yearMonth = YearMonth.from(today)
    val firstDay = yearMonth.atDay(1)
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOfWeek = firstDay.dayOfWeek.value % 7 // Sunday = 0

    val readDateSet = remember(readingDates) { readingDates.toSet() }
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    val locale = if (isTamil) Locale("ta", "IN") else Locale.ENGLISH

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Month name
            Text(
                text = "${yearMonth.month.getDisplayName(TextStyle.FULL, locale)} ${yearMonth.year}",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = RusticMaroon,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                textAlign = TextAlign.Center
            )

            // Day headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                    Text(
                        text = day,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AntiqueGold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar grid
            val totalCells = firstDayOfWeek + daysInMonth
            val rows = (totalCells + 6) / 7

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0..6) {
                        val cellIndex = row * 7 + col
                        val dayNum = cellIndex - firstDayOfWeek + 1

                        if (dayNum in 1..daysInMonth) {
                            val date = yearMonth.atDay(dayNum)
                            val dateStr = date.format(formatter)
                            val isRead = dateStr in readDateSet
                            val isToday = date == today

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isRead -> AntiqueGold
                                            isToday -> RusticMaroon.copy(alpha = 0.1f)
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .then(
                                        if (isToday && !isRead)
                                            Modifier.border(1.dp, RusticMaroon, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isRead -> AgedParchment
                                        isToday -> RusticMaroon
                                        else -> DeepHeritageGreen
                                    }
                                )
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }
        }
    }
}
