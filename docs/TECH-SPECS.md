# Technical specifications — 0.3.5

| Field | Value |
|---|---|
| Installed app label | TSINOVA Ride |
| Suggested public listing title | TSINOVA Ride (Unofficial) |
| Version name / Android version code | 0.3.5 / 36 |
| Application ID | org.tsinova.controller |
| Internal Java namespace | org.tsinova.offline (retained implementation namespace) |
| Minimum Android | 8.0, API 26 |
| Target Android SDK | API 35; this is not a maximum supported Android version |
| Hardware | Bluetooth Low Energy and a compatible TSINOVA controller |
| APK | Single complete standalone APK; no split APKs or expansion files |
| APK size | 53,749 bytes (approximately 52.5 KiB) |
| CPU architecture | Java/Dalvik bytecode; no bundled native .so libraries or ABI-specific APK splits |
| Power display | Raw optional PO number plus ten-segment bar; nearest-ten rounding, 95–100 lights all ten; not watts |
| Display | Full-screen portrait/landscape; manual toggle and stored preference |
| Units | km/h, km, battery percent |
| Connection | BLE GATT service FF00; notifications FF01, writes FF02 |
| Protocol | Recovered JSON framing; encrypted mode uses the advertised-name-derived DES protocol expected by compatible bikes; advanced legacy plaintext option |
| Background component | connectedDevice foreground service; START_NOT_STICKY |
| Reconnection | Attempts after link loss while connection service remains active; not an unattended boot/force-stop restart |
| Trip | Time integration of bike-reported speed; gaps excluded |
| Range | 50 km full-charge prior, learned consumption, saved per-bike models |
| Server / account / ads / analytics | None; no INTERNET permission |
| Storage | App-private preferences and bounded connection log; manual diagnostic export |
| APK signing | Verified APK Signature Scheme v2/v3; same certificate as earlier TSINOVA Ride editions |
| Signing certificate SHA-256 | `b9569f83378a57ade1544761e40911d7ffba2d1bf1598ed4f0a1a21a6c0ff189` |
| Build toolchain | JDK 17+, Android SDK platform 35, Android build-tools 35.0.0 |
| Runtime dependencies | Android framework and standard Java APIs; no bundled external runtime library |

The legacy bike protocol is an interoperability requirement, not a claim of modern cryptographic
security. BLE compatibility is narrower than simply finding an FF00 device; the bike must speak
the expected telemetry/command protocol. This is not a universal e-bike controller.

## Permissions

| Permission | Purpose |
|---|---|
| BLUETOOTH / BLUETOOTH_ADMIN, up to Android 11 | Older Android Bluetooth access. |
| ACCESS_FINE_LOCATION, up to Android 11 | BLE discovery permission on older Android; no GPS/route tracking implemented. |
| BLUETOOTH_SCAN / BLUETOOTH_CONNECT, Android 12+ | Find and connect to the bike. Scan permission declares neverForLocation. |
| FOREGROUND_SERVICE / FOREGROUND_SERVICE_CONNECTED_DEVICE | Keep the connected-bike service active under Android's foreground-service model. |
| POST_NOTIFICATIONS | Connection notification on Android 13+. |

No camera, contacts, microphone, SMS, broad storage or internet permissions are requested.
Diagnostic export uses Android's document picker to write only to the destination chosen by the user.

The publisher has not changed or re-signed the APK while preparing this repository. The PO-enabled source retains the accepted 0.3.2 layout/borders; the withdrawn experimental alignment change is not part of this release.
