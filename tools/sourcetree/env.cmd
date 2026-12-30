@echo off
rem Shared by the SourceTree custom actions (Windows). SourceTree may start actions without the terminal's PATH,
rem so find Java (Android Studio's own, what Gradle sync uses) and Claude Code.
if not defined JAVA_HOME if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not defined JAVA_HOME if exist "%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%LOCALAPPDATA%\Programs\Android Studio\jbr"
set "PATH=%USERPROFILE%\.local\bin;%APPDATA%\npm;%PATH%"
