@echo off
setlocal
set "GRADLE_VERSION=8.10.2"
set "GRADLE_HOME=%USERPROFILE%\.gradle\super-earth-gradle\gradle-%GRADLE_VERSION%"
set "GRADLE_EXE=%GRADLE_HOME%\bin\gradle.bat"
if not exist "%GRADLE_EXE%" (
  echo [SUPER EARTH] Downloading Gradle %GRADLE_VERSION% for the first build...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $v='%GRADLE_VERSION%'; $base=Join-Path $env:USERPROFILE '.gradle\super-earth-gradle'; New-Item -ItemType Directory -Force -Path $base | Out-Null; $zip=Join-Path $env:TEMP ('gradle-'+$v+'-bin.zip'); $url='https://services.gradle.org/distributions/gradle-'+$v+'-bin.zip'; $ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri $url -OutFile $zip; Expand-Archive -LiteralPath $zip -DestinationPath $base -Force; Remove-Item $zip -Force"
  if errorlevel 1 (
    echo [ERROR] Gradle download failed. Check your internet connection and try again.
    exit /b 1
  )
)
if not exist "%GRADLE_EXE%" (
  echo [ERROR] Gradle was not found after setup.
  exit /b 1
)
call "%GRADLE_EXE%" %*
exit /b %ERRORLEVEL%
