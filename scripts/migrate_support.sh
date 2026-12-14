#!/usr/bin/env bash
set -euo pipefail
# Idempotent setup for pre-existing A2 MySQL volumes (initdb.d doesn't rerun).
docker compose exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' < database/init/04_support.sql
