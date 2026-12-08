# Privacy & Local Data Storage — TzionX Voice

**Designed and developed by TzionX.**

TzionX Voice is built from the ground up as a **zero-cloud, offline-first** Android voicemail application.

---

## 1. Zero Cloud, Zero Telemetry, Zero AI

- **No Backend Servers:** TzionX Voice does not operate or connect to any remote server, cloud telephony gateway, or external voicemail service.
- **No Analytics or Ads:** Zero analytics SDKs, crash-reporting trackers, advertising identifiers, or telemetry pipelines exist in the codebase.
- **No External AI APIs:** No audio or caller metadata is ever sent to cloud transcription or AI services. (The optional "Restore Default Greeting" tool uses only Android's built-in on-device Text-to-Speech engine.)

---

## 2. Why `INTERNET` Permission Appears in the Manifest

Android requires `android.permission.INTERNET` for an app to open **any** TCP socket—even a local loopback socket on `127.0.0.1`.  
TzionX Voice declares `INTERNET` strictly for:
1. Pairing and connecting locally via `libadb` to `adbd` on the phone itself during Wireless Debugging setup/revival.
2. Sending authenticated commands to the shell capture daemon on `127.0.0.1`.

No outgoing internet connections are initiated by TzionX Voice.

---

## 3. Permissions Actually Used & Permissions Deliberately Omitted

| Permission | Purpose |
| :--- | :--- |
| `POST_NOTIFICATIONS` | Voicemail arrival alerts, Wireless Debugging 6-digit pairing notification box, capture notifications. |
| `READ_MEDIA_AUDIO` (API 33+) / `READ_EXTERNAL_STORAGE` (API 32) | Lets TzionX Voice display recordings created prior to an app reinstall. |
| `READ_CALL_LOG` & `READ_CONTACTS` *(Optional)* | Matches saved recordings with caller names, phone numbers, and contact photos locally. |
| `MANAGE_ONGOING_CALLS` *(Granted via local ADB)* | Binds `CallTracker` (`InCallService`) for exact answer/disconnect detection without replacing your dialer. |
| `WRITE_SECURE_SETTINGS` *(Granted via local ADB)* | Re-enables Wireless Debugging briefly after device reboot so the shell daemon can restart automatically. |
| `FOREGROUND_SERVICE` (`MEDIA_PLAYBACK`, `SPECIAL_USE`) | Keeps Media3 voicemail playback alive with screen off and completes socket drain at call end. |
| `RECEIVE_BOOT_COMPLETED` / `WAKE_LOCK` | Reschedules daemon revival on device restart and handles USB cable disconnect events cleanly. |
| `USE_FULL_SCREEN_INTENT` / `SYSTEM_ALERT_WINDOW` / `VIBRATE` | Optional Ask-First recording confirmation prompts. |

**Deliberately Omitted (`tools:node="remove"`):**
- **`RECORD_AUDIO`:** The app process never opens the device microphone directly.
- **`READ_PHONE_STATE` & `WRITE_EXTERNAL_STORAGE`:** Stripped by manifest merger rules so third-party dependencies cannot request broad unnecessary phone/storage permissions.

---

## 4. Where Your Data Is Stored

- **Audio Recordings & Voicemails:** Stored locally as Ogg/Opus files in Android's standard `Recordings/JemRec` directory via `MediaStore` (or a user-chosen local folder via Storage Access Framework), with an app-private fallback if external storage is unavailable.
- **Greeting Audio:** Saved locally in private internal storage (`filesDir/greeting.pcm`).
- **UI Preferences & Read/Unread State:** Saved locally in private `SharedPreferences` (`tzionx_ui` & app prefs, excluded from Google cloud backup via `android:allowBackup="false"` and `data_extraction_rules.xml`).
- **Deleted Items (Trash):** Deleted recordings stay recoverable locally in Trash for 30 days (configurable retention rules in Storage Management) or can be permanently erased immediately.
