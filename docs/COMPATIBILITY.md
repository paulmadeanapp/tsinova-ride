# Compatibility and testing evidence — 0.3.5

| Item | Evidence / limitation |
|---|---|
| Bike | Owner's TSINOVA TS01 Smart Pedelec, approximately 2019. Other controller revisions/models unconfirmed. |
| Phone | Owner's A18pro, Android 12. Not a broad device test matrix. |
| Basic connection and controls | Owner reported preceding standalone builds worked well; reconnection after bike power cycling was tested. |
| Current display | Owner reported v0.3.5 looks good. Individual checks on every layout/control are not separately certified. |
| PO behaviour | Supplied v0.3.4 diagnostics contained 297 telemetry frames in the current session; both level 1 and S produced PO readings between 0 and 100. Variable PO is confirmed; physical units are not. |
| PO segments | Host tests cover nearest-ten rounding, including 94 -> 9 and 95/97/100 -> 10. |
| Host regression checks | Protocol, control confirmation, trip, range learning and optional PO parsing checks pass. |
| Minimum Android | API 26 / Android 8.0. This declares eligibility, not tested operation on every later OS/device. |
| Other Android versions, including Android 17 | No physical compatibility confirmation. |
| Camera cutout | Some A18 landscape layouts can overlap the cutout. The accepted layout is retained; no general clearance guarantee. |
| Background continuity | Foreground service designed to keep the link active through screen sleep. OS/manufacturer termination or force-stop can still interrupt it. |

No original cloud account/history, QR-server mapping, maps/social services, firmware flashing/dump,
speed-cutoff override or permanent lamp setting is implemented. Trip is speed-derived, not a factory
odometer. Range is an estimate with a 50 km full-charge prior, not a guaranteed distance. Charging
status and full-charge chime have not been added.

This is an early independent community release with limited hardware coverage. Report test results
using the compatibility issue template. Keep raw personal logs private; no owner's bike identifiers
or raw diagnostics are published in this repository. The validation report in the release assets records
local build/source/signature checks and must not be read as multi-device hardware certification.
