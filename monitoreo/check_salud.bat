@echo off
REM Consulta el endpoint de salud y registra el resultado.
REM Se puede programar cada 5 minutos con programar_monitoreo_windows.bat
set URL=http://localhost:8080/actuator/health
set LOGDIR=C:\Tutorias\monitoreo
if not exist "%LOGDIR%" mkdir "%LOGDIR%"

for /f %%c in ('curl -s -o nul -w "%%{http_code}" %URL%') do set CODIGO=%%c
if "%CODIGO%"=="200" (
    echo [%date% %time%] OK  salud=UP codigo=%CODIGO% >> "%LOGDIR%\salud.log"
) else (
    echo [%date% %time%] ALERTA  la aplicacion no responde bien codigo=%CODIGO% >> "%LOGDIR%\salud.log"
)
