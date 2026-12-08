package com.tzionx.voice.ui.screens

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon as AndroidDrawableIcon
import android.os.Build
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.jemcik.jemrec.R
import com.jemcik.jemrec.answering.AnswerDiagnostics
import com.jemcik.jemrec.answering.AnsweringMachine
import com.jemcik.jemrec.answering.EmergencyPause
import com.jemcik.jemrec.calls.NotificationHealth
import com.jemcik.jemrec.recordings.FileNames
import com.jemcik.jemrec.recordings.RecordingQuality
import com.jemcik.jemrec.recordings.Retention
import com.jemcik.jemrec.recordings.Trash
import com.jemcik.jemrec.system.AutoStart
import com.jemcik.jemrec.ui.MainViewModel
import com.jemcik.jemrec.ui.RecorderTile
import com.jemcik.jemrec.ui.SettingsIcons
import com.jemcik.jemrec.ui.UiState
import com.jemcik.jemrec.ui.ageWords
import com.jemcik.jemrec.ui.fileNamesProblem
import com.jemcik.jemrec.ui.grantProblem
import com.jemcik.jemrec.ui.keepPairedSummary
import com.jemcik.jemrec.ui.offModeTitle
import com.jemcik.jemrec.ui.pauseEnd
import com.jemcik.jemrec.ui.playThroughLabel
import com.jemcik.jemrec.ui.qualityLabel
import com.jemcik.jemrec.ui.rulesSummary
import com.jemcik.jemrec.ui.startFreshWords
import com.jemcik.jemrec.ui.startWithoutWifiSummary
import com.jemcik.jemrec.ui.surviveSummary
import com.jemcik.jemrec.ui.tap
import com.jemcik.jemrec.ui.testedSummary
import com.jemcik.jemrec.ui.theme.LightDark
import com.jemcik.jemrec.ui.theme.LocalLookChoice
import com.jemcik.jemrec.ui.timeOfDay
import com.tzionx.voice.ui.TzionCard
import com.tzionx.voice.ui.TzionChoiceDialog
import com.tzionx.voice.ui.TzionHelpers
import com.tzionx.voice.ui.TzionLogoEmblem
import com.tzionx.voice.ui.TzionSectionHeader
import com.tzionx.voice.ui.TzionSettingActionRow
import com.tzionx.voice.ui.TzionSettingSwitchRow
import com.tzionx.voice.ui.TzionStatusPill
import com.tzionx.voice.ui.TzionTopBar
import com.tzionx.voice.ui.theme.TzionColors

