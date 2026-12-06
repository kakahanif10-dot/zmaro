package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CircleWithMembers
import com.example.data.model.PatunganStatus
import com.example.ui.components.ActionCircleCard
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSoft

@Composable
fun MyCirclesScreen(
    myCircles: List<CircleWithMembers>,
    onOpenCircleChat: (String) -> Unit,
    onExploreDiscover: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .testTag("my_circles_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "My Active Circles 💬",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Rooms auto-archive 24h after meetup so conversations turn into real memories.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (myCircles.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_circles),
                                contentDescription = "No joined circles yet",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Text("No Circles Joined Yet 🌱", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Tap \"Join Circle & Chat 🚀\" on any activity in Discover — instant entry, zero admin waiting.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onExploreDiscover,
                                shape = RoundedCornerShape(9999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCoral,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Browse Local Circles 🔥", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                items(myCircles, key = { it.circle.id }) { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val me = item.currentUserMember
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (me?.isCheckedIn == true) {
                                Surface(shape = RoundedCornerShape(9999.dp), color = MintSoft) {
                                    Text(
                                        text = "📍 Checked In",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintDeep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (item.circle.patunganPerPersonIdr > 0 && me != null) {
                                val paid = me.patunganStatus == PatunganStatus.PAID.name
                                Surface(
                                    shape = RoundedCornerShape(9999.dp),
                                    color = if (paid) MintSoft else AmberSoft
                                ) {
                                    Text(
                                        text = if (paid) "💸 Patungan Paid ✅" else "💸 Patungan Pending ⏳",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (paid) MintDeep else AmberDeep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        ActionCircleCard(
                            item = item,
                            onJoinOrOpenClick = { onOpenCircleChat(item.circle.id) }
                        )
                    }
                }
            }
        }
    }
}
