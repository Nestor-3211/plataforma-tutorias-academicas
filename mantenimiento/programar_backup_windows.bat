@echo off
REM Crea la tarea programada de Windows (equivalente a un cron job):
REM backup diario a las 02:00. Ejecutar como administrador una sola vez.
schtasks /Create /TN "Tutorias_Backup_Diario" /SC DAILY /ST 02:00 /TR "\"%~dp0backup_tutorias.bat\"" /F
echo.
echo Para verla:     schtasks /Query /TN "Tutorias_Backup_Diario"
echo Para ejecutarla ahora: schtasks /Run /TN "Tutorias_Backup_Diario"
echo Para borrarla:  schtasks /Delete /TN "Tutorias_Backup_Diario" /F
