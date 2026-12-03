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
[ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md).

**Berührte Spec-Stellen:** `SPEC-251`, `SPEC-267`, `SPEC-429`, `SPEC-430`, `SPEC-431`, `SPEC-432`; `ARC-104` bis
`ARC-108`.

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
| [ADR-0030](../../adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md), [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md), [ADR-0056](../../adr/0056-ausdrueckliche-initialisierung-und-integrationen.md), [ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) | update | nur Abschnitt „Belege“ und Geschichte; Inhalt einer `Accepted`-ADR bleibt (Nachzug) |
| `docs/plan/adr/` | neu | eine ADR `Proposed` je Ausgang „hingenommen“ |
| `spec/specification.md` | update | nur wo ein Ergebnis eine Festlegung ändert; je Änderung eine Historie-Zeile |
| `docs/plan/planning/in-progress/roadmap.md`, `docs/plan/planning/open/` | update, neu | Träger je Ausgang „weiter offen“ |

Gelesen wurden: `spec/lastenheft.md` (Bezug des Kopfes), `SPEC-298`, `SPEC-199`, `SPEC-184`; die Belege `0057/` und
`0058/`; [`MR-001`](../../../../harness/conventions/MR-001-belege-der-adrs.md).

**Plan je Punkt.** Gepinnt ist jedes Image per Digest, jede Client-Bibliothek per Version und SHA-256 der Jar-Datei im
Skript der Probe (`jars.txt`, geholt von Maven Central, die Signatur nicht geprüft). Die Skripte laufen allein mit
Docker, mit Namenspräfix `slice007-`, seriell, mit Zeitlimit; kein Gate führt sie aus, und `harness/README.md`
§Sensors bekommt keine Zeile. Eine Probe, die nicht läuft, ist das Ergebnis des Punktes.

| Punkt | geplanter Nachweis | Voraussetzung | Ausgang, wenn der Nachweis trägt / nicht trägt |
|---|---|---|---|
| 1 Bestätigung und Führung bei NATS | `p4`: drei Knoten, einer steht; Versand wird bestätigt; Führung fällt nach dem Ausfall des Führenden und dem Start des zurückliegenden auf den Knoten mit allen Ereignissen (drei Drehungen); Versand ohne Mehrheit bleibt ohne Bestätigung | NATS 2.15.3 aus [`belege/0058`](../../adr/belege/0058/README.md) | gemindert: `SPEC-431` Nr. 8 nennt das geprüfte Verhalten mit der Version / weiter offen mit Träger |
| 1 Stromausfall vor `fsync` | `p4`: Nachbildung, der Datenträger eines Knotens trägt den Stand vor dem Versand zurück; ein Strom­ausfall selbst ist in Docker nicht herstellbar | wie oben | hingenommen (ADR `Proposed`, Trigger: Beleg am echten Datenträger) |
| 2 Empfang und Rechte NATS | `p5`: `jnats` mit eigenem Antwortpräfix und den Rechten nach `SPEC-431` Nr. 6; Zuordnung der Verletzung; Nak mit Frist, unbegrenzte Zustellung, `max_ack_pending`; Antworten ohne Mehrheit und nach Neustart; Verlust eines Knotens samt Datenträger | `jnats`, JDK 21 (Digest) | gemindert: Nr. 6/7 an das Ergebnis angeglichen / weiter offen |
| 2 Empfang und Rechte Kafka | `p6`: `kafka-clients` mit ACLs nach `SPEC-430` Nr. 5; Lesen der Werte, Unterscheidung von Nichterreichbarkeit; Gruppe, Empfang, Festschreiben; Verlust eines Brokers samt Datenträger | Kafka 4.3.1 aus [`belege/0058`](../../adr/belege/0058/README.md), `kafka-clients` | wie oben |
| 3 Micronaut und Laufzeiten | `p2` unter `belege/0057/`: Micronaut 5.2.26 mit JDK 25, Kotlin-Verarbeitung der Annotationen, Startereignis und Fehlerweg; Achsen von `SUPPORTED_RUNTIMES` für Micronaut und Spring Boot | JDK-25-Image, Netz zu Maven Central | gemindert / weiter offen mit Träger |
| 4 Gruppen und Signaturverfahren | `p2` unter `belege/0030/`: ein Server, der allein das `ClientHello` liest; angeboten werden Versionen, Suites, Gruppen und Signaturverfahren je Client in der Voreinstellung und mit der Einstellung des Frameworks (Broker-Clients; die Engine: Temporal-SDK, soweit es sich ohne Adapter-Code ansprechen lässt) | `jnats`, `kafka-clients`, Temporal-SDK | gemindert (`SEC-17` bleibt der Lauf) / weiter offen mit Träger |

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
