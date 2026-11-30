#!/bin/bash
# Version Linux. Requiere Java 18+ y MySQL en ejecucion.
export DB_USER=tutorias
export DB_PASS='cambiar_clave'
java -jar /opt/tutorias/plataforma-tutorias.jar --spring.profiles.active=prod
