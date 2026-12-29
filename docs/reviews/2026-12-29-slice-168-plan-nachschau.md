# Review-Report: slice-168 und slice-795 — 2026-12-29

**Review-Art:** Plan, unabhängige Nachschau zum [Planreview](2026-12-25-slice-168-plan-review.md)
und zum [Textreview](2026-12-25-slice-168-text-review.md).

**Gegenstand:** Schnitt der Pläne von `c37425f98` bis `f2a06671f` auf `main`, einschließlich der
angenommenen Klärung in `5a8b48cfd` und der Lieferstände von slice-279 und slice-739.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex · **Datum:** 2026-12-29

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

## Eingangs-Kontext

- slice-168 S1 bis S9, slice-795 L1 bis L6, slice-279 G1 bis G14 und R1, slice-739 B10 bis B15,
  slice-740 C9 und C11 bis C15, slice-512 RF-1, slice-664 P3. AGENTS.md §§3 bis 6.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [ARC-061](../../spec/architecture.md#arc-061) und ARC-089.
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Suche in der Spezifikation nach `SEC-24`, `PSEUDO-E2E-006`, `PSEUDO-E2E-009`, `PSEUDO-E2E-020`,
  `Rückführung`, `Abfrage` und `Wiederholung`. Gelesen wurden SPEC-057, THR-029, SPEC-239 Nr. 3 bis 5,
  SPEC-241 Nr. 2, SPEC-242, SPEC-443 Nr. 4 und 5 und SPEC-484.
- [Nachschau zu slice-279](2026-12-28-slice-279-nachschau.md),
  [Nachschau zu slice-739](2026-12-29-slice-739-nachschau.md),
  [Verifikationsbefunde](2026-12-29-slice-739-nachschau-verifikationsbefunde.md),
  [Merge-Review](2026-12-29-slice-739-merge-review.md) und [Nachschau](2026-12-29-slice-739-merge-nachschau.md).

## Findings

### Ausgang je Befund vom 25. Dezember

| Befund | Ausgang | Nachweis |
|---|---|---|
| Plan F-1 | geschlossen | Beide Pläne führen Matrix, Teststufen, Mutationen und Satztabelle. Die Herstellbarkeit einzelner Fälle steht unten. |
| Plan F-2 | geschlossen | Die Basiskomposition mit PostgreSQL trägt S5 bis S7 und S9 sowie L2 bis L6. Der Portvertrag bleibt getrennt. |
| Plan F-3 | geschlossen | SPEC-239 Nr. 3 b) bindet den Umfang an die Anforderung. S8 und S9 vergleichen die tatsächliche Ausgabe. RF-1 trägt die zusätzlichen Eingabefelder an der Schnittstelle. |
| Plan F-4 | teilweise geschlossen | G2 bis G10, B10 bis B12 und B15 sind abgegrenzt. Der neue Lieferstand zu L1 steht in N-2. |
| Plan F-5 | geschlossen | slice-168 hängt von slice-279 und der angenommenen Klärung ab. Erst slice-795 braucht auch slice-739 und slice-740. |
| Plan F-6 | geschlossen | Beide Pläne führen Stempelprüfung, bedingte Integration und alle E2E-Läufe nacheinander auf dem Stand für main. |
| Plan F-7 | teilweise geschlossen | Beide Dateitabellen nennen Testkit, Fixture und E2E. Die Bindung der Berichte und der Tests bleibt offen, siehe N-2 und N-4. |
| Text F-1 | geschlossen | SEC-24 (d) und S8 unterscheiden vier Klartexte bei Leserecht auf alle vier. S9 übernimmt den Aufbau. |
| Text F-2 | geschlossen | Die Anwenderdokumentation nennt bei REIDENTIFICATION_DENIED den Anfordernden und dieselbe Person. |
| Text F-3 | geschlossen | §1 und die Dateitabelle von slice-168 führen den festgelegten Umfang und beide Objekte. |

