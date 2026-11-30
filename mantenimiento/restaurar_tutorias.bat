@echo off
REM Restaura la base de datos desde un archivo de backup.
REM Uso:  restaurar_tutorias.bat C:\Tutorias\backups\tutorias_20261129_0200.sql
call "%~dp0config_tutorias.bat"
if "%~1"=="" (
    echo Uso: restaurar_tutorias.bat ruta\al\backup.sql
    exit /b 1
)
if not exist "%~1" (
    echo No existe el archivo: %~1
    exit /b 1
)
echo ATENCION: se reemplazaran los datos de %DBNAME% con el backup %~1
pause
"%MYSQL%" -u%DBUSER% %DBPASS% < "%~1"
if errorlevel 1 (
    echo ERROR al restaurar.
    exit /b 1
)
echo Restauracion terminada.
exit /b 0
