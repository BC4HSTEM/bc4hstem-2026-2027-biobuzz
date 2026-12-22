#!/bin/sh
# SourceTree custom action "Ask Garrett (coach)" (Mac). Script to run: this file. Parameters: $REPO
# Asks what you're stuck on, then Garrett gives one hint (Claude Code, read-only). docs/sourcetree.md
cd "${1:-.}" || exit 1
. "$(dirname "$0")/env.sh"
if [ -n "${QUEST_ASK+set}" ]; then
  ask=$QUEST_ASK
else
  # Cancel closes the box and does nothing; an empty box means "coach me on my next step".
  ask=$(osascript -e 'text returned of (display dialog "What are you stuck on? Leave it empty to be coached on your next step." default answer "" with title "Ask Garrett" buttons {"Cancel", "Ask"} default button "Ask")' 2>/dev/null) || exit 0
fi
if [ -n "$ask" ]; then
  exec ./gradlew coach --console=plain -q "-Pask=$ask"
fi
exec ./gradlew coach --console=plain -q
