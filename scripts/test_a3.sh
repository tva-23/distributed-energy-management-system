#!/usr/bin/env bash
set -euo pipefail
node --test load-balancer/routing.test.js websocket-service/ticket.test.js customer-support/rules.test.js
python3 scripts/check_architecture.py
