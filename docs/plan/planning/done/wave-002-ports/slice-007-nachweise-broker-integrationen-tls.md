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
      weiter offen in einem Folge-Slice. Die Ausgänge stehen; die Hinnahme zu `THR-058` gilt erst mit der Annahme von
      [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) (`Proposed`):
      Die Zeile bleibt bis dahin offen (bewusst, siehe §6). Die Prüfungen `MSG-CT` und `SEC-17` sind Pflichtfälle der
      Spezifikation und laufen mit `wave-006-adapter`; gefahren sind allein die Proben.
- [x] Jeder Nachweis liegt als Probe unter `docs/plan/adr/belege/` mit gepinntem Image bzw. Version. Einschränkung:
      `p6` liegt als Ausgabe des zweiten Laufs; der erste brach ohne Meldung ab, die Wiederholbarkeit ist nicht
      belegt (§6, Verifikation V-1).
- [x] Spezifikation und ADRs entsprechen den Ergebnissen.
- [x] `make gates` grün (Lauf im Closure-Arbeitsbaum mit dem Inhalt der Closure, §7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist: ja, `docs/user/betrieb-messaging.md` (Rechte zum
      Empfang bei Kafka, Folge des Schreibzeitpunkts bei NATS).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben (§7).
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft (§7).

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

- Ein Verhalten unter Stromausfall lässt sich in der Testumgebung nicht herstellen. — **Ausgang:** weiter offen. P4
  bildet den Stromausfall nach (Datenträger auf den Stand vor dem Versand zurückgesetzt, schlimmster Fall der
  Vorgabe); ein echter Ausfall ist nicht belegt. Träger:
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md)
  (`Proposed`) mit den Triggern „ein Betrieb meldet ein bestätigtes, im Broker fehlendes Ereignis“ und „Mehrfachausfall
  gemeldet“, und die Release-Zeile `wave-008-release` der Roadmap (`THR-058`, Abschnitt „Stufe und Weg“).
- Die Probe `p6` brach im ersten Lauf nach dem Anlegen der Topics ohne Meldung ab; der zweite lief durch, die Ursache
  ist nicht gefunden (Zeitfenster, Last durch einen gleichzeitigen Lauf von `0030/p2` und `set -e` sind Vermutungen).
  — **Ausgang:** weiter offen; Trigger: sie bricht beim Wiederholen wieder ab (Probe dreimal wiederholen) oder die
  Ursache ist geklärt. Register:
  [`BEO-ALL/probe-bricht-ab-beleg-ist-der-zweite-lauf`](../observations/BEO-ALL/probe-bricht-ab-beleg-ist-der-zweite-lauf/observation.md)
  (1×). Kein Slice und keine Zeile der Roadmap trägt die dreimalige Wiederholung; bis dahin stützen sich `SPEC-430`
  Nr. 5 und Nr. 8 auf einen Lauf. **Berichtigung 2026-12-03** (Entscheid des Architects): Die Zeile `wave-006-adapter`
  der Roadmap trägt die dreimalige Wiederholung von `p6`, falls sie flackert; kein Slice.
- Die Proben nutzen neben den Werkzeugen der Images die Standardwerkzeuge `od`, `head`, `seq`, `sleep`, `tr` am
  Rechner; das Inventar führt sie nicht, kein Gate fährt die Skripte. — **Ausgang:** weiter offen; Trigger: eine
  Probe scheitert an einem fehlenden Standardwerkzeug, oder der Architect nimmt Coreutils in `AGENTS.md` §3.1 aus oder
  ins Inventar auf. Register:
  [`BEO-ALL/werkzeug-eines-skripts-ohne-inventar`](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/observation.md)
  (mit F-5 dieses Slice, `jq` und `bc` sind behoben). **Berichtigung 2026-12-03** (Entscheid des Architects):
  `tools/repo/environment-inventory.txt` führt `od`, `head`, `seq` und `sleep` (`tr` stand schon dort); das Risiko ist
  behoben.
- Der dritte Trigger von
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) (neue Hauptversion
  des Servers) hat als Träger die Wiederholung der Probe je Release (Roadmap, `wave-006-adapter`). — **Ausgang:**
  weiter offen; Träger: Zeile `wave-006-adapter`. Die Zeile nennt `belege/0058/p5-nats-client`; das
  Bestätigungsverhalten
  und `sync_interval`, auf die der Trigger zielt, belegen P2 bis P4, und die wiederholt keine Zeile. Der Architect
  entscheidet, ob die Zeile um P4 wächst. **Berichtigung 2026-12-03** (Entscheid des Architects): Die Zeile
  `wave-006-adapter` wiederholt je Release P2 bis P5 mit der gepinnten Version des Servers, und der Wortlaut des
  Triggers in [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) nennt es;
  dass die ADR auf `Proposed` steht, ändert die Folgepflicht nicht.
