@echo off
setlocal
cd /d "%~dp0"
if exist "C:\Program Files\Java\jdk-21\bin\javac.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
call mvn -B -ntp package -DskipTests
if errorlevel 1 (
    pause
    exit /b 1
)
if not exist .demo mkdir .demo
copy /Y target\library-service-1.0.0.jar .demo\library-service.jar >nul
if errorlevel 1 (
    pause
    exit /b 1
)
"%JAVA_HOME%\bin\java.exe" -jar .demo\library-service.jar
if errorlevel 1 pause
