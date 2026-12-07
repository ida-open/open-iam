# Review-Report: slice-187, Spezifikation G-185-1 — 2026-12-07

**Review-Art:** Spec. Katalog der Audit- und Ausstellerfälle.

**Gegenstand:** `ba41baa42af0c1f81740e8eca54df85025674e46`, Basis `af0ed6ee`.
Verglichen mit dem veröffentlichten Quellstand `f9de2a0ed5c20399d284e4828d3ed28e854c6ea9`
und dem Vertragsbericht aus dem Integrationslauf zu `6a1596cb`.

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

- Architect-Übergabe zu G-185-1 und `slice-185` §3.
- [SPEC-123, SPEC-299, SPEC-300, SPEC-481, SPEC-482 und SPEC-480](../../spec/specification.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Kurzform von `ART-SC-01` ordnet die Kettenposition sowohl dem Überführen als auch dem Entfernen zu. Das Orakel trennt beim Überführen Commit-Zeit und Ereigniszeit. Das abgelaufene Glied hinter der Aufbewahrungsgrenze liegt schon vor dem Lauf im Archiv und unterscheidet damit gezielt die Entfernung. | `SPEC-482` Nr. 9, `slice-185` §3 | `specification.md` · „Commit-Zeitpunkt und Kettenposition bestimmen Überführung und Entfernung“ | Nein, der engere Nachweisumfang ist am Aufbau ablesbar. | Verkürzte Beschreibung der Nachweisgrenze |
| F-2 | LOW | `IRP-SC-02` liest sich beim Fensterende als Zeitangabe für die Ausgabe des Sammelereignisses. Der Fall setzt die Uhr auf dieselbe Grenze und ruft dort ausdrücklich `record` auf. Dieser Aufruf erzeugt die belegte Reihenfolge. Der Teil-Vermerk lässt die Hintergrundarbeit weiterhin offen. | `SPEC-300` Nr. 2 e), `slice-185` §3 | `specification.md` · „Am Zeitpunkt des Fensterendes kommt das Sammelereignis“ | Nein, der Aufruf als Auslöser steht im Fallaufbau. | Verkürzte Beschreibung der Nachweisgrenze |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Exakte Fälle und Fachstellen | Jede Kennung steht genau einmal am zugehörigen Driving Port. `AUQ-SC-01..03` stehen in `SPEC-481` Nr. 7. `AVR-SC-01..03` und `ART-SC-01..03` stehen getrennt in `SPEC-482` Nr. 9. `IRP-SC-01..03` stehen an `SPEC-300` Nr. 2 e), `IKR-SC-01..02` an `SPEC-480` Nr. 6 f). |
| Bericht und Teilgrenzen | Der JSON-Bericht meldet 541 Fälle und `PASS`. Alle vierzehn Kennungen liegen unter den erwarteten fünf `portId` im Memory-Aufbau mit `PASS`. Genau `AVR-SC-02`, `ART-SC-01`, `ART-SC-03` und `IRP-SC-02` tragen die im Normtext genannten Teil-Vermerke. |
| Bestehende Nachweise und Grenzen | `ISO-09`, die Form der ECDSA-Signatur und das Verhalten bei ausschließlich NOTICE-Befunden bleiben unverändert. `AUQ-SC-02` nennt den Driving-Code und die Beobachtung an den eingerichteten Ketten. Die getrennte Ausnahmeform für den Driven Port bleibt G-10 zugeordnet. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Verkürzte Beschreibung der Nachweisgrenze.

## Verdikt

**Merge-blockierend:** nein. Kennungen, Portzuordnung und Teil-Vermerke stimmen mit dem berichteten Katalog überein.

**Übergabe:** Lokal an den Architect per Review-Report. Die Prüfung war statisch.
