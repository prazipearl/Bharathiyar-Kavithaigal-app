package com.bulkpe.bharathi.presentation.screens.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bulkpe.bharathi.data.model.Poem
import com.bulkpe.bharathi.presentation.navigation.NavRoutes
import com.bulkpe.bharathi.presentation.viewmodel.BrowseViewModel
import com.bulkpe.bharathi.ui.language.isTamil
import com.bulkpe.bharathi.ui.language.s
import com.bulkpe.bharathi.ui.theme.AgedParchment
import com.bulkpe.bharathi.ui.theme.AntiqueGold
import com.bulkpe.bharathi.ui.theme.DeepHeritageGreen
import com.bulkpe.bharathi.ui.theme.RusticMaroon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPoemsScreen(
    categoryId: String,
    onPoemClick: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: BrowseViewModel = viewModel()
) {
    val decodedCategoryId = remember(categoryId) { NavRoutes.decodeCategoryId(categoryId) }
    val poems = remember(decodedCategoryId) { viewModel.getPoemsForCategory(decodedCategoryId) }
    val category = remember(decodedCategoryId) {
        viewModel.uiState.value.categories.find { it.id == decodedCategoryId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = if (isTamil) (category?.tamilName ?: categoryId) else (category?.englishName ?: categoryId),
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
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = RusticMaroon
            )
        )

        if (poems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                Text(
                    text = s("இந்த வகையில் கவிதைகள் இல்லை", "No poems in this category"),
                    fontSize = 16.sp,
                    color = RusticMaroon.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(16.dp)
            ) {
                items(poems) { poem ->
                    PoemListItem(poem = poem, onClick = { onPoemClick(poem.id) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun PoemListItem(poem: Poem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isTamil) poem.tamilTitle else poem.englishTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = RusticMaroon
            )
            Text(
                text = if (isTamil) poem.englishTitle else poem.tamilTitle,
                fontSize = 13.sp,
                color = AntiqueGold,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = poem.tamilPoem.take(100) + if (poem.tamilPoem.length > 100) "..." else "",
                fontSize = 14.sp,
                color = DeepHeritageGreen.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 22.sp
            )
        }
    }
}
