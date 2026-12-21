# Review-Report: slice-289 — kausaler WorkResult-Vorzustandsbeleg 2026-12-21

**Review-Art:** Verifikation, enger unabhängiger Kausalbeleg nach Modul 11.

**Gegenstand:** F-3 des Code-Reviews auf `3a38f85a1`, behobener Zwischenstand `b63750911`.
SPEC-486 Nr. 1, Ergebnismeldung `more` nach der letzten bearbeiteten Gruppe.

**Skill:** `.claude/agents/verifier.md` · `v7.0.0` · `regelwerk/modul-11-verification.md` ·
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` Lieferpunkt 3 und §3, SPEC-005 Nr. 4, SPEC-486 Nr. 1, Produktreview F-3.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- AGENTS.md §§3–6, `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen, Verifikations-Preflight vom 21.12.

---

## Findings

Die auf `3a38f85a1` beobachtete fehlerhafte letzte Ergebnismeldung bestätigt den historischen F-3.
Die normale Funktionsausführung und die erwartete positive Ergebnismeldung sind auf `b63750911`
mit dem dort eingeführten Orakel durch bereits beobachtete PASS-Stempel belegt. Aus diesem engen
Kausalversuch ergibt sich kein neuer Befund. Die Gesamtverifikation des späteren Lieferstands
und die übrigen Nachweise sind separat fällig.

## Negativbefunde

### Durchführung im isolierten Vorzustand

- Separate Wegwerfkopie des committeten historischen Stands
  `3a38f85a10d1961804c9a8a96998d713a996632a`. Gepinnte Werkzeugprüfung grün, lokaler Gradle-Cache.
- Einziger vorbereiteter Diff ist die Testdatei `ProcessActivationTest.kt`. Die zwei in
  `b63750911` vorhandenen `WorkResult`-Erwartungen werden bei denselben normalen, neutralen
  Prozessgruppen erfasst. Der alte Testablauf bearbeitet die verbleibende Gruppenvormerkung
  über seinen ursprünglichen regulären Arbeitsweg. Die zwei Ergebnisassertionen laufen danach,
  hinter den bereits vorhandenen Fachzustandsassertionen. Die bestehenden Assertionen und alle
  Produkt-, Spec-, Konfigurations- und Schutzprüfungen bleiben unangetastet.
- Geprüfter Lauf: `make test` einmal, `systemd-run --user --scope -q -p MemoryMax=4G` und `timeout 80m`,
  Dauer 4m12s, Gradle BUILD FAILED, tatsächlicher Make-Exit 2. Die regulären Stempellöschungen aufgrund
  der Stichprobe stammen aus dem Lauf selbst. Produktdiff leer.
- Testklasse `ProcessActivationTest`, Fall „Abbruchgruppen halten ersten Activator und Cancel beim
  Wiederanlauf fest“, Vorzustandstest Zeile 108. Je JDK 4661 ausgeführte Tests der `blf-testing`-Einheit,
  genau ein Fail. In der Testklasse je 2 Tests, 1 Fail, 0 Skips, 0 Errors.
- Die konkrete Assertion ist auf JDK 21 und JDK 25 am selben Ort mit demselben Ergebnis fehlgeschlagen:

  ```text
  expected: <WorkResult(processed=1, more=false)>
  but was:  <WorkResult(processed=1, more=true)>
  ```

- Die normalen Zustandsassertionen (beide markierten Instanzen `ABORTED`, je ein Audit mit dem
  vorgesehenen Actor, persistentes `CANCEL`, regulärer Wiederanlauf, fortgesetzte Nachbarinstanzen)
  und die erste Gruppenerwartung (`processed=1`, `more=true`) wurden vor dem Fehlpunkt erfolgreich
  durchlaufen. Der beobachtete Fehler betrifft genau die letzte Ergebnismeldung. Keine geschützte
  fachliche Entscheidung oder Schrittausführung ist Gegenstand dieses engen Rotbelegs.

### Positive Seite des Vorzustandsvergleichs

`b63750911` führt exakt die zwei WorkResult-Erwartungen im regulären bestehenden Fall. Der tatsächlich
beobachtete vorherige Implementer-Lauf `iam-289-review-pg-retry.log` meldet BUILD SUCCESSFUL (2m33s).
Die committeten PASS-Stempel stimmen mit den beobachteten Laufwerten überein:

| Einheit | Ergebnis | Hash |
|---|---|---|
| `test-blf-testing-jdk21` | PASS | `12628aee2014c71b3e1c393a5a57a92ede7266418b0f06604376db09d936622f` |
| `test-blf-testing-jdk25` | PASS | `577c0056d3a3d8e5cc67cfa6df04d016d2ee344e5811945650ac4c9a5e63efa8` |

Die Portdateien unter `blf-api` sind zwischen den beiden geprüften Commits gleich. Der gezielte
Unterschied im alten tatsächlichen Produktzustand ist damit am gewöhnlichen Ergebnispunkt nachgewiesen.
Die positive Seite wird mit dem vorhandenen konkreten Laufbeleg bestätigt; ein zweiter neuer Lauf war
nicht Teil dieser Vorzustandsprüfung.

### Laufartefakte

Arbeitsablage des Verifiers unter `/tmp`, eigene Kopie `iam-289-workresult-proof.mYnqkT/repo`.
Das einmalige Laufprotokoll `iam-289-workresult-vorzustand-test.log` belegt den tatsächlich erwarteten
Fehler. Setup-Log `iam-289-workresult-setup.log` enthält Basis, Werkzeugprüfung und Test-Diff-Status.

| Artefakt | SHA-256 |
|---|---|
| `iam-289-workresult-proof.patch` | `304e80cf456fdc3cdd88db368d5b7af8f4e36ec3bfa155bf3522e100a6068b7a` |
| `iam-289-workresult-vorzustand-test.log` | `b9b07dbca1983519bd2cf8dcf66d6aaafc36c6ef88a0bb152d2a020ff0f2efca` |
| ProcessActivationTest XML JDK 21 | `a72d74c7c4e1bf8796865dc8d4bfc185f0b107cfdeb1a67916c62cac70b0d907` |
| ProcessActivationTest XML JDK 25 | `313d67857ee27f874058898b1b633f920cda5c3ad97b6c93fe94765f99be8dbe` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein für den engen geprüften WorkResult-Teilbeleg zu F-3. Der tatsächlich ausgeführte
Vorzustandslauf und der bereits vorhandene positive Prüfstand bestätigen die trennende Assertion zur
letzten Ergebnismeldung. Die Zwischenbeurteilung `2026-12-21-slice-289-verifikation-zwischenstand.md`
hält die weiterhin offenen Kausalnachweisformen zu geschützter Entscheidung, besonderer Sperrwirkung,
atomarem Rücklauf, Upgrade-Bestandswahrung und Audit-Herkunft fest. Diese eigenständigen Zusagen und die
DoD des gesamten Slice bedürfen der finalen unabhängigen Verifikation.

**Übergabe:** Dieser Lauf-Beleg wird dem Implementer und Planner übergeben. Er gehört zum Nachweis des
konkreten Fälligkeitsorakels aus F-3. Kein weiterer Testlauf, keine Mutation einer Produktprüfung und
keine Closure- oder Lifecycle-Entscheidung durch den Verifier.
