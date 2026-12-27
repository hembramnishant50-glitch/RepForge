package com.repforge.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.SwissHatchProgressBar
import com.repforge.app.ui.components.SwissPanel
import com.repforge.app.ui.components.SwissSegmentedTabs
import com.repforge.app.ui.components.TopBarSquareIconButton
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray

private data class FormPhaseInfo(
    val code: String,
    val label: String,
    val keyCue: String,
    val jointAlignment: String,
    val breathing: String,
    val targetFeel: String
)

private data class MuscleTargetInfo(val name: String, val pct: Int)

private data class FormFaultInfo(
    val id: String,
    val title: String,
    val cause: String,
    val fix: String
)

private data class VariationGuideInfo(
    val id: String,
    val name: String,
    val category: String,
    val difficulty: Int,
    val isBase: Boolean,
    val summary: String,
    val muscles: List<String>,
    val cues: String
)

private val FORM_PHASES = listOf(
    FormPhaseInfo(
        "01", "SETUP",
        "Stack wrists directly under shoulders, feet together, and screw palms outward into the floor.",
        "Ears → Shoulders → Hips → Heels locked in one rigid diagonal line.",
        "Deep nasal inhale to pressurize the ribcage before breaking at the elbows.",
        "Tight glutes, braced abs, lats engaged, zero lower-back arch."
    ),
    FormPhaseInfo(
        "02", "DESCENT",
        "Pull yourself down under control for 2 full seconds while tracking elbows at ~45°.",
        "Forearms stay vertical; shoulder blades glide smoothly together.",
        "Controlled inhale throughout the entire 2-second lowering phase.",
        "Loaded tension across the chest and front delts—never dropping with gravity."
    ),
    FormPhaseInfo(
        "03", "BOTTOM",
        "Lower until your chest hovers 1–2 inches above the floor (or triggers proximity sensor).",
        "Hips and chest arrive at the bottom together; neck stays neutral.",
        "Brief brace at the bottom—no bouncing off the sternum.",
        "Full pectoral stretch with core completely rigid."
    ),
    FormPhaseInfo(
        "04", "LOCKOUT",
        "Drive straight through the palms to full elbow lockout and slight protraction at the top.",
        "Torso rises as one solid plank; hips never lag behind shoulders.",
        "Sharp, forceful exhale through the sticking point to lockout.",
        "Strong triceps lock and full chest squeeze before starting the next rep."
    )
)

private val MUSCLE_TARGETS = listOf(
    MuscleTargetInfo("PECTORALIS MAJOR", 90),
    MuscleTargetInfo("TRICEPS BRACHII", 75),
    MuscleTargetInfo("ANTERIOR DELTOIDS", 65),
    MuscleTargetInfo("CORE / ANTI-EXTENSION", 60)
)

private val FORM_FAULTS = listOf(
    FormFaultInfo(
        "flare", "ELBOWS FLARING TO 90°",
        "Creates a T-shape that jams the shoulder joint and increases impingement risk.",
        "Screw palms outward into the floor and tuck elbows to a ~45° arrow angle."
    ),
    FormFaultInfo(
        "halfrep", "HALF-REPS / SHORT ROM",
        "Skipping bottom chest depth or cutting off top elbow lockout inflates fake numbers.",
        "Lower chest to 1–2\" above the floor and press all the way to full elbow lockout."
    ),
    FormFaultInfo(
        "hipsag", "HIP SAG / BACK DIP",
        "Weak core brace lets the pelvis drop, putting shear stress on the lumbar spine.",
        "Squeeze glutes hard, tuck pelvis slightly (posterior tilt), and brace abs tight."
    ),
    FormFaultInfo(
        "hippike", "HIP PIKE / HEAD DROP",
        "Fatigue compensation or looking back at your toes shifts load off the chest.",
        "Keep neck neutral and fix your gaze 6 inches ahead of your fingertips."
    )
)

