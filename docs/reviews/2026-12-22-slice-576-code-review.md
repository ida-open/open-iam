# Review-Report: slice-576 — 2026-12-22

**Review-Art:** Code — gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** `318edcf80..bc68d4b8d`, Zweig `slice-576`

**Skill:** `.harness/skills/reviewer.md` Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- Plan slice-576, [Plan-Nachschau](2026-12-22-slice-576-spec-und-plan-nachschau.md), Übergabe des Implementers
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- `SPEC-513` Anm. 6, `SPEC-294` Anm. 3, `SPEC-545` in der
  [Spezifikation](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
- `AGENTS.md` §3.6 bis §3.8, §4, §6; `harness/README.md` §Sensors und die geänderten Sensor-Beschreibungen

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die `gradle.properties` der Wurzel wirkt auf `fixtures-integration-probe` und fehlt in seinen Eingängen: Der Gradle-Wrapper liest sie neben `gradlew` und übernimmt `systemProp.*`. Mit einer solchen Zeile endet das Skript mit Exit 2, der Satz meldet weiter `uebernommen PASS` mit gleichem Hash. Auch `SPEC-513` Anm. 6 Nr. 3 nennt sie nicht unter dem, „was der gestellte Build ohne Netz liest“. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b) | `tools/repo/stempel.sh` · `[fixtures-integration-probe]="tools/repo/integration-probe.sh` | ja — Probe unten; ein Gate findet es erst mit der Stichprobe | Eingang eines Fixture-Satzes fehlt |
| F-2 | LOW | Die eingecheckte Matrix nennt drei Integrationseinheiten `Einheit PASS`, obwohl ihr Eingangs-Hash auf diesem Stand abweicht; nach `SPEC-545` stünde dort `nicht bewertet`. Den erneuten Lauf von `make spec-abdeckung` nach den Pflichtläufen nennt allein die Übergabe unter `/tmp`, nicht der Plan. | `SPEC-545` | `docs/developer/spec-abdeckung.md` · „`integration-blf-archive-postgresql-jdk21` \| Einheit PASS“ | ja — `make spec-abdeckung`; kein Gate hält die eingecheckte Matrix | Erzeugtes Dokument weicht vom Stand ab |
| F-3 | INFO | Der Pin hält auch eine zusätzliche Zeile nicht: Ruft `repo.mk` den Satz vor der gepinnten Zeile ein weiteres Mal ohne Kernprobe, bleibt `d-check` grün. Dieselbe Grenze wie N-2 der Plan-Nachschau; das Review hält sie, `repo.mk` ist hier richtig. | `SPEC-294` Anm. 3 | `repo.mk` · „unter welchem Target sie steht“ | ja — Probe unten | Wächter-Rand |

Abdeckung der Klasse zu F-1, über alle Fixture-Sätze, die `gradlew` der Wurzel starten:

- `fixtures-integration-probe`: betroffen, neu mit diesem Slice.
- `fixtures-solid-check`: ebenso betroffen, belegt mit derselben Zeile (Skript Exit 2, Satz `uebernommen PASS`). Das
  bestand vor dem Slice und liegt außerhalb des Diffs; es blockiert ihn nicht, gehört aber zur selben Klasse.
- Test-Einheiten: nicht betroffen, ihr Rahmen führt `gradle.properties`.

## Proben

In Klonen des committeten Stands `bc68d4b8d`.

| Probe | Ausgang |
|---|---|
| Drei Sätze im frischen Klon, `stempel.sh satz` | je Exit 0, `uebernommen PASS`: Die eingecheckten Hashes passen zum Stand |
| `strace` auf Dateizugriffe, `stempel-probe.sh` | Exit 0; absolute Zugriffe auf den Klon nur auf Dateien der Eingangsliste |
| `strace`, `integration-probe.sh` | Exit 0; absolute Zugriffe außerhalb der Liste allein auf `gradle.properties`, dazu JDKs und `.cache-gradle/` (benannte Grenze) |
| `strace`, `e2e-report-selbsttest.sh` | von mir während der Mutationen beendet; bis dahin kein absoluter Zugriff außerhalb der Liste |
| Baum allein aus den Eingängen: `stempel-probe.sh`, `e2e-report-selbsttest.sh` | je Exit 0 (722 Fälle; 60 Beispiele, 76 Mutationen) |
| `stempel-probe.sh` mit `LC_ALL=C`, `TZ=Asia/Tokyo` | Exit 0, 722 Fälle |
| `systemProp.org.gradle.java.home=/nicht/da` in `gradle.properties` | `integration-probe.sh` Exit 2, `solid-fixtures.sh` Exit 2; beide Sätze `uebernommen PASS`, Exit 0 |
| `systemProp.org.gradle.unsafe.isolated-projects=true` ebenda | `integration-probe.sh` Exit 2; Satz `uebernommen PASS`, Exit 0 |
| `integration-probe.sh` durch `exit 1` bzw. `exit 2` ersetzt | Satz Exit 1 bzw. 2, Stempel gelöscht |
| Listenabgleich: intakt; Target `e2e-embedded` umbenannt | Exit 0; Exit 1 |

