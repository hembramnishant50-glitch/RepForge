package com.repforge.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.repforge.app.ui.theme.TextGray

/**
 * Pure B&W sharp square 12-week heatmap matching the reference "LAST 12 WEEKS" layout
 * with S/M/T/W/T/F/S rows and W1..W12 columns.
 */
@Composable
fun MonoCalendarHeatmap(
    cells: List<DayHeatmapCell>,
    selectedEpochDay: Long?,
    onSelectDay: (DayHeatmapCell) -> Unit,
    modifier: Modifier = Modifier
) {
    val columns = cells.chunked(7)
    val dayLabels = listOf("S", "M", "T", "W", "T", "F", "S")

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
                columns.forEach { week ->
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        week.forEach { cell ->
                            val bg = when (cell.level) {
                                0 -> LightGrayBox
                                1 -> Color(0xFFB5B5B5)
                                2 -> Color(0xFF7A7A7A)
                                3 -> Color(0xFF3A3A3A)
                                else -> PureBlack
                            }
                            val isSelected = selectedEpochDay == cell.epochDay
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(bg)
                                    .clickable { onSelectDay(cell) }
                                    .then(
                                        if (isSelected) Modifier.background(PureBlack)
                                        else Modifier
                                    )
                            )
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
 * Pure black flat-bar progression chart matching reference "PROGRESSION" screen.
 */
@Composable
fun MonoBarChart(
    points: List<ChartBarPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 156.dp
) {
    val maxVal = (points.maxOfOrNull { it.value } ?: 0).coerceAtLeast(1)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            if (points.isEmpty()) return@Canvas
            val count = points.size
            val gap = size.width * 0.045f
            val barW = ((size.width - gap * (count + 1)) / count).coerceAtLeast(12f)
            val usableH = size.height - 6f

            // Baseline rule
            drawLine(HairlineGray, Offset(0f, usableH), Offset(size.width, usableH), strokeWidth = 2f)

            points.forEachIndexed { idx, pt ->
                val x = gap + idx * (barW + gap)
                if (pt.value > 0) {
                    val h = ((pt.value.toFloat() / maxVal.toFloat()) * usableH).coerceAtLeast(10f)
                    drawRect(
                        color = PureBlack,
                        topLeft = Offset(x, usableH - h),
                        size = Size(barW, h)
                    )
                } else {
                    drawRect(
                        color = LightGrayBox,
                        topLeft = Offset(x, usableH - 6f),
                        size = Size(barW, 6f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (pt.value > 0) {
                        Text(
                            text = "${pt.value}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = PureBlack
                        )
                    }
                    Text(
                        text = pt.label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (pt.value > 0) PureBlack else MidGray,
                        textAlign = TextAlign.Center
                    )
                }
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
