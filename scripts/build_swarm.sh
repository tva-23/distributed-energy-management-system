#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
for service in auth-service user-service device-service frontend monitoring-service load-balancer websocket-service customer-support; do
 docker build -t "ems-a3-${service}:local" "./${service}"
done
