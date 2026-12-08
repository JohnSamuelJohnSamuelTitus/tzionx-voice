package com.tzionx.voice.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jemcik.jemrec.answering.Greeting
import com.jemcik.jemrec.calls.CallHistory
import com.jemcik.jemrec.playback.Output
import com.jemcik.jemrec.recordings.Recording
import com.jemcik.jemrec.recordings.Trash
import com.jemcik.jemrec.ui.CallerAvatar
import com.jemcik.jemrec.ui.EarpieceIcons
import com.jemcik.jemrec.ui.Instruction
import com.jemcik.jemrec.ui.LocalNow
import com.jemcik.jemrec.ui.MainViewModel
import com.jemcik.jemrec.ui.RecorderStatus
import com.jemcik.jemrec.ui.SettingsIcons
import com.jemcik.jemrec.ui.UiState
import com.jemcik.jemrec.ui.WaveformScrubber
import com.jemcik.jemrec.ui.instruction
import com.jemcik.jemrec.ui.recorderStatus
import com.jemcik.jemrec.ui.tap
import com.tzionx.voice.ui.DEFAULT_GREETING_SCRIPT
import com.tzionx.voice.ui.TzionCard
import com.tzionx.voice.ui.TzionHelpers
import com.tzionx.voice.ui.TzionPrefs
import com.tzionx.voice.ui.TzionSectionHeader
import com.tzionx.voice.ui.TzionStatusPill
import com.tzionx.voice.ui.TzionTopBar
import com.tzionx.voice.ui.theme.TzionColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TzionDestination {
    DASHBOARD,
    INBOX,
    GREETING,
    ANSWERING_SETTINGS,
    DIAGNOSTICS,
    STORAGE,
    PRIVACY,
    ABOUT,
    WHOSE_CALLS,
    MESSENGER_CALLS,
    WHEN_OFF,
}

enum class InboxFilter {
    ALL,
    VOICEMAILS,
    UNREAD,
    SAVED,
    DELETED,
    CALL_LOG,
}

/**
 * SCREEN 6: DASHBOARD
 */
