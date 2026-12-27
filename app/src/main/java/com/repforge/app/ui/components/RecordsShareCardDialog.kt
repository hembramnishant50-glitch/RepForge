package com.repforge.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repforge.app.share.RecordsCardData
import com.repforge.app.share.RecordsPosterGenerator
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray
import java.util.Locale

/**
 * Full live B&W Personal Records Share Card preview dialog with 1-tap PNG share to friends.
 */
@Composable
fun PersonalRecordsShareDialog(
    state: MainUiState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val data = remember(state) { RecordsCardData.fromState(state) }
    var shareError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "SHARE PERSONAL RECORDS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp
                )
                TopBarSquareIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    onClick = onDismiss
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Neo-Swiss Card Preview
                SwissPanel(shadowOffset = 3.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureBlack)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "REPFORGE • PERSONAL RECORDS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            color = PureWhite
                        )
                        PushupBrandEmblem(modifier = Modifier.size(20.dp), color = PureWhite)
                    }

                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text(
                            data.displayName.uppercase(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "LVL ${data.level} • ${data.rankTitle} • ${data.dateLabel}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = TextGray
                        )
                    }
                    MonoDivider(thickness = 1.5.dp)

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(SoftGrayBg)) {
                        RecordCell("BEST SET PR", "${data.bestSingleSet}", "UNBROKEN REPS", big = true, modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        RecordCell("LIFETIME REPS", String.format(Locale.US, "%,d", data.lifetimeReps), "TOTAL LOGGED", big = true, modifier = Modifier.weight(1f))
                    }
                    MonoDivider(thickness = 1.5.dp)

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        RecordCell("CURRENT STREAK", "${data.currentStreak}D", "ACTIVE", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        RecordCell("LONGEST STREAK", "${data.longestStreak}D", "ALL-TIME BEST", modifier = Modifier.weight(1f))
                    }
                    MonoDivider(thickness = 1.5.dp)

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        RecordCell("BEST DAY", "${data.bestDayReps}", data.bestDayDateLabel, modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        RecordCell("WORKOUTS", "${data.totalWorkouts}", "${data.consistencyPercent}% CONSIST.", modifier = Modifier.weight(1f))
                    }
                    MonoDivider(thickness = 1.5.dp)

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(SoftGrayBg)) {
                        RecordCell("AMRAP 1M", if (data.bestAmrap60 > 0) "${data.bestAmrap60}" else "—", "60S", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        RecordCell("AMRAP 2M", if (data.bestAmrap120 > 0) "${data.bestAmrap120}" else "—", "120S", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        RecordCell("AMRAP 3M", if (data.bestAmrap180 > 0) "${data.bestAmrap180}" else "—", "180S", modifier = Modifier.weight(1f))
                    }
                    MonoDivider(thickness = 1.5.dp)

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        RecordCell("BEST DECK", data.formatDeckTime(), "30-DAY: ${data.completed30Days}/30", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        RecordCell("BADGES", "${data.unlockedBadges}/${data.totalBadges}", "EARNED", modifier = Modifier.weight(1f))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureBlack)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "100% OFFLINE • PUSH-UP CHALLENGE",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            color = PureWhite
                        )
                    }
                }

                if (shareError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftGrayBg)
                            .border(1.dp, PureBlack)
                            .padding(10.dp)
                    ) {
                        Text(shareError!!, fontSize = 11.sp, color = PureBlack)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(PureBlack)
                    .clickable {
                        shareError = null
                        val res = RecordsPosterGenerator.generateAndShare(context, data)
                        res.onFailure {
                            shareError = "Could not share card: ${it.message ?: "unknown error"}"
                        }
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "SHARE PR CARD WITH FRIENDS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.4.sp,
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun RecordCell(
    title: String,
    value: String,
    sub: String,
    big: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            title,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            color = TextGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            value,
            fontSize = if (big) 24.sp else 16.sp,
            fontWeight = FontWeight.Black,
            color = PureBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            sub,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            color = TextGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
