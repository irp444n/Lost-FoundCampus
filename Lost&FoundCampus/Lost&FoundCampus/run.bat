@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
    echo Set JAVA_HOME ke folder JDK 17 atau lebih baru terlebih dahulu.
    echo Contoh: set "JAVA_HOME=C:\Program Files\Java\jdk-17"
    exit /b 1
)
echo Menjalankan CampusFound lokal: http://localhost:8080
echo Data lokal disimpan pada folder data. Tekan Ctrl+C untuk berhenti.
call "%~dp0apache-maven-3.9.6\bin\mvn.cmd" spring-boot:run
exit /b %ERRORLEVEL%
