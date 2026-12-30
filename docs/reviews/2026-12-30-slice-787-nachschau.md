# Review-Report: slice-787 — Nachschau — 2026-12-30

**Review-Art:** Code, gezielte Nachschau zu F-1 bis F-3 aus dem ersten Review von slice-787.

**Gegenstand:** Korrekturen auf dem Zweig `slice-787` zur Basis `5a043f04a` auf `main`, von
„Schlüsselliste befristen, Vergleich an das Schreibziel binden und Suchformen prüfen“ bis einschließlich
„JVM-Sollformen und Laufbelege für die korrigierten Vergleiche nachziehen“.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- slice-787 §§1–4, erster Reviewbericht vom 30. Dezember und Korrekturbericht des Implementers.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), ARC-061,
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 6,
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 1 und 2,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3–6, `harness/README.md`, `.claude/agents/reviewer.md` und `.claude/commands/implement-slice.md`.
- Die Suche des ersten Reviews nach `keys`, `POLICY_MAX_DURATION`, `PSEUDONYMIZATION_UNAVAILABLE`,
  `Gleichheitsformen`, `Ereignisgrundlage`, `SPEC-238`, `SPEC-401` und `SPEC-457` führt für die Korrekturen
  zu SPEC-238 Nr. 1 b), c) und f), SPEC-388 Nr. 7 b), SPEC-393, SPEC-401 Nr. 1 e) und Nr. 4 a) (1), (5)
  und (8), SPEC-457 Nr. 5 a) sowie ARCH-NEG-40 a).

---

## Findings

Keine neuen Befunde.

### Ausgang der Befunde des ersten Reviews

| ID | Ausgang | Nachweis am korrigierten Stand |
|---|---|---|
| F-1 HIGH | behoben | `Basiskomposition` bindet `ruleForms` an die Prozessauswertung. `KeysWithinDeadline.read` begrenzt den Abruf auf 1000 ms und wahrt eine kürzere Restfrist der Policy. Auf dem eigenen Thread liest der Provider allein mit der Mandantenkennung. Bei Fristablauf ergibt die fehlende Liste über `pseudonymOperation` den Ausfall. |
| F-2 HIGH | behoben | Die Schranke für UPDATE_OBJECT liegt vor der Prüfung in `OriginalStateRecording.prepare`. Erst wenn O das auslösende Objekt nennt und das Feld feststeht, erreicht es `uncertainOnBypass`. Bei offener Kennung schließt ein fest fremder Typ auch einen offenen Eintrag aus. |
| F-3 MEDIUM | behoben | `ProcessPseudonymKernelWorld` sammelt die von `ruleForms` zurückgegebenen Formen. `noDisclosure` bezieht sie ein. O6 verlangt nach dem Wechsel ausdrücklich eine Form unter mac-2, die keine gespeicherte Version trägt. |

### Gegenproben und Laufbelege

Die JUnit-Berichte zeigen die drei roten Fälle der ersten Probe. Mit direktem Abruf schließt der Prozess
beim Selbstvergleich ab. Die vorzeitige Prüfung hält die fremde Schreibung auf. Die zusätzliche Ausgabe der
allein für den Vergleich ermittelten Form trifft die Prüfung in O6. In der zweiten Probe bleibt diese Ausgabe
beim alten Orakel unentdeckt. Der Vergleich von `originalState` scheitert noch bei bekannter fremder Zielart und
offener Objektkennung. Mit der ergänzten Typprüfung und ohne die künstliche Ausgabe sind alle zehn Fälle der
Klasse grün. Der gefilterte Klassenlauf ist allein durch JUnit belegt. Der Stempelabschluss dieses Teillaufs
meldet wegen ausgelassener Einheiten Exit 2.

Im vollständigen Lauf endeten `make -k test contract-test integration-test spec-abdeckung port-signaturen-check gates`
und die Wiederholung von `make port-signaturen-check gates` auf dem geprüften Stand mit Exit 0.
`make e2e-embedded` endete nach der Typkorrektur mit Exit 0 und enthält O14. Bis zum Stand der Nachschau
änderten sich danach nur Planumbruch, Matrix, JVM-Sollformen und Stempel. Die Nachschau hat die übergebenen
Laufbelege ausgewertet und keine eigenen Testläufe gestartet.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security/` | geprüft, ohne Befund. Abruf der Schlüsselliste, Restfrist und Fehlerweg. |
| `blf/core/blf-process/` | geprüft, ohne Befund. Befehlsart, Zieltyp, Kennung und offene Felder. |
| `referenzanwendung/src/main/` | geprüft, ohne Befund. Bindungen für Prozess, Auswahl und Quellenführung. |
| `blf/testing/blf-testing/` | geprüft, ohne Befund. O4, O6, O19, O20 b und O22. |
| `docs/plan/planning/` und `docs/developer/` | geprüft, ohne Befund. Plan und Matrix. |
| `harness/` und `harness/sensors/` | geprüft, ohne Befund. Sensorbeschreibung und Bindung. |
| `tools/repo/process-proof/` | geprüft, ohne Befund. Sollformen der Eintragsbildung und der Komposition. |
| `stempel/` | geprüft, ohne Befund. Laufbelege und Stempelprüfung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind geschlossen.

**Übergabe:** An den Implementer zur unabhängigen Verifikation. Der gemeinsame Fall R3/O6 und die Prüfung der
Zusammenführung liegen nach §4 beim später integrierenden Slice. Beide standen außerhalb dieser Nachschau.
