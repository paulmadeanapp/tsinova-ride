# Troubleshooting

| Symptom | What to check |
|---|---|
| APK will not install | Android 8+, complete unmodified download, sufficient storage, installation permission for the source, and any device/store verification prompt. Check the official checksum. An old version or mismatched signature may be blocked. Do not disable Play Protect as a routine workaround. |
| No bike in search | Bike awake, Bluetooth enabled, Nearby Devices allowed; on Android 8–11 also check location permission and phone Location switch. Move closer and disconnect other apps/phones. Search runs for 12 seconds. |
| Connected but readings absent | Verify the exact advertised Bluetooth name, correct bike and protocol compatibility. Leave the advanced plaintext option off unless known to be required. |
| Lamp/assistance greyed out | Wait for fresh telemetry; check connection status and any pending command. A pending request times out after six seconds. |
| Tapped assistance but no change | The bike must report the requested state. Amber means pending; current telemetry determines the highlighted level. Check exported diagnostics if the request remains unconfirmed. |
| Link drops when phone sleeps | Confirm a connection notification/service exists. Inspect the phone's per-app battery/background settings. If necessary allow background operation/unrestricted battery use for TSINOVA Ride and retest. Settings vary by manufacturer. This cannot guarantee immunity to OS termination. |
| Saved bike does not reconnect after force-stop | Reopen the app and reconnect. It does not silently restart at phone boot or after force-stop/process termination. |
| Range does not seem to learn | The 50 km figure is a full-charge starting assumption. Learning needs enough valid riding/battery drop; charging, noise, gaps and N assistance can interrupt a window. Tap the range card for details. |
| Trip differs from another device | It is integrated from bike speed and excludes gaps; calibration/reporting differences affect it. |
| Orientation button appears ineffective | Tap once, allow the screen to settle and check the full layout. Record phone model, Android version and any OS rotation/display restrictions. Check device-specific behaviour; this release does not guarantee camera-cutout clearance. |
| Data disappeared | Clear storage/uninstall erases local data; the app has no cloud restore. |

For support, export via **Bluetooth > Export connection diagnostics**, review/redact the saved file,
and use the repository's issue template. Include the installed app version so it can be matched to the correct source.

## Power bar

A dash means missing/stale/invalid PO, not zero. A real 0 has no lit segments. PO 1–4 also has no lit segment because the bar rounds to nearest ten, but the raw number is still displayed. PO 95–100 fills all ten. Do not diagnose a motor fault from the PO indicator alone; its physical units are unconfirmed.
