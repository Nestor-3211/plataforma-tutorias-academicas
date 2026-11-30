@echo off
set JAVA=C:\Users\nesto\.jdks\corretto-18.0.2\bin\java.exe
set JAR=C:\Tutorias\Portal_Tutorias\target\plataforma-tutorias.jar
cd /d C:\Tutorias\Portal_Tutorias
"%JAVA%" -jar "%JAR%"