# Slice slice-046: Stempel der Fixture-Sätze

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-001-geruest-und-gates.

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md).

**Berührte Spec-Stellen:** `specification.md §7` (der Eintrag zu den Stempeln aus `slice-045`) · `SPEC-082`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig `slice-046`

**Autor:** Claude Code (Planner). **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fixture-Satz, den es beim Start gibt — die Beispiele von `architecture-check` nach
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 und, liegt `slice-005` in `done/`, die
Fixtures von `make solid-check` —, ist eine Einheit mit Stempel allein über seinen Prüfer
([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 b) und c), Nr. 4 b)): Er läuft, wenn sich der
Prüfer ändert oder die Stichprobe ihn trifft, nie wegen einer Code-Änderung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `architecture-check` selbst als Einheit — die ADR schließt ihn aus (Nr. 3); er läuft in jedem `make gates`.
- Hash-Funktion, Stempelformat, Stichprobe, `make stempel-check` und die Hard Rule — `slice-045` liefert sie; dieser
  Slice fügt nur Einheiten und ihre Eingänge hinzu.
- Regeln, Beispiele und Bericht von `architecture-check` — `slice-047`; dieser Slice ändert an den Beispielen allein,
  dass jedes die Dateien mitbringt, auf die es zeigt (ADR Nr. 4 b)).
- Ein Fixture-Satz, der erst nach dem Start entsteht — der Slice seines Gates bindet ihn über den Eintrag der
  Spezifikation (ADR Nr. 2 c)); `slice-005` sagt das schon für `solid-check`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Eintrag zu den Stempeln in §7 der Spezifikation nennt jeden Fixture-Satz als Einheit, mit Kennung und
      geschlossener Eingangsliste nach ADR Nr. 4 b) (bei den Beispielen `.a-check.yml`, Sollform-Datei, aufgelöster
      `A_CHECK_REF`, Aufruf- und Laufskript, Beispieldateien mit erwarteter Menge); zu `SPEC-082` ist festgelegt, dass
      ein übernommener Satz als `PASS` mit Herkunft zählt.
      Beleg: `SPEC-513` Nr. 1, 3, 4, 7 (`17482d3`), wortgleich mit `SATZ_EINGANG` und `SATZ_WERTE`; Verifikation
      DoD-Zeile 1. Offen Review F-4 (§7).
