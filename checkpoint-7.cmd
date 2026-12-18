@echo off
setlocal
cd /d "%~dp0"
if exist "C:\Program Files\Java\jdk-21\bin\javac.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
echo mvn clean verify
call mvn -B -ntp clean verify > checkpoint-7.log 2>&1
if errorlevel 1 (
    type checkpoint-7.log
    pause
    exit /b 1
)
findstr /C:"Tests run:" /C:"BUILD SUCCESS" checkpoint-7.log
echo GET http://localhost:8090/books/978-6123456789
chcp 65001 >nul
powershell.exe -NoProfile -Command "[Console]::OutputEncoding = [Text.Encoding]::UTF8; $r=Invoke-WebRequest -UseBasicParsing http://localhost:8090/books/978-6123456789; $r.StatusCode; [Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray()) | ConvertFrom-Json | Format-List"
pause