private val PUSHUP_VARIATION_GUIDES = listOf(
    VariationGuideInfo(
        "incline", "INCLINE PUSH-UP", "REGRESSION", 1, false,
        "Hands elevated 45° on bench or wall to reduce bodyweight load.",
        listOf("LOWER CHEST", "CORE"),
        "Place hands on a sturdy bench or box. Maintain the exact same rigid plank and 45° elbow path as the floor version."
    ),
    VariationGuideInfo(
        "knee", "KNEE PUSH-UP", "REGRESSION", 2, false,
        "Straight line from knees to shoulders for strict volume building.",
        listOf("CHEST", "TRICEPS"),
        "Shift hips forward so thighs and torso form one straight line. Do not bend at the hips like a tabletop."
    ),
    VariationGuideInfo(
        "strict", "STRICT PUSH-UP", "STANDARD", 3, true,
        "RepForge gold standard. Full chest depth to full elbow lockout.",
        listOf("CHEST", "TRICEPS", "CORE"),
        "Hands under shoulders, feet together, 2-0-1-0 tempo, 45° elbow angle, chest 1–2\" from floor."
    ),
    VariationGuideInfo(
        "wide", "WIDE-GRIP PUSH-UP", "STANDARD", 3, false,
        "Extra chest stretch with hands placed 1.5× shoulder width.",
        listOf("OUTER CHEST", "FRONT DELTS"),
        "Set hands wider than shoulders with fingers angled slightly out. Control the bottom stretch without shrugging."
    ),
    VariationGuideInfo(
        "diamond", "DIAMOND PUSH-UP", "ADVANCED", 4, false,
        "Index fingers & thumbs touching for heavy triceps overload.",
        listOf("TRICEPS", "INNER CHEST"),
        "Form a diamond directly beneath your sternum. Keep elbows close to ribs and lower chest to hands."
    ),
    VariationGuideInfo(
        "decline", "DECLINE PUSH-UP", "ADVANCED", 4, false,
        "Feet elevated to hammer upper chest and anterior deltoids.",
        listOf("UPPER CHEST", "DELTS"),
        "Place toes on a 12–18\" elevation. Brace core extra hard to prevent lower-back sag under steeper load."
    ),
    VariationGuideInfo(
        "archer", "ARCHER PUSH-UP", "ADVANCED", 5, false,
        "Unilateral strength builder toward the one-arm push-up.",
        listOf("UNILATERAL CHEST", "CORE"),
        "Take a wide stance. Lower chest toward one hand while keeping the opposite arm straight and locked."
    ),
    VariationGuideInfo(
        "clap", "EXPLOSIVE CLAP", "ADVANCED", 5, false,
        "Plyometric power & fast-twitch upper-body drive.",
        listOf("POWER", "FAST-TWITCH"),
        "Explode off the floor from bottom depth, clap crisply at peak height, and absorb landing with soft elbows."
    )
)

private val AUDIT_CHECKLIST = listOf(
    "Hands stacked directly under shoulders",
    "Core & glutes braced (zero hip sag)",
    "Elbows tracking ~45° arrow angle",
    "Full chest depth (1–2\" above floor)",
    "Full arm lockout at the top of every rep"
)

