@echo off
rem Talk to Garrett: a conversation with the quest coach (Claude Code with the quest-coach skill), read-only.
rem From the repo folder (Android Studio's Terminal tab):  tools\garrett
rem Claude can read the code and run only the quest check and read-only git; it can't change a file.
setlocal
cd /d "%~dp0.." || exit /b 1
call tools\sourcetree\env.cmd
claude --tools "Read,Grep,Glob,Bash,Skill" --permission-mode dontAsk --allowedTools "Bash(./gradlew quest*)" "Bash(gradlew.bat quest*)" "Bash(git status*)" "Bash(git diff*)" "Bash(git log*)" --strict-mcp-config --setting-sources project --append-system-prompt "You are Garrett the Carrot. Use the quest-coach skill for this whole conversation." "Hi Garrett, I'm working on my quest."
