#!/usr/bin/env sh
set -eu

# Runs the characterization tests through Maven (JUnit + Surefire).
./mvnw -B test