@Composable
fun TzionDashboardScreen(
    state: UiState,
    vm: MainViewModel,
    readNames: Set<String>,
    onNavigate: (TzionDestination) -> Unit,
    onOpenPlayer: (Recording) -> Unit,
    onAskNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val answerState by vm.answer.state.collectAsStateWithLifecycle()

    val recorderStatus = recorderStatus(state)
    val hint = instruction(state)
    val voicemails = remember(state.recordings) { state.recordings.filter { it.message } }
    val unreadVoicemails = remember(voicemails, readNames) { voicemails.count { it.name !in readNames } }
    val totalUsedBytes = remember(state.recordings, state.trashed) {
        TzionHelpers.totalStorageBytes(state.recordings, state.trashed)
    }
    val recentMessages = remember(state.recordings) {
        val msgs = state.recordings.filter { it.message }
        (msgs.ifEmpty { state.recordings }).take(4)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "TzionX Voice",
            subtitle = "Your calls. Your messages. Your control.",
            busy = state.busy,
            actions = {
                IconButton(onClick = { haptics.tap(); onNavigate(TzionDestination.DIAGNOSTICS) }) {
                    Icon(Icons.Filled.Build, contentDescription = "Diagnostics", tint = p.accentCyan)
                }
                IconButton(onClick = { haptics.tap(); onNavigate(TzionDestination.ABOUT) }) {
                    Icon(Icons.Filled.Info, contentDescription = "About", tint = p.textSecondary)
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Capture Daemon & Answering Status Hero Card
            TzionCard(
                containerColor = p.charcoalCard,
                borderColor = when (recorderStatus) {
                    RecorderStatus.READY -> if (answerState.enabled) p.emerald.copy(alpha = 0.5f) else p.accentCyan.copy(alpha = 0.45f)
                    RecorderStatus.STARTING, RecorderStatus.CHECKING -> p.amber.copy(alpha = 0.5f)
                    RecorderStatus.OFF -> p.borderSubtle
                    RecorderStatus.CANNOT -> p.coral.copy(alpha = 0.55f)
                },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val (statusLabel, statusColor, statusBg) = when (recorderStatus) {
                        RecorderStatus.READY -> Triple(
                            if (answerState.enabled) "Answering Machine Active" else "Capture Engine Ready",
                            p.emerald,
                            p.emeraldContainer,
                        )
                        RecorderStatus.STARTING -> Triple("Starting Daemon…", p.amber, p.amberContainer)
                        RecorderStatus.CHECKING -> Triple("Checking Engine…", p.accentCyan, p.accentCyan.copy(alpha = 0.14f))
                        RecorderStatus.OFF -> Triple("Engine Switched Off", p.textSecondary, p.charcoalElevated)
                        RecorderStatus.CANNOT -> Triple("Action Required", p.coral, p.coralContainer)
                    }
                    TzionStatusPill(statusLabel, statusColor, statusBg)
                    Switch(
                        checked = state.enabled,
                        onCheckedChange = { on -> haptics.tap(); vm.toggleRecording(on) },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = when {
                                !state.enabled -> "Enable the capture engine to answer missed calls and save voicemail."
                                answerState.paused != null -> "Auto-answering paused temporarily after an emergency call."
                                answerState.enabled -> "Answers missed calls after ${answerState.delay}s with your greeting."
                                answerState.blocked != null -> answerState.blocked ?: "Complete checks & greeting to activate auto-answering."
                                else -> "Calls are recorded, but automatic answering is currently paused."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textPrimary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = answerState.enabled,
                        enabled = answerState.enabled || answerState.blocked == null,
                        onCheckedChange = { on -> haptics.tap(); vm.answer.setEnabled(on) },
                    )
                }

                if (hint != null && hint != Instruction.SWITCH_ON && hint != Instruction.SWITCH_ON_OVER_WIFI) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = p.charcoalElevated,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = when (hint) {
                                    Instruction.ALLOW_WIFI -> "Android has not allowed Wireless Debugging on this Wi-Fi."
                                    Instruction.JOIN_WIFI -> "Join Wi-Fi briefly so the shell daemon can restart."
                                    Instruction.PAIR_AGAIN -> "Wireless Debugging trust was reset. Pair again to continue."
                                    Instruction.START_AGAIN -> "Shell daemon is stopped. Tap to start."
                                    Instruction.TURN_ON_NOTIFICATIONS -> "Enable notifications so Ask-First prompts can appear."
                                    Instruction.ALLOW_BACKGROUND -> "Disable battery restrictions so calls are never missed."
                                    Instruction.SWITCH_ON, Instruction.SWITCH_ON_OVER_WIFI -> ""
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = p.amber,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                            )
                            hint.tap?.let { actionLabel ->
                                FilledTonalButton(
                                    onClick = {
                                        haptics.tap()
                                        when (hint) {
                                            Instruction.ALLOW_WIFI -> vm.allowThisWifi()
                                            Instruction.PAIR_AGAIN -> vm.pairAgain()
                                            Instruction.START_AGAIN -> vm.startAgain()
                                            Instruction.TURN_ON_NOTIFICATIONS -> onAskNotifications()
                                            Instruction.ALLOW_BACKGROUND -> vm.openBackgroundSettings()
                                            else -> Unit
                                        }
                                    },
                                ) { Text(actionLabel) }
                            }
                        }
                    }
                }
            }

            // Metrics Grid (Total, Unread, Greeting, Storage Used)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DashboardMetricCard(
                    label = "Voicemails",
                    value = "${voicemails.size}",
                    sub = "${state.recordings.size} total calls",
                    accent = p.accentCyan,
                    onClick = { onNavigate(TzionDestination.INBOX) },
                    modifier = Modifier.weight(1f),
                )
                DashboardMetricCard(
                    label = "Unread",
                    value = "$unreadVoicemails",
                    sub = if (unreadVoicemails == 0) "All caught up" else "Tap to listen",
                    accent = if (unreadVoicemails > 0) p.emerald else p.textSecondary,
                    onClick = { onNavigate(TzionDestination.INBOX) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DashboardMetricCard(
                    label = "Storage Used",
                    value = TzionHelpers.formatBytes(totalUsedBytes),
                    sub = if (state.trashed.isEmpty()) "Local offline storage" else "${state.trashed.size} in Trash",
                    accent = p.accentIndigo,
                    onClick = { onNavigate(TzionDestination.STORAGE) },
                    modifier = Modifier.weight(1f),
                )
                DashboardMetricCard(
                    label = "Greeting",
                    value = answerState.greetingSeconds?.let { TzionHelpers.formatSeconds(it.toInt().coerceAtLeast(1)) } ?: "Not Set",
                    sub = if (answerState.stageOne?.possible == true) "Audio checks passed" else "Tap to manage",
                    accent = if (answerState.greetingSeconds != null) p.emerald else p.amber,
                    onClick = { onNavigate(TzionDestination.GREETING) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Recent Messages / Recordings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TzionSectionHeader("Recent Messages & Recordings")
                TextButton(onClick = { onNavigate(TzionDestination.INBOX) }) {
                    Text("View Inbox")
                }
            }

            if (recentMessages.isEmpty()) {
                TzionCard {
                    Text(
                        "No voicemails or call recordings yet.",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.textPrimary,
                    )
                    Text(
                        "Run Diagnostics to execute a real test call and verify greeting transmission on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                    OutlinedButton(
                        onClick = { haptics.tap(); onNavigate(TzionDestination.DIAGNOSTICS) },
                    ) { Text("Open Diagnostics") }
                }
            } else {
                recentMessages.forEach { rec ->
                    RecordingItemCard(
                        recording = rec,
                        isUnread = rec.name !in readNames,
                        isPlaying = state.playingName == rec.name && state.playing,
                        selecting = false,
                        selected = false,
                        onPlay = {
                            TzionPrefs.markRead(context, rec.name)
                            if (state.playingName != rec.name) vm.play(rec)
                            onOpenPlayer(rec)
                        },
                        onToggleKept = { vm.toggleKept(rec) },
                        onShare = { vm.share(rec) },
                        onDelete = null,
                        onToggleUnread = { TzionPrefs.toggleRead(context, rec.name) },
                        onToggleSelect = {},
                    )
                }
            }

            // Quick Actions Grid
            TzionSectionHeader("Voicemail Control Center")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickNavTile(
                    icon = Icons.Filled.Settings,
                    title = "Answering Rules",
                    sub = "${answerState.delay}s delay · max ${answerState.longest}s",
                    onClick = { onNavigate(TzionDestination.ANSWERING_SETTINGS) },
                    modifier = Modifier.weight(1f),
                )
                QuickNavTile(
                    icon = Icons.Filled.Build,
                    title = "Diagnostics",
                    sub = if (state.daemonRunning) "Daemon active" else "Daemon stopped",
                    onClick = { onNavigate(TzionDestination.DIAGNOSTICS) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickNavTile(
                    icon = SettingsIcons.Folder,
                    title = "Storage",
                    sub = state.folder,
                    onClick = { onNavigate(TzionDestination.STORAGE) },
                    modifier = Modifier.weight(1f),
                )
                QuickNavTile(
                    icon = Icons.Filled.Lock,
                    title = "Privacy & Security",
                    sub = "100% offline HMAC",
                    onClick = { onNavigate(TzionDestination.PRIVACY) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DashboardMetricCard(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { haptics.tap(); onClick() },
        shape = RoundedCornerShape(18.dp),
        color = p.charcoalCard,
        border = BorderStroke(1.dp, p.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                sub,
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickNavTile(
    icon: ImageVector,
    title: String,
    sub: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { haptics.tap(); onClick() },
        shape = RoundedCornerShape(16.dp),
        color = p.charcoalCard,
        border = BorderStroke(1.dp, p.borderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = p.charcoalElevated,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = p.accentCyan, modifier = Modifier.size(18.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary, maxLines = 1)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/**
 * SCREEN 7: VOICEMAIL INBOX
 */
@Composable
fun TzionInboxScreen(
    state: UiState,
    vm: MainViewModel,
    readNames: Set<String>,
    askForCallLog: () -> Unit,
    onOpenPlayer: (Recording) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var filter by rememberSaveable { mutableStateOf(InboxFilter.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var pendingDeleteSingle by remember { mutableStateOf<Recording?>(null) }

    pendingDeleteSingle?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSingle = null },
            title = { Text("Move to Trash?") },
            text = { Text("${target.title} will remain in Deleted for ${Trash.DAYS} days before permanent removal.") },
            confirmButton = {
                TextButton(onClick = {
                    haptics.tap()
                    vm.deleteRecording(target)
                    pendingDeleteSingle = null
                }) { Text("Delete", color = p.coral) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSingle = null }) { Text("Cancel") }
            },
        )
    }

    if (state.confirmingDeleteSelected) {
        val count = state.selected.size
        AlertDialog(
            onDismissRequest = vm::cancelDeleteSelected,
            title = { Text(if (count == 1) "Delete recording?" else "Delete $count recordings?") },
            text = { Text("Moved items remain restorable in the Deleted tab for ${Trash.DAYS} days.") },
            confirmButton = {
                TextButton(onClick = { haptics.tap(); vm.confirmDeleteSelected() }) {
                    Text("Delete", color = p.coral)
                }
            },
            dismissButton = {
                TextButton(onClick = vm::cancelDeleteSelected) { Text("Cancel") }
            },
        )
    }

    if (state.confirmingEmptyTrash) {
        AlertDialog(
            onDismissRequest = vm::cancelEmptyTrash,
            title = { Text("Empty Deleted permanently?") },
            text = { Text("All ${state.trashed.size} deleted recording(s) will be permanently erased from this device.") },
            confirmButton = {
                TextButton(onClick = { haptics.tap(); vm.confirmEmptyTrash() }) {
                    Text("Delete Forever", color = p.coral)
                }
            },
            dismissButton = {
                TextButton(onClick = vm::cancelEmptyTrash) { Text("Cancel") }
            },
        )
    }

    val filteredRecordings = remember(state.recordings, filter, searchQuery, readNames) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        state.recordings.filter { rec ->
            val matchesFilter = when (filter) {
                InboxFilter.ALL -> true
                InboxFilter.VOICEMAILS -> rec.message
                InboxFilter.UNREAD -> rec.name !in readNames
                InboxFilter.SAVED -> rec.kept
                InboxFilter.DELETED, InboxFilter.CALL_LOG -> false
            }
            val matchesSearch = q.isEmpty() ||
                (rec.caller?.lowercase(Locale.ROOT)?.contains(q) == true) ||
                (rec.number?.lowercase(Locale.ROOT)?.contains(q) == true) ||
                rec.whenLabel.lowercase(Locale.ROOT).contains(q)
            matchesFilter && matchesSearch
        }
    }

    val filteredCalls = remember(state.calls, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) state.calls else state.calls.filter {
            it.label.lowercase(Locale.ROOT).contains(q) ||
                (it.number?.lowercase(Locale.ROOT)?.contains(q) == true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = if (state.selecting) "${state.selected.size} selected" else "Voicemail Inbox",
            subtitle = if (filter == InboxFilter.DELETED) {
                "${state.trashed.size} in Trash"
            } else {
                "${state.recordings.count { it.message }} voicemails · ${state.recordings.size} total"
            },
            onBack = if (state.selecting) vm::clearSelection else null,
            busy = state.busy,
            actions = {
                if (state.selecting) {
                    TextButton(onClick = { haptics.tap(); vm.selectAllVisible() }) { Text("All") }
                    IconButton(onClick = { haptics.tap(); vm.keepSelected() }) {
                        Icon(Icons.Filled.Star, contentDescription = "Save selected", tint = p.amber)
                    }
                    IconButton(onClick = { haptics.tap(); vm.askDeleteSelected() }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete selected", tint = p.coral)
                    }
                } else {
                    val unreadCount = state.recordings.count { it.name !in readNames }
                    if (unreadCount > 0 && filter != InboxFilter.DELETED) {
                        TextButton(onClick = {
                            haptics.tap()
                            TzionPrefs.markAllRead(context, state.recordings.map { it.name })
                        }) { Text("Mark Read") }
                    }
                    if (filter != InboxFilter.DELETED && filter != InboxFilter.CALL_LOG && state.recordings.isNotEmpty()) {
                        TextButton(onClick = { haptics.tap(); vm.startSelecting() }) { Text("Select") }
                    }
                }
            },
        )

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search caller name, number, or date") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )

        // Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = filter == InboxFilter.ALL,
                onClick = { haptics.tap(); filter = InboxFilter.ALL },
                label = { Text("All (${state.recordings.size})") },
            )
            FilterChip(
                selected = filter == InboxFilter.VOICEMAILS,
                onClick = { haptics.tap(); filter = InboxFilter.VOICEMAILS },
                label = { Text("Voicemails (${state.recordings.count { it.message }})") },
            )
            FilterChip(
                selected = filter == InboxFilter.UNREAD,
                onClick = { haptics.tap(); filter = InboxFilter.UNREAD },
                label = { Text("Unread (${state.recordings.count { it.name !in readNames }})") },
            )
            FilterChip(
                selected = filter == InboxFilter.SAVED,
                onClick = { haptics.tap(); filter = InboxFilter.SAVED },
                label = { Text("Saved (${state.recordings.count { it.kept }})") },
            )
            FilterChip(
                selected = filter == InboxFilter.DELETED,
                onClick = { haptics.tap(); filter = InboxFilter.DELETED },
                label = { Text("Deleted (${state.trashed.size})") },
            )
            FilterChip(
                selected = filter == InboxFilter.CALL_LOG,
                onClick = { haptics.tap(); filter = InboxFilter.CALL_LOG },
                label = { Text("Call Log") },
            )
        }

        Spacer(Modifier.height(8.dp))

        when (filter) {
            InboxFilter.DELETED -> {
                if (state.trashed.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { haptics.tap(); vm.restoreAll() },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) { Text("Restore All") }
                        Button(
                            onClick = { haptics.tap(); vm.askEmptyTrash() },
                            colors = ButtonDefaults.buttonColors(containerColor = p.coralContainer, contentColor = p.coral),
                            modifier = Modifier.weight(1f),
                        ) { Text("Empty Trash") }
                    }
                }
                if (state.trashed.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Trash is empty. Deleted items wait ${Trash.DAYS} days before permanent removal.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary,
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.trashed, key = { it.uri.toString() }) { rec ->
                            TzionCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CallerAvatar(caller = rec.caller, photo = rec.callerPhoto)
                                    Column(Modifier.weight(1f)) {
                                        Text(rec.title, style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                                        Text("${rec.whenLabel} · ${rec.durationLabel}", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                                    }
                                    TextButton(onClick = { haptics.tap(); vm.restore(rec) }, enabled = !state.busy) {
                                        Text("Restore")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            InboxFilter.CALL_LOG -> {
                if (!state.canReadCallLog) {
                    Column(Modifier.padding(16.dp)) {
                        TzionCard {
                            Text("Call Log Permission Needed", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                            Text(
                                "Allow Call Log and Contacts access to match recorded voicemails with caller names and see why any missed call went unrecorded.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = p.textSecondary,
                            )
                            Button(onClick = { haptics.tap(); askForCallLog() }, modifier = Modifier.fillMaxWidth()) {
                                Text("Grant Call Log & Contacts")
                            }
                        }
                    }
                } else if (filteredCalls.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No matching call history entries.", color = p.textSecondary)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filteredCalls, key = { "${it.at}-${it.number}-${it.label}" }) { entry ->
                            val rec = entry.recording
                            TzionCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CallerAvatar(caller = entry.label.ifBlank { entry.number }, photo = entry.photo ?: rec?.callerPhoto)
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            entry.label.ifBlank { entry.number ?: "Unknown Caller" },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = p.textPrimary,
                                        )
                                        val timeLabel = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(entry.at))
                                        Text(
                                            if (rec != null) "$timeLabel · Recorded (${rec.durationLabel})"
                                            else "$timeLabel · ${entry.status.name.replace('_', ' ').lowercase()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = p.textSecondary,
                                        )
                                    }
                                    if (rec != null) {
                                        IconButton(onClick = {
                                            TzionPrefs.markRead(context, rec.name)
                                            if (state.playingName != rec.name) vm.play(rec)
                                            onOpenPlayer(rec)
                                        }) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = p.accentCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                if (filteredRecordings.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (state.listUnread) "Loading local recordings…" else "No recordings match this filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary,
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filteredRecordings, key = { it.name }) { rec ->
                            RecordingItemCard(
                                recording = rec,
                                isUnread = rec.name !in readNames,
                                isPlaying = state.playingName == rec.name && state.playing,
                                selecting = state.selecting,
                                selected = rec.name in state.selected,
                                onPlay = {
                                    TzionPrefs.markRead(context, rec.name)
                                    if (state.playingName != rec.name) vm.play(rec)
                                    onOpenPlayer(rec)
                                },
                                onToggleKept = { vm.toggleKept(rec) },
                                onShare = { vm.share(rec) },
                                onDelete = { pendingDeleteSingle = rec },
                                onToggleUnread = { TzionPrefs.toggleRead(context, rec.name) },
                                onToggleSelect = { vm.toggleSelected(rec) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingItemCard(
    recording: Recording,
    isUnread: Boolean,
    isPlaying: Boolean,
    selecting: Boolean,
    selected: Boolean,
    onPlay: () -> Unit,
    onToggleKept: () -> Unit,
    onShare: () -> Unit,
    onDelete: (() -> Unit)?,
    onToggleUnread: () -> Unit,
    onToggleSelect: () -> Unit,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                haptics.tap()
                if (selecting) onToggleSelect() else onPlay()
            },
        shape = RoundedCornerShape(18.dp),
        color = if (selected) p.charcoalElevated else p.charcoalCard,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                selected -> p.accentCyan
                isPlaying -> p.emerald
                isUnread -> p.accentCyan.copy(alpha = 0.45f)
                else -> p.borderSubtle
            },
        ),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (selecting) {
                    Surface(
                        shape = CircleShape,
                        color = if (selected) p.accentCyan else p.charcoalElevated,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = p.navyDeep)
                        }
                    }
                } else {
                    CallerAvatar(caller = recording.caller ?: recording.number, photo = recording.callerPhoto)
                }

                Column(Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isUnread) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(p.accentCyan),
                            )
                        }
                        Text(
                            text = recording.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium,
                            color = p.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    Text(
                        text = buildString {
                            if (recording.caller != null && !recording.number.isNullOrBlank()) {
                                append(recording.number)
                                append(" · ")
                            }
                            append(recording.whenLabel)
                            append(" · ")
                            append(recording.durationLabel)
                            append(" · ")
                            append(recording.sizeLabel)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(onClick = { haptics.tap(); onPlay() }) {
                    Icon(
                        if (isPlaying) Icons.Filled.Close else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = if (isPlaying) p.emerald else p.accentCyan,
                    )
                }
            }

            if (!selecting) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (recording.message) {
                            TzionStatusPill("VOICEMAIL", p.emerald, p.emeraldContainer)
                        } else {
                            TzionStatusPill(
                                if (recording.incoming) "INCOMING CALL" else "OUTGOING CALL",
                                p.textSecondary,
                                p.charcoalElevated,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { haptics.tap(); onToggleUnread() }) {
                            Text(if (isUnread) "Mark Read" else "Unread", style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { haptics.tap(); onToggleKept() }) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = if (recording.kept) "Saved" else "Save",
                                tint = if (recording.kept) p.amber else p.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(onClick = { haptics.tap(); onShare() }) {
                            Icon(
                                Icons.Filled.Share,
                                contentDescription = "Share",
                                tint = p.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        if (onDelete != null) {
                            IconButton(onClick = { haptics.tap(); onDelete() }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Delete",
                                    tint = p.coral,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Persistent Mini Player Bar when audio is active while navigating tabs.
 */
@Composable
fun TzionMiniPlayerBar(
    recording: Recording,
    playing: Boolean,
    positionMs: Int,
    durationMs: Int,
    onTogglePlay: () -> Unit,
    onStop: () -> Unit,
    onExpand: () -> Unit,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { haptics.tap(); onExpand() },
        color = p.charcoalElevated,
        border = BorderStroke(1.dp, p.accentCyan.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CallerAvatar(caller = recording.caller ?: recording.number, photo = recording.callerPhoto)
            Column(Modifier.weight(1f)) {
                Text(
                    recording.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${formatMs(positionMs)} / ${formatMs(durationMs.coerceAtLeast(recording.durationMillis.toInt()))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.accentCyan,
                )
            }
            IconButton(onClick = { haptics.tap(); onTogglePlay() }) {
                Icon(
                    if (playing) Icons.Filled.Close else Icons.Filled.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    tint = p.accentCyan,
                )
            }
            IconButton(onClick = { haptics.tap(); onStop() }) {
                Icon(Icons.Filled.Delete, contentDescription = "Close player", tint = p.textSecondary)
            }
        }
    }
}

/**
 * SCREEN 8: MESSAGE PLAYBACK (VOICEMAIL PLAYER MODAL)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TzionPlayerModal(
    recording: Recording,
    state: UiState,
    vm: MainViewModel,
    onDismiss: () -> Unit,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val speed by TzionPrefs.playbackSpeed.collectAsStateWithLifecycle()
    var draggedMs by remember { mutableStateOf<Int?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("audio/ogg"),
    ) { destUri ->
        if (destUri != null) {
            scope.launch {
                val ok = TzionHelpers.exportRecordingToUri(context, recording, destUri)
                exportStatus = if (ok) "Exported offline copy successfully." else "Could not write export file."
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this message?") },
            text = { Text("Moves '${recording.title}' to Trash for ${Trash.DAYS} days.") },
            confirmButton = {
                TextButton(onClick = {
                    haptics.tap()
                    confirmDelete = false
                    vm.stopPlaying()
                    vm.deleteRecording(recording)
                    onDismiss()
                }) { Text("Delete", color = p.coral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            },
        )
    }

    val isCurrent = state.playingName == recording.name
    val totalMs = (if (isCurrent && state.durationMs > 0) state.durationMs else recording.durationMillis.toInt())
        .coerceAtLeast(1)
    val currentPos = if (isCurrent) (draggedMs ?: state.positionMs).coerceIn(0, totalMs) else 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.charcoalCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CallerAvatar(caller = recording.caller ?: recording.number, photo = recording.callerPhoto)
                Column(Modifier.weight(1f)) {
                    Text(recording.title, style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Text(
                        listOfNotNull(
                            recording.number?.takeIf { recording.caller != null },
                            recording.whenLabel,
                            recording.sizeLabel,
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
                TzionStatusPill(
                    label = if (recording.message) "VOICEMAIL" else "RECORDING",
                    color = if (recording.message) p.emerald else p.accentCyan,
                    container = if (recording.message) p.emeraldContainer else p.charcoalElevated,
                )
            }

            // Seek Bar / Waveform Scrubber
            val wave = if (isCurrent) state.waveform else null
            if (wave != null) {
                WaveformScrubber(
                    levels = wave,
                    positionMs = currentPos,
                    durationMs = totalMs,
                    onDrag = { draggedMs = it },
                    onSeek = { target ->
                        draggedMs = null
                        if (!isCurrent) vm.play(recording)
                        vm.seekTo(target)
                    },
                    played = p.accentCyan,
                    rest = p.borderSubtle,
                    head = p.emerald,
                    playing = isCurrent && state.playing,
                    positionNow = { vm.positionNow() },
                )
            } else {
                Slider(
                    value = currentPos.toFloat(),
                    onValueChange = { draggedMs = it.toInt() },
                    onValueChangeFinished = {
                        val target = draggedMs ?: currentPos
                        draggedMs = null
                        if (!isCurrent) vm.play(recording)
                        vm.seekTo(target)
                    },
                    valueRange = 0f..totalMs.toFloat(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatMs(currentPos), style = MaterialTheme.typography.labelMedium, color = p.textPrimary)
                Text(formatMs(totalMs), style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
            }

            // Transport controls: -10s, Play/Pause, +10s
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = {
                    haptics.tap()
                    if (!isCurrent) vm.play(recording)
                    vm.seekTo((currentPos - 10_000).coerceAtLeast(0))
                }) { Text("-10s") }

                Button(
                    onClick = {
                        haptics.tap()
                        TzionPrefs.markRead(context, recording.name)
                        vm.play(recording)
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(60.dp),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Icon(
                        if (isCurrent && state.playing) Icons.Filled.Close else Icons.Filled.PlayArrow,
                        contentDescription = if (isCurrent && state.playing) "Pause" else "Play",
                        modifier = Modifier.size(28.dp),
                    )
                }

                OutlinedButton(onClick = {
                    haptics.tap()
                    if (!isCurrent) vm.play(recording)
                    vm.seekTo((currentPos + 10_000).coerceAtMost(totalMs))
                }) { Text("+10s") }
            }

            // Playback Speed Pills
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Playback Speed", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { mult ->
                        FilterChip(
                            selected = speed == mult,
                            onClick = {
                                haptics.tap()
                                TzionPrefs.savePlaybackSpeed(context, mult)
                                vm.setPlaybackSpeed(mult)
                            },
                            label = { Text("${mult}x") },
                        )
                    }
                }
            }

            // Secondary Actions: Output, Save, Export, Share, Delete
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.earpieceAvailable) {
                    OutlinedButton(onClick = {
                        haptics.tap()
                        vm.chooseOutput(if (state.earpiece) Output.SPEAKER else Output.EARPIECE)
                    }) {
                        Icon(EarpieceIcons.Ear, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.earpiece) "Earpiece" else "Speaker")
                    }
                }
                OutlinedButton(onClick = { haptics.tap(); vm.toggleKept(recording) }) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = if (recording.kept) p.amber else p.textSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (recording.kept) "Saved" else "Keep")
                }
                OutlinedButton(onClick = {
                    haptics.tap()
                    val fileName = if (recording.name.endsWith(".ogg")) recording.name else "${recording.name}.ogg"
                    exportLauncher.launch(fileName)
                }) {
                    Text("Export")
                }
                OutlinedButton(onClick = { haptics.tap(); vm.share(recording) }) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
                OutlinedButton(
                    onClick = { haptics.tap(); confirmDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.coral),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete")
                }
            }

            exportStatus?.let { msg ->
                Text(msg, style = MaterialTheme.typography.bodySmall, color = p.emerald)
            }
        }
    }
}

/**
 * SCREEN 9: GREETING MANAGEMENT
 */
@Composable
fun TzionGreetingScreen(
    state: UiState,
    vm: MainViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val a by vm.answer.state.collectAsState()
    val holder by Greeting.holder.collectAsState()
    val making by Greeting.making.collectAsState()
    val listening = a.takeListening || holder != null
    val processing = a.processingTake || making != null
    var defaultStatus by remember { mutableStateOf<String?>(null) }
    var generatingDefault by remember { mutableStateOf(false) }

    LaunchedEffect(making) {
        if (making == null) vm.answer.reload()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.navyDeep),
    ) {
        TzionTopBar(
            title = "Greeting Management",
            subtitle = "Voice greeting & offline script",
            busy = processing || generatingDefault,
            actions = {
                TextButton(onClick = { haptics.tap(); onNavigateToSettings() }) { Text("Rules") }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Current Greeting Status Card
            TzionCard(
                borderColor = when {
                    a.recordingTake -> p.coral
                    a.greetingSeconds != null -> p.emerald.copy(alpha = 0.5f)
                    else -> p.amber.copy(alpha = 0.5f)
                },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TzionStatusPill(
                        label = when {
                            a.recordingTake -> "RECORDING TAKE"
                            a.greetingSeconds != null -> "GREETING READY"
                            else -> "NO GREETING SET"
                        },
                        color = when {
                            a.recordingTake -> p.coral
                            a.greetingSeconds != null -> p.emerald
                            else -> p.amber
                        },
                        container = when {
                            a.recordingTake -> p.coralContainer
                            a.greetingSeconds != null -> p.emeraldContainer
                            else -> p.amberContainer
                        },
                    )
                    a.greetingSeconds?.let { sec ->
                        Text(
                            TzionHelpers.formatSeconds(sec.toInt().coerceAtLeast(1)),
                            style = MaterialTheme.typography.titleMedium,
                            color = p.textPrimary,
                        )
                    }
                }

                Text(
                    when {
                        a.recordingTake -> "Speak your custom greeting now. Tap Stop when done (max ${Greeting.MAX_SECONDS}s)."
                        listening -> "Waiting for shell recorder…"
                        a.greetingProblem != null -> a.greetingProblem ?: ""
                        a.greetingSeconds != null -> "Stored locally at 48 kHz PCM (${TzionHelpers.formatSeconds((a.greetingSeconds ?: 0.0).toInt().coerceAtLeast(1))}) and synced to your capture daemon."
                        else -> "Record a custom voice greeting or generate the default offline greeting before enabling the answering machine."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (a.greetingProblem != null && !a.recordingTake) p.coral else p.textSecondary,
                )

                if (a.recordingTake) {
                    GreetingLiveTimer(a.takeStartedAt)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (a.recordingTake) {
                        Button(
                            onClick = { haptics.tap(); vm.answer.stopTake() },
                            colors = ButtonDefaults.buttonColors(containerColor = p.coral, contentColor = p.navyDeep),
                            modifier = Modifier.weight(1f),
                        ) { Text("Stop Recording") }
                    } else {
                        Button(
                            onClick = { haptics.tap(); vm.answer.startTake() },
                            enabled = state.daemonRunning && !processing && !listening && !generatingDefault,
                            modifier = Modifier.weight(1f),
                        ) { Text(if (a.greetingSeconds == null) "Record Custom" else "Replace Greeting") }
                    }

                    if (a.greetingSeconds != null && !a.recordingTake) {
                        OutlinedButton(
                            onClick = { haptics.tap(); vm.answer.togglePreview() },
                            enabled = !listening,
                            modifier = Modifier.weight(1f),
                        ) { Text(if (a.playing) "Stop Preview" else "Preview") }
                    }
                }

                if (a.greetingSeconds != null && !a.recordingTake) {
                    TextButton(
                        onClick = { haptics.tap(); vm.answer.deleteGreeting() },
                        enabled = a.test == null && !processing && !listening,
                        modifier = Modifier.align(Alignment.End),
                    ) { Text("Delete Greeting", color = p.coral) }
                }

                if (!state.daemonRunning) {
                    Text(
                        "Capture daemon must be running to record a custom greeting via the shell pipeline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.amber,
                    )
                }
            }

            // Canonical Default Greeting Card + Restore Default Action
            TzionCard {
                TzionSectionHeader("Default Greeting Script")
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = p.charcoalElevated,
                    border = BorderStroke(1.dp, p.borderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "\"$DEFAULT_GREETING_SCRIPT\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = p.textPrimary,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                Text(
                    "Read this script when recording your voice above, or synthesize the default greeting locally using your phone's built-in offline Text-to-Speech engine.",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
                FilledTonalButton(
                    onClick = {
                        haptics.tap()
                        generatingDefault = true
                        defaultStatus = null
                        scope.launch {
                            when (val res = TzionHelpers.generateOfflineDefaultGreeting(context)) {
                                is TzionHelpers.DefaultGreetingResult.Saved -> {
                                    vm.answer.reload()
                                    defaultStatus = "Default greeting restored (${TzionHelpers.formatSeconds(res.seconds.toInt().coerceAtLeast(1))})."
                                }
                                is TzionHelpers.DefaultGreetingResult.Failed -> {
                                    defaultStatus = res.reason
                                }
                            }
                            generatingDefault = false
                        }
                    },
                    enabled = !generatingDefault && !a.recordingTake && !processing,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (generatingDefault) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("Restore Default Greeting (Offline TTS)")
                }
                defaultStatus?.let { msg ->
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (msg.startsWith("Default")) p.emerald else p.amber,
                    )
                }
            }
        }
    }
}

@Composable
private fun GreetingLiveTimer(since: Long) {
    val clock = LocalNow.current
    var now by remember { mutableLongStateOf(clock()) }
    LaunchedEffect(since) {
        while (true) {
            now = clock()
            delay(250)
        }
    }
    val elapsedSec = ((now - since).coerceAtLeast(0L) / 1000L).toInt()
    Text(
        text = String.format(Locale.US, "Recording: %02d:%02d / 00:%02d", elapsedSec / 60, elapsedSec % 60, Greeting.MAX_SECONDS),
        style = MaterialTheme.typography.titleMedium,
        color = TzionColors.palette.coral,
    )
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    return String.format(Locale.US, "%d:%02d", totalSec / 60, totalSec % 60)
}
