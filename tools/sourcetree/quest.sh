#!/bin/sh
# SourceTree custom action "Quest Check (Garrett)" (Mac). Script to run: this file. Parameters: $REPO
# Builds the robot code and the simulator, then Garrett says where you are on your quest. docs/sourcetree.md
cd "${1:-.}" || exit 1
. "$(dirname "$0")/env.sh"
exec ./gradlew quest --console=plain -q
