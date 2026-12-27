package com.repforge.app.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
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
import androidx.compose.ui.unit.sp
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.LightGrayBox
import com.repforge.app.ui.theme.MidGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray

/**
 * Draws a crisp, zero-blur brutalist offset drop shadow matching the Neo-Swiss redesign
 * (`shadow-[2px_2px_0px_#000]`).
 */
fun Modifier.brutalistShadow(
    offset: Dp = 2.dp,
    color: Color = PureBlack
): Modifier = drawBehind {
    val px = offset.toPx()
    drawRect(
        color = color,
        topLeft = Offset(px, px),
        size = Size(size.width, size.height)
    )
}

/** Sharp 0dp brutalist monochrome bordered card with hard offset shadow. */
@Composable
fun SharpCard(
    modifier: Modifier = Modifier,
    padding: Dp = 14.dp,
    borderColor: Color = PureBlack,
    borderWidth: Dp = 2.dp,
    backgroundColor: Color = PureWhite,
    contentColor: Color = PureBlack,
    shadowOffset: Dp = 2.dp,
    shadowColor: Color = if (backgroundColor == PureBlack) Color(0xFF555555) else PureBlack,
    content: @Composable ColumnScope.() -> Unit
) {
    val useShadow = shadowOffset > 0.dp && borderWidth > 0.dp && borderColor != HairlineGray
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .then(if (useShadow) Modifier.brutalistShadow(shadowOffset, shadowColor) else Modifier)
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

/** Zero-padding Swiss container card with 2dp border and hard offset shadow for multi-band layouts. */
@Composable
fun SwissPanel(
    modifier: Modifier = Modifier,
    borderWidth: Dp = 2.dp,
    borderColor: Color = PureBlack,
    backgroundColor: Color = PureWhite,
    shadowOffset: Dp = 2.dp,
    shadowColor: Color = if (backgroundColor == PureBlack) Color(0xFF555555) else PureBlack,
    content: @Composable ColumnScope.() -> Unit
) {
    SharpCard(
        modifier = modifier,
        padding = 0.dp,
        borderWidth = borderWidth,
        borderColor = borderColor,
        backgroundColor = backgroundColor,
        contentColor = if (backgroundColor == PureBlack) PureWhite else PureBlack,
        shadowOffset = shadowOffset,
        shadowColor = shadowColor,
        content = content
    )
}

/** Full-width sharp black primary CTA button. */
@Composable
fun SharpPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    inverted: Boolean = false
) {
    val bg = when {
        !enabled -> MidGray
        inverted -> PureWhite
        else -> PureBlack
    }
    val fg = when {
        !enabled -> PureWhite
        inverted -> PureBlack
        else -> PureWhite
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(bg)
            .then(if (inverted) Modifier.border(1.5.dp, PureBlack) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.4.sp,
                fontSize = 11.5.sp
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Crisp white outlined button with 1.5dp black border. */
@Composable
fun SharpOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 42.dp,
    borderColor: Color = if (enabled) PureBlack else HairlineGray
) {
    Box(
        modifier = modifier
            .height(height)
            .background(PureWhite)
            .border(1.5.dp, borderColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.9.sp
            ),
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
    modifier: Modifier = Modifier,
    borderColor: Color = PureBlack
) {
    Box(
        modifier = modifier
            .background(if (inverted) PureBlack else PureWhite)
            .border(1.dp, borderColor)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.9.sp,
                fontFeatureSettings = "tnum"
            ),
            color = if (inverted) PureWhite else PureBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Sharp flat linear progress bar matching reference screens. */
@Composable
fun SharpProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    fillColor: Color = PureBlack,
    trackColor: Color = SoftGrayBg,
    bordered: Boolean = true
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

/** Signature Neo-Swiss diagonal-hatched progress bar. */
@Composable
fun SwissHatchProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .border(1.dp, PureBlack)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(color = SoftGrayBg)
            clipRect {
                val step = 5.dp.toPx()
                val strokeW = 1.dp.toPx()
                var x = -size.height
                while (x < size.width + size.height) {
                    drawLine(
                        color = HairlineGray,
                        start = Offset(x, size.height),
                        end = Offset(x + size.height, 0f),
                        strokeWidth = strokeW
                    )
                    x += step
                }
            }
            if (clamped > 0f) {
                drawRect(
                    color = PureBlack,
                    topLeft = Offset.Zero,
                    size = Size(size.width * clamped, size.height)
                )
            }
        }
    }
}

/** Segmented Swiss tab strip with crisp 1.5dp black vertical dividers. */
@Composable
fun SwissSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .border(1.5.dp, PureBlack)
    ) {
        tabs.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            if (idx > 0) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(height)
                        .background(PureBlack)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(height)
                    .background(if (selected) PureBlack else PureWhite)
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.uppercase(),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.7.sp,
                    color = if (selected) PureWhite else PureBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Custom monochrome push-up brand emblem matching the redesign SVG. */
@Composable
fun PushupBrandEmblem(
    modifier: Modifier = Modifier,
    color: Color = PureBlack
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val sx = size.width / 48f
        val sy = size.height / 48f
        drawLine(
            color = color,
            start = Offset(6f * sx, 36f * sy),
            end = Offset(42f * sx, 36f * sy),
            strokeWidth = 2.5f * sx,
            cap = StrokeCap.Square
        )
        drawLine(
            color = color,
            start = Offset(10f * sx, 34f * sy),
            end = Offset(32f * sx, 18f * sy),
            strokeWidth = 3.6f * sx,
            cap = StrokeCap.Square
        )
        drawLine(
            color = color,
            start = Offset(31f * sx, 19f * sy),
            end = Offset(33f * sx, 35f * sy),
            strokeWidth = 3.2f * sx,
            cap = StrokeCap.Square
        )
        drawCircle(
            color = color,
            radius = 3.6f * sx,
            center = Offset(38f * sx, 14f * sy)
        )
    }
}

