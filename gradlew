#!/usr/bin/env sh
# Minimal wrapper; recommend replacing with full Gradle wrapper after first successful run.
if [ -z "$GRADLE_HOME" ]; then
  SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
  exec ./gradlew_full "$@"
else
  exec "$GRADLE_HOME/bin/gradle" "$@"
fi
