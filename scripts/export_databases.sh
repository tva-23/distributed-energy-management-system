#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p database/dumps
# mysql root credentials read inside containers, never echoed to shell output
printf 'Exporting Assignment 1 plus A3 Customer Support schemas...\n'
docker compose exec -T mysql sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --databases credential_db user_db device_db support_db' > database/dumps/assignment1.sql
printf 'Exporting Monitoring schema...\n'
docker compose exec -T monitoring-db sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --databases monitoring_db' > database/dumps/monitoring.sql
printf 'Done: database/dumps/assignment1.sql and database/dumps/monitoring.sql\n'
