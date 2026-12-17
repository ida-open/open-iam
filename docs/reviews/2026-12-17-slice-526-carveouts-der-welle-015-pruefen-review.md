# Review-Report: slice-526 — 2026-12-17

**Review-Art:** Plan- und Code-Review (Doku-Diff) gegen Slice-Plan, Carveout-Akten, Baseline-Regelwerk und
Konventionen.

**Gegenstand:** `slice-526` (Audit-Kennung `slice-CO-AUDIT-wave-015-restabdeckung`), Diff `69a700f04..ca1a5c7ef`.
Tragend sind `b3d79d20c` (Plan) und `ca1a5c7ef` (Auditblock, Akten, Index); `2625e7e94`, `fb42b6d2f`, `ba575facf` und
`6369314fb` sind Lifecycle-Moves und Verweis-Nachzüge. Mitgelesen: `89d318062` setzt im Plan allein das Kästchen der
drei Paarungen in §2. `21733ab3d` ändert den Plan von `slice-526` nicht; der Commit liegt vor dem Plan-Commit und
legt `slice-527` an.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-17

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-526` §1 bis §8; `wave-015-restabdeckung`; Ergebnisnotiz der Welle (Block „Carveouts“).
- CO-002, CO-008 und der Index `docs/plan/carveouts/README.md` auf `ca1a5c7ef`.
- Diff der Welle seit dem letzten Audit: `git diff ada0ed7ed..69a700f04` (Kotlin, SQL, Ressourcen, Lifecycle unter
  `docs/plan/planning/`); dazu `git diff 3fc7ea0d2..69a700f04 -- '*.kt'`.
- Träger: `slice-048`, `slice-058`, `slice-249` (in `done/`); `slice-057`, `slice-073`, `slice-246`, `slice-247`,
  `slice-250`, `slice-296`, `slice-297`, `slice-354`, `slice-381`, `slice-488` (in `open/`); `slice-454` (in
  `in-progress/`); `wave-004-kern` §4 und §Anschlussbedingungen.
- Vorbild `slice-484` mit seinem Review (Archiv von `wave-011-testabdeckung`).
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md).
- `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Carveout-Audit-Slice, §Ziel-Form: Carveout und §Regeln gegen
  typische Fehlannahmen.
- `AGENTS.md` §3.3 und §3.7.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills; je Finding ein Block statt einer Tabellenzeile, damit jede Zeile in 120
Zeichen bleibt.

### F-1 — LOW

- **Befund:** §7 sagt für CO-008, die Träger der offenen Punkte stünden in `open/` und `slice-454` in `in-progress/`.
  Die Akte führt für R-6b, R-34b und R-41b ausdrücklich „kein Slice“ und für R-37, R-39, R-40, R-44 und R-45 eine
  Zeile der Roadmap als Träger; deren Trigger sind nicht eingetreten.
- **Quelle:** Maintainability; `AGENTS.md` §3.7 (Zustand und Beleg); `v7.0.0` ·
  `regelwerk/modul-07-carveouts.md` §Regeln gegen typische Fehlannahmen („Slice schlägt Memo“).
- **Pfad:** `slice-526` §7 · „die Träger stehen in `open/` und“.
- **Verifizierbar:** nein — Review; Probe: `grep -n "kein Slice" docs/plan/carveouts/CO-008-*.md`.
- **Klasse:** Quantor über Träger weiter als die Akte.

### F-2 — INFO

- **Befund:** §7 und die Ergebnisnotiz nennen die Tabelle von CO-008 „Register“. Im Repo heißen so das
  Beobachtungs-Register und das Bedrohungsregister. Die Zahl 49 zählt alle Zeilen `R-*` einschließlich der
  aufgelösten; sie stimmt, sagt aber nichts über die offenen Punkte.
- **Quelle:** Maintainability.
- **Pfad:** `slice-526` §7 · „Das Register führt 49 Kennungen.“
- **Verifizierbar:** ja — `grep -oE '^\| R-[0-9]+b?' docs/plan/carveouts/CO-008-*.md | sort -u | wc -l` ergibt 49.
- **Klasse:** —

### F-3 — INFO

- **Befund:** Der Ausgang zu CO-002 begründet sich mit dem unberührten Keycloak-Connector. Die Geltungs-Konfiguration
  der Akte nennt `Secrets.kt` in `blf-api`, der Geltungsbereich die Basiskomposition; die Belegung aus Trigger 3 liegt
  in `blf-security`. Keine dieser Stellen ändert die Welle, der Ausgang trägt (Negativbefund unten).
- **Quelle:** Maintainability; CO-002 §Geltungs-Konfiguration.
- **Pfad:** `slice-526` §7 · „Der Diff der Welle berührt den Keycloak-Connector nicht“.
- **Verifizierbar:** ja — `git diff --name-only ada0ed7ed..69a700f04 -- '*.kt'` führt allein
  `blf-persistence-postgresql`.
- **Klasse:** —

### F-4 — INFO

- **Befund:** Die neuen Geschichtszeilen beider Akten verlinken den Auditblock über den Pfad `in-progress/` von
  `slice-526`. Beim Übergang nach `done/` zieht `make slice-mv` sie nach; bei `slice-484` ist das so geschehen. Keine
  Aktion im Review.
