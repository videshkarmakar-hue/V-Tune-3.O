@echo off
title V-TUNE 3.O - GITHUB AUTO PUSH

cd /d "%~dp0"

echo ==========================================
echo       V-TUNE 3.O AUTO PUSH SYSTEM
echo ==========================================

powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0auto-push.ps1"

pause