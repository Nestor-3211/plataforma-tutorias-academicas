@echo off
REM ============================================================
REM Configuracion comun de los scripts de mantenimiento.
REM EDITA estos valores segun tu equipo antes de ejecutar.
REM ============================================================
set MYSQLDUMP=C:\xampp\mysql\bin\mysqldump.exe
set MYSQL=C:\xampp\mysql\bin\mysql.exe
set DBNAME=plataforma_tutorias
set DBUSER=root
REM Si tu usuario tiene contrasena, escribe: set DBPASS=-pTUCLAVE   (sin espacio)
set DBPASS=
set DESTINO=C:\Tutorias\backups
set DIAS_RETENCION=7