- **Quelle:** `AGENTS.md` §3.3; `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Lifecycle als State Machine.
- **Pfad:** CO-008 §Geschichte · `[Audit in Slice 526 §7](../planning/in-progress/slice-526`.
- **Verifizierbar:** ja — `make docs-check` nach dem Move.
- **Klasse:** Lifecycle-Pfad in fremder Akte.

### F-5 — INFO

- **Befund:** §7 nennt den Gegenstand von `slice-297` nach `slice-492` unverändert. Das stimmt für den Gegenstand;
  `slice-492` fügte aber §4 von `slice-297` die Startbedingung „`slice-296` liegt in `done/`“ hinzu. Der Träger von
  R-13 (Activities) und der registrierten Activities aus R-12 startet damit erst nach `slice-296`.
- **Quelle:** CO-008 Zeilen R-12 und R-13.
- **Pfad:** `slice-526` §7 · „ihr Gegenstand als Folge-Träger ist unverändert“.
- **Verifizierbar:** ja — `git diff ada0ed7ed..69a700f04 -- docs/plan/planning/open/slice-297-*`.
- **Klasse:** —

## Negativbefunde

- **Kernfrage CO-002 „bleibt aktiv“:** geprüft, ohne Befund. `slice-048`, `slice-058` und `slice-249` liegen in
  `done/`, `slice-250` in `open/` ohne Änderung in der Welle; Trigger 3 ist für die Gegenstelle nicht eingetreten.
  `Secrets.kt`, die Basiskomposition und die Belegung in `blf-security` ändert die Welle nicht.
- **Kernfrage CO-008 „bleibt aktiv, 49 Kennungen“:** geprüft, ohne Befund außer F-1 und F-2. Code ändert seit
  `ada0ed7ed` allein `slice-350` (drei Commits) in `blf-persistence-postgresql`, 17 Dateien unter `src/main`, keine
  SQL- oder Ressourcendatei. Die Tabelle nennt dort allein R-7 (`PostgresStores.kt`), aufgelöst mit `slice-059`; R-31
  nennt `OutboxStore.append` in `AssignmentGate`, nicht `PostgresOutboxStore`. `git diff 3fc7ea0d2..69a700f04 --
  '*.kt'` ist leer: Nach dem Move von `slice-350` nach `done/` ändert die Welle keinen Kotlin-Code mehr.
- **Folge-Slice in `done/`:** geprüft, ohne Befund. Von `ada0ed7ed` bis `HEAD` gehen allein `slice-484`, `slice-485`,
  `slice-489` bis `slice-492` und `slice-350` nach `done/`; keiner ist Träger eines offenen Punkts von CO-002 oder
  CO-008. Die Träger aus Akte und §Anschlussbedingungen von `wave-004-kern` liegen unverändert in `open/` bzw.
  `in-progress/`.
- **Trennung Beginn/Auflösung (§6-Risiko):** geprüft, ohne Befund. `slice-454` gilt als eingetretener Starttrigger
  zu R-46, nicht als Auflösung; den ausführenden Slice `slice-488` nennen §7, Akte und `wave-004-kern` §4. Damit ist
  `BEO-ALL/uebergebener-befund-ohne-traeger` in diesem Audit eingehalten.
- **Prüfdatum und Index:** geprüft, ohne Befund. CO-002, CO-008 und beide Indexzeilen führen 2026-12-17; der Index
  nennt zwei aktive und sechs aufgelöste Akten wie das Verzeichnis. Spalten Folge-Slice und Trigger sind unverändert
  und gleich dem Kopf der Akten.
- **Auditstand:** geprüft, ohne Befund. `69a700f04` und `ada0ed7ed` liegen auf `origin/main`; `ada0ed7ed` ist der
  Closure-Commit von `slice-484`, also der Stand des letzten Audits.
- **Modul 7, DoD des Audit-Slice:** geprüft, ohne Befund. Beide Akten sind älter als zwei Wellen und ausdrücklich als
  weiter gültig bestätigt; kein Trigger einer ganzen Akte ist eingetreten, kein Move nach `carveouts/done/` fällig.
- **Lifecycle-Commits** `2625e7e94`, `ba575facf`: reine Moves (R100); die Verweis-Nachzüge stehen getrennt
  (`AGENTS.md` §3.3). Geprüft, ohne Befund.
- **Plan §1 bis §8 gegen DoD:** geprüft, ohne Befund. Keine DoD-Zeile sagt zu, was §1 ausschließt; das Kästchen der
  Paarungen setzt die Wellen-Closure in `89d318062`.
- **Zustandsfelder der Akten** (`AGENTS.md` §3.7): geprüft, ohne Befund. `Letzte Prüfung` nennt ein Datum, die
  Geschichtszeilen nennen Zustand und Beleg.
- **Decken-Regel:** nicht berührt; der Diff ändert kein Spec-Dokument.
- **Code unter `blf/` und `iam/`:** nicht Gegenstand; allein gelesen, um die Aussagen von §7 zu prüfen. Ob `slice-350`
  neue Abweichungen von der Spezifikation baute, prüfen dessen Review und Verifikation, nicht dieser Audit.
- **Ergebnisnotiz `wave-015-restabdeckung-results.md`:** nur der Block „Carveouts“ gelesen; er gibt §7 wieder.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Quantor über Träger weiter als die Akte · Lifecycle-Pfad in fremder Akte

## Verdikt

**Merge-blockierend:** nein. Die Ausgänge „CO-002 bleibt aktiv“ und „CO-008 bleibt aktiv, 49 Kennungen“ stimmen mit
dem Diff der Welle: Code änderte allein `slice-350` in `blf-persistence-postgresql`, dort steht nur das aufgelöste R-7,
und kein Folge-Slice eines offenen Punkts erreichte `done/`. F-1 ist eine zu weite Formulierung in §7, F-2 bis F-5
sind Hinweise.

**Übergabe:** F-1 geht an den Implementer (Rückkante Review → §7); Annahme oder Begründung genügt, eine Nachschau ist
nicht verlangt. Die Finding-Klassen gehen in die Slice-Closure §7. Dieser Report ersetzt keine Verifikation gegen die
DoD (Übernahme in die Ergebnisnotiz, `make gates`, `make stempel-check`).
