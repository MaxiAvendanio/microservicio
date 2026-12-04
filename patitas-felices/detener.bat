@echo off
rem Doble clic para frenar todo lo que levanto levantar.bat
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0detener.ps1" %*
pause
