@echo off
rem Builds SDAMS, then runs tools\RuleChecks on a copy of the sample data (data\ is not changed).
cd /d "%~dp0"
call "%~dp0build.bat" || exit /b 1
javac --release 17 -encoding UTF-8 -cp bin -d bin tools\RuleChecks.java tools\WorkflowChecks.java tools\ClassRuleChecks.java tools\OnlinePaymentChecks.java || exit /b 1
java -cp bin RuleChecks
