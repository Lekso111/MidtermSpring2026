#!/usr/bin/env sh
set -eu

# Delegates to the Maven build (standard layout under src/main/java).
./mvnw -B compile
