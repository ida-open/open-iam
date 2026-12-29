# Review-Report: slice-745 — Nachschau — 2026-12-29

**Review-Art:** Code, unabhängige Nachschau zu F-1 bis F-5 aus dem Erstbericht.

**Gegenstand:** Die Korrekturen von slice-745 nach dem Erstbericht. Der gemeinsame Vorgänger mit dem Hauptzweig
ist `ba0d7988e`. Geprüft sind die Änderungen am Ausstellerfenster, den Speicherantworten und den Prüffällen.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-29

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

- [Erstbericht](2026-12-29-slice-745.md) mit F-1 bis F-5 und den Nachweislücken R16 und R20,
  [Prüfung der Fensterregel](2026-12-29-slice-745-spezifikation.md), slice-745 §§1 bis 4, `AGENTS.md` §§3 bis 6,
  `harness/README.md`, ARC-055, ARC-056 und ARC-101. Die Aufbewahrung aus slice-514 ist abgegrenzt.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und n),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) f),
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und die weiteren Entscheidungen im Erstbericht.
- Suche in der gesamten Spezifikation nach `IssuerRejection`, `ISSUER_REJECTION`, `Abweisungen am Aussteller`,
  `Uhren der Instanzen`, `IRP-SC-`, `BGW-SC-05`, `BGW-SC-08`, `RecordCursor`, `SEC-112` bis `SEC-114`
  und `E2E-056`. Gelesen sind SPEC-300 Nr. 2 e), SPEC-352 Nr. 7, SPEC-441 Nr. 1 a), SPEC-446 Nr. 3,
  SPEC-486, SPEC-533, SPEC-534, die Sicherheitsfälle und E2E-056.
- Korrekturdiff, Mutationsdiffs und JUnit-Berichte beider JDKs sowie der PostgreSQL-Fälle.
  Die Arbeitsberichte `745-review-belege.md`, `green745review.log`, `g745revlinks.log`, `unit745review.log`,
  `pair745review.log` und `e745review2.log` sind lokale Belege des Implementers.

## Findings

Keine neuen Befunde. Die Nachschau prüft die Korrekturen und die zugehörigen Gegenproben.

| ID im Erstbericht | Ausgang | Beleg |
|---|---|---|
| F-1 HIGH | Behoben | `RejectionCounter.closed` erkennt den Abschluss an `total > limit` ohne Überhang. `capture` beginnt bei E minus 1 ms nach dem Abschluss ein neues Fenster frühestens zu E mit `total` 1. Bei E bleibt es bei einem Sammelereignis. R24 erkennt Wiederöffnung und Überlappung. |
| F-2 HIGH | Behoben | `increment` führt Minimum und Maximum über alle Messwerte. Für 2, 1, 4, 3 Sekunden ergeben sich zunächst 1 bis 2, dann 1 bis 4 mit Anzahl 4. R25 prüft die Zeile und beide Auslöser des Sammelereignisses. Die Mutationen `First` und `Last` scheitern getrennt. |
| F-3 HIGH | Behoben | `RejectionCounters.lock` vergleicht den gelieferten Aussteller mit dem angeforderten Schlüssel. R22 vertauscht I und J in der Antwort zur Erfassung und zur Sammlung. Beide Male bleiben Zeilen, Audit und Metrik unverändert. Ohne den Vergleich scheitert der Fall. |
| F-4 MEDIUM | Behoben | `due` prüft die gesamte Seite vor der ersten Verarbeitung. R23 erkennt zwei Treffer bei Grenze 1, doppelte Kennung, falsche Ordnung, abweichenden Cursor, Fälligkeit in der Zukunft und widersprüchliche Zähler. Die Gegenproben zeigen Fehler an der Ausnahme oder am unveränderten Zustand. |
| F-5 MEDIUM | Behoben | `IssuerRejectionWorld.backgroundSubject` vergleicht nach jedem abgewiesenen Aufruf am Kern die vollständigen Feldmengen mit den Werten vor dem Aufruf. Bei unverändertem Fehler und Änderung allein von `total` oder `over_count` melden genau BGW-SC-05 und BGW-SC-08 die veränderte Zeile. |

### Nachweise am korrigierten Stand

- R16 beobachtet `EXCLUSIVE`, Schreiben und `AuditWriter.append` in dieser Reihenfolge. Die vierte Abweisung
  bei Grenze 3 bleibt ohne Aufruf des Schreibers. Die Mutation `Head` setzt den Aufruf vor die Sperre und
  scheitert an der Folge. Beobachtet wird der Eintritt in den Schreiber. Die Sperre des Kettenkopfs selbst
  liegt in dessen Zuständigkeit.
- R20 führt die neuen Pflichtspalten `window_end` und `window_limit` in Schema und Migrationspaar.
  Ohne das Paar melden `ModultabellenNachweisIntegrationTest` und `NeutralesUpgradeIntegrationTest`
  ausdrücklich das fehlende `issuer-rejection-upgrade`.
- R26 prüft beide Richtungen des Konfigurationswechsels. Die neue Zahl und Dauer gelten ab dem nächsten
  Fenster. Die Mutationen `ResetLimit` und `ResetEnd` scheitern unabhängig. Der PostgreSQL-Fall verwendet
  zwei Instanzen mit verschiedenen Uhren und Einstellungen gegen dieselbe Datenbank.
- Je JDK 21 und 25 sind 21 Ausstellerfälle grün und in den gesonderten Mutationsberichten je 17 Fälle
  mit genau einem Fehler pro mutierter Klasse rot. Die regulären Läufe belegen 602 Vertragsfälle und fünf
  Integrationseinheiten. Der erste Gate-Lauf meldete Verweisfehler. Nach der Linkkorrektur endete
  `make gates` mit Exit 0. Der zusätzliche Lauf `make e2e-embedded` vor der Nachschau endete mit Exit 0
  und 395 Fällen, darunter alle drei Fälle in `IssuerRejectionPostgresTest`.
- Die Nachschau verwendet die vorhandenen Build- und Testbelege. Der Implementer meldet frühere Aufrufe
  mit `git commit -m` abweichend vom vorgeschriebenen Weg über eine Nachrichtendatei. Die Nachrichten der
  Korrekturen enthalten die Anforderungs- und Entscheidungskennungen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security` | Geprüft, ohne Befund. Zeilensperre, Fensterwechsel, Zeitbereich und Fehlerantwort stimmen mit der geänderten Regel überein. |
| `blf/testing/blf-testing` | Geprüft, ohne Befund. Gegenproben unterscheiden falsche Werte, Reihenfolge und Wirkung bei gleichbleibendem Fehlercode. |
| `blf/adapters/driven/blf-persistence-postgresql` | Geprüft, ohne Befund zu Pflichtspalten und Nachweis des Migrationspaares. |
| `referenzanwendung` | Geprüft, ohne Befund zur gemeinsamen Zeile bei Uhrenversatz. |
| `spec`, `docs/plan`, `docs/reviews` | Geprüft, ohne Befund zur Fensterregel und zur Abgrenzung der Träger. |
| `docs/user`, `docs/referenzanwendung`, `harness` | Geprüft, ohne Befund zu den geänderten Einstellungen und Prüffällen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen. Die Klassen des Erstberichts bleiben der Closure zugeordnet.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** An die unabhängige Verifikation. Die E2E-Läufe am integrierten Abschlussstand stehen aus.