@Composable
fun FormLibraryModal(
    proximityCooldownMs: Int,
    onClose: () -> Unit,
    onPracticeVariation: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=STRICT, 1=AVOID, 2=VARIATIONS, 3=CHECKLIST
    var diagramView by remember { mutableIntStateOf(0) } // 0=SIDE, 1=TOP
    var selectedPhaseIdx by remember { mutableIntStateOf(0) }
    var variationFilter by remember { mutableIntStateOf(0) } // 0=ALL, 1=REGRESSION, 2=STANDARD, 3=ADVANCED
    var expandedVarId by remember { mutableStateOf<String?>("strict") }
    val checkedItems = remember { mutableStateListOf(false, false, false, false, false) }

    val currentPhase = FORM_PHASES[selectedPhaseIdx]
    val checkedCount = checkedItems.count { it }
    val filteredVariations = remember(variationFilter) {
        when (variationFilter) {
            1 -> PUSHUP_VARIATION_GUIDES.filter { it.category == "REGRESSION" }
            2 -> PUSHUP_VARIATION_GUIDES.filter { it.category == "STANDARD" }
            3 -> PUSHUP_VARIATION_GUIDES.filter { it.category == "ADVANCED" }
            else -> PUSHUP_VARIATION_GUIDES
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
            // Sticky Header
            Column(modifier = Modifier.fillMaxWidth().background(PureWhite)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TopBarSquareIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Forge",
                            onClick = onClose
                        )
                        Text(
                            "FORM LIBRARY",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = PureBlack
                        )
                    }
                    SharpTag("STRICT STANDARD", inverted = true)
                }
                MonoDivider(thickness = 1.5.dp)
                SwissSegmentedTabs(
                    tabs = listOf("STRICT", "AVOID", "VARIATIONS", "CHECKLIST"),
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it },
                    height = 40.dp
                )
            }

            // Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    0 -> StrictFormTabContent(
                        diagramView = diagramView,
                        onDiagramViewChange = { diagramView = it },
                        selectedPhaseIdx = selectedPhaseIdx,
                        onPhaseChange = { selectedPhaseIdx = it; diagramView = 0 },
                        currentPhase = currentPhase
                    )
                    1 -> AvoidFaultsTabContent()
                    2 -> VariationsTabContent(
                        variationFilter = variationFilter,
                        onFilterChange = { variationFilter = it },
                        variations = filteredVariations,
                        expandedVarId = expandedVarId,
                        onToggleExpand = { id -> expandedVarId = if (expandedVarId == id) null else id },
                        onPracticeVariation = { v ->
                            onClose()
                            onPracticeVariation(v.name)
                        }
                    )
                    else -> ChecklistTabContent(
                        checkedItems = checkedItems,
                        checkedCount = checkedCount,
                        proximityCooldownMs = proximityCooldownMs,
                        onToggle = { idx -> checkedItems[idx] = !checkedItems[idx] },
                        onReset = { for (i in checkedItems.indices) checkedItems[i] = false }
                    )
                }
            }

            // Sticky Bottom Back Button
            MonoDivider(thickness = 2.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(14.dp)
            ) {
                SharpPrimaryButton("BACK TO FORGE", onClose, height = 46.dp)
            }
        }
    }
}

