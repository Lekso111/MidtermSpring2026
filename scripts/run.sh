#!/usr/bin/env sh
set -eu

# Runs the game through Maven, forwarding any CLI arguments.
./mvnw -B -q compile exec:java -Dexec.args="$*"
