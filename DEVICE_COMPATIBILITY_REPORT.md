# TzionX Voice — Device Compatibility Report (Samsung Galaxy F05 Target Audit)

**Product:** TzionX Voice (`com.tzionx.voice`)  
**Target Handset:** Samsung Galaxy F05 (`SM-E055F`), Android 16 / API 36, Samsung One UI, Jio SIM / VoLTE  
**Upstream Reference:** JemRec (`https://github.com/jemcik/JemRec`)

---

## 1. Hardware Availability Disclosure

During all build and verification sessions in this environment, `adb.exe devices -l` reported:

```text
List of devices attached
localhost:6520         offline transport_id:1
```

No physical Samsung Galaxy F05 (`SM-E055F`) or booted Android handset was connected. Per strict engineering integrity requirements, **runtime VoLTE/cellular compatibility on `SM-E055F` has NOT been assumed from other Samsung devices (such as Galaxy S23) and remains `PENDING REAL-DEVICE HARDWARE (SM-E055F NOT ATTACHED)`.**

---

## 2. Target Evaluation Matrix (`SM-E055F`, Android 16 / One UI / Jio VoLTE)

| # | Compatibility Area | Engine Mechanism in TzionX Voice | Status on `SM-E055F` | Notes for First Real-Device Run |
|---|---|---|---|---|
| 1 | Incoming cellular calls | `CallTracker` (`InCallService` via `MANAGE_ONGOING_CALLS`), `CallWatch` (`dumpsys telecom` in shell daemon) | **PENDING REAL-DEVICE HARDWARE** | Verify Samsung One UI dialer handoff & Jio VoLTE call states in `CallMonitorService`. |
| 2 | Jio SIM compatibility | Dual/single SIM filter (`AnsweringMachine.setSim`), India carrier VoLTE | **PENDING REAL-DEVICE HARDWARE** | Select specific Jio SIM slot or `Both SIMs` in **Answering & Call Settings**. |
| 3 | VoLTE audio & caller capture | `PhoneCapture` (`AudioRecord` shell UID), `MonoCallsSetting` | **PENDING REAL-DEVICE HARDWARE** | Toggle **Mono Calls Mode** if caller voice is silent or single-channel on MediaTek/Exynos VoLTE HAL. |
| 4 | Automatic call answering | `Answering` / shell `TelecomManager` answer + `DELAYS` (`3–30s`) | **PENDING REAL-DEVICE HARDWARE** | Verify carrier voicemail wait timer via **Diagnostics -> Carrier Voicemail Timer** (`AnswerDialog.CARRIER`). |
| 5 | Greeting transmission to caller | `GreetingPlayer` + `AnswerEffects` (48 kHz mono `greeting.pcm`) | **PENDING REAL-DEVICE HARDWARE** | Verify both **Hardware & Audio Route Check** (`stageOne`) and **Live Voicemail Test Call** on incoming Jio call. |
| 6 | Beep transmission | Built-in beep sequence after `greeting.pcm` playback in `AnswerMachine` | **PENDING REAL-DEVICE HARDWARE** | Confirm caller hears tone before uplink mute lifts / message recording starts. |
| 7 | Caller message recording | `PhoneCapture` -> `RecordingSaver` (`.ogg` Opus, `message` marker tag) | **PENDING REAL-DEVICE HARDWARE** | Confirm voicemail badge appears in **Voicemail Inbox -> Voicemails**. |
| 8 | Message playback & export | Media3 `PlaybackService` (`0.75x–2.0x`), speaker/earpiece routing, `.m4a`/`.ogg` share & SAF export | **PENDING REAL-DEVICE HARDWARE** | Verify proximity earpiece switching and Android Share Sheet / SAF export. |
| 9 | Background execution (One UI) | `RecorderLifecycle` WorkManager periodic revive + `AutoStart` (`com.samsung.android.lool` Samsung Device Care check) | **PENDING REAL-DEVICE HARDWARE** | Set TzionX Voice Battery setting to **Unrestricted** in Samsung One UI during Setup Step 4. |
| 10 | Device restart recovery | `BootReceiver` + `KeepPaired` (`adb_wifi_timeout` disabled) + `StartWithoutWifi` optional fallback | **PENDING REAL-DEVICE HARDWARE** | Reboot `SM-E055F` and confirm auto-revive on Wi-Fi reconnection without re-pairing. |

---

## 3. Built-In Diagnostics Available on First Device Connect

Once `SM-E055F` is connected over USB/ADB or installed directly via `app-release.apk`, open **Diagnostics** (`TzionDiagnosticsScreen`) to execute:
1. **Run Self-Test** (`vm.selfTest()`)
2. **Hardware & Audio Route Check** (`vm.answer.runChecks()`)
3. **Carrier Voicemail Timer** (`vm.answer.checkCarrier()`)
4. **Live Voicemail Test Call** (`vm.answer.startTest(...)`)
5. **Copy Compatibility Report** (`vm.answer.copyReport()`)
