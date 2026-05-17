# Vehicle Black Box

Real-time vehicle crash reconstruction POC — Kafka, MongoDB, and Redis working together
to capture the last 60 seconds of telemetry leading up to any crash, seal it forensically,
and surface it on a live dashboard.

## What it does

- A simulator pretends to be N vehicles driving around Riyadh, publishing GPS + sensor
  telemetry to Kafka at 1 Hz.
- A consumer keeps a rolling 60-second window per vehicle in Redis (sorted set).
- When a crash signature fires (peak deceleration > 4 G or explicit crash flag), the
  consumer drains the Redis window, hashes it (SHA-256), persists an immutable
  `CrashRecord` to MongoDB, and broadcasts a WebSocket alert to the dashboard.
- The dashboard (Leaflet map) shows live vehicles, lets you inject a crash on any of
  them, then pops up the recovered black box with the last 60 seconds replayed on the
  map.

The simulator is a placeholder for real telematics: replace it with an OBD-II / GPS
gateway producing to the same `vehicle.telemetry` topic and nothing else changes.

## Architecture

```
[Simulator] --1Hz--> Kafka(vehicle.telemetry) --> [Recorder]
                                                    |
                                                    +--> Redis ZSET (last 60s/vehicle)
                                                    +--> Redis GEO (live positions)
                                                    +--> WebSocket /ws/live (dashboard)
                                                    +--on crash--> MongoDB.crash_records
                                                    +--on crash--> Kafka(vehicle.alerts)
```

## Why each technology

| Tech | Role | Why it's the right tool |
|---|---|---|
| Kafka | ingestion + decoupling | partitioned by `vehicleId` for ordering, replayable, scales to thousands of vehicles |
| Redis | rolling 60s buffer + live state | sorted-set range queries are O(log N), GEO commands handle proximity, sub-ms latency |
| MongoDB | forensic vault | flexible schema for evolving sensor payloads, geospatial indexes, time-series friendly |

## Prerequisites

- JDK 21+ (project compiles with 25 too)
- Maven 3.9+
- Docker (we use it via WSL on this machine — see `../docker-compose.yml` at the repo root)

## Quick start

From the repo root:

```bash
# 1. start Kafka + MongoDB + Redis (and their UIs)
docker compose up -d

# 2. run the app
cd blackbox
mvn spring-boot:run
```

Open http://localhost:8090 — vehicles appear on the map within seconds.
Click **Crash** on any vehicle. A modal pops up with the recovered black-box record.

## Endpoints

| URL | Purpose |
|---|---|
| http://localhost:8090 | Live dashboard |
| http://localhost:8090/api/sim/vehicles | Current simulator state |
| `POST` http://localhost:8090/api/sim/crash/{vehicleId} | Trigger crash on a vehicle |
| http://localhost:8090/api/incidents | 20 most recent crash records |
| http://localhost:8090/api/incidents/{id} | Specific crash record (incl. sealed frames) |
| http://localhost:8080 | Kafka UI (browse topics) |
| http://localhost:8082 | Mongo Express (browse `crash_records`) |
| http://localhost:5540 | RedisInsight (inspect `blackbox:*` keys) |

## Configuration knobs

`src/main/resources/application.yaml`:

```yaml
blackbox:
  simulator:
    enabled: true            # set false in production
    vehicle-count: 8
    tick-ms: 1000
    center-lat: 24.7136      # Riyadh
    center-lon: 46.6753
    spread-km: 5
  buffer:
    window-seconds: 60       # the "black box" duration
  crash:
    decel-g-threshold: 4.0   # auto-detect crash from G-force alone
```

## Demo script (for the presentation)

1. Open the dashboard. Eight vehicles drift around Riyadh.
2. Open Mongo Express in another tab — `crash_records` is empty.
3. Click **Crash** on `V-007`. Modal pops in ~1 second with:
   - sealed forensic hash
   - peak deceleration (~ -10 G)
   - last 60 seconds of telemetry
4. Refresh Mongo Express — the record is there, with all 60 frames hashed.
5. Click **Show last 60s on map** — the route the vehicle took before the crash
   is drawn in red.
6. (Optional) Open Kafka UI — show the `vehicle.alerts` topic now contains the
   crash event, ready for downstream consumers (insurance, ops, legal).

## Project layout

```
blackbox/
  pom.xml
  src/main/java/com/poc/blackbox/
    BlackBoxApplication.java
    model/        Telemetry, CrashRecord
    simulator/    VehicleState, VehicleSimulator (@Scheduled), SimulatorController
    recorder/     BlackBoxRecorder (@KafkaListener)
    api/          LiveBroadcaster, LiveWebSocketHandler, CrashController
    config/       WebSocketConfig
    repository/   CrashRecordRepository
  src/main/resources/
    application.yaml
    static/index.html       single-page dashboard
```

## Path to production

- Replace simulator with the real telematics gateway producing to `vehicle.telemetry`.
- Add Schema Registry + Avro/Protobuf if multiple producers exist.
- Partition `vehicle.telemetry` by `vehicleId` (already keyed correctly here).
- Mongo: add a TTL or archival policy on `crash_records` per legal retention rules.
- Redis: enable AOF persistence (already on in our compose file) and consider Redis
  Streams instead of sorted sets if frame volume per vehicle gets very high.
- Auth: enable Kafka SASL, Redis password, MongoDB role-based auth (compose currently
  uses dev defaults).
