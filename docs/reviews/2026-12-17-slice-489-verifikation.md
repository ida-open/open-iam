# Verifikation: slice-489 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done und Plan (Modul 11), nicht gegen Diff und Hard Rules.

**Gegenstand:** `slice-489`, Basis `3744d2605`, geprüfter Stand `e78877b97` auf dem Zweig `slice-489`
(`git diff 3744d2605..e78877b97`).

**Rolle:** Verifier (Rollen-Typ `verifier`) · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan `slice-489` §1 bis §6 und §8; `slice-350` §2 bis §5 auf dem geprüften Stand.
- [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) und ihre Belege unter
  `docs/plan/adr/belege/0116/` ([MR-001](../../harness/conventions.md#aktive-adaptionen)).
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und 8,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1, 7 und 8 samt Trigger,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `SPEC-537` Anm. 8, `SPEC-538`, `SPEC-539`, `SPEC-542` Anm. 10 Nr. 7, `SPEC-513` Anm. 6 Nr. 3.
- `AGENTS.md` §3.5, §3.6 und §6; kein `LH-*` berührt, die Abdeckung ist keine Anforderung des Lastenhefts.
- Review des Slice in `2026-12-17-slice-489-review.md`, gelesen, nicht verändert.

---

## Abgleich mit der Definition of Done

| DoD-Punkt | Verdikt | Beleg |
|---|---|---|
| 1 Startmessung in §3 | erfüllt | Siehe „Nachrechnung“; jede Zahl folgt aus den Belegen, Rundung des Berichts. |
| 2 Folge-ADR `Accepted` | erfüllt | `Accepted`; Optionen A bis E mit Pro und Contra; Fitness Function; Wahl C. |
| 3 Zuschnitt in slice-350 | erfüllt | §3 Abschnitt „Zuschnitt“, neue Zeile der Datei-Tabelle, §4 Start-Trigger. |
| `make stempel-check` | Closure | Auf `e78877b97` Exit 0, keine Integrations- oder Generator-Einheit ohne Stempel. |
| E2E bei Auslöser | entfällt | Kein Pfad des Diffs nach `SPEC-542` Anm. 10 Nr. 7, auch nicht im Rahmen. |
| `make gates` grün | Closure | Nicht gefahren (Auftrag). |
| Review und Verifikation | erfüllt | Review samt Nachschau liegt vor; diese Datei ist die Verifikation. |
| Closure-Notiz, Register, Paarungen | Closure | §7 „Entsteht bei der Closure“. |
| Risiken aus §6 mit Ausgang | erfüllt | Risiko 1 eingetreten (C per ADR), Risiko 2 entfallen (B nicht gewählt). |

Der Liefer-Punkt 2 ist im Plan noch nicht angehakt, obwohl er erfüllt ist (F-6).

### Nachrechnung der Startmessung

Neu gerechnet aus `alle.tsv`, `allein.tsv`, `einteilung.tsv` und `coverage-check.txt`:

- Zeile `summe` in `alle.tsv`: 2319/3240 Zeilen, 1413/1988 Zweige; gleich der Modulzeile in `coverage-check.txt`
  und `roh.txt`. Der Bericht kürzt auf eine Stelle (71.5 %, 71.0 %), Abstand 80 − 71.5 = 8.5.
- `ceil(0,8 × 3240) − 2319 = 2592 − 2319 = 273`. `allein.tsv`: 2293, also 26 Zeilen nur aus fremden Messdateien.
- Ausgenommen (Zeilen `ausgenommen`): 6 + 15 + 22 + 21 = 64, mit `JdbcArchiveWrites` 29 fünf Klassen.
- Ungedeckt: Spalte 4 − Spalte 3 der Zeilen `datei`, Summe 921 in 35 Dateien. `einteilung.tsv` `summe`:
  921 / 165 Logik / 706 JDBC / 50 Messung (37 + 13); keine Zeile `fehler`.
- Logik je Datei wie in §3: 29, 16, 14, 13, 12, 12, 10, 9, 8, Rest 42, Summe 165.
- Kandidaten (Zeilen `klasse` und `methode`): `JdbcRecordSql` 19, `JdbcCommandBatch` 14,
  `JdbcRecalculationAccess` 11, `JdbcCounterSession` 10, `JdbcRecordMetadata` 6, `JdbcRegisteredObjectAccess` 4,
  je 0 Zweige; Schreibteil von `JdbcObjectDeletionLogAccess` 1 + 10 + 7 = 18 und von
  `JdbcRecalculationStandAccess` 1 + 14 = 15. Die fünf größten: 77; acht zweiglose: 97; fünf ohne Teilung: 60.
- Rechnung je Weg: 80 % mit 77 ausgenommen `ceil(0,8 × 3163) − 2319 = 2531 − 2319 = 212`; mit 60: 225;
  über die Grenzen `(273 − 165) / 0,8 = 135`, bei 60 % der Logik (99) 218; 75 % ohne Ausnahme
  `2430 − 2319 = 111`, mit 77 `ceil(0,75 × 3163) − 2319 = 2373 − 2319 = 54`.

§3 des Plans, der Messbericht, [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) und der
Zuschnitt in slice-350 tragen dieselben Werte: 2319/3240, 273, Logik 165, JDBC 706, Messung 50, 135, 77, 111, 54.

### Entscheidung und Folgepflichten

- [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) wägt (a) bis (c) als Optionen A bis C ab,
  dazu D und E, je mit Trade-off; die Fitness Function nennt `make coverage-check`, `make coverage-fixtures` und
  `make docs-check`, die Grenze von zehn Klassen ausdrücklich ohne Gate.
- Die Wahl des Menschen (C, 2026-12-17, Ziel 75 %) steht in der Entscheidung und in der Geschichte.
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md): `git diff 3744d2605..e78877b97` ist für
  beide leer; die abgelösten Sätze stehen dort wörtlich. Der Index führt beide als „teils abgelöst durch 0116“.
- `SPEC-538` nennt 75 % für das Modul und die Zeile `ziele:`; `SPEC-537` Anm. 8 Nr. 5, 6, 7 und 9 und die
  Historie ziehen nach. `SPEC-539` bleibt, weil C Untergrenze und Ausnahmeregel nicht ändert; das trifft zu.
- Träger der Folgepflicht „Gate“ ist slice-350: Zuschnitt Nr. 3 in §3 und die Zeile der Datei-Tabelle mit
  `coverage-check.sh`, Zeile `ziele:` in `untergrenzen.txt`, `coverage-fixtures.sh` und Sensor-Beschreibung.
  Ausnahmen (Nr. 2 der ADR) und Logik-Fälle (Nr. 3) trägt derselbe Abschnitt. Die Pflichten Spezifikation, Index
  und Trigger-Audit sind mit der Annahme erfüllt.

### Plan gegen Diff

Die Datei-Tabelle in §3 deckt alle geänderten Dateien: ADR und Index, `belege/0116/`, Inventar, Spezifikation,
slice-350, Review-Bericht; dazu der Plan selbst. Kein Hauptcode, keine Testquelle, keine Gate-Konfiguration
(`tools/repo/coverage/`, `coverage-check.sh`) und kein Stempel ist geändert. Die Ausschlüsse in §1 sind gehalten.
Die neuen Zeilen des Inventars stimmen: Kein Skript unter `tools/` ruft `timeout` oder `systemd-run`.

## Laufbelege

- `bash docs/plan/adr/belege/0116/messen.sh …/KlassenAbdeckung.java <scratch>/allein.tsv <scratch>/alle.tsv`:
  Exit 0 in 1,4 s; beide Ausgaben byte-gleich mit den eingecheckten. Das Skript läuft nur nach `make test`: Es
  liest `build/stempel/abdeckung/werkzeug`, die Herkunft und `build/classes`. Sie lagen aus einem früheren
  `make test` dieses Arbeitsbaums vor; der Hauptcode gleicht `3744d2605`.
- `awk -v wurzel=… -f einteilung.awk alle.tsv`: byte-gleich mit `einteilung.tsv`.
- `make environment-check-repo`: Exit 0, 36/36 Pflicht-Werkzeuge.
- `make stempel-check`, gedeckelt, ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations-
  oder Generator-Einheit ohne Stempel.
- `make docs-check-host`, gedeckelt: Exit 0, 0 Befunde, mit diesem Bericht.

## Findings

| ID | Kategorie | Verifizierbar | Klasse |
|---|---|---|---|
| F-1 | LOW | ja — Kopf gegen `git diff -- spec/` | Kopf nennt weniger Spec-Stellen als der Diff |
| F-2 | LOW | nein — Lesevergleich | Schärft-Feld unvollständig gegen nachgezogene Spec |
| F-3 | LOW | nein — Verifikation von slice-350 | Folgepflicht im Plan, nicht in der DoD |
| F-4 | LOW | nein — Lesevergleich | Verweis auf Tabellenzeile trifft andere Zeile |
| F-5 | INFO | ja — `make coverage-fixtures` nach slice-350 | Spec vor Code im Übergang |
| F-6 | INFO | nein | DoD-Haken hinter dem Stand |
| F-7 | INFO | ja — `einteilung.awk` nach dem Schnitt | Überlappung Ausnahme und Logik-Reichweite |
| F-8 | INFO | nein | Zahl in zwei Rundungen |

- **F-1** Der Kopf „Berührte Spec-Stellen“ nennt von `SPEC-537` nur Anm. 8 Nr. 5; der Diff ändert auch Nr. 6, 7
  und 9. Die Datei-Tabelle in §3 nennt sie. Quelle: `v7.0.0` · `regelwerk/modul-05-planning-harness.md`
  §Ziel-Form: Slice. Pfad: slice-489, Kopf · „`SPEC-537` Anm. 8 Nr. 5 · `SPEC-538` · `SPEC-539`“.
- **F-2** `Schärft:` der ADR nennt `SPEC-537` Anm. 8 Nr. 5 und 7; die Annahme ändert auch Nr. 6 und 9, wie ihre
  Folgepflicht selbst sagt. Quelle: [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md).
  Pfad: `0116-restweg-der-persistenz-zum-zeilenziel.md` · „Anm. 8 Nr. 5 und 7 (Ziel je Modul in Konfiguration und
  Bericht)“.
- **F-3** Die Folgepflicht „Gate“ steht in slice-350 in §3, aber keine DoD-Zeile dort bindet sie; die
  Abdeckungszeile verlangt 75 %, was der Bericht schon ohne Zeile `ziele:` zeigt. Quelle:
  [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) Konsequenzen. Pfad: slice-350 §2 ·
  „mindestens 75 % Unit-Zeilenabdeckung“.
- **F-4** Zuschnitt Nr. 3 in slice-350 nennt die Zeile „Erste tatsächliche JDBC-Klassenausnahme“ der
  Datei-Tabelle als erweitert; die Tabelle trägt das Gate in einer eigenen neuen Zeile. Quelle: Maintainability.
  Pfad: slice-350 §3 · „um das Ziel je Modul erweitert“.
- **F-5** Bis slice-350 schließt, legen `SPEC-538` und `SPEC-537` Anm. 8 Nr. 5 eine Zeile `ziele:` fest, die weder
  `untergrenzen.txt` noch das Gate kennt; die ADR nennt den Übergang. Quelle:
  [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md). Pfad:
  `tools/repo/coverage/untergrenzen.txt` · ohne `ziele:`.
- **F-6** Liefer-Punkt 2 der DoD ist nicht angehakt, obwohl die ADR `Accepted` ist und die Spezifikation
  nachgezogen. Quelle: `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice. Pfad: slice-489 §2 ·
  „- [ ] Eine Folge-ADR …“.
- **F-7** Die Ersatzkandidaten `JdbcCounterSession` (Zeilen 74, 82) und `JdbcRegisteredObjectAccess` (Zeile 337)
  enthalten Zeilen, die `einteilung.awk` als Logik zählt; ein Ersatz senkt die Reichweite von (a) um sie.
  Quelle: Maintainability. Pfad: `alle.tsv` · Zeilen `methode` beider Klassen.
- **F-8** §1 zitiert die Ergebnisnotiz mit 71,6 %, §3 nennt 71.5 % in der Rundung des Berichts; dieselbe Zahl
  steht in zwei Rundungen in einem Plan. Quelle: Maintainability. Pfad: slice-489 §1 · „71,6 % (2.319/3.240)“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zahlen in §3, Messbericht, ADR, slice-350 gegen die Belegdateien | geprüft, ohne Befund |
| Reproduzierbarkeit von `messen.sh` und `einteilung.awk` | geprüft, ohne Befund (byte-gleich) |
| Abgelöste ADRs unverändert (`AGENTS.md` §3.5) | geprüft, ohne Befund |
| ADR-Index (0116 neu, Teilablösung bei 0099 und 0101) | geprüft, ohne Befund |
| Ausschlüsse §1: Hauptcode, Fälle, Gate-Konfiguration, Stempel | geprüft, ohne Befund |
| DoD gegen „Ausdrücklich NICHT“ und Grenzen der Vorgänger (slice-350, slice-486) | geprüft, ohne Befund |
| Risiken §6 mit Ausgang | geprüft, ohne Befund |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 und Rahmen nach `SPEC-513` Anm. 6 Nr. 3 | geprüft, kein Auslöser |
| Inventar: `timeout` und `systemd-run` optional, „kein Skript unter tools/“ | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 4 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Kopf nennt weniger Spec-Stellen als der Diff · Schärft-Feld unvollständig gegen
nachgezogene Spec · Folgepflicht im Plan, nicht in der DoD · Verweis auf Tabellenzeile trifft andere Zeile ·
Spec vor Code im Übergang · DoD-Haken hinter dem Stand · Überlappung Ausnahme und Logik-Reichweite ·
Zahl in zwei Rundungen

## Verdikt

**Merge-blockierend:** nein. Alle drei Liefer-Punkte sind erfüllt, die Zahlen sind aus den Belegen nachgerechnet
und reproduziert. F-1 bis F-4 sind Form- und Verweisfehler ohne Wirkung auf Entscheidung oder Zahlen; F-2 betrifft
eine `Accepted`-ADR, die noch nicht auf `main` liegt. Offen für die Closure: `make gates`, Closure-Notiz,
Beobachtungs-Register, Paarungen der Wellen-Closure und `make stempel-check` auf dem Stand für `main`.

**Übergabe:** Findings an Planner und Implementer; die Finding-Klassen gehen in §7 und von dort in das
Beobachtungs-Register. Dieser Bericht ist ein Lauf-Beleg.
