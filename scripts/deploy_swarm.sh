#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
[ -f .env ] || { echo 'Copy .env.example to .env';exit 1; }
set -a
# shellcheck disable=SC1091
source ./.env
set +a
: "${MYSQL_ROOT_PASSWORD:?MYSQL_ROOT_PASSWORD missing}"
: "${JWT_SECRET:?JWT_SECRET missing}"
: "${INTERNAL_TOKEN:?INTERNAL_TOKEN missing}"
: "${ADMIN_PASSWORD:?ADMIN_PASSWORD missing}"
: "${WS_TICKET_SECRET:?WS_TICKET_SECRET missing}"
export ADMIN_USERNAME="${ADMIN_USERNAME:-admin}"
export ADMIN_EMAIL="${ADMIN_EMAIL:-admin@example.local}"
# Local, one-node Swarm only. No cloud deployment.
docker info --format '{{.Swarm.LocalNodeState}}' | grep -q '^active$' || docker swarm init
./scripts/build_swarm.sh
docker stack deploy --compose-file stack.yaml ems3
printf '
Services: docker stack services ems3
UI: http://localhost:8080
'
