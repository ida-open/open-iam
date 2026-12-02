# Slice slice-005: Suppression- und SOLID-Gate `make solid-check`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** `SPEC-077`, `SPEC-080`, `SPEC-081`, `SPEC-082`, `SPEC-111`, `SPEC-121`, `SPEC-178`,
`SPEC-179`, `SPEC-180`, `SPEC-181`.

**Verantwortlich:** open-iam-w2 (Agent), Zweig `slice-005`

**Autor:** Claude Code (Planner). **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make solid-check` bricht bei Inline-Suppression und beim Überschreiten der Heuristik-Schwellen; eine
Überschreitung lässt es allein mit einer gültigen Ausnahme nach `SPEC-080` durch. Den Ausnahmevertrag und seinen
Nachweis `ARCH-NEG-06` trägt dieser Slice selbst, in der kleinsten Form, die `SPEC-080` erfüllt: `solid-check` ist
nach der Folge-Entscheidung zu [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) über den Prüfer
von `architecture-check` (Proposed) das einzige Gate mit Ausnahmen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Modul- und Importregeln — `make architecture-check` trägt sie; gebaut hat es `slice-004`, die Umstellung auf a-check
  allein übernimmt `slice-047`.
- Ausnahmen für `architecture-check` — die Folge-Entscheidung sieht dort keine vor; dieser Slice legt für dieses Gate
  keine an und baut dort nichts ein.
- Der Ausnahmevertrag aus `slice-004` (die Ausnahmedatei unter `tools/repo/architecture/` und ihr Prüfcode im
  Gradle-Teil) — beides entfällt mit `slice-047`. Eine Abhängigkeit darauf hielte Code am Leben, der gelöscht wird,
  oder bräche dieses Gate beim Löschen; übernommen werden nur die dort getroffenen Entscheidungen (§3).
- Der Nachweis `DesignReview` (`SPEC-077`) und Strukturregeln für öffentliche Ports über die Zahl ihrer Funktionen
  hinaus — die ersten Ports bringt `wave-002-ports`.
- Die Stempel-Mechanik für den Fixture-Lauf — ihre Form beschreibt der Entwurf 0070, die Umsetzung `slice-046`. Liegt
  sie beim Start auf `main`, nutzt dieser Slice sie; er baut sie nicht.
- Änderungen an `spec/` — die Nachzüge der Folge-Entscheidung (`ARCH-NEG-06` an `solid-check` in `SPEC-080`,
  `SPEC-082` und `SPEC-111`) gehen ihrer Umsetzung voraus und sind ein anderer Vorgang; dieser Slice setzt die Fassung
  auf `main` um (§4). Ausgenommen ist die Nennung des Fixture-Satzes `fixtures-solid-check` in `SPEC-513` Nr. 1 und 3:
  Ein Fixture-Satz wird erst mit ihr Einheit
  ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c)); sie steht in einem eigenen Commit.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Suppression: `@Suppress("...")` und `@file:Suppress("...")` in Kotlin, `@SuppressWarnings("...")` und
      `@java.lang.SuppressWarnings("...")` in Java lassen `make solid-check` je mit Exit 1 und `SOLID-SUP-01`
      fehlschlagen; das Target hängt an `GATE_CHECKS` (`AGENTS.md` §3.2).
- [ ] Heuristiken: Komplexität, Länge einer Funktion, Länge einer Klasse und Interface-Breite werden gegen die
      versionierte Konfiguration mit den Anfangswerten `SPEC-178` bis `SPEC-181` geprüft, je Schwelle mit rotem Fall
      (Exit 1); Bericht als JSON und JUnit XML nach `SPEC-081`
      ([LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)).
- [ ] Ausnahmen nach `SPEC-080`, allein für `solid-check`: Eine gültige Ausnahme deckt eine Überschreitung (Exit 0,
      `exceptionId` im Bericht), eine abgelaufene (`ARCH-NEG-06`) lässt den Befund stehen (Exit 1), eine
      unvollständige oder scope-fremde ist Exit 2; alle Fälle der drei Punkte fährt das Fixture-Target `solid-fixtures`
      ([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/solid/detekt.yml` | neu | einzige Stelle der wirksamen Schwellwerte (`SPEC-077`) |
