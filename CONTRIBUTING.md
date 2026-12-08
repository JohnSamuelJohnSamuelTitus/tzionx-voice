# Contributing to TzionX Voice

Thank you for your interest in improving **TzionX Voice** (*Designed and developed by TzionX*).

## Core Engineering Principles

1. **100% Offline & Privacy-First:** Never add cloud servers, remote analytics, crash telemetry, ads, subscriptions, or AI APIs.
2. **Preserve Engine Integrity:** Do not rewrite the `shellserver` capture pipeline, `Handshake.java` mutual HMAC authentication, or `libadb` without strong technical justification and full verification.
3. **Preserve Upstream Attribution:** TzionX Voice builds on JemRec (`Apache-2.0`), `scrcpy` (`Apache-2.0`), `libadb-android` (`Apache-2.0`), and `spake2-android` (`LGPL-3.0`). Always update `NOTICE.md`, `app/src/main/assets/licenses/NOTICES.txt`, `libadb/PATCHES.md`, and `shellserver/PATCHES.md` when modifying upstream modules or adding dependencies.
4. **Honest Compatibility Claims:** Never fake audio capture, never bypass Android permissions illicitly, and clearly document per-device / carrier VoLTE test scope.

## Local Build & Verification

Before opening a pull request:

```powershell
# Compile shell capture daemon + debug & release APKs
.\gradlew.bat :app:assembleDebug :daemon-lint:lint :pure-tests:test :daemon-tests:test :libadb:testDebugUnitTest --no-daemon
```

Keep commits focused, exclude build outputs/keystores/recordings (`.gitignore`), and follow Kotlin official code style.

## Pull Request Checklist

- [ ] Code compiles cleanly with zero new lint errors (`warningsAsErrors = true`)
- [ ] All unit tests in `:pure-tests:test`, `:daemon-tests:test`, and `:libadb:testDebugUnitTest` pass
- [ ] License notices pass `:app:checkLicenceNotices`
- [ ] No secrets, keystores, personal logs, or test audio files are staged
