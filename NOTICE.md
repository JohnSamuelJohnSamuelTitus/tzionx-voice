# Third-party notices and copyright attribution

**TzionX Voice** is licensed under the Apache License, Version 2.0 (see [LICENSE](LICENSE)).

- **TzionX Voice UI, Branding, Build Scripts & Packaging (`app/src/main/java/com/tzionx/voice/**`, resources, documentation):** Copyright 2026 TzionX.
- **Core Answering-Machine, Shell Capture, ADB Transport & Audio Foundation (`app/src/main/java/com/jemcik/jemrec/**`, `shellserver/`, `libadb/`):** Derivative work based on [JemRec](https://github.com/jemcik/JemRec), Copyright 2026 Yevhen Yemchynskyi, licensed under the Apache License, Version 2.0.

The release APK bundles complete required third-party notices and license texts in `app/src/main/assets/licenses/` (`NOTICES.txt`, `Apache-2.0.txt`, `LGPL-3.0.txt`, `GPL-3.0.txt`), verified at build time against `releaseRuntimeClasspath` by `:app:checkLicenceNotices`.

---

## JemRec (Upstream Foundation)

Copyright 2026 Yevhen Yemchynskyi. Licensed under Apache License 2.0.  
Source: <https://github.com/jemcik/JemRec>

TzionX Voice preserves JemRec's shell-side capture daemon, mutual HMAC-SHA256 loopback authentication, embedded ADB client transport, Media3 playback service, and call monitoring architecture. Modifications to upstream files are documented in `shellserver/PATCHES.md` and `libadb/PATCHES.md`.

---

## libadb-android & spake2-android

**libadb-android:** Copyright 2021 Muntashir Al-Islam.  
Dual licensed GPL-3.0-or-later **OR** Apache-2.0. Taken under **Apache-2.0**.  
Five files also carry explicit permissive notices per their SPDX headers:
- BSD-3-Clause: `AdbConnection`, `AdbProtocol`, `AdbStream` (Copyright 2013 Cameron Gutman) and `AdbAuthenticationFailedException` (Copyright 2020 Sam Palmer)
- MIT: `PRNGFixes` (Copyright 2013 Google Inc.)

Source: <https://github.com/MuntashirAkon/libadb-android> (vendored at tag `3.1.1`, commit `c849886`, in `libadb/`). Upstream patches are documented in [libadb/PATCHES.md](libadb/PATCHES.md), and license texts are preserved in `libadb/COPYING` and `libadb/LICENSES/`.

**spake2-android (2.2.1):** Copyright 2021 Muntashir Al-Islam, licensed under **LGPL-3.0** (with native `spake2-c` under LGPL-3.0-or-later, containing BoringSSL SPAKE2 under ISC Copyright 2020 Google Inc., fiat-crypto Curve25519 under MIT, and GNU C Library SHA-512 under LGPL-2.1-or-later). Bundled `LGPL-3.0.txt` and `GPL-3.0.txt` travel inside the APK as required by LGPL section 4.  
Source: <https://github.com/MuntashirAkon/spake2-java>

---

## scrcpy (`shellserver/`)

Copyright 2018 Genymobile; Copyright 2018-2026 Romain Vimont. Licensed under **Apache-2.0**.  
Source: <https://github.com/Genymobile/scrcpy> (tag `v4.1`).

Vendored as an audio-only server closure in `shellserver/` and built from source via `shellserver/build.ps1` / `shellserver/build.sh`. Package names under `com.genymobile.scrcpy` are preserved for transparent upstream diffing. See [shellserver/PATCHES.md](shellserver/PATCHES.md) and [shellserver/LICENSE-scrcpy](shellserver/LICENSE-scrcpy).

---

## Bouncy Castle

Copyright 2000-2026 The Legion of the Bouncy Castle Inc. Licensed under the **MIT** license.  
Used for X.509 certificate generation and ADB key handling.  
Website: <https://www.bouncycastle.org/licence.html>

---

## Conscrypt

Copyright The Android Open Source Project. Licensed under **Apache-2.0**.  
Bundled so SPAKE2 TLS channel binding (`Conscrypt.exportKeyingMaterial`) uses public Conscrypt APIs cleanly without private/hidden API exemptions.  
Source: <https://github.com/google/conscrypt>

---

## AndroidX, Jetpack Compose, Jetpack Media3, Kotlin, Guava, JSpecify & Material Icons

- **AndroidX, Jetpack Compose & Jetpack Media3:** Apache License 2.0
- **Kotlin stdlib, kotlinx.coroutines, kotlinx.serialization, JetBrains Annotations:** Apache License 2.0 (with JSR-310 BSD notice where applicable in `NOTICES.txt`)
- **Guava & JSpecify:** Apache License 2.0
- **Notification Vector Icons (`app/src/main/res/drawable/ic_notify_*.xml`):** Google Material Icons (Apache License 2.0, <https://github.com/google/material-design-icons>)

*(Note: Upstream JemRec's bundled SIL OFL typefaces and website SVG assets were removed from TzionX Voice, which uses native Material 3 system typography and custom vector branding.)*

---

## ShizuCallRecorder (Reference Only)

`kitsumed/ShizuCallRecorder` (GPL-3.0) served only as architectural inspiration in upstream JemRec research; zero code from it is included in TzionX Voice.
