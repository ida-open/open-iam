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

- [x] Suppression: `@Suppress("...")` und `@file:Suppress("...")` in Kotlin, `@SuppressWarnings("...")` und
      `@java.lang.SuppressWarnings("...")` in Java lassen `make solid-check` je mit Exit 1 und `SOLID-SUP-01`
      fehlschlagen; das Target hängt an `GATE_CHECKS` (`AGENTS.md` §3.2).
      Beleg: Fälle `S01`, `S02`, `J01` in `tools/repo/solid/fixtures/erwartet.txt`, dazu `S03` bis `S07`, `J02`,
      `J03`; `GATE_CHECKS += solid-check solid-fixtures` in `repo.mk` (`fa4e768`); Verifikation DoD-Zeile 1
      (ungestempelter Lauf grün, `make -pn gates`).
- [x] Heuristiken: Komplexität, Länge einer Funktion, Länge einer Klasse und Interface-Breite werden gegen die
      versionierte Konfiguration mit den Anfangswerten `SPEC-178` bis `SPEC-181` geprüft, je Schwelle mit rotem Fall
      (Exit 1); Bericht als JSON und JUnit XML nach `SPEC-081`
      ([LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)).
      Beleg: `tools/repo/solid/detekt.yml` (15, 60, 600, 11); Fälle `H01` bis `H04` je über und genau auf der
      Schwelle, `H05` zur Messweise; `solid-check.json` und `solid-check.xml` unter `build/reports/solid-check/`;
      Verifikation DoD-Zeile 2. Zu den Feldern aus `SPEC-111` siehe F-12 (§7).
