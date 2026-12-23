# Slice slice-708: Objektbefehle, Wiederholung und Audit-Ausfall im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)
(Fitness Function, Zeile „E2E“)

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-031`, `E2E-033`, `E2E-034`) · `SPEC-440` Nr. 2 und Nr. 4 d) · `SPEC-442` —
gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `E2E-031`, `E2E-033` und `E2E-034` laufen vollständig mit PostgreSQL in der Basiskomposition. Die Teilfälle,
die heute kein Test zeigt, kommen hinzu.

**Warum ein eigener Slice:** Die drei Szenarien haben die meisten Teilfälle; mit
[slice-707](slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) zusammen wäre es für ein Review zu viel.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein Umbau vorhandener Fälle — sie belegen ihre Teilfälle schon und bekommen allein das Tag.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Objekte und Relationen:** `E2E-031` läuft vollständig in zwei Mandanten (O1 bis O8).
- [ ] **Abweisung mit Audit:** `E2E-033` läuft vollständig (A1 bis A5).
- [ ] **`commandId`:** `E2E-034` läuft vollständig (C1 bis C5).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (drei neue Testklassen und ein gemeinsamer Aufbau mit zwei Mandanten) | neu | O, A und C |
| `DurchstichTest.kt`, `MultiRelationPathDurchstichTest.kt`, `ObjectDeletionCleanupDurchstichTest.kt`, `ProtectedValuesDurchstichTest.kt`, `ModelRecalculationPostgresTest.kt`, `ProzessRechtePostgresTest.kt` ebenda | update | allein Tags der schon belegten Teilfälle |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 4 neue Kotlin-Dateien, keine im Hauptcode.

**Schon belegt:** Diese Fälle bleiben, wo sie sind, und bekommen allein das Tag ihres Szenarios; der Slice schreibt sie
nicht neu. Es sind zu `E2E-031` das Lesen, Auflisten und Entfernen einer Relation, zu `E2E-033` das Ereignis der
Abweisung mit unverändertem Zähler (`ModelRecalculationPostgresTest`), zu `E2E-034` die Wiederholung nach Erfolg, nach
Entzug, nach Abweisung und nach Ablauf (`DurchstichTest`), nach dem Löschen (`ObjectDeletionCleanupDurchstichTest`) und
mit geändertem pseudonymisiertem Wert (`ProtectedValuesDurchstichTest`). `ProzessLadeauditDurchstichTest` belegt den
Ausfall des Appends allein für `RULE_PACKAGE_CHANGE`; er ersetzt A1 nicht.

**Zustandsraum:** O: Operation × Verstoß × Mandant. A: Auslöser (Befehl, Prozessschritt, Zurückschreiben) × Append
(gelingt, scheitert, wiederhergestellt) × Verbindung (frei, einzige, Kettenkopf gehalten). C: Belegung der Kennung
(gleiche, andere Person, andere Operation) × Zeitpunkt (gleichzeitig, danach, nach Neustart).

**Matrix nach Klassen** (alle in `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O1 | Anlage bei `min` 1 mit und ohne Relation; Entfernen der letzten | mit gelingt; ohne und Entfernen werden mit dem Code der Kardinalität abgewiesen, ohne Änderung | E2E | `min` allein bei der Anlage geprüft |
| O2 | Relation über `max` | Code der Kardinalität, ohne Änderung | E2E | Zählung ohne die neue Relation |
| O3 | Relation in einem `update` ersetzen, bei `min` und `max` 1 | gelingt; Versionen, Ereignisse und Audit je Objekt und Relation nach `SPEC-440` Nr. 2 | E2E | Entfernen und Anlegen einzeln geprüft |
| O4 | berechnetes und unbekanntes Attribut; abweichende `schemaVersion`; verwalteter Typ | je der Code nach `SPEC-440`, ohne Änderung | E2E | je Verstoß: Prüfung entfällt |
| O5 | Löschen eines referenzierten Ziels | abgewiesen, Objekt und Relation bestehen | E2E | Löschen ohne Blick auf eingehende Relationen |
| O6 | Principal darf nur ein Ende lesen, je Seite | die Relation erscheint in keiner Liste und keinem Lesen | E2E | allein die Quelle wird geprüft |
| O7 | Lesen einer Relation, die die Objektports ausschließen | `ACCESS_DENIED` | E2E | Ausschluss gilt allein beim Schreiben |
| O8 | O1 bis O7 in B, während A gleichnamige Objekte führt | gleiche Ergebnisse; Listen nennen allein Objekte des eigenen Mandanten | E2E | Liste ohne Mandant |
| A1 | abgewiesene Mutation nach erhöhtem Zähler, Append scheitert | `PERSISTENCE_UNAVAILABLE`; kein Ereignis, Zähler und Zustand unverändert | E2E | der Code der Abweisung wird trotzdem geliefert |
| A2 | Abweisung mit einer einzigen Verbindung | genau ein `REJECTED`, keine Blockade | E2E | Ereignis über eine zweite Verbindung, während die erste gehalten wird |
| A3 | Abweisung, während ein anderer Schreiber den Kettenkopf hält | nach dessen Ende genau ein `REJECTED`; keine Verklemmung | E2E | Sperre auf Zähler bleibt beim Warten gehalten |
| A4 | Prozessschritt mit `OWN_ADVANTAGE_REJECTED`, Append scheitert, dann wiederhergestellt | zuerst weder Wirkung noch Ereignis, der Schritt wird wiederholt; danach genau ein Ereignis | E2E | Schritt gilt ohne Ereignis als abgeschlossen |
| A5 | Zurückschreiben der Neuberechnung, sonst wie A4 | wie A4 | E2E | Auftrag gilt ohne Ereignis als abgeschlossen |
| C1 | zwei gleichzeitige Aufrufe mit gleicher Kennung und gleichem Inhalt | beide erhalten das erste Ergebnis; eine Wirkung, ein Ereignis | E2E | zweiter Aufruf wartet nicht auf den ersten |
| C2 | gleiche Kennung zuvor von einem anderen Principal belegt | eigene Wirkung, kein Konflikt | E2E | Schlüssel ohne Principal |
| C3 | gleiche Kennung zuvor für eine andere Operation belegt | eigene Wirkung, kein Konflikt | E2E | Schlüssel ohne Operation |
| C4 | Prozessschritt wiederholt, Feldwerte dazwischen geändert | das erste Ergebnis, keine zweite Wirkung | E2E | Inhalt des Schritts geht in den Vergleich ein |
| C5 | Wiederholung nach Neustart der Komposition | das erste Ergebnis, keine zweite Wirkung | E2E | Ergebnis allein im Speicher |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `E2E-031`, Operationen; Fehlerfälle; nur ein Ende lesbar; ausgeschlossene Relation; zwei Mandanten | O1 und O3, übrige schon belegt; O1, O2, O4 und O5; O6; O7; O8 |
| `E2E-033`, Abweisung; Ausfall des Appends; einzige Verbindung; Kettenkopf; ohne Aufrufer | schon belegt; A1; A2; A3; A4 und A5 |
| `E2E-034`, gleichzeitig; fremde Belegung; Prozessschritt; Neustart | C1; C2 und C3; C4; C5 |
| `E2E-034`, übrige Wiederholungen | schon belegt |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), Fitness Function, Zeile „E2E“: `E2E-031` bis `E2E-034` | O, A und C; `E2E-032` gehört nicht zu diesem Slice; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Objekte und Relationen / Abweisung mit Audit / `commandId` | O1 bis O8 / A1 bis A5 / C1 bis C5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) ist eröffnet.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das die Fälle in der
verteilten Komposition wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): A1 bis A5 gehen in einen eigenen Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Ein Fall wird durch den Hauptcode rot; der Befund bekommt einen eigenen Slice,
  auf den dieser wartet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- A2, A3 und C1 hängen an der Reihenfolge zweier Transaktionen; der Aufbau wartet auf den beobachteten Sperrzustand,
  nicht auf eine Zeitspanne — **Ausgang:** bei der Closure.
- Der Ausfall des Appends muss am Rand der Datenhaltung entstehen; ein Fehler vor dem Append belegte A1, A4 und A5
  nicht — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein den E2E-Quellsatz
unter `referenzanwendung/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (die Szenarien
standen in der Spezifikation und in keinem Plan) und `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`
(vorhandene Teilfälle tragen die Kennung nicht).

Alle berührten Sub-Areas GF.
