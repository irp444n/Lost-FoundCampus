@echo off
powershell.exe -NoProfile -File "%~dp0konsol.ps1" -Swing
if errorlevel 1 pause
