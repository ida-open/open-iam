# Slice slice-007: Nachweise zu Messaging-Brokern, Integrationen und Transportprofil

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[LH-RB-14](../../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben);
[ADR-0030](../../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0056](../../adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md),
[ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md).

**Berührte Spec-Stellen:** `SPEC-251`, `SPEC-267`, `SPEC-430`, `SPEC-431`, `SPEC-432`, `THR-058`; `ARC-104`, `ARC-105`
(über [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md)).

**Verantwortlich:** w3 (Zweig slice-007)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Eigenschaften, auf die sich die Messaging-Adapter, die Integrationen und das Transportprofil stützen,
sind belegt oder haben einen anderen Ausgang.

Bedrohungen an der Grenze zum Broker (`THR-058`) und an Transportverbindungen: Bestätigte Ereignisse gehen verloren,
weil der Server eine vorausgesetzte Eigenschaft nicht hat; eine Verbindung zu Broker oder Workflow-Engine bietet
Gruppen oder Signaturverfahren außerhalb des TLS-Profils an. Offen ist:

- NATS: dass bei drei Kopien erst bestätigt wird, wenn zwei das Ereignis haben, und allein ein Knoten ohne Lücke
  führt; ob der Stromausfall eines Knotens vor dem `fsync` bestätigte Ereignisse kostet
  ([`belege/0058/`](../../adr/belege/0058/README.md)).
- Die Nachweise vor der Umsetzung nach `SPEC-430` Nr. 8 und `SPEC-431` Nr. 7, darunter die Rechte zum Empfang je
  Dienstidentität.
- Die Nachweise vor der Umsetzung zu Micronaut und zu den Laufzeitversionen nach `SPEC-432` Nr. 8.
- Ob die Clients von Broker und Workflow-Engine Gruppen und Signaturverfahren einstellen lassen (`SPEC-267` Nr. 1,
  `SPEC-251` Nr. 28).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Connectoren.
- Weitere Broker oder Integrationen — das Lastenheft verlangt sie nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: gemindert (Anforderung oder Kriterium mit Prüfung, bei
      Architektur-Wirkung mit ADR), hingenommen (ADR mit Begründung und Re-Evaluierungs-Trigger) oder mit Begründung
      weiter offen in einem Folge-Slice.
