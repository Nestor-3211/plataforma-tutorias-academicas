@echo off
REM Inicia la plataforma desde el .jar generado por Maven.
REM 1) Genera el jar en IntelliJ: Maven -> Lifecycle -> clean y luego package
REM 2) Ajusta JAVA y JAR segun tu equipo
set JAVA=C:\Users\nesto\.jdks\corretto-18.0.2\bin\java.exe
set JAR=C:\Tutorias\Portal_Tutorias\target\plataforma-tutorias-0.0.1-SNAPSHOT.jar
set DB_USER=root
set DB_PASS=
"%JAVA%" -jar "%JAR%" --spring.profiles.active=prod
