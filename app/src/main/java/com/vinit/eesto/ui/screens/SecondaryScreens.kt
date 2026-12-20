package com.vinit.eesto.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinit.eesto.domain.model.LeaderboardEntry
import com.vinit.eesto.domain.model.MatchHistoryItem
import com.vinit.eesto.domain.model.RoomInfo
import com.vinit.eesto.domain.model.RuleMode
import com.vinit.eesto.domain.model.SubscriptionPlan
import com.vinit.eesto.ui.components.GlassCard
import com.vinit.eesto.ui.components.GlossyPrimaryButton
import com.vinit.eesto.ui.theme.CyanGlow
import com.vinit.eesto.ui.theme.EmeraldGlow
import com.vinit.eesto.ui.theme.GlassBorder
import com.vinit.eesto.ui.theme.GoldAccent
import com.vinit.eesto.ui.theme.TextPrimary
import com.vinit.eesto.ui.theme.TextSecondary

@Composable
fun MatchmakingScreen(
    ruleMode: RuleMode,
    playerCount: Int,
    statusText: String,
    onCancel: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "radar")
    val pulse by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radar_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Online Matchmaking",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(CyanGlow.copy(alpha = 0.14f))
                    .border(2.dp, CyanGlow.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.28f))
                        .border(1.5.dp, GoldAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("•••", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(statusText, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("${ruleMode.label} • $playerCount Players", color = TextSecondary, fontSize = 13.sp)
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onCancel
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Cancel Search", color = Color(0xFFFF6B81), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun PrivateRoomScreen(
    roomInfo: RoomInfo?,
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(shape = RoundedCornerShape(14.dp), onClick = onBack) {
            Text(
                "← Back",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        Text("Private Room", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)

        if (roomInfo != null) {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = GoldAccent) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("ROOM CODE", color = TextSecondary, fontSize = 11.sp, letterSpacing = 1.5.sp)
                    Text(
                        text = roomInfo.roomCode,
                        color = GoldAccent,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    )
                    Text(
                        text = "${roomInfo.ruleMode.label} • ${roomInfo.status}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    roomInfo.players.forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(p.displayName, color = TextPrimary, fontWeight = FontWeight.Medium)
                            Text(
                                if (p.isReady) "Ready" else "Joining...",
                                color = EmeraldGlow,
                                fontSize = 12.sp
                            )
                        }
                    }
                    GlossyPrimaryButton(
                        text = "Start Match",
                        onClick = onStartMatch,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyanGlow) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Join with Code", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    placeholder = { Text("Enter room code", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanGlow,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlossyPrimaryButton(
                        text = "Join",
                        onClick = { onJoinRoom(codeInput) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        onClick = onCreateRoom
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("New Room", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileSocialScreen(
    displayName: String,
    isPremium: Boolean,
    matchHistory: List<MatchHistoryItem>,
    leaderboard: List<LeaderboardEntry>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(shape = RoundedCornerShape(14.dp), onClick = onBack) {
            Text(
                "← Back",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = GoldAccent) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(GoldAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(displayName.take(2).uppercase(), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
                Column {
                    Text(displayName, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (isPremium) "Eesto Gold Member" else "Free Player",
                        color = if (isPremium) GoldAccent else TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Text("Leaderboard", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyanGlow) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                leaderboard.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#${entry.rank}  ${entry.displayName}", color = TextPrimary, fontWeight = FontWeight.Medium)
                        Text("${entry.rating} pts • ${entry.wins}W", color = GoldAccent, fontSize = 13.sp)
                    }
                }
            }
        }

        Text("Match History", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                matchHistory.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${item.mode} (${item.ruleMode})", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            Text(item.dateLabel, color = TextSecondary, fontSize = 11.sp)
                        }
                        Text(item.result, color = EmeraldGlow, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionScreen(
    isPremium: Boolean,
    plans: List<SubscriptionPlan>,
    onSubscribe: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(shape = RoundedCornerShape(14.dp), onClick = onBack) {
            Text(
                "← Back",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        Text("Eesto Gold", color = GoldAccent, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Unlock glossy premium themes, ad-free matches, and exclusive dice animations.",
            color = TextSecondary,
            fontSize = 14.sp
        )

        plans.forEach { plan ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = if (plan.isPopular) GoldAccent else CyanGlow
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(plan.name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (plan.isPopular) {
                            Text("POPULAR", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(plan.price, color = GoldAccent, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                        Text(" ${plan.period}", color = TextSecondary, fontSize = 13.sp)
                    }
                    plan.perks.forEach { perk ->
                        Text("• $perk", color = TextPrimary, fontSize = 13.sp)
                    }
                    GlossyPrimaryButton(
                        text = if (isPremium) "Active" else "Subscribe",
                        enabled = !isPremium,
                        onClick = onSubscribe,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

