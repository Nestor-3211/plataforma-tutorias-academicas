@echo off
REM Borra los backups .sql con mas de DIAS_RETENCION dias.
call "%~dp0config_tutorias.bat"
forfiles /p "%DESTINO%" /m tutorias_*.sql /d -%DIAS_RETENCION% /c "cmd /c del @path" 2>nul
echo [%date% %time%] Limpieza de backups mayores a %DIAS_RETENCION% dias >> "%DESTINO%\backup.log"
exit /b 0
