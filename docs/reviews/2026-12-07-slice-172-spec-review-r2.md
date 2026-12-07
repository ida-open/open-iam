# Review-Report: slice-172, Nachschau — 2026-12-07

**Review-Art:** Spec. Nachschau zu F-1 bis F-3.

**Gegenstand:** `slice-172`, Diff `6adc6432..cc5eb99a`, Stand `cc5eb99a8ce2f2cd2730bdd521d0b2c7748fa0ea`.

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

- `slice-172`, F-1 bis F-3 des Reviews zu `6adc6432`, [AGENTS.md](../../AGENTS.md).
- [SPEC-362, SPEC-411, SPEC-428 und SPEC-480](../../spec/specification.md).
- [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Aufnahme bei gleichzeitigem Abschalten | Behoben. Zustandswechsel, Startfreigabe, Stopp und die tatsächliche Aufnahme werden gemeinsam serialisiert. Der Wechsel nach `SHUTTING_DOWN` sperrt alle gebundenen Worker, einschließlich derer mit ausstehendem Startsignal. Bereits angenommene Arbeit behält die Frist nach Nr. 7. |
| F-2 · Fehlergrenze für Rückrufe | Behoben. Startsignal, Stoppsignal und OIDC-Quittierung sind lokale Signale, die ohne Ausnahme zurückkehren. Die Voraussetzungen liegen vor dem letzten fehlerfähigen Schritt vor. Verbindungen und Warten auf Arbeit sind kein Teil dieser Signale. |
| F-3 · Wiederanwendung der Vermerke | Behoben. Bei eingeschalteter Ablage ruft Phase f) `applyArchivedMarks` je Mandant nach dessen Löschprotokoll auf, auch beim Start ohne `RestoreNotice`. Ein Lesefehler liefert `ARCHIVE_UNAVAILABLE` vor den Schritten g) und h). |
| Reihenfolge und Abhängigkeit | Audit-Restore und Einstellungen bleiben in d) und e), die anschließende Audit-Prüfung in g). Die bestehende Freigabe der OIDC-Abweichung setzt erfolgreiche Erfassung und den geforderten Mandantennachweis voraus. Der gemeinsame BLF-Vertrag trägt den neuen Aufrufweg zum gebundenen IAM-Teilnehmer. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind behoben.

**Übergabe:** Lokal an den Architect. Die Nachschau war statisch.
