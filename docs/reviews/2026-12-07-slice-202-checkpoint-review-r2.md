# Review-Report: slice-202, Nachschau des Teilstands — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 bis F-5.

**Gegenstand:** `slice-202`, Korrekturcommit `eb2f2135`, Diff `7696f55d..eb2f2135`.
Der Vorgänger `0ccac15b` liegt auf `main`.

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

- `slice-202` §1 und §3, [AGENTS.md](../../AGENTS.md), Befunde des ersten Reviews zu `7696f55d`.
- [SPEC-299, SPEC-300, SPEC-314, SPEC-315, SPEC-424, SPEC-465 und SPEC-531](../../spec/specification.md).
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 1–3 und
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Audit bei Rollen- und Angebotsänderung | Behoben. Die Fälle schlagen eine echte Änderung vor und lesen die vorherige Objektversion. Nach der Freigabe vergleichen sie beide vollständigen Audit-Definitionen mit den erwarteten Feldsätzen und Werten. Weggelassene Definitionen und ein geänderter Feldwert haben getrennte Gegenproben. |
| F-2 · Fremde und unbekannte Grant-Kennung | Behoben. `GRT-SC-02` vergleicht Fehlercode und Text bei gleichem Mandant-B-Kontext und passender Version. `FOREIGN_GRANT_TEXT` ändert nur den Text. Der exakte Code `ACCESS_NOT_GRANTED` bleibt als Teil-Vermerk offen. |
| F-3 · Abweisung bei abweichender Ressourcenerlaubnis | Behoben. Jede der drei Abweisungen verlangt weiter `ACCESS_DENIED` sowie einen unveränderten Datensatz, eine bestehende Relation und keine neue Outbox-Zeile. Eigene Gegenproben ändern nur die Relation bzw. schreiben trotz Abweisung ein Ereignis. |
| F-4 · Korrelation von Kommando und Ereignis | Behoben. Die Anlege-, Freigabe- und Entzugsfälle geben die bekannte ID aus dem Aufruf an das Event-Orakel weiter. `OUTBOX_WRONG_CALL` prüft die Abweichung. Hintergrundaufrufe ohne übergebene Korrelations-ID haben keinen fest vorgegebenen Wert. |
| F-5 · Nachholen fälliger Übergänge | Behoben. Beide Worker-Fälle lassen je einen neuen Datensatz erstmals nach der Beginn- und Endegrenze verarbeiten und prüfen Datensatz, Relation und Ereignisse. Gegenproben mit ausschließlicher Gleichheit scheitern getrennt für Beginn und Ende. |
| Offene Lieferung | Die Lesesicht des Rollen-Neuberechnungsauftrags und der dazugehörige `ROLE_RECALCULATION`-Fall bleiben Gegenstand der ausstehenden Entscheidung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein für den geprüften Teilstand. F-1 bis F-5 sind behoben.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch. Die offene Lieferung,
Gate-Ausführung und Verifikation bleiben eigene Schritte der Slice-Closure.
