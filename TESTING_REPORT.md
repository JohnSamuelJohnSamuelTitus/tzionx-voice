# TzionX Voice — Build, Verification & Testing Report

**Product:** TzionX Voice (`com.tzionx.voice`)  
**Version:** `1.0.0` (`versionCode = 10000`, `minSdk = 31`, `targetSdk = 36`, `compileSdk = 37.1`)  
**Developer:** Designed and developed by TzionX.  
**Build Host OS:** Windows (`shellserver/build.ps1`, JDK 17.0.21, Android SDK Build-Tools `36.0.0`, Platform `android-37.1`)

---

## 1. Host Build, Lint, Signing & Unit Test Results

All passing checks below were executed after the final source edits:

| Check / Task | Outcome | Exact Observed Details |
| :--- | :--- | :--- |
| `shellserver/build.ps1` / `:app:buildShellServer` | **PASSED** | Compiled 90 Java files (`javac --release 17`) against `android-37` and dexed with `d8 --min-api 31` into `shellserver/jemrec-capture.jar` (`140,083` bytes, sha256 prefix `84e565ac622d976c`). |
| `:pure-tests:test` | **PASSED (245/245)** | 245 tests across 19 test files (including `TzionUiHelpersTest`), 0 failures, 0 errors, 0 skipped. |
| `:daemon-tests:test` | **PASSED (594/594)** | 594 tests across 34 test files (including `HandshakeTest` HMAC vector checks and `WireTest` protocol fixtures), 0 failures, 0 errors, 0 skipped. |
| `:libadb:testDebugUnitTest` | **PASSED (10/10)** | 10 tests across 3 test files (including `VerbatimTest` SHA-256 verification against upstream `libadb-android` 3.1.1), 0 failures, 0 errors, 0 skipped. |
| `:daemon-lint:lint` | **PASSED** | Android Lint `NewApi` + `InlinedApi` with `warningsAsErrors = true` across `shellserver/src` (`minSdk = 31`). |
| `:app:checkLicenceNotices` | **PASSED** | Verified `app/src/main/assets/licenses/NOTICES.txt` matches every module on `releaseRuntimeClasspath`. |
| `:app:assembleDebug` | **PASSED** | Output: `app/build/outputs/apk/debug/app-debug.apk` (`62,807,839` bytes). |
| `:app:minifyReleaseWithR8` & `:app:lintVitalRelease` | **PASSED** | R8 shrinking + resource shrinking and vital release lint passed cleanly. |
| `:app:assembleRelease` | **PASSED** | Output: `app/build/outputs/apk/release/app-release.apk` (`11,168,509` bytes). |
| `apksigner verify --print-certs` | **PASSED** | `Verified using v2 scheme (APK Signature Scheme v2): true`; Signer #1 `CN=TzionX Voice, OU=Mobile Engineering, O=TzionX, L=Bengaluru, ST=Karnataka, C=IN` (RSA 2048-bit, SHA-256 `38c75a37a57a6c3fcf1acaac65ae8638c11567fb08410b4afd27ecf8da85c347`). |
| `:app:testDebugUnitTest` | **BLOCKED (NETWORK TLS)** | Could not compile `:app:compileDebugUnitTestKotlin` because `com.google.truth:truth:1.4.0` and `com.squareup.okhttp3:mockwebserver:4.12.0` (transitive test dependencies of `androidx.media3:media3-test-utils:1.11.1`) failed TLS handshake (`PKIX path building failed`) when resolving from `https://repo.maven.apache.org/maven2/`. |

### Compiled Release APK Badging & Permissions (`aapt2 dump badging`)
- **Package:** `name='com.tzionx.voice'`, `versionCode='10000'`, `versionName='1.0.0'`
- **SDK:** `sdkVersion:'31'`, `targetSdkVersion:'36'`
- **Permissions:** `INTERNET` (127.0.0.1 loopback socket only), `ACCESS_NETWORK_STATE`, `WRITE_SECURE_SETTINGS`, `MANAGE_ONGOING_CALLS`, `READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE` (maxSdkVersion 32), `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `READ_CALL_LOG`, `READ_CONTACTS`, `USE_FULL_SCREEN_INTENT`, `SYSTEM_ALERT_WINDOW`, `VIBRATE`, `com.tzionx.voice.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. (`RECORD_AUDIO`, `READ_PHONE_STATE`, and `WRITE_EXTERNAL_STORAGE` are excluded per privacy/manifest merger rules.)

---

## 2. Samsung Galaxy F05 (`SM-E055F`) 15-Step Hardware Test Plan Status

`adb.exe devices -l` confirmed **no Samsung Galaxy F05 (`SM-E055F`) attached** (`localhost:6520 offline` only). All 15 hardware tests remain pending real device attachment:

| Test # | Scenario | Status |
| :--- | :--- | :--- |
| 1 | Fresh install of release APK on `SM-E055F` | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 2 | Onboarding & Permissions wizard walkthrough | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 3 | One UI Wireless Debugging 6-digit notification pairing | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 4 | Shell daemon launch & mutual HMAC handshake verification | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 5 | Custom greeting recording, preview, replace & offline default restore | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 6 | Diagnostics Stage-1 hardware audio route checks | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 7 | Jio SIM VoLTE carrier voicemail timer check (`CarrierDialog`) | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 8 | Live incoming VoLTE test call auto-answer & greeting confirmation | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 9 | Caller voice recording & beep transition over VoLTE | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 10 | Call disconnection detection & local Ogg/Opus voicemail save | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 11 | Local voicemail notification with Play / Share / Delete actions | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 12 | Voicemail player controls (seek, 0.75x–2.0x speed, earpiece toggle, export, share) | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 13 | Storage & Trash retention flows (`Restore`, `Delete`, `Empty Trash`) | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 14 | Samsung One UI background survival (Unrestricted battery) | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
| 15 | Full device reboot recovery (`BootReceiver` + `KeepPaired`) | **PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)** |
