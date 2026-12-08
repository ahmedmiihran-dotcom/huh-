#!/usr/bin/env sh
set -eu
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle was not found. Install Gradle 8.14+ or open this folder in IntelliJ IDEA with Gradle support."
  exit 1
fi
gradle build
