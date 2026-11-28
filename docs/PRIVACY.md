# TSINOVA Ride privacy policy

Version: 0.3.5. Policy date: 28 November 2026.

## Operation and data

TSINOVA Ride is an independent offline Bluetooth bicycle controller. The app has no TSINOVA login,
company backend, advertising, analytics or INTERNET permission. It communicates directly with the
selected nearby bicycle over Bluetooth.

The app stores the following locally in its private Android storage:

- Saved bike Bluetooth names, addresses, optional friendly names and the selected connection.
- Per-bike trip distance and range-learning model data.
- Display orientation preference.
- A bounded diagnostic log including connection events, device/Android information, raw Bluetooth
  traffic, commands and telemetry (including speed, battery, assistance and raw PO). Exported reports can include bike identifiers and timestamps.

Scan results for nearby devices are displayed during discovery. Selecting a device saves its details.
On Android 8–11, Android requires location permission for BLE discovery. This app does not implement
GPS location collection, route recording or map tracking.

## Sharing and exports

The app does not automatically upload or send these data to the publisher, TSINOVA or an analytics
service. The bike receives control commands via Bluetooth. If you choose **Export connection
diagnostics**, the app creates a local export and uses Android's document picker to save it to the
location you select. If that destination is a cloud provider, that provider may sync the file under
its own terms. Review and redact identifiers before sharing an export with anyone.

Any information you choose to post in a public support issue is public. The hosting platform and
APK download provider have their own privacy policies, separate from this app.

## Retention and deletion

Saved settings and completed learning persist until changed or removed. Connection logs rotate
within a bounded size. **Reset trip** resets trip distance; **Reset learning** resets the selected
bike's range model. Deleting a saved connection removes that entry, but does not guarantee removal
of that identifier from earlier logs or all per-bike stored values.

To erase all app-private data, use Android **Settings > Apps > TSINOVA Ride > Storage > Clear storage**
or uninstall the app. These actions also erase saved connections and learning. Manually exported
files remain at their selected destinations until you delete them there. No cloud backup/restore
feature is provided; the manifest disables Android automatic app backup.

## Permissions and contact

Bluetooth/Nearby Devices is needed for connection, older Android location permission for scanning,
and notifications for connection status. See [technical specifications](TECH-SPECS.md) for details.

For questions, use [GitHub Issues](https://github.com/paulmadeanapp/tsinova-ride/issues). Publisher: Paul Lincoln.
Do not include unredacted diagnostic exports or personal contact information in a public issue.
This policy describes version 0.3.5; later changes should be accompanied by an updated policy.
