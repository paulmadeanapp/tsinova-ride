# Changelog

## 0.3.5 — 28 November 2026

- Battery-style ten-segment power bar below KM/H in both orientations.
- Whole-segment nearest-ten rounding: PO 95–100 fills all ten; raw value retained.
- Missing/invalid/stale PO is shown as unavailable, distinct from a genuine zero.
- Existing PO telemetry handling, bike controls, connection, trip, learning and TS01 icon retained.

## 0.3.4

- Optional raw PO readout and robust missing/malformed-field handling.
- Original TS01-profile icon replacing the generic diamond-frame bicycle.
- Owner diagnostics later confirmed variable PO independently of assistance level; units remain uncalibrated.

## 0.3.2

- Dashboard/window/system-bar background colours matched for a more uniform border appearance.

## 0.3.1

- Portrait and landscape in one app, with a remembered manual orientation button.

## 0.3.0

- Complete standalone generic controller with saved bike connections, headlight/assistance controls,
  trip meter, foreground connection service/reconnection and per-bike range learning seeded at 50 km per full charge.

Version numbers in this changelog describe the development history; not every earlier build is published
in this repository. The current Android version code is 36. This GitHub package does not change the APK.
