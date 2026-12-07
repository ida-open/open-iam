# Review-Report: slice-186, Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 bis F-3.

**Gegenstand:** `slice-186`, Diff `17799019..e15bc565`, Stand `e15bc56589a3ff93bcbeca2073b973fd2868bc6c`.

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

- `slice-186` §3, F-1 bis F-3 des Code-Reviews zu `17799019`, [AGENTS.md](../../AGENTS.md).
- [SPEC-104, SPEC-123, SPEC-352 und SPEC-441](../../spec/specification.md).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Zielkette und vollständige Vorprüfung | Behoben. Der Schreiber prüft den expliziten Kettengeltungsraum und jeden Draft vor dem ersten `AuditLog.append`. Die Gegenprobe stellt einen passenden Draft vor den unpassenden und verlangt null Aufrufe. Eine Installationstransaktion darf für einen explizit gewählten Mandanten schreiben; dafür prüft der Positivfall Zielkette und Hashwurzel. |
| F-2 · Java-Aufrufform | Behoben. Der öffentliche Sekundärkonstruktor führt die bisherigen 13 Parametertypen in derselben Reihenfolge. Der Test sucht und ruft diesen JVM-Konstruktor über Reflection auf. Die optionale `tenantId` beim Lesen ist dokumentiert. |
| F-3 · Installations-Fixture | Behoben. Die neuen Installationszeilen führen `AUDIT_CHECKPOINT`, `EXECUTED` und die Installationskennung. Der AuditLog-Fall läuft auch mit einem Adapter-Wrapper, der diese Eingangsform beim Seal prüft; der bestehende Chain-Store-Fall prüft die gespeicherte Kettenkennung. |
| Mandanten-Kodierung | Die Kettenwurzel verwendet die vorab abgeglichene Mandantenkennung. Die Ereigniskodierung und die bisherigen festen Hashvektoren bleiben in dieser Nachschau unverändert. |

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

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