@Composable
private fun StrictFormTabContent(
    diagramView: Int,
    onDiagramViewChange: (Int) -> Unit,
    selectedPhaseIdx: Int,
    onPhaseChange: (Int) -> Unit,
    currentPhase: FormPhaseInfo
) {
    // Blueprint Diagram Card
    SwissPanel(backgroundColor = SoftGrayBg) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "BIOMECHANICS BLUEPRINT",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
            Row(modifier = Modifier.border(1.dp, PureBlack)) {
                listOf("SIDE VIEW", "TOP-DOWN").forEachIndexed { idx, lbl ->
                    if (idx > 0) Box(Modifier.width(1.dp).height(24.dp).background(PureBlack))
                    Box(
                        modifier = Modifier
                            .height(24.dp)
                            .background(if (diagramView == idx) PureBlack else PureWhite)
                            .clickable { onDiagramViewChange(idx) }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            lbl,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.7.sp,
                            color = if (diagramView == idx) PureWhite else PureBlack
                        )
                    }
                }
            }
        }
        MonoDivider(thickness = 1.5.dp)
        Box(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            if (diagramView == 0) SideViewBlueprintCanvas(phaseIdx = selectedPhaseIdx)
            else TopDownBlueprintCanvas()
        }
    }

    // 4-Phase Step Selector
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FORM_PHASES.forEachIndexed { idx, phase ->
            val active = selectedPhaseIdx == idx
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(if (active) PureBlack else PureWhite)
                    .border(1.5.dp, PureBlack)
                    .clickable { onPhaseChange(idx) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    phase.code,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = (if (active) PureWhite else PureBlack).copy(alpha = 0.7f)
                )
                Text(
                    phase.label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                    color = if (active) PureWhite else PureBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    // Phase Breakdown Detail Card
    SwissPanel {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SharpTag("PHASE ${currentPhase.code} • ${currentPhase.label}", inverted = true)
                Text("STRICT CUE", fontSize = 9.sp, fontWeight = FontWeight.Black, color = TextGray, letterSpacing = 1.sp)
            }
            MonoDivider(thickness = 1.dp)
            PhaseDetailBlock("KEY CUE", currentPhase.keyCue, bold = true)
            MonoDivider(thickness = 1.dp, color = HairlineGray)
            PhaseDetailBlock("JOINT ALIGNMENT", currentPhase.jointAlignment)
            PhaseDetailBlock("BREATHING", currentPhase.breathing)
            PhaseDetailBlock("TARGET FEEL", currentPhase.targetFeel)
        }
    }

    // Tempo & Breathing Swiss Strip
    SwissPanel(shadowOffset = 0.dp, borderWidth = 1.5.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftGrayBg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("TEMPO & BREATHING", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
            Text("2-0-1-0", fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
        MonoDivider(thickness = 1.5.dp)
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("2s" to "DOWN", "0s" to "PAUSE", "1s" to "PRESS", "0s" to "TOP").forEachIndexed { idx, (valStr, lbl) ->
                if (idx > 0) Box(Modifier.width(1.5.dp).height(54.dp).background(PureBlack))
                Column(
                    modifier = Modifier.weight(1f).height(54.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(valStr, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text(lbl, fontSize = 8.5.sp, fontWeight = FontWeight.Black, color = TextGray, letterSpacing = 0.8.sp)
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureBlack)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "INHALE ON DESCENT • EXHALE ON PRESS",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                color = PureWhite
            )
        }
    }

    // Primary Muscles Targeted
    SwissPanel(shadowOffset = 0.dp, borderWidth = 1.5.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("PRIMARY MUSCLES TARGETED", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
            MUSCLE_TARGETS.forEach { m ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(m.name, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Text("${m.pct}%", fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    SwissHatchProgressBar(progress = m.pct / 100f, height = 9.dp)
                }
            }
        }
    }
}

@Composable
private fun PhaseDetailBlock(label: String, body: String, bold: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp, color = TextGray)
        Text(
            body,
            fontSize = if (bold) 12.sp else 11.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            lineHeight = 16.sp,
            color = PureBlack
        )
    }
}

@Composable
private fun AvoidFaultsTabContent() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SoftGrayBg)
            .border(1.5.dp, PureBlack)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Rounded.Warning, contentDescription = null, tint = PureBlack, modifier = Modifier.size(18.dp))
        Text(
            "Spot and correct the 4 most common form breakdowns before adding volume.",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 15.sp
        )
    }

    FORM_FAULTS.forEachIndexed { idx, fault ->
        SwissPanel {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftGrayBg)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "0${idx + 1}. ${fault.title}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.weight(1f)
                )
                SharpTag("AVOID", inverted = false)
            }
            MonoDivider(thickness = 1.5.dp)
            Row(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    HatchBackgroundCanvas()
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        SharpTag("✗ FAULT", inverted = false)
                        FaultMiniCanvas(type = fault.id, isFix = false)
                    }
                }
                Box(Modifier.width(1.5.dp).height(92.dp).background(PureBlack))
                Column(
                    modifier = Modifier.weight(1f).fillMaxSize().background(PureWhite).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    SharpTag("✓ STRICT FIX", inverted = true)
                    FaultMiniCanvas(type = fault.id, isFix = true)
                }
            }
            MonoDivider(thickness = 1.5.dp)
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "CAUSE: ${fault.cause}",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = TextGray
                )
                MonoDivider(thickness = 1.dp, color = HairlineGray)
                Text(
                    "INSTANT FIX: ${fault.fix}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 15.sp,
                    color = PureBlack
                )
            }
        }
    }
}