- [x] Jedes Beispiel bringt die Dateien mit, auf die es zeigt; der Satz übernimmt bei passendem Hash und schreibt
      seinen Stempel nach beobachtetem `PASS` (Befundmenge gleich der erwarteten,
      [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
      Belege: Eine Änderung an Projektquellen übernimmt den Satz; eine Änderung an `.a-check.yml` fährt ihn.
      Beleg: Verifikation P1 bis P4b, P7 (alle Projektquellen entfernt, `19 Beispiele, 21 Befunde wie erwartet`);
      Korrektur zu Review F-1 in `03cdec8`, Stempel `6da6d37`, Schließung P5, P6; Closure-Lauf in §7. Offen V-1 (§7).
- [x] `make stempel-check` kennt die neuen Einheiten: rot beim Stempel eines entfernten Satzes und bei einem Stempel für
      `architecture-check`.
      Beleg: Verifikation P11 (Satz entfernt, Exit 1), P12 (Stempel `architecture-check` und `fixtures-solid-check`,
      Exit 1 je Zeile).
- [x] `make gates` grün. Beleg: Verifikation (Exit 0 zweimal auf `6da6d37`); Closure-Lauf (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: `docs/reviews/2026-12-01-slice-046.md` (w3, Implementer w1); Schließung von F-1 belegt die Verifikation
      (P5, P6); §7.
- [x] Doku-Update: `harness/sensors/architecture-check.md` und die Zeile von `architecture-fixtures` in
      `harness/README.md` §Sensors nennen die Übernahme und binden an
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
      Beleg: `2466a1e`; Verifikation DoD-Zeile Doku-Update, dazu `AGENTS.md` §3.8 und Entwicklerdoku.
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
| `spec/specification.md` §7 | update | Fixture-Sätze im Eintrag, Bezug zu `SPEC-082` |
| Skript der Beispiele unter `tools/repo/` | update | Übernahme und Schreiben; Beispiele mit ihren Zielen |
| Skript der Fixtures von `solid-check`, falls vorhanden | update | Übernahme und Schreiben |
| Hash-Funktion und Stempel-Prüfung aus `slice-045` | update | Eingangslisten der Sätze, neue Kennungen |
| `stempel/` | update | ein Stempel je Satz |
| `harness/sensors/architecture-check.md`, `harness/README.md` | update | Übernahme benannt, Bindung an die ADR |

Ansatz:

- Kennungen, Vorschlag: `fixtures-<gate>`, etwa `fixtures-architecture-check`.
- Die Eingangsliste steht geschlossen im Eintrag der Spezifikation; die Hash-Funktion liest sie von dort nicht, sondern
  aus ihrer eigenen Eingangsliste, die damit selbst Eingang ist (ADR Nr. 4 c)).

**Plan des Implementer-Laufs** (Stand nach Rebase auf `slice-044`; Tests binden an DoD 1 bis 3 und
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) §Fitness Function):

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/stempel.sh` | update | Verzeichnis der Fixture-Sätze (Kennung, Skript des Laufs, Eingänge, Werte); Werte als Eintrag der Art `w` im Hash; `plan` bezieht die Sätze in Übernahme und Stichprobe ein; neuer Aufruf `satz <Kennung>` entscheidet, fährt, stempelt; `abschluss` führt die Sätze in der Einheitenliste; Rest-Befunde N-1/V-2, V-1, F-4 |
| `tools/repo/gradle.sh` | update | legt vor Gradle die Werte der Sätze (`stempel.sh werte`) im Laufverzeichnis ab; Gradle läuft mit fester Umgebung ohne sie |
| `repo.mk` | update | `architecture-fixtures` ruft `stempel.sh satz fixtures-architecture-check` und läuft nach `test`, dessen Plan es liest |
| `tools/repo/architecture-fixtures.sh` | update | Skript des Laufs; die Beispiele bringen ihre Ziele schon mit (`B06Ziel.kt` usw., geprüft); nach dem Review liest der Lauf den Beispielbaum aus `git ls-files -co --exclude-standard`, wie der Hash (F-1) |
| `spec/specification.md` §7 Anm. 6, Historie | update | `SPEC-513` Nr. 1 bis 4, 6 bis 9: Satz als Einheit, Eingänge, Wert im Hash, Ablauf, `SPEC-082`; V-6 |
| `stempel/` | update | alle Test-Einheiten neu (stempel.sh ist Rahmen), dazu `stempel/fixtures-architecture-check`; eigener Commit |
| `harness/sensors/architecture-check.md`, `harness/README.md` | update | Übernahme benannt, Bindung an die ADR |
| `AGENTS.md` §3.8 | update | Hard Rule nennt das Target des Gates als zweiten Schreiber eines Stempels (ADR Nr. 7) |
| `docs/developer/bauen-und-testen.md` | update | Bedienung: Satz in `make architecture-fixtures` übernommen oder gefahren |

Nachgezogen nach dem Review (`03cdec8`, Stempel `6da6d37`): Der Lauf kopiert aus dem Beispielbaum genau die Dateien,
die `git ls-files -co --exclude-standard` nennt, und zählt dieselbe Liste in der Bestandsprüfung; Hash und Lauf sehen
damit dieselben Pfade (F-1, Verifikation P5, P6), ausgenommen eine gelöschte, noch versionierte Datei (V-1, §7).

Out-of-Scope bleibt §1; `solid-check` (`slice-005`, in `open/`) bekommt nichts außer der allgemeinen Form: ein Eintrag
im Verzeichnis der Sätze und ein Target, das `stempel.sh satz` ruft. Ablauf in `make gates`: `make test` plant alle
Einheiten samt Sätzen und wählt die Stichprobe über alle; der Plan der Sätze liegt unter `build/stempel/saetze`;
`make architecture-fixtures` rechnet den Hash selbst, übernimmt bei passendem Stempel, fährt sonst oder als Stichprobe,
schreibt den Stempel nach `PASS` und löscht ihn sonst. Gegenproben: Eingang geändert → fährt; Projektquelle geändert →
übernommen; falscher Stempel → `stempel-check` rot; `STICHPROBE=fixtures-architecture-check` bei roten Beispielen →
Stempel gelöscht, Exit ≠ 0.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-045` und `slice-047` liegen in `done/`.

`slice-045` bringt Hash-Funktion, Format, Stichprobe und Prüfung; `slice-047` bringt die Beispiele in einem Lauf. Ohne
beide gibt es nichts zu stempeln.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Die Befundmenge eines Satzes hängt an Projektquellen, auch wenn jedes Beispiel
  seine Ziele mitbringt — die Frage geht an den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig; auf dem Closure-Stand übernimmt `make gates` nach einer Änderung allein an Projektquellen jeden
Fixture-Satz (Bericht); Review-Report und Closure-Notiz mit Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Beispiel liest doch eine Projektquelle; sein übernommenes `PASS` hält dann, bis sich der Prüfer ändert oder die
  Stichprobe trifft. — **Ausgang:** entfallen (Begründung in §7).
- `make stempel-check` erkennt einen Fixture-Satz an seiner Kennung; ein Satz anderer Form passiert am Rand ungeprüft
  (`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`). — **Ausgang:** weiter offen: →
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (§7).
- Übernommen aus `slice-045` §7, zu erledigen mit dem Eingriff in `tools/repo/stempel.sh`, weil jede Änderung dort
  alle Einheiten neu fahren lässt: Endet ein Test-Task bei Gradle rot, ohne dass sein Bericht einen Fehler trägt,
  nennt der Bericht die Einheit `gelaufen PASS` bzw. `stichprobe PASS` und schweigt über ihren gelöschten Stempel;
  bei der Stichprobe fehlt die Zeile mit Einheit und Stempel nach ADR Nr. 8 (N-1, V-2). `plan` übernimmt einen
  Stempel mit unbekanntem Feld, den `check` abweist (V-1). Eine mit `STICHPROBE` festgelegte Auswahl steht im Bericht
  wie eine rotierte (F-4). Dazu im Eintrag der Spezifikation `SPEC-513` Nr. 1: Die Kennung nennt `<artifactId>`,
  gebaut ist der Gradle-Projektname, heute gleich (V-6). — **Ausgang** je Teil (§7): N-1/V-2 weiter offen mit
  Trigger; V-1, F-4 und V-6 entfallen.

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

- **Was hat funktioniert:** Die Beispiele von `architecture-check` sind die Einheit `fixtures-architecture-check` mit
  Stempel allein über den Prüfer. Jeder Eingang der Liste fährt den Satz, Projektquelle, Projekt-Build-Datei und Doku
  übernehmen ihn (Verifikation P1 bis P4b); mit allen Projektquellen entfernt bleibt die Befundmenge gleich (P7). Die
  Mitnahmen V-1, F-4 und V-6 aus `slice-045` sind geschlossen (Review Schwerpunkt 3, Verifikation P13).
- **Messung im Closure-Lauf** (§5, V-6): Rechner w1, Stand `450ee69`, Arbeitsbaum allein in `RuleChecker.kt`
  (`blf-rules`) um eine Kommentarzeile geändert, danach zurückgesetzt samt `stempel/`.
  `make gates` Exit 0 in 51,8 s, Last vorher 0,4, nachher 3,4 (der Lauf selbst); Gradle `BUILD SUCCESSFUL in 41s`.
  Der Satz `uebernommen PASS (stempel/fixtures-architecture-check, 0cd9b152…)` in `make test` und in
  `make architecture-fixtures`; 15 von 25 Einheiten übernommen, gefahren die acht Test-Einheiten von `blf-rules` und
  der drei Projekte, die es erreichen, dazu die rotierte Stichprobe (`test-blf-security-jdk21`,
  `test-open-iam-provisioning-jdk25`); `stempel-check: Selbstprobe und Stempel gueltig`. Damit ist der Closure-Trigger
  aus §5 auf diesem Stand erfüllt. Trigger der ADR: unter 60 s, deutlich über einem Viertel übernommen, 0 nicht
  stempelbar.
- **Was ging anders als geplant:**
  - Der Hash nahm ignorierte Dateien unter `build/`, `.gradle/` und `.kotlin/` im Beispielbaum aus, der Lauf kopierte
    und zählte sie (Review F-1, MEDIUM). Korrigiert in `03cdec8`, Stempel `6da6d37`; die Verifikation belegt die
    Schließung (P5, P6). Der Commit-Text nennt für das alte Skript „Exit 2 (Liste) bzw. Befund“: Nachgestellt hat die
    Verifikation nur Exit 1 mit Befund, bei w1 kam Exit 2 mit „ist weder `B<nr>*` noch `build.gradle.kts`“, weil die
    Datei auf `.kt` endete. Rot ist beides.
  - Die Korrektur zu F-1 öffnet einen schmaleren Rand: Eine gelöschte, noch versionierte Beispieldatei fehlt im Hash
    und steht in der Liste des Laufs (V-1).
  - §3 führte `tools/repo/architecture-fixtures.sh` als „unverändert“ und nannte `AGENTS.md` und die Entwicklerdoku
    nicht (F-3, V-2); nachgezogen bei dieser Closure.
- **Reviews:** `docs/reviews/2026-12-01-slice-046.md` (w3, Stand `2add0fe`; 0 HIGH, 2 MEDIUM, 2 LOW, 3 INFO).
  Verifikation `docs/reviews/2026-12-01-slice-046-verifikation.md` (w2, Stand `6da6d37`; DoD bestätigt, 2 LOW, 4 INFO).
  Finding-Klassen im Register (unten).
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-001-geruest-und-gates`: Vertritt ein Stempel einen Lauf, holen Hash und Lauf ihre Dateimenge aus **einer**
  Funktion, nicht aus zwei gleichlautenden Aufrufen; die Korrektur zu F-1 glich die Kommandozeile an, nicht die
  Prüfung auf Vorhandensein, und V-1 ist genau dieser Rest. Dazu als Kandidat für einen neuen Sensor: Der
  `commit-msg`-Hook (`tools/harness/commit-msg-traceability.sh`, getragen von `.githooks/commit-msg`) weist `SPEC-*`
  und `ARC-*` ab und verkörpert so `AGENTS.md` §5 Regel 1; heute hält die Regel allein das Review, nach dem Commit.
  Kein Zielort und kein Herkunfts-Anker: Verkörpert ist mit diesem Slice nichts
  (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Benannte Folge an die Closure von `wave-001-geruest-und-gates`:** F-2 — der Hook-Kandidat oben, als Antwort auf
  `BEO-ALL/struktur-id-in-commit-message`. Kein Code in dieser Closure; ob die Welle oder die nächste ihn baut,
  entscheidet deren Lese-Schritt.
- **Beobachtungs-Register (`../observations/`):**
  - `BEO-ALL/struktur-id-in-commit-message/` neu angelegt (F-2), mit `evidence/slice-047.md` nachgetragen (Review
    F-5 dort, von seiner Closure nur vermerkt) — 2×. Das dritte Auftreten (Review von `slice-043`, F-8) ist benannt,
    nicht gezählt: `slice-043` liegt in `in-progress/`, sein Beleg kommt mit seiner Closure und hebt den Eintrag auf 3×.
  - `evidence/slice-046.md` in `BEO-ALL/plan-tabelle-neben-dem-code` (F-3, V-2) — **3×, erreicht mit diesem Slice die
    Schwelle**; Stand `offen` bis zum Lese-Schritt der Welle.
  - `evidence/slice-046.md` in `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (F-1: der Hash erkennt die Eingänge an
    einer engeren Dateimenge als der Lauf) — 6×, schon über der Schwelle; Stand `offen` bis zum Lese-Schritt.
  - `evidence/slice-046.md` in `BEO-ALL/tragende-stelle-ohne-fall` (V-4, P9b) — 6×, schon über der Schwelle; Stand
    `offen` bis zum Lese-Schritt.
  - `evidence/slice-046.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` (V-1) — 16×, Stand bleibt `verkörpert`.
  - Geprüft und nicht zitiert: `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums` — der Satz hat keinen Glob-Eingang,
    das Review probte beide Formen von `.harness/state` (Schwerpunkt 4). `BEO-ALL/uebergebener-befund-ohne-traeger` —
    die aus `slice-045` übergebenen Punkte hatten hier ihren Träger und sind geschlossen bis auf die halbe N-1 (unten).
    `BEO-ALL/messung-unter-fremdlast` — die Last steht bei jeder Messung. F-4 (Stand-Wort „heute“) hat keine Klasse im
    Register; ein einzelner LOW ohne Wiederholung, benannt unter den Befunden.
- **Folge-Slices:** keine neuen.
- **Befunde je Ausgang:**
  - F-1 (MEDIUM) — **geschlossen** (oben).
  - F-2 (MEDIUM) — **benannte Folge an die Closure der Welle** (oben); die Commits liegen auf `main` und bleiben.
  - F-3 (LOW), V-2 (LOW) — **erledigt** bei dieser Closure (§3).
  - F-4 (LOW) — **weiter offen** mit Trigger: die nächste Änderung an `SPEC-513` Nr. 1, spätestens wenn `slice-005`
    `fixtures-solid-check` dort nennt; dann fällt „heute“ mit der Nennung weg.
  - F-5 (INFO) — **bewusst stehen gelassen:** sichere Richtung wie N-2 aus `slice-045`; über `make` ist `A_CHECK_REF`
    stets gesetzt (Verifikation bestätigt).
  - F-6 (INFO), V-3 (INFO) — N-1/V-2 aus `slice-045` zur Hälfte geschlossen: Der gelöschte Stempel steht mit Grund im
    Bericht, die Stichprobe nennt Einheit, Stempel und Hash (P13b); das Statuswort bleibt `PASS`, wie ADR Nr. 6 es
    aus dem Testbericht nimmt (Lesart A-2 der Closure von `slice-045`). **Weiter offen** mit Trigger: der nächste
    Eingriff in `tools/repo/stempel.sh`.
  - F-7 (INFO) — **bewusst stehen gelassen:** `SPEC-513` Nr. 6 legt die Wahl in `make test` fest; `make gates` fährt
    beide Targets.
  - V-1 (LOW) — **weiter offen** mit Trigger: der nächste Eingriff in `tools/repo/architecture-fixtures.sh` oder ein
    Lauf, der an einer gelöschten, noch versionierten Beispieldatei mit `ERROR` endet. Richtung sicher: der Lauf wird
    nicht grün, der Stempel ist gelöscht.
  - V-4 (INFO) — **weiter offen:** → `BEO-ALL/tragende-stelle-ohne-fall` (oben); die Eingangsliste hält das Review.
  - V-5 (INFO) — **weiter offen** mit demselben Trigger wie V-1: Der Kopfkommentar des Laufskripts nennt den
    Beispielbaum nicht (`AGENTS.md` §3.7).
  - V-6 (INFO) — **erledigt:** Messung oben.
- **Risiken aus §6:**
  1. Beispiel liest eine Projektquelle — **entfallen:** Ohne alle Projektquellen bleibt die Befundmenge gleich (P7);
     ein Verstoß in einer Projektquelle wirkt auf die Kopie nur so, wie `architecture-check` ihn im selben Lauf meldet
     (Review Schwerpunkt 2, P10), das akzeptierte Negativ der ADR §Konsequenzen.
  2. Satz anderer Form passiert `make stempel-check` — **weiter offen:** → `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`.
     In dieser Form nicht eingetreten: Es gibt allein `fixtures-architecture-check` (P11, P12); dieselbe Klasse trat
     an anderer Stelle auf (F-1, Register oben).
  3. Übernommen aus `slice-045`, je Teil:
     - N-1/V-2 — **weiter offen** mit Trigger (F-6, V-3 oben).
     - V-1 — **entfallen:** behoben; Stempel mit unbekanntem Feld werden nicht übernommen (Review Schwerpunkt 3, P13).
     - F-4 — **entfallen:** behoben; der Bericht trennt „Stichprobe fest nach STICHPROBE“ von „Stichprobe rotiert“.
     - V-6 — **entfallen:** behoben; `SPEC-513` Nr. 1 nennt den Gradle-Projektnamen.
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

**Vorgelagert — offene Beobachtungen sichten:** Register in `*` durchgegangen, ein Treffer:
`BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (2×), als Risiko in §6. Liefert schon `slice-045` den dritten Beleg, ist
der Eintrag bei Start dieses Slice eine Lücke mit eigenem Slice, und dieser Slice nennt ihn. Die übrigen Einträge
betreffen Spec-Review, Regeln, Ports und Messaufbau, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
