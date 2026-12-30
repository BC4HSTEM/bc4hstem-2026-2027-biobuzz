@echo off
rem SourceTree custom action "Ask Garrett (coach)" (Windows). Script to run: this file. Parameters: $REPO
rem Asks what you're stuck on, then Garrett gives one hint (Claude Code, read-only). docs\sourcetree.md
setlocal
cd /d "%~1" || exit /b 1
call "%~dp0env.cmd"
set "ASK="
if defined QUEST_ASK set "ASK=%QUEST_ASK%"
if defined QUEST_ASK goto run
rem A small question box. Only letters, digits and simple punctuation pass, so the question is safe to hand to Gradle.
for /f "usebackq delims=" %%a in (`powershell -NoProfile -Command "Add-Type -AssemblyName Microsoft.VisualBasic; $a = [Microsoft.VisualBasic.Interaction]::InputBox('What are you stuck on? Leave it empty to be coached on your next step.', 'Ask Garrett'); $a -replace '[^A-Za-z0-9 ?.,]', ' '"`) do set "ASK=%%a"
:run
if not defined ASK goto plain
call gradlew.bat coach --console=plain -q "-Pask=%ASK%"
exit /b %errorlevel%
:plain
call gradlew.bat coach --console=plain -q
