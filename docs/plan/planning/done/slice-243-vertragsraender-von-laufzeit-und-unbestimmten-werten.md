# Slice slice-243: Vertragsränder von Laufzeit und unbestimmten Werten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-403` · `SPEC-456` · `SPEC-238` · `SPEC-428` · `SPEC-299` · `SPEC-441`

**Verantwortlich:** Codex (Implementer, Zweig `slice-243`)

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fälle von `BusinessLogicRuntime` und `UndeterminedValuePort` belegen die Form und Reihenfolge ihrer
Antworten sowie die fachlichen Unterschiede bei gleichzeitig möglichen Abweisungen. Die bestehenden öffentlichen
Portsignaturen führen die Fälle.

**Übernimmt:** G-171-3, G-171-4, G-171-6, G-196-1 und G-196-2 aus `slice-198` sowie die Anteile dieser Ports an
G-171-5 und G-171-8. Die Entscheidung steht in `f2d662f4`. `SPEC-428` Nr. 2 a) und b) tragen G-196-2 bereits.

- `SPEC-456` ordnet Berechtigung vor Versions- und Existenzaussagen, unterscheidet eine ungültige Versionskennung
  und einen nie aktivierten Stand und bindet Trace und Wirkungen an die signierte Paketliste. `validate` liefert
  leere `decisions`, eine Auswertung ohne Simulation leere `rejections`.
- `SPEC-238` bindet die Adressverwendung `OTHER` vor die Indexprüfung. `SPEC-428` setzt `NOT_INITIALIZED` vor
  die Mandantenprüfung. Kombinierte Aufrufe und Einzelkontrollen beobachten beide Ränder.
- `SPEC-403` legt die Reihenfolge der UUID und des Attributnamens, die beiden Pflichtteile des Cursors und die
  getrennten Rechte für Vorschau und Bestätigung fest. Das produktive Audit trägt den bestätigenden Principal
  nach SPEC-123.
- `SPEC-299` Nr. 7 führt `BLR-SC-nn` und `UVP-SC-nn`. Das Orakel von `OWN-ADAPTER-02` bindet eine
  eingespielte Verletzung an genau die Szenarien, die diese Zusage prüfen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Freigabeschlüssel und Betreiberbindung verbleiben in `slice-198`.
- `previewDigest` und `schemaViolations` für die Lücken G-9 und G-10 trägt `slice-173`.
- Die Regelauswertung, Audit-Erzeugung und produktive Laufzeit trägt `wave-004-kern`.
- Das isolierte Beispielprojekt von `OWN-ADAPTER-02` entsteht mit `slice-147`; hier steht das Orakel.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `BLR-SC` prüft die beobachtbare Trace-Form sowie die Fehlerreihenfolge aus §1 mit Einzelkontrollen und
      Gegenproben. Die vorhandenen Szenariokennungen und die Katalog-Zuordnung bleiben eindeutig.
- [x] `UVP-SC` belegt Sortierung, Cursor und Bestätigungsrechte. Unbeobachtbare Felder tragen Teil-Vermerk,
      Träger und Auslöser. Die Sensor-Doku folgt der aktualisierten Fallbindung.

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben. Wenn keine Beobachtung angefallen ist, steht das in §7.

- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure getragen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing` · Runtime- und Undetermined-Szenarien | update | Trace, Kontext, Cursor und Bestätigung nach SPEC-456/238/428/403 |
| `blf-testing` · `MemoryRuntime`, `MemoryUndeterminedValues` | update | Spec-Form im Speicheradapter und isoliert eingespielte Abweichungen |
| `blf-testing` · Speicheradapter, Kataloge und Erwartungsmengen | update | Gegenproben zu den jeweils beobachtbaren Zusagen |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Fallbindung und nachweisbare Grenzen |
| `stempel/` | update | schreibt der Lauf der betroffenen Einheit |

### Prüforakel und Grenzen

| Fall | Kontrollaufbau | Gegenprobe |
|---|---|---|
| `BLR-SC-01/02` | Vier Operationen mit passendem, fehlendem und abweichendem Mandanten, vor `READY` und kontrolliert danach | Mandantenprüfung vor Initialisierungsprüfung, fehlende Initialisierungsprüfung |
| `BLR-SC-03/04` | Die Paketliste führt `d1` vor `a1`. Beide Listen behalten die Paketfolge; der frühere Stand hat ein eigenes Orakel. | Regelkennungen oder Wirkungen sortiert; formungültige Kennung wie nie aktivierte behandelt |
| `BLR-SC-05/08` | Vorhandene und fehlende Kennungen bei objektgebundener und uneingeschränkter Leseberechtigung, mit richtiger oder unpassender Schemaversion | Versionsprüfung vor Berechtigung; Existenzaussage vor Berechtigung oder Schemaversion; Auskunft bei bloß objektgebundener Erlaubnis |
| `BLR-SC-06/07` | Gespeichertes Objekt mit zutreffender Abweisungsregel einmal ohne und einmal mit Simulation; `validate` bei zutreffender Entscheidungsregel und in den übrigen Validierungspfaden | Abweisungen bei Auswertung ohne Simulation, Entscheidungen in `validate` |
| `BLR-SC-12` | `NOTE` ist lesbar und hat keinen Index; `OTHER` und fehlendes Leserecht werden einzeln und kombiniert gestellt | Indexprüfung vor `addressUse` |
| `UVP-SC-01/02` | UUID mit Vorzeichenbit in beiden Hälften, Attributnamen in UTF-8-Folge über Seitengrenzen; zulässige und fehlerhafte Cursorteile | Vorzeichenvergleich; Case-Folding; Java-Kurzform der UUID und ungeprüfte Attributform |
| `UVP-SC-03/06/08/09` | Sichtbare Seite mit verborgener Restmenge; fehlender Mandant; Vorschau und Bestätigung mit getrennten Principals und Aktionen | fehlender Kontext durchgelassen, Cursor auf verborgenen Rest, Bestätigung verlangt zusätzlich Read-Aktion |

`OWN-ADAPTER-02` übernimmt für `slice-147` das Orakel von `BLR-SC-06`: Ein Adapter gibt bei der Auswertung ohne
Simulation die Abweisungen des gespeicherten `FLAG=true` zurück. Die Ergebnisabweichung färbt genau `BLR-SC-06`.
Das isolierte Beispielprojekt und sein Beleg bleiben Lieferpunkte von `slice-147`.

`RuntimeTypeReadFixture` kann für `BLR-SC-08` die uneingeschränkte Typentscheidung stellen. Der bisherige Aufbau
prüft die Abweisungen bei objektbezogener Erlaubnis und meldet die unbeobachtete `ALL_OF_TYPE`-Variante als
Teil-Vermerk. Die Risikoausgänge zu Existenzaussage und JDK-Gegenproben folgen in §7.

Die UVP-Fixture stellt den fehlenden Mandanten und die getrennten Aktionen sichtbar. `READY`, weitere
Mandantenzustände, einzeln beobachtbare Policy-Entscheide für Objekt und Attribut sowie der Audit-Akteur aus
SPEC-403 Nr. 4 bleiben bei der produktiven Anbindung von `UndeterminedValuePort` in `wave-004-kern`. Auslöser
ist die Ausführung der Bestätigungs- und Auditpfade; das bestehende Testkit vergleicht Attribut und Regelstand.
Die wirksamen Grenzen stehen im Vertragsbericht. Die drei Durchstiche werden am festen Code-Commit separat belegt.

**Gelesen wurden:** `SPEC-025`, `SPEC-126`, `SPEC-253`, `SPEC-262`, `SPEC-300`, `SPEC-463` und `SPEC-123`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `f2d662f4` ist auf `main`, `slice-171`, `slice-173` und `slice-196`
liegen in `done/`. Sobald ein laufender Slice dieselben Testkit-Dateien berührt, wird erst sein Lauf abgeschlossen.
Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen:**

- `in-progress` → `next`: Ein Fall verlangt eine weitere Portfamilie.
- `in-progress` → `open`: Eine der Festlegungen aus §1 wird wieder geöffnet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, unabhängige Prüfung und grüne Laufbelege liegen vor, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Reihenfolge zweier Regeln und ihrer Wirkungen unterscheidet sich von der alphabetischen Folge. Die
  Cursor-Prüfung variiert UUID und Attributname getrennt — **Ausgang:** entfallen.
- Der Bestätigungsfall beobachtet Portwirkung und Regelstand. Den produktiven Audit-Akteur, Initialisierung,
  weitere Mandantenzustände und getrennte Policy-Leserechte prüft der Anschluss in `wave-004-kern`
  — **Ausgang:** weiter offen für den angewiesenen produktiven Nachweis.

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

- **Was hat funktioniert:** Die Laufzeitfälle unterscheiden Initialisierung, Berechtigung und Fehlerreihenfolge.
  Signierte Paketfolge, geordnete Wirkungen und Rejections werden getrennt beobachtet. Die UVP-Fälle prüfen
  UUID- und Attributordnung, Cursor und Bestätigungsrechte mit getrennten Principals.
- **Was ging anders als geplant:** Die Nachschau trennte lesbare Objekte von uneingeschränktem Typrecht auch bei
  unbekannter Kennung. `RuntimeTypeReadFixture` stellt das uneingeschränkte Recht für diesen Prüfpfad bereit.
  Dieselbe nur zur Bestätigung berechtigte Person führt Erstaufruf und Wiederholung aus. Der Fall am unbekannten
  Paket variiert allein die Syntax der Versionskennung.
- **Belege:** `make gates` hatte auf `81b8dd78` Exit 0 und 556 grüne Vertragsfälle. Je JDK liefen
  4228 Tests im BLF-Testkit. Die drei Durchstiche hatten auf dem Vorgänger `3978ffbc` Exit 0 mit 73, 13
  und einem Test. Seit dem Durchstichstand änderten sich die Sollzuordnung einer Gegenprobe in
  `DrivingViolationTest.kt` und die Zeilenumbrüche in `docs/developer/bauen-und-testen.md`. Laufzeit-, Build- und
  Durchstichquellen sind auf beiden Ständen gleich.
  [Review](../../../reviews/2026-12-08-slice-243-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-243-code-review-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-243-verifikation.md).
- **Steering-Loop-Eintrag:** Die Existenzmaske braucht getrennte Objekt- und Typrechte. Eine Wiederholungsprobe
  behält den handelnden Principal und die geprüfte Rechteausstattung bei.
- **Beobachtungs-Register:** Beleg in `BEO-ALL/pruefumfang-kleiner-als-die-zusage` zur Existenzaussage und
  zum Wiederholungsrecht.
- **Folge-Slices:** `slice-147` führt `OWN-ADAPTER-02` über einen eigenen Verbraucher aus. Die eingespielte
  Abweichung gibt bei gespeichertem FLAG und ausgeschalteter Simulation echte Rejections aus. Die erwartete
  fehlschlagende Kennung ist `BLR-SC-06`. Für die Existenzaussage steht `RuntimeTypeReadFixture` zur Verfügung.
- **Risiken aus §6:** Die Roadmap-Zeile zu `wave-004-kern` führt den realen Nachweis am produktiven UVP-Anschluss.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` trägt den
Abgleich der kombinierten Fehlerfälle mit der Prioritätsregel. `BEO-ALL/spec-luecke-ohne-traeger` trägt den
benannten Anschluss an die produktive Laufzeit.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
