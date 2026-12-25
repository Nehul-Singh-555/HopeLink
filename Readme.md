<div align="center">

<img src="docs/assets/media/HopeLink.jpeg" alt="HopeLink Logo" width="144" />

# HopeLink

### Connect. Communicate. Stay Safe.

**Offline-first emergency messaging over a peer-to-peer device mesh.**

[![Java 21+](https://img.shields.io/badge/Java-21%2B-16a34a?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Android API 26+](https://img.shields.io/badge/Android-API%2026%2B-4ade80?logo=android&logoColor=060a08)](https://developer.android.com/studio/releases/platforms)
[![Material 3](https://img.shields.io/badge/UI-Material%203-22c55e)](https://m3.material.io/)
[![Spring Boot 3.5](https://img.shields.io/badge/Backend-Spring%20Boot%203.5-6db33f?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React 18](https://img.shields.io/badge/Web-React%2018-61dafb?logo=react&logoColor=060a08)](https://react.dev/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

---

## Overview

**HopeLink** is a decentralized, offline-first emergency communication platform designed for moments when traditional infrastructure fails — power outages, natural disasters, dead zones, or severed backhaul networks.

Instead of relying on cell towers, ISPs, or central accounts, HopeLink turns nearby Android smartphones into a **self-healing peer-to-peer mesh** using Bluetooth and Wi-Fi Direct (via Google Nearby Connections). Messages hop securely from device to device until they reach their destination or expire — **no server is ever required on the emergency path.**

> **Important:** HopeLink is built for **educational and experimental purposes**. It is **not** a replacement for official emergency services and must not be relied upon as one.

---

## Contents

- [Why HopeLink](#why-hopelink)
- [Key Features](#key-features)
- [Screenshots & Visual Previews](#screenshots--visual-previews)
- [How It Works](#how-it-works)
- [System Architecture](#system-architecture)
- [Repository Structure](#repository-structure)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [Testing & Verification](#testing--verification)
- [Benchmarks](#benchmarks)
- [Security & Privacy](#security--privacy)
- [Known Limitations](#known-limitations)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

---

## Why HopeLink

When critical infrastructure goes down, the tools people depend on fail together:

| What Fails | What Still Works |
|---|---|
| Cell towers lose power | Bluetooth & Wi-Fi radios stay active |
| Fibre / backhaul is cut | Phones remain within direct radio range |
| Internet is unreachable | People are still carrying their devices |
| Account servers are offline | Cryptographic key pairs live on the device |

HopeLink bridges that gap with honest delivery guarantees: if a message cannot reach a recipient within its hop budget and lifetime, it is reported as **expired** or **failed** — never falsely marked as delivered.

---

## Key Features

### Offline Mesh Networking
- **Zero infrastructure required** — no internet, SIM card, cell tower, or server account on the emergency path.
- **Multi-hop store-and-forward** — relays persist messages in SQLite before forwarding or acknowledging, so queued alerts survive process restarts.
- **Deterministic routing engine (`mesh-core`)** — pure Java engine compiled directly into the Android app, the simulator, and backend tooling.
- **User-controlled mesh participation** — users explicitly opt in or pause the mesh at any time.

### Security & Trust
- **Cryptographic device identity** — identity is an ECDSA P-256 key pair held in the Android Keystore, not an account.
- **Out-of-band peer verification** — no trust on first use; unknown devices appear as `UNVERIFIED` until short fingerprints are compared in person.
- **End-to-end encrypted directed messages** — directed SOS and text messages use **HPKE (X25519 + HKDF-SHA256 + AES-256-GCM)** so relays carry ciphertext without reading message contents.
- **Explicit public broadcasts** — public SOS broadcasts are clearly labelled unencrypted so users never confuse them with private messages.
- **Metadata-only gateway sync** — when connectivity returns, optional sync sends delivery state metadata only; message bodies never leave the mesh.

### HopeLink Mobile Experience
- **Dark obsidian, emerald green & crimson UI** designed for high contrast and low-light emergency legibility.
- **One-tap emergency access** — prominent crimson SOS card and dedicated SOS composer.
- **Shared 4-tab bottom navigation** — instant switching between **Home**, **Messages**, **Devices**, and **Settings**.
- **On-device advisory triage** — offline keyword classifier assigns category/severity hints before sending without blocking the user.
- **Honest delivery status chips** — distinguishes `Handed to a nearby device` (`SENT_TO_PEER`) from `Confirmed received` (`ACKNOWLEDGED`).

### Web Command Centre & Replay Lab
- **Responder dashboard (`/command`)** — incident queue, detail panel, live counters, and network topology over WebSocket with polling fallback.
- **Mesh Replay Lab (`/lab`)** — import simulator JSON reports locally to replay hops, inspect individual message journeys, and compare runs side by side.

---

## Screenshots & Visual Previews

### HopeLink Mobile UI

<div align="center">
  <img src="docs/assets/media/Template.jpeg" alt="HopeLink Mobile App UI Screens" width="820" />
  <br />
  <sub><em>HopeLink UI design covering Splash/Welcome, Home, Messages, Nearby Devices, SOS, and Settings screens.</em></sub>
</div>

| Screen | Purpose |
|---|---|
| **Welcome / Splash** | HopeLink emblem, two-tone wordmark, glowing emerald backdrop, clear permission explanation, and opt-in Continue button |
| **Home** | Top-bar mesh status pill, glowing green radar hero (opens Nearby Devices), crimson SOS action card, icon-badged quick actions, and bottom navigation |
| **Messages (Inbox)** | Timeline of sent, received, and relayed alerts with status badges, avatar cards, and floating compose button |
| **Nearby Devices** | Radio-range peer list with trust status, verification codes, and pill-shaped Verify/Block controls |
| **SOS Composer** | Crimson-glow emergency composer with broadcast vs. encrypted-direct toggle, optional location attachment, and advisory triage label |
| **Settings** | Device verification code & fingerprint card, privacy switches (location & triage), About HopeLink, and outlined red identity reset action |

### Mesh Replay Lab (Web)

| Live Replay | Message Journey | Run Comparison |
| :---: | :---: | :---: |
| <img src="docs/mesh-replay-lab/screenshots/lab-replay.png" alt="Mesh Replay Lab Replay View" width="280" /> | <img src="docs/mesh-replay-lab/screenshots/lab-message-journey.png" alt="Message Journey Inspector" width="280" /> | <img src="docs/mesh-replay-lab/screenshots/lab-compare.png" alt="Run Comparison Panel" width="280" /> |

<sub><em>Simulated telemetry views — every chart and event in the Replay Lab is clearly labelled <strong>SIMULATED — NOT REAL RADIO TELEMETRY</strong>.</em></sub>

---

## How It Works

```mermaid
sequenceDiagram
    participant A as Phone A (Sender)
    participant B as Phone B (Relay)
    participant C as Phone C (Responder)

    Note over A: No internet. Compose SOS offline.
    A->>B: Signed SOS envelope (hop 1)
    Note over B: Persist to SQLite & validate
    B->>C: Signed SOS envelope (hop 2)
    Note over C: Verify origin signature
    C-->>B: Application-level ACK
    B-->>A: Forward ACK back to sender
    Note over A,C: Directed messages use HPKE E2EE — public broadcasts stay clear
```

### Four Core Forwarding Rules

1. **Split horizon** — an envelope is never sent back to the peer it arrived from, preventing immediate routing loops.
2. **Hop budget** — every relay decrements a bounded hop counter so floods cannot expand indefinitely.
3. **Duplicate suppression** — bounded cache keyed on message ID (capped by entries, bytes, and age) keeps memory usage flat.
4. **Signature verification** — every hop verifies the origin signature against a verified public key.

### Explicit Delivery States

HopeLink never collapses "handed to radio" into "delivered to human":

| State | Meaning |
|---|---|
| `CREATED` | Composed locally on the sender's device |
| `QUEUED` | Saved in SQLite, waiting for a nearby peer |
| `SENT_TO_PEER` | Transferred across one radio hop — **not** proof of final delivery |
| `RELAYED` | Forwarded onward on behalf of another device |
| `DELIVERED` | Received by the target device |
| `ACKNOWLEDGED` | Confirmed received via application-level ACK |
| `EXPIRED` | Lifetime elapsed before delivery completed |
| `FAILED` | Could not be sent |

---

## System Architecture

```mermaid
graph TB
    subgraph Mesh["Peer-to-Peer Device Mesh (No Infrastructure Required)"]
        A["<b>Handset A — HopeLink</b><br/>UI · MeshService<br/>MeshRouter · SQLite"]
        B["<b>Handset B — HopeLink</b><br/>UI · MeshService<br/>MeshRouter · SQLite"]
        C["<b>Handset C — HopeLink</b><br/>UI · MeshService<br/>MeshRouter · SQLite"]
        A <-->|"Bluetooth / Wi-Fi Direct<br/>Nearby Connections (P2P_CLUSTER)"| B
        B <-->|"Bluetooth / Wi-Fi Direct"| C
    end

    subgraph Optional["Optional Coordination Layer (Only When Online)"]
        G["<b>Coordination Gateway</b><br/>Spring Boot 3.5 · PostgreSQL<br/>Incidents · Audit Trail"]
        W["<b>Web Command Centre</b><br/>React 18 · WebSocket · Replay Lab"]
    end

    A -.->|"metadata only (never bodies)"| G
    C -.->|"metadata only"| G
    G <--> W

    style Mesh fill:#0d2318,stroke:#22c55e,color:#e6f7ee
    style Optional fill:#151828,stroke:#4f5b93,color:#e4e8f7
```

The coordination gateway and web console live strictly **outside** the emergency mesh. Nothing on the handset delivery path depends on them being reachable.

Detailed design notes: [docs/architecture/README.md](docs/architecture/README.md)

---

## Repository Structure

```text
.
├── apps/
│   ├── android/            # HopeLink Android app (Java, Material 3, Nearby Connections, SQLite)
│   └── web/                # Public site, Mesh Replay Lab, and responder command centre (React + Vite)
├── packages/
│   ├── mesh-core/          # Pure-Java routing, ECDSA/HPKE crypto, and offline triage engine
│   └── mesh-simulator/     # Deterministic discrete-event simulator wrapping mesh-core
├── services/
│   └── backend/            # Optional Spring Boot 3.5 coordination gateway (PostgreSQL + Flyway)
├── infrastructure/
│   └── docker/             # Docker Compose & Dockerfile for backend + PostgreSQL
├── docs/                   # Architecture, benchmarks, threat model, demo guide, assets & screenshots
├── scripts/                # Release build and report comparison utilities
└── pom.xml                 # Maven parent aggregator (version 0.2.0-beta)
```

---

## Technology Stack

| Layer | Technologies |
|---|---|
| **Mesh Core** | Java 21, zero runtime dependencies, Tink 1.24 (HPKE), compiled into Android from source |
| **Simulator** | Java 21, discrete-event, deterministic seed-based simulation |
| **Backend Gateway** | Java 21, Spring Boot 3.5.9, PostgreSQL, Flyway, JPA/Hibernate |
| **Android App** | Java, Android SDK (`compileSdk 34`, `minSdk 26`), Material 3, Nearby Connections `P2P_CLUSTER`, SQLite, Robolectric |
| **Web App** | React 18, TypeScript, Vite 6, Tailwind CSS, Zustand, Three.js, WebSocket with polling fallback |
| **Infrastructure** | Docker & Docker Compose |

---

## Getting Started

### Prerequisites

- **JDK 21**
- **Maven 3.9+**
- **Node.js 24 LTS** (for `apps/web`)
- **Android Studio / Android SDK** (`compileSdk 34`) & **Gradle 8.14+** (for `apps/android`)

### 1. Run the Mesh Simulator in 60 Seconds

```sh
mvn -pl packages/mesh-simulator -am clean package
```

**Windows (PowerShell):**
```powershell
$jar = (Get-ChildItem packages/mesh-simulator/target/*-runnable.jar).FullName
java -jar $jar --topology ring --nodes 10 --messages 15 --seed 50 --rounds 30 --out report.json
```

**macOS / Linux:**
```sh
java -jar packages/mesh-simulator/target/*-runnable.jar --topology ring --nodes 10 --messages 15 --seed 50 --rounds 30 --out report.json
```

Useful flags: `--drop 0.2` (20% frame loss), `--churn 6` (toggle links every 6 rounds), `--partitioned` (start with the busiest relay offline).

Run the 7-stage end-to-end demonstration:
```sh
java -cp packages/mesh-simulator/target/classes:packages/mesh-core/target/classes \
  dev.hopelink.mesh.simulator.demo.DemoScenario
```

### 2. Build & Run the Android App (HopeLink)

Open `apps/android` in **Android Studio**, sync Gradle, and run on an emulator or physical Android 8.0+ device — or build from the command line:

**macOS / Linux:**
```sh
cd apps/android
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**Windows (PowerShell):**
> Note: `apps/android/gradlew.bat` in this repository is a POSIX stub. Run your installed or cached **Gradle 8.14.3** binary directly:
```powershell
$gradleExe = Get-ChildItem "$env:USERPROFILE\.gradle\wrapper\dists\gradle-8.14.3-bin" -Recurse -Filter "gradle.bat" |
  Select-Object -First 1 -ExpandProperty FullName
Push-Location apps\android
& $gradleExe testDebugUnitTest assembleDebug --no-daemon
Pop-Location
```

Release signing reads four properties from `~/.gradle/gradle.properties` (never committed). If any are missing, `assembleRelease` produces an **unsigned** APK rather than falling back to the debug key:
```properties
HOPELINK_KEYSTORE_FILE=/absolute/path/to/release.jks
HOPELINK_KEYSTORE_PASSWORD=...
HOPELINK_KEY_ALIAS=...
HOPELINK_KEY_PASSWORD=...
```

### 3. Run the Optional Backend Gateway

```sh
mvn -q package
java -jar services/backend/target/backend-*.jar --spring.profiles.active=dev
```

Required environment variables:
- `HOPELINK_JWT_SECRET` (32+ characters)
- `HOPELINK_GATEWAY_TOKEN` (shared bearer token for device metadata sync)

With PostgreSQL:
```sh
HOPELINK_DB_URL=jdbc:postgresql://localhost:5432/hopelink \
HOPELINK_DB_USER=hopelink HOPELINK_DB_PASSWORD=hopelink \
java -jar services/backend/target/backend-*.jar --spring.profiles.active=dev
```

### 4. Run the Web App & Replay Lab

```sh
cd apps/web
npm ci
npm run dev      # http://localhost:5173
```

- Command centre: `/command`
- Mesh Replay Lab: `/lab`
- Production build: `npm run build`

---

## Testing & Verification

### Automated Test Suites

| Suite | Tests | Command |
|---|---:|---|
| `mesh-core` | 154 | `mvn -pl packages/mesh-core test` |
| `mesh-simulator` | 51 | `mvn -pl packages/mesh-simulator -am test` |
| `backend` (H2) | 60 | `mvn -pl services/backend test` |
| `backend` (PostgreSQL) | 7 | `mvn -pl services/backend -am test -Dspring.profiles.active=postgres -Dtest=PostgresMigrationIT -Dsurefire.failIfNoSpecifiedTests=false` |
| Android unit + Robolectric | 56 | `gradle testDebugUnitTest` (in `apps/android`) |
| Android instrumented | 33 | `gradle connectedDebugAndroidTest` (in `apps/android`) |
| Web | 46 | `cd apps/web && npm run test` |

### Verification Status

| Evidence Class | Status |
|---|---|
| Automated unit & JVM tests | Passing |
| Robolectric tests | Passing (verified after HopeLink rebrand & UI redesign) |
| Gradle `assembleDebug` | **`BUILD SUCCESSFUL`** (Gradle 8.14.3) |
| **Android Studio** | **Tested locally on Android Studio (build, UI, and runtime)** |
| Emulator instrumentation | Passing at two geometries |
| Simulator multi-hop demo | Passing, deterministic from seed |
| Backend on PostgreSQL | Passing integration suite |
| Physical devices (2 phones) | Reported working for direct connection |
| Three-phone multi-hop | **Not yet verified on physical hardware** |

Hardware testing guide: [apps/android/DEVICE_TESTING.md](apps/android/DEVICE_TESTING.md)

---

## Benchmarks

Simulated delivery rates for **directed messages only** (mesh topology, fixed seed, varying hop budget):

| Nodes | 4 hops | 8 hops | 16 hops | 32 hops |
|---:|---:|---:|---:|---:|
| 10 | 90.0% | 90.0% | 90.0% | 90.0% |
| 50 | 15.0% | 50.0% | 90.0% | 90.0% |
| 100 | 24.0% | 44.0% | 76.0% | 88.0% |
| 500 | 2.4% | 4.0% | 10.4% | 21.6% |

**Key takeaway:** hop budget — not total mesh size — governs whether a message crosses a large network. Full results: [docs/benchmarks/results.md](docs/benchmarks/results.md) and [docs/routing-analysis.md](docs/routing-analysis.md).

**Reproducibility check:**
```sh
python3 scripts/compare_reports.py /tmp/a.json /tmp/b.json
```

---

## Security & Privacy

- **ECDSA P-256 signatures** (`SHA256withECDSA`) on every envelope.
- **No trust on first use** — peers must be explicitly verified out of band.
- **HPKE end-to-end encryption** for directed SOS and text messages (X25519 + HKDF-SHA256 + AES-256-GCM).
- **No key substitution** — encryption keys require a signature proof from the device's identity key.
- **Explicit public broadcasts** — never silently downgraded from encrypted to plaintext.
- **Metadata-only sync** — message bodies never leave the device mesh.
- **Role separation** — device sync tokens cannot open, assign, or close responder incidents.

Full threat model: [docs/security/threat-model.md](docs/security/threat-model.md) · E2EE benchmarks: [docs/benchmarks/e2ee.md](docs/benchmarks/e2ee.md)

---

## Known Limitations

- Three-device multi-hop routing has not yet been validated on physical hardware.
- Real-world radio range and continuous battery usage are unmeasured.
- Android Doze mode, battery optimization, and OEM task killers can suspend `MeshService`.
- Public SOS broadcasts are intentionally unencrypted (metadata and body visible to peers/relays).
- HPKE key rotation is not yet implemented in v1.
- Outgoing directed plaintext is retained locally in app-private SQLite for sender history.
- Peer-identity rebinding does not yet use a link-bound challenge-response nonce.
- Gateway device sync uses a single shared bearer token across devices.

---

## Roadmap

1. **Physical 3+ device multi-hop validation** following `DEVICE_TESTING.md`.
2. **Challenge-response identity binding** with a link-bound signed nonce.
3. **HPKE key rotation** protocol.
4. **Local-storage hardening** for sent message history.
5. **Command-centre UI controls** for incident assignment and manual creation.
6. **PostgreSQL concurrency & load testing** on the coordination gateway.

---

## Contributing

Contributions are welcome across Android UI, routing reliability, cryptography, backend, web, and real-device testing.

- Guide: [CONTRIBUTING.md](CONTRIBUTING.md)
- Code of conduct: [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
- Security disclosures: [SECURITY.md](SECURITY.md)

Please clearly distinguish between **verified**, **simulated**, and **untested** results in every change or report.

---

## License

MIT License — see [LICENSE](LICENSE).
