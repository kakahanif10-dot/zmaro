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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PatunganTransactionEntity
import com.example.data.model.UserEntity
import com.example.data.model.VerificationTier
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
import com.example.ui.theme.VerifiedBlueSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileWalletScreen(
    currentUser: UserEntity?,
    transactions: List<PatunganTransactionEntity>,
    joinedCount: Int,
    onUpdateProfile: (nickname: String, emoji: String, bio: String) -> Unit,
    onUpgradeVerification: (VerificationTier) -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentUser == null) return

    var showEditDialog by remember { mutableStateOf(false) }
    val tier = VerificationTier.entries.firstOrNull {
        it.name == currentUser.verificationTier
    } ?: VerificationTier.GUEST

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .testTag("profile_wallet_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity & Trust Score Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(CoralSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(currentUser.avatarEmoji, fontSize = 32.sp)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = currentUser.nickname,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        if (tier != VerificationTier.GUEST) {
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = "Verified Fellow",
                                                tint = if (tier == VerificationTier.FELLOW_GOLD) SunnyAmber else VerifiedBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(9999.dp),
                                        color = when (tier) {
                                            VerificationTier.GUEST -> MaterialTheme.colorScheme.surfaceVariant
                                            VerificationTier.PHONE_VERIFIED -> VerifiedBlueSoft
                                            VerificationTier.FELLOW_GOLD -> AmberSoft
                                        }
                                    ) {
                                        Text(
                                            text = "${tier.badgeEmoji} ${tier.label} • Up to ${tier.maxHostSpots} spots",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (tier) {
                                                VerificationTier.GUEST -> MaterialTheme.colorScheme.onSurfaceVariant
                                                VerificationTier.PHONE_VERIFIED -> VerifiedBlue
                                                VerificationTier.FELLOW_GOLD -> AmberDeep
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_btn")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit profile")
                            }
                        }

                        Text(
                            text = currentUser.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Attendance Trust Score Bar
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MintSoft
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Attendance Trust Score",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MintDeep
                                    )
                                    Text(
                                        text = "${currentUser.trustScore}% Show-up",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MintDeep
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (currentUser.trustScore / 100f).coerceIn(0f, 1f) },
                                    color = MintFresh,
                                    trackColor = Color.White,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(9999.dp))
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "🤝 ${currentUser.attendedCount} Check-Ins",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintDeep
                                    )
                                    Text(
                                        text = "🔥 $joinedCount Active Circles",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintDeep
                                    )
                                    Text(
                                        text = "✨ ${currentUser.hostedCount} Hosted",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Verified Fellows 1-Click Trust Upgrade Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Verified Fellows Trust Layer ✅",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "You can browse & join circles immediately as a Guest. Unlock the Verified Checkmark to raise your group host capacity and boost host trust.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (tier == VerificationTier.GUEST) {
                            Button(
                                onClick = { onUpgradeVerification(VerificationTier.PHONE_VERIFIED) },
                                shape = RoundedCornerShape(9999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VerifiedBlue,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("verify_fellow_btn")
                            ) {
                                Text("1-Click Verify Fellow Badge ✅", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        if (tier != VerificationTier.FELLOW_GOLD) {
                            OutlinedButton(
                                onClick = { onUpgradeVerification(VerificationTier.FELLOW_GOLD) },
                                shape = RoundedCornerShape(9999.dp),
                                border = BorderStroke(1.dp, SunnyAmber),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("upgrade_gold_btn")
                            ) {
                                Text(
                                    text = "Unlock Gold Fellow 🏅 (Host up to 12)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberDeep
                                )
                            }
                        }
                    }
                }
            }

            // Patungan & Split-Bill Wallet Ledger
            item {
                Text(
                    text = "Patungan & Receipts Wallet 💸",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (transactions.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No split-bill transactions yet. When you settle a Patungan via QRIS, GoPay, or Card inside a circle chat, your receipt appears here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    val timeLabel = remember(tx.createdAt) {
                        SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(tx.createdAt))
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(tx.circleTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${tx.method} • ${tx.referenceCode} • $timeLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(shape = RoundedCornerShape(9999.dp), color = MintSoft) {
                                Text(
                                    text = "Rp ${formatIdr(tx.amountIdr)} ✅",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MintDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        val avatarOptions = listOf("🦦", "🦊", "🐼", "🐨", "🦫", "🦉", "🐬", "🦋", "🦁", "🐝")
        var nick by remember { mutableStateOf(currentUser.nickname) }
        var bio by remember { mutableStateOf(currentUser.bio) }
        var avatar by remember { mutableStateOf(currentUser.avatarEmoji) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Customize Your Fellow Card ✨") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(avatarOptions) { emoji ->
                            val selected = emoji == avatar
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) CoralSoft else MaterialTheme.colorScheme.background)
                                    .clickable { avatar = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 20.sp)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = nick,
                        onValueChange = { nick = it },
                        label = { Text("Nickname") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Short Bio") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nick, avatar, bio)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
