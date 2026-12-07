# Review-Report: slice-227, Nachschau zur Veröffentlichung — 2026-12-07

**Review-Art:** Code und Konsistenz mit der geänderten Spezifikation.

**Gegenstand:** `slice-227`, Korrekturcommit `bba1f5e3`, Diff `1524f7dd..bba1f5e3`.
Der Vorgänger des Slice auf `main` ist `8da1b07f`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-227` §3 und [erstes Code-Review](2026-12-07-slice-227-code-review.md).
- [SPEC-513 Anm. 6 und SPEC-081](../../spec/specification.md), [AGENTS.md](../../AGENTS.md).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7–8 und
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) Nr. 2–3.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-3 | MEDIUM | Wird das Dateisystem von `stempel/` nach der ersten Veröffentlichung schreibgeschützt, scheitern die nächste Ablage und das Löschen der ersten Gruppe. Der Abschluss meldet Exit 2, doch der nächste Lauf kann diese Gruppe nach Wiederherstellung der Schreibbarkeit übernehmen, obwohl SPEC-513 bei einem gemeldeten Ablagefehler ihren Entzug zusagt. | [SPEC-513 Anm. 6 Nr. 5](../../spec/specification.md), [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 7 | [tools/repo/stempel.sh](../../tools/repo/stempel.sh) · `Beleggruppe $kennung konnte nicht entzogen werden` und `ENTSCHEIDUNG[$kennung]="uebernommen"` | nein, die neuen Fälle von `make stempel-probe` simulieren Ablagefehler bei möglicher Rücknahme | Doppelter Ablage- und Rücknahmefehler lässt Gruppe übernehmbar |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Fehler an einer späteren Gruppe bei möglicher Rücknahme | geprüft, ohne Befund. Der Abschluss erfasst die Gruppe nach Entzug des alten Stempels und vor Ablage der neuen Berichte. Bei einem Ablagefehler löscht er sowohl diese Dateien als auch die zuvor neu veröffentlichte Gruppe. |
| Fehler am finalen Laufstatus bei möglicher Rücknahme | geprüft, ohne Befund. Die Veröffentlichung gehört zur selben Fehlerbehandlung. Sie folgt allen Beleggruppen. |
| Proben und Sensorbindung | geprüft, ohne Befund. Die Fälle beobachten die frühere Veröffentlichung vor dem Fehler, prüfen die Rücknahme beider Gruppen und erwarten keinen gültigen Laufstatus. Der Sensorindex nennt die erweiterte Prüfung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Doppelter Ablage- und Rücknahmefehler lässt Gruppe übernehmbar.

## Verdikt

**Merge-blockierend:** ja. Der in §3 geplante Entzug bereits neu abgelegter Gruppen ist bei einem gemeldeten
Ablagefehler mit anschließendem Löschfehler offen. In diesem Fall läuft der EXIT-Trap und meldet das fehlgeschlagene
Löschen. Beim nächsten Lauf fehlt eine Schranke gegen die Übernahme der zurückgebliebenen Gruppe.

**Übergabe:** Lokal an den Implementer per Nachschau-Report. Der Review hat den festen Stand statisch geprüft.
