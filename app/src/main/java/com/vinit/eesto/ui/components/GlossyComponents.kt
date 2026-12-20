package com.vinit.eesto.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinit.eesto.domain.model.ServerStatus
import com.vinit.eesto.ui.theme.CyanGlow
import com.vinit.eesto.ui.theme.EmeraldGlow
import com.vinit.eesto.ui.theme.GlassBorder
import com.vinit.eesto.ui.theme.GlassHighlight
import com.vinit.eesto.ui.theme.GoldAccent
import com.vinit.eesto.ui.theme.GoldDeep
import com.vinit.eesto.ui.theme.IndigoGlow
import com.vinit.eesto.ui.theme.ObsidianBg
import com.vinit.eesto.ui.theme.TextPrimary
import com.vinit.eesto.ui.theme.TextSecondary

/**
 * Slow-motion animated obsidian backdrop with softly drifting glossy ambient orbs.
 */
@Composable
fun GlossyBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "backdrop_orbs")
    val drift1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift1"
    )
    val drift2 by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift2"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0F24),
                        ObsidianBg,
                        Color(0xFF050711)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(IndigoGlow.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w * (0.15f + 0.25f * drift1), h * (0.18f + 0.08f * drift2)),
                    radius = w * 0.72f
                ),
                center = Offset(w * (0.15f + 0.25f * drift1), h * (0.18f + 0.08f * drift2)),
                radius = w * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldAccent.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(w * (0.85f - 0.20f * drift2), h * (0.72f - 0.14f * drift1)),
                    radius = w * 0.65f
                ),
                center = Offset(w * (0.85f - 0.20f * drift2), h * (0.72f - 0.14f * drift1)),
                radius = w * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyanGlow.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * (0.72f - 0.28f * drift1), h * (0.32f + 0.12f * drift2)),
                    radius = w * 0.55f
                ),
                center = Offset(w * (0.72f - 0.28f * drift1), h * (0.32f + 0.12f * drift2)),
                radius = w * 0.55f
            )
        }
        content()
    }
}

/**
 * Glossy translucent glass card with subtle top specular sheen.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    accentColor: Color = GlassHighlight,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "card_scale"
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.5f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0x2EFFFFFF),
                        Color(0x14FFFFFF),
                        Color(0x0AFFFFFF)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.55f),
                        GlassBorder.copy(alpha = 0.18f)
                    )
                ),
                shape = shape
            )
            .then(clickModifier),
        content = content
    )
}

/**
 * Glossy primary action button with smooth slow-motion spring press feedback.
 */
@Composable
fun GlossyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 240f),
        label = "btn_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(height)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(GoldAccent, GoldDeep))
                } else {
                    Brush.horizontalGradient(listOf(Color(0xFF39415D), Color(0xFF282E44)))
                }
            )
            .border(
                1.dp,
                Color.White.copy(alpha = if (enabled) 0.45f else 0.12f),
                RoundedCornerShape(18.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) ObsidianBg else TextSecondary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
fun ServerStatusPill(
    status: ServerStatus,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "server_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_pulse"
    )
    val dotColor = when (status) {
        ServerStatus.ONLINE -> EmeraldGlow
        ServerStatus.WAKING_UP -> GoldAccent
        ServerStatus.OFFLINE -> Color(0xFFFF6B81)
        ServerStatus.UNKNOWN -> CyanGlow
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x24FFFFFF))
            .border(1.dp, dotColor.copy(alpha = 0.4f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor.copy(alpha = if (status == ServerStatus.WAKING_UP) pulse else 1f))
        )
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

