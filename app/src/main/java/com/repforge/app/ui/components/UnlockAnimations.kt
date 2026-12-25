package com.repforge.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** 1. Expanding concentric monochrome circular shockwave rings. */
@Composable
fun CircularShockwavePulse(
    trigger: Any,
    color: Color = PureBlack,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing))
    }
    Canvas(modifier = modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val maxR = size.minDimension * 0.62f
        val center = Offset(size.width / 2f, size.height / 2f)
        listOf(0f, 0.22f, 0.44f).forEach { delayFrac ->
            val local = ((p - delayFrac) / (1f - delayFrac)).coerceIn(0f, 1f)
            if (local > 0f) {
                val radius = maxR * (0.28f + 0.72f * local)
                val alpha = (1f - local) * 0.55f
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius,
                    center = center,
                    style = Stroke(width = (3f - 2f * local).coerceAtLeast(0.8f))
                )
            }
        }
    }
}

/** 2. Pure B&W exploding/falling lines, dots & '+' marks (zero rainbow confetti). */
@Composable
fun MonochromeParticleBurst(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(42)
        List(36) { idx ->
            val angle = rng.nextDouble(0.0, 2.0 * PI)
            val speed = rng.nextFloat() * 0.6f + 0.35f
            val kind = idx % 3 // 0 = dot, 1 = line, 2 = plus
            Triple(angle, speed, kind)
        }
    }
    LaunchedEffect(active) {
        if (active) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
        }
    }
    if (!active || progress.value >= 1f) return
    Canvas(modifier = modifier) {
        val t = progress.value
        val cx = size.width / 2f
        val cy = size.height * 0.35f
        val maxDist = size.minDimension * 0.72f
        val alpha = (1f - t * t).coerceIn(0f, 1f)
        particles.forEachIndexed { idx, (angle, speed, kind) ->
            val dist = maxDist * speed * t
            val gravity = t * t * size.height * 0.22f
            val x = cx + (cos(angle) * dist).toFloat()
            val y = cy + (sin(angle) * dist).toFloat() + gravity
            val col = if (idx % 4 == 0) TextGray.copy(alpha = alpha) else PureBlack.copy(alpha = alpha)
            when (kind) {
                0 -> drawCircle(color = col, radius = 4.5f * (1f - t * 0.4f), center = Offset(x, y))
                1 -> {
                    val dx = cos(angle).toFloat() * 14f
                    val dy = sin(angle).toFloat() * 14f
                    drawLine(col, Offset(x - dx, y - dy), Offset(x + dx, y + dy), strokeWidth = 3f, cap = StrokeCap.Round)
                }
                else -> {
                    val arm = 7f
                    drawLine(col, Offset(x - arm, y), Offset(x + arm, y), strokeWidth = 2.6f, cap = StrokeCap.Round)
                    drawLine(col, Offset(x, y - arm), Offset(x, y + arm), strokeWidth = 2.6f, cap = StrokeCap.Round)
                }
            }
        }
    }
}

/** 3. Odometer rolling number display (0 -> target). */
@Composable
fun OdometerNumber(
    target: Int,
    style: TextStyle,
    color: Color = PureBlack,
    prefix: String = "",
    suffix: String = "",
    durationMs: Int = 650,
    modifier: Modifier = Modifier
) {
    var displayTarget by remember { mutableIntStateOf(0) }
    LaunchedEffect(target) {
        displayTarget = 0
        delay(80)
        displayTarget = target
    }
    val value by animateIntAsState(
        targetValue = displayTarget,
        animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
        label = "odometer"
    )
    Text(text = "$prefix$value$suffix", style = style, color = color, modifier = modifier)
}

/** 4. XP bar fill sweep + invert flash + mechanical split-flap level flip. */
@Composable
fun XpSweepLevelFlipCard(
    xpEarned: Int,
    xpBefore: Int,
    xpAfter: Int,
    oldLevel: Int,
    newLevel: Int,
    leveledUp: Boolean
) {
    val barProg = remember { Animatable(0f) }
    val flipRot = remember { Animatable(0f) }
    var flashInverted by remember { mutableStateOf(false) }
    var showNewLevel by remember { mutableStateOf(!leveledUp) }

    val startFrac = remember(xpBefore) {
        com.repforge.app.domain.engine.XpEngine.levelProgressFraction(xpBefore)
    }
    val endFrac = remember(xpAfter) {
        com.repforge.app.domain.engine.XpEngine.levelProgressFraction(xpAfter)
    }

    LaunchedEffect(xpAfter, leveledUp) {
        barProg.snapTo(startFrac)
        if (leveledUp) {
            barProg.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
            flashInverted = true
            delay(130)
            flashInverted = false
            flipRot.animateTo(90f, tween(180))
            showNewLevel = true
            flipRot.snapTo(-90f)
            flipRot.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            barProg.snapTo(0f)
            barProg.animateTo(endFrac, tween(450, easing = FastOutSlowInEasing))
        } else {
            barProg.animateTo(endFrac, tween(620, easing = FastOutSlowInEasing))
        }
    }

    val bg = if (flashInverted) PureBlack else PureWhite
    val fg = if (flashInverted) PureWhite else PureBlack

    SharpCard(backgroundColor = bg, contentColor = fg, padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            rotationX = flipRot.value
                            cameraDistance = 12f * density
                        }
                        .background(if (flashInverted) PureWhite else PureBlack)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (showNewLevel) "LVL $newLevel" else "LVL $oldLevel",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = if (flashInverted) PureBlack else PureWhite
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (leveledUp) "LEVEL UP!" else "XP GAINED",
                        style = MaterialTheme.typography.labelLarge,
                        color = fg
                    )
                    Text(
                        text = com.repforge.app.domain.engine.XpEngine.rankTitle(newLevel),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (flashInverted) PureWhite.copy(alpha = 0.7f) else TextGray
                    )
                }
            }
            OdometerNumber(
                target = xpEarned,
                prefix = "+",
                suffix = " XP",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = fg
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(if (flashInverted) PureWhite.copy(alpha = 0.3f) else HairlineGray)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barProg.value.coerceIn(0f, 1f))
                    .height(6.dp)
                    .background(fg)
            )
        }
    }
}

