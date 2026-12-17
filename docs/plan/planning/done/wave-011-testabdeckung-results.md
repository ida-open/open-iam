# Welle wave-011-testabdeckung — Testabdeckung — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-011-testabdeckung
**Abschluss:** 2026-12-17
**Verantwortlich:** Claude (Planner), Entscheidungen beim Menschen

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- **Zeilenabdeckung:** 21 Module mit Hauptcode außer den Testkits erreichen das Ziel von 80 % nach `SPEC-538` allein
  mit `make test` ([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)), von `blf-archive-postgresql`
  mit 80,9 % und `referenzanwendung` mit 80,6 % bis `open-iam-identity` mit 99,7 %. Jede Untergrenze in `SPEC-539`
  steht nach der Sperrklinke
  ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7); `make coverage-check`
  empfiehlt auf dem Closure-Stand keine weitere Anhebung. `blf-persistence-postgresql` steht bei 71,6 % (2.319/3.240)
  mit Untergrenze 70; das Ziel trägt `slice-350` in `wave-015-restabdeckung` (Umplanung unten).
- **Abdeckung der Festlegungen:** `make spec-abdeckung` erzeugt die Matrix aus `@spec`-Tags im Testquelltext
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), `slice-342`). Das Werkzeug prüft
  die Existenz der Stelle eines Tags ([ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md),
  `slice-443`), Fallkennungen gegen die Spezifikation und Vertragsberichte
  ([ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md), `slice-450`, `slice-451`) und den
  Integrationsnachweis je Einheit
  ([ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md), `slice-432`); der Selbsttest
  ist ein gestempelter Fixture-Satz (`slice-464`). Der Bestand ist getaggt: Unit (`slice-418` bis `slice-425`,
  `slice-445`, `slice-447`, `slice-449`, `slice-459`), Integration (`slice-426`) und E2E (`slice-429`, `slice-431`).
  Die [Matrix](../../../developer/spec-abdeckung.md) führt 703 Positionen mit Fällen und 488 ohne Nachweis.
- **Gates:** `make solid-check` prüft unabhängig von Pfadlänge und Dateizahl (`slice-371`).
- 77 Slices liegen in `done/`, dazu der Carveout-Audit `slice-484`.

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Erst die Entscheidung über die Bezugsgröße (`slice-327`, `slice-328`), dann die Modul-Slices: Kein Modul-Slice
  stritt über die Messung.
- Die Sperrklinke nach Nr. 7 der [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md):
  Jede Anhebung folgte einer Messung, und keine Untergrenze sank.
- Die Referenzanwendung kam in acht kleinen Etappen von 19,2 % auf 80,6 % (`slice-351` bis `slice-353`,
  `slice-465` bis `slice-469`), jede mit gemessenem Rest.
- Nach dem Neuschnitt zählte der Planner Nachtag-Slices gleicher Art und Testumgebung bis etwa 40 bis 60 Dateien
  zusammen; die Regel steht seit dieser Welle in `.claude/commands/plan-welle.md`.

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- Die Welle wuchs auf 78 Slices. Der Neuschnitt vom 2026-12-10 teilte die großen Module; der
  Nachtag des Bestands (`slice-410`) zerfiel nach Quellsatz und Modul in 18 Slices; die Werkzeug-Slices an der Matrix
  (`slice-432`, `slice-442`, `slice-443`, `slice-450`, `slice-451`, `slice-464`) kamen aus Befunden der Nachtag-Slices.
- `blf-persistence-postgresql` erreicht das Ziel nicht. Die Trennung der JDBC-Bindung (`slice-474`, `slice-478`,
  `slice-482`) und neue Unit-Fälle (`slice-480`, `slice-483`) brachten die Persistenz von 23,2 % auf 71,6 %; für die
  fehlenden 273 Zeilen fand `slice-350` keinen Zuschnitt, der sie rechnerisch erreicht.
  **Umplanung am 2026-12-17 (Entscheidung des Operators):** `slice-350`, das Ziel der Persistenz und die 488 Positionen
  ohne Nachweis gehen an die Roadmap-Zeile `wave-015-restabdeckung`; der Closure-Trigger der Welle in §3 und ihr
  Out-of-Scope ziehen nach (Drift-Log der Roadmap). Die Ziele in `SPEC-538` und die Untergrenzen bleiben unverändert.
- Die Matrix sollte jede Festlegung ohne Nachweis einem Test, einer Spec-Lücke oder einem Gate zuordnen. Belegt sind
  dabei die Tabellen in §3 der Welle; der Rest von 488 Positionen hängt überwiegend an Produktpfaden der Wellen 004 bis
  008 und an der Entscheidung über den strengen Modus (`slice-485`).
- Dieselbe Befundklasse am Tag kehrte trotz sieben geschärfter Prosa-Regeln in §5 der Welle wieder
  (`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`, 33 Belege). Ausgang unten.

## Trigger-Audit