Kernprobe gegen eigene Mutationen von `stempel.sh`; intakt Exit 0, 11 Fälle:

| Mutation | Kernprobe |
|---|---|
| Die Stichprobe wird nie gewählt | Exit 1 |
| Ein vorhandener Stempel genügt | Exit 1 |
| Stempel auch bei `ERROR` | Exit 1 |
| Der Stempel bleibt allein nach roter Stichprobe | Exit 1 |
| Allein `fixtures-integration-probe` übernimmt ohne Vergleich | Exit 0; danach fährt `fixtures-stempel-probe` und endet mit Exit 2, Stempel gelöscht |

Die letzte Zeile ist der vorgesehene Weg: `stempel.sh` ist Eingang des Satzes, die Kernprobe hält seine Übernahme, und
die Fälle je Satz finden den Defekt.

`d-check` gegen Mutationen von `repo.mk`; intakt Exit 0, vier Pins:

| Mutation | Ausgang |
|---|---|
| Kernprobe fehlt; Präfix `-`; Listenabgleich auskommentiert | je Exit 1, `pinsync-no-match` |
| `;` statt `&&`; angehängtes `\|\| true` | je Exit 1, `pinsync-mismatch` |
| Satz zusätzlich davor | Exit 0 (F-3) |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/stempel-kernprobe.sh` | geprüft, ohne Befund: läuft vor beiden Sätzen des Targets, wertet Marke, Exit und Stempel statt der Ausgabe, liest keinen Stempel des Klons |
| `tools/repo/stempel.sh`, Exit-Zweige, Entzug, Stichprobe | geprüft, ohne Befund: nur Einträge der Sätze ergänzt |
| `tools/repo/stempel-probe.sh`, `tools/repo/e2e-report-selbsttest.sh`, `tools/repo/integration-probe.sh` | geprüft, ohne Befund: kein Fall entfernt; Listenabgleich ungestempelt, seine Gegenproben im Satz |
| `repo.mk`, `.d-check.yml` | geprüft, ohne Befund außer F-3; Sätze nach `test` und vor `stempel-check` |
| Gate-Lockerung (`AGENTS.md` §3.6) | geprüft, ohne Befund: Die Übernahme trägt [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 1 und 2 c) |
| `stempel/` (`AGENTS.md` §3.8) | geprüft, ohne Anzeichen von Handarbeit: allein Commit `0ba492ff3` ändert Stempel; Messdateien weichen in laufabhängigen Zeilen ab; die Hashes der drei Sätze sind nachgerechnet |
| `harness/`, `docs/developer/bauen-und-testen.md` | geprüft, ohne Befund außer F-1 in der Aufzählung von `make integration-test`, §Beispiele |
| Messbericht und Übergabe | geprüft, ohne Befund: Commit, Exit, Stichprobe und Übernahmezahl der sieben Läufe stimmen mit den Protokollen überein |

Zum Zurücksetzen der Matrix: bis zur Closure vertretbar, weil der Zweig nicht auf `main` liegt und die Pflichtläufe
ohnehin offen sind. Vor dem Merge müssen die Integrationseinheiten auf dem Endstand gefahren und die Matrix neu erzeugt
sein; ohne diese Läufe wäre `PASS` dort eine unbelegte Aussage. Eine Behebung von F-1 ändert `stempel.sh` und damit den
Hash jeder Einheit; die Pflichtläufe gehören danach.

## Nicht geprüft

- `make gates`, `make integration-test`, E2E (Auftrag); die Rotation nur über die Fälle der Probe.
- `make build-fetch` mit `make solid-fixtures` am frischen Klon: nur nach Aussage der Übergabe.
- Laufzeiten: nicht nachgemessen. Die Herkunft eines Stempels aus einem Lauf ist nur mittelbar prüfbar.
- Host-Werkzeuge anderer Version (bash, awk, git): benannte Grenze in `SPEC-513` Anm. 6 Nr. 9.

**Vorfall im Lauf dieses Reviews:** Ein fehlgeschlagener Verzeichniswechsel ließ einen Teil der Mutationen gegen
13:10 Uhr im Haupt-Checkout laufen statt im Klon. Betroffen waren dort `repo.mk` und `tools/repo/stempel.sh`; beide
sind mit `git checkout` auf `HEAD` zurückgesetzt, `git status` ist sauber. Die Ergebnisse sind verworfen, die Proben im
Klon wiederholt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Eingang eines Fixture-Satzes fehlt · Erzeugtes Dokument weicht vom Stand ab ·
Wächter-Rand

## Verdikt

**Merge-blockierend:** ja, allein F-1. Der Satz übernimmt ein `PASS`, dessen Skript auf demselben Stand rot ist. F-2
ist mit den Closure-Läufen zu erledigen, F-3 ohne erwartete Aktion.

**Übergabe:** F-1 berührt die Eingangsliste in `SPEC-513` und geht darum über den Architect an den Implementer; §4 des
Plans nennt für einen ungedeckten Eingang eine Rückführung. F-2 geht an den Implementer. Nach der Korrektur folgt eine
Nachschau zu F-1. Der Report ersetzt keine Verifikation.
