package com.tzionx.voice.ui

import android.app.Activity
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jemcik.jemrec.DeepLink
import com.jemcik.jemrec.calls.CallLogLookup
import com.jemcik.jemrec.capture.CaptureDaemon
import com.jemcik.jemrec.recordings.Recording
import com.jemcik.jemrec.recordings.RecordingLibrary
import com.jemcik.jemrec.setup.SetupStep
import com.jemcik.jemrec.ui.LocalCallerColours
import com.jemcik.jemrec.ui.LocalTurnOnNotifications
import com.jemcik.jemrec.ui.MainViewModel
import com.jemcik.jemrec.ui.MessengerCallsScreen
import com.jemcik.jemrec.ui.Screen
import com.jemcik.jemrec.ui.ShareSheets
import com.jemcik.jemrec.ui.TurnOffAwayFromWifiDialog
import com.jemcik.jemrec.ui.WhenOffScreen
import com.jemcik.jemrec.ui.WhoseCallsScreen
import com.jemcik.jemrec.ui.rememberPermissionRequest
import com.jemcik.jemrec.ui.rememberTurnOnNotifications
import com.jemcik.jemrec.ui.tap
import com.tzionx.voice.ui.screens.TzionAboutScreen
import com.tzionx.voice.ui.screens.TzionAnsweringSettingsScreen
import com.tzionx.voice.ui.screens.TzionDashboardScreen
import com.tzionx.voice.ui.screens.TzionDestination
import com.tzionx.voice.ui.screens.TzionDiagnosticsScreen
import com.tzionx.voice.ui.screens.TzionGreetingScreen
import com.tzionx.voice.ui.screens.TzionInboxScreen
import com.tzionx.voice.ui.screens.TzionMiniPlayerBar
import com.tzionx.voice.ui.screens.TzionOnboardingScreen
import com.tzionx.voice.ui.screens.TzionPermissionsSetupScreen
import com.tzionx.voice.ui.screens.TzionPlayerModal
import com.tzionx.voice.ui.screens.TzionPrivacyScreen
import com.tzionx.voice.ui.screens.TzionSplashScreen
import com.tzionx.voice.ui.screens.TzionStorageScreen
import com.tzionx.voice.ui.screens.TzionWirelessPairingScreen
import com.tzionx.voice.ui.theme.TzionColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlin.system.exitProcess