| `tools/repo/solid/pruefer/` (eigener Gradle-Build: Konsist als Programm `solid.Suppression`, Detekt-CLI im Projekt `detekt`, beide als `JavaExec`, mit `--parallel` gleichzeitig) | neu | `SOLID-SUP-01` für Kotlin und die Schwellen; Werkzeuge nach [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md); ein Projekt statt 50 hält Konfiguration und Eingang des Fixture-Satzes klein |
| `tools/repo/solid/pruefer/gradle/verification-metadata.xml` | neu | Prüfsummen des eigenen Builds; `make build-checksums` schreibt sie |
| `tools/repo/solid/ausnahmen.txt` | neu | Ausnahmen nach `SPEC-080`, allein für `solid-check`; die befristeten Ausnahmen des Bestands |
| `docs/plan/planning/open/slice-064-bestand-unter-die-solid-schwellen.md` | neu | Folge-Slice: Umbau des Bestands, Entfernen der Ausnahmen |
| `tools/repo/solid-check.sh` | neu | prüft Konfiguration und Ausnahmen, fährt die Werkzeuge, prüft Java per Textmuster, wendet Ausnahmen an, schreibt den Bericht |
| `tools/repo/solid-fixtures.sh` und Fixtures unter `tools/repo/solid/fixtures/` | neu | ein Lauf für alle Fälle, fester Tag 2030-06-15 |
| `tools/repo/stempel.sh` | update | Fixture-Satz `fixtures-solid-check` mit geschlossener Eingangsliste |
| `tools/repo/gradle.sh` | update | Aufruf `solid`; `fetch` und `checksums` behandeln den Build des Prüfers mit |
| Pins von Detekt und Konsist (`gradle/libs.versions.toml`) | update | `AGENTS.md` §3.1; Prüfsummen über `make build-checksums` |
| `tools/repo/environment-inventory.txt` | update | `date` für `solid-check.sh` |
| `spec/specification.md` `SPEC-513` | update | Nennung des Fixture-Satzes (§1), eigener Commit |
| `repo.mk`, `harness/README.md`, `harness/sensors/solid-check.md` | update / neu | Targets, `GATE_CHECKS`, Zeilen in §Sensors, Sensor-Beschreibung |
| `AGENTS.md` §3.2 | update | der Satz zur Durchsetzung nennt das Target |

**Abweichungen vom Plan, beim Abgleich vor dem Code (Implementer, 2026-12-02):**

- Der Bestand überschritt beim Bau die Schwellen an acht Stellen (sieben Funktionen in sechs Dateien:
  sechsmal `MAX_CYCLOMATIC_COMPLEXITY`, zweimal `MAX_LINES_PER_FUNCTION`). **Entscheidung des Menschen (operator),
  2026-12-02 05:22 UTC, Gruppenkanal, übermittelt vom Orchestrator w2:** Option A — befristete Ausnahmen nach `SPEC-080`
  in `tools/repo/solid/ausnahmen.txt` (`AUS-001` bis `AUS-007`, je Datei und Regel, `approvedBy` `operator`, Ablauf
  2027-03-31, `reviewIssue` `slice-064`), `solid-check` an `GATE_CHECKS`, Umbau im Folge-Slice `slice-064`; dazu Detekt
  `2.0.0-alpha.6`.
- Konsist läuft als Programm über `JavaExec`, nicht als JUnit-Test; Detekt als CLI, nicht als Gradle-Plugin. Beide in
  einem eigenen Gradle-Build mit eigenen Prüfsummen, nicht im Build der Artefakte.
