package com.repforge.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.domain.model.ChartBarPoint
import com.repforge.app.domain.model.DayHeatmapCell
import com.repforge.app.domain.model.TrendPoint
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.LightGrayBox
import com.repforge.app.ui.theme.MidGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.TextGray
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Pure B&W sharp square 12-week heatmap aligned to real calendar Sun–Sat rows.
 * Future days after today in the final column render blank so today sits on its true weekday row.
 */
@Composable
fun MonoCalendarHeatmap(
    cells: List<DayHeatmapCell>,
    selectedEpochDay: Long?,
    onSelectDay: (DayHeatmapCell) -> Unit,
    freezeUsedDays: Set<Long> = emptySet(),
    restDays: Set<Long> = emptySet(),
    modifier: Modifier = Modifier
) {
    val dayLabels = listOf("S", "M", "T", "W", "T", "F", "S")
    val a11yFmt = DateTimeFormatter.ofPattern("MMM d")
    val firstCell = cells.firstOrNull()
    val leadingBlanks = if (firstCell != null) {
        val iso = LocalDate.ofEpochDay(firstCell.epochDay).dayOfWeek.value // Mon=1..Sun=7
        iso % 7 // Sun=0, Mon=1, ..., Sat=6
    } else 0
    val padded: List<DayHeatmapCell?> = List(leadingBlanks) { null } + cells
    val trailingBlanks = (7 - (padded.size % 7)) % 7
    val fullPadded = padded + List(trailingBlanks) { null }
    val columns = fullPadded.chunked(7).takeLast(12)
    // Wave reveal left-to-right (~450ms total)
    val waveProgress = remember { Animatable(0f) }
    LaunchedEffect(columns.size) {
        waveProgress.snapTo(0f)
        waveProgress.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                dayLabels.forEach { d ->
                    Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                        Text(d, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextGray)
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                columns.forEachIndexed { colIdx, week ->
                    val colStart = colIdx.toFloat() / columns.size.coerceAtLeast(1)
                    val colAlpha = ((waveProgress.value - colStart * 0.72f) / 0.28f).coerceIn(0f, 1f)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.graphicsLayer {
                            alpha = colAlpha
                            scaleY = 0.85f + 0.15f * colAlpha
                        }
                    ) {
                        week.forEach { cell ->
                            if (cell == null) {
                                Box(modifier = Modifier.size(16.dp))
                            } else {
                                val isFreeze = freezeUsedDays.contains(cell.epochDay) && cell.totalVolume == 0
                                val isRest = restDays.contains(cell.epochDay) && cell.totalVolume == 0
                                val bg = when {
                                    isFreeze -> PureWhite
                                    cell.level == 0 -> LightGrayBox
                                    cell.level == 1 -> Color(0xFFB5B5B5)
                                    cell.level == 2 -> Color(0xFF7A7A7A)
                                    cell.level == 3 -> Color(0xFF3A3A3A)
                                    else -> PureBlack
                                }
                                val isSelected = selectedEpochDay == cell.epochDay
                                val dateStr = LocalDate.ofEpochDay(cell.epochDay).format(a11yFmt)
                                val desc = when {
                                    isFreeze -> "$dateStr: Freeze token used, streak protected"
                                    isRest -> "$dateStr: Scheduled rest day"
                                    else -> "$dateStr: ${cell.totalVolume} push-ups"
                                }
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(bg)
                                        .then(
                                            if (isSelected || isFreeze) Modifier.border(1.2.dp, PureBlack)
                                            else Modifier
                                        )
                                        .semantics { contentDescription = desc }
                                        .clickable { onSelectDay(cell) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isFreeze) {
                                        Text("F", fontSize = 8.sp, fontWeight = FontWeight.Black, color = PureBlack)
                                    } else if (isRest) {
                                        Box(modifier = Modifier.size(3.dp).background(MidGray))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.width(20.dp))
            columns.indices.forEach { idx ->
                Text(
                    text = "W${idx + 1}",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextGray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Pure black flat-bar progression chart with numeric values crisp ABOVE each bar.
 */
@Composable
fun MonoBarChart(
    points: List<ChartBarPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 148.dp
) {
    val maxVal = (points.maxOfOrNull { it.value } ?: 0).coerceAtLeast(1)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            points.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (pt.value > 0) {
                        Text(
                            text = "${pt.value}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = PureBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val barFraction = (pt.value.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height((height - 22.dp) * barFraction)
                                .background(PureBlack)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(4.dp)
                                .background(LightGrayBox)
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HairlineGray)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (pt.value > 0) PureBlack else MidGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Crisp monochrome personal-best line chart. */
@Composable
fun MonoTrendLine(
    points: List<TrendPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 110.dp
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height),
            contentAlignment = Alignment.Center
        ) {
            Text("Log push-up sets to track your max trend.", style = MaterialTheme.typography.bodyMedium, color = TextGray)
        }
        return
    }
    if (points.size == 1) {
        val pt = points.first()
        Column(
            modifier = modifier.fillMaxWidth().height(height),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
                val cy = size.height / 2f
                drawLine(HairlineGray, Offset(0f, cy), Offset(size.width, cy), 2f)
                drawRect(PureBlack, topLeft = Offset(size.width / 2f - 7f, cy - 7f), size = Size(14f, 14f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("${pt.label}: ${pt.value} reps  •  Log 2+ days to draw your curve", style = MaterialTheme.typography.labelSmall, color = TextGray)
        }
        return
    }
    val minV = (points.minOf { it.value } - 2).coerceAtLeast(0)
    val maxV = (points.maxOf { it.value } + 2).coerceAtLeast(minV + 4)
    val span = (maxV - minV).toFloat()

    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        drawLine(HairlineGray, Offset(0f, size.height * 0.2f), Offset(size.width, size.height * 0.2f), 1.5f)
        drawLine(HairlineGray, Offset(0f, size.height * 0.8f), Offset(size.width, size.height * 0.8f), 1.5f)
        val pad = 16f
        val usableW = (size.width - pad * 2).coerceAtLeast(1f)
        val usableH = size.height * 0.6f
        val coords = points.mapIndexed { idx, p ->
            val x = if (points.size == 1) size.width / 2f else pad + usableW * (idx.toFloat() / (points.size - 1))
            val y = size.height * 0.8f - usableH * ((p.value - minV) / span)
            Offset(x, y)
        }
        if (coords.size >= 2) {
            val path = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
            }
            drawPath(path, PureBlack, style = Stroke(width = 4.5f))
        }
        coords.forEach { c ->
            drawRect(PureBlack, topLeft = Offset(c.x - 6f, c.y - 6f), size = Size(12f, 12f))
        }
    }
}
