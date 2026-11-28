# TSINOVA Ride (Unofficial)

![TS01-style app icon](docs/images/app-icon-128.png)

**An independent, offline Android controller for compatible TSINOVA electric bicycles.**
Connect directly over Bluetooth without a TSINOVA account or company server.
This community project is not affiliated with or endorsed by TSINOVA.

**[Download the complete APK](https://github.com/paulmadeanapp/tsinova-ride/releases/latest/download/tsinova-ride-standalone-0.3.5.apk)** ·
[All releases](https://github.com/paulmadeanapp/tsinova-ride/releases) · [Report an issue](https://github.com/paulmadeanapp/tsinova-ride/issues)

The current download is **v0.3.5**. It is a complete standalone app: no earlier installation is needed.
Requires **Android 8.0 or newer**, Bluetooth Low Energy and a compatible bicycle. Android 8.0 is the
minimum declared version, not a promise that every later phone/bike combination has been tested.

## Features

- Battery percentage and a ten-segment battery indicator.
- Bike-reported speed in km/h, plus estimated trip distance with reset.
- Live ten-segment **POWER (PO)** bar.
- Estimated remaining range, starting from a **50 km full-charge assumption** and learning from valid riding data.
- Built-in headlight on/off and **N / 1 / 2 / S** motor-assistance selection.
- Bluetooth search, save/select, rename and delete; remembered bike selection.
- Foreground Bluetooth connection service designed to remain active when the phone sleeps, with reconnect attempts after link loss.
- Portrait/landscape toggle with remembered selection; TS01-inspired launcher icon.
- No account, company backend, advertising, analytics or INTERNET permission.

## Install and connect

1. Download the `.apk` above to your Android phone and open it.
2. If requested, allow that browser or Files app to install unknown apps as well as get checked by Google Play Protect, then install TSINOVA Ride.
3. Enable Bluetooth and grant Nearby Devices/Bluetooth permission. Android 8–11 also requires location permission for BLE discovery.
4. Switch on the bike and disconnect other controller apps/phones.
5. Open **Bluetooth within the Tsinova app → Click Bluetooth on the top right corner and Search nearby Bluetooth devices in the Bluetooth Menu**, choose your bike, then **Save & connect**. You'll encounter a long list of Bluetooth devices around you. My bike, a Tsinova TS01 had a Bluetooth name that started with TS01xxxxxxxxxxx 
6. Wait for the app to confirm connection. Test Light and Assistance controls while stationary before riding.
7. Use **↻** beside Bluetooth to change orientation.

Already using TSINOVA Ride? **Install over it without uninstalling** to retain your saved bikes, trip
and range learning. The original vendor app and early recovery app are separate packages; their data
is not imported. See the [full installation guide](docs/INSTALLATION.md).

## Power and range: what the numbers mean

PO is a bike-reported indicator, **not calibrated watts or measured rider power**. Owner diagnostics
show it varies independently of assistance level, with both level 1 and S producing values from 0 to 100.
The segments round to the nearest ten: **0 = none, 50 = five, 95–100 = all ten**. Missing/stale data shows
a dash; a real zero shows 0. Above-scale readings remain visible numerically while the bar stays full.

The range model starts at 50 km for a full battery (initially about 25 km at 50% charge) and adapts with
sufficient valid riding data. It is not a factory specification, guaranteed distance or route prediction.
Hills, load, wind and battery condition affect actual range. Resetting the trip does not erase learning.

## Compatibility and limitations

Owner-tested with a **TSINOVA TS01 Smart Pedelec from approximately 2019 and Android 12**. The owner
reports the current v0.3.5 display looks good; earlier testing also exercised controls and bike power-cycle
reconnection. This is limited community testing, not certification for all TSINOVA models or Android releases.
Android 17 and other hardware combinations are not confirmed by physical tests.

- Assistance levels change assistance, not the bike controller's speed cutoff.
- Android/manufacturer power management, force-stop, Bluetooth loss or leaving range can interrupt a connection.
- No charging-state icon, full-charge alert, firmware tools, permanent headlight default or former cloud/maps/social features.
- The layout leaves margins around content. Some phones report camera cutouts incorrectly; edge-to-edge coverage and camera clearance are not guaranteed.
- No cloud backup or settings import/export; clear storage/uninstall erases app-private data.

See [compatibility](docs/COMPATIBILITY.md), [technical specifications](docs/TECH-SPECS.md),
[user guide](docs/USER-GUIDE.md), [troubleshooting](docs/TROUBLESHOOTING.md),
[privacy policy](docs/PRIVACY.md) and [changelog](CHANGELOG.md).

## Support, source and licence

Use [GitHub Issues](https://github.com/paulmadeanapp/tsinova-ride/issues) for bugs and compatibility reports. Include app version,
phone/Android version, bike model and steps to reproduce. Diagnostic exports contain identifiers:
**review/redact bike names, Bluetooth addresses and private details before posting**. No support email
is required; there is no promised response time or maintenance schedule.

Source is provided under the [MIT licence](LICENSE). Publisher: **Paul Lincoln**.
See [build instructions](docs/BUILD.md), [contribution guidance](CONTRIBUTING.md) and [project notice](NOTICE.md).
The original proprietary TSINOVA APK and private signing keys are not included.
