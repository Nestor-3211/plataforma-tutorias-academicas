#!/bin/bash
# Backup de la base de datos de tutorias (version Linux, para cron).
DBNAME="tutorias_db"
DBUSER="root"
DESTINO="/var/backups/tutorias"
DIAS_RETENCION=7

mkdir -p "$DESTINO"
FECHA=$(date +%Y%m%d_%H%M)
ARCHIVO="$DESTINO/tutorias_$FECHA.sql"

if mysqldump -u"$DBUSER" --single-transaction --routines --databases "$DBNAME" > "$ARCHIVO"; then
    echo "[$(date)] OK: $ARCHIVO" >> "$DESTINO/backup.log"
else
    echo "[$(date)] ERROR: fallo el backup" >> "$DESTINO/backup.log"
    exit 1
fi

# Retencion: borra backups con mas de N dias
find "$DESTINO" -name 'tutorias_*.sql' -mtime +"$DIAS_RETENCION" -delete
