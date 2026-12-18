$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$checks = @(
  @{ Name = 'App module Gradle file'; Path = 'app/build.gradle.kts' },
  @{ Name = 'Launcher manifest'; Path = 'app/src/main/AndroidManifest.xml' },
  @{ Name = 'Main Kotlin source'; Path = 'app/src/main/java/com/superearth/command/MainActivity.kt' },
  @{ Name = 'Gradle bootstrap'; Path = 'gradlew.bat' },
  @{ Name = 'Build helper'; Path = 'BUILD-APK.bat' },
  @{ Name = 'Gradle distribution config'; Path = 'gradle/wrapper/gradle-wrapper.properties' }
)
foreach ($check in $checks) {
  $path = Join-Path $root $check.Path
  if (!(Test-Path $path)) { throw "MISSING: $($check.Name) ($($check.Path))" }
  Write-Host "PASS: $($check.Name)" -ForegroundColor Green
}
[xml](Get-Content (Join-Path $root 'app/src/main/AndroidManifest.xml') -Raw) | Out-Null
[xml](Get-Content (Join-Path $root 'app/src/main/res/values/styles.xml') -Raw) | Out-Null
[xml](Get-Content (Join-Path $root 'app/src/main/res/drawable/ic_launcher.xml') -Raw) | Out-Null
Write-Host 'PASS: XML resources parse' -ForegroundColor Green
$source = Get-Content (Join-Path $root 'app/src/main/java/com/superearth/command/MainActivity.kt') -Raw
foreach ($feature in @('ClockBlock(clock, use24Hour)', 'ACTION_BATTERY_CHANGED', 'APPLICATION DIRECTORY', 'SHIP CHRONOMETER', 'ACTION_WIFI_SETTINGS', 'CLEAR FAVOURITES')) {
  if (!$source.Contains($feature)) { throw "MISSING FEATURE MARKER: $feature" }
  Write-Host "PASS: Feature marker: $feature" -ForegroundColor Green
}
$manifest = Get-Content (Join-Path $root 'app/src/main/AndroidManifest.xml') -Raw
if (!$manifest.Contains('android.intent.category.HOME') -or !$manifest.Contains('android.intent.category.DEFAULT')) {
  throw 'Launcher HOME / DEFAULT intent filters are missing.'
}
Write-Host 'PASS: Android HOME launcher intent filters' -ForegroundColor Green
Write-Host ''
Write-Host 'Static source checks passed. This script does not compile the APK or test it on a device.' -ForegroundColor Yellow
