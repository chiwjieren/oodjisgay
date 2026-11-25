@echo off
rem Builds SDAMS into bin\. Any warning stops the build.
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin

rem JDK 21+ has a "this-escape" warning that fires on every Swing screen; turn it off only if it exists
set LINT=-Xlint:all,-serial
javac --help-lint | findstr /c:"this-escape" >nul && set LINT=%LINT%,-this-escape

rem List every .java file under src (relative paths, so spaces in the folder name are fine)
setlocal enabledelayedexpansion
(for /r src %%f in (*.java) do (
  set "file=%%f"
  set "file=!file:%CD%\=!"
  echo !file:\=/!
)) > bin\sources.txt
javac --release 17 -encoding UTF-8 %LINT% -Werror -d bin @bin\sources.txt
if errorlevel 1 (
  echo BUILD FAILED
  exit /b 1
)
echo BUILD OK
