# Verifikation zu Slice 484 — 2026-12-17

**Review-Art:** Verifikation der Definition of Done gegen Plan, Carveout-Akten und Ergebnisnotiz der Welle.

**Gegenstand:** `slice-484` (Audit-Kennung `slice-CO-AUDIT-wave-011-testabdeckung`) auf den committeten Ständen
`c0da6ac7c`, `3ff282526` und `11f774275` (lokaler `main`, noch nicht auf `origin/main`) sowie den gestagten Änderungen
der Closure (`git diff --cached`, 2026-12-17, nicht committet). Geprüfter Prüfstand des Audits: `a1a86851b`
(auf `origin/main`). Rein lesend.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-17.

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

- `slice-484` §1 bis §8 (gestagter Stand); Review von `slice-484` (2026-12-17) samt Nachschau.
- CO-002, CO-008 und der Carveout-Index `docs/plan/carveouts/README.md`; `docs/plan/carveouts/done/`.
- Ergebnisnotiz `wave-011-testabdeckung-results.md` §Trigger-Audit, §Steering-Loop-Einträge, §Folge-Slices,
  §Verifikation.
- Träger: `slice-048`, `slice-058`, `slice-249`, `slice-300` (in `done/`), `slice-057`, `slice-250`, `slice-485` bis
  `slice-488` (in `open/`), `slice-454` (in `in-progress/`); `wave-004-kern` §Slices und §Anschlussbedingungen.
- Code: `init` von `ObjectTransactions.kt`, `RecalculationRunner.kt`, `RulePackageCatalog.kt`, `SchemaQuery.kt`,
  `ProcessKernel.kt`.
