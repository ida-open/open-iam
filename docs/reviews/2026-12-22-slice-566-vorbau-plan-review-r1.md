# Review-Report: slice-566 – 2026-12-22

**Review-Art:** Plan-Review gegen Spec/ADR.

**Gegenstand:** R1, vorgezogener Paket- und Typabschnitt aus slice-566
(`2f0691ed5`, `/tmp/566-vorab-bau-r1/plan.patch`, SHA-256
`e85b5ef8557573a89771591383286947d16aadc78edaf8400aa362892d20a90f`).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- Vier Plandokumente der Prüffassung R1: slice-566 §§3/4, slice-302 §3, Welle 004 §5, Roadmap Drift-Log.
  Basis `2f0691ed5`, geplanter Start gegen den tatsächlich integrierten Stand von slice-061.
- `/tmp/566-vorab-bau-r1/pruefuebergabe.md`, tatsächlicher Schreibbestand der separaten Zweige slice-302
  (`36b6c5250`), slice-315 (`0f762de46`, zuvor `aa49f915f`) und slice-317 (`5a11724a8`).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-460 Nr. 3 und 11,
  SPEC-461 Nr. 1/4, SPEC-462 Nr. 2–4, SPEC-401, SPEC-402 Nr. 7, SPEC-457 Nr. 6, SPEC-124 und SPEC-465.
  Architekturgrenze ARC-004/ARC-087 und der vollständige Schrittnachweis aus dem Plan.
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) und die freigegebene R2-Fassung
  der Entscheidung zu den drei Vertragspräzisierungen von slice-315.
- AGENTS.md §3 und §6, `harness/README.md`, `harness/conventions.md`, `v7.0.0` ·
  `regelwerk/modul-05-planning-harness.md` §Lifecycle und §Trigger je Lifecycle-Übergang und WIP-Limit,
  `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Plan-Review und Reviewer-Skill Version 12.

---

## Findings

Die Findings folgen §Output-Schema des Reviewer-Skills, `v7.0.0` ·
`regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

Keine Findings.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Fester Entwurf und Basis | Geprüft, ohne Befund: SHA-256 stimmt. `git apply --check --whitespace=error-all` besteht am Ausgangsstand. Vier bestehende Plan-Dokumente, kein Produktcode-Diff. |
| Dateireservierung | Geprüft, ohne Befund: alle vier reservierten Pfade existieren am integrierten Ausgangsstand. Eigene Zweigdiffs ab jeweiliger gemeinsamer Basis bestätigt: 315s Stand `0f762de46` und 317s Stand `5a11724a8` ändern keinen davon. 302s Stand `36b6c5250` ändert drei, nämlich `RulePackage.kt`, `RuleChecker.kt` und `RulePackageReaderTest.kt`. Die vier Schreibpfade sind durch 302 §3 bis zur 566-Integration freigehalten. Die geprüfte R2-Präzisierung für 315 enthält keine weitere Reservierung an diesen vier Dateien. Der Anspruch prüft den dann tatsächlichen Besitz erneut. |
| Eigenständige Paket-/Typbindung | Geprüft, ohne Befund: `RulePackageReader.decideRule` und `commandStep` sind normale Modellleser-Einstiege. Die Befehlsfelder haben getrennte reguläre Attribut-/Property-Lesepfade. `RuleChecker.checkTyped`, `checkProcess`, `propertyError`, `typeOf` und `attrType` konsumieren das gebildete Paket und registrierte Typinformationen. Die bestehende typisierte Relationsauflösung und der dortige Schutzvertrag sind vorhanden. Diese Bindung ist über die vorhandenen Reader- und Checker-Unit-Träger prüfbar, ohne eine Teilintegration des Archivs oder des gemeinsamen produktiven Writers zu verlangen. |
| Konkretes Testorakel | Geprüft, ohne Befund: R1 benennt die regulär gebildete Pfadrepräsentation, den Endtyp, die Skalar-/Listenform und verortete Fehler sowie die geltenden Quellen-, Operator-, Tiefen-, Deklarations- und Typgrenzen. Die tatsächliche Umsetzung muss die explizite Tiefengrenze auch für die Befehlsfeld- und Property-Ausdrücke halten, für die der aktuelle `commandStep` keine eigene explizite Tiefenprüfung aufweist. Dieses eigene Orakel ist vom Plan bereits gefordert und innerhalb der reservierten Reader-/Testdateien lieferbar. Neue sowie vorhandene Modell-/Schutzprüfungen bleiben reguläre Unit-Fälle. |
| Scope zum Prozesskern und Urhebervertrag | Geprüft, ohne Befund: der Vorbau konsumiert keine Ursache und ändert keinen Prozess- oder Writer-Vertrag. Vollständige RelationChanged-Auslöserbindung, reguläre Wertlesung, Resultat-/Root-Ursachen, Objektbefehle und die vollständige Schutzwirkung bleiben am integrierten 315-Anschluss von slice-566. Die vollständige Prozessausdrucksabnahme einschließlich `result` verbleibt wie bisher in slice-312. |
| Strukturform- und Gate-Bindung | Geprüft, ohne Befund: die beiden tatsächlichen JDK-Formdifferenzen werden sichtbar gehalten. Keine Änderung der geltenden Sollform, kein neuer Carveout, keine Schwellenänderung, kein grünes Zwischen-Gate behauptet. Der erste Umsetzungsabschnitt bleibt auf seinem eigenen Zweig; eine Lieferübergabe verlangt die vollständige nachgeprüfte Sollform, Sensorbindung und alle regulären Gates auf dem integrierten Besitzstand. |
| Weiterer Produktanschluss und Claims | Geprüft, ohne Befund: 315 → 566 → 561 → 563 → 562 und die Writer-Abhängigkeit 317 → 302 bleiben vollständig. R1 setzt keine 302-Teillieferung auf main voraus. Die Regeln für den konkreten eigenen Worktree, die unabhängige Prüfung und den tatsächlichen Besitzabgleich vor Anspruch sind ausdrücklich genannt. Die endgültige Integration erfordert die gemeinsamen Dateiübergaben. |
| Bestehende Liefer- und Closure-Pflichten | Geprüft, ohne Befund: der Diff ändert weder §2 noch §5 von 566. Tags, vollständige reguläre Nachweise, Stempel, Integration und E2E an der Closure bleiben geschuldet. Teil-Closure und Merge des Vorbaus sind ausgeschlossen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die konkrete Umplanung R1 trägt einen eigenständig prüfbaren Vorbau innerhalb
von slice-566 und behält die tatsächliche vollständige Lieferfolge. Das Review hat ausschließlich den
festeingereichten Plan-Diff, die belegbaren regulären Einstiegspfade und die Dateireservierung geprüft.
Die tatsächliche Implementierung, ihre Testläufe und alle vollständigen Abnahmebelege folgen im Slice.

**Übergabe:** Operatorfreigabe der geprüften Umplanung, danach tatsächlicher Claim-Abgleich und eigener
Worktree. Der durchgehende spätere Writer-/Ursachenanschluss bleibt an den gemeinsamen Besitzstand gebunden.
