# Review-Report: slice-061 E2E-Korrekturen — 2026-12-22

**Review-Art:** Code, gezielter Review der Durchstichkorrekturen.

**Gegenstand:** `ab254a46c..dab60d80f`, fester Commit `dab60d80f`.
Produktstand `95d8b47f5` unverändert.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- slice-061 §2/3, [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md), SPEC-402 Nr. 7,
  SPEC-309 Nr. 3, SPEC-386 Nr. 7–9, SPEC-401 Nr. 4 und SPEC-441 Nr. 4 f)/g), ARC-004/087.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), AGENTS.md.
- Die fachliche Aufteilung von slice-061, slice-566, slice-315, slice-561, slice-562 und slice-563 bleibt maßgeblich.
  Die bisherigen Nachweise der Standwahl, der Prozessaktivierung und der Formprüfung aus slice-545,
  slice-289 und slice-308 bleiben verbindlich.
- Vorheriger Produktreview und gezielte Nachschau, unabhängige Verifikationsnachschau, tatsächlicher erster
  Embedded-E2E-Bericht (`/tmp/061-closure-e2e-r11-fail`), R13-Laufberichte. Der Review erfolgte lesend
  auf den festen Commits. Die reguläre erneute E2E-Abnahme ist separat koordiniert.

## Findings

Keine konkreten Findings im geprüften Diff.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `LegacyRoleFixture.kt`, `ProzessTest.kt`, `GanzerWegTest.kt`, `ProzessLadeauditDurchstichTest.kt`, `KeycloakDurchstichTest.kt` | geprüft, ohne Befund. Die im Testaufbau neu angelegten Rollen werden über `PostgresObjectStore.insertFixture` in einer gebundenen Mandantentransaktion gespeichert. Die fachlichen Legacy-Eigenschaften und die Version bleiben erhalten, die reguläre Anlage schreibt die benötigten Standträger mit der tatsächlichen Einrichtungsursache des Prüfaufbaus und die Versionshistorie. Die acht im R11 fehlgeschlagenen `ProzessTest`-Fälle behalten ihre fachlichen Prüfungen für Vergabe, Entzug, CAS, Replay, Outbox, Audit und Rücklauf. |
| `RegistryLegacyDurchstichTest.kt`, `RegistryObjectPortDurchstichTest.kt`, `PostgresPseudonymVaultDurchstichTest.kt` | geprüft, ohne Befund. Die getrennten Legacy- und Tresor-Datenbanken erhalten die regulären erforderlichen Schemaergänzungen, die lokale direkte Writerbindung erhält den PG-Standport. Die bisherigen Versionen und Relation, Thread-/Transaktionsbindung und Gleichwertwirkung sowie die Tresor-/Objekt-Atomarität und Abweisungsorakel bleiben erhalten. Die Teständerungen adressieren die fünf betroffenen R11-Fälle. |
| `MutationRightsBackgroundPostgresTest.kt` | geprüft, ohne Befund. Der Fall der abgewiesenen eigenen Prozesszuweisung und ihrer fortdauernden Abweisung nach fremder Fortschreibung beobachtet weiterhin Prozessstatus, Zuweisung, Relation, Sollzustandsmeldung und REJECTED-Audit. Ein eigener regulärer Fachfall beobachtet die tatsächlich wirksame vorherige Rollenvergabe, die beiden Rechenstufen und die geschuldete Zurückhaltung des später begünstigenden Ergebnisses mit unbestimmtem Wert, Vermerk, Abschluss, REJECTED-Audit und erhaltenem Zuweisungsbestand. Der ursprüngliche positive Zwei-Stufen-Fall mit Ereignisurhebern bleibt erhalten. |
| `ProzessRechtePostgresTest.kt`, `ProzessRechteFixture.kt` | geprüft, ohne Befund. Der zusätzliche Anlageursachenfall beobachtet die Schutzabweisung, den unveränderten Objektanker, die unveränderte Zuweisungslage, Relation, Ereignisse und Revision sowie den gescheiterten Schritt. Die beiden vorbestehenden Entzugsfachfälle führen ihre tatsächliche Ausgangszuweisung über reguläre Prozessschritte herbei. Der erlaubte Entzug, der geschützte Fortbestand beim Verbot und der erfolgreiche Entzug bei einer Erlaubnis behalten ihre jeweiligen ursprünglichen Zustands- und Auditprüfungen. |
| `ProzessStandwahlPostgresTest.kt` | geprüft, ohne Befund. Die reguläre Fallback-Gegenüberstellung behält den Commitvergleich, die Selektionsprüfung, den Ausführungszustand, die Zuweisungs-, Ereignis- und Revisionsausgänge einschließlich der vorhandenen NoEffect-/Rücklaufgrenzen. Der eigenständige Fall fortdauernder Anlageursachen belegt die Schutzabweisung und erhaltene Zustände. Für den zulässigen Rollenfall nach Eigenkopie liegt die erwartete Ursachensumme vor der Rollenwirkung fest. Die neue Summenbildung liest die vor der Wirkung bestehenden erforderlichen Eingangspositionen, Objektanker und Zuweisungslage und verbindet sie mit der zuvor gesicherten Prozess- und Versionsgrundlage. Der spätere gespeicherte Zuweisungsbeleg ist der zu vergleichende Ist-Wert. Beide Standardkandidaten, Rückkehrgrenze, Versions- und Positionsbeleg sowie die bestehenden Fallback-Orakel bleiben erhalten. |
| `harness/README.md`, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | geprüft, ohne Befund. Die Beschreibungen der E2E-Einheit und der betroffenen Fachfälle wurden fortgeführt. Die generierte Matrix weist drei weitere SPEC-402-Fälle aus. Die Stempel der geänderten Testeinheiten entsprechen den beobachteten Laufresultaten. Die Gates und produktiven Verträge bleiben unverändert. |

## Beobachtete Laufbelege

- Erster Embedded-E2E-Lauf R11: 206 Fälle, 188 bestanden, 18 fehlgeschlagen. Die Korrekturen adressieren sämtliche
  betroffenen Gruppen. Die Fehlerliste steht im gesicherten R11-Laufprotokoll.
- R13 `make test`: tatsächliche Ausführung der Referenzanwendungs-Testeinheiten für JDK 21 und 25 mit PASS,
  einschließlich `compileDurchstichKotlin`, und Übernahme gültiger weiterer Stempel.
- R13 Vertragslauf: 596 PASS, 0 FAIL. R13 Integration: fünf PASS-Einheiten, einschließlich übernommener gültiger
  Stempel und tatsächlich ausgeführter Stichproben.
- R13 Dokumentenprüfung: 0 Befunde. SOLID: 0 FAIL. Abdeckungsmatrix: 3043 markierte Fälle, 0 Befunde.
  Formprüfung: je JDK 3531 geprüfte Quell- und JVM-Formen, 0 Befunde.
- Die tatsächliche erneute Laufprüfung der korrigierten Embedded-E2E-Fälle und der Keycloak-E2E-Abnahme steht aus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein, aus dem gezielten Review ergeben sich keine konkreten offenen Befunde.

Die vorherigen fachlichen Abnahmegrenzen gelten einschließlich der vollständigen tatsächlichen E2E-Nachweise.
Das Review bestätigt den festen Korrekturdiff. Der unabhängige Verifier und die vollständigen Abschlussläufe
bleiben für die Closure maßgeblich.
