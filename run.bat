@echo off
rem Builds and starts SDAMS. Run from any folder.
cd /d "%~dp0"
call build.bat || exit /b 1
java -cp bin sdams.Main