/**
 * Neo-Swiss top bar with push-up emblem + REPFORGE wordmark badge on the left,
 * centered uppercase screen title, and crisp trailing slot on the right.
 */
@Composable
fun MonoTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showBrandLeft: Boolean = true,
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
                .height(56.dp)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showBrandLeft) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PushupBrandEmblem(modifier = Modifier.size(22.dp))
                    Box(
                        modifier = Modifier
                            .border(1.dp, PureBlack)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "REPFORGE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            color = PureBlack,
                            maxLines = 1
                        )
                    }
                }
            }
            Text(
                text = title.uppercase(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.2.sp,
                color = PureBlack,
                maxLines = 1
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
        HorizontalDivider(thickness = 2.dp, color = PureBlack)
    }
}

/** Crisp 32dp sharp-bordered icon button for the top header bar. */
@Composable
fun TopBarSquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .border(1.5.dp, PureBlack)
            .background(PureWhite)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = PureBlack, modifier = Modifier.size(18.dp))
    }
}

/** Collapsible section header matching Neo-Swiss card bar styling. */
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
                .size(38.dp)
                .background(PureWhite)
                .border(1.5.dp, PureBlack),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PureBlack, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.3.sp,
                color = PureBlack
            )
            Text(subtitle, fontSize = 11.sp, color = TextGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            text = if (expanded) "SHOW LESS" else "SHOW MORE",
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            textDecoration = TextDecoration.Underline,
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
    SharpCard(backgroundColor = SoftGrayBg, borderColor = PureBlack, borderWidth = 1.5.dp, shadowOffset = 0.dp) {
        Text(title.uppercase(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
        Spacer(modifier = Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextGray)
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(12.dp))
            SharpPrimaryButton(text = actionLabel, onClick = onAction, height = 44.dp)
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
            .width(46.dp)
            .height(24.dp)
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
                .size(16.dp)
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .background(if (checked) PureWhite else PureBlack)
        )
    }
}

@Composable
fun MonoDivider(modifier: Modifier = Modifier, thickness: Dp = 1.5.dp, color: Color = PureBlack) {
    HorizontalDivider(modifier = modifier, thickness = thickness, color = color)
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
