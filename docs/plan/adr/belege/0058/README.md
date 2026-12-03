# Belege zu ADR-0058

Läufe vom 2026-11-28 (P1 bis P3) und 2026-12-03 (P4 bis P6). Jede Probe läuft mit Docker, legt ein eigenes Netz
an und räumt es ab. Die Tags nennen den Stand am Lauftag.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `apache/kafka:latest@sha256:77e3df9054047a88b520d0cc46e16696d3b22022e1d580aeccd2632df6532837` (Kafka 4.3.1) | [`p1-kafka/`](p1-kafka/) | `ausgabe.txt`: Standardwerte eines Topics; Rechte, mit denen ein Benutzer Kopienzahl, `min.insync.replicas` und `unclean.leader.election.enable` liest; Versand mit diesen Rechten; Ausfall des führenden Brokers; Abweisung bei nur einer aktuellen Kopie; ein Controller und drei Broker; Aufruf `run.sh`, Passwörter entstehen je Lauf |
| P2 | `nats:latest@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8` (NATS-Server 2.15.3), Client `natsio/nats-box:latest@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f` | [`p2-nats/`](p2-nats/) | `ausgabe.txt`: Vorgaben eines Streams; `persist_mode: async` mit mehreren Kopien; Recht zum Lesen der Stream-Konfiguration; Sichtbarkeit von `sync_interval` für Konten der Anwendung, das Systemkonto und den Überwachungsport; Ausfall eines und zweier Knoten von dreien; Aufruf `run.sh`, Passwörter entstehen je Lauf |
| P3 | `nats:2.15.3-alpine@sha256:558394a23dd3c36f2d3a64b51865fd09908010e80a542cea5e75c2af543ed62a` (NATS-Server 2.15.3, Alpine), Client wie P2, `nicolaka/netshoot:latest@sha256:7c6d613e96cbd29bc74f2d1d35035eeb2ec5e7b1cfbbc3277bd697bc3db7b40a` (`strace`) | [`p3-nats-schreiben/`](p3-nats-schreiben/) | `ausgabe-lauf1.txt` und `ausgabe.txt`: zwei Läufe desselben Skripts; Zeitfolge der Schreib- und `fsync`-Aufrufe aller drei Knoten bis zur Bestätigung, mit Vorgabe und mit `sync_interval: always`; Aufruf `run.sh` (der Beiwagen braucht `SYS_PTRACE` und läuft ohne Netz); die Rohaufzeichnungen liegen nicht bei |
| P4 | `nats@sha256:4b83414183aa5fb87cd164962c47eaffd214e84668dc4fa4f1d4c44a3e765ee8` (NATS-Server 2.15.3), Client `natsio/nats-box@sha256:5162fca0f56ebe6f78e612e1ded143ce978e088393476033020e6251358dba6f` | [`p4-nats-quorum/`](p4-nats-quorum/) | `ausgabe.txt`: Bestätigung bei angehaltenen Folgenden (A), Führung nach Ausfall des Führenden bei zurückliegendem Knoten in drei Drehungen (F1 bis F3), Nachbildung eines Stromausfalls durch Zurücksetzen des Datenträgers eines Knotens auf den Stand vor dem Versand (S1 bis S3) und die Gegenprobe zu S3 (S4); Aufruf `run.sh`, ohne Anmeldung, Daten im Wegwerfverzeichnis des Hosts |
| P5 | wie P4, Client `jnats` 2.27.0 (Prüfsummen in `jars.sha256`, Maven Central, Signatur nicht geprüft, geholt mit `fetch.sh` über `maven@sha256:99e61abcff91a9b1333463bd8451fb18495d6eba9250ac66a338b518f8278320`), `eclipse-temurin@sha256:c861c938f5ca89b5f2c22ac53d1dc270a1b029bace4fbccb6aa7966d569656d0` (JDK 21.0.13.1) | [`p5-nats-client/`](p5-nats-client/) | `ausgabe.txt`: Rechte nach `SPEC-431` Nr. 6 mit eigenem Antwortpräfix (B), fremdes Präfix (C), Verletzung der Berechtigung beim Lesen des Streams (D), Zurückweisen mit Frist, unbegrenzte Zustellungen, Höchstzahl unbestätigter Nachrichten (E), Antworten ohne Mehrheit und nach dem Start (F), Verlust eines Knotens samt Datenträger bei laufender Zustellung (G); Aufruf `run.sh` |
| P6 | `apache/kafka@sha256:77e3df9054047a88b520d0cc46e16696d3b22022e1d580aeccd2632df6532837` (Kafka 4.3.1), Client `kafka-clients` 4.3.1 (Prüfsummen in `jars.sha256`), JDK wie P5 | [`p6-kafka-client/`](p6-kafka-client/) | `ausgabe.txt`: Lesen der Werte mit den Rechten nach `SPEC-430` Nr. 5 und Einordnung der Ausnahmen (A), Rechte zum Empfang in fünf Stufen (B), Antworten beim Neustart eines Brokers (C), Verlust eines Brokers samt Datenträger bei laufender Zustellung, einmal der Führende der Partition und einmal der Koordinator der Gruppe (D), Admin-Aufrufe ohne Antwort (E); Aufruf `run.sh`; der erste Lauf brach nach dem Anlegen der Topics ohne Meldung ab, die Ursache ist nicht gefunden, abgelegt ist der zweite Lauf |

## Was die Läufe vom 2026-12-03 zeigen

