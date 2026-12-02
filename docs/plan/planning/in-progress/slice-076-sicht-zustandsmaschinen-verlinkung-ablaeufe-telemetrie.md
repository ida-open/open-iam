# Slice slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie: Zustandsmaschinen, Abläufe, Telemetrie

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
[LH-RB-03](../../../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp).

**Berührte Spec-Stellen:** `SPEC-004`, `SPEC-005`, `SPEC-026`, `SPEC-119`, `SPEC-124`, `SPEC-239`, `SPEC-279`,
`SPEC-454`, `SPEC-455`, `SPEC-462`, `SPEC-486`, `SPEC-491`, `SPEC-492`, `SPEC-531`; `ARC-003`, `ARC-004`, `ARC-043`,
`ARC-057`, `ARC-058`, die Stellen der Sicht zur Pseudonymisierung und die Sequenzdiagramme der Sicht.

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-076`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt die Zustandsmaschinen der Neuberechnung, der Prozesse und der Rückführung, den Ablauf der
Zustellung ohne Messaging-Adapter, die Hintergrundarbeit und den Weg der Telemetrie als Diagramme und verweist auf die
Abschnitte, die sie festlegen; für die übrigen Abläufe der Spezifikation steht fest, welche ein Sequenzdiagramm haben.

**Übernimmt:** `slice-024`, `slice-025`, `slice-026`, `slice-027`. Den Gegenstand von `slice-025`, die Verlinkung der
Kennungen, gibt dieser Slice an `slice-077-sicht-verlinkung-der-kennungen` weiter (§3, Herkunft der Liefer-Punkte).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` — die Sicht ist abgeleitet.
- Das Verwerfen von Neuberechnungsaufträgen — Gegenstand von `slice-020`.
- Zustandsmaschinen über die in §2 genannten hinaus — kein Träger; ein Review-Befund legt dafür einen eigenen Slice an.
- Die Verlinkung der `SPEC-*`- und `ARC-*`-Nennungen der Sicht — Gegenstand von
  `slice-077-sicht-verlinkung-der-kennungen`; sie läuft nach den Diagrammen dieses Slice. Die Diagramme nennen ihre
  Abschnitte als Kennung ohne Link.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Zustandsmaschinen.** Die Sicht führt
  - a) **Auftragsarten:** Zustandsdiagramme beider Auftragsarten, an `ARC-003` nach `SPEC-004` und an `ARC-043` nach
    `SPEC-119` Nr. 3;
  - b) **Prozessinstanz:** an `ARC-004` ein Zustandsdiagramm der Prozessinstanz und ein Ablaufdiagramm für Start, Warten
    und Wecken, mit Verweis auf `SPEC-005`, `SPEC-124`, `SPEC-454` und `SPEC-491`;
  - c) **Rückführung:** ein Zustandsdiagramm der Rückführung, das mit `SPEC-239` übereinstimmt.
- [x] **Abläufe.** Die Sicht führt
  - a) **Zustellung:** ein Sequenzdiagramm der Zustellung ohne Messaging-Adapter nach `SPEC-492`, mit beiden
    Hintergrundarbeiten und dem Broker-Merkmal; die Diagramme zur Outbox nennen `SPEC-026`;
  - b) **Hintergrundarbeit:** ein Diagramm nach `SPEC-486`: welcher Worker oder Adapter welche Arbeit auslöst;
  - c) **Abgleich:** in §3 steht jede Zustandsmaschine und jeder Ablauf der Spezifikation gegen die Diagramme der
    Sicht; jede Lücke ist geschlossen oder führt einen Slice in `open/`.
