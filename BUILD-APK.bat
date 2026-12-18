@echo off
cd /d "%~dp0"
echo ============================================
echo   SUPER EARTH COMMAND - APK BUILD
echo ============================================
call gradlew.bat assembleDebug
if errorlevel 1 (
  echo.
  echo [FAILED] Build did not complete. Copy the first error above for troubleshooting.
  pause
  exit /b 1
)
echo.
echo [SUCCESS] Debug APK created:
echo %~dp0app\build\outputs\apk\debug\app-debug.apk
if exist "%~dp0app\build\outputs\apk\debug\app-debug.apk" start "" explorer.exe /select,"%~dp0app\build\outputs\apk\debug\app-debug.apk"
pause
