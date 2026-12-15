# Verifikationsbericht zu slice-464 — Lieferbasis — 2026-12-15

**Prüfart:** DoD, Entscheidungs-Konformität und Abgleich von Plan und Diff.

**Gegenstand:** `slice-464`, Lieferkandidat `8068b9f3aa5e5a07324835501efa99a5eb81a151` ab
veröffentlichter Hauptbasis `7650287bba8a3bece15fabf3550347dc4cc0c1a4`.
Der eigene Prüflauf startet auf `955b03ae6d7725c1f6c2d83f15c3d896a91296a4` mit dem zusätzlichen Review-Bericht.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- `slice-464` §§1–7, `AGENTS.md` §§3.8, 4 und 6, `SPEC-513` Anm. 6, `SPEC-542` Anm. 10 und
  `SPEC-545` Anm. 12 Nr. 5.
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md).
- `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- [Unabhängige Nachschau zur Lieferbasis](2026-12-15-slice-464-review-lieferbasis.md) in `955b03ae6`.

## Abgleich der Definition of Done

1. **Registrierung, Eingang, Bindung und erster PASS belegt.** `SPEC-513` und `SATZ_EINGANG` nennen dieselben
   sieben Dateien. `SPEC-545`, `repo.mk` und beide Sensorbeschreibungen führen den bestehenden Aufruf als
   Fixture-Satz. `daa8103e7` verbindet Spezifikation, Ziel und beide Sensorstellen in einem Commit.
   `eng.log` auf `ab3baedd` meldet 34 Beispiele und 83 erkannte Mutationen. `18e8beb86` enthält den vom Lauf
   geschriebenen PASS-Stempel `1c70f419ee295b4e3368643f2d30e77a341c51f60fcc9f3a2ad82f57bdf8a020`.
2. **Sieben Eingangsklassen, unabhängige Quelle und Ergebnisgleichheit belegt.** Je deklarierter Datei
   bestätigen Tabelle und Einzellog einen anderen Hash und die tatsächliche Ausführung bis zum gestellten
   `mktemp`-Fehler. Jeder Make-Aufruf endet mit Exit 2. Die Änderung der unabhängigen Projektquelle
   übernimmt bei gleichem Hash PASS mit Exit 0. `18e8beb86..8068b9f3a` ändert nur den Zeilenumbruch des Plans.
   Die 34 Beispiele und 83 Mutationen schützen die gültigen Sollfälle und die Fehlerausgänge der Stellenprüfung.
   Der unabhängige Matrixvergleich steht im Abschnitt „Eigene Prüfung“.
3. **Übernahme, Auswahl und gezielte Entwertung belegt.** Die registrierte Einheit steht im regulären
   Auswahlplan. Unveränderter Eingang meldet Übernahme mit Kennung und Hash. Auf `8068b9f3a` läuft der fest
   gewählte Satz trotz gültigem Stempel einmal grün und erreicht im gesonderten Worktree den beabsichtigten
   Fehler beim Anlegen des Temporärverzeichnisses. Beide Läufe verwenden `1c70f419…`. Die rote Probe meldet
   `stichprobe FAIL`, löscht den Stempel und führt zu Make-Exit 2. Die Momentaufnahmen des grünen Nachweises
   sind bytegleich. Die Closure trägt diese Liefernachweise mit der aktuellen Hauptbasis in §7 ein.
4. **Vollgate belegt.** `make -j4 gates spec-abdeckung` endete auf `8068b9f3a` nach 253 s mit Exit 0.
   Laufkopf und Gate-Hash weisen diesen Stand aus. 558 Vertragsfälle bestanden. Der isolierte vorherige
   Doku-Fehler ist getrennt archiviert. Das grüne Gate prüft den korrigierten Stand.
5. **Unabhängiges Review belegt.** Der Bericht `955b03ae6` gibt den Kandidaten frei. F-1 und F-2 bleiben
   geschlossen. Der einzige Unterschied zwischen Prüfstand und Kandidat ist dieser Bericht.
6. **Closure-Notiz und Lerneintrag.** §7 enthält die Chronik früherer Prüfstände. Der Planner ergänzt die
   Abschlussnotiz mit den auf dieser Basis bestätigten Ergebnissen und dem Lerneintrag.
7. **Beobachtungs-Register.** Der Planner trägt den Ausgang im Register und gegebenenfalls den Beleg ein.
8. **Risikoausgänge.** Sieben Eingangproben, gültige Zielkanten und der Byteabgleich der eingecheckten Stempel
   belegen die drei in §6 benannten Risiken am Kandidaten. Der Planner ordnet ihnen je einen Ausgang zu.
9. **Paarungen.** Der Planner hält Anker, Folgepflicht und Registerzeiger in der Closure zusammen. Die
   Wellen-Closure prüft die Paarungen auf dem Hauptzweig.

## Abgleich von Plan und Diff

Seit `7650287b` ändern sich nur der Plan, Review-Berichte, die beiden Sensorstellen, die Spezifikation,
`repo.mk`, die drei geplanten Werkzeugskripte und Laufbelege unter `stempel/`. Der historische 443er
Vertrag zur Existenz zitierter Stellen gilt weiter. Der Slice ändert weder Auswertung am realen Bestand noch
Einlesen der Integrations- und E2E-Ergebnisse oder E2E-Berichtsprüfung. Die Grenzen aus §1 gelten für alle DoD-Punkte.

Die aus dem Make-Graph abgelesene Einzelbindung fordert beide Inventare und d-check. Mit Doku-Check
kommt die Werkzeugprüfung hinzu. Mit Testplanung folgt das Fixture-Target auf `test`. `stempel-check`
folgt im Graphen auf den Satz und die übrigen Fixture-Sätze. Der tatsächliche Gate-Ablauf bestätigt die Bindung.
Damit bleibt der Einzelaufruf nach [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
Gradle-frei. Registrierte Eingänge, Herkunft und Entwertung entsprechen
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

## Eigene Prüfung

- `make -j2 stempel-check spec-abdeckung` endete auf `955b03ae6` nach 59 s mit Exit 0. Der reguläre Plan führt
  den Satz und übernimmt den passenden Stempel mit `1c70f419…`. DDL und Integrationen haben fünf gültige
  Stempel. Ihre Hashes stimmen mit den beobachteten fünf PASS des nativen Laufs auf `ab3baedd` überein.
- Die eigene Fallliste und Matrix stimmen bytegleich mit den Dateien des Vollgates auf `8068b9f3a` und mit
  den gesicherten Hashes der veröffentlichten Hauptbasis überein. Das Ergebnis enthält 2.094 Fälle,
  511 Festlegungen ohne Nachweis und 0 Formbefunde. Gegenüber dem älteren 443er Vergleich ist der
  `SPEC-388`-Zuwachs bereits Teil der öffentlichen Hauptbasis. Der Slice fügt keinen Matrix-Diff hinzu.
- Die Originalbelege der Implementierung liegen im Slice-Worktree unter
  `.harness/state/runs/slice-464/lieferbasis-934081210/`, insbesondere `vollgate-ausgang.tsv`,
  `lieferstand-fixture-pfade.tsv`, `lieferstand-fixture-fest-rot.log` und `integration-einheiten.txt`.
  Eigene Rohbelege sind `eingangsabgleich.log`, `stempel-check.log`, `stempel-check-ausgang.tsv`,
  `matrix-pruefung.log` und die Make-Graphen des Verifier-Arbeitsbaums.

## Findings

Keine neuen Befunde. V-1 „Erneuerter Fixture-Eingang ohne vollständigen Gegenbeleg“ ist für den aktuellen
Hash geschlossen. Alle sieben Einzelproben und der gezielte Grün-/Rot-Gegenlauf belegen denselben Eingang.

## Verdikt

Die Implementierungs-DoD ist auf der geprüften Lieferbasis erfüllt. Der Planner ergänzt in §7 die aktuellen
Vollgate-, Gegenproben- und Matrixbelege und führt die Abschlussarbeiten aus. Die Änderung an `repo.mk` fällt unter
`SPEC-542` Anm. 10 Nr. 7. Die Planner-Closure fährt die bestehenden E2E-Targets nacheinander und belegt ihre
Exits mit Commit. Die Änderung betrifft interne Werkzeugwartung. Endnutzer-Validation ist nicht anwendbar.