/** 5. Streak ignition card: slides numeral up + expanding circular ring. */
@Composable
fun StreakIgnitionCard(
    streak: Int,
    ignite: Boolean,
    modifier: Modifier = Modifier
) {
    val slideY = remember { Animatable(if (ignite) 22f else 0f) }
    LaunchedEffect(streak, ignite) {
        if (ignite) {
            slideY.snapTo(22f)
            slideY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, PureBlack)
            .background(PureWhite)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ignite) {
            CircularShockwavePulse(
                trigger = streak,
                color = PureBlack,
                modifier = Modifier.size(110.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PureBlack),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${streak}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = PureWhite,
                    modifier = Modifier.offset { IntOffset(0, slideY.value.roundToInt()) }
                )
            }
            Column {
                Text(
                    text = if (ignite) "STREAK IGNITED!" else "STREAK ACTIVE",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "$streak ${if (streak == 1) "day" else "days"} in a row • widget updated",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGray
                )
            }
        }
    }
}

/** 6. Full-screen Badge Stamp Slam overlay (2.2x -> 1.0x spring, shake, 120ms invert flash). */
@Composable
fun BadgeStampSlamOverlay(
    badge: BadgeId,
    onDismiss: () -> Unit,
    onSlamHaptic: () -> Unit
) {
    val scale = remember { Animatable(2.2f) }
    val shakeX = remember { Animatable(0f) }
    var invertedFlash by remember { mutableStateOf(false) }

    LaunchedEffect(badge) {
        scale.snapTo(2.2f)
        scale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessHigh
            )
        )
        onSlamHaptic()
        invertedFlash = true
        launchShake(shakeX)
        delay(120)
        invertedFlash = false
    }

    val bg = if (invertedFlash) PureWhite else PureBlack.copy(alpha = 0.94f)
    val fg = if (invertedFlash) PureBlack else PureWhite

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .clickable { onDismiss() }
            .offset { IntOffset(shakeX.value.roundToInt(), 0) },
        contentAlignment = Alignment.Center
    ) {
        CircularShockwavePulse(
            trigger = badge,
            color = fg,
            modifier = Modifier.size(300.dp)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(fg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.EmojiEvents,
                    contentDescription = badge.title,
                    tint = if (invertedFlash) PureWhite else PureBlack,
                    modifier = Modifier.size(56.dp)
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                "STAMPED • UNLOCKED",
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = 0.72f),
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                badge.title.uppercase(),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                color = fg,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                badge.description,
                style = MaterialTheme.typography.bodyLarge,
                color = fg.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .border(1.5.dp, fg)
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text("TAP TO CONTINUE", style = MaterialTheme.typography.labelLarge, color = fg)
            }
        }
    }
}

private suspend fun launchShake(anim: Animatable<Float, *>) {
    listOf(9f, -9f, 6f, -5f, 3f, 0f).forEach { target ->
        anim.animateTo(target, tween(24))
    }
}

/** 7. Live mid-workout non-blocking high-contrast ticker toast sliding down from top. */
@Composable
fun LiveUnlockToastBanner(
    badge: BadgeId?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = badge != null,
        enter = slideInVertically { -it } + fadeIn(tween(180)),
        exit = slideOutVertically { -it } + fadeOut(tween(220)),
        modifier = modifier
    ) {
        if (badge != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .border(1.5.dp, PureWhite)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "UNLOCKED • ${badge.title.uppercase()}",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                    color = PureWhite
                )
            }
        }
    }
}

/** 8. 3D Flip badge medal card for Profile Badges dialog (reveals date earned & requirement). */
@Composable
fun FlipBadgeMedalCard(
    badge: BadgeId,
    unlocked: Boolean,
    unlockedAtMillis: Long?
) {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "badgeFlip"
    )
    val dateLabel = remember(unlockedAtMillis) {
        if (unlockedAtMillis == null) "Not yet earned"
        else Instant.ofEpochMilli(unlockedAtMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .background(if (unlocked) PureBlack else SoftGrayBg)
            .border(1.2.dp, PureBlack)
            .clickable(enabled = unlocked) { flipped = !flipped }
            .padding(12.dp)
    ) {
        if (rotation <= 90f) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (unlocked) PureWhite else HairlineGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (unlocked) PureBlack else TextGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        badge.title.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (unlocked) PureWhite else PureBlack
                    )
                    Text(
                        badge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (unlocked) PureWhite.copy(alpha = 0.78f) else TextGray
                    )
                }
                Text(
                    if (unlocked) "FLIP" else badge.requirementLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) PureWhite.copy(alpha = 0.7f) else TextGray
                )
            }
        } else {
            // Back face mirrored back so text reads left-to-right cleanly
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationY = 180f },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "EARNED ON $dateLabel".uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Milestone: ${badge.requirementLabel} • Tap to flip back",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.75f)
                )
            }
        }
    }
}
