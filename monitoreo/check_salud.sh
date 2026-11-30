#!/bin/bash
URL="http://localhost:8080/actuator/health"
LOG="/var/log/tutorias_salud.log"
CODIGO=$(curl -s -o /dev/null -w "%{http_code}" "$URL")
if [ "$CODIGO" = "200" ]; then
    echo "[$(date)] OK salud=UP codigo=$CODIGO" >> "$LOG"
else
    echo "[$(date)] ALERTA la aplicacion no responde bien codigo=$CODIGO" >> "$LOG"
fi
