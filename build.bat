@echo off
rem Builds SDAMS into bin\. Any warning stops the build.
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin

rem JDK 21+ has a "this-escape" warning that fires on every Swing screen; turn it off only if it exists
set LINT=-Xlint:all,-serial
javac --help-lint | findstr /c:"this-escape" >nul && set LINT=%LINT%,-this-escape

javac --release 17 -encoding UTF-8 %LINT% -Werror -d bin ^
  src\sdams\*.java ^
  src\sdams\exception\*.java ^
  src\sdams\model\*.java ^
  src\sdams\model\enums\*.java ^
  src\sdams\model\interfaces\*.java ^
  src\sdams\service\*.java ^
  src\sdams\util\*.java ^
  src\sdams\view\common\*.java
if errorlevel 1 (
  echo BUILD FAILED
  exit /b 1
)
echo BUILD OK
