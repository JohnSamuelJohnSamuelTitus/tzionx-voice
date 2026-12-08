# Technical Architecture — TzionX Voice

**TzionX Voice** (`com.tzionx.voice`) separates the unprivileged Jetpack Compose UI process from a locally supervised shell-UID audio daemon (`jemrec-capture.jar`) so cellular greeting transmission and voice-call recording operate offline without root access or cloud telephony relays.

---

## 1. High-Level Component Topology

```text
+-------------------------------------------------------------------+
|  Android App Process (com.tzionx.voice)                           |
|  - TzionVoiceRoot / 13 Material 3 Compose Screens                 |
|  - MainViewModel + AnswerController + Playback (Media3)           |
|  - AdbTransport (:libadb, SPAKE2 + Conscrypt TLSv1.3)             |
|  - DaemonClient (127.0.0.1 loopback + Mutual HMAC-SHA256)         |
|  - RecordingStore / Trash (MediaStore Recordings/JemRec or SAF)   |
+-------------------------------+-----------------------------------+
                                |
           127.0.0.1 Loopback TCP + Mutual HMAC-SHA256
                                |
+-------------------------------v-----------------------------------+
|  Shell Daemon Process (UID 2000 / shell, jemrec-capture.jar)      |
|  - LoopbackServer + Handshake (challenge-response verification)   |
|  - CallWatch + Answering (detect incoming call, delay, answer)    |
|  - AnswerMachine + GreetingPlayer + AnswerEffects (48kHz PCM+beep)|
|  - PhoneCapture (AudioRecord voice-call capture -> Ogg/Opus)      |
|  - Wakes (am start-foreground-service -> CallMonitorService)      |
+-------------------------------------------------------------------+
```

---

## 2. Module Breakdown

- **`app/src/main/java/com/tzionx/voice/ui/`:**
  - `theme/TzionTheme.kt` — Dark Navy & Charcoal Material 3 theme (with Light & System modes).
  - `TzionVoiceRoot.kt`, `TzionComponents.kt`, `TzionPrefs.kt`, `TzionHelpers.kt`, `TzionFormatters.kt` — Lifecycle orchestration, offline storage metrics, read/unread state, SAF export, offline `TextToSpeech` default greeting generator.
  - `screens/` — All 13 user-facing screens (`Splash`, `Onboarding`, `Permissions & Setup`, `Wireless Pairing`, `Diagnostics`, `Dashboard`, `Voicemail Inbox`, `Message Playback`, `Greeting Management`, `Answering Settings`, `Storage Management`, `Privacy & Security`, `About TzionX Voice`).
- **`app/src/main/java/com/jemcik/jemrec/`:**
  - `adb/` — Embedded ADB transport wrapper, mDNS discovery, and shell trust verification.
  - `answering/` — Answering-machine state, greeting normalization (`48 kHz` mono PCM), hardware/VoLTE Stage-1 & test-call diagnostics, and 24-hour emergency-call safety pause.
  - `audio/` — Ogg/Opus stream demuxing, codec buffering, and timestamp alignment.
  - `calls/` — `CallTracker` (`InCallService` bound via `MANAGE_ONGOING_CALLS`), call history matching, notification health, and caller keep rules.
  - `capture/` — `CallMonitorService`, `PlaybackService`, `BootReceiver`, `NetworkReviveReceiver`, `UsbStateReceiver`, `DebugNotificationCleaner`.
  - `playback/` — ExoPlayer/Media3 session routing (speaker, earpiece via proximity sensor, stereo/mono downmix, playback speed).
  - `recorder/` & `setup/` — Loopback `DaemonClient`, `Handshake`, pairing notification receiver (`PairingService`), WorkManager revive scheduling.
  - `recordings/` — `RecordingStore`, `RecordingLibrary`, `Trash`, `Retention`, `Waveforms`, `RecordingsFileProvider`.
- **`libadb/`:**
  - Vendored `libadb-android` v3.1.1 (Apache-2.0) with connection open/stream synchronization patches (`libadb/PATCHES.md`) verified by `VerbatimTest`.
- **`shellserver/`:**
  - Audio-only `scrcpy` v4.1 derivative + answering-machine Java daemon compiled via `build.ps1` (Windows) or `build.sh` (Unix) into `jemrec-capture.jar`. Package-binding patches (`APP_PACKAGE`, `APP_LISTENER`, `APP_SERVICE` targeting `com.tzionx.voice`) are documented in `shellserver/PATCHES.md`.
