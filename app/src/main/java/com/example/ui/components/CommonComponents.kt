package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CircleMemberEntity
import com.example.data.model.CircleWithMembers
import com.example.data.model.CityDirectoryEntry
import com.example.data.model.CountryCityDirectory
import com.example.data.model.PatunganStatus
import com.example.data.model.UserEntity
import com.example.data.model.VerificationTier
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintFresh
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.VerifiedBlueSoft
import java.util.Locale

enum class MainTab(val route: String, val label: String, val emoji: String) {
    DISCOVER("discover", "Discover", "🔥"),
    MY_CIRCLES("my_circles", "My Circles", "💬"),
    CREATE("create", "Add Event", "+"),
    PROFILE("profile", "Profile", "👤")
}

fun formatIdr(amount: Int): String {
    return String.format(Locale.US, "%,d", amount).replace(',', '.')
}

@Composable
fun ZmaroTopHeader(
    selectedCity: String,
    currentUser: UserEntity?,
    onCityClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cityEntry = remember(selectedCity) {
        CountryCityDirectory.globalCities195.firstOrNull {
            it.city.equals(selectedCity, ignoreCase = true)
        }
    }
    val flag = cityEntry?.flag ?: "🌍"

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand + City Selector Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricCoral, SunnyAmber)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("z", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }

                Surface(
                    onClick = onCityClick,
                    shape = RoundedCornerShape(9999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .testTag("city_selector_pill")
                        .height(40.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "📍", fontSize = 14.sp)
                        Text(
                            text = "$flag $selectedCity",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Choose city",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // User Guest/Verified Avatar + Trust Score Pill
            if (currentUser != null) {
                val isVerified = currentUser.verificationTier != VerificationTier.GUEST.name
                val isGold = currentUser.verificationTier == VerificationTier.FELLOW_GOLD.name
                Surface(
                    onClick = onProfileClick,
                    shape = RoundedCornerShape(9999.dp),
                    color = if (isGold) AmberSoft else if (isVerified) MintSoft else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isGold) SunnyAmber else if (isVerified) MintFresh else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .testTag("header_profile_pill")
                        .height(40.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(currentUser.avatarEmoji, fontSize = 16.sp)
                        Text(
                            text = "${currentUser.trustScore}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isGold) AmberDeep else if (isVerified) MintDeep else MaterialTheme.colorScheme.onSurface
                        )
                        if (isVerified) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified Fellow",
                                tint = if (isGold) SunnyAmber else VerifiedBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionCircleCard(
    item: CircleWithMembers,
    onJoinOrOpenClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val circle = item.circle
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0x141A1A2E),
                spotColor = Color(0x141A1A2E)
            )
            .testTag("circle_card_${circle.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isJoinedByCurrentUser) MintFresh.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Emoji badge + Title + Ephemeral status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CoralSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(circle.emoji, fontSize = 26.sp)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(9999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${circle.countryFlag} ${circle.cityName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (item.isJoinedByCurrentUser) {
                            Surface(
                                shape = RoundedCornerShape(9999.dp),
                                color = MintSoft
                            ) {
                                Text(
                                    text = "Joined ✅",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = circle.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Micro-location & Time
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📍", fontSize = 15.sp)
                    Text(
                        text = "${circle.microLocation} • ${circle.timeLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = circle.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Host Row + Trust Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(AmberSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(circle.hostEmoji, fontSize = 16.sp)
                    }
                    Text(
                        text = circle.hostName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (circle.hostVerified) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Host",
                            tint = VerifiedBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = MintSoft
                ) {
                    Text(
                        text = "${circle.hostTrustScore}% Show-up Rate",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Micro-Group Seat Indicator & Optional Patungan Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MemberAvatarStack(
                    members = item.members,
                    maxSpots = circle.maxSpots
                )

                if (circle.patunganPerPersonIdr > 0) {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = AmberSoft,
                        border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "💸 Rp ${formatIdr(circle.patunganPerPersonIdr)}/org",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "✨ Free Meetup",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (circle.patunganPerPersonIdr > 0 && circle.patunganLabel.isNotBlank()) {
                Text(
                    text = "Patungan: ${circle.patunganLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Big Joyful CTA Button
            val isJoined = item.isJoinedByCurrentUser
            val isFull = item.isFull && !isJoined
            val ctaColor by animateColorAsState(
                targetValue = when {
                    isJoined -> MintFresh
                    isFull -> MaterialTheme.colorScheme.surfaceVariant
                    else -> ElectricCoral
                },
                label = "cta_color"
            )

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onJoinOrOpenClick()
                },
                enabled = !isFull,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(9999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ctaColor,
                    contentColor = if (isFull) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("join_circle_btn_${circle.id}")
            ) {
                Text(
                    text = when {
                        isJoined -> "Open Circle Chat 💬"
                        isFull -> "Circle Full (${circle.maxSpots}/${circle.maxSpots}) • Watch Spot"
                        else -> "Join Circle & Chat 🚀"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun MemberAvatarStack(
    members: List<CircleMemberEntity>,
    maxSpots: Int,
    modifier: Modifier = Modifier
) {
    val shown = members.take(4)
    val spotsLeft = (maxSpots - members.size).coerceAtLeast(0)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.width((shown.size * 20 + 14).dp),
            contentAlignment = Alignment.CenterStart
        ) {
            shown.forEachIndexed { idx, member ->
                Box(
                    modifier = Modifier
                        .offset(x = (idx * 18).dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (member.isVerified) VerifiedBlueSoft else CoralSoft)
                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(member.avatarEmoji, fontSize = 15.sp)
                }
            }
        }

        Column {
            Text(
                text = "${members.size}/$maxSpots Spots Filled",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (spotsLeft == 0) "Micro-group full" else "$spotsLeft spot${if (spotsLeft == 1) "" else "s"} left",
                style = MaterialTheme.typography.bodySmall,
                color = if (spotsLeft <= 2) ElectricCoral else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ZmaroFloatingBottomBar(
    selectedTab: MainTab,
    joinedCount: Int,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(9999.dp)),
            shape = RoundedCornerShape(9999.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    if (tab == MainTab.CREATE) {
                        Surface(
                            onClick = { onTabSelected(tab) },
                            shape = RoundedCornerShape(9999.dp),
                            color = ElectricCoral,
                            modifier = Modifier
                                .testTag("nav_tab_create")
                                .height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Event",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Add Event",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        val icon = when (tab) {
                            MainTab.DISCOVER -> if (isSelected) Icons.Filled.Explore else Icons.Outlined.Explore
                            MainTab.MY_CIRCLES -> if (isSelected) Icons.Filled.Forum else Icons.Outlined.Forum
                            MainTab.PROFILE -> if (isSelected) Icons.Filled.Person else Icons.Outlined.Person
                            MainTab.CREATE -> Icons.Default.Add
                        }
                        val tint = if (isSelected) ElectricCoral else MaterialTheme.colorScheme.onSurfaceVariant
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(if (isSelected) CoralSoft else Color.Transparent)
                                .clickable { onTabSelected(tab) }
                                .testTag("nav_tab_${tab.route}")
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = tint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    if (tab == MainTab.MY_CIRCLES && joinedCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 6.dp, y = (-3).dp)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(MintFresh),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$joinedCount",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tint,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerModalSheet(
    selectedCity: String,
    onSelectCity: (String) -> Unit,
    onAutoDetectClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filteredCities = remember(query) {
        val all = CountryCityDirectory.globalCities195
        if (query.isBlank()) all
        else all.filter {
            it.city.contains(query, ignoreCase = true) ||
                it.country.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pick Your City 🌍",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${CountryCityDirectory.globalCities195.size} cities across 195 countries",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            OutlinedButton(
                onClick = {
                    onAutoDetectClick()
                    onDismiss()
                },
                shape = RoundedCornerShape(9999.dp),
                border = BorderStroke(1.dp, MintFresh),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("auto_detect_city_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = null,
                    tint = MintDeep,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Auto-Detect Nearest City",
                    style = MaterialTheme.typography.labelLarge,
                    color = MintDeep
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search city or country (e.g. Batu, Japan)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(9999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCoral,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input")
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CityRowItem(
                        flag = "🌏",
                        city = "All Cities",
                        country = "Browse every live circle worldwide",
                        isSelected = selectedCity == "All Cities",
                        onClick = {
                            onSelectCity("All Cities")
                            onDismiss()
                        }
                    )
                }
                items(filteredCities, key = { "${it.city}_${it.country}" }) { entry: CityDirectoryEntry ->
                    CityRowItem(
                        flag = entry.flag,
                        city = entry.city,
                        country = entry.country,
                        isSelected = selectedCity.equals(entry.city, ignoreCase = true),
                        onClick = {
                            onSelectCity(entry.city)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CityRowItem(
    flag: String,
    city: String,
    country: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) CoralSoft else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            1.dp,
            if (isSelected) ElectricCoral else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("city_option_$city")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(flag, fontSize = 22.sp)
                Column {
                    Text(
                        text = city,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = country,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = ElectricCoral
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatunganDrawerSheet(
    circleWithMembers: CircleWithMembers,
    currentUserId: String,
    onPayNow: (method: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val circle = circleWithMembers.circle
    val myMember = circleWithMembers.members.firstOrNull { it.userId == currentUserId }
    val alreadyPaid = myMember?.patunganStatus == PatunganStatus.PAID.name
    var selectedMethod by remember { mutableStateOf("QRIS") }
    val paymentMethods = listOf("QRIS" to "⚡ QRIS Instant", "GoPay" to "💚 GoPay", "Stripe" to "💳 Card / Stripe")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("💸 Transparent Split-Bill", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = circle.patunganLabel.ifBlank { "Shared activity expenses" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = RoundedCornerShape(9999.dp), color = AmberSoft) {
                    Text(
                        text = "Rp ${formatIdr(circle.patunganPerPersonIdr)}/person",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberDeep,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Member Payment Status Pills
            Text(
                text = "Fellows Split Status (${circleWithMembers.paidCount}/${circleWithMembers.members.size} Paid)",
                style = MaterialTheme.typography.titleSmall
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                circleWithMembers.members.forEach { member ->
                    val paid = member.patunganStatus == PatunganStatus.PAID.name
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(member.avatarEmoji, fontSize = 18.sp)
                                Text(member.displayName, style = MaterialTheme.typography.bodyMedium)
                            }
                            Surface(
                                shape = RoundedCornerShape(9999.dp),
                                color = if (paid) MintSoft else AmberSoft
                            ) {
                                Text(
                                    text = if (paid) "Paid ✅" else "Pending ⏳",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (paid) MintDeep else AmberDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (!alreadyPaid) {
                Text("Choose Payment Rail", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    paymentMethods.forEach { (id, label) ->
                        val active = selectedMethod == id
                        Surface(
                            onClick = { selectedMethod = id },
                            shape = RoundedCornerShape(9999.dp),
                            color = if (active) CoralSoft else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                1.dp,
                                if (active) ElectricCoral else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) ElectricCoral else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onPayNow(selectedMethod)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintFresh, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_patungan_pay_btn")
                ) {
                    Text(
                        text = "Pay Rp ${formatIdr(circle.patunganPerPersonIdr)} via $selectedMethod ✅",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MintSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✅ Your patungan is settled! Thank you for keeping meetups fair & transparent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MintDeep,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