- [ ] Jeder Nachweis liegt als Probe unter `docs/plan/adr/belege/` mit gepinntem Image bzw. Version.
- [ ] Spezifikation und ADRs entsprechen den Ergebnissen.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0058/p4-nats-quorum/` | neu | Punkt 1: Bestätigung, Führung ohne Lücke, Nachbildung eines Stromausfalls | <!-- d-check:ignore (geplant, entsteht mit der Probe) -->
| `docs/plan/adr/belege/0058/p5-nats-client/` | neu | Punkt 2 (NATS): Nachweise nach `SPEC-431` Nr. 7 a), c), d), e) mit dem Client `jnats` | <!-- d-check:ignore (geplant, entsteht mit der Probe) -->
| `docs/plan/adr/belege/0058/p6-kafka-client/` | neu | Punkt 2 (Kafka): Nachweise nach `SPEC-430` Nr. 8 a) bis c) mit `kafka-clients` | <!-- d-check:ignore (geplant, entsteht mit der Probe) -->
| `docs/plan/adr/belege/0030/p2-clients-tls-parameter/` | neu | Punkt 4: angebotene Gruppen und Signaturverfahren der Clients (`SPEC-267` Nr. 1 b)) | <!-- d-check:ignore (geplant, entsteht mit der Probe) -->
| `docs/plan/adr/belege/0057/p2-micronaut-und-laufzeiten/` | neu | Punkt 3: Startereignis, Kotlin-Verarbeitung und Laufzeitachsen (`SPEC-432` Nr. 8) | <!-- d-check:ignore (geplant, entsteht mit der Probe) -->
| `docs/plan/adr/belege/<NNNN>/README.md` | update | je Probe Image, Pin, Inhalt und „Was nicht belegt ist“ | <!-- d-check:ignore (geplant, entsteht mit der Probe) -->
| [ADR-0030](../../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md), [ADR-0056](../../adr/0056-ausdrueckliche-initialisierung-und-integrationen.md), [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md), [ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) | update | nur Abschnitt „Belege“; Inhalt einer `Accepted`-ADR bleibt (Nachzug) |
| [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) | neu | Ausgang „hingenommen“: Stromausfall eines NATS-Knotens, `Proposed` |
| `spec/specification.md` | update | `SPEC-267`, `SPEC-251`, `SPEC-430`, `SPEC-431`, `SPEC-432`, `THR-058`; je Änderung eine Historie-Zeile |
| `docs/user/betrieb-messaging.md` | update | Rechte zum Empfang bei Kafka, Folge des Schreibzeitpunkts bei NATS |
| `docs/plan/planning/in-progress/roadmap.md` | update | Halbsatz zu `wave-006-adapter` für den Rest, der Code braucht; `THR-058` bei `wave-008-release` |

Gelesen wurden: `spec/lastenheft.md` (Bezug des Kopfes), `SPEC-429`, `SPEC-298`, `SPEC-199`, `SPEC-184`; die Belege
`0057/` und `0058/`; [`MR-001`](../../../../harness/conventions/MR-001-belege-der-adrs.md).

**Gepinnt** ist jedes Image per Digest und jede Client-Bibliothek per Version und SHA-256 der Jar-Datei (`jars.sha256`
der Probe, geholt von Maven Central, die Signatur nicht geprüft). Die Skripte laufen allein mit Docker, mit
Namenspräfix `slice007-`, seriell; kein Gate führt sie aus, und `harness/README.md` §Sensors bekommt keine Zeile.

| Punkt | Nachweis | Ausgang | Ort |
|---|---|---|---|
| 1 Bestätigung nach zwei Kopien, Führung ohne Lücke bei NATS | `p4` A, F1 bis F3 | gemindert: festgestellt mit Server 2.15.3 | `SPEC-431` Nr. 8; [`belege/0058`](../../adr/belege/0058/README.md) |
| 1 Stromausfall vor `fsync` | `p4` S1 bis S4 (Nachbildung; ein echter Stromausfall ist in Docker nicht herstellbar) | hingenommen: ein einzelner Stromausfall verliert nichts, der Stromausfall eines Knotens mit dem Ausfall des anderen Halters danach verliert das Ereignis; **gilt mit Annahme von [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md), bis dahin steht die Spezifikation voraus**; DoD-Zeile 1 bleibt offen | `SPEC-431` Nr. 8, `THR-058`, [`docs/user`](../../../user/betrieb-messaging.md) |
| 2 Kafka: Werte, Rechte, Verlust eines Brokers | `p6` A bis E | gemindert: `Read` genügt statt `Read` und `Describe`; Einordnung nach der Klasse der Ausnahme; Zustellung läuft nach Verlust des Führenden und des Koordinators weiter | `SPEC-430` Nr. 5 und Nr. 8 |
| 2 NATS: Rechte mit eigenem Antwortpräfix, Zurückweisen, Antworten ohne Bereitschaft, Verlust eines Knotens | `p5` B bis G | gemindert: die Rechte genügen; die Verletzung der Berechtigung erreicht allein den `ErrorListener` als Text des Servers; der Adapter liest das Subject daraus und scheitert geschlossen, wenn es keines liest (Vertragsfall `MSG-CT`); Rest für den Code in der Roadmap | `SPEC-431` Nr. 7, Roadmap `wave-006-adapter` |
| 3 Micronaut und Laufzeitachsen | `0057/p2` A, B | gemindert: `StartupEvent` vor dem HTTP-Server, ein Fehler beendet den Prozess mit Exit 1, KSP, Micronaut nur JDK 25, Spring Boot alle vier Achsen | `SPEC-432` Nr. 5 und Nr. 8 |
| 4 Gruppen und Signaturverfahren der Clients | `0030/p2` | gemindert: `jnats`, `kafka-clients` und das Temporal-SDK bieten sie wie gesetzt an (über `SSLContext` bzw. Engine-Fabrik); eine von der Plattform verkürzte Menge (Brainpool, CCM) ist im Abgleich `abweichend`, JDK 25 nicht gefahren; der Handshake gegen echte Server läuft mit `SEC-17` | `SPEC-267` Nr. 1, `SPEC-251` Nr. 28 |

Ein Ausgang „hingenommen“ gilt mit Annahme durch den Operator; bis dahin steht die Spezifikation voraus, und DoD-Zeile 1
bleibt offen.

**Benannt statt gebaut:** Produktcode, Adapter, Compose-Dateien des Repos und Gates; die Proben liegen als Skripte unter
`docs/plan/adr/belege/`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die gepinnten Broker und Client-Bibliotheken stehen fest; Testumgebungen laufen
mit Docker Compose.

**Rückführungen:**

- `in-progress` → `next`: Broker, Integrationen und TLS passen nicht in einen Lauf.
- `in-progress` → `open`: Ein Broker oder Client erfüllt eine zugesagte Eigenschaft nicht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Belege abgelegt, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Verhalten unter Stromausfall lässt sich in der Testumgebung nicht herstellen. — **Ausgang:** bei Closure.
- Die Probe `p6` brach im ersten Lauf nach dem Anlegen der Topics ohne Meldung ab; der zweite lief durch, die Ursache
  ist nicht gefunden (Zeitfenster, Last durch einen gleichzeitigen Lauf von `0030/p2` und `set -e` sind Vermutungen).
  — **Ausgang:** bei Closure; Trigger: sie bricht wieder ab (Probe dreimal wiederholen) oder die Ursache ist geklärt.
- Die Proben nutzen neben den Werkzeugen der Images die Standardwerkzeuge `od`, `head`, `seq`, `sleep`, `tr` am
  Rechner; das Inventar führt sie nicht, kein Gate fährt die Skripte.
- Der dritte Trigger von
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) (neue Hauptversion
  des Servers) hat als Träger die Wiederholung der Probe je Release (Roadmap, `wave-006-adapter`).
- Nicht belegt, ohne Punkt in §1: Verhalten unter Last und mit gebündelten Nachrichten, bei Netztrennung, Kafka mit
  TLS statt `SASL_PLAINTEXT`, ein gemeinsamer Stromausfall mehrerer Knoten, JDK 25 für die Clients von
  [`belege/0030`](../../adr/belege/0030/README.md). — **Ausgang:** bei Closure; Träger-Vorschlag: Leistungs- und
  Wiederherstellungsmessung und Sicherheitsfälle von `wave-008-release` bzw. die Adapter-Slices von
  `wave-006-adapter`; Trigger für das JDK: Wechsel des Pins `jdk25`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** ein Eintrag in `*`, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
betrifft Regeln zu auslösenden Personen, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
