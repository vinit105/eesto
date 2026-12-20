package com.vinit.eesto.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinit.eesto.domain.model.AppScreen
import com.vinit.eesto.domain.model.GameMode
import com.vinit.eesto.domain.model.RuleMode
import com.vinit.eesto.domain.model.ServerStatus
import com.vinit.eesto.ui.components.GlassCard
import com.vinit.eesto.ui.components.ServerStatusPill
import com.vinit.eesto.ui.theme.CoralGlow
import com.vinit.eesto.ui.theme.CyanGlow
import com.vinit.eesto.ui.theme.EmeraldGlow
import com.vinit.eesto.ui.theme.GlassBorder
import com.vinit.eesto.ui.theme.GoldAccent
import com.vinit.eesto.ui.theme.ObsidianBg
import com.vinit.eesto.ui.theme.TextPrimary
import com.vinit.eesto.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    displayName: String,
    selectedRuleMode: RuleMode,
    selectedPlayerCount: Int,
    serverStatus: ServerStatus,
    serverMessage: String,
    isPremium: Boolean,
    onWakeServer: () -> Unit,
    onSelectRuleMode: (RuleMode) -> Unit,
    onSelectPlayerCount: (Int) -> Unit,
    onPlayMode: (GameMode) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome back,",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = displayName,
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(GoldAccent, CyanGlow)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                    .clickable { onNavigate(AppScreen.PROFILE_SOCIAL) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayName.take(2).uppercase(),
                    color = ObsidianBg,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }

        ServerStatusPill(
            status = serverStatus,
            label = serverMessage,
            onClick = onWakeServer
        )

        // Rule mode & player count selector
        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyanGlow) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "MATCH SETTINGS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RuleMode.entries.forEach { mode ->
                        val active = mode == selectedRuleMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (active) GoldAccent else Color(0x1CFFFFFF)
                                )
                                .border(
                                    1.dp,
                                    if (active) Color.White.copy(alpha = 0.6f) else GlassBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectRuleMode(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                color = if (active) ObsidianBg else TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Players",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    listOf(2, 3, 4).forEach { count ->
                        val active = count == selectedPlayerCount
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) CyanGlow else Color(0x1CFFFFFF))
                                .clickable { onSelectPlayerCount(count) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$count P",
                                color = if (active) ObsidianBg else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Game mode cards
        val modeAccents = mapOf(
            GameMode.ONLINE to GoldAccent,
            GameMode.PRIVATE_ROOM to CyanGlow,
            GameMode.VS_COMPUTER to EmeraldGlow,
            GameMode.LOCAL to CoralGlow
        )

        GameMode.entries.forEach { mode ->
            val accent = modeAccents[mode] ?: GoldAccent
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = accent,
                onClick = { onPlayMode(mode) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = mode.label,
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = mode.subtitle,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "→",
                            color = accent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quick footer navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(
                modifier = Modifier.weight(1f),
                accentColor = CyanGlow,
                onClick = { onNavigate(AppScreen.PROFILE_SOCIAL) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Profile & Ranks", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("History & leaderboard", color = TextSecondary, fontSize = 11.sp)
                }
            }

            GlassCard(
                modifier = Modifier.weight(1f),
                accentColor = GoldAccent,
                onClick = { onNavigate(AppScreen.SUBSCRIPTION) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        if (isPremium) "Gold Active" else "Eesto Gold",
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Themes & ad-free", color = TextSecondary, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

