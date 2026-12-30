@echo off
rem SourceTree custom action "Quest Check (Garrett)" (Windows). Script to run: this file. Parameters: $REPO
rem Builds the robot code and the simulator, then Garrett says where you are on your quest. docs\sourcetree.md
setlocal
cd /d "%~1" || exit /b 1
call "%~dp0env.cmd"
call gradlew.bat quest --console=plain -q
