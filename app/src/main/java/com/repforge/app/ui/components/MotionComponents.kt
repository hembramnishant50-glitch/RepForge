package com.repforge.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 1. Exact (x, y) hairline ripple radiating outward on every rep tap. */
data class RipplePoint(val id: Long, val offset: Offset)

@Composable
fun RepImpactRippleCanvas(
    ripples: List<RipplePoint>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        ripples.forEach { r ->
            val ageFrac = ((System.nanoTime() - r.id) / 420_000_000f).coerceIn(0f, 1f)
            if (ageFrac < 1f) {
                val radius = 24f + ageFrac * size.minDimension * 0.48f
                val alpha = (1f - ageFrac) * 0.65f
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius,
                    center = r.offset,
                    style = Stroke(width = (3f - 2f * ageFrac).coerceAtLeast(0.8f))
                )
            }
        }
    }
}

/** 2. Ink Fill Progress Curtain: fills upward 0% -> 100%, inverting text color smoothly at the waterline. */
@Composable
fun InkFillCurtainContent(
    progress: Float,
    modifier: Modifier = Modifier,
    onTapAt: (Offset) -> Unit,
    enabled: Boolean = true,
    content: @Composable (fgColor: Color) -> Unit
) {
    val animatedFill by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "inkFill"
    )
    val ripples = remember { mutableStateListOf<RipplePoint>() }
    val scope = rememberCoroutineScope()
    val pulseTick = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .background(SoftGrayBg)
            .border(2.dp, PureBlack)
            .clipToBounds()
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { pos ->
                    val id = System.nanoTime()
                    ripples.add(RipplePoint(id, pos))
                    onTapAt(pos)
                    scope.launch {
                        pulseTick.snapTo(0f)
                        pulseTick.animateTo(1f, tween(420))
                        ripples.removeAll { it.id == id }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Bottom layer: black text on soft white background
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            content(PureBlack)
        }

        // Solid black ink curtain filling upward from bottom
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillH = size.height * animatedFill
            val topY = size.height - fillH
            if (fillH > 0f) {
                drawRect(
                    color = PureBlack,
                    topLeft = Offset(0f, topY),
                    size = androidx.compose.ui.geometry.Size(size.width, fillH)
                )
            }
            // Trigger redraw via pulseTick.value
            val ignored = pulseTick.value
            ripples.forEach { r ->
                val age = ((System.nanoTime() - r.id) / 420_000_000f).coerceIn(0f, 1f)
                if (age < 1f) {
                    val col = if (r.offset.y >= topY) PureWhite else PureBlack
                    drawCircle(
                        color = col.copy(alpha = (1f - age) * 0.7f),
                        radius = 18f + age * size.minDimension * 0.42f + ignored * 0f,
                        center = r.offset,
                        style = Stroke(width = (3f - 2f * age).coerceAtLeast(1f))
                    )
                }
            }
        }

        // Top layer: white text clipped strictly inside the black ink curtain for smooth inversion!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { clip = true }
                .drawClippedFromBottom(animatedFill),
            contentAlignment = Alignment.Center
        ) {
            content(PureWhite)
        }
    }
}

private fun Modifier.drawClippedFromBottom(fillFraction: Float): Modifier = this.then(
    Modifier.graphicsLayer {
        clip = true
        shape = object : androidx.compose.ui.graphics.Shape {
            override fun createOutline(
                size: androidx.compose.ui.geometry.Size,
                layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                density: androidx.compose.ui.unit.Density
            ): androidx.compose.ui.graphics.Outline {
                val topY = size.height * (1f - fillFraction.coerceIn(0f, 1f))
                return androidx.compose.ui.graphics.Outline.Rectangle(
                    androidx.compose.ui.geometry.Rect(0f, topY, size.width, size.height)
                )
            }
        }
    }
)

