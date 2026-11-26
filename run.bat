@echo off
rem Builds and starts SDAMS. Run from any folder.
cd /d "%~dp0"
call "%~dp0build.bat" || exit /b 1
java -cp bin sdams.Main