- Nicht belegt, ohne Punkt in §1: Verhalten unter Last und mit gebündelten Nachrichten, bei Netztrennung, Kafka mit
  TLS statt `SASL_PLAINTEXT`, ein gemeinsamer Stromausfall mehrerer Knoten, JDK 25 für die Clients von
  [`belege/0030`](../../adr/belege/0030/README.md). — **Ausgang:** weiter offen; Träger-Vorschlag, in der Roadmap
  nicht als Satz geführt: Leistungs- und Wiederherstellungsmessung von `wave-008-release` (Last, Netztrennung,
  gemeinsamer Stromausfall) und die Adapter-Slices von `wave-006-adapter` (Kafka mit TLS); Trigger für das JDK: Wechsel
  des Pins `jdk25`. **Berichtigung 2026-12-03** (Entscheid des Architects): Die Zeile `wave-008-release` ordnet Last,
  Netztrennung und den gemeinsamen Stromausfall der Leistungs- und Wiederherstellungsmessung zu; kein neuer Slice.
  Der gemeinsame Stromausfall steht zudem als Trigger in
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md).
- Die Hinnahme zu `THR-058` und die Spezifikation, die ihr vorausgeht, gelten erst mit der Annahme von
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) (`Proposed`). —
  **Ausgang:** weiter offen bis
  zur Annahme durch den Operator; die erste DoD-Zeile bleibt bis dahin offen. Träger: die Entscheidung über die ADR.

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

- **Was hat funktioniert:** Der Slice liefert allein Proben, Beleg-READMEs, Spezifikation, Anwenderdoku, einen
  ADR-Vorschlag und Roadmap-Träger; es gibt keinen Produktcode im Diff. Fünf Proben tragen die Ausgänge: P4 (NATS:
  Bestätigung nach zwei Kopien, Führung ohne Lücke, Nachbildung des Stromausfalls), P5 (`jnats`), P6 (`kafka-clients`),
  `0030/p2` (Gruppen und Signaturverfahren der Clients) und `0057/p2` (Micronaut und Laufzeitachsen), je mit Digest
  bzw. Version und Prüfsumme der Jars. Review ([Review](../../../reviews/2026-12-03-slice-007.md), w2, Stand
  `bbdf50ba` mit `e4078261` und `20b75646`) und Verifikation
  ([Verifikation](../../../reviews/2026-12-03-slice-007-verifikation.md), Stand `be537861`) liefen in anderem Kontext
  als der Bau. Der Verifier fand keine Zahl, die der abgelegten Ausgabe widerspricht.
