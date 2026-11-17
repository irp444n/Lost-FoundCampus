@echo off
setlocal
cd /d "%~dp0"
if not exist "target\campus-0.0.1-SNAPSHOT.jar" (
    echo JAR belum dibangun. Jalankan Maven package terlebih dahulu.
    exit /b 1
)
java -jar "target\campus-0.0.1-SNAPSHOT.jar"
exit /b %ERRORLEVEL%
