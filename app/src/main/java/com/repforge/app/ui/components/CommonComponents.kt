package com.repforge.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.LightGrayBox
import com.repforge.app.ui.theme.MidGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray

/** Sharp 0dp brutalist monochrome bordered card matching reference screenshots. */
@Composable
fun SharpCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    borderColor: Color = PureBlack,
    borderWidth: Dp = 1.2.dp,
    backgroundColor: Color = PureWhite,
    contentColor: Color = PureBlack,
    content: @Composable ColumnScope.() -> Unit
) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .then(
                    if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor)
                    else Modifier
                )
                .padding(padding),
            content = content
        )
    }
}

/** Full-width sharp black primary CTA button. */
@Composable
fun SharpPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 54.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(if (enabled) PureBlack else MidGray)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite
        )
    }
}

/** Crisp white outlined button with 1.2dp black border. */
@Composable
fun SharpOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    borderColor: Color = if (enabled) PureBlack else HairlineGray
) {
    Box(
        modifier = modifier
            .height(height)
            .background(PureWhite)
            .border(1.2.dp, borderColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) PureBlack else MidGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Solid black or outlined sharp square tag (e.g. "GOAL", "TODAY", "0%", "+33 XP"). */
@Composable
fun SharpTag(
    text: String,
    inverted: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(if (inverted) PureBlack else PureWhite)
            .border(1.dp, PureBlack)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = if (inverted) PureWhite else PureBlack
        )
    }
}

/** Sharp flat linear progress bar matching reference screens. */
@Composable
fun SharpProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    fillColor: Color = PureBlack,
    trackColor: Color = LightGrayBox,
    bordered: Boolean = false
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(trackColor)
            .then(if (bordered) Modifier.border(1.dp, PureBlack) else Modifier)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(height)
                    .background(fillColor)
            )
        }
    }
}

/** Centered uppercase top header bar with optional trailing icons and bottom hairline. */
@Composable
fun MonoTopBar(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PureWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
            )
            if (trailing != null) {
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    trailing()
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = HairlineGray)
    }
}

/** Collapsible section header matching reference "FORM LIBRARY / SHOW MORE" style. */
@Composable
fun CollapsibleSectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(PureWhite)
                .border(1.2.dp, PureBlack),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PureBlack, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title.uppercase(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextGray)
        }
        Text(
            text = if (expanded) "SHOW LESS" else "SHOW MORE",
            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
            color = PureBlack
        )
    }
}

@Composable
fun MonoEmptyBox(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    SharpCard(backgroundColor = SoftGrayBg, borderColor = HairlineGray) {
        Text(title.uppercase(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
        Spacer(modifier = Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextGray)
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(12.dp))
            SharpPrimaryButton(text = actionLabel, onClick = onAction, height = 46.dp)
        }
    }
}

@Composable
fun SharpToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String = "Toggle",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(52.dp)
            .height(28.dp)
            .background(if (checked) PureBlack else PureWhite)
            .border(1.5.dp, PureBlack)
            .semantics {
                role = Role.Switch
                contentDescription = label
                stateDescription = if (checked) "On" else "Off"
            }
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .background(if (checked) PureWhite else PureBlack)
        )
    }
}

@Composable
fun MonoDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = HairlineGray)
}

fun formatDuration(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

/** Formats 24-hour (0..23, 0..59) time as crisp 12-hour AM/PM (e.g. "7:00 PM"). */
fun formatTime12Hour(hour24: Int, minute: Int): String {
    val h = ((hour24 % 24) + 24) % 24
    val m = ((minute % 60) + 60) % 60
    val period = if (h < 12) "AM" else "PM"
    val h12 = when {
        h == 0 -> 12
        h > 12 -> h - 12
        else -> h
    }
    return "%d:%02d %s".format(h12, m, period)
}
