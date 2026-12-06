package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CircleWithMembers
import com.example.data.model.CountryCityDirectory
import com.example.data.model.DEFAULT_VIBE_CATEGORIES
import com.example.ui.components.ActionCircleCard
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SunnyAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    selectedCity: String,
    selectedCategory: String,
    circles: List<CircleWithMembers>,
    isRefreshing: Boolean,
    onSelectCity: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenCityModal: () -> Unit,
    onRefresh: () -> Unit,
    onJoinOrOpenCircle: (String) -> Unit,
    onCreateCircleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quickCities = listOf("Batu", "Malang", "Jakarta", "Bandung", "Bali", "Singapore", "Tokyo", "London")

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize()
                    .testTag("discover_feed_list"),
                contentPadding = PaddingValues(bottom = 104.dp, top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Warm Banner ("Real People. Real Places.")
                item {
                    HeroBannerCard(
                        selectedCity = selectedCity,
                        activeCount = circles.size,
                        onRefresh = onRefresh,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // 2-Tap Interactive Filter Bar: Tap 1 (City) & Tap 2 (Vibe/Interest)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(quickCities) { city ->
                                val flag = CountryCityDirectory.globalCities195
                                    .firstOrNull { it.city == city }?.flag ?: "📍"
                                val active = selectedCity.equals(city, ignoreCase = true)
                                FilterPillChip(
                                    label = "$flag $city",
                                    isSelected = active,
                                    onClick = { onSelectCity(city) },
                                    testTag = "filter_city_$city"
                                )
                            }
                            item {
                                FilterPillChip(
                                    label = "🌍 195 Countries",
                                    isSelected = !quickCities.any { it.equals(selectedCity, ignoreCase = true) },
                                    onClick = onOpenCityModal,
                                    testTag = "filter_more_cities"
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(DEFAULT_VIBE_CATEGORIES) { vibe ->
                                val active = selectedCategory == vibe.id
                                FilterPillChip(
                                    label = "${vibe.emoji} ${vibe.label}",
                                    isSelected = active,
                                    selectedColor = SunnyAmber,
                                    selectedTextColor = Color(0xFF1A1A2E),
                                    onClick = { onSelectCategory(vibe.id) },
                                    testTag = "filter_vibe_${vibe.id}"
                                )
                            }
                        }
                    }
                }

                if (circles.isEmpty()) {
                    item {
                        EmptyDiscoverState(
                            selectedCity = selectedCity,
                            onCreateClick = onCreateCircleClick,
                            onShowAllCities = { onSelectCity("All Cities") },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                } else {
                    items(circles, key = { it.circle.id }) { item ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { it / 8 }
                        ) {
                            ActionCircleCard(
                                item = item,
                                onJoinOrOpenClick = { onJoinOrOpenCircle(item.circle.id) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    selectedCity: String,
    activeCount: Int,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_fellows_hero),
                contentDescription = "Verified Fellows meeting in real places",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x221A1A2E),
                                Color(0xCC1A1A2E)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = MintSoft.copy(alpha = 0.94f)
                    ) {
                        Text(
                            text = "✅ ${stringResource(R.string.verified_fellows)} • $activeCount Live",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh feed",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Small 4–8 person micro-circles in $selectedCity • Zero awkward crowds",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    isSelected: Boolean,
    selectedColor: Color = ElectricCoral,
    selectedTextColor: Color = Color.White,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9999.dp),
        color = if (isSelected) selectedColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) selectedColor else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .height(40.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) selectedTextColor else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EmptyDiscoverState(
    selectedCity: String,
    onCreateClick: () -> Unit,
    onShowAllCities: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_circles),
                contentDescription = "No active circles here yet",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Text(
                text = "Be the Spark in $selectedCity! ✨",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "No matching events right now. Tap Add Event to start one in 30 seconds or browse all cities.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onShowAllCities,
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralSoft,
                        contentColor = ElectricCoral
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("All Cities 🌍", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onCreateClick,
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCoral,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Add Event +", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
