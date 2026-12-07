# Verifikation von slice-227 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** `f6590f6f` auf `slice-227` gegen den veröffentlichten Vorgänger `8da1b07f` auf `main`.
`1524f7dd` ändert allein die Verlinkung im Erstbericht.

**Eingang:** Slice-Plan §§1–7, [AGENTS.md](../../AGENTS.md) §6 und der Implementierungs-Workflow Schritte 18 und
21–25. Der Erstbericht betrifft `09dab0df`. Die Nachschauen beziehen sich auf `857e2a49`, `bba1f5e3` und `f6590f6f`.
[Erstbericht](2026-12-07-slice-227-code-review.md) · [Nachschau](2026-12-07-slice-227-code-review-r2.md) ·
[Nachschau zur Veröffentlichung](2026-12-07-slice-227-code-review-r3.md) ·
[Nachschau zum Belegentzug](2026-12-07-slice-227-code-review-r4.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make stempel-probe contract-test-probe` | Exit 0 auf `f6590f6f`. `stempel-probe` meldete 254 Prüfungen und `contract-test-probe` 33 Fälle, jeweils ohne Abweichung. Die anschließende Dokumentationsprüfung meldete 0 Befunde. |
| `git diff --check 8da1b07f f6590f6f` | Im Verifier-Kontext Exit 0 und leere Ausgabe. Der Nachfolgecommit `1524f7dd` ändert den Erstbericht. |
| `make gates` | Exit 0 auf `f6590f6f89754e7c5f6d27b8f2deed9198ff506f`. 42 ausgeführte Testeinheiten, beide Fixture-Sätze und alle 496 Vertragsfälle meldeten `PASS`. Architektur- und SOLID-Prüfung meldeten 0 Befunde. Stempelprobe und Stempelprüfung waren erfolgreich. Log `open-iam-slice-227-journal-gates.log`. |
| `make durchstich` | Exit 0 auf `f6590f6f89754e7c5f6d27b8f2deed9198ff506f`. Log `open-iam-slice-227-journal-durchstich.log` meldet `BUILD SUCCESSFUL`. |
| `make durchstich-keycloak` | Exit 0 auf demselben Commit. Log `open-iam-slice-227-journal-durchstich-keycloak.log` meldet `BUILD SUCCESSFUL`. |
| `make durchstich-ganzer-weg` | Exit 0 auf demselben Commit. Log `open-iam-slice-227-journal-durchstich-ganzer-weg.log` meldet `BUILD SUCCESSFUL`. |

## DoD-Konformität

| DoD aus §2 | Befund |
|---|---|
| Alter Beleg mit anderem Hash bleibt bytegleich, passender Altbeleg wird bei Fehllauf entwertet | Belegt durch `fehlabschluss`, die Validierung der vollständigen Beleggruppe und die Ablaufproben. Bei abweichendem Hash vergleicht die Probe alle drei Dateien bytegleich. Bei gleichem Hash prüft sie deren Entzug für `FAIL`, `ERROR` und frisches `PASS` bei fehlerhaftem Gradle-Gesamtlauf. |
| Ablaufproben halten Gesamtlauf, aktuelle Herkunft und Beleggruppe auseinander | Belegt für Gradle-Fehler, fehlende oder abweichende Berichte, rote Stichproben und gemeldete Ablagefehler. Der Abschluss entzieht bei einem Ablagefehler alle Gruppen, deren Veröffentlichung er begonnen hat. Die Proben prüfen dies auch nach einer bereits veröffentlichten Gruppe. Ein weiterhin blockierter Belegentzug führt zu Exit 2 vor der Planauswahl. Nach Wiederherstellung der Schreibbarkeit wird der Beleg entzogen und H1 fährt erneut. |
| `make gates` grün | Exit 0 auf `f6590f6f`. Die drei vorgeschriebenen Durchstiche sind auf demselben Stand belegt. |
| Review unter `docs/reviews/` | Der Erstbericht benennt F-1 und F-2. Die Nachschau bestätigt deren Behebung und nennt `857e2a49`. Die weitere Nachschau auf `bba1f5e3` bestätigt den Entzug bei möglicher Rücknahme und benennt F-3. Der unabhängige Nachreview auf `f6590f6f` bestätigt die Behebung von F-3 ohne neuen Befund. Alle Spec-Commits nach dem Erstbericht sind im jeweils zugehörigen Nachreview mit Hash erfasst. |
| Doku-Update | Anleitung und Sensor-Index halten Erhalt, Herkunft, aktuellen Laufstatus und geänderte Fallbindung fest. [Anleitung](../developer/bauen-und-testen.md#stempel-der-test-tasks) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| Closure-Notiz mit Steering-Loop-Lerneintrag | §7 enthält Platzhalter. Planner-Closure. |
| Beobachtungs-Register | §7 enthält einen Platzhalter. Planner-Closure. |
| Jedes Risiko aus §6 mit Ausgang | Beide Ausgänge stehen aus. Planner-Closure. |
| Anker, Folge-Slice und Register verknüpft | In der Planner-Closure zu vervollständigen. Die nächste Welle-Closure prüft die Paarungen. |

## Plan, Abläufe und Entscheidungen

Der Diff enthält die in §3 benannten Skripte und Proben, Spezifikation und Dokumentation sowie Plan und Review.
Die Hash-Berechnung und Eingangsliste bleiben dieselben Verfahren. Engere Hash-Eingänge gehören zu `slice-228`.
Die Prüfung verändert keine Gate-Schwelle. Die drei Durchstiche sind wegen der Skriptänderungen Pflicht.
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).

| Zusage und Entscheidung | Abdeckung |
|---|---|
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7–8 und SPEC-513 Anm. 6 Nr. 5–6 | `plan` verlangt Hash-Treffer und gültige Gruppe. Die Probe prüft Wiederwahl von H0 und erneutes Fahren von H1. Ein Fehllauf mit `FAIL`, ausgefallenem Task oder Teil-`PASS` erhält gültiges H0 bytegleich und belegt H1 über `herkunft`. Eine rote Stichprobe entwertet ihre Gruppe, bevor der erste Diagnosebericht abgelegt wird. |
| [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und SPEC-081 | `gradle.sh test` entzieht den vorigen Status vor seinen Werkzeugprüfungen. `abschluss` erzeugt aktuelle Herkunft und Status `0` oder `1`, ohne Plan bleibt der Status entzogen. `contract-test` entfernt Summen-JSON und -XML vor der Statusprüfung. Die Proben prüfen Exit 1 bei zwei übernommenen `PASS`-Berichten sowie Exit 2 bei fehlendem oder ungültigem Status. Ein vorgemerkter Belegentzug ergibt Exit 2 selbst mit abgelegtem Status `0` und zwei `PASS`-Berichten. |
| Veröffentlichung und Wiederholung | Eine vollständig vorbereitete Testkit-Gruppe veröffentlicht zuerst beide Berichtsdateien und dann den Stempel. Die Unterbrechungsprobe bleibt vor dem einzigen Stempel und prüft das erneute Fahren und die Stempelprüfung mit verbliebener Arbeit unter `build/stempel/`. Die Proben für spätere Ablagefehler prüfen Exit 2, den Entzug der begonnenen Gruppen und des Laufstatus, den bytegleichen unbeteiligten Altbeleg und die erneute Wahl von H1. Ein zusätzlich blockiertes Löschen erzwingt Exit 2 vor der Planauswahl. Die Vormerkung bleibt stehen, bis der Entzug ausgeführt werden kann. Eine eigene Probe prüft den fehlgeschlagenen Eintrag der Vormerkung vor jeder Änderung des Altbelegs. |

## Befund und Nacharbeit

| ID | Kategorie | Befund | Nacharbeit | Quelle | Klasse |
|---|---|---|---|---|---|
| V-1 | MEDIUM | Auf `857e2a49` ließ ein Fehler beim Publizieren der späteren Gruppe oder beim Veröffentlichen des Status eine bereits publizierte neue Gruppe übernehmbar. Der Fehler beim Umbenennen des Status konnte den falschen Exit liefern. | `bba1f5e3` führt in `stempel_ablage` die begonnene Veröffentlichung und den Abschlussstatus in einem Fehlerpfad zusammen. Die zwei neuen Proben erfassen einen Fehler am XML der zweiten Gruppe und einen Fehler am Laufstatus nach der Veröffentlichung der ersten Gruppe. [Abschluss](../../tools/repo/stempel.sh) · [Ablaufproben](../../tools/repo/stempel-probe.sh). | Slice-Plan §2 zweiter Lieferpunkt, SPEC-513 Anm. 6 Nr. 5, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7 | Fehlgeschlagene Veröffentlichung hinterlässt neuen Beleg |
| F-3 | MEDIUM | Auf `bba1f5e3` ließ ein zusätzlich blockierter Belegentzug die erste Gruppe für die nächste Planung übernehmbar. | `f6590f6f` schreibt die Vormerkung vor jeder Änderung. Die Planauswahl beginnt erst nach erledigtem Entzug. `contract-test` verweigert den Summenbericht bei offener Vormerkung. Die Proben belegen den abgewiesenen und den erfolgreichen Wiederanlauf. | SPEC-513 Anm. 6 Nr. 5 und SPEC-081 | Doppelter Ablage- und Rücknahmefehler lässt Gruppe übernehmbar |

## Verdikt

Die fachlichen Lieferpunkte, der unabhängige Review mit Nachschauen und alle Pflichtläufe sind belegt. V-1 und
F-3 sind auf dem Prüfstand behoben. Die Closure folgt auf dem integrierten und überprüften Stand auf `main`.
Der Planner ergänzt die Closure-Notiz, die beiden Risikoausgänge, den Registerbeleg oder die Angabe in §7 und
die Verknüpfungen zu `slice-228` und dem Register.