@Composable
private fun VariationsTabContent(
    variationFilter: Int,
    onFilterChange: (Int) -> Unit,
    variations: List<VariationGuideInfo>,
    expandedVarId: String?,
    onToggleExpand: (String) -> Unit,
    onPracticeVariation: (VariationGuideInfo) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("ALL (8)", "REGRESS", "STANDARD", "ADVANCED").forEachIndexed { idx, lbl ->
            val sel = variationFilter == idx
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .background(if (sel) PureBlack else PureWhite)
                    .border(1.5.dp, PureBlack)
                    .clickable { onFilterChange(idx) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    lbl,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                    color = if (sel) PureWhite else PureBlack,
                    maxLines = 1
                )
            }
        }
    }

    variations.forEach { v ->
        val expanded = expandedVarId == v.id
        SwissPanel(shadowOffset = if (v.isBase) 3.dp else 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand(v.id) }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(v.name, fontSize = 11.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                        if (v.isBase) SharpTag("BASE", inverted = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (lvl in 1..5) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(if (lvl <= v.difficulty) PureBlack else PureWhite)
                                    .border(1.dp, PureBlack)
                            )
                        }
                    }
                }
                Text(v.summary, fontSize = 11.sp, color = TextGray, lineHeight = 15.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .background(SoftGrayBg)
                                .border(1.dp, PureBlack)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(v.category, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                        v.muscles.take(2).forEach { m ->
                            Box(
                                modifier = Modifier
                                    .border(1.dp, HairlineGray)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(m, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = TextGray)
                            }
                        }
                    }
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = PureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (expanded) {
                MonoDivider(thickness = 1.5.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftGrayBg)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PhaseDetailBlock("SETUP & EXECUTION CUES", v.cues)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .background(PureBlack)
                            .clickable { onPracticeVariation(v) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            Text(
                                "PRACTICE 10 REPS →",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp,
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistTabContent(
    checkedItems: List<Boolean>,
    checkedCount: Int,
    proximityCooldownMs: Int,
    onToggle: (Int) -> Unit,
    onReset: () -> Unit
) {
    SwissPanel {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftGrayBg)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("PRE-SET FORM AUDIT", fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
            SharpTag("$checkedCount/5 CHECKED", inverted = checkedCount == 5)
        }
        MonoDivider(thickness = 1.5.dp)
        AUDIT_CHECKLIST.forEachIndexed { idx, item ->
            val checked = checkedItems[idx]
            if (idx > 0) MonoDivider(thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (checked) SoftGrayBg else PureWhite)
                    .clickable { onToggle(idx) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(if (checked) PureBlack else PureWhite)
                        .border(1.5.dp, PureBlack),
                    contentAlignment = Alignment.Center
                ) {
                    if (checked) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                    }
                }
                Text(
                    item,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (checked) TextGray else PureBlack,
                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                )
            }
        }
        if (checkedCount == 5) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                    Text(
                        "FORM LOCKED IN — READY TO REP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp,
                        color = PureWhite
                    )
                }
                Text(
                    "RESET",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    color = PureWhite,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable(onClick = onReset)
                )
            }
        }
    }

    // Proximity Sensor Calibration Diagram Card
    SwissPanel {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftGrayBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                Text("PROXIMITY SENSOR CALIBRATION", fontSize = 10.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
            SharpTag("${proximityCooldownMs}ms", inverted = true)
        }
        MonoDivider(thickness = 1.5.dp)
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftGrayBg)
                    .border(1.5.dp, PureBlack)
                    .padding(10.dp)
            ) {
                ProximityDiagramCanvas()
            }
            Text("1. Placement: Set your phone face-up on the floor directly beneath your chest or chin.", fontSize = 11.sp, lineHeight = 16.sp)
            Text("2. Zero-Touch Counting: Every full-depth rep triggers the top proximity sensor automatically.", fontSize = 11.sp, lineHeight = 16.sp)
            Text("3. ${proximityCooldownMs}ms Debounce: Prevents double-counting on slow pauses. Adjust anytime in Athlete settings.", fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun SideViewBlueprintCanvas(phaseIdx: Int) {
    val isBottom = phaseIdx == 2
    val isDescent = phaseIdx == 1
    val shoulderY = when {
        isBottom -> 96f
        isDescent -> 72f
        else -> 48f
    }
    val hipY = when {
        isBottom -> 104f
        isDescent -> 84f
        else -> 70f
    }
    val elbowX = when {
        isBottom -> 196f
        isDescent -> 204f
        else -> 214f
    }
    val elbowY = when {
        isBottom -> 84f
        isDescent -> 88f
        else -> 82f
    }
    val badgeText = when {
        isBottom -> "1–2\" DEPTH"
        isDescent -> "2S DESCENT"
        else -> "FULL LOCK"
    }

    Box(modifier = Modifier.fillMaxWidth().height(142.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 320f
            val sy = size.height / 138f
            drawLine(PureBlack, Offset(16f * sx, 118f * sy), Offset(304f * sx, 118f * sy), 2.2f * sx)
            drawLine(
                PureBlack.copy(alpha = 0.4f),
                Offset(48f * sx, 114f * sy),
                Offset(256f * sx, (shoulderY - 10f) * sy),
                1.2f * sx,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
            drawLine(PureBlack, Offset(54f * sx, 114f * sy), Offset(148f * sx, hipY * sy), 4.6f * sx, cap = StrokeCap.Square)
            drawLine(PureBlack, Offset(148f * sx, hipY * sy), Offset(220f * sx, shoulderY * sy), 5f * sx, cap = StrokeCap.Square)
            val arm = Path().apply {
                moveTo(216f * sx, shoulderY * sy)
                lineTo(elbowX * sx, elbowY * sy)
                lineTo(216f * sx, 116f * sy)
            }
            drawPath(arm, PureBlack, style = Stroke(width = 4f * sx, join = StrokeJoin.Miter))
            drawCircle(PureBlack, 10f * sx, Offset(242f * sx, (shoulderY - 8f) * sy))
            drawCircle(PureWhite, 4f * sx, Offset(148f * sx, hipY * sy))
            drawCircle(PureBlack, 4f * sx, Offset(148f * sx, hipY * sy), style = Stroke(1.8f * sx))
            drawCircle(PureWhite, 4f * sx, Offset(216f * sx, shoulderY * sy))
            drawCircle(PureBlack, 4f * sx, Offset(216f * sx, shoulderY * sy), style = Stroke(1.8f * sx))
        }
        SharpTag("RIGID PLANK LINE", inverted = false, modifier = Modifier.align(Alignment.TopStart).padding(6.dp))
        SharpTag(badgeText, inverted = true, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp))
    }
}

@Composable
private fun TopDownBlueprintCanvas() {
    Box(modifier = Modifier.fillMaxWidth().height(142.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 320f
            val sy = size.height / 138f
            drawLine(
                PureBlack.copy(alpha = 0.4f),
                Offset(36f * sx, 69f * sy),
                Offset(284f * sx, 69f * sy),
                1.2f * sx,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
            val torso = Path().apply {
                moveTo(74f * sx, 60f * sy)
                lineTo(210f * sx, 46f * sy)
                lineTo(210f * sx, 92f * sy)
                lineTo(74f * sx, 78f * sy)
                close()
            }
            drawPath(torso, PureWhite)
            drawPath(torso, PureBlack, style = Stroke(2.5f * sx))
            drawCircle(PureBlack, 13f * sx, Offset(234f * sx, 69f * sy))
            val topArm = Path().apply {
                moveTo(204f * sx, 48f * sy)
                lineTo(174f * sx, 24f * sy)
                lineTo(198f * sx, 24f * sy)
            }
            val botArm = Path().apply {
                moveTo(204f * sx, 90f * sy)
                lineTo(174f * sx, 114f * sy)
                lineTo(198f * sx, 114f * sy)
            }
            drawPath(topArm, PureBlack, style = Stroke(4f * sx, join = StrokeJoin.Miter))
            drawPath(botArm, PureBlack, style = Stroke(4f * sx, join = StrokeJoin.Miter))
        }
        SharpTag("~45° ARROW TUCK ✓", inverted = true, modifier = Modifier.align(Alignment.TopStart).padding(6.dp))
        SharpTag("NO 90° T-FLARE ✗", inverted = false, modifier = Modifier.align(Alignment.BottomStart).padding(6.dp))
    }
}

@Composable
private fun FaultMiniCanvas(type: String, isFix: Boolean) {
    Canvas(modifier = Modifier.width(108.dp).height(50.dp)) {
        val sx = size.width / 120f
        val sy = size.height / 64f
        if (type == "flare") {
            drawRect(PureWhite, Offset(34f * sx, 24f * sy), Size(44f * sx, 16f * sy))
            drawRect(PureBlack, Offset(34f * sx, 24f * sy), Size(44f * sx, 16f * sy), style = Stroke(2f * sx))
            drawCircle(PureBlack, 7f * sx, Offset(90f * sx, 32f * sy))
            if (isFix) {
                drawLine(PureBlack, Offset(72f * sx, 24f * sy), Offset(54f * sx, 10f * sy), 3f * sx)
                drawLine(PureBlack, Offset(72f * sx, 40f * sy), Offset(54f * sx, 54f * sy), 3f * sx)
            } else {
                drawLine(PureBlack, Offset(72f * sx, 24f * sy), Offset(72f * sx, 6f * sy), 3f * sx)
                drawLine(PureBlack, Offset(72f * sx, 40f * sy), Offset(72f * sx, 58f * sy), 3f * sx)
            }
        } else {
            drawLine(PureBlack, Offset(8f * sx, 54f * sy), Offset(112f * sx, 54f * sy), 1.6f * sx)
            when {
                type == "hipsag" && !isFix -> {
                    val p = Path().apply {
                        moveTo(18f * sx, 52f * sy)
                        lineTo(56f * sx, 50f * sy)
                        lineTo(90f * sx, 26f * sy)
                    }
                    drawPath(p, PureBlack, style = Stroke(3.5f * sx))
                }
                type == "hippike" && !isFix -> {
                    val p = Path().apply {
                        moveTo(18f * sx, 52f * sy)
                        lineTo(56f * sx, 16f * sy)
                        lineTo(90f * sx, 30f * sy)
                    }
                    drawPath(p, PureBlack, style = Stroke(3.5f * sx))
                }
                type == "halfrep" && !isFix -> {
                    drawLine(PureBlack, Offset(18f * sx, 52f * sy), Offset(90f * sx, 26f * sy), 3.5f * sx)
                }
                else -> {
                    val endY = if (type == "halfrep" && isFix) 42f else 28f
                    drawLine(PureBlack, Offset(18f * sx, 52f * sy), Offset(90f * sx, endY * sy), 3.5f * sx)
                }
            }
            val armY = if (type == "halfrep" && isFix) 42f else 28f
            val headY = if (type == "halfrep" && isFix) 38f else 24f
            drawLine(PureBlack, Offset(88f * sx, armY * sy), Offset(88f * sx, 53f * sy), 3f * sx)
            drawCircle(PureBlack, 5.5f * sx, Offset(99f * sx, headY * sy))
        }
    }
}

@Composable
private fun ProximityDiagramCanvas() {
    Box(modifier = Modifier.fillMaxWidth().height(106.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 320f
            val sy = size.height / 110f
            drawLine(PureBlack, Offset(16f * sx, 92f * sy), Offset(304f * sx, 92f * sy), 2f * sx)
            drawRect(PureBlack, Offset(195f * sx, 84f * sy), Size(44f * sx, 7f * sy))
            drawCircle(PureWhite, 2.5f * sx, Offset(217f * sx, 84f * sy))
            val w1 = Path().apply {
                moveTo(209f * sx, 76f * sy)
                quadraticTo(217f * sx, 70f * sy, 225f * sx, 76f * sy)
            }
            val w2 = Path().apply {
                moveTo(203f * sx, 69f * sy)
                quadraticTo(217f * sx, 60f * sy, 231f * sx, 69f * sy)
            }
            drawPath(w1, PureBlack, style = Stroke(1.3f * sx, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))))
            drawPath(w2, PureBlack, style = Stroke(1.3f * sx, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))))
            drawLine(PureBlack, Offset(56f * sx, 88f * sy), Offset(215f * sx, 54f * sy), 4f * sx, cap = StrokeCap.Square)
            drawCircle(PureBlack, 8f * sx, Offset(235f * sx, 48f * sy))
            val arm = Path().apply {
                moveTo(205f * sx, 57f * sy)
                lineTo(188f * sx, 72f * sy)
                lineTo(200f * sx, 90f * sy)
            }
            drawPath(arm, PureBlack, style = Stroke(3.5f * sx, join = StrokeJoin.Miter))
        }
        SharpTag("CHEST 1–2\" OVER SENSOR", inverted = false, modifier = Modifier.align(Alignment.TopStart).padding(2.dp))
        SharpTag("PHONE FLAT", inverted = true, modifier = Modifier.align(Alignment.CenterEnd).padding(top = 24.dp, end = 2.dp))
    }
}

@Composable
private fun HatchBackgroundCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(PureWhite)
        clipRect {
            val step = 7.dp.toPx()
            var x = -size.height
            while (x < size.width + size.height) {
                drawLine(HairlineGray, Offset(x, size.height), Offset(x + size.height, 0f), 1.dp.toPx())
                x += step
            }
        }
    }
}
