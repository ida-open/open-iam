# ADR-0005: OpenTelemetry Collector

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
[`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)

**Schärft:** [`ARC-012`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-058`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-014`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-015`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-016`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-128`](../../../spec/specification.md#spec-128--logfelder),
[`SPEC-130`](../../../spec/specification.md#spec-130--metrik-namensräume),
[`SPEC-131`](../../../spec/specification.md#spec-131--trace--und-span-felder),
[`SPEC-132`](../../../spec/specification.md#spec-132--telemetrie-export),
[`SPEC-455`](../../../spec/specification.md#spec-455--observability-port)

## Kontext

[`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) schreibt vor, Traces, Metriken und Logs per
OTLP an einen OpenTelemetry Collector als einheitlichen Empfänger zu exportieren und das fachliche Audit unabhängig
davon persistent zu halten. [`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) gilt für
Monolith und Microservices gleichermaßen und verlangt, dass die Telemetrie keine Passwörter, Tokens, vollständigen
Attributwerte oder sonstigen Geheimnisse enthält; nachgewiesen wird das mit einem Test-Empfänger und einem
Payload-Scanner mit synthetischen Secrets, der null Treffer ergeben muss. Das Risiko ist im Threat Model geführt
(`THR-004`: Secrets in OTLP und Decision Trace, vorläufig hoch,
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)). Welche Exportziele eingesetzt werden, ist
am Collector konfigurierbar ([`ARC-012`](../../../spec/architecture.md#3-externe-abhängigkeiten)). Ein Collector-Ausfall
darf fachliche Transaktionen nicht blockieren
([Fehlermodelle und Resilienz](../../../spec/architecture.md#5-fehlermodelle-und-resilienz)), und der Framework-Kern
verlangt keinen laufenden Collector
([Metriken und Tracing-Felder](../../../spec/specification.md#5-metriken-und-tracing-felder)). Domain-Module sind zudem
unabhängig von Telemetrie-Clients
([`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)).

## Entscheidung

Wir wählen **OTLP-Telemetrie ausschließlich an OTel Collector; Audit separat**.

Monolith und Services exportieren Traces, Metriken und Logs ausschließlich per OTLP an einen OpenTelemetry Collector;
weitere Exportziele werden dort konfiguriert, nicht in der Anwendung. Das fachliche Audit läuft nicht über die
Telemetrie, sondern wird separat persistent gehalten. Die OTel-Anbindung ist ein eigener, nach Wahl der Anwendung
eingebundener Adapter (`blf-observability-otel`,
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix)); der Kern kennt nur einen Observability-Port.
Namensräume der Metriken, darunter `iam.connector.operation` der Connectoren
([`SPEC-130`](../../../spec/specification.md#spec-130--metrik-namensräume),
[`SPEC-016`](../../../spec/specification.md#5-metriken-und-tracing-felder)), Logfelder
([`SPEC-128`](../../../spec/specification.md#spec-128--logfelder)), Trace- und Span-Felder
([`SPEC-131`](../../../spec/specification.md#spec-131--trace--und-span-felder)) und den Export
([`SPEC-132`](../../../spec/specification.md#spec-132--telemetrie-export)) legt die Spezifikation fest.

**Port.** `ObservabilityPort` ist ein schmaler Driven Port des Frameworks für Spans, Zähler, Verteilungen, Momentwerte
und Logeinträge ([`SPEC-455`](../../../spec/specification.md#spec-455--observability-port)). Keine Operation wirft,
wartet auf den Empfänger oder ändert ein fachliches Ergebnis. Ohne Adapter ist der Port nicht verlangt: Logeinträge
gehen an den Logger des JDK, Metriken und Spans entfallen.

## Verglichene Alternativen

Die Optionen A bis C sind durch [`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) und
[`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) ausgeschlossen; sie sind verglichen,
um die Kosten dieser Vorgabe sichtbar zu machen.

| Option | Pro | Contra |
|---|---|---|
| A — Keine Telemetrie | Keine Exportschnittstelle und damit kein Pfad, über den Secrets die Anwendung verlassen | Verstößt gegen [`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) und [`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz); die geforderte Korrelation über HTTP, Events und Worker ist nicht nachweisbar |
| B — Direkter Export an einen Anbieter | Kein zusätzlicher Betriebsbaustein zwischen Anwendung und Zielsystem | Widerspricht dem von [`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) vorgegebenen einheitlichen OTLP-Empfänger; Anbieter-Client und Zugangsdaten lägen in jeder Anwendung, und ein Wechsel des Exportziels änderte die Anwendungen statt der Collector-Konfiguration |
| C — Anbieterspezifischer Agent oder Sidecar je Rechner | Keine Änderung am Anwendungscode; der Anbieter liefert Erfassung und Transport aus einer Hand | Bindet Erfassung und Transport an einen Anbieter, obwohl [`LH-RB-03`](../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) einen einheitlichen, herstellerneutralen Empfänger vorgibt; zusätzlicher Betriebsbaustein je Rechner, und die nach [`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) am Test-Empfänger nachzuweisende Secret-Prüfung läge im Agenten des Anbieters |
| **D — OTLP an einen Collector als einziger Eingang** | Ein Empfänger für alle drei Signale und jede Komposition; das Framework kennt nur den OTLP-Endpunkt, Exportziele wechseln per Collector-Konfiguration | Zusätzlicher Betriebsbaustein, der betrieben und abgesichert werden muss; bei Ausfall oder Überlast geht Telemetrie verloren, und das Framework toleriert Exportfehler, ohne fachliche Transaktionen zu blockieren |

Zum Port im Kern:

| Option | Pro | Contra |
|---|---|---|
| **A — Ein schmaler eigener Port (gewählt)** | Der Kern hängt an keiner Telemetriebibliothek; ein Vertrag mit Vertragsfällen | Eine eigene Abstraktion; neue Signalarten verlangen eine Änderung der API |
| B — Die API von OpenTelemetry im Kern | Nichts Eigenes zu pflegen | Eine Bibliothek wäre Pflichtabhängigkeit jeder Anwendung, entgegen [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) |
| C — Je Signal ein eigener Port | Einzeln ersetzbar | Mehr Verträge ohne eigenen Nutzen |

## Konsequenzen

- Positiv: Exportziele lassen sich ohne Änderung der Anwendungen wechseln oder ergänzen, und die Korrelation über alle
  Kompositionen ist an einem Empfänger prüfbar.
- Positiv: Telemetrie und Audit sind getrennt
  ([`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)):
  Der Verlust von Telemetrie bei einem Collector-Ausfall ist hinnehmbar, der Audit-Nachweis bleibt davon unberührt.
- Negativ: Wer Telemetrie will, betreibt einen Collector, auch im Monolithen; der Kern selbst verlangt keinen.
- Negativ: Ohne Observability-Adapter gibt es die Alarme aus Metriken nicht.
- Negativ: Der Collector entbindet nicht von der Redaktion an der Quelle: Die Grenzen der Metriken (keine
  Objektattribute, Personenkennungen oder Credentials,
  [`SPEC-014`](../../../spec/specification.md#5-metriken-und-tracing-felder) bis
  [`SPEC-016`](../../../spec/specification.md#5-metriken-und-tracing-felder)) gelten für jedes neue Metrik- und
  Span-Attribut.
- Folgepflicht: Der Nachweis nach [`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz)
  (Test-Empfänger, Payload-Scanner) wird im E2E-Fall `E2E-015` geführt
  ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)); `E2E-009` führt weder
  Test-Empfänger noch Payload-Scanner und trägt ihn nicht.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest | Kein Vendor-Exporter und kein Anbieter-Client für Telemetrie in Fachmodulen und Services; `ARCH-NEG-08` ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) schlägt an ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check)) | `make architecture-check` |
| Port-Contract-Fixtures | `OBS-CT` je Adapter ([`SPEC-455`](../../../spec/specification.md#spec-455--observability-port) Nr. 7) | `make contract-test` |
| E2E | `E2E-015`: Export über OTLP an einen Test-Empfänger (Collector der Testumgebung), derselbe Trace-Kontext über Command, Ereignis und Worker-Auftrag, Payload-Scanner ohne Treffer, bei nicht erreichbarem Empfänger gelingt die fachliche Transaktion; dazu `E2E-009`: Audit vollständig ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `E2E-015` ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) Secrets in
  Traces oder Logs oder eine fehlende Korrelation am Test-Empfänger meldet;
- die Leistungsmessung
  ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) zeigt,
  dass der Export über den Collector die für die Auswertung der SLOs
  ([`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance),
  [`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) nötigen Telemetriedaten
  nicht in der geforderten Vollständigkeit liefert;
- eine Anwendung oder ein Adapter eine Signalart braucht, die `ObservabilityPort` nicht ausdrückt, oder ein Vertragsfall
  `OBS-CT-01` bis `OBS-CT-04` ([`SPEC-455`](../../../spec/specification.md#spec-455--observability-port) Nr. 7) an
  einem Adapter scheitert, weil der Zuschnitt des Ports es nicht trägt (Messgröße: je ein Fall); dann prüft diese ADR,
  ob der Port je Signal geschnitten oder durch die API von OpenTelemetry ersetzt wird (Optionen C und B zum Port).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-10-23 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Nachweis des Collectors und des Payload-Scanners im Fall `E2E-015` statt `E2E-009` (Folgepflicht, Fitness Function, Trigger); [`ARC-058`](../../../spec/architecture.md#1-komponenten-übersicht) in `Schärft:`; Trigger für den Port | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
