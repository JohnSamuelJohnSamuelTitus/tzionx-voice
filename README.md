# TzionX Voice

**Your calls. Your messages. Your control.**  
*Designed and developed by TzionX.*

An offline-first Android voicemail and answering-machine application featuring shell-level call answering, local greeting transmission, caller voice recording, Dark Navy Material 3 design, and zero cloud dependencies.

---

## 1. Project Introduction

**TzionX Voice** brings a genuine native-style automatic answering machine directly onto your Android device—inspired by carrier-free local voicemail experiences without routing your private calls through external servers, third-party bots, or paid subscriptions.

## 2. About TzionX Voice

- **Package ID:** `com.tzionx.voice`
- **Release:** `v1.0.0` (`versionCode = 10000`)
- **Platform:** Android 12+ (`minSdk = 31`, `targetSdk = 36`, `compileSdk = 37.1`)
- **Foundation:** Built upon the proven open-source [JemRec](https://github.com/jemcik/JemRec) engine (`Apache-2.0`), pairing JemRec's shell-UID capture daemon, embedded Wireless Debugging ADB transport, and Media3 audio engine with a modern 13-screen **Dark Navy & Charcoal** Jetpack Compose Material 3 user experience.

## 3. Features

- **100% Offline Answering Machine:** Detects incoming cellular calls, waits your configured ring delay (`3–30 seconds`), automatically answers, transmits your greeting + beep directly into the call, and records the caller's message locally.
- **No Cloud / No AI / No Subscriptions:** Everything—call detection, greeting playback, Ogg/Opus audio encoding, metadata, notifications, and storage—runs exclusively on your phone.
- **13 Dedicated Screens:**
  1. Splash screen with TzionX waveform-shield branding
  2. 4-step Onboarding with honest device compatibility notes
  3. Permissions & Setup wizard
  4. Wireless Debugging 6-digit pairing wizard (no PC required)
  5. Diagnostics (self-test, audio route checks, carrier voicemail timer probe, live incoming test call)
  6. Dashboard (answering status, capture daemon health, voicemail metrics, unread count, storage footprint)
  7. Voicemail Inbox (filters: **All**, **Voicemails**, **Unread**, **Saved**, **Deleted**, **Call Log**; search & batch actions)
  8. Message Playback Player (waveform scrubber, seek bar, `0.75x–2.0x` playback speed, speaker/earpiece output, keep star, SAF `.ogg` export, `.m4a`/`.ogg` native Share Sheet)
  9. Greeting Management (record custom greeting via shell pipeline, preview, replace/delete, canonical script, offline Android TTS default greeting restore)
  10. Answering-Machine Settings (ring delay, DND short delay, dual-SIM filter, max message duration, recording quality, exact call tracking, Mono Calls mode, caller & messenger rules)
  11. Storage Management (local folder selection, filename formatting, retention auto-delete rules, 30-day Trash restore & permanent empty)
  12. Privacy & Security Settings (zero-cloud audit card, pairing persistence, debugging notification silencer, behavior-when-off modes, background/restart recovery, reset setup)
  13. About TzionX Voice (Dark Navy / Light / System theme switcher + full offline Open-Source License & Notices viewer)

## 4. Screenshots

> *Visual preview note:* Device screenshots from target production hardware will be published in future updates once captured from clean physical verification builds (`app/src/main/java/com/tzionx/voice/ui/` implements the complete Dark Navy & Charcoal Material 3 interface; upstream legacy screenshot fixtures are not representative of the TzionX Voice v1.0.0 UI).

## 5. How It Works

Standard Android third-party apps cannot inject greetings into a cellular call uplink or capture downlink caller voice directly because Android restricts `CAPTURE_AUDIO_OUTPUT` and voice-call routing to privileged/shell contexts.

TzionX Voice solves this cleanly on-device without root:
1. During initial setup, you pair the app once with your phone's own **Wireless Debugging** service using Android's notification shade (no USB cable or computer needed).
2. Over that local ADB TLS session, TzionX Voice launches a tiny audio daemon (`jemrec-capture.jar`, compiled from source in `shellserver/`) running under Android's `shell` UID.
3. The app and daemon communicate solely over `127.0.0.1` loopback authenticated in both directions via a **mutual HMAC-SHA256 handshake** (`Handshake.java` / `DaemonClient.kt`).
4. When a cellular call goes unanswered past your configured delay, the daemon answers the call, injects your `48 kHz` PCM greeting + tone, records the caller's voicemail in Ogg/Opus, notifies `CallMonitorService`, and saves the file locally.

## 6. Technical Architecture

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the full module diagram and subsystem breakdown covering `:app`, `:libadb`, `shellserver/`, `:pure-tests`, `:daemon-tests`, and `:daemon-lint`.

## 7. Technology Stack

- **Language:** Kotlin + Java (shell daemon & vendored ADB library)
- **UI:** Jetpack Compose + Material 3 (Dark Navy & Charcoal theme + Light/System support)
- **Media & Audio:** AndroidX Media3 (`media3-exoplayer`, `media3-session`), Ogg/Opus framing, `48 kHz` mono PCM greeting pipeline
- **Background & Telecom:** WorkManager, Android `InCallService` (`CallTracker`), Foreground Services (`mediaPlayback`, `specialUse`, `shortService`)
- **Local Transport & Crypto:** Vendored `libadb-android` (`3.1.1`), `spake2-android` (`2.2.1`), BouncyCastle (`1.87`), Conscrypt (`2.10.0`)

## 8. Installation

1. Download `TzionX-Voice-v1.0.0.apk` and `SHA256SUMS.txt` from the [GitHub Releases](https://github.com/JohnSamuelJohnSamuelTitus/tzionx-voice/releases) page.
2. Verify the APK SHA-256 checksum against `SHA256SUMS.txt`.
3. Transfer the APK to an Android 12+ (`API 31+`) device and allow **Install unknown apps** when prompted.
4. Open **TzionX Voice**, review the Onboarding guide, grant notifications & media permissions, and complete the Wireless Debugging pairing wizard.
5. Open **Greeting** to record your custom greeting (or restore the offline default greeting), then open **Diagnostics** to run hardware checks and a live test call before relying on automatic answering.

## 9. Requirements and Permissions

- **OS Requirement:** Android 12 (`API 31`) or newer; Wi-Fi connection during initial Wireless Debugging pairing (and optionally after reboots unless *Start without Wi-Fi* is enabled).
- **Permissions Summary:** See [docs/PRIVACY.md](docs/PRIVACY.md) for the full permission breakdown. TzionX Voice **does not** declare `RECORD_AUDIO` or `READ_PHONE_STATE` (`WRITE_EXTERNAL_STORAGE` is also explicitly removed), and `INTERNET` is used exclusively for `127.0.0.1` loopback communication with the local shell daemon.

## 10. Wireless Debugging Setup

1. Open **Permissions & Setup** in TzionX Voice and enable **Developer Options** (e.g., on Samsung One UI: *Settings → About phone → Software information → tap Build number 7 times*).
2. In the **Wireless Debugging Pairing Wizard**, tap **Open Settings**, navigate to **Developer options**, enable **USB debugging** and **Wireless debugging**, then open **Wireless debugging → Pair device with pairing code**.
3. Keep the 6-digit pairing dialog open on screen, swipe down the notification shade, tap **Enter code** on the TzionX Voice notification, and submit the 6 digits.
4. Once paired, `KeepPaired` can optionally disable Android's ADB authorization timeout so pairing survives across weeks and reboots.

## 11. Building from Source

### Prerequisites
- JDK 17 (`javac --release 17`)
- Android SDK Platform `37.1` (or `36`/`37`) and Build-Tools `36.0.0` (`d8`)
- PowerShell 5.1+ (Windows) or `bash` (macOS/Linux)

### Build Commands

```powershell
# Build shell daemon + debug and release APKs
.\gradlew.bat :app:assembleDebug :app:assembleRelease --no-daemon

# Build shell capture daemon standalone (Windows / Unix)
powershell -ExecutionPolicy Bypass -File .\shellserver\build.ps1
# or on Linux/macOS: ./shellserver/build.sh

# Run host verification suites
.\gradlew.bat :pure-tests:test :daemon-tests:test :libadb:testDebugUnitTest :daemon-lint:lint --no-daemon
```

To sign release builds locally, supply `TZIONX_KEYSTORE`, `TZIONX_KEYSTORE_PASSWORD`, `TZIONX_KEY_ALIAS`, and `TZIONX_KEY_PASSWORD` environment variables or a local `keystore.properties` file (never commit signing credentials).

## 12. Privacy and Local Data Storage

All voicemail recordings, greetings, call-history matches, and preferences remain stored locally on your device (`Recordings/JemRec`, user-selected SAF folder, or app-private storage). TzionX Voice contains zero cloud servers, zero analytics, and `android:allowBackup="false"`. See [docs/PRIVACY.md](docs/PRIVACY.md).

## 13. Known Limitations and Compatibility

- **Powered Off / No Signal:** No on-device Android app can answer calls when the phone is powered off, in airplane mode, or out of cellular coverage.
- **Carrier Voicemail Race:** If your mobile carrier forwards unanswered calls to carrier voicemail sooner than TzionX Voice's ring delay (e.g., 15s vs 20s), shorten TzionX Voice's ring delay or check **Carrier Voicemail Timer** in **Diagnostics**.
- **Device & Carrier Differences (VoLTE / OEM HALs):** Call-uplink greeting playback and dual-channel recording depend on OEM audio routing and VoLTE HAL behavior. If callers cannot hear your greeting or caller audio sounds silent during a test call, toggle **Mono Calls Mode** in **Answering & Call Settings** and re-test via **Diagnostics**.
- **Hardware Verification Disclosure:** Host builds, unit tests (`849` passing host tests), daemon lint checks, and release APK signature checks were verified cleanly in this release pipeline. Automated hardware testing on specific target devices (such as Samsung Galaxy F05 `SM-E055F`) was not attached in the build environment; see [DEVICE_COMPATIBILITY_REPORT.md](DEVICE_COMPATIBILITY_REPORT.md) and [TESTING_REPORT.md](TESTING_REPORT.md).

## 14. Licensing and Third-Party Acknowledgements

- **License:** Apache License, Version 2.0 ([LICENSE](LICENSE)).
- **Attributions & Notices:** See [NOTICE.md](NOTICE.md) and in-app notices at `app/src/main/assets/licenses/NOTICES.txt`.
- **Key Upstream Projects:**
  - [JemRec](https://github.com/jemcik/JemRec) — Apache-2.0 (Copyright 2026 Yevhen Yemchynskyi)
  - [scrcpy](https://github.com/Genymobile/scrcpy) (`v4.1`) — Apache-2.0
  - [libadb-android](https://github.com/MuntashirAkon/libadb-android) (`3.1.1`) — Apache-2.0 / BSD-3-Clause / MIT
  - [spake2-android](https://github.com/MuntashirAkon/spake2-java) (`2.2.1`) — LGPL-3.0
  - [Bouncy Castle](https://www.bouncycastle.org/) (`1.87`) — MIT
  - [Conscrypt](https://github.com/google/conscrypt) (`2.10.0`) — Apache-2.0

## 15. Releases

Official signed APKs and `SHA256SUMS.txt` checksums are published under [GitHub Releases](https://github.com/JohnSamuelJohnSamuelTitus/tzionx-voice/releases) starting with **`v1.0.0` (`TzionX Voice v1.0.0 — First Public Release`)**.

## 16. Developer Credits

**Designed and developed by TzionX.**  
Built on open-source engineering from [JemRec](https://github.com/jemcik/JemRec).
