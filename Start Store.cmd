@echo off
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0Store.ps1" -Action Start
if errorlevel 1 (
    pause
    exit /b 1
)
start "" "http://localhost:8081/home-appliances-store/"
