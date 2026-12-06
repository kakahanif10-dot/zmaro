package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DEFAULT_VIBE_CATEGORIES
import com.example.data.model.UserEntity
import com.example.data.model.VerificationTier
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.MintFresh
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SunnyAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCircleSheet(
    currentUser: UserEntity?,
    initialCity: String,
    onDismiss: () -> Unit,
    onPublish: (
        emoji: String,
        title: String,
        description: String,
        cityName: String,
        microLocation: String,
        timeLabel: String,
        startsInMinutes: Long,
        categoryId: String,
        maxSpots: Int,
        patunganPerPersonIdr: Int,
        patunganLabel: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val emojis = listOf("🏸", "☕", "🏃", "💻", "📚", "🪴", "🎲", "🍜", "📸", "🎨")
    val timePresets = listOf(
        Triple("In 20 mins", "In 20 mins (Live)", 20L),
        Triple("Today, 18:30", "Today, 18:30 WIB", 120L),
        Triple("Tomorrow, 07:00", "Tomorrow, 07:00 WIB", 840L),
        Triple("Weekend, 16:00", "Saturday, 16:00 WIB", 2880L)
    )
    val cityOptions = listOf("Batu", "Malang", "Jakarta", "Bandung", "Bali", "Singapore", "Tokyo", "London")

    val userTier = VerificationTier.entries.firstOrNull {
        it.name == currentUser?.verificationTier
    } ?: VerificationTier.GUEST

    val spotChoices = remember(userTier) {
        when (userTier) {
            VerificationTier.GUEST -> listOf(4, 5, 6)
            VerificationTier.PHONE_VERIFIED -> listOf(4, 5, 6, 7, 8)
            VerificationTier.FELLOW_GOLD -> listOf(4, 6, 8, 10, 12)
        }
    }

    var selectedEmoji by remember { mutableStateOf("☕") }
    var title by remember { mutableStateOf("") }
    var microLocation by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCity by remember {
        mutableStateOf(if (initialCity == "All Cities") "Batu" else initialCity)
    }
    var selectedCategory by remember { mutableStateOf("COFFEE") }
    var selectedTimePreset by remember { mutableStateOf(timePresets[0]) }
    var maxSpots by remember { mutableIntStateOf(6) }
    var enablePatungan by remember { mutableStateOf(false) }
    var patunganAmountText by remember { mutableStateOf("25000") }
    var patunganLabel by remember { mutableStateOf("Shared table / court split") }

    val canPublish = title.isNotBlank() && microLocation.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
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
                    Text("Add Event ✨", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Instant publish • Capped for real friendship",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Pick Emoji
            Text("1. Pick Activity Emoji", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(emojis) { emoji ->
                    val active = emoji == selectedEmoji
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (active) CoralSoft else MaterialTheme.colorScheme.background)
                            .clickable { selectedEmoji = emoji },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
            }

            // Title & Micro-Location
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Activity Title (e.g. Sunset Kopi & Sketch)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_title_input")
            )

            OutlinedTextField(
                value = microLocation,
                onValueChange = { microLocation = it },
                label = { Text("Exact Spot (e.g. GOR Ganesha, Batu)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_location_input")
            )

            // City & Category
            Text("2. City & Vibe", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cityOptions) { city ->
                    val active = selectedCity == city
                    Surface(
                        onClick = { selectedCity = city },
                        shape = RoundedCornerShape(9999.dp),
                        color = if (active) ElectricCoral else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (active) ElectricCoral else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "📍 $city",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DEFAULT_VIBE_CATEGORIES.filter { it.id != "ALL" }) { cat ->
                    val active = selectedCategory == cat.id
                    Surface(
                        onClick = { selectedCategory = cat.id },
                        shape = RoundedCornerShape(9999.dp),
                        color = if (active) SunnyAmber else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (active) SunnyAmber else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "${cat.emoji} ${cat.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Time Preset
            Text("3. When Are We Meeting?", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(timePresets) { preset ->
                    val active = preset == selectedTimePreset
                    Surface(
                        onClick = { selectedTimePreset = preset },
                        shape = RoundedCornerShape(9999.dp),
                        color = if (active) CoralSoft else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (active) ElectricCoral else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = preset.first,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) ElectricCoral else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Group Size Cap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("4. Micro-Group Size", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Max ${userTier.maxHostSpots} (${userTier.badgeEmoji} ${userTier.label})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                spotChoices.forEach { count ->
                    val active = maxSpots == count
                    Surface(
                        onClick = { maxSpots = count },
                        shape = RoundedCornerShape(9999.dp),
                        color = if (active) MintSoft else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (active) MintFresh else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Optional Patungan Split-Bill
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("💸 Add Split-Bill / Patungan", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Transparent cost share (court, table, snacks)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = enablePatungan,
                            onCheckedChange = { enablePatungan = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = MintFresh)
                        )
                    }

                    if (enablePatungan) {
                        OutlinedTextField(
                            value = patunganAmountText,
                            onValueChange = { patunganAmountText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Per person (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = patunganLabel,
                            onValueChange = { patunganLabel = it },
                            label = { Text("What is it for?") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Quick vibe note (optional)") },
                maxLines = 2,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    val amount = if (enablePatungan) patunganAmountText.toIntOrNull() ?: 0 else 0
                    onPublish(
                        selectedEmoji,
                        title.trim(),
                        description.trim(),
                        selectedCity,
                        microLocation.trim(),
                        selectedTimePreset.second,
                        selectedTimePreset.third,
                        selectedCategory,
                        maxSpots,
                        amount,
                        if (enablePatungan) patunganLabel.trim() else ""
                    )
                },
                enabled = canPublish,
                shape = RoundedCornerShape(9999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCoral,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_circle_btn")
            ) {
                Text("Publish Live & Open Chat 🚀", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