/** 3. Mechanical split-flap digit drum rolling each digit vertically on every rep tap. */
@Composable
fun MechanicalDigitDrum(
    number: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val digits = number.toString()
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        digits.forEachIndexed { idx, ch ->
            AnimatedContent(
                targetState = ch,
                transitionSpec = {
                    (slideInVertically(tween(150)) { h -> -h / 2 } + fadeIn(tween(120))) togetherWith
                        (slideOutVertically(tween(150)) { h -> h / 2 } + fadeOut(tween(120)))
                },
                label = "digit_$idx"
            ) { targetCh ->
                Text(text = targetCh.toString(), style = style, color = color)
            }
        }
    }
}

/** 4. Hypnotic breathing pacer circle for TEMPO / BRING SALLY UP / REST modes. */
@Composable
fun BreathingPacerCircle(
    fraction: Float,        // 0f = contracted (down/rest), 1f = expanded (up)
    label: String,
    color: Color = PureBlack,
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val animFrac by animateFloatAsState(
        targetValue = fraction.coerceIn(0.15f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "breathCircle"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = this.size.minDimension / 2f - 4f
            drawCircle(
                color = color.copy(alpha = 0.22f),
                radius = maxR,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = color,
                radius = maxR * animFrac,
                style = Stroke(width = 3.5.dp.toPx())
            )
            drawCircle(
                color = color.copy(alpha = 0.14f),
                radius = maxR * animFrac * 0.65f
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
            color = color
        )
    }
}

/** 5. Screen-edge heartbeat vignette pulsing gently around the whole screen in last 5 seconds. */
@Composable
fun ScreenEdgeHeartbeatPulse(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active) return
    val inf = rememberInfiniteTransition(label = "heartbeat")
    val alpha by inf.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseAlpha"
    )
    val widthDp by inf.animateFloat(
        initialValue = 3f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseWidth"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .border(widthDp.dp, PureBlack.copy(alpha = alpha))
    )
}

/** 6. Optional Hold-to-Finish guard (650ms press-and-hold fill bar so sweaty palms never end a set). */
@Composable
fun HoldToFinishButton(
    text: String,
    holdRequired: Boolean,
    onTriggered: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 54.dp
) {
    var holdProg by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(PureBlack)
            .pointerInput(holdRequired) {
                detectTapGestures(
                    onTap = { if (!holdRequired) onTriggered() },
                    onPress = {
                        if (!holdRequired) return@detectTapGestures
                        val job = scope.launch {
                            val steps = 26
                            for (i in 1..steps) {
                                holdProg = i / steps.toFloat()
                                delay(25)
                            }
                            onTriggered()
                            holdProg = 0f
                        }
                        tryAwaitRelease()
                        job.cancel()
                        holdProg = 0f
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (holdRequired && holdProg > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(holdProg)
                    .height(height)
                    .background(PureWhite.copy(alpha = 0.28f))
            )
        }
        Text(
            text = if (holdRequired) "HOLD • ${text.uppercase()}" else text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite
        )
    }
}

/** 7. Deck of Cards slide-off exit + slight tilt physics while next card scales up sharply underneath. */
@Composable
fun <T> SlidingDeckCardContainer(
    cardKey: Int,
    card: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = cardKey to card,
        transitionSpec = {
            (androidx.compose.animation.scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
            ) + fadeIn(tween(160))) togetherWith
                (androidx.compose.animation.slideOutHorizontally(tween(240)) { w -> w + 120 } + fadeOut(tween(200)))
        },
        modifier = modifier,
        label = "deckSlide"
    ) { (_, currentCard) ->
        Box(modifier = Modifier.fillMaxSize()) {
            content(currentCard)
        }
    }
}

/** 8. Gently pulsing PR / BOSS stamp badge for record-breaking rows in Workout History. */
@Composable
fun PulsingMilestoneStamp(label: String) {
    val inf = rememberInfiniteTransition(label = "stampPulse")
    val alpha by inf.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "stampAlpha"
    )
    Box(
        modifier = Modifier
            .background(PureBlack.copy(alpha = alpha))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
            color = PureWhite
        )
    }
}