/**
 * SCREEN 5: DIAGNOSTICS
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TzionDiagnosticsScreen(
    state: UiState,
    vm: MainViewModel,
    onBack: () -> Unit,
    onOpenGreeting: () -> Unit,
    onNavigatePrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    val a by vm.answer.state.collectAsState()
    var showTestDialog by rememberSaveable { mutableStateOf(false) }
    var showCarrierDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.answeringMachineOpened() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        vm.answer.readPendingTest()
        vm.answer.readTakeEnding()
    }

    a.askHeard?.let { type ->
        AlertDialog(
            onDismissRequest = vm.answer::dismissHeard,
            title = { Text("Did the caller hear your greeting?") },
            text = { Text("Confirm whether the full greeting and beep played clearly with no room background noise.") },
            confirmButton = {
                TextButton(onClick = { haptics.tap(); vm.answer.heard(type, true) }) { Text("Yes, Clear") }
            },
            dismissButton = {
                TextButton(onClick = { haptics.tap(); vm.answer.heard(type, false) }) { Text("No / Failed") }
            },
        )
    }

    if (showTestDialog) {
        TzionTestCallDialog(
            pausedUntil = a.pausedUntil,
            onStart = { incoming, number ->
                showTestDialog = false
                vm.answer.startTest(incoming, number)
            },
            onDismiss = { showTestDialog = false },
        )
    }

    if (showCarrierDialog) {
        AlertDialog(
            onDismissRequest = { showCarrierDialog = false },
            title = { Text("Carrier Voicemail Check") },
            text = {
                Text(
                    "Your carrier's voicemail picks up unanswered calls after its own ring timer. " +
                        "TzionX Voice must answer earlier than your carrier timer.\n\n" +
                        "Query current carrier timer" +
                        if (a.carrierSeconds?.let { it < 30 } == true) " or request the maximum 30-second carrier delay." else ".",
                )
            },
            confirmButton = {
                if (a.carrierSeconds?.let { it < 30 } == true) {
                    TextButton(onClick = { showCarrierDialog = false; vm.answer.carrierWaitLonger() }) {
                        Text("Set Carrier Wait 30s")
                    }
                } else {
                    TextButton(onClick = { showCarrierDialog = false; vm.answer.checkCarrier() }) {
                        Text("Query Carrier")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showCarrierDialog = false }) { Text("Close") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "Diagnostics",
            subtitle = "Shell daemon, audio routing & live call test",
            onBack = onBack,
            busy = state.busy || a.checking || a.checkingCarrier,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Device & Engine Health Card
            TzionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TzionStatusPill(
                        label = if (state.daemonRunning) "Shell Daemon: Running" else "Shell Daemon: Stopped",
                        color = if (state.daemonRunning) p.emerald else p.coral,
                        container = if (state.daemonRunning) p.emeraldContainer else p.coralContainer,
                    )
                    TzionStatusPill(
                        label = if (state.connected) "ADB Linked" else "ADB Idle",
                        color = if (state.connected) p.accentCyan else p.textSecondary,
                        container = p.charcoalElevated,
                    )
                }
                Text(
                    "Device: ${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textPrimary,
                )
                Text(
                    if (state.daemonRunning) {
                        "Shell-privileged capture process is alive on loopback. Note: an active ADB session is only needed at startup."
                    } else {
                        "Shell daemon is not currently running. Tap 'Start Daemon' below (requires Wi-Fi or Start-Without-Wi-Fi port)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { haptics.tap(); vm.selfTest() },
                        enabled = !state.busy,
                        modifier = Modifier.weight(1f),
                    ) { Text("Run Self-Test") }
                    Button(
                        onClick = { haptics.tap(); vm.bootstrapDaemon() },
                        enabled = !state.busy && !state.daemonRunning,
                        modifier = Modifier.weight(1f),
                    ) { Text("Start Daemon") }
                }
            }

            // Answering Machine Verification Card
            TzionCard {
                TzionSectionHeader("Answering & Audio Path Verification")
                val stage = a.stageOne
                TzionSettingActionRow(
                    title = "Hardware & Audio Route Check",
                    summary = when {
                        a.checking -> "Inspecting AudioRecord/AudioTrack voice routes…"
                        stage == null -> "Tap to inspect voice-call injection capabilities on this device."
                        stage.possible -> "Passed: voice-call greeting route probe succeeded."
                        else -> stage.problem ?: "Check did not pass"
                    },
                    summaryColor = if (stage?.possible == false) p.coral else p.textSecondary,
                    icon = Icons.Filled.Build,
                    onClick = if (!a.checking && state.daemonRunning) ({ vm.answer.runChecks() }) else null,
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Live Voicemail Test Call",
                    summary = when (a.test) {
                        "arming" -> if (a.testIncoming) "Arming next incoming call window…" else "Dialing test number…"
                        "armed" -> if (a.testIncoming) "Armed until ${timeOfDay(a.testUntil)} — call this phone from another line now." else "Testing…"
                        "running" -> "Test call active — playing greeting & checking uplink/downlink."
                        else -> testedSummary(a)
                    },
                    icon = Icons.Filled.Call,
                    onClick = if (a.test == null && a.stageOne?.possible == true && a.greetingSeconds != null && state.daemonRunning) {
                        { showTestDialog = true }
                    } else {
                        null
                    },
                )
                if (a.greetingSeconds == null) {
                    TextButton(onClick = { haptics.tap(); onOpenGreeting() }) {
                        Text("Set up a Greeting first to enable Live Test Call")
                    }
                }
                AnswerDiagnostics.messagesProblem(a.messages, a.mixer, state.monoCalls)?.let { problem ->
                    HorizontalDivider(color = p.borderSubtle)
                    TzionSettingActionRow(
                        title = "Caller Audio Channel Alert",
                        summary = problem.text,
                        summaryColor = p.coral,
                        iconTint = p.coral,
                        icon = Icons.Filled.Warning,
                        onClick = if (problem.trySwitch) {
                            { haptics.tap(); vm.setMonoCalls(true) }
                        } else {
                            null
                        },
                    )
                }
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Carrier Voicemail Timer",
                    summary = when {
                        a.checkingCarrier -> "Querying mobile network…"
                        a.carrier == null -> "Tap to query when carrier voicemail picks up."
                        a.carrier?.startsWith("off") == true -> "Carrier unconditional/no-answer forward is off."
                        a.carrierSeconds != null -> "Carrier voicemail picks up after ${a.carrierSeconds}s."
                        else -> "Carrier did not report timer."
                    },
                    icon = Icons.Filled.Phone,
                    onClick = if (state.daemonRunning) {
                        { showCarrierDialog = true }
                    } else {
                        null
                    },
                )
            }

            // Copy Reports & Live Console
            TzionCard {
                TzionSectionHeader("Diagnostic Reports & Console")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = { haptics.tap(); vm.answer.copyReport() }) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Compatibility Report")
                    }
                    OutlinedButton(onClick = { haptics.tap(); vm.copyCallReport() }) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Last Call Report")
                    }
                    TextButton(onClick = { haptics.tap(); onNavigatePrivacy() }) {
                        Text("Security & Permissions")
                    }
                }
                if (state.log.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = p.navyDeep,
                        border = BorderStroke(1.dp, p.borderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = state.log,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = p.textSecondary,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TzionTestCallDialog(
    pausedUntil: Long?,
    onStart: (Boolean, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var number by rememberSaveable { mutableStateOf("") }
    val code = number.endsWith("#")
    val emergency = remember(number) { EmergencyPause.isEmergencyNumber(context, number) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Run Live Test Call") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (pausedUntil == null) {
                        "Recommended: choose 'Incoming Test', then call this device from another phone within 3 minutes. TzionX Voice will auto-answer, play your greeting + beep, and verify audio routing."
                    } else {
                        "Incoming auto-test is paused until ${pauseEnd(pausedUntil)} due to a recent emergency call."
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { v -> number = v.filter { it.isDigit() || it in "+*#" }.take(32) },
                    label = { Text("Or dial automated line (optional)") },
                    singleLine = true,
                    isError = code || emergency,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onStart(true, "") }, enabled = pausedUntil == null) {
                Text("Incoming Test")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = { onStart(false, number) },
                    enabled = number.length >= 3 && !code && !emergency,
                ) { Text("Dial Number") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

/**
 * SCREEN 10: ANSWERING-MACHINE SETTINGS
 */
