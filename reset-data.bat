@echo off
rem Rewrites data\ with fresh sample data (tools\SampleDataBuilder).
cd /d "%~dp0"
call "%~dp0build.bat" || exit /b 1
javac --release 17 -encoding UTF-8 -cp bin -d bin tools\SampleDataBuilder.java || exit /b 1
java -cp bin SampleDataBuilder