- [x] **Telemetrie.** Ein Diagramm an `ARC-058` zeigt den Weg der Telemetrie vom Kern über den Observability-Port und
  den OTLP-Adapter zum Collector nach `SPEC-455`, auch ohne gebundenen Adapter.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/` — entfällt in der Sache: Die Sicht liegt in `spec/`, keine Anwenderdoku berührt (§3).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/architecture.md` | update | Zustands-, Ablauf-, Sequenz- und Telemetrie-Diagramme samt Verweisen |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Reihenfolge: zuerst der Abgleich (Abläufe, Abgleich), dann die Diagramme. Die Verlinkung folgt als `slice-077`, erst
  wenn dieser Slice in `done/` liegt: Sie erfasst die neuen Diagramme und ihre Verweise in einem Lauf.
  Kennungen in Diagrammen tragen keine Links; die Diagramme der Folge-Slices `slice-088` bis `slice-093` ändern diese
  Verlinkung daher nicht.
  `slice-088` bis `slice-092` starten nach `slice-077` und verlinken die Prosa unter ihren Diagrammen in der dort
  gesetzten Form, `slice-093` ändert in der Sicht nur Diagrammzeilen.
- Vor den Diagrammen steht in diesem Abschnitt ein vollständiger Abgleich: jede Zustandsmaschine der Spezifikation
  gegen die Diagramme der Sicht, auch die nicht in der Schreibweise `A → B` beschriebenen; dazu jeder Ablauf der
  Spezifikation gegen die Sequenzdiagramme der Sicht.
- Der Dateiname behält „verlinkung“: Die vier übernommenen Pläne und die Closure-Notiz von
  `wave-001-geruest-und-gates` nennen den Slice über ihn.

**Abgleich der Spezifikation gegen die Sicht** (Stand vor den Diagrammen). Gesucht wurde in `spec/specification.md` nach
Zustandsmengen (`state`, `status`, „geschlossene Menge“), Übergangstabellen und `→`, nach Abschnitten „Ablauf“ und nach
Workern; die Sicht wurde nach Zustands-, Sequenz- und Flussdiagrammen gelesen. Ergebnis je Zeile: *gedeckt*,
*geschlossen* (durch ein Diagramm dieses Slice) oder ein Slice in `open/`.

Zustandsmaschinen:

| Nr | Gegenstand | Festlegung | Sicht vorher | Ergebnis |
|---|---|---|---|---|
| Z1 | Neuberechnungsauftrag | `SPEC-004` | kein Diagramm | geschlossen: Diagramm an `ARC-003`; der Anfangszustand steht nicht in der Spezifikation → `slice-093` |
| Z2 | Provisionierungsauftrag | `SPEC-119` Nr. 3 | `ARC-043` nur Prosa, die Sequenz zeigt vier Ausgänge | geschlossen: Diagramm an `ARC-043` |
| Z3 | Prozessinstanz | `SPEC-124`, `SPEC-005` Nr. 4 | kein Diagramm | geschlossen: Diagramm an `ARC-004`; Anfangszustand → `slice-093` |
| Z4 | Freigabe der Rückführung | `SPEC-239` Nr. 3 | Sequenz mit Ereignissen, ohne Zustände | geschlossen: Diagramm an `ARC-061`; Anfangszustand → `slice-093` |
| Z5 | Lebenszyklus der Identität | `SPEC-224` Nr. 3 | Zustandsdiagramm an `ARC-059` | gedeckt; die Reaktivierung nach `PLANNED` steht im Satz darunter |
| Z6 | Zugriffsanfrage | `SPEC-310` Nr. 2 | Zustandsdiagramm an `ARC-077` | gedeckt bis auf die Kante `APPROVAL_LAPSED` aus `REQUESTED` → `slice-090` |
| Z7 | Initialisierung | `SPEC-428` | Zustandsdiagramm an `ARC-103` | gedeckt |
| Z8 | Mandant | `SPEC-301` Nr. 1 und Nr. 2 | Sicht verweist auf die Spezifikation, kein Diagramm | `slice-088` |
| Z9 | Regelpaket | `SPEC-027`, `SPEC-008` | kein Diagramm | `slice-088` |
| Z10 | Öffnung des Startzustands | `SPEC-347` Nr. 2 d) | kein Diagramm | `slice-088` |
| Z11 | Freigaben: Rollen (`SPEC-308` Nr. 2), Angebote (`SPEC-423`), Abbildung (`SPEC-408`), Quelle (`SPEC-356`), Zuordnung (`SPEC-346` Nr. 5) | je eine Tabelle der Übergänge | kein Diagramm | `slice-089` |
| Z12 | Zuweisung (`SPEC-309` Nr. 2), Zugriff (`SPEC-424`), Ausnahme (`SPEC-311`), Kampagne (`SPEC-312`), Vertretung (`SPEC-412`) | je eine Zustandsmenge mit Übergängen | kein Diagramm | `slice-090` |
| Z13 | Läufe: Quelle (`SPEC-359`), Bestandsaufnahme (`SPEC-363`), Neuableitung (`SPEC-408`), Pseudonymisierung (`SPEC-241`) | je eine Zustandsmenge | kein Diagramm | `slice-091` |

