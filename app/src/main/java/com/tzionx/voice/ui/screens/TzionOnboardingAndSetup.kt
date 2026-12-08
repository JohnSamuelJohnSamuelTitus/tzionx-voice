package com.tzionx.voice.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jemcik.jemrec.adb.AdbTransport
import com.jemcik.jemrec.setup.PairingNotification
import com.jemcik.jemrec.setup.Setup
import com.jemcik.jemrec.setup.SetupStep
import com.jemcik.jemrec.system.AutoStart
import com.jemcik.jemrec.system.DeviceSkin
import com.jemcik.jemrec.system.GlobalSettings
import com.jemcik.jemrec.system.ShellGrant
import com.jemcik.jemrec.ui.MainViewModel
import com.jemcik.jemrec.ui.UiState
import com.jemcik.jemrec.ui.pairingDays
import com.jemcik.jemrec.ui.rememberPermissionRequest
import com.jemcik.jemrec.ui.tap
import com.tzionx.voice.ui.TzionCard
import com.tzionx.voice.ui.TzionLogoEmblem
import com.tzionx.voice.ui.TzionSectionHeader
import com.tzionx.voice.ui.TzionStatusPill
import com.tzionx.voice.ui.TzionTopBar
import com.tzionx.voice.ui.theme.TzionColors

/**
 * SCREEN 1: SPLASH SCREEN
 */
@Composable
fun TzionSplashScreen(
    statusMessage: String = "Initializing offline voicemail engine…",
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(p.navyDeep, p.navySurface, p.navyDeep),
                ),
            )
            .systemBarsPadding()
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TzionLogoEmblem(size = 96.dp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "TzionX Voice",
                style = MaterialTheme.typography.displaySmall,
                color = p.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Your calls. Your messages. Your control.",
                style = MaterialTheme.typography.titleSmall,
                color = p.accentCyan,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 2.5.dp,
                color = p.accentCyan,
            )
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "100% Offline • Zero Cloud • Zero AI",
                style = MaterialTheme.typography.labelSmall,
                color = p.textSecondary,
            )
            Text(
                text = "Designed and developed by TzionX.",
                style = MaterialTheme.typography.labelMedium,
                color = p.textPrimary.copy(alpha = 0.85f),
            )
        }
    }
}

/**
 * SCREEN 2: ONBOARDING
 */
@Composable
fun TzionOnboardingScreen(
    onFinish: () -> Unit,
    canSkipBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    var page by rememberSaveable { mutableIntStateOf(0) }
    val totalPages = 4

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        if (canSkipBack && onBack != null) {
            TzionTopBar(title = "About the Voicemail Engine", onBack = onBack)
        } else {
            Spacer(Modifier.systemBarsPadding())
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TzionLogoEmblem(size = 40.dp)
                    Column {
                        Text("TzionX Voice", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                        Text("Step ${page + 1} of $totalPages", style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
                    }
                }
                if (!canSkipBack) {
                    TextButton(onClick = { haptics.tap(); onFinish() }) {
                        Text("Skip")
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (page + 1) / totalPages.toFloat() },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = p.accentCyan,
                trackColor = p.borderSubtle,
            )

            when (page) {
                0 -> OnboardingSlide(
                    badge = "OFFLINE ANSWERING MACHINE",
                    badgeColor = p.accentCyan,
                    badgeContainer = p.accentCyan.copy(alpha = 0.14f),
                    icon = Icons.Filled.Phone,
                    title = "Real Automatic Voicemail on Your Device",
                    description = "When you cannot answer an incoming cellular call within your chosen ring delay, TzionX Voice automatically picks up, plays your locally stored greeting and beep directly into the call, and records the caller's message right on your phone.",
                    bullets = listOf(
                        "Answers unanswered cellular calls after your configured delay (3–30s).",
                        "Transmits your custom greeting & tone cleanly to the caller.",
                        "Lets you pick up live mid-message anytime via the notification.",
                    ),
                )
                1 -> OnboardingSlide(
                    badge = "PRIVACY ARCHITECTURE",
                    badgeColor = p.emerald,
                    badgeContainer = p.emeraldContainer,
                    icon = Icons.Filled.Lock,
                    title = "Zero Cloud. Zero Servers. Zero Subscriptions.",
                    description = "Your calls and messages never leave your device. TzionX Voice connects exclusively to its local shell capture daemon over 127.0.0.1 loopback secured by mutual HMAC-SHA256 authentication.",
                    bullets = listOf(
                        "No cloud telephony gateways, bots, or third-party servers.",
                        "Audio recordings are saved locally in Ogg/Opus format.",
                        "No microphone permission held by the UI app — local shell UID capture.",
                    ),
                )
                2 -> OnboardingSlide(
                    badge = "ONE-TIME SETUP",
                    badgeColor = p.accentIndigo,
                    badgeContainer = p.accentIndigo.copy(alpha = 0.16f),
                    icon = Icons.Filled.Build,
                    title = "How Local Shell Permissions Work",
                    description = "Modern Android restricts third-party apps from capturing voice-call uplink/downlink audio directly. TzionX Voice uses Android's built-in Wireless Debugging once during setup—no PC or USB cable required.",
                    bullets = listOf(
                        "Grant Notification & Storage/Audio permissions so alerts & inbox work.",
                        "Optionally allow Call Log & Contacts to match caller names and photos.",
                        "Pair Wireless Debugging using the 6-digit code in your notification shade.",
                    ),
                )
                else -> OnboardingSlide(
                    badge = "DEVICE CAPABILITY AUDIT",
                    badgeColor = p.amber,
                    badgeContainer = p.amberContainer,
                    icon = Icons.Filled.Info,
                    title = "Honest Device & Carrier Compatibility",
                    description = "Detected device: ${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT}). Voice-call injection and VoLTE audio routing depend on carrier/OEM hardware.",
                    bullets = listOf(
                        "Requires cellular signal & device powered on (cannot answer when switched off).",
                        "If carrier voicemail picks up earlier than your delay, shorten delay in Settings.",
                        "Use the built-in Diagnostics & Live Test Call wizard right after setup to verify.",
                    ),
                )
            }
        }

        Surface(
            color = p.navySurface,
            border = BorderStroke(1.dp, p.borderSubtle),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (page > 0) {
                    OutlinedButton(
                        onClick = { haptics.tap(); page-- },
                        modifier = Modifier.weight(1f),
                    ) { Text("Back") }
                }
                Button(
                    onClick = {
                        haptics.tap()
                        if (page < totalPages - 1) page++ else onFinish()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (page < totalPages - 1) "Next" else "Continue to Setup")
                }
            }
        }
    }
}

