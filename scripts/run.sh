#!/usr/bin/env sh
set -eu

./mvnw -B -q compile exec:java -Dexec.args="$*"
