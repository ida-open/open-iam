# Belege zu ADR-0058

Läufe vom 2026-11-28. Jede Probe läuft mit Docker, legt ein eigenes Netz an und räumt es ab. Die Tags nennen den
Stand am Lauftag.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `apache/kafka:latest@sha256:77e3df9054047a88b520d0cc46e16696d3b22022e1d580aeccd2632df6532837` (Kafka 4.3.1) | [`p1-kafka/`](p1-kafka/) | `ausgabe.txt`: Standardwerte eines Topics; Rechte, mit denen ein Benutzer Kopienzahl, `min.insync.replicas` und `unclean.leader.election.enable` liest; Versand mit diesen Rechten; Ausfall des führenden Brokers; Abweisung bei nur einer aktuellen Kopie; ein Controller und drei Broker; Aufruf `run.sh`, Passwörter entstehen je Lauf |
| P2 | `nats:latest@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8` (NATS-Server 2.15.3), Client `natsio/nats-box:latest@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f` | [`p2-nats/`](p2-nats/) | `ausgabe.txt`: Vorgaben eines Streams; `persist_mode: async` mit mehreren Kopien; Recht zum Lesen der Stream-Konfiguration; Sichtbarkeit von `sync_interval` für Konten der Anwendung, das Systemkonto und den Überwachungsport; Ausfall eines und zweier Knoten von dreien; Aufruf `run.sh`, Passwörter entstehen je Lauf |
| P3 | `nats:2.15.3-alpine@sha256:558394a23dd3c36f2d3a64b51865fd09908010e80a542cea5e75c2af543ed62a` (NATS-Server 2.15.3, Alpine), Client wie P2, `nicolaka/netshoot:latest@sha256:7c6d613e96cbd29bc74f2d1d35035eeb2ec5e7b1cfbbc3277bd697bc3db7b40a` (`strace`) | [`p3-nats-schreiben/`](p3-nats-schreiben/) | `ausgabe-lauf1.txt` und `ausgabe.txt`: zwei Läufe desselben Skripts; Zeitfolge der Schreib- und `fsync`-Aufrufe aller drei Knoten bis zur Bestätigung, mit Vorgabe und mit `sync_interval: always`; Aufruf `run.sh` (der Beiwagen braucht `SYS_PTRACE` und läuft ohne Netz); die Rohaufzeichnungen liegen nicht bei |

## Was die Ausgabe von P3 zeigt

Bei drei Kopien kommt in der Vorgabe die Bestätigung, ohne dass ein Knoten zuvor `fsync` aufgerufen hat. Mit
`sync_interval: always` synchronisiert der führende Knoten das Replikationsprotokoll vor der Weitergabe und die
folgenden vor der Bestätigung; die Datei des Streams selbst wird vor der Bestätigung nicht synchronisiert.

## Was nicht belegt ist

- Das Verhalten bei Stromausfall oder Verlust eines Datenträgers; ein beendeter Prozess verliert den Zwischenspeicher
  des Betriebssystems nicht.
- Das Verhalten unter Last, mit gebündelten Nachrichten oder bei Netztrennung; P3 verfolgt je Lauf ein Ereignis.
- Die Prüfung über die Client-Bibliotheken der Adapter; P1 und P2 nutzen die Kommandozeilenwerkzeuge der Hersteller.
- Andere Versionen der Broker.
- Die für NATS vorausgesetzte Servereigenschaft, dass bei drei Kopien erst bestätigt wird, wenn zwei Kopien das
  Ereignis haben, und allein ein Knoten ohne fehlendes bestätigtes Ereignis führt: P2 und P3 beenden allein Prozesse und
  verfolgen je ein Ereignis.
- Ob der Stromausfall eines Knotens, der vor der Bestätigung kein `fsync` aufgerufen hat, bestätigte Ereignisse kostet.
- Bei NATS die Rechte zum Empfang mit eigenem Antwortpräfix je Identität; das Lesen des Streams lief mit dem Abonnieren
  von `_INBOX.>`.
- Bei Kafka, dass `Read` und `Describe` auf Topic und Gruppe zum Empfang genügen.
