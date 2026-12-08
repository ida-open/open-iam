# Review-Report: slice-259 — Löschbatch im Datenbanklauf — 2026-12-08

**Review-Art:** Code und Laufbeleg gegen Slice-Plan und Spezifikation.

**Gegenstand:** Integrationskandidat `662fe0f5` auf Basis des Hauptzweigstands `308a5234`. Geprüft sind die
drei roten Neuberechnungsfälle und die Löschanweisung im Adapter.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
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

- `slice-259` und sein Plan zum gemeinsamen Limit aller vier Datensatzarten.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  SPEC-441 Nr. 4 d), Nr. 6 f) und PERS-CT-26,
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) und `AGENTS.md` §§3–6.
- JUnit-Ergebnisse für `OutboxUndNeuberechnungsspeicherTest` und
  `PostgresRecalculationDurchstichTest` aus `make durchstich`.

---

## Findings

Das Schema folgt dem Reviewer-Skill und
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Das DELETE kann beim Lesen der gesperrten IN-Unterabfrage einen größeren Batch als angefordert entfernen. Bei Limit 2 entfernt der erste Lauf 3 Zeilen. Bei Limit 4 meldet PERS-CT-26 im abgeleiteten und im Referenzschema jeweils 5 entfernte Zeilen. | SPEC-441 Nr. 4 d) und Nr. 6 f) | `PostgresRecalculationInputs.kt` · `(SELECT $key FROM $table WHERE tenant_id = ? ORDER BY $key LIMIT ? FOR UPDATE)` | Ja, `make durchstich` meldet drei Abweichungen. | Löschbatch überschreitet sein festes Limit |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Löschvertrag und Testorakel | Geprüft, ohne Befund. Der vorhandene Datenbankfall fordert [2, 1, 0]. PERS-CT-26 zählt alle Datensatzarten und fordert [4, 2, 0]. Beide Fälle lesen den Fremdbestand. |
| SQL-Geltungsraum und Restetat | Geprüft, ohne weiteren Befund. Das DELETE und seine innere Auswahl binden denselben Mandanten. Der Kotlin-Restetat übernimmt die tatsächliche, schon zu hohe Zahl des vorigen DELETE. |

Der übergebene Lauf meldet 122 Tests und drei Fehler. Der beobachtete Effekt liegt hinter der SQL-Datengrenze.
Die Unterabfrage bindet keinen stabilen Batch vor dem äußeren DELETE. Die konkrete Planform wurde statisch
eingegrenzt. Der Lauf enthielt keine gesonderte Ausführungsplanprobe.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Löschbatch überschreitet sein festes Limit.

## Verdikt

**Merge-blockierend:** ja. F-1 steht offen.

**Übergabe:** Implementer korrigiert F-1 und führt die bestehenden Orakel erneut aus. Die Outbox verwendet
ebenfalls eine begrenzte Sperrauswahl in einer DELETE-Unterabfrage. Ihr Fall blieb im gelesenen Lauf grün.
