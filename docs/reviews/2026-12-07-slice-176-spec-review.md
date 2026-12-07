# Review-Report: slice-176, Archivordnung und Freigabeablauf — 2026-12-07

**Review-Art:** Spec. Prüfung der Entscheide G-166-1 und G-166-2.

**Gegenstand:** `slice-176`, Diff `2939b6f3..2b465f42`, Stand `2b465f42e51c354759da15902a6e3275b3ae0bbf`.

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

- `slice-176` G-166-1 und G-166-2, Review und Verifikation von `slice-166`, [AGENTS.md](../../AGENTS.md).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [SPEC-126, SPEC-239, SPEC-362, SPEC-411, SPEC-441 und SPEC-484](../../spec/specification.md).
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Klausel setzt eine bereits zuerst ausgeführte Berechtigungsprüfung voraus. `SPEC-484` Nr. 1 nennt für `read` den Kreis der Berechtigten und lässt offen, wann darauf geprüft wird. Eine Umsetzung kann daher beim Laden die abgelaufene Freigabe auf `EXPIRED` setzen und den unberechtigten Leser erst danach abweisen. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), `SPEC-239` Nr. 3 g) und 4, `SPEC-484` Nr. 1 | [`spec/specification.md`](../../spec/specification.md) · „Scheitert zuvor eine Berechtigungsprüfung“ | ja — Vertragsfall mit unberechtigtem Leser und beobachtbarer Fristprüfung oder Zustandsänderung | Fristprüfung ohne ausdrücklichen Vorrang der Leseberechtigung |
| F-2 | MEDIUM | `SPEC-239` Nr. 3 a) führt `EXPIRED` ohne ausgehenden Übergang, Nr. 3 g) beschreibt die Anzeige anhand der Uhr und lässt die Ablage offen. Eine reine Neuberechnung kann nach einer zurückgestellten Uhr eine zuvor als `EXPIRED` beobachtete, genehmigte Freigabe wieder als `APPROVED` behandeln und Klartext liefern. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 6, `SPEC-239` Nr. 3 a), d) und g) | [`spec/specification.md`](../../spec/specification.md) · „Die Ablage dieses Status ist Sache der Umsetzung“ | ja — Vertragsfall mit berechtigter Feststellung des Ablaufs, Rückstellen der Uhr und erneutem `read` sowie `execute` | Terminaler Fristablauf bei rückwärts laufender Uhr unklar |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `SPEC-411` Nr. 5 · Archivordnung | Die bestehenden zusammengesetzten Schlüssel behalten ihre Feldreihenfolge. Ihre Textanteile verwenden durchgängig vorzeichenlose UTF-8-Bytes ohne Normalisierung und Spracheinstellungen. Dieselbe Ordnung gilt am Seitenübergang, während die Darstellung des Cursors undurchsichtig bleibt. `CLEAR` steht weiterhin vor `SET`, wie es `SPEC-362` voraussetzt. |
| `SPEC-239` Nr. 3 und 4 · Fristgrenze und Ausführung | `expiresAt` selbst liegt außerhalb der Gültigkeit. Die bestehende Prüfreihenfolge bei `execute` hält Berechtigung und `requestedBy` vor Zustand und Frist. Die zulässigen Zustände vor Ablauf ergeben sich weiterhin aus Nr. 3 a). |
| `SPEC-239` Nr. 5 · Audit | Der Ablauf fügt der geschlossenen Phasenmenge keine eigene Phase hinzu. Die Auditpflicht für Abweisungen und der Ausschluss von Klartext und Pseudonym gelten weiterhin. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fristprüfung ohne ausdrücklichen Vorrang der Leseberechtigung ·
Terminaler Fristablauf bei rückwärts laufender Uhr unklar.

## Verdikt

**Merge-blockierend:** ja. F-1 und F-2 betreffen den beobachtbaren Fristablauf der Rückführungsfreigabe.

**Übergabe:** Lokal an den Architect. Die Prüfung war statisch.
