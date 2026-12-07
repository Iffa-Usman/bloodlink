#!/usr/bin/env bash
# Restore a backup:  ./deployment/restore.sh backups/bloodlink_2026-12-05_0200.sql
set -euo pipefail
[ $# -eq 1 ] || { echo "Usage: $0 <backup.sql>"; exit 1; }
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:-root}"
DB_NAME="${DB_NAME:-bloodlink}"
MYSQL_PWD="${DB_PASSWORD:-root}" mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" "$DB_NAME" < "$1"
echo "Restored $1 into $DB_NAME"