- Versionen: Detekt `2.0.0-alpha.6` (Parser Kotlin 2.4.10, Schwellen als `allowed…` mit Semantik „höchstens“, gleich
  den Namen `MAX_…`; die letzte stabile Version 1.23.8 parst mit Kotlin 2.0.21), Konsist `0.18.1` (Kotlin 2.4.21).
- `solid-check` über die Projektquellen ist keine gestempelte Einheit: Die Menge der Einheiten ist geschlossen
  ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2, `SPEC-513` Nr. 1); eine weitere Art
  braucht eine Folge-Entscheidung (§6).

Ansatz, in der einfachsten Form; nichts davon stützt sich auf den Gradle-Teil von `architecture-check`:

- **Regel-ID** eines Befunds ist der Name des Schwellwerts aus `SPEC-178` bis `SPEC-181`
  (`MAX_CYCLOMATIC_COMPLEXITY`, `MAX_LINES_PER_FUNCTION`, `MAX_LINES_PER_CLASS`, `MAX_FUNCTIONS_PER_INTERFACE`) oder
  `SOLID-SUP-01`. So nennt eine Ausnahme genau eine Schwelle.
- **Detekt** fährt nur die vier Regeln, die diese Schwellen tragen; alle anderen sind aus. Trägt eine der vier ein
  `excludes` oder ist sie abgeschaltet, ist das Exit 2: Eine Überschreitung geht allein über den Ausnahmevertrag durch,
  nicht über die Konfiguration des Linters.
- **Ausnahmen:** eine Zeile je Ausnahme mit den acht Feldern aus `SPEC-080`, getrennt durch `|`. Scope ist ein Pfad
  einer Datei im Repository; die Ausnahme deckt Befunde ihrer Regel-ID in dieser Datei. Übernommen aus `slice-004`, als
  Entscheidung, nicht als Code: abgelaufen (nach `expiresAt`, Tag einschließlich, UTC) lässt den Befund stehen (Exit 1,
  `exceptionId` im Bericht); ein leeres Feld, ein Pfad, der nicht existiert, oder eine Regel-ID, die nicht zu den vier
  Schwellen gehört, ist Exit 2. Für `SOLID-SUP-01` gibt es keine Ausnahme nach `SPEC-080`: Nach `SPEC-111` steht die
  Ausnahme von einer Linter-Regel in dessen zentraler Konfiguration, und eine Ausnahme von der Prüfung selbst öffnete
  den Weg der Inline-Suppression wieder. Die Ausnahmedatei wird vor dem ersten Werkzeug-Aufruf geprüft.
- **Bericht:** eine Liste `ruleId|modul|datei|ergebnis|exceptionId`, daraus JSON und JUnit XML unter
  `build/reports/solid-check/`; Exit nach `SPEC-121` Nr. 4. Ein Werkzeug, das nicht läuft oder keinen Bericht
  schreibt, ist Exit 2.
- **Fixtures** prüfen den Prüfer, nicht den Code: ein Lauf über das Fixture-Verzeichnis allein (nicht über eine Kopie
  des Baums) mit allen Beispieldateien und einer Ausnahmedatei mit einer gültigen und einer abgelaufenen Ausnahme
  (`ARCH-NEG-06`); verglichen wird die Befundmenge als Ganzes mit der erwarteten Menge `pfad:zeile: regel` samt
  `exceptionId`. Die Fälle mit Exit 2 laufen je für sich und enden vor dem ersten Werkzeug-Aufruf. Weil der Lauf nur
  das Fixture-Verzeichnis liest, ist sein Eingang geschlossen der Prüfer: Detekt-Konfiguration, Konsist-Test, die
  beiden Skripte, die Pins, die Fixtures mit erwarteter Menge. `solid-fixtures` hängt an `GATE_CHECKS` und läuft unter
  einem eingecheckten Stempel nach dem Entwurf 0070 nur, wenn sich einer dieser Eingänge ändert; ist die Stempel-Form
  beim Start nicht umgesetzt, läuft er ungestempelt in jedem `make gates`, bis `slice-046` ihn bindet.