Abläufe:

| Nr | Gegenstand | Festlegung | Sicht vorher | Ergebnis |
|---|---|---|---|---|
| A1 | Ändernder Aufruf | `SPEC-440` Nr. 5 | Sequenz „Objekt aktualisieren“ | gedeckt; die Sequenz nennt `SPEC-026` nicht → ergänzt |
| A2 | Neuberechnung mit Messaging-Adapter | `SPEC-026` | Sequenz „Berechnung“ | gedeckt |
| A3 | Auftrag im Commit ohne Messaging-Adapter | `SPEC-026` | Sequenz „Betrieb in einer JVM“ | gedeckt; `SPEC-026` ergänzt |
| A4 | Versand und Empfang mit Messaging-Adapter | `SPEC-429` | Sequenz an `ARC-104` | gedeckt; `SPEC-026` ergänzt |
| A5 | Zustellung ohne Messaging-Adapter | `SPEC-492` | nur Datenflussbilder | geschlossen: Sequenzdiagramm |
| A6 | Hintergrundarbeit der Worker | `SPEC-486`, `SPEC-531`, `SPEC-279` Nr. 2 | kein Diagramm | geschlossen: Diagramm an `ARC-008` |
| A7 | Prozess: Start, Warten, Wecken | `SPEC-454`, `SPEC-462` Nr. 6, `SPEC-005` Nr. 3 | kein Diagramm | geschlossen: Sequenzdiagramm an `ARC-004` |
| A8 | Weg der Telemetrie | `SPEC-455` | Komponentenbild nennt den Collector | geschlossen: Diagramm an `ARC-058` |
| A9 | Provisionierung | `SPEC-094`, `SPEC-119` | Sequenz „Provisionierung“ | gedeckt |
| A10 | Initialisierung und Restore | `SPEC-428` Nr. 3, `SPEC-222` Nr. 5 | Sequenz an `ARC-103`, Schritte d) bis g) | gedeckt |
| A11 | Rückführung | `SPEC-239` | Sequenz an `ARC-061` | gedeckt |
| A12 | Zugriffsanfrage und Bestellkatalog | `SPEC-310`, `SPEC-413`, `SPEC-425` | zwei Sequenzen | gedeckt |
| A13 | Zuordnung der Principals | `SPEC-346` | Sequenz an `ARC-089` | gedeckt |
| A14 | Lauf einer führenden Quelle | `SPEC-356`, `SPEC-359`, `SPEC-360` | Sequenz an `ARC-093` | gedeckt |
| A15 | Zielkonfiguration und Neuableitung | `SPEC-408` | Sequenz an `ARC-096` | gedeckt |
| A16 | Mandantenverwaltung und Löschlauf | `SPEC-301` | zwei Sequenzen an `ARC-073` | gedeckt |
| A17 | Aktivierung eines Regelpakets mit Abbruch und Aktivierungsauftrag | `SPEC-041`, `SPEC-005` Nr. 4 | kein Diagramm | `slice-092` |
| A18 | Prüfpunkt der Audit-Kette | `SPEC-222` Nr. 3 | kein Diagramm | `slice-092` |
| A19 | Schlüsselwechsel der Pseudonymisierung | `SPEC-236` Nr. 4, `SPEC-241` | kein Diagramm | `slice-092` |
| A20 | Lauf der Bestandsaufnahme | `SPEC-363` | die Sequenz an `ARC-096` zeigt die Zielkonfiguration | `slice-092` |
| A21 | Rezertifizierung | `SPEC-312` | kein Diagramm | `slice-092` |
| A22 | Drift-Behandlung mit `DRIFT_POLICY` | `SPEC-119` Nr. 3, `SPEC-182`, `SPEC-531` | nur die Kante `DRIFT_CHECK` im Worker-Bild | Lücke → `slice-105` |
| A23 | Entscheidung über quarantänierte Aufträge: Wiederaufnahme, Verwerfen, Neustellen | `SPEC-119` Nr. 3 e) und f), `SPEC-219` | Zustandsdiagramme und Prosa an `ARC-003` und `ARC-043`, keine Sequenz | Lücke → `slice-105` |