- `BEO-ALL/uebergebener-befund-ohne-traeger` (`state.md`, `evidence/slice-484.md`).
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md).
- `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Carveout-Audit-Slice; `v7.0.0` · `regelwerk/modul-11-verification.md`.

## Plan- und DoD-Abgleich

| DoD-Zeile | Ausgang | Nachweis |
|---|---|---|
| 1 — jeder aktive Carveout gegen Prüfstand, Trigger und Folge-Träger geprüft; Akten und Index mit demselben Prüfdatum | erfüllt | Aktiv sind genau CO-002 und CO-008 (Index, Kopf `Status: Aktiv.`). Beide Köpfe und beide Index-Zeilen führen `Letzte Prüfung: 2026-12-16`. Der Prüfstand `a1a86851b` liegt auf `origin/main`. Die Geschichtszeile vom 2026-12-17 in CO-008 ist ein Nachtrag zum Audit vom 2026-12-16 (Review F-1, F-2), kein neuer Prüftermin; das Prüfdatum bleibt damit einheitlich. |
| 2 — Statusausgang je Akte ausdrücklich bestätigt; Auditblock in §7 trägt den Beleg | erfüllt | §7: CO-002 „Weiter aktiv“ mit Träger `slice-250` (Trigger 3); CO-008 „Weiter aktiv“, 49 Kennungen. Selbst gezählt: CO-008 führt 49 eindeutige Zeilen `R-*`. Die Aussage „weiter `require`“ stimmt: alle fünf `init` weisen mit `require` ab (`RecalculationRunner.kt` Z. 85/86). Die Trennung Beginn/Auflösung hält: R-46 ist nicht als aufgelöst markiert. |
| 3 — Ergebnisnotiz enthält den Auditblock vor dem reinen Wellen-Move | erfüllt | Die gestagte Ergebnisnotiz §Trigger-Audit, Punkt *Carveouts*, trägt Datum, Prüfstand, beide Ausgänge mit verbleibendem Nachweis, R-46 mit `slice-488`, R-16 mit `slice-300`/`slice-057` und den Indexstand. Die flache Welle-Datei liegt noch in `docs/plan/planning/`; der Move steht aus. Inhaltsabgleich siehe unten. |
| 4 — `make gates` und `make stempel-check` grün auf dem exakten Lieferstand; getrennte Review- und Verifier-Berichte | `make gates`/`make stempel-check`: **durch Closure-Lauf zu belegen**; Berichte: erfüllt | Vom Aufrufer belegt ist ein grüner Lauf im frischen Worktree auf `3ff282526`; der Lieferstand liegt danach. Eigenlauf `make docs-check` auf dem Arbeitsbaum: Exit 1, ein Befund (V-1). Review-Report und dieser Bericht liegen getrennt unter `docs/reviews/`. |
| 5 — Closure-Notiz mit Risikoausgang, Registersichtung und Steering-Loop-Eintrag | erfüllt mit Hinweis | §7 trägt **Risikoausgang**, Registersichtung und Steering-Loop mit Beleg `evidence/slice-484.md` unter `BEO-ALL/uebergebener-befund-ohne-traeger` (Datei liegt gestagt vor). Der Risikoausgang nennt keine der drei Klassen ausdrücklich (V-4). |
| 6 — drei Paarungen von der Wellen-Closure geprüft | Wellen-Closure | Zugeordnet; nicht Gegenstand dieser Verifikation. |

**Abgleich mit Abgrenzung des Plans.** §1 schließt Produktauflösung und den frischen Abschlussstand der Welle aus. Keine
DoD-Zeile sagt eines davon zu; die Gate-Zeile gilt dem Lieferstand dieses Slice. Ohne Befund.

## Kernfragen

**Beide aktiven Carveouts mit Prüfdatum und Ausgang.** Ja. CO-002: `2026-12-16`, weiter aktiv, `slice-249` (Orte und
Zugangsdaten je Mandant), Bedingungen 1 und 2 über `slice-048` und `slice-058` — alle drei liegen in `done/`;
`slice-250` liegt in `open/`. CO-008: `2026-12-16`, weiter aktiv; R-16 über die Verifikation von `slice-300`
(Datei vorhanden), Sperrfolge bei `slice-057` (in `open/`).

**Jeder eingetretene Trigger mit ausführendem Slice als Datei.** Ja.

| Eingetretener Trigger | Ausführender Slice | Datei |
|---|---|---|
| CO-008 R-46 (Start eines Slice, der eine der fünf Klassen ändert: `slice-454`) | `slice-488` in `wave-004-kern` | `docs/plan/planning/open/slice-488-…` vorhanden; Ziel nennt alle fünf Klassen, `SPEC-445`, Budget 0 und −1; Start nach `done/` von `slice-454`. Genannt in CO-008 Zeile R-46, `wave-004-kern` Slice-Tabelle, Roadmap-Drift-Log, Ergebnisnotiz §Folge-Slices. |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (fremde Klassen-Kennung der Messdatei) | `slice-486` | in `open/` vorhanden |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Laufzeit `make gates` über 60 s) | `slice-487` | in `open/` vorhanden |
| [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nachtag-Slices geschlossen) | `slice-485` | in `open/` vorhanden |

`slice-454` nennt weder R-46 noch `SPEC-445` (geprüft per `grep`); die Zuordnung zu `slice-488` ist damit nötig und
gegeben. `slice-350` als abgegebener Rest liegt in `open/`.

**Index (2 aktiv, 6 aufgelöst).** Stimmt. Aktiv: CO-002, CO-008 (je eine Datei in `docs/plan/carveouts/`). Aufgelöst:
CO-001, CO-003 bis CO-007 — sechs Zeilen, sechs Dateien in `done/`.

**Auditblock der Ergebnisnotiz inhaltsgleich mit §7.** Inhaltsgleich in allen tragenden Aussagen: Datum, Prüfstand,
beide Ausgänge mit verbleibendem Nachweis, R-46 für alle fünf Klassen mit `slice-488`, R-16 mit `slice-300` und
`slice-057`, Indexstand mit Prüfdatum. Abweichungen in der Formulierung, ohne geänderte Aussage:

- §7 nennt die seit der Anlage abgeschlossenen Wellen 002, 003 und 012; die Ergebnisnotiz nicht.
- §7 „Der geprüfte Eintritt für R-46“; die Ergebnisnotiz „Der Eintritt für R-46“.
- §7 nennt SPEC-080 bis SPEC-082 als Ausnahmevertrag der Gates; die Ergebnisnotiz verdichtet auf „Keine Akte nimmt
  ein Gate aus“ (deckt sich mit dem Index).
- §7 zitiert Review F-1 und F-2; die Ergebnisnotiz nur F-1.

Risikoausgang und Steering-Loop aus §7 gehören nicht zum Auditblock; die Ergebnisnotiz führt im Steering-Loop nur
Einträge mit drei oder mehr Belegen und dem Stand `offen`. `BEO-ALL/uebergebener-befund-ohne-traeger` steht auf
`verkörpert` und fällt damit nicht darunter.

## Befunde

| ID | Kategorie | Befund | Pfad | Ausgang |
|---|---|---|---|---|
| V-1 | MEDIUM | `make docs-check` auf dem Arbeitsbaum endet mit Exit 1: `roadmap.md:11 wave-011 wave-drift` — die gestagte Roadmap streicht `wave-011-testabdeckung` aus „Offene Wellen“, die flache Welle-Datei liegt aber noch in `docs/plan/planning/`. Ein Inhalts-Commit mit diesem Stand vor dem reinen Wellen-Move ist rot. | `docs/plan/planning/in-progress/roadmap.md` (gestagt) | Closure: entweder die Roadmap-Zeile erst mit bzw. nach dem Wellen-Move ändern oder den roten Zwischen-Commit bewusst in Kauf nehmen; DoD-Zeile 4 entscheidet der Gate-Lauf auf dem End-Stand nach dem Move. |
| V-2 | INFO | Die Geschichtszeilen von CO-002 und CO-008 und der Verweis in CO-008 verlinken §7 über `in-progress/`; nach dem Move nach `done/` muss `make slice-mv` sie nachziehen (Review F-3). | CO-002/CO-008 §Geschichte | Closure-Lauf, prüfbar mit `make docs-check`. |
| V-3 | INFO | Ergebnisnotiz §Verifikation trägt noch den Platzhalter `__VERIFIKATION__`. | `wave-011-testabdeckung-results.md` Z. 201 | Füllt die Wellen-Closure mit den Belegen des End-Stand-Laufs. |
| V-4 | LOW | Der Risikoausgang in §7 nennt keine der drei Klassen (eingetreten / entfallen / weiter offen). Der Text beschreibt in der Sache, dass der Beginn von `slice-454` nicht als Auflösung gewertet wurde. | `slice-484` §7 „Risikoausgang“ | Klasse ausdrücklich nennen (der Sache nach: entfallen, abgewehrt durch die Bindung an den Auflösungsbeleg). Nicht blockierend. |
| V-5 | INFO | Ungestagte Änderungen liegen über dem Index: Zeilenumbruch in der Ergebnisnotiz, Träger `slice-488` in `wave-004-kern` §Anschlussbedingungen (Review-Nachschau, INFO), Nachschau im Review-Report. Sie ändern den Auditblock nicht. | `git diff` (Arbeitsbaum) | Vor dem Commit stagen, sonst fehlt der Träger in §Anschlussbedingungen. |
| V-6 | INFO | Der Kopf von CO-008 (`Folge-Slice:`) nennt `slice-488` nicht; die Zeile R-46 und die Index-Spalte („weitere gemäß den Zeilen W004–W006“) decken ihn. | CO-008 Kopf | Kein Handlungsbedarf für die DoD. |

**Klassen-Wiederholung:** keine Nachverifikation; nicht anwendbar.

## Sensoren

| Sensor | Ausgang | Stand |
|---|---|---|
| `make docs-check` (selbst gefahren) | Exit 1, ein Befund (V-1); Zeilenlänge und Pins ohne Befund | Arbeitsbaum 2026-12-17 (Index plus ungestagte Änderungen) |
| `make gates` | durch Closure-Lauf zu belegen | Aufrufer belegt grün auf `3ff282526` im frischen Worktree |
| `make stempel-check` | durch Closure-Lauf zu belegen | — |
| E2E-Targets | nicht gefahren, nicht verlangt: Der Diff ändert allein Dokumente, kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | — |

## Verdikt

Die inhaltlichen Zusagen des Audits (DoD-Zeilen 1 bis 3 und 5) sind erfüllt: Beide aktiven Carveouts tragen Prüfdatum
`2026-12-16` und einen ausdrücklichen Ausgang, jeder eingetretene Trigger hat einen ausführenden Slice als Datei, der
Index zeigt zwei aktive und sechs aufgelöste Akten, und der Auditblock der Ergebnisnotiz ist mit §7 in der Sache
gleich. DoD-Zeile 4 (`make gates`, `make stempel-check`) ist durch den Closure-Lauf auf dem End-Stand zu belegen;
dort muss V-1 grün sein. Nicht merge-blockierend für den Audit-Inhalt; V-1 blockiert den Inhalts-Commit in der
gestagten Form, bis die Reihenfolge Roadmap/Wellen-Move geklärt ist. V-4 geht in die Slice-Closure, Zeile 6 an die
Wellen-Closure.
