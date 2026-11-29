package com.bulkpe.bharathi.presentation.screens.poemdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bulkpe.bharathi.presentation.viewmodel.PoemDetailViewModel
import com.bulkpe.bharathi.services.sharing.ImageShareManager
import com.bulkpe.bharathi.services.sharing.ShareManager
import com.bulkpe.bharathi.services.tts.TtsState
import com.bulkpe.bharathi.ui.language.isTamil
import com.bulkpe.bharathi.ui.language.s
import com.bulkpe.bharathi.ui.theme.AgedParchment
import com.bulkpe.bharathi.ui.theme.AntiqueGold
import com.bulkpe.bharathi.ui.theme.BurntSaffron
import com.bulkpe.bharathi.ui.theme.DeepHeritageGreen
import com.bulkpe.bharathi.ui.theme.RusticMaroon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoemDetailScreen(
    poemId: Int,
    onBack: () -> Unit,
    viewModel: PoemDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val ttsStatus by viewModel.ttsStatus.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(poemId) {
        viewModel.loadPoem(poemId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top bar
        TopAppBar(
            title = {
                Text(
                    text = if (isTamil) (uiState.poem?.tamilTitle ?: "கவிதை")
                    else (uiState.poem?.englishTitle ?: "Poem"),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AgedParchment,
                    maxLines = 1
                )
            },
            navigationIcon = {
                IconButton(onClick = {
                    viewModel.stopTts()
                    onBack()
                }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AgedParchment
                    )
                }
            },
            actions = {
                IconButton(onClick = { viewModel.toggleFavorite() }) {
                    Icon(
                        imageVector = if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (uiState.isFavorite) AntiqueGold else AgedParchment
                    )
                }
                IconButton(onClick = {
                    uiState.poem?.let { poem ->
                        ShareManager.sharePoem(context, poem.tamilTitle, poem.tamilPoem)
                    }
                }) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "Share",
                        tint = AgedParchment
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = RusticMaroon
            )
        )

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RusticMaroon)
            }
            return
        }

        val poem = uiState.poem ?: return

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Category badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isTamil) "${poem.category} • ${poem.categoryEnglish}"
                        else "${poem.categoryEnglish} • ${poem.category}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = if (isTamil) poem.tamilTitle else poem.englishTitle,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                lineHeight = 36.sp
            )
            Text(
                text = if (isTamil) poem.englishTitle else poem.tamilTitle,
                fontSize = 16.sp,
                color = AntiqueGold,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Poem card with aged paper look
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Gold decorative line
                    HorizontalDivider(
                        color = AntiqueGold,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 40.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = poem.tamilPoem,
                        fontSize = fontSize.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = (fontSize + 12).sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(
                        color = AntiqueGold,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 40.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = s("— மகாகவி சுப்பிரமணிய பாரதியார்", "— Mahakavi Subramania Bharathiyar"),
                        fontSize = 13.sp,
                        color = AntiqueGold,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Audio controls
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s("கேளுங்கள்", "Listen"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // TTS status
                    if (ttsStatus.state != TtsState.IDLE) {
                        Text(
                            text = when (ttsStatus.state) {
                                TtsState.PLAYING -> "▶ Playing: ${ttsStatus.currentSegment}"
                                TtsState.PAUSED -> "⏸ Paused: ${ttsStatus.currentSegment}"
                                TtsState.ERROR -> "⚠ ${ttsStatus.errorMessage ?: "Error"}"
                                else -> ""
                            },
                            fontSize = 12.sp,
                            color = when (ttsStatus.state) {
                                TtsState.ERROR -> BurntSaffron
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Playback buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.speakPoem() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s("கவிதை", "Poem"), fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.speakTamilExplanation() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s("தமிழ்", "Tamil"), fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.speakEnglishExplanation() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s("ஆங்கிலம்", "English"), fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FilledTonalButton(
                        onClick = { viewModel.speakAll() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s("எல்லாம் கேளுங்கள்", "Read Everything"), fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Control buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Pause/Resume
                        if (ttsStatus.state == TtsState.PLAYING) {
                            FilledIconButton(
                                onClick = { viewModel.pauseTts() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = AntiqueGold
                                )
                            ) {
                                Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
                            }
                        } else if (ttsStatus.state == TtsState.PAUSED) {
                            FilledIconButton(
                                onClick = { viewModel.resumeTts() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = DeepHeritageGreen
                                )
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Resume", tint = Color.White)
                            }
                        }

                        if (ttsStatus.state == TtsState.PLAYING || ttsStatus.state == TtsState.PAUSED) {
                            Spacer(modifier = Modifier.width(12.dp))
                            FilledIconButton(
                                onClick = { viewModel.stopTts() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = RusticMaroon
                                )
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = Color.White)
                            }
                        }
                    }

                    // Voice availability info
                    if (!ttsStatus.tamilAvailable || !ttsStatus.englishAvailable) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = buildString {
                                if (!ttsStatus.tamilAvailable) append("Tamil voice not installed. ")
                                if (!ttsStatus.englishAvailable) append("English voice not installed. ")
                                append("Go to Settings → System → Language → Text-to-Speech to install.")
                            },
                            fontSize = 11.sp,
                            color = BurntSaffron,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tamil explanation
            Text(
                text = s("விளக்கம்", "Tamil Explanation"),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = poem.tamilExplanation,
                fontSize = (fontSize - 2).sp,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = (fontSize + 8).sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // English explanation
            Text(
                text = s("ஆங்கில விளக்கம்", "English Explanation"),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = poem.englishExplanation,
                fontSize = (fontSize - 2).sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                lineHeight = (fontSize + 8).sp,
                fontStyle = FontStyle.Italic
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Share as Image button
            FilledTonalButton(
                onClick = {
                    ImageShareManager.shareAsImage(
                        context, poem.tamilTitle, poem.tamilPoem, poem.category
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(s("படமாகப் பகிரவும்", "Share as Image"), fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Source info
            HorizontalDivider(color = AntiqueGold.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s("நூல்: ${poem.sourceTitle}", "Source: ${poem.sourceTitle}"),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