- **Was nach der Umstellung des Architektur-Gates bleibt und genutzt wird:** `tools/repo/gradle.sh` und der Build, die
  `make test` ohnehin tragen, und die Form eines Gate-Blocks in `repo.mk`. Nicht genutzt: die Ausnahmedatei,
  der Prüfcode in `build-logic` und die Fixture-Mechanik von `architecture-check`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-047` liegt in `done/`. Damit ist die Folge-Entscheidung zu
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) über den Prüfer von `architecture-check`
angenommen, und ihre Nachzüge stehen auf `main`: `SPEC-080`, `SPEC-082` und `SPEC-111` führen `ARCH-NEG-06` und
`SOLID-EXC-01` an `solid-check`. Begründung, warum nach `slice-047` und nicht schon nach der Annahme:

- Der Ausnahmevertrag und `ARCH-NEG-06` stehen dann an genau einer Stelle. Davor trägt `architecture-check` noch
  seinen eigenen im Gradle-Teil; zwei Umsetzungen von `SPEC-080` mit demselben Nachweis wären die Doppelung, die die
  Folge-Entscheidung beseitigt.
- Bis `slice-047` in `done/` liegt, gehört `gradle/` nach
  [CO-001](../../carveouts/done/CO-001-architecture-fixtures-ausserhalb-der-gates.md) zum Prüfer von
  `architecture-check`;
  die Pins dieses Slice verlangten vor jedem Push einen Lauf von `make architecture-fixtures` (≈ 11 min) von Hand.
- Beide Slices ändern `repo.mk`, §Sensors in `harness/README.md` und die Prüfsummen unter `gradle/`; nacheinander
  entsteht kein Nachzug beim Merge.
- Inhaltlich braucht dieser Slice nichts aus `slice-047` (§1, §3); der Abstand zur Annahme ist allein die Umsetzung
  von `slice-047`, die ohnehin vor dem Abschluss der Welle liegt.

**Rückführungen:**

- `in-progress` → `next`: Suppression-Prüfung, Heuristiken und Ausnahmen passen nicht in einen Lauf.
- `in-progress` → `open`: Kein Werkzeug läuft netzlos mit den gewählten Sprachversionen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, `solid-fixtures` belegt jeden roten Fall und jede Form der Ausnahme, Review-Report und Closure-Notiz
liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Textprüfung für Java meldet Fundstellen in Kommentaren oder generiertem Code. — **Ausgang:** bei Closure. Stand:
  Ein Vorlauf entfernt Kommentare, Zeichenketten und Textblöcke (Review F-3, Fall `J02`); Unicode-Escapes kennt er
  nicht.
- Die Schwellen sind für öffentliche Ports zu eng (`SPEC-181`); jede Lockerung braucht eine ADR (`AGENTS.md` §3.6). —
  **Ausgang:** bei Closure.
- Die Folge-Entscheidung zu [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) über den Prüfer von
  `architecture-check` ist Proposed. Wird sie abgelehnt oder ändert sie die Lage von `ARCH-NEG-06`, tritt der Start
  nach §4 nicht ein, und der Plan geht an den Planner zurück: Dann bleibt der Ausnahmevertrag aus `slice-004` und §1
  bis §4 sind neu zu schneiden. Bis zur Annahme bleibt dieser Slice in `open/`. — **Ausgang:** bei Closure.
- Konsist läuft als Programm über `JavaExec` im Build des Prüfers; damit tragen Gate und Fixture-Lauf einen
  Gradle-Lauf. Brauchen
  `make solid-check` warm mehr als 10 s oder der Fixture-Lauf mehr als 30 s, entscheidet der Architect, ob die
  Textmuster-Prüfung auch Kotlin trägt; das weicht von
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ab und braucht eine Folge-ADR. —
  **Ausgang:** bei Closure.
- Ist die Stempel-Form beim Start nicht umgesetzt, läuft `solid-fixtures` in jedem `make gates`. — **Ausgang:** bei
  Closure.
- Eine Ausnahme außerhalb des Vertrags über die Detekt-Konfiguration (globale Ausschlüsse statt `excludes` je Regel)
  erkennt die Exit-2-Prüfung nicht. — **Ausgang:** bei Closure. Stand: Der abgeschaltete Regelsatz `complexity` ist
  Exit 2 (Review F-5); eine geänderte Messweise (`ignoreSimpleWhenEntries`, `nestingFunctions`) bleibt beim Review.
- Die Module sind fast leer; Schwellen und Suppression-Prüfung sehen nur die Fixtures
  (`BEO-ALL/waechter-vor-dem-bestand`). — **Ausgang:** eingetreten in der Gegenrichtung: Das Gate war im Bestand rot
  (acht Befunde der Schwellen, keiner der Suppression). Getragen von den befristeten Ausnahmen `AUS-001` bis `AUS-007`
  (Genehmigung operator, §3) und dem Folge-Slice `slice-064`; `make solid-check` endet mit Exit 0, und `solid-check`
  hängt an `GATE_CHECKS`.
- `make gates` warm, gemessen auf diesem Rechner: vorher (`origin/main` mit `solid-fixtures`, ohne `solid-check`)
  34,6 s und 34,8 s; nachher (mit `solid-check` in der Kette) 40,3 s und 41,3 s. — **Ausgang:** bei Closure.
- `solid-check` läuft ungestempelt in jedem Lauf. Gemessen warm: Skript 8,2 s bis 8,5 s, `make solid-check` 9,3 s bis
  9,6 s (davon Gradle ohne Daemon 4,5 s); `make solid-fixtures` gefahren 9,6 s bis 10,7 s, übernommen unter 1 s. Eine
  Einheit über Projektquellen und Prüfer verlangt eine Folge-Entscheidung zu
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2. — **Ausgang:** bei Closure.
- Der Stempel von `fixtures-solid-check` wird übernommen, auch wenn Detekt oder Konsist nicht im Cache liegen (Review
  F-4). `make gates` endet trotzdem mit Exit 2, weil `solid-check` dieselben Artefakte ungestempelt braucht (gesehen:
  Konsist in einer nicht geholten Version, Exit 2). Ob der Satz vor der Übernahme den Zustand der Werkzeuge prüft, ist
  eine Frage an den Architect ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) §Konsequenzen,
  „Werkzeugzustand“); `tools/repo/stempel.sh` bleibt unverändert. — **Ausgang:** bei Closure.
- Konsist liest keine `*.kts`; ein `typealias` auf `Suppress` außerhalb der Prüfmenge ist unbekannt. Annotationen an
  Accessor, Setter-Parameter und Ausdruck prüft der Syntaxbaum von Konsist (Review F-2, Fall `S06`). — **Ausgang:** bei
  Closure.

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

Offen. Vorab festgehalten (Implementer): Die Entscheidung über den roten Bestand traf der Mensch (operator) am
2026-12-02 um 05:22 UTC im Gruppenkanal, Option A (§3); Folge-Slice `slice-064` liegt in `open/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** In `*` betreffen diesen Gegenstand:

- `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (3×, offen) — die Suppression-Prüfung erkennt Formen am Rand
  (`@file:`, voll qualifizierte Namen); die DoD nennt sie als eigene Fälle.
- `BEO-ALL/waechter-vor-dem-bestand` (1×) — Risiko in §6.
- `BEO-ALL/umschnitt-verliert-entschiedenes` (1×) — die Entscheidungen zum Ausnahmevertrag aus `slice-004` stehen in
  §3 ausgeschrieben, nicht als Verweis auf Code, der entfällt.
- `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (1×) — der Plan weicht von keiner Accepted-ADR ab; der Start wartet
  auf die Annahme der Folge-Entscheidung (§4), und eine Abweichung (§6, Konsist) geht vorher an den Architect.

Die übrigen Einträge betreffen andere Gegenstände.

Alle berührten Sub-Areas GF.
