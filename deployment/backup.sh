#!/usr/bin/env bash
# Dump the BloodLink database to backups/. Run from the project folder.
set -euo pipefail
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:-root}"
DB_NAME="${DB_NAME:-bloodlink}"
mkdir -p backups
FILE="backups/${DB_NAME}_$(date +%F_%H%M).sql"
MYSQL_PWD="${DB_PASSWORD:-root}" mysqldump -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" --single-transaction "$DB_NAME" > "$FILE"
echo "Backup written to $FILE"
# Keep only the 14 newest backups.
ls -1t backups/*.sql | tail -n +15 | xargs -I{} rm -- {}