@Composable
fun TzionAnsweringSettingsScreen(
    state: UiState,
    vm: MainViewModel,
    onNavigate: (TzionDestination) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    val a by vm.answer.state.collectAsState()

    var showDelayDialog by rememberSaveable { mutableStateOf(false) }
    var showDndDialog by rememberSaveable { mutableStateOf(false) }
    var showLongestDialog by rememberSaveable { mutableStateOf(false) }
    var showNoLimitConfirm by rememberSaveable { mutableStateOf(false) }
    var showSimDialog by rememberSaveable { mutableStateOf(false) }
    var showQualityDialog by rememberSaveable { mutableStateOf(false) }
    var showTrackingOffWarning by rememberSaveable { mutableStateOf(false) }
    var showEmergencyResume by rememberSaveable { mutableStateOf(false) }

    if (showDelayDialog) {
        TzionChoiceDialog(
            title = "Answer Delay",
            intro = "How long the phone rings before TzionX Voice answers.",
            choices = AnsweringMachine.DELAYS,
            selected = a.delay,
            label = { "$it seconds" },
            onChoose = vm.answer::setDelay,
            onDismiss = { showDelayDialog = false },
        )
    }
    if (showDndDialog) {
        TzionChoiceDialog(
            title = "With Do Not Disturb Active",
            choices = listOf(true, false),
            selected = a.dndShort,
            label = { if (it) "Short delay (${AnsweringMachine.DND_DELAY}s)" else "Keep configured delay" },
            onChoose = vm.answer::setDndShort,
            onDismiss = { showDndDialog = false },
        )
    }
    if (showLongestDialog) {
        TzionChoiceDialog(
            title = "Maximum Voicemail Length",
            choices = AnsweringMachine.LONGEST,
            selected = a.longest,
            label = { if (it == AnsweringMachine.NO_LIMIT) "No limit (silence hangup)" else TzionHelpers.formatSeconds(it) },
            onChoose = {
                if (it == AnsweringMachine.NO_LIMIT) showNoLimitConfirm = true else vm.answer.setLongest(it)
            },
            onDismiss = { showLongestDialog = false },
        )
    }
    if (showNoLimitConfirm) {
        AlertDialog(
            onDismissRequest = { showNoLimitConfirm = false },
            title = { Text("No Duration Limit?") },
            text = {
                Text("Messages run until the caller disconnects or stays silent for ${AnsweringMachine.SILENCE_HANGUP_SECONDS} seconds.")
            },
            confirmButton = {
                TextButton(onClick = {
                    haptics.tap()
                    vm.answer.setLongest(AnsweringMachine.NO_LIMIT)
                    showNoLimitConfirm = false
                }) { Text("Enable") }
            },
            dismissButton = {
                TextButton(onClick = { showNoLimitConfirm = false }) { Text("Cancel") }
            },
        )
    }
    if (showSimDialog) {
        TzionChoiceDialog(
            title = "Answer Calls on SIM",
            choices = a.sims.map { it.first } + AnsweringMachine.SIM_BOTH,
            selected = when (a.sim) {
                AnsweringMachine.SIM_DEFAULT -> a.defaultSim ?: AnsweringMachine.SIM_BOTH
                else -> a.sim
            },
            label = { id ->
                if (id == AnsweringMachine.SIM_BOTH) "Both SIMs"
                else a.sims.firstOrNull { it.first == id }?.second ?: "SIM"
            },
            onChoose = vm.answer::setSim,
            onDismiss = { showSimDialog = false },
        )
    }
    if (showQualityDialog) {
        TzionChoiceDialog(
            title = "Recording Audio Quality",
            intro = "Applies to new voicemails and call recordings.",
            choices = RecordingQuality.entries,
            selected = state.quality,
            label = ::qualityLabel,
            detail = { "${it.bitRate / 1000} kbps · ~${it.mbPerHour} MB/hour" },
            onChoose = vm::setQuality,
            onDismiss = { showQualityDialog = false },
        )
    }
    if (showTrackingOffWarning) {
        AlertDialog(
            onDismissRequest = { showTrackingOffWarning = false },
            title = { Text("Disable Exact Call Tracking?") },
            text = { Text("Automatic voicemail answering requires exact call tracking and will turn off with it.") },
            confirmButton = {
                TextButton(onClick = {
                    haptics.tap()
                    showTrackingOffWarning = false
                    vm.setCallTracking(false)
                }) { Text("Turn Both Off") }
            },
            dismissButton = {
                TextButton(onClick = { showTrackingOffWarning = false }) { Text("Cancel") }
            },
        )
    }
    if (showEmergencyResume) {
        AlertDialog(
            onDismissRequest = { showEmergencyResume = false },
            title = { Text("Resume Answering Machine?") },
            text = { Text("Calls to emergency numbers pause automatic answering for 24 hours so callbacks ring normally.") },
            confirmButton = {
                TextButton(onClick = {
                    haptics.tap()
                    vm.answer.resumeAfterEmergency()
                    showEmergencyResume = false
                }) { Text("Resume Now") }
            },
            dismissButton = {
                TextButton(onClick = { showEmergencyResume = false }) { Text("Keep Paused") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "Answering & Call Settings",
            subtitle = "Voicemail behavior, audio & rules",
            onBack = onBack,
            busy = state.busy,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TzionCard {
                TzionSectionHeader("Automatic Voicemail")
                TzionSettingSwitchRow(
                    title = "Automatic Answering Machine",
                    summary = when {
                        a.blocked != null && !a.enabled -> a.blocked ?: "Unavailable"
                        a.paused != null -> "Paused after emergency call until ${pauseEnd(a.paused ?: 0L)}"
                        a.enabled -> "Answers unanswered calls after ${a.delay}s"
                        else -> "Off"
                    },
                    checked = a.enabled,
                    enabled = a.enabled || a.blocked == null,
                    onCheckedChange = vm.answer::setEnabled,
                    icon = Icons.Filled.Phone,
                )
                if (a.paused != null) {
                    HorizontalDivider(color = p.borderSubtle)
                    TzionSettingActionRow(
                        title = "Resume Answering Now",
                        summary = "Emergency-call safety pause is active",
                        iconTint = p.amber,
                        icon = Icons.Filled.Warning,
                        onClick = { showEmergencyResume = true },
                    )
                }
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Ring Delay",
                    summary = "${a.delay} seconds" + (a.carrierSeconds?.takeIf { it <= a.delay }?.let { " (Carrier picks up at ${it}s)" } ?: ""),
                    summaryColor = if (a.carrierSeconds?.let { it <= a.delay } == true) p.coral else p.textSecondary,
                    icon = SettingsIcons.Timer,
                    onClick = { showDelayDialog = true },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Do Not Disturb Override",
                    summary = if (a.dndShort) "Short delay (${AnsweringMachine.DND_DELAY}s)" else "Use normal ring delay",
                    icon = Icons.Filled.Notifications,
                    onClick = { showDndDialog = true },
                )
                if (a.sims.size >= 2) {
                    HorizontalDivider(color = p.borderSubtle)
                    TzionSettingActionRow(
                        title = "SIM Slot Filter",
                        summary = when (a.sim) {
                            AnsweringMachine.SIM_BOTH -> "Both SIMs"
                            AnsweringMachine.SIM_DEFAULT -> a.defaultSim?.let { id -> a.sims.firstOrNull { it.first == id }?.second } ?: "Both SIMs"
                            else -> a.sims.firstOrNull { it.first == a.sim }?.second ?: "SIM"
                        },
                        icon = Icons.Filled.Call,
                        onClick = { showSimDialog = true },
                    )
                }
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Maximum Recording Duration",
                    summary = if (a.longest == AnsweringMachine.NO_LIMIT) "No limit (silence hangup)" else TzionHelpers.formatSeconds(a.longest),
                    icon = SettingsIcons.Timer,
                    onClick = { showLongestDialog = true },
                )
            }

            TzionCard {
                TzionSectionHeader("Capture & Compatibility")
                TzionSettingSwitchRow(
                    title = "Record All Calls Automatically",
                    summary = if (state.automatic) "Automatic capture & voicemail monitoring" else "Ask-first notification per call",
                    checked = state.automatic,
                    onCheckedChange = vm::setAutomatic,
                    icon = Icons.Filled.Check,
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingSwitchRow(
                    title = "Exact Call Tracking",
                    summary = if (state.callTracking) "Detects exact answer & disconnect timestamps" else "Basic call detection",
                    checked = state.callTracking,
                    onCheckedChange = { on ->
                        if (!on && vm.trackingOffTakesTheMachine()) showTrackingOffWarning = true else vm.setCallTracking(on)
                    },
                    icon = Icons.Filled.Phone,
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingSwitchRow(
                    title = "Mono Calls Mode (VoLTE / Galaxy Fix)",
                    summary = if (state.monoCalls) "Downmixes both call sides into mono (recommended if caller silent)" else "Stereo uplink/downlink separation",
                    checked = state.monoCalls,
                    onCheckedChange = vm::setMonoCalls,
                    icon = SettingsIcons.CallMerge,
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Recording Quality",
                    summary = "${qualityLabel(state.quality)} (~${state.quality.mbPerHour} MB/hr)",
                    icon = SettingsIcons.GraphicEq,
                    onClick = { showQualityDialog = true },
                )
            }

            TzionCard {
                TzionSectionHeader("Filters & Advanced Navigation")
                TzionSettingActionRow(
                    title = "Whose Calls to Keep",
                    summary = rulesSummary(state).text,
                    icon = Icons.Filled.Person,
                    onClick = { onNavigate(TzionDestination.WHOSE_CALLS) },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Messenger Calls",
                    summary = if (state.voipSupported) "${state.voipEnabled.size} app(s) enabled" else "Configure supported VoIP apps",
                    icon = Icons.Filled.Call,
                    onClick = { onNavigate(TzionDestination.MESSENGER_CALLS) },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Storage Management",
                    summary = state.folder,
                    icon = SettingsIcons.Folder,
                    onClick = { onNavigate(TzionDestination.STORAGE) },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Privacy & Security",
                    summary = "Offline daemon auth, pairing & reset",
                    icon = Icons.Filled.Lock,
                    onClick = { onNavigate(TzionDestination.PRIVACY) },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "About TzionX Voice",
                    summary = "Version ${state.appVersion} · Appearance · Licenses",
                    icon = Icons.Filled.Info,
                    onClick = { onNavigate(TzionDestination.ABOUT) },
                )
            }
        }
    }
}

/**
 * SCREEN 11: STORAGE MANAGEMENT
 */
@Composable
fun TzionStorageScreen(
    state: UiState,
    vm: MainViewModel,
    pickFolder: (android.net.Uri?) -> Unit,
    askForCallLog: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val totalUsed = remember(state.recordings, state.trashed) {
        TzionHelpers.totalStorageBytes(state.recordings, state.trashed)
    }
    val freeBytes = remember { TzionHelpers.availableDeviceStorageBytes(context) }

    var showFolderDialog by rememberSaveable { mutableStateOf(false) }
    var showNamesDialog by rememberSaveable { mutableStateOf(false) }
    var showAgeDialog by rememberSaveable { mutableStateOf(false) }
    var showShortDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteAllConfirm by rememberSaveable { mutableStateOf(false) }

    if (showFolderDialog) {
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text("Storage Folder") },
            text = { Text("Current location: ${state.folder}\n\nAll audio remains stored offline on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    showFolderDialog = false
                    pickFolder(vm.folderPickerStart())
                }) { Text("Choose Folder") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showFolderDialog = false
                        vm.useDefaultFolder()
                    }) { Text("Use Default") }
                    TextButton(onClick = { showFolderDialog = false }) { Text("Close") }
                }
            },
        )
    }
    if (showNamesDialog) {
        TzionChoiceDialog(
            title = "Filename Format",
            choices = FileNames.Format.entries,
            selected = state.fileNames,
            label = {
                when (it) {
                    FileNames.Format.DATE -> "Date & Time"
                    FileNames.Format.DATE_AND_CALLER -> "Date & Caller Name"
                    FileNames.Format.DATE_AND_NUMBER -> "Date & Phone Number"
                    FileNames.Format.HONOR -> "Honor Dialer Format"
                }
            },
            onChoose = {
                if (it != FileNames.Format.DATE && !state.canReadCallLog) askForCallLog()
                vm.setFileNames(it)
            },
            onDismiss = { showNamesDialog = false },
        )
    }
    if (showAgeDialog) {
        TzionChoiceDialog(
            title = "Auto-Delete Old Recordings",
            intro = "Starred/Kept items are never auto-deleted.",
            choices = Retention.AGE_CHOICES,
            selected = state.autoDeleteAfterDays,
            label = { if (it == 0) "Never" else "Older than ${ageWords(it)}" },
            onChoose = { vm.setAutoDelete(afterDays = it) },
            onDismiss = { showAgeDialog = false },
        )
    }
    if (showShortDialog) {
        TzionChoiceDialog(
            title = "Auto-Delete Short Clips",
            choices = Retention.SHORT_CHOICES,
            selected = state.autoDeleteShorterThan,
            label = { if (it == 0) "Off" else "Shorter than ${it}s" },
            onChoose = { vm.setAutoDelete(shorterThan = it) },
            onDismiss = { showShortDialog = false },
        )
    }
    if (showDeleteAllConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            title = { Text("Delete All Recordings?") },
            text = { Text("Moves all ${state.recordings.size} active recordings and voicemails to Trash (${Trash.DAYS}-day recovery window).") },
            confirmButton = {
                TextButton(onClick = {
                    haptics.tap()
                    showDeleteAllConfirm = false
                    vm.showAllRecordings()
                    vm.selectAllVisible()
                    vm.confirmDeleteSelected()
                }) { Text("Move All to Trash", color = p.coral) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirm = false }) { Text("Cancel") }
            },
        )
    }
    if (state.confirmingEmptyTrash) {
        AlertDialog(
            onDismissRequest = vm::cancelEmptyTrash,
            title = { Text("Empty Trash Permanently?") },
            text = { Text("Permanently erases ${state.trashed.size} item(s). This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { haptics.tap(); vm.confirmEmptyTrash() }) {
                    Text("Erase Forever", color = p.coral)
                }
            },
            dismissButton = {
                TextButton(onClick = vm::cancelEmptyTrash) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "Storage Management",
            subtitle = "Local disk footprint & retention",
            onBack = onBack,
            busy = state.busy,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TzionCard {
                TzionSectionHeader("Local Storage Footprint")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(TzionHelpers.formatBytes(totalUsed), style = MaterialTheme.typography.headlineMedium, color = p.accentCyan)
                        Text("${state.recordings.size} active · ${state.trashed.size} in Trash", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(TzionHelpers.formatBytes(freeBytes), style = MaterialTheme.typography.titleMedium, color = p.emerald)
                        Text("Device free space", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                    }
                }
                if (freeBytes in 1L until 200L * 1024L * 1024L) {
                    Surface(shape = RoundedCornerShape(10.dp), color = p.amberContainer) {
                        Text(
                            "Low storage warning: under 200 MB free on device. Consider archiving or emptying Trash.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.amber,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }

            TzionCard {
                TzionSectionHeader("Location & Retention Rules")
                TzionSettingActionRow(
                    title = "Save Folder",
                    summary = state.folder,
                    icon = SettingsIcons.Folder,
                    onClick = { showFolderDialog = true },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Filename Format",
                    summary = fileNamesProblem(state) ?: state.fileNames.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                    icon = Icons.Filled.Edit,
                    onClick = { showNamesDialog = true },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Auto-Delete Old Recordings",
                    summary = if (state.autoDeleteAfterDays == 0) "Never" else "Older than ${ageWords(state.autoDeleteAfterDays)}",
                    icon = SettingsIcons.Timer,
                    onClick = { showAgeDialog = true },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Auto-Delete Short Clips",
                    summary = if (state.autoDeleteShorterThan == 0) "Off" else "Shorter than ${state.autoDeleteShorterThan}s",
                    icon = SettingsIcons.Timer,
                    onClick = { showShortDialog = true },
                )
            }

            TzionCard {
                TzionSectionHeader("Cleanup & Trash (${state.trashed.size})")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { haptics.tap(); vm.restoreAll() },
                        enabled = !state.busy && state.trashed.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    ) { Text("Restore Trash") }
                    Button(
                        onClick = { haptics.tap(); vm.askEmptyTrash() },
                        enabled = state.trashed.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = p.coralContainer, contentColor = p.coral),
                        modifier = Modifier.weight(1f),
                    ) { Text("Empty Trash") }
                }
                if (state.recordings.isNotEmpty()) {
                    TextButton(
                        onClick = { haptics.tap(); showDeleteAllConfirm = true },
                        modifier = Modifier.align(Alignment.End),
                    ) { Text("Move All Active Recordings to Trash", color = p.coral) }
                }
            }
        }
    }
}

/**
 * SCREEN 12: PRIVACY & SECURITY SETTINGS
 */
@Composable
fun TzionPrivacyScreen(
    state: UiState,
    vm: MainViewModel,
    onNavigate: (TzionDestination) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val autoStart = state.autoStartLabel

    if (state.confirmingReset) {
        AlertDialog(
            onDismissRequest = vm::cancelReset,
            title = { Text("Reset Setup & Start Fresh?") },
            text = { Text(startFreshWords(handsBack = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)) },
            confirmButton = {
                TextButton(onClick = { haptics.tap(); vm.confirmReset() }) {
                    Text("Reset Setup", color = p.coral)
                }
            },
            dismissButton = {
                TextButton(onClick = vm::cancelReset) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "Privacy & Security",
            subtitle = "Zero-cloud architecture & debugging locks",
            onBack = onBack,
            busy = state.busy,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TzionCard(borderColor = p.emerald.copy(alpha = 0.45f)) {
                TzionStatusPill("LOCAL-ONLY GUARANTEE", p.emerald, p.emeraldContainer)
                Text("Zero Cloud & Mutual Loopback Auth", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Text(
                    "• Loopback 127.0.0.1 shell socket only (never bound to 0.0.0.0)\n" +
                        "• Mutual HMAC-SHA256 challenge-response handshake per session\n" +
                        "• Zero cloud telephony, zero AI telemetry, zero analytics SDKs\n" +
                        "• All greetings, call metadata, and audio remain private on device",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
            }

            TzionCard {
                TzionSectionHeader("Wireless Debugging & Shell Persistence")
                TzionSettingActionRow(
                    title = "When TzionX Voice Is Off",
                    summary = offModeTitle(state.offMode),
                    icon = SettingsIcons.Power,
                    onClick = { onNavigate(TzionDestination.WHEN_OFF) },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingSwitchRow(
                    title = "Keep Device Paired Across Restarts",
                    summary = keepPairedSummary(state),
                    checked = state.pairingKept,
                    onCheckedChange = vm::setKeepPaired,
                    icon = SettingsIcons.Link,
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingSwitchRow(
                    title = "Hide Debugging Notification",
                    summary = state.debugNotificationProblem?.let(::grantProblem)
                        ?: "Suppresses Android's 'Wireless debugging connected' banner",
                    summaryColor = if (state.debugNotificationProblem != null) p.coral else p.textSecondary,
                    checked = state.debugNotificationHidden,
                    onCheckedChange = vm::setHideDebugNotification,
                    icon = SettingsIcons.Hidden,
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingSwitchRow(
                    title = "Start Without Wi-Fi (Open Loopback Port)",
                    summary = startWithoutWifiSummary(state),
                    checked = state.startWithoutWifi,
                    onCheckedChange = vm::setStartWithoutWifi,
                    icon = SettingsIcons.WifiOff,
                )
                if (autoStart != null) {
                    HorizontalDivider(color = p.borderSubtle)
                    TzionSettingActionRow(
                        title = "Background Execution & Restart Recovery",
                        summary = surviveSummary(autoStart),
                        icon = Icons.Filled.Refresh,
                        onClick = { AutoStart.open(context) },
                    )
                }
            }

            TzionCard {
                TzionSectionHeader("Notifications, Output & Reset")
                TzionSettingSwitchRow(
                    title = "After-Call & Voicemail Alerts",
                    summary = if (state.afterCallNotice) "Shows notification with Play, Share & Delete" else "Alerts only for silent recordings",
                    checked = state.afterCallNotice,
                    onCheckedChange = vm::setAfterCallNotice,
                    icon = Icons.Filled.Notifications,
                )
                HorizontalDivider(color = p.borderSubtle)
                if (state.earpieceAvailable) {
                    TzionSettingActionRow(
                        title = "Playback Routing",
                        summary = playThroughLabel(state.playThrough, state.raiseAvailable),
                        icon = Icons.Filled.Settings,
                        onClick = null,
                    )
                    HorizontalDivider(color = p.borderSubtle)
                }
                TzionSettingActionRow(
                    title = "Quick Settings Tile",
                    summary = if (state.tileAdded) "Added to Quick Settings panel" else "Tap to add TzionX Voice tile",
                    icon = SettingsIcons.Tile,
                    onClick = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        { requestQuickTile(context, vm::onTileAddAnswer) }
                    } else {
                        null
                    },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Start Fresh / Reset Pairing",
                    summary = "Clears pairing trust & permissions setup (recordings kept)",
                    titleColor = p.coral,
                    iconTint = p.coral,
                    icon = SettingsIcons.Restore,
                    onClick = vm::askReset,
                )
            }
        }
    }
}

/**
 * SCREEN 13: ABOUT TZIONX VOICE
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TzionAboutScreen(
    state: UiState,
    vm: MainViewModel,
    onRevisitOnboarding: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val lookChoice = LocalLookChoice.current
    var licenseAsset by remember { mutableStateOf<Pair<String, String>?>(null) }

    licenseAsset?.let { (title, path) ->
        val content = remember(path) { TzionHelpers.readAssetText(context, path) }
        AlertDialog(
            onDismissRequest = { licenseAsset = null },
            title = { Text(title) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { licenseAsset = null }) { Text("Close") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "About TzionX Voice",
            subtitle = "Release v${state.appVersion}",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TzionCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    TzionLogoEmblem(size = 58.dp)
                    Column {
                        Text("TzionX Voice", style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                        Text("Your calls. Your messages. Your control.", style = MaterialTheme.typography.bodySmall, color = p.accentCyan)
                        Text("Designed and developed by TzionX.", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                    }
                }
                HorizontalDivider(color = p.borderSubtle)
                Text(
                    "Offline native-style Android answering machine powered by a local shell-privileged voice audio capture & greeting engine.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { haptics.tap(); onRevisitOnboarding() },
                        modifier = Modifier.weight(1f),
                    ) { Text("Onboarding Guide") }
                    FilledTonalButton(
                        onClick = { haptics.tap(); onOpenDiagnostics() },
                        modifier = Modifier.weight(1f),
                    ) { Text("Diagnostics") }
                }
            }

            // Theme selector: Dark Navy (default) / Light / System
            TzionCard {
                TzionSectionHeader("Appearance")
                Text(
                    "Choose Dark Navy & Charcoal, Light, or match your system.",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        LightDark.DARK to "Dark Navy",
                        LightDark.LIGHT to "Light",
                        LightDark.PHONE to "System Default",
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = lookChoice.lightDark == mode,
                            onClick = { haptics.tap(); vm.setLightDark(mode) },
                            label = { Text(label) },
                        )
                    }
                }
            }

            // Legal & Open-Source Attribution
            TzionCard {
                TzionSectionHeader("Open-Source Licenses & Attribution")
                Text(
                    "TzionX Voice integrates open-source JemRec (Copyright 2026 Yevhen Yemchynskyi, Apache-2.0), scrcpy (Apache-2.0), libadb-android (Apache-2.0 / BSD-3-Clause / MIT), spake2-android (LGPL-3.0), BouncyCastle (MIT), and Conscrypt (Apache-2.0). Full bundled license notices are available offline below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
                TzionSettingActionRow(
                    title = "Third-Party Notices (NOTICES.txt)",
                    summary = "Complete copyright and build attributions",
                    icon = Icons.Filled.Info,
                    onClick = { licenseAsset = "Third-Party Notices" to "licenses/NOTICES.txt" },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "Apache License 2.0",
                    summary = "JemRec, libadb-android, scrcpy, Conscrypt, AndroidX",
                    icon = Icons.Filled.Lock,
                    onClick = { licenseAsset = "Apache License 2.0" to "licenses/Apache-2.0.txt" },
                )
                HorizontalDivider(color = p.borderSubtle)
                TzionSettingActionRow(
                    title = "GNU LGPL v3.0 & GPL v3.0",
                    summary = "spake2-android Wireless Debugging pairing library",
                    icon = Icons.Filled.Lock,
                    onClick = { licenseAsset = "GNU LGPL v3.0" to "licenses/LGPL-3.0.txt" },
                )
            }
        }
    }
}

private fun requestQuickTile(context: Context, onAnswered: (Int) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    runCatching {
        context.getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(context, RecorderTile::class.java),
            "TzionX Voice",
            AndroidDrawableIcon.createWithResource(context, R.drawable.ic_tile),
            context.mainExecutor,
        ) { result ->
            Log.i("TzionXVoice", "tile add answer=$result")
            onAnswered(result)
        }
    }
}
