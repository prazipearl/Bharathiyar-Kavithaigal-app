package com.bulkpe.bharathi.presentation.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bulkpe.bharathi.presentation.viewmodel.SettingsViewModel
import com.bulkpe.bharathi.ui.language.s
import com.bulkpe.bharathi.ui.theme.AgedParchment
import com.bulkpe.bharathi.ui.theme.AntiqueGold
import com.bulkpe.bharathi.ui.theme.DeepHeritageGreen
import com.bulkpe.bharathi.ui.theme.RusticMaroon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()
    val ttsSpeed by viewModel.ttsSpeed.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val uiLanguage by viewModel.uiLanguage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = s("அமைப்புகள்", "Settings"),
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
            // --- Language Section ---
            SectionHeader(s("மொழி", "Language"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = s("பயனர் இடைமுகம் மொழி", "Interface Language"),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = RusticMaroon
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeOption(
                            label = "தமிழ்",
                            selected = uiLanguage == "tamil",
                            onClick = { viewModel.setUiLanguage("tamil") },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOption(
                            label = "English",
                            selected = uiLanguage == "english",
                            onClick = { viewModel.setUiLanguage("english") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = s(
                            "கவிதைகள் தமிழிலேயே இருக்கும். இடைமுக மொழி மட்டுமே மாறும்.",
                            "Poems stay in Tamil. Only the interface language changes."
                        ),
                        fontSize = 12.sp,
                        color = RusticMaroon.copy(alpha = 0.5f),
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Appearance Section ---
            SectionHeader(s("தோற்றம்", "Appearance"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = s("தீம்", "Theme"),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = RusticMaroon
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeOption(
                            label = "☀️ Light",
                            selected = themeMode == "light",
                            onClick = { viewModel.setThemeMode("light") },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOption(
                            label = "🌙 Dark",
                            selected = themeMode == "dark",
                            onClick = { viewModel.setThemeMode("dark") },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOption(
                            label = "⚙️ System",
                            selected = themeMode == "system",
                            onClick = { viewModel.setThemeMode("system") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Reading Section ---
            SectionHeader(s("வாசிப்பு", "Reading"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s("எழுத்து அளவு", "Font Size"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = RusticMaroon
                        )
                        Text(
                            text = "${fontSize.toInt()} sp",
                            fontSize = 13.sp,
                            color = AntiqueGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Slider(
                        value = fontSize,
                        onValueChange = { viewModel.setFontSize(it) },
                        valueRange = 14f..28f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = RusticMaroon,
                            activeTrackColor = RusticMaroon,
                            inactiveTrackColor = AntiqueGold.copy(alpha = 0.3f)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("சிறிய", fontSize = 11.sp, color = RusticMaroon.copy(alpha = 0.5f))
                        Text("பெரிய", fontSize = 11.sp, color = RusticMaroon.copy(alpha = 0.5f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider(color = AntiqueGold.copy(alpha = 0.2f))

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = s("முன்னோட்டம்:", "Preview:"),
                        fontSize = 12.sp,
                        color = AntiqueGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "சுப்பிரமணிய பாரதியார்",
                        fontSize = fontSize.sp,
                        color = DeepHeritageGreen,
                        lineHeight = (fontSize + 10).sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Voice Section ---
            SectionHeader(s("குரல்", "Voice"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s("குரல் வேகம்", "TTS Speed"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = RusticMaroon
                        )
                        Text(
                            text = "%.1fx".format(ttsSpeed),
                            fontSize = 13.sp,
                            color = AntiqueGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Slider(
                        value = ttsSpeed,
                        onValueChange = { viewModel.setTtsSpeed(it) },
                        valueRange = 0.5f..2.0f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = RusticMaroon,
                            activeTrackColor = RusticMaroon,
                            inactiveTrackColor = AntiqueGold.copy(alpha = 0.3f)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s("மெதுவாக", "Slow"), fontSize = 11.sp, color = RusticMaroon.copy(alpha = 0.5f))
                        Text(s("சாதாரண", "Normal"), fontSize = 11.sp, color = RusticMaroon.copy(alpha = 0.5f))
                        Text(s("வேகமாக", "Fast"), fontSize = 11.sp, color = RusticMaroon.copy(alpha = 0.5f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Notifications Section ---
            SectionHeader(s("அறிவிப்புகள்", "Notifications"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s("தினசரி கவிதை அறிவிப்பு", "Daily Poem Notification"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = RusticMaroon
                        )
                        Text(
                            text = s("காலை 7 மணிக்கு தினமும் கவிதை அறிவிப்பு", "Daily poem notification at 7 AM"),
                            fontSize = 12.sp,
                            color = RusticMaroon.copy(alpha = 0.6f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { viewModel.setNotificationsEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AgedParchment,
                            checkedTrackColor = RusticMaroon,
                            uncheckedThumbColor = AgedParchment,
                            uncheckedTrackColor = AntiqueGold.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- About Section ---
            SectionHeader(s("பற்றி", "About"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = s("பாரதியார் கவிதைகள்", "Bharathiyar Poems"),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = RusticMaroon
                    )
                    Text(
                        text = s("தினம் ஒரு கவிதை", "A Poem a Day"),
                        fontSize = 13.sp,
                        color = AntiqueGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Version 1.0",
                        fontSize = 12.sp,
                        color = RusticMaroon.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = AntiqueGold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (selected) {
                    Modifier.background(RusticMaroon.copy(alpha = 0.1f))
                        .border(1.5.dp, RusticMaroon, RoundedCornerShape(8.dp))
                } else {
                    Modifier.background(AgedParchment.copy(alpha = 0.5f))
                        .border(1.dp, AntiqueGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) RusticMaroon else RusticMaroon.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}
