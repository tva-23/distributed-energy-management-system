# Assignment 3 — short explanation for the evaluator

**Load balancing:** The simulator publishes JSON with `device_id` on RabbitMQ `device.measurements`. The Node `load-balancer` is the ONLY consumer of that central queue. It computes `SHA256(device_id).readUInt32BE(0) % 2` and sends the unchanged JSON to exactly one `monitoring.ingest.N` durable queue, awaiting publish confirmation before ACK of source. The two monitoring instances share MySQL tables but consume different ingest queues. This is consistent hashing-like stable modulo hashing, **not** rendezvous or ring consistent hashing. Scaling beyond two would change allocations.

**Synchronization:** Device service publishes DEVICE UPSERT/DELETE with `assignedUserId` and `maxConsumption` to `synchronization.events` fanout. Two independent queues `synchronization.monitoring.queue` and `synchronization.monitoring.queue.2` ensure **both** Monitoring replicas receive updates. The original Device Service USER sync remains untouched. `Queue` = messages shared among consumers; `fanout exchange` = duplicates messages to each bound queue.

**Hourly consumption:** One measurement = energy for 10 minutes, in kWh. Each Monitoring replica writes `device_measurements` with composite primary key `(device_id, measured_at)` and performs `INSERT IGNORE` for duplicates. It recomputes hourly SUM from this table and updates `hourly_consumption`. `maxConsumption` from Device Service is treated as kWh/hour threshold; first crossing per device/hour inserts a deduplicated record in `consumption_alerts` and publishes `OVERCONSUMPTION` after DB commit.

**WebSocket:** Browser starts a signed, expiring ticket using authorized REST; `/ws/chat` carries bidirectional server-to-browser events for client/admin conversation, `/ws/notifications` carries consumption alerts. Client-to-server authored chat messages are sent to Customer Support by authenticated REST POST, then forwarded to WebSocket transport through authenticated internal REST. An open WS is persistent, unlike separate HTTP calls. WebSocket is NOT RabbitMQ; RabbitMQ is broker between backend microservices, WS connects backend to web browser.

**Chatbot:** `rules.js` contains 12 deterministic keyword rules. Known question → canned answer; unknown question → visible to administrator. There is NO optional external LLM API.

**Security:** Auth service validates bearer JWT via Traefik `forwardAuth`; role and user ID come from verified credentials. WebSocket ticket lasts 30 seconds, signed with HMAC and accepted once. Client cannot choose senderId nor create chat events on WebSocket. Internal REST protected by `INTERNAL_TOKEN` and not published as a Traefik route.

**Docker Swarm:** Mandatory local cluster/orchestrator. `stack.yaml` has a specific replica count (`deploy.replicas: 1`) on each of `monitoring-service` and `monitoring-service-2`, total 2. Docker Compose alone is useful for developing but is not a substitute for the requested Swarm deployment. The local stack still includes Traefik as reverse proxy. No cloud deployment.

**Demo:** Admin creates/assigns device with max 0.05; client opens Alerts; simulator sends 12 readings in 2 real-second intervals; RabbitMQ UI shows source and ingest queues; logs show selected replica and hourly totals; client gets alert; client sends known rule and unknown message in chat; admin replies live.
