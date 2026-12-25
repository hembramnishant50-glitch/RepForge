package com.repforge.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite

@Composable
fun PushUpIconBox(
    exerciseId: String = "standard_pushup",
    size: Dp = 44.dp,
    inverted: Boolean = false,
    bordered: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bg = if (inverted) PureBlack else PureWhite
    val fg = if (inverted) PureWhite else PureBlack
    Box(
        modifier = modifier
            .size(size)
            .background(bg)
            .then(if (bordered) Modifier.border(1.2.dp, PureBlack) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            drawPushUpPose(
                isKnee = exerciseId == "knee_pushup",
                phase = 0.25f,
                inkColor = fg,
                strokeScale = 1.0f,
                showFloor = false
            )
        }
    }
}

@Composable
fun PushUpAnimationView(
    exerciseId: String = "standard_pushup",
    modifier: Modifier = Modifier,
    inkColor: Color = PureBlack
) {
    val transition = rememberInfiniteTransition(label = "pushup_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pushup_phase"
    )
    Canvas(modifier = modifier) {
        val box = size.minDimension
        withTransform({
            translate((size.width - box) / 2f, (size.height - box) / 2f)
        }) {
            drawPushUpPose(
                isKnee = exerciseId == "knee_pushup",
                phase = phase,
                inkColor = inkColor,
                strokeScale = 1.1f,
                showFloor = true,
                viewport = box
            )
        }
    }
}

fun DrawScope.drawPushUpPose(
    isKnee: Boolean = false,
    phase: Float,
    inkColor: Color = PureBlack,
    strokeScale: Float = 1f,
    showFloor: Boolean = true,
    viewport: Float = size.minDimension
) {
    val w = viewport
    val h = viewport
    val lineW = (w * 0.065f * strokeScale).coerceIn(2.2f, 16f)
    val headR = (w * 0.072f * strokeScale).coerceIn(2.5f, 18f)
    val floorY = h * 0.78f

    if (showFloor) {
        drawLine(
            color = inkColor.copy(alpha = 0.35f),
            start = Offset(w * 0.08f, floorY),
            end = Offset(w * 0.92f, floorY),
            strokeWidth = (lineW * 0.25f).coerceAtLeast(1.5f)
        )
    }

    if (isKnee) {
        val foot = Offset(w * 0.16f, floorY - h * 0.09f)
        val knee = Offset(w * 0.30f, floorY - lineW * 0.35f)
        val hand = Offset(w * 0.72f, floorY - lineW * 0.35f)
        val shoulder = Offset(w * 0.67f, h * (0.48f + 0.18f * phase))
        val hip = Offset((knee.x + shoulder.x) * 0.48f, (knee.y + shoulder.y) * 0.50f)
        val elbow = Offset(hand.x - w * (0.04f + 0.07f * phase), (hand.y + shoulder.y) * 0.50f)
        val head = Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.055f)
        drawLine(inkColor, foot, knee, lineW, StrokeCap.Square)
        drawLine(inkColor, knee, hip, lineW, StrokeCap.Square)
        drawLine(inkColor, hip, shoulder, lineW, StrokeCap.Square)
        drawLine(inkColor, shoulder, elbow, lineW, StrokeCap.Square)
        drawLine(inkColor, elbow, hand, lineW, StrokeCap.Square)
        drawCircle(inkColor, headR, head)
    } else {
        val foot = Offset(w * 0.16f, floorY - lineW * 0.35f)
        val hand = Offset(w * 0.72f, floorY - lineW * 0.35f)
        val shoulder = Offset(w * 0.68f, h * (0.45f + 0.20f * phase))
        val hip = Offset(
            foot.x + (shoulder.x - foot.x) * 0.50f,
            foot.y + (shoulder.y - foot.y) * 0.50f - h * 0.01f
        )
        val elbow = Offset(
            (shoulder.x + hand.x) * 0.5f - w * (0.08f * phase),
            (shoulder.y + hand.y) * 0.5f
        )
        val head = Offset(shoulder.x + w * 0.10f, shoulder.y - h * 0.055f)
        drawLine(inkColor, foot, hip, lineW, StrokeCap.Square)
        drawLine(inkColor, hip, shoulder, lineW, StrokeCap.Square)
        drawLine(inkColor, shoulder, elbow, lineW, StrokeCap.Square)
        drawLine(inkColor, elbow, hand, lineW, StrokeCap.Square)
        drawCircle(inkColor, headR, head)
    }
}

@Composable
fun RepForgeSquareLogo(
    size: Dp = 72.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .background(PureWhite)
            .border(3.dp, PureBlack),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.75f)) {
            drawPushUpPose(isKnee = false, phase = 0.25f, inkColor = PureBlack, strokeScale = 1.05f, showFloor = true)
        }
    }
}