- **P4.** Bei drei Kopien bestätigt der Server erst, wenn zwei Kopien das Ereignis haben: Mit angehaltenen Folgenden
  bleibt die Antwort aus, und sie trifft ein, sobald einer weiterläuft (A); der Aufruf ohne Antwort endet im Lauf mit
  leerer Ausgabe und Exit 0, belegt ist „keine Antwort“ allein durch die leere Ausgabe. Ein Versand ohne Antwort kann
  später dennoch im Stream stehen (A, Folge 2). Bei Ausfall des Führenden führt der Knoten mit allen fünf Ereignissen,
  nicht der zurückliegende (F1 bis F3, in jeder Drehung). S1 und S2 (Ausfall eines Folgenden bzw. des Führenden mit
  dem Stand vor dem Versand) behalten zehn von zehn; S3 (Stromausfall eines Knotens, zugleich der Prozessausfall des
  anderen Halters, dann Start des Zurückgesetzten und des Zurückliegenden) endet mit null Nachrichten; S4 (dieselbe
  Folge ohne Zurücksetzen) mit zehn.
- **P5.** Die Rechte nach `SPEC-431` Nr. 6 mit eigenem Antwortpräfix genügen, um den Consumer anzulegen, abzuholen und
  zu bestätigen (B); ein zweites Präfix kann das erste nicht abonnieren (C). Eine fehlende Berechtigung meldet der
  Client dem Aufruf nicht: Der Aufruf endet nach der Frist mit `IOException: Timeout or no response`; die Meldung des
  Servers (`Permissions Violation for Publish to "$JS.API.STREAM.INFO.EV"`) kommt allein beim `ErrorListener` der
  Verbindung an, Sekundenbruchteile nach dem Aufruf und mit dem Subject (D). Im zweiten Fall von D (Recht zum Lesen
  vorhanden, das Antwortpräfix des Clients nicht abonnierbar) nennt die Meldung das Antwortpräfix, nicht das Subject
  des Aufrufs: Die Verletzung ist nicht zuordenbar, nicht „Nichterreichbarkeit“. Das Zurückweisen mit Frist stellt
  nach der Frist erneut zu, auch bei erreichter Höchstzahl unbestätigter Nachrichten; die Zustellung steigt über 60
  hinaus bei `maxDeliver` -1 (E). Ohne Mehrheit antworten Aufrufe der Consumer-API mit `JetStreamApiException`
  (`errorCode` 503, `apiErrorCode` 10008, „JetStream system temporarily unavailable“), der Versand mit `IOException`
  nach der Frist, und das Lesen des Streams gelingt weiter, solange der Knoten die Führung hält (F). Nach dem Verlust
  eines Knotens samt Datenträger stellt der Consumer weiter zu: 80 von 80 Ereignissen, keine doppelt (G).
- **P6.** `describeTopics` und `describeConfigs` liefern die Werte mit `Write`, `Describe`, `DescribeConfigs` auf dem
  Topic; ohne Recht kommt `TopicAuthorizationException`, ein falsches Kennwort `SaslAuthenticationException` (beide
  nicht wiederholbar); ohne Antwort der Broker kommt `TimeoutException` (wiederholbar) (A, E). Gruppe, Empfang und
  Festschreiben gelingen mit `Read` auf Topic und Gruppe; `Describe` ist nicht nötig, und ohne Recht auf die Gruppe
  kommt `GroupAuthorizationException` (B). Der Verlust des Führenden der Partition und der des Koordinators der Gruppe
  samt Datenträger lässt 80 von 80 Ereignissen zustellen, keine doppelt; der Ersatz mit leerem Datenträger tritt
  wieder in die In-Sync-Menge ein (D).

## Was die Ausgabe von P3 zeigt

Bei drei Kopien kommt in der Vorgabe die Bestätigung, ohne dass ein Knoten zuvor `fsync` aufgerufen hat. Mit
`sync_interval: always` synchronisiert der führende Knoten das Replikationsprotokoll vor der Weitergabe und die
folgenden vor der Bestätigung; die Datei des Streams selbst wird vor der Bestätigung nicht synchronisiert.

## Was nicht belegt ist

- Die Skripte prüfen nicht, ob ein anderer Lauf Docker belegt; die Läufe von `0030/p2` und der erste von P6
  überlappten.
- Die Annahme von [ADR-0090][a90] steht aus; sie stützt sich auf P3 und P4.

- Ein Stromausfall selbst: P4 bildet ihn nach, indem es den Datenträger eines gestoppten Knotens auf den Stand vor dem
  Versand zurücksetzt (schlimmster Fall der Vorgabe: nichts synchronisiert). Ob ein Datenträger nach einem echten
  Stromausfall eine Teilmenge der Schreibvorgänge hält, zeigt die Probe nicht; ein beendeter Prozess verliert den
  Zwischenspeicher des Betriebssystems nicht.
- Das Verhalten unter Last, mit gebündelten Nachrichten oder bei Netztrennung; P3 und P4 verfolgen je Lauf wenige
  Ereignisse, P5 und P6 achtzig mit einem Versand je 250 ms.
- Andere Versionen der Broker und der Clients.
- Bei NATS die Zuordnung einer Verletzung der Berechtigung über den Aufruf: P5 zeigt allein den `ErrorListener`.
- Bei Kafka die Prüfung mit TLS; P6 läuft mit `SASL_PLAINTEXT`.
- Dass `sync_interval` für ein Konto der Anwendung nicht lesbar ist, belegt P2 (2026-11-28) für 2.15.3.

[a90]: ../../0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md
