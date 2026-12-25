package com.repforge.app.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.repforge.app.domain.engine.PlanProgressionEngine
import com.repforge.app.domain.model.OnboardingAssessment
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.PushUpAnimationView
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray

@Composable
fun OnboardingScreen(onComplete: (OnboardingAssessment) -> Unit) {
    var step by remember { mutableIntStateOf(0) } // 0=Safety, 1=Max Push-Ups & Days, 2=Plan Preview
    var safetyAccepted by remember { mutableStateOf(false) }
    var maxPushUps by remember { mutableIntStateOf(10) }
    var daysPerWeek by remember { mutableIntStateOf(4) }
    var reminderEnabled by remember { mutableStateOf(true) }
    var reminderHour by remember { mutableIntStateOf(19) }
    var reminderMinute by remember { mutableIntStateOf(0) }
    var showGuidedTest by remember { mutableStateOf(false) }

    val assessment = OnboardingAssessment(
        maxPushUps = maxPushUps,
        daysPerWeek = daysPerWeek,
        reminderEnabled = reminderEnabled,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Sharp top step bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 0) {
                IconButton(onClick = { step -= 1 }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureBlack)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("STEP ${step + 1} OF 3", style = MaterialTheme.typography.labelSmall, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                SharpProgressBar(progress = (step + 1) / 3f, height = 5.dp)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        AnimatedContent(targetState = step, modifier = Modifier.weight(1f), label = "onb") { s ->
            when (s) {
                0 -> SafetyNoticeStep(
                    accepted = safetyAccepted,
                    onToggle = { safetyAccepted = it },
                    onNext = { step = 1 }
                )
                1 -> PushUpAssessmentStep(
                    maxPushUps = maxPushUps,
                    daysPerWeek = daysPerWeek,
                    reminderEnabled = reminderEnabled,
                    reminderHour = reminderHour,
                    reminderMinute = reminderMinute,
                    onMaxChange = { maxPushUps = it },
                    onDaysChange = { daysPerWeek = it },
                    onReminderToggle = { reminderEnabled = it },
                    onHourChange = { reminderHour = it },
                    onMinuteChange = { reminderMinute = it },
                    onOpenTest = { showGuidedTest = true },
                    onNext = { step = 2 }
                )
                else -> GeneratedPlanPreviewStep(
                    assessment = assessment,
                    onStart = { onComplete(assessment) }
                )
            }
        }
    }

    if (showGuidedTest) {
        GuidedPushUpTestDialog(
            onDismiss = { showGuidedTest = false },
            onSave = { count ->
                maxPushUps = count
                showGuidedTest = false
            }
        )
    }
}

@Composable
private fun SafetyNoticeStep(accepted: Boolean, onToggle: (Boolean) -> Unit, onNext: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SharpTag("SAFETY FIRST")
            Text("BEFORE YOU START", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Read and confirm these rules before starting your 100 push-ups challenge.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextGray
            )

            SharpCard {
                Text("01 / WARM UP", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Loosen wrists, shoulders, and chest for 2–3 minutes before hard sets.", style = MaterialTheme.typography.bodyMedium, color = TextGray)
            }
            SharpCard {
                Text("02 / STOP ON WARNING SIGNS", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Stop immediately if you feel pain, dizziness, or chest discomfort.", style = MaterialTheme.typography.bodyMedium, color = TextGray)
            }
            SharpCard {
                Text("03 / HEALTH CONDITIONS", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Consult a doctor first if you have an injury or medical condition.", style = MaterialTheme.typography.bodyMedium, color = TextGray)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (accepted) SoftGrayBg else PureWhite)
                    .border(1.5.dp, PureBlack)
                    .clickable { onToggle(!accepted) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(if (accepted) PureBlack else PureWhite)
                        .border(1.5.dp, PureBlack),
                    contentAlignment = Alignment.Center
                ) {
                    if (accepted) Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "I understand and agree to train safely.",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        SharpPrimaryButton("I Understand & Continue", enabled = accepted, onClick = onNext)
    }
}

@Composable
private fun PushUpAssessmentStep(
    maxPushUps: Int,
    daysPerWeek: Int,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onMaxChange: (Int) -> Unit,
    onDaysChange: (Int) -> Unit,
    onReminderToggle: (Boolean) -> Unit,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onOpenTest: () -> Unit,
    onNext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SharpTag("PUSH-UP BASELINE")
            Text("MAX PUSH-UPS", style = MaterialTheme.typography.headlineLarge)
            Text(
                "How many clean push-ups can you do in one unbroken set? 0 is totally fine — we'll start small and build up.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray
            )

            SharpCard(padding = 20.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .border(1.5.dp, PureBlack)
                            .clickable { onMaxChange((maxPushUps - 1).coerceAtLeast(0)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = PureBlack)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$maxPushUps", style = MaterialTheme.typography.displayLarge)
                        Text("REPS", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(PureBlack)
                            .clickable { onMaxChange((maxPushUps + 1).coerceAtMost(200)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = PureWhite)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenTest)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "NOT SURE? RUN GUIDED MAX TEST",
                        style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline)
                    )
                }
            }

            SharpCard {
                Text("TRAINING DAYS / WEEK", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (2..6).forEach { d ->
                        val selected = d == daysPerWeek
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (selected) PureBlack else PureWhite)
                                .border(1.2.dp, PureBlack)
                                .clickable { onDaysChange(d) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$d",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = if (selected) PureWhite else PureBlack
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "${7 - daysPerWeek} rest days per week preserve your streak automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray
                )
            }

            SharpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("DAILY REMINDER", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "%02d:%02d local time".format(reminderHour, reminderMinute),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextGray
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = onReminderToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = PureBlack,
                            uncheckedThumbColor = PureBlack,
                            uncheckedTrackColor = PureWhite
                        )
                    )
                }
                if (reminderEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SharpOutlinedButton("-1 HR", { onHourChange((reminderHour + 23) % 24) }, Modifier.weight(1f))
                        SharpOutlinedButton("+1 HR", { onHourChange((reminderHour + 1) % 24) }, Modifier.weight(1f))
                        SharpOutlinedButton("+15M", { onMinuteChange((reminderMinute + 15) % 60) }, Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        SharpPrimaryButton("Build My 100 Push-Up Plan", onClick = onNext)
    }
}

@Composable
private fun GeneratedPlanPreviewStep(assessment: OnboardingAssessment, onStart: () -> Unit) {
    val startLevel = remember(assessment) { PlanProgressionEngine.calculateStartingLevel(assessment) }
    val dailyGoal = remember(assessment) { PlanProgressionEngine.calculateDailyRepGoal(assessment) }
    val plan = remember(assessment) { PlanProgressionEngine.generatePlan(assessment.maxPushUps, assessment.daysPerWeek) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SharpTag("PLAN READY")
            Text("GOAL: 100 PUSH-UPS", style = MaterialTheme.typography.headlineLarge)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SharpCard(modifier = Modifier.weight(1f)) {
                    Text("LVL $startLevel", style = MaterialTheme.typography.displayMedium)
                    Text("STARTING LEVEL", style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
                SharpCard(modifier = Modifier.weight(1f)) {
                    Text("$dailyGoal", style = MaterialTheme.typography.displayMedium)
                    Text("DAILY GOAL", style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
            }

            SharpCard {
                Text("WEEK 1 PREVIEW", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(10.dp))
                plan.take(7).forEachIndexed { idx, d ->
                    if (idx > 0) MonoDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("DAY ${d.dayNumber}", style = MaterialTheme.typography.labelLarge)
                        Text(
                            if (d.isRestDay) "REST"
                            else d.targetSets.joinToString(" • ") + " (${d.totalTarget} reps)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (d.isRestDay) TextGray else PureBlack
                        )
                    }
                }
            }

            SharpCard(backgroundColor = SoftGrayBg, borderColor = HairlineGray) {
                Text("ADAPTIVE RULES", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "• Pass a step → next steps scale slightly harder.\n" +
                        "• Two consecutive misses → eased by 15%.\n" +
                        "• Max test every 2 weeks (Day 14, 28, 42).\n" +
                        "• Rest days never break your streak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        SharpPrimaryButton("Start My Plan", onClick = onStart)
    }
}

@Composable
private fun GuidedPushUpTestDialog(onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var count by remember { mutableIntStateOf(0) }
    Dialog(onDismissRequest = onDismiss) {
        SharpCard(padding = 20.dp, borderWidth = 2.dp) {
            SharpTag("GUIDED MAX TEST")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Tap once for every clean push-up. Stop when form breaks.", style = MaterialTheme.typography.bodyMedium, color = TextGray)
            Spacer(modifier = Modifier.height(8.dp))
            PushUpAnimationView(modifier = Modifier.fillMaxWidth().height(90.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(PureWhite)
                    .border(2.dp, PureBlack)
                    .clickable { count += 1 },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$count", style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp))
                    Text("TAP = +1 REP", style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SharpOutlinedButton("CANCEL", onDismiss, Modifier.weight(1f))
                SharpOutlinedButton("RESET", { count = 0 }, Modifier.weight(0.9f))
                SharpPrimaryButton("SAVE", onClick = { onSave(count) }, modifier = Modifier.weight(1f), height = 48.dp)
            }
        }
    }
}
