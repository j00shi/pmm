@echo off
rem Launcher for Package Manager Manager (PMM) on Windows.
rem Runs the built jar with the system Java (requires a JDK 17+ on PATH).
setlocal
set "JAR=%~dp0target\pmm.jar"

if not exist "%JAR%" (
  echo pmm: "%JAR%" not found - build it first with: mvn clean package 1>&2
  exit /b 1
)

java -jar "%JAR%" %*
