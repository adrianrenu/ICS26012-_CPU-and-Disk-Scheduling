@echo off
rem Builds out\ and the executable JAR.  Requires the JDK (javac + jar).
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt || exit /b 1
del sources.txt
jar cfe ICS26012_Scheduler.jar app.Main -C out .
echo Built ICS26012_Scheduler.jar - run with: java -jar ICS26012_Scheduler.jar
