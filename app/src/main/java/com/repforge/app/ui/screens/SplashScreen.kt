package com.repforge.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.ui.components.RepForgeSquareLogo
import com.repforge.app.ui.components.drawPushUpPose
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.TextGray
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val phase = remember { Animatable(0f) }
    var showLogo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        phase.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        phase.animateTo(0f, tween(420, easing = FastOutSlowInEasing))
        phase.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        phase.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
        showLogo = true
        delay(800)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        if (!showLogo) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    drawPushUpPose(isKnee = false, phase = phase.value, inkColor = PureBlack, strokeScale = 1.15f)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "100 PUSH-UPS",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                    color = PureBlack
                )
            }
        }
        AnimatedVisibility(visible = showLogo, enter = fadeIn(tween(300))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RepForgeSquareLogo(size = 96.dp)
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "REPFORGE",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 5.sp,
                    color = PureBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "PUSH-UP CHALLENGE • 100% OFFLINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGray
                )
            }
        }
    }
}