- **Was ging anders als geplant:**
  - Review F-1 bis F-16 (0 HIGH, 5 MEDIUM, 6 LOW, 5 INFO), eingearbeitet in `6c6ecf9e` und `be537861`: Verlustbedingung
    der Hinnahme ohne Fall (F-1), Weg von `THR-058` zum Release-Gate (F-2), Zuordnung über das Subject gegen den Text
    des Servers (F-3), Ergebnis „konform, soweit“ im geschlossenen Vokabular (F-4), `jq` und `bc` am Rechner (F-5),
    Beobachtungen ohne Ablage und Zeilen der Ausgabe, die weniger tragen als der Text (F-6 bis F-8), Kopf des Plans
    (F-9), Tabelle (F-10), „bei Closure“ als Ausgang (F-11, hier gesetzt); F-12 bis F-16 INFO.
  - Verifikation V-1 bis V-9 (0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO): V-1 (der erste Lauf von `p6` brach ohne Meldung ab,
    abgelegt ist der zweite) ist im README von P6 und in §6 benannt, V-2 (die Grenze „nicht gefahren“ fehlte in
    Spezifikation und Anwenderdoku) in `5d4be3a5`, V-4 und V-7 (Träger der Wiederholung je Release, Rückverweis) in
    `efb0ab7c`; V-3 (Exit 0 ohne Antwort) steht als Vorbehalt im README; V-5 bleibt als Risiko in §6, V-6 (Läufe von
    `p4` und `p5` können sich überlappt haben) und V-8, V-9 sind INFO.
  - Entscheide des Architects: `SPEC-431` Nr. 7 a) liest das Subject aus dem Text des Servers und scheitert ohne
    lesbares Subject geschlossen (`be537861`); die Verkürzung des Profils durch die Plattform (Brainpool, CCM) ist
    im Abgleich `abweichend`, kein viertes Ergebnis (`SPEC-251` Nr. 28; der Security Owner entscheidet nach `SPEC-202`
    Nr. 10); `THR-058` führt Stufe und Weg nach
    [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)
    in [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md);
    [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) bleibt unverändert (`Accepted`), allein der Abschnitt
    „Belege“ nennt, dass Nr. 4 „Für Gradle nicht
    erprobt“ durch `belege/0057/p2` überholt ist; es gibt kein `belege/0090`, die Proben liegen bei
    [ADR-0058](../../adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md).
  - **Zweitlesen der Spec-Commits nach dem Review:** `e4078261` und `20b75646` las w1 (Kanalmeldung des Zweitlesers,
    kein Report; beide liegen im Gegenstand des Reviews). `be537861` lasen w1 (Kanalmeldung des Zweitlesers) und der
    Verifier (Abschnitt „Zweitlesen zu `be537861`“ des Reports). `5d4be3a5` las w1 (Kanalmeldung des Zweitlesers,
    ein Satz: kosmetisch, ein Zeilenumbruch sei kurz). `efb0ab7c` (Beleg-READMEs, §6, Roadmap, Anwenderdoku) hat nach
    der Verifikation kein Bericht gelesen; er setzt V-1, V-4 und V-7 um.
  - **Nicht gelaufen:** Kein Stromausfall (P4 bildet ihn nach), keine Last, keine Netztrennung, kein Kafka mit TLS,
    kein JDK 25 für die Clients von `belege/0030`; `MSG-CT` und `SEC-17` laufen mit `wave-006-adapter`. Der Verifier
    startete kein Docker und wiederholte keine Probe: Zahlen sind gegen die abgelegten Ausgaben gelesen, nicht gefahren.
  - **Hingenommen, gilt erst mit der Annahme:** `THR-058` (Verlust bestätigter Ereignisse beim Stromausfall eines
    Knotens und gleichzeitigem Ausfall des anderen Halters) trägt allein
    [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) (`Proposed`);
    Spezifikation und
    Anwenderdoku tragen die Hinnahme vor der Annahme (Vorbehalt in §3). Die erste DoD-Zeile bleibt bis zur Entscheidung
    des Operators offen; entscheidet er anders, sind Spezifikation und Anleitung nachzuziehen. Dasselbe Muster trugen
    slice-008, slice-009, slice-010, slice-018, slice-029 und slice-030.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-007.md) (0 HIGH, 5 MEDIUM, 6 LOW, 5 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-007-verifikation.md) (0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO).
  **Vorbehalt Verifikation:** gleiche Maschine, anderer Kontext (Bauer und Verifier sind w3-Subagenten,
  Baseline-Regelwerk
  `modul-08-agentenrollen.md`); sie hat nichts gefahren außer `make docs-check-host`, `make compose-pin-check` und
  `make environment-check-repo`. **Vorbehalt Closure:** Die Notiz ist von einem Planner geschrieben, der seine eigene
  Notiz nicht reviewt; kein Review hat sie gelesen.
- **Gates:** `make gates` im Closure-Arbeitsbaum (Stand `origin/main` `84cdacd0` mit dem Inhalt dieser Closure): Exit 0;
  `make docs-check-host` grün vor dem Push. **Docs-Slice:** Die Durchstiche (`make durchstich`,
  `make durchstich-keycloak`, `make durchstich-ganzer-weg`) entfallen nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); der Slice ändert allein
  Dateien unter `docs/` und `spec/`.
- **Folge-Slices:** keiner neu. **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig; ein Wert für
  End-Nutzer entsteht erst mit dem Code der Adapter.
- **Risiken aus §6:** (1) Stromausfall nur nachgebildet: weiter offen, Träger
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) und
  `wave-008-release`. (2) `p6`
  flackert: weiter offen, Trigger Wiederholung; Register neu, kein Träger für die Wiederholung. (3) Standardwerkzeuge am
  Rechner: weiter offen, Trigger Ausfall einer Probe oder Entscheid des Architects. (4) Dritter Trigger von
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md):
  weiter offen, Träger Zeile `wave-006-adapter`, die allein `p5` wiederholt. (5) Nicht belegt (Last, Netztrennung,
  Kafka mit TLS, gemeinsamer Stromausfall, JDK 25): weiter offen, Träger-Vorschlag `wave-008-release` und
  `wave-006-adapter`, Trigger Wechsel des Pins `jdk25`. (6) Annahme von
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md): weiter offen, Träger
  die Entscheidung
  des Operators.
