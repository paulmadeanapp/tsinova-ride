# Using TSINOVA Ride

| Display/control | Meaning |
|---|---|
| Battery | Percentage reported by the bike, with a ten-segment battery gauge. |
| Speed / KM/H | Bike-reported speed, not phone GPS speed. A dash means fresh telemetry is unavailable. |
| POWER (PO) | Live raw PO number and ten-segment bar. Unknown units; not calibrated watts or measured rider power. |
| Trip / Reset | Distance estimated by integrating reported speed. Reset applies to the selected bike. |
| Estimated range | Remaining kilometres from battery percentage and a per-bike learned model. Tap for details/reset. |
| Headlight | Requests on/off and waits for bike telemetry to confirm state. |
| N / 1 / 2 / S | No / Easy / Fast / Maximum motor assistance. Does not change the speed cutoff. |
| Bluetooth | Find and manage saved bikes, disconnect, open phone Bluetooth settings and export diagnostics. |
| ↻ | Switch portrait/landscape; selection is remembered. |

## Ten-segment power bar

The bar sits below KM/H in both orientations and lights complete segments, rounding to nearest ten
with half steps up. The raw numeric value remains unrounded.

| Raw PO | Lit segments |
|---:|---:|
| 0 | 0 |
| 1–4 | 0, with the number still visible |
| 5 | 1 |
| 50 | 5 |
| 90 or 94 | 9 |
| 95, 97 or 100 | 10 |
| Above 100 | 10, with the actual raw value retained |
| Missing/invalid/stale | 0, with a dash instead of a number |

Owner telemetry confirms PO can vary while assistance is unchanged; even level 1 reached 100.
That does not establish a watts conversion or whether the controller reports demand, electrical input
or mechanical output. Do not interpret the gauge as a calibrated percentage of rated motor power.

## Commands and connection

Controls enable after fresh supported telemetry. An amber outline or WAIT means a request is awaiting
confirmation; unconfirmed commands time out after six seconds. Greyed controls can mean no connection,
stale telemetry or a command still pending. A tap alone does not prove the bike accepted a command.

The app remembers the selected saved bike and attempts it on later openings. The foreground service
owns the link and attempts reconnection after link loss while running. Screen sleep is different from
Disconnect; force-stop/process termination is different from ordinary navigation. No lamp/assistance
command is automatically replayed after reconnecting. No automatic connection at phone boot is implemented.

## Range learning

Each saved bike starts with a **50 km full-charge assumption**. Initially, 50% battery means about
25 km remaining. A dash is shown without fresh battery data. Tap the range card for model details.

A qualifying window needs at least a 10-percentage-point battery drop, 1 km travelled and 5 minutes of
continuous valid data. Gaps, abrupt battery changes, charging/rebounds and no-assistance intervals are
excluded. Completed learning persists per bike; partial windows are discarded on interruption.
Assistance-specific estimates are used once enough qualifying data is available. The displayed stage
reflects data maturity, not a statistical accuracy guarantee.

Reset trip preserves learning. Reset learning returns the selected bike to the initial prior. The app
cannot anticipate hills, wind, load or route changes and does not implement GPS route prediction.

## Data and diagnostics

Bluetooth → Export connection diagnostics saves a report using Android's file picker. It contains raw
telemetry (including po, sp and ge), timestamps and bike/device identifiers. Review/redact before posting.
Deleting a connection does not erase every occurrence from old logs or stored model values; clear
Android app storage/uninstall for full app-private deletion. Exported files must be deleted separately.