A22 und A23 trägt `slice-105-sicht-ablaeufe-drift-und-quarantaene` in `open/`; `slice-092` ist mit drei Liefer-Punkten
voll.

Die sechs neuen Slices tragen die Nummern 088 bis 093: `slice-088` Zustände von Installation und Katalog, `slice-089`
Zustände der Freigaben, `slice-090` Zustände der Governance, `slice-091` Zustände der Läufe, `slice-092` Abläufe ohne
Sequenzdiagramm, `slice-093` Anfangszustände in der Spezifikation.

**Herkunft der Liefer-Punkte** — jede Zeile der Definition of Done der vier übernommenen Slices geht in den Punkt, den
die dritte Spalte nennt; nichts fällt weg. Die Punkte der DoD heißen nach ihrem Fett-Titel und dem Kurzbezeichner.

| Übernommen von | Liefer-Punkt dort | Hier |
|---|---|---|
| `slice-024` | Zustandsdiagramme beider Auftragsarten (`ARC-003`, `ARC-043`) | Zustandsmaschinen · Auftragsarten |
| `slice-024` | `ARC-004`: Prozessinstanz und Ablauf Start, Warten, Wecken | Zustandsmaschinen · Prozessinstanz |
| `slice-024` | Zustandsdiagramm der Rückführung | Zustandsmaschinen · Rückführung |
| `slice-026` | Sequenzdiagramm der Zustellung ohne Messaging-Adapter, Outbox nennt `SPEC-026` | Abläufe · Zustellung |
| `slice-026` | Diagramm der Hintergrundarbeit nach `SPEC-486` | Abläufe · Hintergrundarbeit |
| `slice-026` | Abgleich der Abläufe gegen die Sequenzdiagramme (mit dem aus `slice-024`) | Abläufe · Abgleich |
| `slice-027` | Diagramm an `ARC-058` nach `SPEC-455` | Telemetrie |
| `slice-025` | Links der `SPEC-*`-Nennungen und unter den Diagrammen | `slice-077` · Spezifikations-Kennungen |
| `slice-025` | Sprungmarken und Links der `ARC-*`-Kennungen | `slice-077` · Sicht-Kennungen |
| `slice-025` | Das Doku-Gate erzwingt beides, oder die Notiz begründet | `slice-077` · Auflösung der Links |

Die übrigen Zeilen der DoD der vier Geber sind weder Liefer-Punkt noch Closure-Pflicht; sie stehen hier wie dort:

| Zeile in den vier Gebern | Einordnung hier |
|---|---|
| `make gates` grün | Gate-Lauf, zählt nicht mit; steht unverändert in §2 |
| Review durchgeführt | Pflicht des Nehmers; der Bericht zur Übernahme prüft den Plan, nicht die Lieferung |
| Doku-Update in `docs/user/` | Die Sicht liegt in `spec/`; die Closure hakt die Zeile mit diesem Grund ab |

