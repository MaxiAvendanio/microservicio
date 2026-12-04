@echo off
rem Doble clic para levantar todo. Parametros opcionales: -SinCompilar -EnSegundoPlano -SinAuth
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0levantar.ps1" %*
pause
