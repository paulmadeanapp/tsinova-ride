# Contributing

Use Issues for reproducible bugs, compatibility reports and feature proposals. Include the app
version, bike model/year or controller revision, phone model, Android version, expected behaviour
and actual behaviour. Redact Bluetooth identifiers and telemetry before posting diagnostic files.

For source changes, keep Bluetooth/control behaviour separate from presentation changes and explain
any altered commands or service lifecycle. Run `sh tests/run.sh` with JAVA_HOME set, build the APK
and report which physical-phone/bike checks were actually completed. Submit a pull request with a
clear description and test results. Do not commit keys, credentials, personal diagnostics, original
vendor binaries or source/assets you cannot redistribute. Project contributions are intended to
use the project's MIT licence; preserve relevant third-party notices if adding dependencies.

There is no promised support response time or maintenance schedule.
