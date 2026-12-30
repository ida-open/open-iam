# Review-Report: slice-740 — Nachschau 2026-12-29

**Review-Art:** Code, gezielte Nachschau zu F-1 und F-2 des Erstberichts

**Gegenstand:** slice-740 auf Basis von main `41cce2bb7`. Geprüft sind die Planergänzung „Abbruch in der Gruppe
und Rückführung am ursprünglichen Objekt einplanen“ und der Stand „Gruppenabbruch an den Aufrufer geben und
reparierten Wert am Port zurückführen“ mit den Änderungen an `PseudonymEqualityForms.kt`, `RekeyVault.kt`,
`RekeyAttemptTest.kt`, `RekeyEntriesTest.kt`, `RekeyWorld.kt`, `harness/README.md` und `harness/sensors/test.md`.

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

- Erstbericht slice-740, Plan §§1–3 mit C6a und C18, AGENTS.md §§3–4,
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), ARC-061,
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md).
- Suche und Abgleich wie im Erstbericht, insbesondere `PSEUDONYMIZATION_RUN`, `getForUpdate`,
  `REKEY_VAULT`, `reidentify` und Abbruch des aufrufenden Fadens in SPEC-236 Nr. 7–8, SPEC-237 Nr. 5,
  SPEC-241 Nr. 2 b) und f) sowie SPEC-486 Nr. 1 b).

## Findings

| ID | Ausgang | Nachschau |
|---|---|---|
| F-1 | geschlossen | `RekeyVault.migrateEntry` reicht die `InterruptedException` aus `getForUpdate`, `open`, `mac`, `seal` und `reseal` unverändert weiter. Nach dem Rollback setzt `TenantRun.failed` das Unterbrechungszeichen und wirft dieselbe Ausnahme. C6a prüft alle fünf Stellen, Identität der Ausnahme, Zeichen, ausbleibenden Fortschritt, unveränderte Siegelung, unberührten zweiten Mandanten und Abschluss beider Mandanten nach Lease-Ablauf. |
| F-2 | geschlossen | C18 beobachtet an Objekt 1 zunächst `REIDENTIFICATION_NOT_POSSIBLE`. Objekt 4 setzt denselben Klartext und erhält das ursprüngliche Token mit Siegelung unter V2. Nach Antrag und Freigabe durch zwei verschiedene Principals liefert `DefaultReidentification.execute` für Objekt 1 den erwarteten Wert. Das gilt bei Vernichtung laut Provider und bei allein im erfassten Stand sichtbarer Vernichtung. |

Die Ausgangsstände aller Dateien des Gegenproben-Patches stimmen mit den geprüften Git-Objekten überein.
Für JDK 21 und 25 enthalten die JUnit-Berichte jeweils acht erfolgreiche reguläre Fälle und sechs gezielt
fehlgeschlagene Gegenproben, ohne übersprungene Fälle. Das verschluckte Abbruchsignal führt je Aufrufstelle
zum fehlenden Unterbrechungszeichen. Die falsche Tokenbindung der Zusatzdaten bei der erneuten Mutation
führt in `GrantVault.recover` zu `PSEUDONYMIZATION_UNAVAILABLE` bei der Rückführung des ursprünglichen Objekts.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security` · Fehlerpfad der Gruppe und Bindung der Zusatzdaten bei der Rückführung | geprüft, ohne weiteren Befund |
| `blf/testing/blf-testing` · C6a, C18 und Testaufbau | geprüft, ohne weiteren Befund |
| `docs/plan/planning`, `harness` · Plan, Sensorzeile und Beschreibung zu `make test` | geprüft, ohne weiteren Befund |

Die Nachschau verwendete den festen Git-Stand und die übergebenen Testbelege. `git diff --check` blieb ohne
Befund. Die Nachschau umfasst keine eigene Ausführung der Gates, der Integration oder der E2E-Fälle.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Beide Klassen des Erstberichts sind geschlossen.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Verifier für die unabhängige Prüfung der Lieferpunkte und Laufbelege.
