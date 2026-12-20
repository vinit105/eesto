package com.vinit.eesto.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinit.eesto.domain.engine.LocalGameEngine
import com.vinit.eesto.domain.model.GameState
import com.vinit.eesto.domain.model.GameStatus
import com.vinit.eesto.ui.components.GlassCard
import com.vinit.eesto.ui.components.GlossyPrimaryButton
import com.vinit.eesto.ui.theme.GlassBorder
import com.vinit.eesto.ui.theme.GoldAccent
import com.vinit.eesto.ui.theme.ObsidianBg
import com.vinit.eesto.ui.theme.SeatColors
import com.vinit.eesto.ui.theme.TextPrimary
import com.vinit.eesto.ui.theme.TextSecondary

@Composable
fun GameBoardScreen(
    gameState: GameState,
    isRollingDice: Boolean,
    onRollDice: () -> Unit,
    onTokenTapped: (String) -> Unit,
    onRematch: () -> Unit,
    onExit: () -> Unit
) {
    val currentPlayer = gameState.players.firstOrNull { it.id == gameState.currentPlayerId }
    val currentColor = SeatColors[(currentPlayer?.seat ?: 0) % SeatColors.size]
    val canRoll = gameState.status == GameStatus.IN_PROGRESS &&
        !gameState.awaitMove &&
        !isRollingDice &&
        currentPlayer?.isBot != true

    val pulseTransition = rememberInfiniteTransition(label = "token_glow")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val diceRotation by animateFloatAsState(
        targetValue = if (isRollingDice) 360f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "dice_rot"
    )
    val diceScale by animateFloatAsState(
        targetValue = if (isRollingDice) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 200f),
        label = "dice_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCard(
                shape = RoundedCornerShape(14.dp),
                onClick = onExit
            ) {
                Text(
                    text = "← Back",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
            Text(
                text = "${gameState.mode.label} • ${gameState.ruleMode.label}",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Players strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            gameState.players.forEach { player ->
                val isTurn = player.id == gameState.currentPlayerId && gameState.status == GameStatus.IN_PROGRESS
                val pColor = SeatColors[player.seat % SeatColors.size]
                val finishedCount = gameState.tokens.count { it.ownerId == player.id && it.isFinished }

                GlassCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    accentColor = if (isTurn) pColor else GlassBorder
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(pColor)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = player.displayName,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = if (isTurn) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            text = "$finishedCount/4 Home",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Glossy 5x5 Board
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(28.dp),
            accentColor = currentColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (row in 0..4) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (col in 0..4) {
                            val isCenter = row == 2 && col == 2
                            val isSafe = isCenter || (row == 0 && col == 2) || (row == 4 && col == 2) ||
                                (row == 2 && col == 0) || (row == 2 && col == 4)

                            val tokensHere = gameState.tokens.filter { token ->
                                !token.isFinished &&
                                    LocalGameEngine.boardCoordFor(token.seat, token.position.index) == (row to col)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isCenter -> Brush.radialGradient(
                                                listOf(GoldAccent.copy(alpha = 0.55f), Color(0x28FFFFFF))
                                            )
                                            isSafe -> Brush.linearGradient(
                                                listOf(Color(0x2CFFFFFF), Color(0x12FFFFFF))
                                            )
                                            else -> Brush.linearGradient(
                                                listOf(Color(0x18FFFFFF), Color(0x09FFFFFF))
                                            )
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (isCenter) GoldAccent.copy(alpha = 0.8f) else GlassBorder.copy(alpha = 0.35f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (tokensHere.isEmpty() && isSafe) {
                                    Text(
                                        text = if (isCenter) "★" else "◇",
                                        color = if (isCenter) GoldAccent else Color.White.copy(alpha = 0.35f),
                                        fontSize = if (isCenter) 24.sp else 16.sp
                                    )
                                }

                                // Token cluster
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy((-6).dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    tokensHere.take(4).forEach { token ->
                                        val isLegal = token.id in gameState.legalTokenIds &&
                                            currentPlayer?.isBot != true
                                        val tColor = SeatColors[token.seat % SeatColors.size]
                                        Box(
                                            modifier = Modifier
                                                .scale(if (isLegal) pulse else 1f)
                                                .size(if (tokensHere.size > 2) 20.dp else 26.dp)
                                                .clip(CircleShape)
                                                .background(tColor)
                                                .border(
                                                    width = if (isLegal) 2.5.dp else 1.5.dp,
                                                    color = if (isLegal) Color.White else ObsidianBg,
                                                    shape = CircleShape
                                                )
                                                .clickable(enabled = isLegal) { onTokenTapped(token.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Status + Dice Controls
        if (gameState.status == GameStatus.COMPLETED) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = GoldAccent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = gameState.message,
                        color = GoldAccent,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    GlossyPrimaryButton(
                        text = "Play Again",
                        onClick = onRematch,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = currentColor
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = currentPlayer?.displayName ?: "",
                            color = currentColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = gameState.message,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }

                    // Glossy animated dice button
                    Box(
                        modifier = Modifier
                            .scale(diceScale)
                            .rotate(diceRotation)
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (canRoll) {
                                    Brush.linearGradient(listOf(GoldAccent, currentColor))
                                } else {
                                    Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x18FFFFFF)))
                                }
                            )
                            .border(
                                1.5.dp,
                                Color.White.copy(alpha = if (canRoll) 0.7f else 0.25f),
                                RoundedCornerShape(18.dp)
                            )
                            .clickable(enabled = canRoll, onClick = onRollDice),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isRollingDice) "⋯" else (gameState.lastDiceRoll?.toString() ?: "ROLL"),
                            color = if (canRoll) ObsidianBg else TextPrimary,
                            fontSize = if (gameState.lastDiceRoll == null && !isRollingDice) 12.sp else 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

