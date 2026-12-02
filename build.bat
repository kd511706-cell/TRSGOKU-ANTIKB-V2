@echo off
title KnockbackTuner Build
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle was not found.
  echo Install Gradle or open this folder in IntelliJ IDEA and use its Gradle tool window.
  echo Java JDK 21 is also required.
  pause
  exit /b 1
)
gradle build
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Copy the error text and send it for help.
) else (
  echo.
  echo BUILD SUCCESSFUL.
  echo Your JAR is in build\libs\
)
pause
