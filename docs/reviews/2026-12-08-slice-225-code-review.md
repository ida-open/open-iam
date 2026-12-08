# Review-Report: slice-225 — 2026-12-08

**Review-Art:** Code gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** `slice-225`, `e3730640..5709045a`, Vor-Code-Plan `e8bd75ff`.

**Skill:** `.harness/skills/reviewer.md` @ `5709045a` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- Plan `slice-225` §§1–3, insbesondere die Aufbauten für `OCP-SC-20` bis `-26`.
- Lastenheft zur Objektmutation, Pseudonymisierung, Zuverlässigkeit und zum Datenschutz, `ARC-061`, `ARC-062`,
  `SPEC-235` Nr. 4, `SPEC-236` Nr. 5, 7 und 8, `SPEC-237` Nr. 4, `SPEC-242`, `SPEC-246`, `SPEC-440` Nr. 5
  und `SPEC-443` Nr. 3 bis 5.
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md), Festlegungen aus `slice-169`.
- Frühere Reviews zu `slice-218` und `slice-169`, Roadmap-Zeile zu `wave-004-kern` und `AGENTS.md` §3.
- Code-Basen in diesem Bericht sind `blf/testing/blf-testing/src/main` und `blf/testing/blf-testing/src/test`.
  Der feste Stand wurde gelesen. Der aufgeführte Doku-Befund stammt aus dem bereitgestellten Gate-Log.

---

## Findings

Das §Output-Schema des Reviewer-Skills und `v7.0.0` · `regelwerk/modul-10-review-harness.md`
§Ziel-Form: Reviewer-Skill führen die Befunde.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Vor dem Abgleich prüft `OCP-SC-22` die Abweisung und unveränderte Objekt- und Relationsdaten. Ein Adapter kann zuvor `PseudonymVault.find` aufrufen und nach der korrekten Zeilenprüfung denselben Fehler liefern. | `SPEC-236` Nr. 7 a), Plan §1, Reviewer-Skill „Tragende Stelle ohne Fall“ | `ObjectPseudonymFailureScenarios.kt`, `fresh.refuses("aktiver VAULT vor Abgleich")` | ja, Gegenprobe mit vorgezogener Tresoroperation in `make contract-test` | Prüfumfang kleiner als die Zusage |
| F-2 | MEDIUM | Die für `OCP-SC-20` und `-21` gestellten Adapterausnahmen melden allein den Operationsnamen. Ein Adapter kann diese fremde Meldung als Text seiner fachlichen Abweisung weiterreichen, ohne dass die Klartextprüfungen der beiden Fälle ansprechen. | `SPEC-236` Nr. 8, Plan §3, [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `MemoryObjectVault.kt`, `RuntimeException(operation.name)`; `ObjectPseudonymFixture.kt`, `fun failPseudonymization` | ja, Gegenprobe mit fremder Meldung und einem markierten Attributwert in `make contract-test` | Prüfumfang kleiner als die Zusage |
| F-3 | MEDIUM | Der Plan weist die Produktfälle zu Speicher, Ereignis und Log der Kernwelle zu. Weder deren Roadmap-Zeile noch der dort geführte Slice für Rückführung und Läufe enthält `PSEUDO-E2E-011` oder dessen Abnahmepunkte. | `SPEC-242`, Plan §§1 und 3, `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst | Plan, `Der Produktbeleg für persistierte Transaktion, Sperren, Ereignis und Log bleibt`; Roadmap, `wave-004-kern` | nein, Vergleich der Planungsträger | Benannt statt gebaut ohne Träger |
| F-4 | LOW | Die Vertragszelle des Sensors hat in `5709045a` 230 Zeichen bei erlaubten 200. Der bereitgestellte Gate-Lauf meldet `section-cell-oversized`. | Doku-Gate, `harness/README.md` §Sensors | `harness/README.md`, `Objekt mit Pseudonymisierungsfehlern` | ja, `make docs-check` | Zellenlänge überschritten |
| F-5 | LOW | Die Zeile des `ContractCase` zu `OCP-SC-26` in `src/main` hat 122 Zeichen. | Reviewer-Skill „Kotlin-Zeile über 120 Zeichen“ | `ObjectPseudonymFailureScenarios.kt`, `ohne erneute Berechtigungsprüfung nach SPEC-443 Nr. 4` | nein, Zeichen gezählt, Reviewer-Skill hält die Grenze | Kotlin-Zeile über 120 Zeichen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing/src/main` · Testorakel | Geprüft. Über F-1 und F-2 hinaus ohne Befund zu aktivem VAULT bei wieder genanntem Klartext, unabhängiger Fortführung bei fehlendem VAULT, Vorrang einer erfasst beendeten Zeile und Wiederholung mit lesbarem sowie vernichtetem MAC. |
| `blf-testing/src/test` · Speicher und Gegenproben | Geprüft. Der frische Aufbau trennt die zurückgenommene erste Siegelzeile vom dauerhaft verbrauchten Zähler. Die Gegenproben zu beiden Eigenschaften ändern unterschiedliche Zustände. Der Gewinner eines Suchschlüsselkonflikts wird separat festgeschrieben, und der zweite Konflikt hat einen eigenen Abweisungspfad. |
| `docs/developer` und Planung | Geprüft. Die Berichtsteile halten die optionale Ausfallsteuerung und die Produktgrenze ausdrücklich fest. Der Produktträger bleibt F-3. |
| Hard Rules und Sensorgrenze | Keine Änderungen an Produktionsquellen, Gate-Schwellen, Suppressionen oder Stempeln im geprüften Diff. Bekannter Zellenbefund F-4. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfumfang kleiner als die Zusage · Benannt statt gebaut ohne Träger ·
Zellenlänge überschritten · Kotlin-Zeile über 120 Zeichen

## Verdikt

**Merge-blockierend:** ja, F-1 und F-2 an den Vertragsproben, F-3 beim Eintrag des Produktträgers vor Closure.
F-4 ist bereits im Gate sichtbar. Die Review-Rolle hat keinen zusätzlichen Gate- oder Durchstichlauf ausgeführt.

**Übergabe:** F-1 und F-2 an den Implementer, F-3 an den Planner. Der Verifier prüft auf dem integrierten Stand.
