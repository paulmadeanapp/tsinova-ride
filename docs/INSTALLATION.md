# Install TSINOVA Ride

## Requirements

- Android 8.0 or newer and Bluetooth Low Energy.
- A compatible TSINOVA bicycle, switched on and within Bluetooth range.
- The complete `tsinova-ride-standalone-0.3.5.apk` from the project release.

No earlier app installation, TSINOVA account, QR scan, root access or USB debugging is required
by the application. Android/store verification requirements can vary by device and region.

## Install

1. Download the APK to the phone, or transfer the APK from a computer.
2. Open it using the browser's download list or the phone's Files app.
3. If Android requests permission for that app to install unknown applications, open its
   **Install unknown apps** setting and allow that source, then return to the installer.
   You can turn that permission off again after installing.
4. Tap **Install**, then open **TSINOVA Ride**. Follow system security prompts; do not disable
   device protection just to suppress a warning. See troubleshooting if installation is blocked.
5. Grant **Nearby Devices/Bluetooth** when requested. On Android 8–11 the app requests location
   permission for Bluetooth scanning; enabling the phone's Location setting may also be necessary.
6. On Android 13+, allow notifications to see the bike-connection status and disconnect action.

## First connection

1. Turn on the bike. Close/disconnect the original TSINOVA app, other controller apps or other
   phones that may already be connected.
2. In TSINOVA Ride, open **Bluetooth** and tap **Search nearby Bluetooth devices**.
3. Select your own bike. Enter an optional friendly name. Keep the exact advertised Bluetooth
   name: the normal protocol derives its key from that name.
4. Leave **Legacy unencrypted bike (advanced)** unchecked unless your hardware has been
   independently confirmed to require that mode.
5. Tap **Save & connect**. Return to the controller and wait for live readings.
6. Check the headlight and assistance controls while stationary, with the driven wheel clear
   of the ground during an initial assistance test.

No manual pairing in Android's Bluetooth settings is normally needed for this BLE connection.
The selected saved bike is attempted on later app openings. The connection service attempts
reconnection after link loss while it remains running. It does not auto-start at phone boot.

## Existing installations

- Installing over either previous **TSINOVA Ride** portrait/landscape edition with the same
  signing certificate preserves saved bikes, trip distance and learned range.
- Do not uninstall first if you want to retain that data. Clear storage/uninstall removes
  the app's local data, and there is no cloud restoration or settings-backup/import feature.
- The original manufacturer's app and early `org.tsinova.offline` recovery app are different
  packages. Their saved data is not imported.
- A lower-version APK can be blocked as a downgrade. A differently signed APK cannot normally
  replace this package. Do not uninstall to solve this without first accepting the data loss.

## Orientation and sleeping

Tap **↻** beside Bluetooth to switch layouts. The choice is remembered and the Bluetooth menu
follows it. A fresh install starts in portrait. The visible controller keeps the display awake;
pressing the power button can sleep the phone. The active connection is owned by a foreground
service, but Android/manufacturer process and battery policies can still interrupt it.
