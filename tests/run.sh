#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${JAVA_HOME:?Set JAVA_HOME to JDK 17 or newer}"
mkdir -p build/tests
"$JAVA_HOME/bin/javac" --release 8 -d build/tests src/org/tsinova/offline/Protocol.java src/org/tsinova/offline/BikeData.java src/org/tsinova/offline/PowerIndicator.java src/org/tsinova/offline/TripMeter.java src/org/tsinova/offline/PendingCommand.java src/org/tsinova/offline/PersistentLog.java src/org/tsinova/offline/RangeLearner.java tests/ProtocolTest.java tests/ControllerTest.java tests/RangeLearnerTest.java tests/PowerIndicatorTest.java
"$JAVA_HOME/bin/java" -cp build/tests org.tsinova.offline.ProtocolTest
"$JAVA_HOME/bin/java" -cp build/tests org.tsinova.offline.ControllerTest
"$JAVA_HOME/bin/java" -cp build/tests org.tsinova.offline.RangeLearnerTest
"$JAVA_HOME/bin/java" -cp build/tests org.tsinova.offline.PowerIndicatorTest
