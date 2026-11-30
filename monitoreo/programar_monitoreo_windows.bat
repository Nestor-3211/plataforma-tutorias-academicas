@echo off
REM Programa la verificacion de salud cada 5 minutos. Ejecutar como administrador.
schtasks /Create /TN "Tutorias_Salud_5min" /SC MINUTE /MO 5 /TR "\"%~dp0check_salud.bat\"" /F
echo Para borrarla: schtasks /Delete /TN "Tutorias_Salud_5min" /F