Das Risiko der Verlinkung (Zeilenlängen-Gate zählt Linkziele) gehört zu `slice-025` und steht jetzt in §6 von
`slice-077-sicht-verlinkung-der-kennungen`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/` (erfüllt), oder der Nutzer zieht den Slice
vor; die Reihenfolge unter den wellenlosen Folge-Slices steht im Drift-Log der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Abgleich findet weitere fehlende Diagramme oder mehr
  Lücken, als ein Slice trägt; ein Diagramm verlangt Änderungen an der Spezifikation; der Diff ist nicht in *einer*
  Review-Sitzung prüfbar. Der Schnitt dann nach Lieferwert: Zustandsmaschinen, Abläufe und Telemetrie je ein Slice.
- `in-progress` → `open` (blockiert — Carveout?): Ein Abschnitt widerspricht sich zu einem Zustand, Übergang oder
  Ablauf; `SPEC-455` widerspricht der Sicht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Diagramme veralten, wenn sich die Zustände in der Spezifikation ändern. — **Ausgang:** bei Closure.
- Die Diagramme veralten, wenn sich Abläufe in der Spezifikation ändern. — **Ausgang:** bei Closure.
- Das Diagramm der Telemetrie veraltet mit dem Port. — **Ausgang:** bei Closure.
- Der Abgleich findet Zustandsmaschinen über Zustandsmengen, Übergangstabellen und `→`; eine Maschine ohne eine dieser
  Formen fehlt in ihm. — **Ausgang:** bei Closure.
- Der Slice trägt sieben Zusagen aus drei Slices in drei Liefer-Punkten und rund acht neue Diagramme; die Zählung der
  Größenregel zeigt weniger, als ein Lauf zu prüfen hat. Es ist eine Datei, aber ein großer Diff. — **Ausgang:** bei
  Closure; die Rückführung in §4 benennt den Schnitt.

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

- **Was hat funktioniert:** Der vollständige Abgleich vor den Diagrammen (§3, 13 Zustands- und 23 Ablauf-Zeilen) trug
  den Bau: Jede Lücke bekam einen Träger in `open/`, bevor ein Diagramm entstand. Die Tabelle *Herkunft der
  Liefer-Punkte* hielt die zehn Zeilen der vier Geber; die Verifikation fand keinen Verlust. Das Review (w3)
  prüfte die Diagramme gegen die Spezifikation; die Verifikation (w2) zählte die Kanten in beiden Richtungen und fand
  in den acht neuen Diagrammen weder eine erfundene noch eine fehlende Kante. `make gates` lief auf `18ebb30` grün.
- **Was ging anders als geplant:** (1) Das Review fand zwei MEDIUM an der Grenze von Sicht und Spezifikation: die Kante
  `QUARANTINED → DISCARDED` stand schmaler als `SPEC-119` Nr. 3 (F-1, in der Sicht geschlossen), und die Spezifikation
  lässt offen, ob ein vorgemerktes Ereignis eine wartende Instanz ohne Prozess-Adapter früher fällig macht (F-2,
  Träger `slice-093`). (2) Der Abgleich war nicht vollständig: Drift-Behandlung und Entscheidung über quarantänierte
  Aufträge fehlten (F-3, A22 und A23, Träger `slice-105`). (3) Kopf des Plans und `slice-090` hinkten Diff und DoD
  hinterher (F-4, F-5), und die Begründung der Reihenfolge galt nach dem Anlegen der Folge-Slices nicht mehr (F-6);
  alle drei sind im Stand nachgezogen. (4) Der Umschnitt aus vier Gebern ließ einen Verweis auf `slice-015` stehen,
  den kein Slice mehr trug (F-3 des Berichts zum Umschnitt). (5) Die Verifikation zählt 23 statt 21 Ablauf-Zeilen (V-4):
  Das Review zählte vor dem Nachzug.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücken, ohne Sensor; jede trägt ihre `LH-*`-Kennung und, wo es ihn gibt,
  ihren Träger.
  1. Mermaid-Blöcke der Sicht rendert weder ein Gate noch ein Lauf; Review (I-2) und Verifikation (V-1) prüften die
     Syntax von Hand auf Klammern, Anführungszeichen und `end`-Paare. Zusage (Architektur-Review und
     Architektur-Gate):
     [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln);
     kein Träger, solange der Betrieb ohne Netz und ohne Renderer läuft.
  2. Ob ein Diagramm der Sicht die Spezifikation deckt, hält allein das Review; kein Gate liest Zustände oder Kanten
     (F-1). Zusage:
     [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln);
     Träger der Prüfung ist der Reviewer nach `MR-005`.
  3. Offene Frage der Spezifikation: Ob ein vorgemerktes Ereignis die Instanz ohne Prozess-Adapter vor `nextRunAt`
     fällig macht, legt sie nicht fest; die Sicht nennt die Frage in einem Satz unter dem Diagramm an `ARC-004` (V-2).
     Zusage:
     [LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen)
     und
     [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse);
     Träger `slice-093`, dessen DoD den Satz nach der Festlegung entfernt.
  4. `slice-088` bis `slice-093` und `slice-105` tragen die übrigen Lücken des Abgleichs (Z6, Z8 bis Z13, A17 bis
     A23); ihre Zusagen stehen im Bezug dieser Slices.

  Geschärfte Regel für künftige Pläne mit „jeder X der Spezifikation“: Der Abgleich nennt seine Suchform und wird nach
  jedem Nachzug neu gezählt. Das Register führt sie, noch nicht verkörpert, als
  [`BEO-ALL/abgleich-ohne-vollstaendigkeit`](../observations/BEO-ALL/abgleich-ohne-vollstaendigkeit/observation.md)
  (1×).
- **Beobachtungs-Register (`../observations/`):** weitere `evidence/slice-076.md` in
  [`BEO-ALL/umschnitt-verliert-entschiedenes`](../observations/BEO-ALL/umschnitt-verliert-entschiedenes/observation.md)
  (jetzt 2×; Ergebnis, das §8 ankündigt: keine Zeile der DoD ging verloren, aber ein Verweis auf `slice-015`
  blieb ohne Träger). Neue Verzeichnisse
  [`BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`](../observations/BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation/observation.md),
  [`BEO-ALL/abgleich-ohne-vollstaendigkeit`](../observations/BEO-ALL/abgleich-ohne-vollstaendigkeit/observation.md),
  [`BEO-ALL/kopf-des-plans-hinter-diff-und-dod`](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/observation.md)
  und
  [`BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt`](../observations/BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt/observation.md).
  Kein Zähler gesetzt; keine Klasse erreicht mit diesem Slice 3×, ein Lese-Schritt entfällt.
- **Folge-Slices:** `slice-077-sicht-verlinkung-der-kennungen` (Verlinkung, Gegenstand von `slice-025`),
  `slice-088` bis `slice-093` und `slice-105-sicht-ablaeufe-drift-und-quarantaene`, alle in `open/`; jeder trägt
  Zeilen der Spalte „Ergebnis“ in §3. Die vier Geber `slice-024` bis `slice-027` liegen in
  `done/` und tragen ihre Zeile `Gegenstand:` mit Verweis auf diesen Slice; geprüft in der Verifikation.
- **Risiken aus §6:** (1) Diagramme veralten mit den Zuständen: weiter offen, Träger
  [`BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`](../observations/BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation/observation.md);
  `slice-093` ändert drei Zustandsdiagramme nach der Festlegung der Anfangszustände.
  (2) Diagramme veralten mit den Abläufen: weiter offen, dasselbe Verzeichnis.
  (3) Das Diagramm der Telemetrie veraltet mit dem Port: weiter offen, dasselbe Verzeichnis.
  (4) Der Abgleich übersieht Maschinen ohne Zustandsmenge, Tabelle oder `→`: eingetreten bei den Abläufen (F-3),
  geschlossen mit A22 und A23, Folge-Slice `slice-105`; die Zustandsseite zeigte keinen Fall.
  (5) Größe von sieben Zusagen und rund acht Diagrammen: entfallen — zwei getrennte Läufe (Review, Verifikation)
  prüften jedes Diagramm gegen die Spezifikation, kein Befund betrifft die Größe, die Rückführung aus §4 trat nicht
  ein.
- **Abweichung von §5:** keine. Review konform nach Nachzug der Befunde F-1 bis F-6, Verifikation ohne HIGH, MEDIUM
  und LOW, `make gates` grün; Befund V-2 gilt bis `slice-093`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Treffer `BEO-ALL/umschnitt-verliert-entschiedenes` (1×): Dieser
Slice entsteht durch einen Umschnitt und gibt einen Teil davon weiter. Die Tabelle *Herkunft der Liefer-Punkte* in §3
führt je übernommene Zeile der Definition of Done ihren Platz, auch den Weg an `slice-077`; ein Verlust zeigt sich dort.
Das Review des Umschnitts fand einen Verweis, den er nicht nachzog (F-3 in
`docs/reviews/2026-12-02-umschnitt-sicht-slices.md`). Die Closure trägt das Ergebnis ins Register ein.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
