# Belege zu ADR-0055

Lauf vom 2026-11-28. Die Probe läuft mit Docker, legt ein eigenes internes Netz an und räumt es ab; sie braucht keine
Zugangsdaten. Die Tags nennen den Stand am Lauftag.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `apache/kafka:latest@sha256:77e3df9054047a88b520d0cc46e16696d3b22022e1d580aeccd2632df6532837` (Kafka 4.3.1), `nats:latest@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8` (NATS-Server 2.15.3), Client `natsio/nats-box:latest@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f` | [`p1-namen/`](p1-namen/) | `ausgabe.txt`: Consumer-Gruppe mit einem Abonnementnamen von 82 Zeichen; dauerhafter Pull-Consumer mit einem Namen von 115 Zeichen, Abholen und Quittieren; Gegenprobe mit Punkten im Namen, den NATS als Trenner liest und abweist; Aufruf `run.sh` |

## Was nicht belegt ist

- Die Rechte (ACLs, Subject-Rechte) auf diese Namen; die Probe läuft ohne Zugangsschutz.
- Die Client-Bibliotheken der Adapter; P1 nutzt die Kommandozeilenwerkzeuge der Hersteller.
- Andere Versionen der Broker und ein Cluster mit mehreren Knoten.