@Composable
private fun OnboardingSlide(
    badge: String,
    badgeColor: Color,
    badgeContainer: Color,
    icon: ImageVector,
    title: String,
    description: String,
    bullets: List<String>,
) {
    val p = TzionColors.palette
    TzionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeContainer,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = badgeColor)
                }
            }
            TzionStatusPill(label = badge, color = badgeColor, container = badgeContainer)
        }
        Spacer(Modifier.height(2.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
        HorizontalDivider(color = p.borderSubtle)
        bullets.forEach { bullet ->
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(18.dp).padding(top = 2.dp),
                )
                Text(bullet, style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
            }
        }
    }
}

/**
 * SCREEN 3: PERMISSIONS & SETUP WIZARD
 * Handles permissions, debugging notification choice, keep-paired policy,
 * OEM background execution exemption, and Developer Options activation.
 */
@Composable
fun TzionPermissionsSetupScreen(
    state: UiState,
    vm: MainViewModel,
    onOpenOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val permissionLauncher = rememberPermissionRequest { vm.refreshSetup() }

    val progressFraction = when (state.step) {
        SetupStep.CHECKING -> 0.1f
        SetupStep.NEEDS_PERMISSIONS -> 0.25f
        SetupStep.NEEDS_DEBUGGING_CHOICE -> 0.4f
        SetupStep.NEEDS_KEEP_PAIRED_CHOICE -> 0.52f
        SetupStep.NEEDS_BACKGROUND_CHOICE -> 0.65f
        SetupStep.NEEDS_DEVELOPER_OPTIONS -> 0.78f
        else -> 0.85f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "Permissions & Setup",
            subtitle = "Local engine configuration",
            busy = state.busy,
            actions = {
                TextButton(onClick = { haptics.tap(); onOpenOnboarding() }) {
                    Text("Guide")
                }
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = p.accentCyan,
                trackColor = p.borderSubtle,
            )

            // Checklist overview
            TzionCard {
                Text("Setup Checklist", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                ChecklistItem("Runtime notifications & media access", state.step != SetupStep.NEEDS_PERMISSIONS && state.step != SetupStep.CHECKING)
                ChecklistItem("USB & pairing persistence preferences", state.step.ordinal > SetupStep.NEEDS_KEEP_PAIRED_CHOICE.ordinal)
                ChecklistItem("OEM background / battery optimization", state.step.ordinal > SetupStep.NEEDS_BACKGROUND_CHOICE.ordinal)
                ChecklistItem("Android Developer Options", state.step.ordinal > SetupStep.NEEDS_DEVELOPER_OPTIONS.ordinal)
                ChecklistItem("Wireless Debugging ADB pairing", state.step == SetupStep.READY)
            }

            when (state.step) {
                SetupStep.CHECKING -> TzionCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text("Inspecting device permissions & shell state…", color = p.textPrimary)
                    }
                }

                SetupStep.NEEDS_PERMISSIONS -> TzionCard {
                    TzionStatusPill("STEP 1 • RUNTIME PERMISSIONS", p.accentCyan, p.accentCyan.copy(alpha = 0.14f))
                    Text("Allow Notifications & Media Access", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Text(
                        "TzionX Voice needs notification permission to show incoming call/voicemail alerts and Wireless Debugging pairing prompts, plus media access to display locally saved recordings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                    Text(
                        "Note: TzionX Voice does NOT request Microphone permission here—audio capture runs inside the shell daemon.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.emerald,
                    )
                    Button(
                        onClick = { haptics.tap(); permissionLauncher.launch(Setup.ASK_PERMISSIONS) },
                        enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Grant Permissions") }
                }

                SetupStep.NEEDS_DEBUGGING_CHOICE -> TzionCard {
                    TzionStatusPill("STEP 2 • DEBUGGING VISIBILITY", p.accentIndigo, p.accentIndigo.copy(alpha = 0.16f))
                    Text("USB Debugging & System Reminder", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Text(
                        "USB Debugging keeps Android's local adbd bridge active so TzionX Voice can start its shell audio daemon without a PC. Wireless Debugging is only turned on briefly during daemon startup.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                    Text(
                        "Should TzionX Voice hide Android's ongoing 'Wireless debugging connected' notification?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { haptics.tap(); vm.setHideDebugNotification(false) },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) { Text("Keep Visible") }
                        Button(
                            onClick = { haptics.tap(); vm.setHideDebugNotification(true) },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) { Text("Hide Notice") }
                    }
                }

                SetupStep.NEEDS_KEEP_PAIRED_CHOICE -> TzionCard {
                    TzionStatusPill("STEP 3 • PAIRING PERSISTENCE", p.accentCyan, p.accentCyan.copy(alpha = 0.14f))
                    Text("Keep Device Paired Across Reboots", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Text(
                        "Android automatically expires ADB authorizations after ${pairingDays(state.pairingDays)} unless 'Disable adb authorization timeout' is enabled.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { haptics.tap(); vm.setKeepPaired(false) },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) { Text("Leave Timeout") }
                        Button(
                            onClick = { haptics.tap(); vm.setKeepPaired(true) },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) { Text("Keep Paired") }
                    }
                }

                SetupStep.NEEDS_BACKGROUND_CHOICE -> TzionCard {
                    val generic = AutoStart.screenFor(null, null)
                    val launch = state.backgroundLabel ?: generic.label
                    val instruction = state.backgroundInstruction ?: generic.instruction
                    TzionStatusPill("STEP 4 • BACKGROUND RELIABILITY", p.amber, p.amberContainer)
                    Text("Allow Background & Reboot Recovery", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Text(
                        "On Samsung One UI and similar Android skins, aggressive battery optimization can stop the answering monitor between calls or prevent post-reboot recovery.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                    StepBox("1. Tap '$launch' below.\n2. $instruction\n3. Return to TzionX Voice.")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { haptics.tap(); vm.confirmBackgroundChoice() },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) { Text("Skip for Now") }
                        Button(
                            onClick = { haptics.tap(); vm.openBackgroundSettings() },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) { Text(launch) }
                    }
                }

                SetupStep.NEEDS_DEVELOPER_OPTIONS -> TzionCard {
                    TzionStatusPill("STEP 5 • DEVELOPER OPTIONS", p.accentCyan, p.accentCyan.copy(alpha = 0.14f))
                    Text("Enable Developer Options", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Text(
                        "Developer Options unlocks Wireless Debugging on your phone. Nothing about your daily phone behavior changes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                    StepBox(
                        "1. Tap 'Open About Phone' below.\n" +
                            "2. On Samsung One UI, tap 'Software information', then tap 'Build number' 7 times.\n" +
                            "3. Enter your lock screen PIN if prompted.\n" +
                            "4. Return to TzionX Voice — it advances automatically.",
                    )
                    Button(
                        onClick = { haptics.tap(); Setup.openAboutPhone(context) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Open About Phone") }
                    if (state.developerOptionsHidden) {
                        TextButton(
                            onClick = { haptics.tap(); vm.confirmDeveloperOptions() },
                            enabled = !state.busy,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Developer Options are already on") }
                    }
                }

                else -> Unit
            }

            if (state.log.isNotEmpty()) {
                SetupLogCard(state.log)
            }
        }
    }
}

/**
 * SCREEN 4: WIRELESS DEBUGGING PAIRING WIZARD
 * Handles NEEDS_PAIRING, NEEDS_CONNECTION, and FINISHING cleanly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TzionWirelessPairingScreen(
    state: UiState,
    vm: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val skin = remember { DeviceSkin.current() }
    val bothOn = state.usbDebugging != GlobalSettings.Reading.OFF && state.wirelessDebuggingOn

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "Wireless Debugging Wizard",
            subtitle = when (state.step) {
                SetupStep.NEEDS_PAIRING -> "Pair local ADB channel"
                SetupStep.NEEDS_CONNECTION -> "Connect to local adbd"
                SetupStep.FINISHING -> "Granting & launching daemon"
                else -> "Pairing"
            },
            busy = state.busy,
            actions = {
                TextButton(onClick = { haptics.tap(); vm.refreshSetup() }) {
                    Text("Refresh")
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Live transport flags card
            TzionCard {
                Text("Channel Diagnostics", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val usbOk = state.usbDebugging != GlobalSettings.Reading.OFF
                    TzionStatusPill(
                        label = when (state.usbDebugging) {
                            GlobalSettings.Reading.ON -> "USB Debugging: ON"
                            GlobalSettings.Reading.UNKNOWN -> "USB Debugging: Hidden"
                            GlobalSettings.Reading.OFF -> "USB Debugging: OFF"
                        },
                        color = if (usbOk) p.emerald else p.coral,
                        container = if (usbOk) p.emeraldContainer else p.coralContainer,
                    )
                    TzionStatusPill(
                        label = if (state.wirelessDebuggingOn) "Wireless Debugging: ON" else "Wireless Debugging: OFF",
                        color = if (state.wirelessDebuggingOn) p.emerald else p.amber,
                        container = if (state.wirelessDebuggingOn) p.emeraldContainer else p.amberContainer,
                    )
                    TzionStatusPill(
                        label = if (state.connected) "ADB Session: Linked" else "ADB Session: Waiting",
                        color = if (state.connected) p.emerald else p.textSecondary,
                        container = if (state.connected) p.emeraldContainer else p.charcoalElevated,
                    )
                }
            }

            when (state.step) {
                SetupStep.NEEDS_PAIRING -> {
                    TzionCard {
                        TzionStatusPill("WIRELESS PAIRING", p.accentCyan, p.accentCyan.copy(alpha = 0.14f))
                        Text(
                            if (bothOn) "Pair with 6-Digit Code" else "Enable Debugging & Pair",
                            style = MaterialTheme.typography.titleLarge,
                            color = p.textPrimary,
                        )
                        if (state.pairingLost) {
                            Text(
                                "Previously stored Wireless Debugging trust was removed by Android. Pair again to restore the daemon—your recordings and settings remain untouched.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = p.amber,
                            )
                        }
                        if (!state.wirelessDebuggingOn) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = p.amberContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    "Connect to Wi-Fi first: Android only enables Wireless Debugging while connected to a Wi-Fi network.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.amber,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        if (state.systemOptimizationSwitch) {
                            Text(
                                "Important: Enable '${ShellGrant.SWITCH}' inside Developer Options before pairing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = p.amber,
                            )
                        }
                        if (state.pairingNotificationsBlocked) {
                            Text(
                                "Notifications are blocked, so the inline pairing code box cannot appear in your shade. Turn notifications on first.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = p.coral,
                            )
                            FilledTonalButton(
                                onClick = {
                                    haptics.tap()
                                    PairingNotification.openNotificationSettings(context)
                                },
                            ) { Text("Turn On Notifications") }
                        }
                        StepBox(
                            buildString {
                                appendLine("1. Tap 'Open Developer Options' below (${skin.developerOptionsHint}).")
                                if (!bothOn) {
                                    appendLine("2. Turn ON both 'USB debugging' and 'Wireless debugging' (any order).")
                                    appendLine("3. Open 'Wireless debugging' -> 'Pair device with pairing code'. Keep that code popup visible!")
                                    appendLine("4. Swipe down the notification shade, tap 'Enter code' on the TzionX Voice notification, and submit the 6 digits.")
                                } else {
                                    appendLine("2. Open 'Wireless debugging' -> 'Pair device with pairing code'. Keep that code popup visible!")
                                    appendLine("3. Swipe down the notification shade, tap 'Enter code' on the TzionX Voice notification, and submit the 6 digits.")
                                }
                                append("5. Wait a moment while pairing completes automatically, then return here.")
                            },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    haptics.tap()
                                    vm.showPairingNotification()
                                    Setup.openSettings(context)
                                },
                                enabled = !state.busy,
                                modifier = Modifier.weight(1f),
                            ) { Text("Open Settings") }
                            OutlinedButton(
                                onClick = { haptics.tap(); vm.startPairingNotification() },
                                enabled = !state.busy,
                                modifier = Modifier.weight(1f),
                            ) { Text("Show Code Box") }
                        }
                    }
                }

                SetupStep.NEEDS_CONNECTION -> {
                    TzionCard {
                        TzionStatusPill("SESSION RECOVERY", p.accentIndigo, p.accentIndigo.copy(alpha = 0.16f))
                        Text("Connect to Local adbd", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                        when {
                            !bothOn -> {
                                Text(
                                    "Your key is paired, but one or both debugging switches are currently off.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.textSecondary,
                                )
                                StepBox(
                                    "1. Tap 'Reconnect in Settings' below.\n" +
                                        "2. Toggle ON USB debugging and Wireless debugging.\n" +
                                        "3. Wait 3 seconds while TzionX Voice links automatically, then return.",
                                )
                                Button(
                                    onClick = {
                                        haptics.tap()
                                        vm.reconnect()
                                        Setup.openSettings(context)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text("Reconnect in Settings") }
                            }
                            state.connectOutcome == AdbTransport.ConnectOutcome.REFUSED -> {
                                Text(
                                    "Wireless Debugging rejected the saved key. Pair again to authorize this installation.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.coral,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { haptics.tap(); vm.pairAgain() },
                                        enabled = !state.busy,
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Pair Again") }
                                    OutlinedButton(
                                        onClick = { haptics.tap(); vm.copySetupReport() },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Copy Report") }
                                }
                            }
                            state.connectOutcome == AdbTransport.ConnectOutcome.NOT_FOUND ||
                                state.connectOutcome == AdbTransport.ConnectOutcome.UNPROVED -> {
                                Text(
                                    "Wireless Debugging is toggled on, but adbd did not respond on loopback. Toggle Wireless Debugging OFF then ON in Settings.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.amber,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            haptics.tap()
                                            vm.reconnect()
                                            Setup.openSettings(context)
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Open Settings") }
                                    OutlinedButton(
                                        onClick = { haptics.tap(); vm.copySetupReport() },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Copy Report") }
                                }
                            }
                            else -> {
                                Text(
                                    "Both switches are active, but the ADB session hasn't connected yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.textSecondary,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { haptics.tap(); vm.reconnect() },
                                        enabled = !state.busy,
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Try Again") }
                                    OutlinedButton(
                                        onClick = { haptics.tap(); vm.copySetupReport() },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Copy Report") }
                                }
                            }
                        }
                    }
                }

                SetupStep.FINISHING -> {
                    TzionCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (state.finishFailed == null || state.busy) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            }
                            Text("Finalizing Shell Capture Daemon", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                        }
                        val failed = state.finishFailed
                        if (failed == null) {
                            Text(
                                "Paired successfully! Granting privileged call/settings permissions and launching the local shell audio engine…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = p.textSecondary,
                            )
                        } else {
                            Text(
                                "Paired, but launching the daemon failed: $failed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = p.coral,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(onClick = { haptics.tap(); vm.retryFinish() }, enabled = !state.busy) {
                                    Text("Retry")
                                }
                                OutlinedButton(onClick = { haptics.tap(); Setup.openSettings(context) }) {
                                    Text("Open Settings")
                                }
                                TextButton(onClick = { haptics.tap(); vm.copySetupReport() }) {
                                    Text("Copy Report")
                                }
                            }
                        }
                    }
                }

                else -> Unit
            }

            if (state.log.isNotEmpty()) {
                SetupLogCard(state.log)
            }
        }
    }
}

@Composable
private fun ChecklistItem(label: String, done: Boolean) {
    val p = TzionColors.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = if (done) p.emeraldContainer else p.charcoalElevated,
            modifier = Modifier.size(22.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = if (done) p.emerald else p.textSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (done) p.textPrimary else p.textSecondary,
        )
    }
}

@Composable
private fun StepBox(text: String) {
    val p = TzionColors.palette
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = p.charcoalElevated,
        border = BorderStroke(1.dp, p.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = p.textPrimary,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@Composable
private fun SetupLogCard(log: String) {
    val p = TzionColors.palette
    TzionCard(containerColor = p.navySurface) {
        TzionSectionHeader("Recent Activity Log")
        Text(
            text = log.trim().lines().takeLast(6).joinToString("\n"),
            style = MaterialTheme.typography.bodySmall,
            color = p.textSecondary,
        )
    }
}
