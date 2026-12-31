# Review-Report: slice-567, Nachverifikation — 2026-12-31

**Review-Art:** Nachverifikation zu V-1 und V-2 vom selben Tag nach Modul 11

**Gegenstand:** `slice-567`, `git diff b91a8c7b7..6b2b413df` auf `main` `a28437292`

**Skill:** `.claude/agents/verifier.md` @ `6b2b413df` · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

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

- Verifikation von `slice-567` vom 2026-12-31 mit V-1 und V-2; Plan §§2, 3, 6 und 7
- [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf); SPEC-486 Nr. 5 e) und f),
  SPEC-004 j), SPEC-542 Anm. 10 Nr. 6
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- Protokolle und Laufnachweise des Implementers

---

## Findings

Kein Befund. V-1 und V-2 sind behoben.

## Fälle gegen Spezifikation und Plan

Gelesen sind alle Änderungen aus `bd9b55a5d` in `ProcessLeaseTest.kt` und `RecalculationLeaseTest.kt`.

| Zelle | Fall | Urteil |
|---|---|---|
| W4 (V-1), Prozessschritt | A hält nach der Übernahme an. Unmittelbar vor Ablauf seiner Lease bleibt B unverändert, mit dem Ablauf läuft B. Der späte Lauf von A wirkt nicht. | belegt |
| W14 (V-2), Prozessschritt | Die abgelaufene Lease mit übrigen Versuchen beendet die Gruppe und läuft danach allein, die Einheit dahinter erst im dritten Aufruf. | belegt |
| W5, Zurückstellung und andere Frist | Beim Prozess über `runDue` und `advance`, bei der Neuberechnung über `runDue`. Der Fristfall ändert jetzt allein die Frist. | belegt |
| W5, gescheiterte weitere Transaktion | Auch bei `advance` bleibt der Fehler der Prüfung, und der nächste Aufruf beendet die Einheit. | belegt |
| W14, Folge der Fälligkeit | Bei der Neuberechnung läuft die größere Kennung zuerst, vor abgelaufener Lease und vor letztem Versuch. | belegt |
| W14, unverändert gelassene Einheit | Sie steht vor und hinter der übernommenen, bei Gruppengröße 1 und 4, neben gewöhnlichem und letztem Versuch. | belegt |

Die Tabelle „Abgleich beider Arbeiten je Zelle“ in §3 stimmt mit diesen Fällen überein. Zu ihren neuen Fällen liegen
zwölf rote Protokolle des Implementers auf `bd9b55a5d` vor. Seit der ersten Verifikation ändern sich im Code allein
diese beiden Testklassen.

**Eigene Proben.** Wegwerfkopie von `6b2b413df`, beide Testklassen, gedeckelt auf 4 GB.

| Zelle · Änderung in der Kopie | Exit | Ergebnis |
|---|---|---|
| keine Änderung | 0 | alle Fälle grün |
| W4 (V-1) · Prozesskern belegt den Platz ohne Ende | 1 | allein der neue Fall zur Rückkehr nach der Frist |
| W14 (V-2) · Grenze allein vor dem letzten Versuch | 1 | allein der neue Fall zur Gruppengrenze |
| W5 · Prozesskern vergleicht die Frist nicht | 1 | allein der Fall zur weiteren Transaktion |
| W5 · Neuberechnung vergleicht die Frist nicht | 1 | allein der Fall zur weiteren Transaktion |
| W5 · Prozesskern vergleicht allein `leaseVersion` | 1 | allein der Fall zur weiteren Transaktion |

## Belege in §7

- **Übereinstimmung:** Commit, Zeiten und Exit in §7 gleichen den Protokollen. Die drei Laufnachweise der E2E nennen
  `3881a0215`, einen sauberen Baum, `runId` und `artifactDigest` wie in §7. Die Berichte führen 478, 14 und einen Fall,
  keiner übersprungen.
- **Stand der Läufe:** `make integration-test`, `make stempel-check` und `make spec-abdeckung` liefen auf `bd9b55a5d`.
  Ihre Stempel und die Matrix sind der Commit `3881a0215`; außer ihnen ändert er nichts. Die Hashes der drei
  Integrationseinheiten gleichen dem Protokoll. `make gates` auf `7ec88419e` nennt keine ungültige Einheit.
- **Gültigkeit:** Seit `3881a0215` ändert sich allein der Plan. Das ist eine Datei der Ausnahme nach SPEC-542 Anm. 10
  Nr. 6; kein Lauf ist entwertet. Auch dieser Bericht gehört dazu.

## Sensoren und Plan

`harness/sensors/test.md` beschreibt die neuen Fälle richtig und nennt keine Zahl aus dem Bestand. Der Plan ist
vollständig bis auf den Abschluss: Häkchen in §2, Ausgänge der beiden Risiken in §6 und die sechs Punkte der
Closure-Notiz in §7.

## Offene DoD-Zeilen

Alle Liefer-Punkte sowie die Zeilen zu Zellen, `@spec` und Matrix, Stempeln, E2E, Ressourcenangaben, `make gates`,
Verifikation und Review sind erfüllt. Offen bis zur Closure sind Closure-Notiz mit Lerneintrag, Register, Ausgänge der
Risiken und die drei Paarungen.

Die genannten Commits liegen im Zweig. Die Übernahme geschieht ohne Rebase und ohne Squash. Steht `main` dann nicht mehr
bei `a28437292`, laufen nach dem Merge `make gates`, die Stempelprüfung und beide E2E-Targets erneut.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**DoD bestätigt**, bis auf die vier genannten Zeilen der Closure. Kein weiterer Lauf ist nötig, solange `main` und
der Code unverändert bleiben.