- [x] Ausnahmen nach `SPEC-080`, allein für `solid-check`: Eine gültige Ausnahme deckt eine Überschreitung (Exit 0,
      `exceptionId` im Bericht), eine abgelaufene (`ARCH-NEG-06`) lässt den Befund stehen (Exit 1), eine
      unvollständige oder scope-fremde ist Exit 2; alle Fälle der drei Punkte fährt das Fixture-Target `solid-fixtures`
      ([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
      Beleg: Fälle `A01` bis `A04`, `E01-LEER` bis `E07-TAG` in `tools/repo/solid-fixtures.sh`, je Exit 2 vor den
      Werkzeugen; am Bestand `AUS-001` bis `AUS-007` (`fa4e768`) und Mutation M-V3 der Verifikation (Exit 1);
      Verifikation DoD-Zeile 3.
- [x] `make gates` grün. Beleg: Verifikation (Exit 0 auf `3c17eec`); Closure-Lauf (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: `docs/reviews/2026-12-02-slice-005.md` (w1, Stand `54862ea`) und
      `docs/reviews/2026-12-02-slice-005-nachschau.md` (w1, Stand `5d68bc4`); Implementer w2.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
      Beleg: `harness/README.md` §Sensors, `harness/sensors/solid-check.md`, `harness/sensors/architecture-check.md`
      (`63ba471`), `AGENTS.md` §3.2, `SPEC-513` Nr. 1 und 3 im eigenen Commit `1afe1d2`; Verifikation DoD-Zeile
      Doku-Update; §Grenze der Sensor-Beschreibung bei dieser Closure ergänzt (V-1, V-2).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `harness/sensors/architecture-check.md` | update | Jeder Fixture-Satz hat neben sich einen ungestempelten Lauf oder ein Verify seines Werkzeugs in `make gates` (Antwort des Architects auf Review F-4, `63ba471`) |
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
- **Bericht:** eine Liste `ruleId|modul|datei|zeile|ergebnis|exceptionId`, daraus JSON und JUnit XML unter
  `build/reports/solid-check/`; Exit nach `SPEC-121` Nr. 4. Ein Werkzeug, das nicht läuft oder keinen Bericht
  schreibt, ist Exit 2.
- **Fixtures** prüfen den Prüfer, nicht den Code: ein Lauf über das Fixture-Verzeichnis allein (nicht über eine Kopie
  des Baums) mit allen Beispieldateien und einer Ausnahmedatei mit einer gültigen und einer abgelaufenen Ausnahme
  (`ARCH-NEG-06`); verglichen wird die Befundmenge als Ganzes mit der erwarteten Menge `pfad:zeile: regel` samt
  `exceptionId`. Die Fälle mit Exit 2 laufen je für sich und enden vor dem ersten Werkzeug-Aufruf; allein eine
  fremde Regel von Detekt endet nach den Werkzeugen mit Exit 2. Weil der Lauf nur das Fixture-Verzeichnis liest, ist
  sein Eingang geschlossen der Prüfer: Detekt-Konfiguration, Konsist-Test, die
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

- Die Textprüfung für Java meldet Fundstellen in Kommentaren oder generiertem Code. Stand: Ein Vorlauf entfernt
  Kommentare, Zeichenketten und Textblöcke (Review F-3, Fall `J02`); Unicode-Escapes kennt er nicht. — **Ausgang:**
  entfallen (§7, Risiko 1).
- Die Schwellen sind für öffentliche Ports zu eng (`SPEC-181`); jede Lockerung braucht eine ADR (`AGENTS.md` §3.6). —
  **Ausgang:** weiter offen: → `BEO-ALL/waechter-vor-dem-bestand` (§7, Risiko 2).
- Die Folge-Entscheidung zu [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) über den Prüfer von
  `architecture-check` ist Proposed. Wird sie abgelehnt oder ändert sie die Lage von `ARCH-NEG-06`, tritt der Start
  nach §4 nicht ein, und der Plan geht an den Planner zurück: Dann bleibt der Ausnahmevertrag aus `slice-004` und §1
  bis §4 sind neu zu schneiden. Bis zur Annahme bleibt dieser Slice in `open/`. — **Ausgang:** entfallen (§7,
  Risiko 3).
- Konsist läuft als Programm über `JavaExec` im Build des Prüfers; damit tragen Gate und Fixture-Lauf einen
  Gradle-Lauf. Brauchen `make solid-check` warm mehr als 10 s oder der Fixture-Lauf mehr als 30 s, entscheidet der
  Architect, ob die Textmuster-Prüfung auch Kotlin trägt; das weicht von
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ab und braucht eine Folge-ADR. —
  **Ausgang:** entfallen (§7, Risiko 4).
- Ist die Stempel-Form beim Start nicht umgesetzt, läuft `solid-fixtures` in jedem `make gates`. — **Ausgang:**
  entfallen (§7, Risiko 5).
- Eine Ausnahme außerhalb des Vertrags über die Detekt-Konfiguration (globale Ausschlüsse statt `excludes` je Regel)
  erkennt die Exit-2-Prüfung nicht. Stand: Der abgeschaltete Regelsatz `complexity` ist Exit 2 (Review F-5); eine
  geänderte Messweise (`ignoreSimpleWhenEntries`, `nestingFunctions`) bleibt beim Review. — **Ausgang:** weiter offen:
  → `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (§7, Risiko 6).
- Die Module sind fast leer; Schwellen und Suppression-Prüfung sehen nur die Fixtures
  (`BEO-ALL/waechter-vor-dem-bestand`). — **Ausgang:** eingetreten in der Gegenrichtung: Das Gate war im Bestand rot
  (acht Befunde der Schwellen, keiner der Suppression). Getragen von den befristeten Ausnahmen `AUS-001` bis `AUS-007`
  (Genehmigung operator, §3) und dem Folge-Slice `slice-064`; `make solid-check` endet mit Exit 0, und `solid-check`
  hängt an `GATE_CHECKS` (§7, Risiko 7).
- `make gates` warm, gemessen auf diesem Rechner: vorher (`origin/main` mit `solid-fixtures`, ohne `solid-check`)
  34,6 s und 34,8 s; nachher (mit `solid-check` in der Kette) 40,3 s und 41,3 s. — **Ausgang:** entfallen (§7,
  Risiko 8).
- `solid-check` läuft ungestempelt in jedem Lauf. Gemessen warm: Skript 8,2 s bis 8,5 s, `make solid-check` 9,3 s bis
  9,6 s (davon Gradle ohne Daemon 4,5 s); `make solid-fixtures` gefahren 9,6 s bis 10,7 s, übernommen unter 1 s. Eine
  Einheit über Projektquellen und Prüfer verlangt eine Folge-Entscheidung zu
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2. — **Ausgang:** entfallen (§7, Risiko 9).
- Der Stempel von `fixtures-solid-check` wird übernommen, auch wenn Detekt oder Konsist nicht im Cache liegen (Review
  F-4). `make gates` endet trotzdem mit Exit 2, weil `solid-check` dieselben Artefakte ungestempelt braucht (gesehen:
  Konsist in einer nicht geholten Version, Exit 2). Ob der Satz vor der Übernahme den Zustand der Werkzeuge prüft, ist
  eine Frage an den Architect ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) §Konsequenzen,
  „Werkzeugzustand“); `tools/repo/stempel.sh` bleibt unverändert. — **Ausgang:** entfallen (§7, Risiko 10).
- Konsist liest keine `*.kts`; ein `typealias` auf `Suppress` außerhalb der Prüfmenge ist unbekannt. Annotationen an
  Accessor, Setter-Parameter und Ausdruck prüft der Syntaxbaum von Konsist (Review F-2, Fall `S06`). — **Ausgang:**
  weiter offen: → `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (§7, Risiko 11).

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

- **Was hat funktioniert:** `make solid-check` steht mit `SOLID-SUP-01` und den vier Schwellen in `make gates` und
  trägt den Ausnahmevertrag nach `SPEC-080` als einziges Gate. `make solid-fixtures` belegt jeden roten Fall und jede
  Form der Ausnahme in einem Lauf über den Prüfer (ungestempelt 19 Beispiele, 36 Befunde wie erwartet, Verifikation)
  und wird unter dem Stempel aus `slice-046` übernommen, solange sich der Prüfer nicht ändert. Eine Lockerung einer
  Schwelle macht `make gates` über diesen Satz rot (Review M1 bis M3, Probe zu V-1 unten).
- **Messung im Closure-Lauf:** Rechner w2, Planner-Lauf in eigenem Worktree auf `c98de59`, Arbeitsbaum sauber, Last
  vorher 0,34, nachher 1,58: `make gates` Exit 0 in 42,8 s; `solid-check: 8 Befund(e), davon 0 FAIL`,
  `fixtures-solid-check uebernommen PASS (… eb25bbe5…)`, 24 von 26 stempelbaren Einheiten übernommen,
  `stempel-check: Selbstprobe und Stempel gueltig`. `make solid-check` warm 9,5 s und 9,4 s (Last 1,1). Der Pflichtlauf
  nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) steht in der
  Verifikation: `make durchstich` 20,9 s, `make durchstich-keycloak` 40,8 s, `make durchstich-ganzer-weg` 31,3 s, je
  Exit 0 auf `3c17eec`; danach ändert der Slice nur Markdown (diese Closure).
- **Was ging anders als geplant:**
  - Der Bestand war nicht fast leer: Beim Bau trug er acht Überschreitungen in sieben Funktionen und sechs Dateien, und
    das Gate entstand zunächst außerhalb von `make gates`, ohne Carveout oder ADR (Review F-1, HIGH). Die Entscheidung
    traf der Mensch (operator) am 2026-12-02 um 05:22 UTC im Gruppenkanal: Option A, sieben befristete Ausnahmen nach
    `SPEC-080` bis 2027-03-31, Folge-Slice `slice-064`, `solid-check` sofort in `make gates` (`fa4e768`, `542a662`),
    dazu Detekt `2.0.0-alpha.6` als Vorabversion (§3). Messwert dazu: `make gates` warm vorher rund 35 s, nachher
    rund 41 s (§6).
  - Die Suppression-Prüfung erkannte Formen am Rand nicht (F-2, F-3, F-5). Die Korrekturen öffneten drei schmalere
    Ränder (Nachschau N-1 bis N-3), die `e464edc` mit den Fällen `S07`, `J03` und `A04` schloss.
  - Der Stempel von `fixtures-solid-check` verdeckte fehlende Werkzeuge (F-4). Der Architect antwortete mit einer
    Regel für jeden Fixture-Satz: Neben ihm steht ein ungestempelter Lauf oder ein Verify seines Werkzeugs in
    `make gates` (`63ba471`, `harness/sensors/solid-check.md` §Beispiele, `harness/sensors/architecture-check.md`); für
    diesen Satz ist es `make solid-check`. Die Lücke ist damit geschlossen.
  - §3 und §6 hielten mit dem Code nicht Schritt (F-10, V-3); nachgezogen in `5234af2` und bei dieser Closure (§3:
    Bericht mit `zeile`, fremde Regel nach den Werkzeugen, Zeile für `harness/sensors/architecture-check.md`).
- **Reviews:** `docs/reviews/2026-12-02-slice-005.md` (w1, Stand `54862ea`; 1 HIGH, 3 MEDIUM, 6 LOW, 4 INFO),
  Nachschau `docs/reviews/2026-12-02-slice-005-nachschau.md` (w1, Stand `5d68bc4`; 2 MEDIUM, 2 LOW, 1 INFO),
  Verifikation `docs/reviews/2026-12-02-slice-005-verifikation.md` (w3, Stand `3c17eec`; DoD bestätigt, 1 LOW, 3 INFO).
  Validator: entfällt — der Slice liefert ein Gate des Repos, keinen Wert für Endnutzer.
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-001-geruest-und-gates`, Zielort `.claude/commands/plan-welle.md` Schritt 6 (Slice anlegen), als „In diesem
  Repo“: Baut ein Slice ein Gate über Code, den es schon gibt, misst der Plan den Bestand vor dem Code — ein Lauf des
  Werkzeugs am gepinnten Stand oder eine Zählung — und nennt in §4 die Entscheidung des Menschen über roten Bestand als
  Start-Bedingung: Umbau im Slice, befristete Ausnahmen nach dem Vertrag des Gates mit Folge-Slice, oder Carveout.
  Hier stand in §6 „Die Module sind fast leer“; der Bestand trug acht Befunde, das Gate blieb ohne Träger außerhalb der
  Kette (F-1), und die Entscheidung fiel mitten im Lauf. Register:
  `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (1×). Verkörpert ist mit diesem Slice nichts, deshalb kein Feld
  `liegt in` und kein Herkunfts-Anker (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln). Der
  zweite Kandidat, Inline-Suppression hat mehr Formen, als eine Deklarationsprüfung sieht, ist ein weiteres Auftreten
  von `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`; dessen Regel im Reviewer-Leitfaden griff in der Nachschau (N-1, N-2
  als MEDIUM „Wächter-Rand“).
- **Probe zu V-1** (Closure-Lauf auf `c98de59`, danach `git checkout` von `tools/repo/solid/detekt.yml` und
  `stempel/fixtures-solid-check`, `git status` leer): `allowedComplexity` von 15 auf 40.
  - `make solid-fixtures`: Der Hash ändert sich, der Satz fährt, „Befundmenge weicht ab“ — es fehlt
    `H01_Komplexitaet.kt:4: MAX_CYCLOMATIC_COMPLEXITY FAIL`; `fixtures-solid-check gelaufen FAIL`, Stempel gelöscht,
    `make` Exit 2. Damit wird `make gates` rot.
  - `make solid-check` allein: Exit 0, zwei Befunde statt acht; die fünf Ausnahmen für Komplexität stehen ohne Befund
    und melden nichts.
  - Es gilt: Eine Lockerung eines Werts fängt `make solid-fixtures`, nicht `make solid-check`; dass schon eine Lockerung
    um 1 jede der vier Schwellen trifft, zeigten Review M1 bis M3. Grün bleibt sie nur, wenn derselbe Diff Wert, roten
    Fall und `erwartet.txt` ändert; dann hält das Review die Regel aus `AGENTS.md` §3.6. Ungedeckt ist die zweite
    Hälfte von V-1: Eine gültige Ausnahme ohne Befund bleibt stumm. Beides steht jetzt in
    `harness/sensors/solid-check.md` §Grenze.
- **Beobachtungs-Register (`../observations/`):**
  - `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung/` neu angelegt (F-1, Risiko 7) — 1×.
  - `BEO-ALL/ausnahme-deckt-mehr-als-ihren-befund/` neu angelegt (N-4, V-1) — 1×.
  - `evidence/slice-005.md` in `BEO-ALL/bestandszahl-ohne-pruefung` (F-9) — **3×, erreicht mit diesem Slice die
    Schwelle**; Stand `offen` bis zum Lese-Schritt der Closure von `wave-001-geruest-und-gates`.
  - `evidence/slice-005.md` in `BEO-ALL/pruefsummen-ohne-herkunftspruefung` (68 Komponenten des Prüfers mit
    „Generated by Gradle“, Signaturen nicht geprüft, darunter die Vorabversion von Detekt) — **3×, erreicht mit diesem
    Slice die Schwelle**; Stand `offen` bis zum Lese-Schritt der Closure von `wave-001-geruest-und-gates`.
  - `evidence/slice-005.md` in `BEO-ALL/waechter-vor-dem-bestand` (Java-Muster und Interface-Breite sehen nur
    Beispiele; Risiko 2) — 2×. Nicht dafür gezählt ist der rote Bestand (Risiko 7): Er ist die Gegenrichtung der
    Klasse und steht im neuen Eintrag oben.
  - `evidence/slice-005.md` in `BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht` (F-11) — 2×.
  - `evidence/slice-005.md` in `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums` (F-14) — 2×.
  - `evidence/slice-005.md` in `BEO-ALL/uebergebener-befund-ohne-traeger` (F-12, F-13) — 2×.
  - `evidence/slice-005.md` in `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (F-2, F-3, F-5, N-1, N-2; Risiken 6 und
    11) — 8×, Stand bleibt `verkörpert`.
  - `evidence/slice-005.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` (N-1, N-2, N-3) — 18×, bleibt `verkörpert`.
  - `evidence/slice-005.md` in `BEO-ALL/tragende-stelle-ohne-fall` (F-8) — 8×, bleibt `verkörpert`.
  - `evidence/slice-005.md` in `BEO-ALL/plan-tabelle-neben-dem-code` (F-10, V-3) — 4×, bleibt `verkörpert`.
  - Geprüft und nicht zitiert: `BEO-ALL/umschnitt-verliert-entschiedenes` — die Entscheidungen aus `slice-004` standen
    in §3 ausgeschrieben, und kein Code aus `slice-004` wird genutzt (Review Schwerpunkt 6).
    `BEO-ALL/abweichung-gedeckt-von-proposed-adr` — beim Start war
    [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Accepted. Ohne Klasse, je einmal und
    behoben: F-4 (jetzt Regel beider Sensor-Beschreibungen), F-6 (Messweise, Fall `H05`), F-7 (Lesart der abgelaufenen
    Ausnahme, Fall `A03`), V-2 (als Grenze benannt).
- **Folge-Slices:** `slice-064` (`open/`, `542a662`): Umbau der sieben Funktionen und Entfernen von `AUS-001` bis
  `AUS-007` vor dem 2027-03-31. Keine neuen bei dieser Closure.
- **Benannte Folge an die Closure von `wave-001-geruest-und-gates`:** F-12 als Spec-Lücke (unten). Kein Code und keine
  Änderung der Spezifikation in dieser Closure (§1).
- **Befunde je Ausgang:**
  - F-1 (HIGH) — **geschlossen** (`fa4e768`, `542a662`; Nachschau, Stand der Findings).
  - F-2, F-3 (MEDIUM), F-5, F-6, F-7, F-9, F-10 (LOW), F-11 (INFO) — **geschlossen** (`a8015e9`, `8abc97f`, `4bff9df`,
    `ac79adf`, `5234af2`; Nachschau).
  - F-4 (MEDIUM) — **geschlossen** mit der Antwort des Architects (`63ba471`, oben).
  - F-8 (LOW) — **geschlossen**: vier Pfade mit Fall, zwei (Pfad mit `:`, Datei, die Konsist nicht liest) als Grenze
    in `harness/sensors/solid-check.md` §Beispiele; → `BEO-ALL/tragende-stelle-ohne-fall`.
  - N-1, N-2 (MEDIUM), N-3 (LOW) — **geschlossen** in `e464edc` (Fälle `S07`, `J03`, `A04`).
  - N-4 (LOW) — **geschlossen** in `7ead56b` (`slice-064` §1, §6); die Reichweite nennt die Sensor-Beschreibung
    §Ausnahmen; → `BEO-ALL/ausnahme-deckt-mehr-als-ihren-befund`.
  - F-12 (INFO, an den Verifier) — **benannte Folge an die Closure der Welle** als Spec-Lücke: `SPEC-081` verlangt im
    JSON-Bericht Regel-/Fixture-ID, Komponente, Ergebnis und Ausnahme-ID, `SPEC-111` für dieselben Berichte Rule-ID,
    Fixture-ID, Modul, Status, Ausnahme und Artefaktversion. Die DoD bindet an `SPEC-081`, und das erfüllt der Bericht
    (Verifikation DoD-Zeile 2); Fixture-ID und Artefaktversion führt er nicht. Zwei Stellen der Spezifikation nennen
    für einen Bericht zwei Feldmengen, und die Verifikation nennt die zweite nicht. →
    `BEO-ALL/uebergebener-befund-ohne-traeger`.
  - F-13 (INFO, an den Architect) — **weiter offen** mit Trigger, Träger der Architect: Die Entscheidung von
    [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) nennt „Detekt und Konsist“ gemeinsam für die
    Schwellen, §Konsequenzen und die Fitness Function weisen `SOLID-ISP-01` Konsist zu; gebaut zählt Detekt
    (`TooManyFunctions`) die Breite. Eine Antwort liegt nicht vor. Trigger: der erste Slice von `wave-002-ports`, der
    öffentliche Ports und die Strukturregel für sie bringt (§1); dann entscheidet der Architect, ob die Breite bei
    Detekt bleibt, und nur eine Abweichung braucht eine Folge-ADR. → `BEO-ALL/uebergebener-befund-ohne-traeger`.
  - F-14 (INFO, an die Closure) — **weiter offen**: → `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums`. Richtung
    sicher: Der Stop-Hook des Hauptbaums sieht einen fremden Stand und verlangt einen eigenen Lauf. Diese Closure lief
    in einem Worktree mit eigenem `.harness/state`, darin allein `tools` als Verknüpfung auf den gemeinsamen Cache.
  - N-5 (INFO) — **weiter offen** mit Trigger: der nächste Wechsel von `kotlin` oder `konsist` in
    `gradle/libs.versions.toml`. Richtung sicher: Ohne Prüfsumme bricht `--dependency-verification strict` ab, ein
    Bruch der Signatur endet mit Exit 2 (Nachschau).
  - V-1 (LOW) — **erledigt** bei dieser Closure: Probe oben, §Grenze der Sensor-Beschreibung ergänzt. Für `slice-064`
    gilt: Seine DoD verlangt alle sieben Zeilen entfernt, eine stumme Ausnahme nach dem Umbau bleibt dort nicht
    stehen. → `BEO-ALL/ausnahme-deckt-mehr-als-ihren-befund`.
  - V-2 (INFO) — **erledigt**: in §Grenze benannt; `SPEC-080` nennt keinen Kreis der Genehmigenden, die Genehmigung
    „operator“ hält das Review.
  - V-3 (INFO) — **erledigt** bei dieser Closure (§3); → `BEO-ALL/plan-tabelle-neben-dem-code`.
  - V-4 (INFO) — **erledigt**: §2, §6 und diese Notiz.
- **Risiken aus §6:**
  1. Falschtreffer des Java-Musters — **entfallen**: Der Vorlauf entfernt Kommentare, Zeichenketten, Zeichen und
     Textblöcke; `S05`, `J01` und `J02` belegen sie ohne Befund. Erzeugter Code unter `build/` ist ignoriert und liegt
     außerhalb der Prüfmenge (`git ls-files -co --exclude-standard`). Was bleibt, ist kein Falschtreffer, sondern ein
     Durchlass (Unicode-Escapes, Annotation aus einem Prozessor), benannt in der Sensor-Beschreibung §Grenze.
  2. Schwellen für Ports zu eng — **weiter offen**: → `BEO-ALL/waechter-vor-dem-bestand`. Öffentliche Ports kommen
     mit `wave-002-ports`; bis dahin sieht `MAX_FUNCTIONS_PER_INTERFACE` allein `H04`.
  3. Folge-Entscheidung Proposed — **entfallen**:
     [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) ist Accepted, `slice-047` liegt in
     `done/`, der Start nach §4 trat ein.
  4. Laufzeit über Gradle — **entfallen**, beide Schwellen gehalten: `make solid-check` warm 9,4 s und 9,5 s
     (Closure-Lauf), 8,1 s (Verifikation); Fixture-Lauf ungestempelt 13,3 s (Nachschau), 19,9 s (Verifikation). Die
     17,8 s der Nachschau waren der erste Lauf im frischen Worktree, der `Suppression.class` übersetzte. Keine
     Folge-ADR.
  5. Stempel-Form — **entfallen**: `slice-046` liegt in `done/`, `fixtures-solid-check` wird übernommen
     (Closure-Lauf).
  6. Ausschluss über die Detekt-Konfiguration — **weiter offen**: → `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`.
     `excludes`, `includes`, `ignoreAnnotated`, abgeschaltete Regel und Regelsatz enden mit Exit 2 (Fälle in
     `tools/repo/solid-fixtures.sh`); eine geänderte Messweise steht in §Grenze und läuft durchs Review.
  7. Bestand — **eingetreten** in der Gegenrichtung (§6). Träger sind die Ausnahmen nach dem Vertrag des Gates
     (`SPEC-080`: Ablauf 2027-03-31, Genehmiger operator, `reviewIssue` `slice-064`) und der Folge-Slice `slice-064`,
     kein Carveout: Das Gate ist grün, keine Schwelle ist gesenkt, und Frist und Folge-Slice stehen in den Ausnahmen
     selbst (Nachschau, F-1 geschlossen). → `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`.
  8. Laufzeit von `make gates` — **entfallen**: rund 6 s mehr, mit Option A vom Menschen in Kauf genommen;
     Closure-Lauf 42,8 s, Verifikation 27,2 s, unter dem Trigger von
     [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (60 s mit gültigen Stempeln im Mittel einer
     Welle).
  9. `solid-check` ungestempelt — **entfallen**: Der ungestempelte Lauf ist die Werkzeug-Probe neben dem Fixture-Satz,
     die die Antwort des Architects zu F-4 verlangt; ein Stempel nähme sie weg. Eine Folge-Entscheidung zu
     [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 ist nicht nötig.
  10. Stempel bei fehlenden Werkzeugen — **entfallen**: Antwort des Architects (`63ba471`); `make solid-check` steht in
      `GATE_CHECKS` und endet ohne Cache mit Exit 2 (Review P1), damit auch `make gates`. Mit leerem Cache nicht
      nachgeprobt.
  11. `*.kts` und `typealias` außerhalb der Prüfmenge — **weiter offen**: →
      `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`; beide stehen in §Grenze der Sensor-Beschreibung.
- **Drei Paarungen:** prüft die Closure der Welle.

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
