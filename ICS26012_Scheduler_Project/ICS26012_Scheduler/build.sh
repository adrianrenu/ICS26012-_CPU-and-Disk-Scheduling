#!/bin/sh
# Builds out/ and the executable JAR.  Requires the JDK (javac + jar).
set -e
rm -rf out && mkdir out
javac --release 8 -d out $(find src -name "*.java")
jar cfe ICS26012_Scheduler.jar app.Main -C out .
echo "Built ICS26012_Scheduler.jar  ->  run with: java -jar ICS26012_Scheduler.jar"
