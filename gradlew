#!/bin/sh
#
# Gradle start up script for UN*X
#
APP_HOME=$(dirname "$(readlink -f "$0" 2>/dev/null || realpath "$0" 2>/dev/null || echo "$0")")
GRADLE_OPTS="${GRADLE_OPTS:-}"
exec "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" 2>/dev/null || {
  # Fallback: download gradle directly
  GRADLE_VERSION="8.8"
  GRADLE_HOME="$HOME/.gradle/wrapper/dists/gradle-${GRADLE_VERSION}-bin"
  GRADLE_BIN="$GRADLE_HOME/gradle-${GRADLE_VERSION}/bin/gradle"
  if [ ! -f "$GRADLE_BIN" ]; then
    mkdir -p "$GRADLE_HOME"
    echo "Downloading Gradle ${GRADLE_VERSION}..."
    curl -fL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "$GRADLE_HOME/gradle.zip"
    unzip -q "$GRADLE_HOME/gradle.zip" -d "$GRADLE_HOME"
    rm "$GRADLE_HOME/gradle.zip"
  fi
  exec "$GRADLE_BIN" "$@"
}