@Composable
fun TzionVoiceRoot(vm: MainViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val appContext = context.applicationContext

    TzionPrefs.ensureLoaded(context)
    val readNames by TzionPrefs.readNames.collectAsStateWithLifecycle()
    val savedSpeed by TzionPrefs.playbackSpeed.collectAsStateWithLifecycle()

    var splashElapsed by rememberSaveable { mutableStateOf(false) }
    var onboarded by rememberSaveable { mutableStateOf(TzionPrefs.isOnboardingCompleted(context)) }
    var revisitOnboarding by rememberSaveable { mutableStateOf(false) }
    var destination by rememberSaveable { mutableStateOf(TzionDestination.DASHBOARD) }
    var playerRecordingName by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        delay(850)
        splashElapsed = true
    }

    LifecycleResumeEffect(Unit) {
        vm.refreshSetup()
        vm.alertSeen()
        onPauseOrDispose { }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        vm.screenHidden()
        vm.stopFillingIn()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.screenShown() }

    LifecycleResumeEffect(Unit) {
        vm.screenResumed(true)
        onPauseOrDispose { if (activity?.isChangingConfigurations != true) vm.screenResumed(false) }
    }

    LaunchedEffect(Unit) {
        RecordingLibrary.changed.conflate().collect {
            delay(250)
            vm.refresh()
        }
    }

    val link by DeepLink.pending.collectAsStateWithLifecycle()
    LaunchedEffect(link) {
        link?.let { dl ->
            vm.open(dl)
            if (!onboarded && state.step == SetupStep.READY) {
                TzionPrefs.setOnboardingCompleted(context, true)
                onboarded = true
            }
        }
    }

    // Mirror deep-link Screen navigation into TzionDestination
    LaunchedEffect(state.screen) {
        when (state.screen) {
            Screen.DIAGNOSTICS -> destination = TzionDestination.DIAGNOSTICS
            Screen.ANSWERING_MACHINE -> destination = TzionDestination.GREETING
            Screen.SETTINGS -> destination = TzionDestination.ANSWERING_SETTINGS
            Screen.TRASH -> destination = TzionDestination.INBOX
            else -> Unit
        }
    }

    LaunchedEffect(state.reveal) {
        val name = state.reveal ?: return@LaunchedEffect
        destination = TzionDestination.INBOX
        playerRecordingName = name
        TzionPrefs.markRead(context, name)
        vm.onRevealed(name)
    }

    LaunchedEffect(state.playingName, state.playing) {
        val name = state.playingName
        if (name != null) {
            TzionPrefs.markRead(context, name)
            if (state.playing && savedSpeed != 1.0f) {
                vm.setPlaybackSpeed(savedSpeed)
            }
        }
    }

    LaunchedEffect(Unit) {
        CaptureDaemon.changed.collect { vm.refresh() }
    }

    DisposableEffect(Unit) {
        val cm = appContext.getSystemService(ConnectivityManager::class.java)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = vm.onWifiAvailable()
        }
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        runCatching { cm?.registerNetworkCallback(request, callback) }
        onDispose { runCatching { cm?.unregisterNetworkCallback(callback) } }
    }

    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result -> vm.onDeleteConsentResult(result.resultCode == Activity.RESULT_OK) }

    LaunchedEffect(state.deleteConsent) {
        state.deleteConsent?.let {
            consentLauncher.launch(IntentSenderRequest.Builder(it).build())
            vm.onDeleteConsentShown()
        }
    }

    LaunchedEffect(state.resetDone) {
        if (!state.resetDone) return@LaunchedEffect
        activity?.finishAndRemoveTask()
        delay(300)
        exitProcess(0)
    }

    val callLogPermission = rememberPermissionRequest { vm.onCallLogResult() }
    val askForCallLog = { callLogPermission.launch(CallLogLookup.PERMISSIONS) }

    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> if (uri != null) vm.onFolderChosen(uri) }
    val pickFolder: (android.net.Uri?) -> Unit = { start -> folderPicker.launch(start) }
    LaunchedEffect(vm) { vm.folderPickRequests.collect { start -> pickFolder(start) } }

    val contactPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickContact(),
    ) { uri -> if (uri != null) vm.addRuleContact(uri) }
    val pickContact = { contactPicker.launch(null) }

    if (state.askingToTurnOff) {
        TurnOffAwayFromWifiDialog(
            onTurnOff = { vm.answerTurnOff(true) },
            onCancel = { vm.answerTurnOff(false) },
        )
    }

    val snackbars = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.notices.collect { snackbars.showSnackbar(it) }
    }

    val turnOnNotifications = rememberTurnOnNotifications(state, vm)

    CompositionLocalProvider(
        LocalCallerColours provides state.callerColours,
        LocalTurnOnNotifications provides turnOnNotifications,
    ) {
        val ready = state.step == SetupStep.READY
        val playerRecording: Recording? = remember(playerRecordingName, state.recordings) {
            playerRecordingName?.let { name -> state.recordings.firstOrNull { it.name == name } }
        }
        val activePlayingRecording: Recording? = remember(state.playingName, state.recordings) {
            state.playingName?.let { name -> state.recordings.firstOrNull { it.name == name } }
        }

        // Handle hardware back cleanly across sub-screens, selection, player, onboarding
        BackHandler(
            enabled = revisitOnboarding ||
                playerRecording != null ||
                state.selecting ||
                (ready && destination != TzionDestination.DASHBOARD),
        ) {
            when {
                playerRecording != null -> playerRecordingName = null
                revisitOnboarding -> revisitOnboarding = false
                state.selecting -> vm.clearSelection()
                ready && destination in setOf(
                    TzionDestination.WHOSE_CALLS,
                    TzionDestination.MESSENGER_CALLS,
                ) -> destination = TzionDestination.ANSWERING_SETTINGS
                ready && destination == TzionDestination.WHEN_OFF -> destination = TzionDestination.PRIVACY
                ready && destination in setOf(
                    TzionDestination.DIAGNOSTICS,
                    TzionDestination.STORAGE,
                    TzionDestination.PRIVACY,
                    TzionDestination.ABOUT,
                ) -> destination = TzionDestination.DASHBOARD
                ready && destination != TzionDestination.DASHBOARD -> destination = TzionDestination.DASHBOARD
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbars) },
            containerColor = TzionColors.palette.navyDeep,
            bottomBar = {
                if (ready && !revisitOnboarding && destination in setOf(
                        TzionDestination.DASHBOARD,
                        TzionDestination.INBOX,
                        TzionDestination.GREETING,
                        TzionDestination.ANSWERING_SETTINGS,
                    )
                ) {
                    Column {
                        if (activePlayingRecording != null && playerRecording == null) {
                            TzionMiniPlayerBar(
                                recording = activePlayingRecording,
                                playing = state.playing,
                                positionMs = state.positionMs,
                                durationMs = state.durationMs,
                                onTogglePlay = { vm.play(activePlayingRecording) },
                                onStop = { vm.stopPlaying() },
                                onExpand = { playerRecordingName = activePlayingRecording.name },
                            )
                        }
                        TzionBottomNavigation(
                            current = destination,
                            onSelect = {
                                if (state.selecting) vm.clearSelection()
                                destination = it
                            },
                        )
                    }
                }
            },
        ) { innerPadding ->
            val mod = Modifier.fillMaxSize().padding(innerPadding)

            if (ready) {
                ShareSheets(state, vm)
            }

            if (playerRecording != null && ready) {
                TzionPlayerModal(
                    recording = playerRecording,
                    state = state,
                    vm = vm,
                    onDismiss = { playerRecordingName = null },
                )
            }

            when {
                !splashElapsed || (!ready && state.step == SetupStep.CHECKING && onboarded) -> {
                    TzionSplashScreen(modifier = mod)
                }
                !onboarded || revisitOnboarding -> {
                    TzionOnboardingScreen(
                        onFinish = {
                            TzionPrefs.setOnboardingCompleted(context, true)
                            onboarded = true
                            revisitOnboarding = false
                        },
                        canSkipBack = revisitOnboarding,
                        onBack = if (revisitOnboarding) ({ revisitOnboarding = false }) else null,
                        modifier = mod,
                    )
                }
                !ready && state.step in setOf(
                    SetupStep.NEEDS_PAIRING,
                    SetupStep.NEEDS_CONNECTION,
                    SetupStep.FINISHING,
                ) -> {
                    TzionWirelessPairingScreen(state = state, vm = vm, modifier = mod)
                }
                !ready -> {
                    TzionPermissionsSetupScreen(
                        state = state,
                        vm = vm,
                        onOpenOnboarding = { revisitOnboarding = true },
                        modifier = mod,
                    )
                }
                else -> when (destination) {
                    TzionDestination.DASHBOARD -> TzionDashboardScreen(
                        state = state,
                        vm = vm,
                        readNames = readNames,
                        onNavigate = { destination = it },
                        onOpenPlayer = { playerRecordingName = it.name },
                        onAskNotifications = turnOnNotifications,
                        modifier = mod,
                    )
                    TzionDestination.INBOX -> TzionInboxScreen(
                        state = state,
                        vm = vm,
                        readNames = readNames,
                        askForCallLog = askForCallLog,
                        onOpenPlayer = { playerRecordingName = it.name },
                        modifier = mod,
                    )
                    TzionDestination.GREETING -> TzionGreetingScreen(
                        state = state,
                        vm = vm,
                        onNavigateToSettings = { destination = TzionDestination.ANSWERING_SETTINGS },
                        modifier = mod,
                    )
                    TzionDestination.ANSWERING_SETTINGS -> TzionAnsweringSettingsScreen(
                        state = state,
                        vm = vm,
                        onNavigate = { destination = it },
                        modifier = mod,
                    )
                    TzionDestination.DIAGNOSTICS -> TzionDiagnosticsScreen(
                        state = state,
                        vm = vm,
                        onBack = { destination = TzionDestination.DASHBOARD },
                        onOpenGreeting = { destination = TzionDestination.GREETING },
                        onNavigatePrivacy = { destination = TzionDestination.PRIVACY },
                        modifier = mod,
                    )
                    TzionDestination.STORAGE -> TzionStorageScreen(
                        state = state,
                        vm = vm,
                        pickFolder = pickFolder,
                        askForCallLog = askForCallLog,
                        onBack = { destination = TzionDestination.DASHBOARD },
                        modifier = mod,
                    )
                    TzionDestination.PRIVACY -> TzionPrivacyScreen(
                        state = state,
                        vm = vm,
                        onNavigate = { destination = it },
                        onBack = { destination = TzionDestination.DASHBOARD },
                        modifier = mod,
                    )
                    TzionDestination.ABOUT -> TzionAboutScreen(
                        state = state,
                        vm = vm,
                        onRevisitOnboarding = { revisitOnboarding = true },
                        onOpenDiagnostics = { destination = TzionDestination.DIAGNOSTICS },
                        onBack = { destination = TzionDestination.DASHBOARD },
                        modifier = mod,
                    )
                    TzionDestination.WHOSE_CALLS -> TzionSubScreenWrapper(
                        title = "Whose Calls to Keep",
                        onBack = { destination = TzionDestination.ANSWERING_SETTINGS },
                        modifier = mod,
                    ) {
                        WhoseCallsScreen(state, vm, askForCallLog, pickContact)
                    }
                    TzionDestination.MESSENGER_CALLS -> TzionSubScreenWrapper(
                        title = "Messenger Calls",
                        onBack = { destination = TzionDestination.ANSWERING_SETTINGS },
                        modifier = mod,
                    ) {
                        MessengerCallsScreen(state, vm)
                    }
                    TzionDestination.WHEN_OFF -> TzionSubScreenWrapper(
                        title = "When TzionX Voice Is Off",
                        onBack = { destination = TzionDestination.PRIVACY },
                        modifier = mod,
                    ) {
                        WhenOffScreen(state, vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun TzionSubScreenWrapper(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val p = TzionColors.palette
    Column(modifier.background(p.navyDeep)) {
        TzionTopBar(title = title, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun TzionBottomNavigation(
    current: TzionDestination,
    onSelect: (TzionDestination) -> Unit,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Surface(
        color = p.navySurface,
        border = BorderStroke(1.dp, p.borderSubtle),
    ) {
        NavigationBar(containerColor = p.navySurface, tonalElevation = 0.dp) {
            NavigationBarItem(
                selected = current == TzionDestination.DASHBOARD,
                onClick = { haptics.tap(); onSelect(TzionDestination.DASHBOARD) },
                icon = { Icon(Icons.Filled.Home, contentDescription = "Dashboard") },
                label = { Text("Dashboard") },
            )
            NavigationBarItem(
                selected = current == TzionDestination.INBOX,
                onClick = { haptics.tap(); onSelect(TzionDestination.INBOX) },
                icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Inbox") },
                label = { Text("Inbox") },
            )
            NavigationBarItem(
                selected = current == TzionDestination.GREETING,
                onClick = { haptics.tap(); onSelect(TzionDestination.GREETING) },
                icon = { Icon(Icons.Filled.Phone, contentDescription = "Greeting") },
                label = { Text("Greeting") },
            )
            NavigationBarItem(
                selected = current == TzionDestination.ANSWERING_SETTINGS,
                onClick = { haptics.tap(); onSelect(TzionDestination.ANSWERING_SETTINGS) },
                icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                label = { Text("Settings") },
            )
        }
    }
}
