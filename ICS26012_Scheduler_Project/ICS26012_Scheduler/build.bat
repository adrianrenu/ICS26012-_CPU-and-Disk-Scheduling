@echo off
rem Builds out\ and the executable JAR.  Requires the JDK (javac + jar).
rem --release 8 makes the JAR run on Java 8 and every newer version.
setlocal EnableDelayedExpansion
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
rem Quote every path and use forward slashes, so folders with spaces still work.
for /r src %%f in (*.java) do (
  set "p=%%f"
  echo "!p:\=/!">> sources.txt
)
javac --release 8 -Xlint:-options -d out @sources.txt || exit /b 1
del sources.txt
jar cfe ICS26012_Scheduler.jar app.Main -C out .
echo Built ICS26012_Scheduler.jar - run with: java -jar ICS26012_Scheduler.jar
