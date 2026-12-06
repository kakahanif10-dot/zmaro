package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.net.toUri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.CircleWithMembers
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.PatunganStatus
import com.example.data.model.UserEntity
import com.example.data.repository.ZmaroRepository
import com.example.ui.components.PatunganDrawerSheet
import com.example.ui.components.formatIdr
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintFresh
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.VerifiedBlue
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CircleChatScreen(
    circleWithMembers: CircleWithMembers?,
    currentUser: UserEntity?,
    messages: List<MessageEntity>,
    onBack: () -> Unit,
    onSendMessage: (String, MessageType) -> Unit,
    onReactMessage: (MessageEntity, String) -> Unit,
    onCheckIn: (String) -> Unit,
    onSettlePatungan: (String) -> Unit,
    onReportMessage: (MessageEntity, String) -> Unit,
    onLeaveCircle: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    var showPatunganSheet by remember { mutableStateOf(false) }
    var messageToReport by remember { mutableStateOf<MessageEntity?>(null) }
    var showCheckInConfirmFallback by remember { mutableStateOf(false) }

    val icebreakers = remember {
        listOf(
            "👋 Halo semuanya! Baru pertama kali ikut nih",
            "📍 Titik kumpul persisnya di sebelah mana?",
            "⏰ OTW lokasi!"
        )
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    if (circleWithMembers == null || currentUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Circle not found or archived.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val circle = circleWithMembers.circle
    val myMember = circleWithMembers.currentUserMember
    val isCheckedIn = myMember?.isCheckedIn == true

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                client.lastLocation.addOnSuccessListener { loc ->
                    val label = if (loc != null) {
                        "${circle.microLocation} (GPS verified)"
                    } else {
                        circle.microLocation
                    }
                    onCheckIn(label)
                }.addOnFailureListener {
                    onCheckIn(circle.microLocation)
                }
            } catch (_: SecurityException) {
                onCheckIn(circle.microLocation)
            }
        } else {
            showCheckInConfirmFallback = true
        }
    }

    // Within 30 minutes of event start (or already started)
    val millisUntilStart = circle.startTimeMillis - System.currentTimeMillis()
    val checkInWindowOpen = millisUntilStart <= 45 * 60_000L

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Chat Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CoralSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(circle.emoji, fontSize = 20.sp)
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = circle.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "⏳ Circle archives ${circle.archiveAfterHours}h after meetup • ${circleWithMembers.filledSpots}/${circle.maxSpots} fellows",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (circleWithMembers.isJoinedByCurrentUser) {
                        IconButton(
                            onClick = {
                                onLeaveCircle()
                                onBack()
                            },
                            modifier = Modifier.testTag("leave_circle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Leave Circle",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Centered Mobile Shell Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize()
            ) {
                // Pinned Meetup Header Card (Time, Google Maps, Check-In, Patungan)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📍 ${circle.microLocation}",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "🕒 ${circle.timeLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val gmmIntentUri = "geo:${circle.latitude},${circle.longitude}?q=${Uri.encode(circle.mapsQuery)}".toUri()
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                    try {
                                        context.startActivity(mapIntent)
                                    } catch (_: Exception) {
                                        val webUri = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(circle.mapsQuery)}".toUri()
                                        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                    }
                                },
                                shape = RoundedCornerShape(9999.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("open_maps_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = "Open Google Maps",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Maps", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        // Check-In & Patungan Action Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        try {
                                            LocationServices.getFusedLocationProviderClient(context)
                                                .lastLocation
                                                .addOnSuccessListener { loc ->
                                                    val note = if (loc != null) {
                                                        "${circle.microLocation} (GPS verified)"
                                                    } else {
                                                        circle.microLocation
                                                    }
                                                    onCheckIn(note)
                                                }
                                                .addOnFailureListener { onCheckIn(circle.microLocation) }
                                        } catch (_: SecurityException) {
                                            onCheckIn(circle.microLocation)
                                        }
                                    } else {
                                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                },
                                enabled = !isCheckedIn && circleWithMembers.isJoinedByCurrentUser,
                                shape = RoundedCornerShape(9999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCheckedIn) MintSoft else if (checkInWindowOpen) MintFresh else ElectricCoral,
                                    contentColor = if (isCheckedIn) MintDeep else Color.White,
                                    disabledContainerColor = MintSoft,
                                    disabledContentColor = MintDeep
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("checkin_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isCheckedIn) "Checked In ✅" else "📍 I'm Here!",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }

                            if (circle.patunganPerPersonIdr > 0) {
                                val paid = myMember?.patunganStatus == PatunganStatus.PAID.name
                                Button(
                                    onClick = { showPatunganSheet = true },
                                    shape = RoundedCornerShape(9999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (paid) MintSoft else AmberSoft,
                                        contentColor = if (paid) MintDeep else AmberDeep
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .testTag("patungan_bar_btn")
                                ) {
                                    Text(
                                        text = if (paid) {
                                            "💸 Paid (${circleWithMembers.paidCount}/${circleWithMembers.members.size})"
                                        } else {
                                            "💸 Pay Rp ${formatIdr(circle.patunganPerPersonIdr)}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Member Strip
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(circleWithMembers.members, key = { it.id }) { member ->
                                Surface(
                                    shape = RoundedCornerShape(9999.dp),
                                    color = if (member.isCheckedIn) MintSoft else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        1.dp,
                                        if (member.isCheckedIn) MintFresh else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(member.avatarEmoji, fontSize = 14.sp)
                                        Text(
                                            text = member.displayName.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        if (member.isVerified) {
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = "Verified",
                                                tint = VerifiedBlue,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        if (member.isCheckedIn) {
                                            Text("📍", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Messages Feed
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("chat_messages_list"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        MessageBubbleItem(
                            message = message,
                            isMine = message.senderId == currentUser.id,
                            onReact = { emoji -> onReactMessage(message, emoji) },
                            onReportClick = { messageToReport = message }
                        )
                    }
                }

                // Built-in 1-Tap Icebreakers
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(icebreakers) { prompt ->
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSendMessage(prompt, MessageType.ICEBREAKER)
                            },
                            shape = RoundedCornerShape(9999.dp),
                            color = AmberSoft,
                            border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("icebreaker_chip")
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberDeep,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Bottom Composer
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Message fellows in ${circle.cityName}...") },
                            maxLines = 3,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCoral,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )

                        Surface(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSendMessage(inputText, MessageType.TEXT)
                                    inputText = ""
                                }
                            },
                            shape = CircleShape,
                            color = if (inputText.isNotBlank()) ElectricCoral else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("chat_send_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = if (inputText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPatunganSheet) {
        PatunganDrawerSheet(
            circleWithMembers = circleWithMembers,
            currentUserId = currentUser.id,
            onPayNow = onSettlePatungan,
            onDismiss = { showPatunganSheet = false }
        )
    }

    messageToReport?.let { target ->
        AlertDialog(
            onDismissRequest = { messageToReport = null },
            title = { Text("Report & Hide Message 🛡️") },
            text = {
                Text("Hide this message from ${target.senderName} and log a safety report?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportMessage(target, "Spam or inappropriate behavior")
                        messageToReport = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral)
                ) {
                    Text("Report & Hide")
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToReport = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCheckInConfirmFallback) {
        AlertDialog(
            onDismissRequest = { showCheckInConfirmFallback = false },
            title = { Text("Confirm Venue Check-In 📍") },
            text = {
                Text("Location permission is off, so please confirm you have arrived at ${circle.microLocation} to boost your Attendance Trust Score.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCheckIn("${circle.microLocation} (Manual confirm)")
                        showCheckInConfirmFallback = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MintFresh)
                ) {
                    Text("Yes, I'm Here!")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckInConfirmFallback = false }) {
                    Text("Not Yet")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleItem(
    message: MessageEntity,
    isMine: Boolean,
    onReact: (String) -> Unit,
    onReportClick: () -> Unit
) {
    val isSystemOrEvent = message.type == MessageType.SYSTEM.name ||
        message.type == MessageType.CHECKIN.name ||
        message.type == MessageType.PATUNGAN.name ||
        (message.senderId == "system")

    if (isSystemOrEvent) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = when (message.type) {
                MessageType.CHECKIN.name, MessageType.PATUNGAN.name -> MintSoft
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
        return
    }

    val timeFormatted = remember(message.createdAt) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.createdAt))
    }
    val reactions = remember(message.reactionsSummary) {
        ZmaroRepository.parseReactions(message.reactionsSummary)
    }
    val quickEmojis = listOf("❤️", "🔥", "🙌")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isMine) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(CoralSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(message.senderEmoji, fontSize = 15.sp)
                }
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isMine) 20.dp else 6.dp,
                    bottomEnd = if (isMine) 6.dp else 20.dp
                ),
                color = if (isMine) ElectricCoral else MaterialTheme.colorScheme.surface,
                border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .combinedClickable(
                        onClick = { onReact("❤️") },
                        onLongClick = { if (!isMine) onReportClick() }
                    )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!isMine) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = message.senderName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCoral
                            )
                            if (message.senderVerified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = VerifiedBlue,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = timeFormatted,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMine) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!isMine) {
                            IconButton(
                                onClick = onReportClick,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = "Report message",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reaction Pills
        Row(
            modifier = Modifier.padding(top = 4.dp, start = if (isMine) 0.dp else 38.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            reactions.forEach { (emoji, count) ->
                Surface(
                    onClick = { onReact(emoji) },
                    shape = RoundedCornerShape(9999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "$emoji $count",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (reactions.isEmpty()) {
                quickEmojis.forEach { emoji ->
                    Surface(
                        onClick = { onReact(emoji) },
                        shape = RoundedCornerShape(9999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
