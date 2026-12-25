package com.repforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.ui.components.MonoTopBar
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray

@Composable
fun ChallengesScreen(
    state: MainUiState,
    onStartDaily: () -> Unit,
    onStartWeeklyRoute: () -> Unit,
    onStart30Day: (Int) -> Unit,
    onStartGhost: () -> Unit,
    onStartMaxTest: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val next30Day = (1..30).firstOrNull { !state.completed30DaySet.contains(it) } ?: 30
    val target30 = ChallengeCatalog.targetFor30Day(next30Day, state.prefs.maxPushUps)
    val routePct = (state.weeklyRoute.achievedReps.toFloat() / state.weeklyRoute.targetReps.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        MonoTopBar(
            title = "CHALLENGES",
            trailing = {
                IconButton(onClick = onOpenProfile, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = PureBlack)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Daily Push-Up Challenge
            item {
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SharpTag(if (state.dailyChallengeDoneToday) "DAILY • DONE" else "DAILY CHALLENGE")
                        SharpTag("+${state.dailyChallenge.bonusXp} XP", inverted = false)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(state.dailyChallenge.title.uppercase(), style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(state.dailyChallenge.description, style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.dailyChallenge.sets.forEachIndexed { idx, s ->
                            SharpCard(modifier = Modifier.weight(1f), padding = 10.dp) {
                                Text("${s.target}", style = MaterialTheme.typography.titleLarge)
                                Text("Set ${idx + 1}", style = MaterialTheme.typography.labelSmall, color = TextGray)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpPrimaryButton(
                        text = if (state.dailyChallengeDoneToday) "Replay Challenge" else "Start Daily (${state.dailyChallenge.totalReps} reps)",
                        onClick = onStartDaily
                    )
                }
            }

            // Weekly Push-Up Route (matching reference "Coastal Route")
            item {
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("THIS WEEK'S ROUTE", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        Text("1/1 ACTIVE", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(state.weeklyRoute.title.uppercase(), style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(state.weeklyRoute.description, style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpProgressBar(progress = routePct, height = 7.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "${state.weeklyRoute.achievedReps} / ${state.weeklyRoute.targetReps} reps",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpOutlinedButton(
                        text = "ADD ROUTE SET",
                        onClick = onStartWeeklyRoute,
                        modifier = Modifier.fillMaxWidth(),
                        height = 46.dp
                    )
                }
            }

            // 30-Day Push-Up Challenge Grid
            item {
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("30-DAY PUSH-UP CHALLENGE", style = MaterialTheme.typography.titleLarge)
                            Text("Day $next30Day target: $target30 reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        }
                        SharpTag("${state.completed30DaySet.size}/30")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        (1..30).toList().chunked(6).forEach { rowDays ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                rowDays.forEach { d ->
                                    val done = state.completed30DaySet.contains(d)
                                    val isNext = d == next30Day && !done
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .background(if (done) PureBlack else if (isNext) SoftGrayBg else PureWhite)
                                            .border(
                                                if (isNext) 2.dp else 1.dp,
                                                if (done || isNext) PureBlack else HairlineGray
                                            )
                                            .clickable { onStart30Day(d) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "$d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (done) PureWhite else PureBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpPrimaryButton(
                        text = if (state.completed30DaySet.size >= 30) "30-Day Complete!" else "Start Day $next30Day ($target30 reps)",
                        enabled = state.completed30DaySet.size < 30,
                        onClick = { onStart30Day(next30Day) }
                    )
                }
            }

            // Ghost Mode & Max Test
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SharpCard(modifier = Modifier.weight(1f), padding = 14.dp) {
                        SharpTag("GHOST MODE", inverted = false)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("BEAT YOUR BEST", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Pace vs ${state.bestSingleSet} reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpPrimaryButton("RACE", onStartGhost, height = 44.dp)
                    }
                    SharpCard(modifier = Modifier.weight(1f), padding = 14.dp) {
                        SharpTag("MAX TEST", inverted = false)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("TEST TO FAILURE", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Record: ${state.bestSingleSet} reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpOutlinedButton("START", onStartMaxTest, Modifier.fillMaxWidth(), height = 44.dp)
                    }
                }
            }

            // Badges summary
            item {
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("BADGES", style = MaterialTheme.typography.titleLarge)
                        Text("${state.unlockedBadges.size} / ${BadgeId.entries.size}", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    BadgeId.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { badge ->
                                val unlocked = state.unlockedBadges.contains(badge)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (unlocked) PureBlack else SoftGrayBg)
                                        .border(1.dp, if (unlocked) PureBlack else HairlineGray)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        badge.title.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) PureWhite else PureBlack
                                    )
                                    Text(
                                        badge.requirementLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (unlocked) PureWhite.copy(alpha = 0.75f) else TextGray
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
