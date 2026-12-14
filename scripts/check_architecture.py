from pathlib import Path
root=Path(__file__).resolve().parents[1]
checks={
 'single central queue consumer': 'RabbitConfig.DATA_QUEUE' not in (root/'monitoring-service/src/main/java/ro/utcn/ems/monitoring/MeasurementConsumer.java').read_text(),
 'two routed queues': all(q in (root/'load-balancer/index.js').read_text() for q in ['monitoring.ingest.1','monitoring.ingest.2']),
 'both websocket channels': all(route in (root/'websocket-service/index.js').read_text() for route in ['/ws/chat','/ws/notifications']),
 'admin chat via support REST': '/api/support/messages' in (root/'customer-support/index.js').read_text(),
 'no external AI API': 'openai' not in (root/'customer-support/package.json').read_text().lower(),
}
for label,ok in checks.items():print(('PASS' if ok else 'FAIL')+' '+label)
assert all(checks.values())
