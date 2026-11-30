@echo off
REM Backup completo de la base de datos de la plataforma de tutorias.
call "%~dp0config_tutorias.bat"
if not exist "%DESTINO%" mkdir "%DESTINO%"

for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd_HHmm"') do set FECHA=%%i
set ARCHIVO=%DESTINO%\tutorias_%FECHA%.sql
set LOG=%DESTINO%\backup.log

"%MYSQLDUMP%" -u%DBUSER% %DBPASS% --single-transaction --routines --databases %DBNAME% > "%ARCHIVO%"
if errorlevel 1 (
    echo [%date% %time%] ERROR: fallo el backup de %DBNAME% >> "%LOG%"
    exit /b 1
)
echo [%date% %time%] OK: backup creado %ARCHIVO% >> "%LOG%"

REM Elimina los backups mas antiguos que DIAS_RETENCION dias
call "%~dp0limpiar_backups.bat"
exit /b 0
