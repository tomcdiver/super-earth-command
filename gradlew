#!/usr/bin/env sh
set -eu
VERSION=8.10.2
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/super-earth-gradle"
GRADLE="$BASE/gradle-$VERSION/bin/gradle"
if [ ! -x "$GRADLE" ]; then
  mkdir -p "$BASE"
  ZIP="${TMPDIR:-/tmp}/gradle-$VERSION-bin.zip"
  curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
  unzip -oq "$ZIP" -d "$BASE"
  rm -f "$ZIP"
fi
exec "$GRADLE" "$@"
