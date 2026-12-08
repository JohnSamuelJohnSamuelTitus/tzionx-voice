# Changelog — TzionX Voice

## v1.0.0 — First Public Release (2026-12-08)

- **Version:** `1.0.0` (`versionCode = 10000`)
- **Application ID:** `com.tzionx.voice`
- **Credit:** Designed and developed by TzionX

### Highlights
- Integrated the [JemRec](https://github.com/jemcik/JemRec) shell-level answering machine, `libadb-android` v3.1.1 (SPAKE2 Wireless Debugging pairing), and `scrcpy` v4.1-based audio capture engine adapted cleanly for `com.tzionx.voice`.
- Built a complete **Dark Navy & Charcoal** Material 3 UI (with optional **Light** and **System** themes) across all 13 screens:
  1. Splash Screen
  2. 4-Step Onboarding
  3. Permissions & Setup Wizard
  4. Wireless Debugging Pairing Wizard (6-digit notification shade pairing)
  5. Hardware & Audio Diagnostics (Self-test, Stage-1 probe, Carrier Voicemail timer check, Live Test Call)
  6. Dashboard (Answering status hero card, capture daemon status, total/unread metrics, local storage footprint)
  7. Voicemail Inbox (All, Voicemails, Unread, Saved, Deleted, Call Log filters, search, batch selection)
  8. Message Playback Player (interactive waveform scrubber, seek bar, `0.75x–2.0x` playback speed, speaker/earpiece switching, keep star, SAF `.ogg` export, native Share Sheet `.m4a`/`.ogg` sharing, delete to Trash)
  9. Greeting Management (custom voice greeting via shell daemon, preview, replace/delete, canonical default greeting script, offline Android TTS default greeting restore)
  10. Answering-Machine Settings (ring delay `3–30s`, Do Not Disturb override, dual-SIM selector, max recording duration, recording quality, exact call tracking, Mono Calls toggle for VoLTE, Caller rules, Messenger call rules)
  11. Storage Management (local folder selection, filename formatting, auto-delete retention rules, Trash restoration, empty Trash)
  12. Privacy & Security Settings (zero-cloud loopback HMAC audit card, pairing persistence, debugging notification hiding, behavior-when-off modes, background battery guidance, reset setup)
  13. About TzionX Voice (appearance switcher, onboarding/diagnostics shortcuts, built-in offline Third-Party Notices & Apache-2.0 / LGPL-3.0 / GPL-3.0 license viewer)
- Added cross-platform Windows PowerShell daemon build ([shellserver/build.ps1](shellserver/build.ps1)) alongside `shellserver/build.sh`.
- Signed official `TzionX-Voice-v1.0.0.apk` using TzionX's production RSA 2048-bit APK Signature Scheme v2 keystore (kept local outside source control).