- **Carveouts:** Der Carveout-Audit `slice-484` prüfte am 2026-12-16 auf dem veröffentlichten Stand `a1a86851b` beide
  aktiven Akten:

  | Carveout | Ausgang | Verbleibender Nachweis |
  |---|---|---|
  | [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Weiter aktiv. `slice-249` belegt Orte und Zugangsdaten je Mandant; die Bedingungen 1 und 2 tragen `slice-048` und `slice-058`. | `slice-250` trägt Gegenstellenbindung und Tokenabruf aus Trigger 3. |
  | [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Weiter aktiv. Das Register führt 49 Kennungen. | Die Akte nennt die Träger in den Wellen 004, 005 und 006. Der Eintritt für R-46 betrifft den begonnenen `slice-454`. |

  Der Anspruch von `slice-454` nennt `RecalculationRunner.kt`; der produktive Stand führt für `transactionAttempts`
  weiter `require`. Der Starttrigger gilt für alle fünf Klassen der Zeile; den Auflösungsbeleg zu `SPEC-445`
  trägt `slice-488` in `wave-004-kern` (Review von `slice-484`, F-1). Für R-16 belegt die Verifikation
  von `slice-300` die Serialisierung des Rollenentzugs über `assignmentRevision` in `AssignmentGate.end`; `slice-057`
  trägt die übergreifende Sperrfolge. Der [Index](../../carveouts/README.md) weist zwei aktive und sechs aufgelöste
  Akten aus, beide aktiven Akten und der Index tragen das Prüfdatum. Keine Akte nimmt ein Gate aus.
- **Gates mit Reifestufen:** keine fällig. Die Untergrenzen von `make coverage-check` setzt die Sperrklinke; der Lauf
  auf dem Closure-Stand empfiehlt keine Anhebung. Fünf JDBC-Klassen sind nach Nr. 8 der
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ausgenommen, die größte mit 29 Zeilen.
  Alle Module von `d-check` sind aktiv.
- **ADRs:**
  - [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md): **Trigger eingetreten** —
    eine Messdatei mit passendem Hash trägt eine Klassen-Kennung, die nicht zur übersetzten Klasse passt. Auf `main`
    (`b9f5d0294`) endete `make coverage-check` mit `fremde-kennung` für `PostgresOutboxStore` in den Messdateien
    `test-blf-persistence-postgresql-jdk21` und `test-referenzanwendung-jdk21`; die Klasse war in der Arbeitskopie
    inkrementell neu übersetzt. Ein frischer Worktree auf `3ff282526` war grün. Die Entscheidung gilt weiter, Träger der
    Neubewertung ist `slice-486`. Messdateien unter `stempel/` zusammen 690 KB, unter 5 MB.
  - [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): **Trigger weiter eingetreten** — `make gates`
    mit gültigen Stempeln braucht im Mittel über 60 s; die Vergleichsläufe aus `slice-464` dauerten 405 s und 438 s.
    Eingetreten seit der Closure von `wave-012-teststufen`, eine Welle zuvor. Träger der Folge-Entscheidung ist
    `slice-487`. Die Übernahme trägt: 47 von 49 stempelbaren Einheiten auf `main`.
  - [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md): **Trigger eingetreten** — die
    Slices für das Nachtaggen sind geschlossen; der strenge Modus ist zu entscheiden. Träger `slice-485` in
    `wave-015-restabdeckung`, er wägt auch F3. Der Trigger des Selbsttests ist mit `slice-464` erledigt. Ergebnisse von
    Integration oder E2E sind ohne Testumgebung weiter nicht lesbar; nicht eingetreten.
  - [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md): kein Trigger eingetreten. Fünf JDBC-Klassen
    ausgenommen (Grenze zehn), keine über 50 Zeilen; die E2E-Targets laufen zusammen unter 20 Minuten (Verifikation);
    kein Modul hielt in zwei aufeinanderfolgenden Closures fest, dass es keine Fälle ohne Testumgebung fand. Ob ein
    Modul seine Festlegungen allein über E2E belegt, wertet die Matrix nicht je Modul aus; das bleibt Teil von
    `slice-485`.
  - [ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md),
    [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md),
    [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
    [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md),
    [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md) und
    [ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md): kein Trigger eingetreten.
    `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` bekam in der Welle keinen Beleg; die E2E-Läufe der Closure sind
    grün.
  - [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md): kein Trigger eingetreten. 13 der 78 Slices der
    Welle nennen einen E2E-Lauf mit Exit 0; die übrigen änderten Testquellen oder Dokumente ohne Auslöser.
- **Hard Rules:** Die Regeln in §5 der Welle mit dem Auflösungs-Trigger „Closure dieser Welle“ (seit `slice-334`,
  `slice-418`, `slice-419`, `slice-420`, `slice-422`, `slice-424`, `slice-445`, `slice-447`) enden mit dieser Closure;
  ihr Kern zum `@spec`-Tag gilt weiter als permanente Regel (Steering-Loop unten), der Schluss einer Befundklasse über
  den Code steht seit `slice-330` in den Rollen-Typen. Die Regeln mit Auflösungs-Trigger in `AGENTS.md`, `.claude/` und
  `.harness/skills/reviewer.md` warten auf die Annahme einer ADR im Status `Proposed`, auf die Ablösung einer
  angenommenen ADR oder auf eine Signaturprüfung beim Schreiben der Prüfsummen; keiner ist eingetreten. 0 fällig.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

Gelesen ist jeder Eintrag mit drei oder mehr Belegen und dem Stand `offen`. Jede Regel trägt
`· seit wave-011-testabdeckung`, Durchsetzung Review und Verifikation, permanent.

- **Implementer-Ablauf** ergänzt: Ein `@spec`-Tag nennt allein die Teile, die der Rumpf prüft; ein Klassen-Tag gilt
  nur, wenn jeder Fall ihn prüft; jeder neu gesetzte oder geänderte Tag wird vor dem Commit gegen den Rumpf gelesen;
  eine Kennung aus der ersten Spalte einer Tabelle der Spezifikation wird als Tag geführt.
  — liegt in `.claude/commands/implement-slice.md Schritt 18`.
  Auslöser: `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (33 Belege, zuletzt `slice-471`) und
  `BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung` (`slice-418`, `slice-423`, `slice-424` — 3×). Die
  Prosa-Form ist ausgeschöpft. Ein Sensor, der den Rumpf gegen den Wortlaut liest, ist nicht möglich: Das ist ein
  Urteil. Ob Mutationsproben als Beleg der Tags taugen (Alternative F3 der Entscheidung zur Matrix), wägt `slice-485`.
- **Planner-Typ** ergänzt: Eine DoD-Zeile zu einem Pflichtlauf nennt die auslösende Stelle der Spezifikation, statt
  die Pflicht in eigener Form zu wiederholen.
  — liegt in `.claude/agents/planner.md In diesem Repo`.
  Auslöser: `BEO-ALL/dod-verlangt-mehr-als-die-spezifikation` (`slice-333`, `slice-334`, `slice-346`, `slice-360` —
  4×).

`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (6×) steht auf `geplant`: `slice-485` entscheidet, wie ein Gate die
veraltete Matrix erkennt. `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` (6×) ist gestrichen: Der Bestand ist
abgearbeitet, und ein weiteres Nachtaggen ist nicht geplant.

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*. Danach führt kein Eintrag mit drei oder mehr Belegen den Stand `offen`.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

- `slice-350` (Ausgang, Policy-Daten und Mandanten der PostgreSQL-Persistenz abdecken) in `wave-015-restabdeckung`.
- `slice-485` (Strengen Modus der Abdeckung der Festlegungen entscheiden) in `wave-015-restabdeckung`.
- `slice-486` (Klassen-Kennung der Messdatei bei inkrementeller Übersetzung entscheiden), wellenlos.
- `slice-487` (Laufzeitschwelle von `make gates` entscheiden), wellenlos.
- `slice-488` (Budgets unter eins als Installationsfehler abweisen) in `wave-004-kern`, Träger von `CO-008` R-46.
- Die Positionen ohne Nachweis, die an Produktpfaden hängen, tragen die Slices, die §3 der Welle nennt
  (`slice-073`, `slice-296`, `slice-297`, `slice-315`, `slice-316`, `slice-317`, `slice-463`), und die Roadmap-Zeilen
  von `wave-005-iam` bis `wave-008-release`.

**Bestand:** Der einzige wellenlose Slice in `open/` vor dieser Closure, `slice-412` (offene Fragen der
Betreiberbindung entscheiden), teilt weder Auslöser noch Regel-Klasse mit einem Slice dieser Welle; bestätigt, seine
Aufnahme entscheidet der Planner mit der Antwort des Operators. Die übrigen Slices in `open/` gehören zu offenen oder
geplanten Wellen, deren Closure sie liest.

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

Alle Läufe auf frischem Worktree des Closure-Stands, nacheinander mit Speicherdeckel.

- `make gates` Exit 0 auf `3ff282526` (Stand nach dem Carveout-Audit, ohne die Dokumente dieser Closure):
  `make coverage-check` meldet 22 Module, keines unter der Untergrenze; `make contract-test` 558 Fälle `PASS`.
  Der Lauf auf dem Stand des Self-Close-Commits steht im Gate-Nachweis des Repos.
- Auf `11f774275`: `make e2e-embedded` Exit 0 (281 s), `make keycloak-e2e-embedded` Exit 0 (143 s),
  `make integration-test` Exit 0 (54 s, fünf Einheiten `PASS`, davon eine als Stichprobe),
  `make spec-abdeckung` Exit 0 (2.383 Fälle mit Kennung, 488 Festlegungen ohne Nachweis, 0 Befunde; die
  eingecheckte Matrix blieb unverändert).
- `make e2e-report` endet mit Exit 1: 53 Anforderungen, davon 41 ohne bestandenes Szenario; 185 E2E-Fälle ohne
  Szenario-Kennung. Das ist der Stand der Release-Abnahme nach `SPEC-283` Nr. 4, kein Gate; die Szenarien tragen die
  E2E-Slices von `wave-007-kompositionen` (etwa `slice-456`, `slice-458`) und `slice-153` in `wave-004-kern`.
- Verifier-Bericht unter `docs/reviews/` für jeden Slice der Welle; `slice-425`, `slice-427`, `slice-428` und
  `slice-430` tragen statt dessen die Zeile `Gegenstand:`.

