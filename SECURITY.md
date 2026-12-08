# Security Policy — TzionX Voice

**Designed and developed by TzionX.**

TzionX Voice operates a local shell-privileged capture daemon via Android Wireless Debugging so that cellular voice greeting injection and voicemail recording work completely offline without cloud telephony servers. Security bugs could expose call recordings or debugging controls, so we treat vulnerability reports with high priority.

## Reporting a Vulnerability

Please report security issues **privately** rather than opening a public GitHub Issue:

- **GitHub Private Vulnerability Reporting:** Use the Security Advisories tab on the public `tzionx-voice` repository (`https://github.com/JohnSamuelJohnSamuelTitus/tzionx-voice/security/advisories/new`).

When reporting an issue, please include:
1. Device model, Android version, and OEM skin (e.g., Samsung One UI / Android 16).
2. TzionX Voice version (`1.0.0`, `versionCode 10000`) and build source (official signed release APK vs. source build).
3. Detailed reproduction steps or proof-of-concept. **Never attach real phone call recordings or personal phone numbers.**

## Supported Versions

| Version | Supported |
| :--- | :--- |
| `1.0.0` (latest release) | Yes |
| Earlier development builds | No (upgrade to `1.0.0`) |

## Security Architecture & Scope

TzionX Voice preserves the following defense-in-depth protections:
- **Loopback-Only Socket Isolation:** All communication between the Android UI app (`com.tzionx.voice`) and `shellserver` happens exclusively over `127.0.0.1` loopback (`INTERNET` permission is never used for external servers).
- **Mutual HMAC-SHA256 Handshake:** Every loopback command opens with a bilateral challenge-response (`Handshake.java` / `DaemonClient.kt`) bound to a per-install cryptographic token passed via process environment, preventing rogue local apps from spoofing or hijacking the daemon.
- **Explicit Token Verification on Exported Components:** `CallMonitorService` validates the per-install daemon token on shell wake intents; `PlaybackService` restricts session media access.
- **APK Integrity:** Official releases are signed with TzionX's production RSA 2048-bit key and published with matching `SHA256SUMS.txt` digests.

**Expected Design Behavior (Not Security Bugs):**
- Keeping USB Debugging enabled while TzionX Voice is active, or optionally enabling `Start without Wi-Fi` (open ADB TCP port guarded by Android's pairing authorization prompt), is explicitly disclosed to the user during onboarding and toggleable in **Privacy & Security**.
