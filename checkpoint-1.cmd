@echo off
setlocal
cd /d "%~dp0"
if exist "C:\Program Files\Java\jdk-21\bin\javac.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
echo mvn test -Dtest=LoanTest
call mvn -B -ntp test -Dtest=LoanTest
pause
