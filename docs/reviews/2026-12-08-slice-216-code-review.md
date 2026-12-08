# Review-Report: slice-216 — 2026-12-08

**Review-Art:** Code gegen Slice-Plan, Spezifikation und Repository-Konventionen.

**Gegenstand:** `slice-216`, `2a435810..c4d301b2`. Vor-Code-Plan `20e26c55`, Implementierung `35304697`,
Doku-Umbruch `aad92fdb` und Erweiterung des Mutationskatalogs `c4d301b2`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-216` §1 und §3, die Spezifikationsentscheidung `366ebfd7` sowie die früheren Einzelnachweise aus
  `slice-167`, `slice-219`, `slice-239` und `slice-240`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- `ARC-061`, `ARC-071`, `SPEC-239` Nr. 3 g), `SPEC-300` Nr. 3, `SPEC-428` Nr. 2 a),
  `SPEC-441` Nr. 8 a), `SPEC-443` Nr. 1, 4 und 7 und `SPEC-484` Nr. 5 und 8.
- `AGENTS.md` §3 und §4.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Nach `READY` prüft kein `resume`-Fall zugleich einen fehlenden Mandanten und eine formungültige Kennung. Vor `READY` greift ausschließlich `NOT_INITIALIZED`, im Formfall ist Mandant A gesetzt. Ein Adapter kann nach `READY` bei dieser Kombination `SCHEMA_VALIDATION_FAILED` ausgeben, bevor er den Mandanten prüft, und besteht beide Fälle. | `SPEC-484` Nr. 8, `SPEC-300` Nr. 3 und Slice §3 | `PseudonymizationRunScenarios.kt` · `refusesBeforeReady`, `checksTheFormOfTheCommandId` | ja, isolierte Gegenprobe der Prüfsequenz in `make test` | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Formprüfung und fachliche Erlaubnis | Geprüft, ohne Befund. Alle drei Operationen kombinieren einen Formfehler und fehlende Rechte und trennen den Doppelverstoß von den beiden Einzelverstößen. Bestehende Positivproben decken die zulässigen Zeichen und beide Längenränder ab. Drei getrennte Mutanten ziehen die fachliche Erlaubnis vor die Form. |
| Bereitschaft und bestehende Kontextfälle | Geprüft. Vor `READY` gewinnt `NOT_INITIALIZED`; `request` und `decide` prüfen im laufenden Kontext die Kombination aus fehlendem Mandanten und leerer Kennung in `requiresATenant` aus `slice-239`. F-1 betrifft dieselbe Kante bei `resume`. |
| Aufbewahrungsrand der Rückführung | Geprüft, ohne Befund. `.18` prüft das identische Request-Ergebnis und ein wirkungsloses Replay der Entscheidung auf terminalem Grant. Andere Inhalte sind am Rand Konflikte. Unmittelbar danach wird der Zustand neu geprüft und dieselbe Kennung kann für einen neuen gültigen Aufruf verwendet werden. |
| Aufbewahrungsrand von `resume` | Geprüft, ohne Befund. `.11` prüft den unveränderten Lauf in `PENDING`, Konflikt bei geändertem Inhalt und Zustandserneuerung nach einer Millisekunde. Die jüngere Aufzeichnung bleibt gültig. Eine Gegenprobe pro Port verändert allein den Gleichheitsvergleich. |
| Erneute Autorisierung und alte Gegenproben | Geprüft, ohne Befund. Die Fachberechtigung wird für eine formgültige Wiederholung weiterhin nach Inhalt und gespeichertem Resultat behandelt. `c4d301b2` ergänzt die exakten erwarteten Fälle für drei vorhandene Berechtigungsmutanten aufgrund der neuen Einzelkontrollen in `.17` und `.8`. |
| Schnittstelle, Teil-Vermerke und Dokumentation | Geprüft, ohne Befund. Keine neue öffentliche Signatur. Die Doku erläutert die bestehende Steuerung der Uhr und den ruhenden Worker. Die bisherigen E2E-Grenzen zu Gruppen und produktiven Ereignissen bleiben ausgewiesen. `aad92fdb` bricht die beanstandete Dokumentationszeile um. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft den im §3 genannten Vorrang des Aufrufkontexts bei Formprüfung.

**Übergabe:** `git diff --check 2a435810 c4d301b2` Exit 0. Der Review erfolgte statisch am festen Diff.
Kompilierung, tatsächliche Mutantenmengen und Laufbelege werden im integrierten Gate geprüft.
