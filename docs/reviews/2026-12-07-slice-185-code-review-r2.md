# Review-Report: slice-185, Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 bis F-9.

**Gegenstand:** `slice-185`, Diff `9e6e6050..1caa7c01`, Stand `1caa7c019b95a90454513d8ed7e8a5e83b074185`.
Der Diff umfasst die Aufteilung in `9f88b98e`, die Änderungen in `8a6d674b` und die Dokumentation.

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

- `slice-185` §1 und §3 ab Planstand `1b7871b9`, Implementer-Übergabe, [AGENTS.md](../../AGENTS.md).
- [SPEC-123, SPEC-222, SPEC-227, SPEC-300, SPEC-382, SPEC-480, SPEC-481 und SPEC-482](../../spec/specification.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (Proposed).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 | MEDIUM | Das neue Leseorakel hält die Kette von A während der Abweisung unverändert im Zähler. Eine Auflösung des fremden Cursors vor der Policy gegen die Kette von B oder die Installation bleibt bei anschließendem `ACCESS_DENIED` unsichtbar. | `SPEC-481` Nr. 1–3 und §3 | `AuditQueryContract.kt` · `fixture.queryReadCount(auditA) == priorReads` | Ja, beim Aufruf mit dem fremden Cursor allein B vor der Policy lesen und den Abweisungscode beibehalten. | Früher Datenzugriff bleibt hinter richtigem Fehlercode verborgen |
| F-6 | MEDIUM | Die Memory-Fixture kürzt Ereignisse und Prüfpunkte kompatibel. Das öffentliche Fallorakel prüft die exakte verbleibende Ereigniskette, bei den Prüfpunkten allein die Abwesenheit des jüngsten. Eine Fixture kann beide Prüfpunkte entfernen und das Ereignis des älteren stehen lassen. Die Verifikation kann weiter ohne bekannte Sequenz `OK` und mit bekannter Sequenz `CHECKPOINT_NEWEST_MISSING` ergeben. | `SPEC-222` Nr. 2 d) und 4 e), §3 | `AuditVerifierContract.kt` · `fixture.checkpoints(auditB).none { it == newest }` | Ja, die komplette Prüfpunktliste beim Kürzen leeren und den bisherigen Kettenzustand wiederherstellen. | Pflichtfall lässt einen abweichenden Prüfstand zu |
| F-10 | LOW | Die Beschreibung von `AVR-SC-01` sagt, alle vier Ketten hätten nach dem Prüfpunkt noch ein angefügtes Ereignis. Für den gelöschten Mandanten endet die Kette beim Ereignis des Prüfpunkts. Die Retention-Beschreibung nennt „hinter dem aufbewahrten Präfix“, obwohl das Präfix im Fall entfernt wird und das nicht fällige Glied die Grenze setzt. | AGENTS.md §3.7 | `slice-185` §3 · „alle eigenen intakten Ketten mit Prüfpunkt und danach angefügtem Ereignis“ und „hinter dem aufbewahrten Präfix“ | Nein, die Formulierungen sind am Fallaufbau prüfbar. | Beschreibung sagt mehr als der Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Archivgrenze und Online-Folge werden mit gegenläufigen UUIDs bzw. Ereigniszeiten geprüft. Die Kennungs- und Zeitmutationen greifen getrennt auf die Sortierung zu. |
| F-3 und F-4 | Ein plausibler `PLANNED`-Datensatz trägt Eintritts- und Austrittsdatum. Der exakte Seitenvergleich hält das weiterhin sichtbare Datum und alle anderen Ereigniswerte. Beide Policy-Fehler sind separat einstellbar und einzeln geprüft. |
| F-5 | Die Fixtures bestücken alle vier Ketten vor dem ersten Aufruf. Die eventbezogenen Prüfgrenzen sind pro Aufbau verschieden. Die Gegenprobe liest die zuletzt angelegte Kette und lässt die angefragte Scope-Kennung im Bericht stehen. |
| F-7 und F-8 | Das überfällige Archivglied hinter einer noch nicht fälligen Zeile bleibt als vollständiger Datensatz erhalten. Die Gegenprobe löscht es zusätzlich. Beim Signaturausfall unterscheiden eine direkte Archivsicht und die berichtete Anzahl den Ketteninhalt von seiner Speicherlage. Die Gegenprobe verschiebt die junge Zeile ohne Löschung. |
| F-9 | Der System-Principal im Initialisierungsereignis lautet `bootstrap`. |
| Katalog und Refactoring | Der Satz jeder Gegenprobe wird exakt mit den roten Kennungen verglichen. `ERROR` muss leer bleiben. Die aufgeteilten Retention-Orakel vergleichen die Prüfgrenzen und zusätzlich die Installationskennung im Gegenereignis. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Früher Datenzugriff bleibt hinter richtigem Fehlercode verborgen ·
Pflichtfall lässt einen abweichenden Prüfstand zu · Beschreibung sagt mehr als der Fall.

## Verdikt

**Merge-blockierend:** ja. F-2 und F-6 bleiben in den öffentlichen Fallorakeln teilweise offen.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