- **Berichtigung 2026-12-03** (Entscheide des Architects nach dieser Closure; die Aussagen oben bleiben als Protokoll):
  (2) `p6`: Die Zeile `wave-006-adapter` trägt die dreimalige Wiederholung, falls die Probe flackert. (4)
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md):
  Die Zeile wiederholt je Release P2 bis P5, nicht allein `p5`; der Wortlaut des Triggers in der ADR (`Proposed`)
  ist angeglichen. (5) Last, Netztrennung und gemeinsamer Stromausfall: Träger ist `wave-008-release`.
  (3) Standardwerkzeuge: im Inventar eingetragen. Die Klasse
  [`BEO-ALL/folgepflicht-einer-adr-ohne-traeger`](../observations/BEO-ALL/folgepflicht-einer-adr-ohne-traeger/observation.md)
  trägt mit `evidence/slice-007.md` einen weiteren Beleg; Lese-Schritt: bei der nächsten Closure verkörpern.
  Die benannte Spec-Lücke unten bleibt als Lerneintrag stehen; der Architect hat sie mit diesen Entscheiden
  geschlossen.
- **Die drei Paarungen:** (a) Anker: keiner, denn der Steering-Loop-Eintrag trägt kein Feld `liegt in`; (b) Folge-Slice:
  keiner genannt; (c) Register: Alle genannten Kennungen `BEO-ALL/<slug>` liegen als Verzeichnis im Register, jedes mit
  nicht leerem `evidence/` (je `slice-007.md`).
- **Beobachtungs-Register** (Zähler folgen den Evidence-Dateien; nichts gesetzt): neun vorhandene Klassen mit Beleg, je
  `evidence/slice-007.md`. Acht stehen auf `verkörpert`:
  - [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md) (F-1, F-8)
  - [`BEO-ALL/korrektur-erzeugt-neue-luecke`](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/observation.md)
    (V-2)
  - [`BEO-ALL/kopf-des-plans-hinter-diff-und-dod`](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/observation.md)
    (F-9)
  - [`BEO-ALL/aussage-ueber-den-messumfang-hinaus`](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/observation.md)
    (F-3, F-6 bis F-8, V-3)
  - [`BEO-ALL/werkzeug-eines-skripts-ohne-inventar`](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/observation.md)
    (F-5, V-5)
  - [`BEO-ALL/spec-commit-nach-dem-review`](../observations/BEO-ALL/spec-commit-nach-dem-review/observation.md)
    (`be537861`, `5d4be3a5`, `efb0ab7c`)
  - [`BEO-ALL/abweichung-gedeckt-von-proposed-adr`](../observations/BEO-ALL/abweichung-gedeckt-von-proposed-adr/observation.md)
    (`THR-058`, wie slice-030)
  - [BEO-ALL/uebergebener-befund-ohne-traeger](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/observation.md)
    (F-16, V-4; `verkörpert`)
  Eine steht auf `offen` (mit diesem Slice 3×):
  - [`BEO-ALL/messung-unter-fremdlast`](../observations/BEO-ALL/messung-unter-fremdlast/observation.md) (V-6)
  Neu, Stand `offen` (1×):
  - [`BEO-ALL/probe-bricht-ab-beleg-ist-der-zweite-lauf`](../observations/BEO-ALL/probe-bricht-ab-beleg-ist-der-zweite-lauf/observation.md)
  Geprüft, ohne Beleg: [`BEO-ALL/dod-sagt-ungebautes-zu`](../observations/BEO-ALL/dod-sagt-ungebautes-zu/observation.md)
  (jede DoD-Zeile gegen „Benannt statt gebaut“ gelesen; die Prüfungen
  `MSG-CT` und `SEC-17` stehen in der ersten Zeile ausdrücklich als nicht gefahren, nicht als gebaut).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine Probe, die
  ohne Meldung abbricht und im zweiten Lauf durchläuft, legt beide Läufe ab oder nennt den Abbruch im README, bevor
  eine Spezifikation sich auf sie stützt (V-1; `p3` legt `ausgabe-lauf1.txt` ab, `p6` tat es nicht); eine Probe, die
  neben einer anderen Last läuft, nennt es mit ihrer Ausgabe (V-6). `messung-unter-fremdlast` erreicht mit diesem Slice
  3× und ist nicht verkörpert; der Lese-Schritt gehört zur nächsten Welle-Closure
  (Baseline-Regelwerk `modul-06-roadmap.md`), Anker dann `seit slice-007`.
  Verkörpert wurde mit diesem Slice nichts; keine Datei einer Regel. **Benannte Spec-Lücke:** Die Wiederholung der
  Proben je Release hat einen Träger nur für `p5`; die Trigger von
  [ADR-0090](../../adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) zielen auf P2 bis P4,
  und für `p6` gibt es keinen
  (§6 Nr. 2 und Nr. 4). Ob die Roadmap-Zeile `wave-006-adapter` um P4 und die dreimalige Wiederholung von `p6` wächst,
  entscheidet der Architect.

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