### Befunde am geprüften Stand

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | A darf beim ersten Aufruf allein ein anderes Objekt lesen. Schon dieser Aufruf scheitert ohne Aufzeichnung, sodass der zweite Aufruf auch mit fehlerhafter Rechteprüfung bei der Wiederholung ACCESS_DENIED liefern kann. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), SPEC-484 Nr. 1, SPEC-443 Nr. 4 und 5 | slice-168 §3 S2 · „mit Leserecht allein an einem anderen Objekt“ | ja, `make test` mit Prüfung des ersten Ergebnisses | Orakel ohne Eingang |
| N-2 | MEDIUM | Beide Pläne führen neue lokale Kernfälle auf, doch der gemeinsame Bericht bindet beide Ports allein an das Double. Für L1 führt `PseudonymizationRunPortTest` den Katalog bereits lokal mit `RunFixture` aus, ein weiterer lokaler Lauf lässt den fehlenden Adapter im Bericht unerkannt. | [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), beide Pläne §2 Port | slice-168 §3 · `ReidentificationKernelContractTest.kt`, slice-795 §3 · `PseudonymizationRunKernelContractTest.kt`, `ContractGateTest.kt` · `catalogs("driving", pseudoDrivingEntries)` | ja, `make test` und `make contract-test`, Fallmenge je Adapter | Dateitabelle unvollständig |
| N-3 | MEDIUM | L2 vergleicht die Rückführung und liest den Fortschritt. Die Gleichheitsabfrage fehlt, sodass der Fehler „Suche allein unter dem neuen Schlüssel während des Laufs“ beim noch unveränderten 501. Objekt unbemerkt bleibt. | [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), SPEC-242 PSEUDO-E2E-009 | slice-795 §3 L2 · „Rückführung über den Port vor dem Lauf“ | ja, `make e2e-embedded` mit der Mutation aus L2 | Tragende Stelle ohne Fall |
| N-4 | MEDIUM | Beide Dateitabellen lassen die Beschreibung von `make test` aus. Damit fehlt bei Umsetzung nach Tabelle der Nachzug für die dort ausgeführten Unit-Fälle, dieselbe Klasse wie in slice-739 beim Merge. | AGENTS.md §4, Merge-Review zu slice-739 F-3 | slice-168 und slice-795 §3 · „neue Fälle der Targets“ | nein, Vergleich aller betroffenen Targets mit Sensorzeile und Beschreibung | Sensor-Beschreibung nicht nachgezogen |

S2 betrifft die Klasse „Orakel ohne Eingang“ des Planreviews auch nach der Klärung von SEC-24.
Der Vergleich umfasst alle Eingänge der beiden Matrizen. Die Abgrenzung von S3 nennt bereits den Fall, dass
die Zuordnung vor Einbindung nicht herstellbar ist. Für N-2 gilt der Abgleich je Port und Adapter auch im Fall
„die Rückführung führt die Fälle auch mit der bisherigen Fixture aus“. Dessen `single` unterscheidet nur Port
und Fallkennung. Für N-4 gilt der vollständige Abgleich beider Tabellen mit `make test`, `make contract-test`
und `make e2e-embedded`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` | Umfang von Freigabe und Audit am Port geprüft, ohne Befund |
| `docs/plan/adr/` | Zuschnitt von Kern und E2E geprüft, ohne Befund |
| `docs/plan/planning/done/` | Übergaben von slice-279 und slice-739 geprüft, ohne Befund |
| `docs/plan/planning/open/` | Aufteilung auf slice-512, slice-664 und slice-740 geprüft, ohne Befund |
| `docs/user/` | Fehlerbeschreibung geprüft, ohne Befund |
| `blf/core/blf-security/` | Aufzeichnung nach Rechteprüfung und erneute Prüfung am Typ gelesen, ohne Befund |
| `blf/testing/blf-testing/` | Bisherige lokale Ausführung von L1 geprüft, ohne Befund am Bestand |
| `harness/sensors/` | Trennung von Testlauf und Zusammenführung des Berichts geprüft, ohne Befund am Bestand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Orakel ohne Eingang · Dateitabelle unvollständig ·
Tragende Stelle ohne Fall · Sensor-Beschreibung nicht nachgezogen.

## Verdikt

**Merge-blockierend:** ja, für die unveränderten Pläne. Der Schnitt trägt. Beide Startbedingungen von
slice-168 sind erfüllt. Vor dem Bau bleiben N-1, N-2 und N-4. Für slice-795 bleiben N-2 bis N-4 sowie
die Abschlüsse von slice-168 und slice-740.

**Übergabe:** an den Planner zur Korrektur und danach zur gezielten Nachschau. Reine Planprüfung,
keine Builds, Tests oder Mutationen. Die Verifikation der Umsetzung bleibt getrennt.
