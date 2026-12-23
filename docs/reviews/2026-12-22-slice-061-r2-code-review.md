# Review-Report: slice-061 R2-Produktbau — 2026-12-22

**Review-Art:** Code gegen den freigegebenen Plan und die technischen Entscheidungen.

**Gegenstand:** `e23ef45d8..f4a32ce9a`, fester Commit `f4a32ce9a`.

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

- slice-061 §2 und §3, angenommene
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md),
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [R2-Nachschau](2026-12-21-slice-061-adr-0150-spec-plan-nachschau.md).
- SPEC-001, SPEC-004 j), SPEC-235/236/237, SPEC-253 Nr. 10 c), SPEC-254, SPEC-386 Nr. 8/9,
  SPEC-402 Nr. 7 b)/c)/d), SPEC-440 Nr. 6 k), SPEC-441 Nr. 4 g), SPEC-446 Nr. 3 h), SPEC-460 Nr. 10.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), AGENTS.md.
- Bisherige Teilnachschauen der Einrichtung, Relation, Anlage und Zuweisung und des Formnachweises.
- Fester Diff und tatsächliches Unit-Laufprotokoll `/tmp/061-r2-tests-r6.log`.
  Keine eigene Codeänderung oder Testausführung. Vertrag, PG-Integration und weitere Sensoren laufen noch.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| H-1 | HIGH | Bei Neuschreibung eines bestehenden nicht mehr geltenden Kontos nennt die R2-Schreibmenge auch `activation_pending`, obwohl das unterstützte Legacy-Layout diese optionale Position weder im Konto noch in der Historie führt. Die neue registrierte Schreibmengenprüfung verhindert deshalb den regulären VERIFIED-Abschluss des Legacy-Kontos. | SPEC-253 Nr. 10 c), SPEC-441 Nr. 4 g) (2), [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Nr. 4 | `Accounts.kt` Z. 93–109 und `MANAGED`, `PostgresStores.kt` Z. 262–264, `durchstich.sql` Z. 237–261, `Basiskomposition.kt` Z. 302–310 | regulärer PG-VERIFIED-Durchstich der Legacy-Kontofortschreibung | Schreibumfang passt nicht zum gebundenen Speicherprofil |
| M-1 | MEDIUM | Der neue gemeinsame `objectUpdate`-Vertragsfall besitzt reguläre Wert-, Stand-, Historien-, Versionskonflikt- und Rücklaufbelege. Der vorgesehene eigenständige Nachweis der neutralen Eingabegültigkeit und der vollständigen Nachzustandsbindung des aktualisierten öffentlichen Speichervertrags fehlt im gemeinsamen Vertragsbestand. | [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Nr. 1/2 und Fitness Function, SPEC-441 Nr. 4 g) (2), slice-061 §3 | `StandCauseStoreContract.kt` Z. 290–334 und Adapterproben | lokaler gemeinsamer öffentlicher Portvertrag mit erwarteten Programmfehler- und No-Write-Ausgängen; reguläre Sensorläufe | konkrete vertragliche Beleglücke |
| M-2 | MEDIUM | Der neue `heldUnchanged`-Zweig besitzt einen geschuldeten Abschluss mit unverändert fortbestehendem Vermerk, unveränderter Standmenge und REJECTED-Audit, auch zusammen mit einer anderen regulär geschriebenen oder bestätigten Position. Der neue Worker-Fall belegt die Policy-Wiederholung, neue Vermerkwirkung und Vermerkende, aber noch nicht diesen eigenen regulären Abschluss. | SPEC-004 j), SPEC-386 Nr. 9 a), [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Nr. 3, slice-061 §3 | `RecalculationRightCheck.kt` `heldUnchanged`, `RecalculationRunner.kt` `completeHeld`/`writeCompared`, `RecalculationRunnerClaimTest.kt` `recordsCalculationCausesWithTheRequiredMarkerAndCompletion` | tatsächlicher normaler Worker-Fall, Beobachtung der Standmengen und des Abschlussaudits | konkrete vertragliche Beleglücke |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| P1, Wertbindung | Die gemeinsame Funktion prüft die exakte Zuordnung und den erwarteten benannten Nachzustand vor der Speicherung. Beide PG-Speicher sperren den tatsächlich gespeicherten Stand, vergleichen Version und vollständigen aus der Schreibmenge gebildeten Nachzustand. Der Memory-Speicher übernimmt denselben Vergleich. Dezimalwerte und Dezimallisten sind normalisiert, DATETIME folgt der Mikrosekundenform. Fehlender Wert, leere Liste und Undetermined bleiben getrennte Wertzustände. Die vorgelagerte Speicherformprüfung und registrierte Typform sind im Code vorhanden. Eigenständige Belege siehe M-1. |
| P1, Persistenz | Die Standvereinigung folgt dem erfolgreichen Versionsschreiben in derselben tatsächlichen Transaktion. Der gemeinsame positive Vertragsfall beobachtet auch unveränderte Nachbarpositionen, Versionskonflikt und Rücklauf. Die PG-Vertrags-/Integrationsläufe des finalen Standes sind ausstehend. |
| P2, Objektwriter | Der Schreibumfang folgt den tatsächlich benannten Eigenschaften und wirksamen WriteContext-Ursachen. Der Gleichwertzweig vereinigt die Standmenge unter der vorhandenen Objektbindung ohne zusätzliche Version oder Meldung. Die bisherigen Version-/Positionsbelege, geprüften Prozessfelder und Ereignispfade bleiben im versionserzeugenden Zweig erhalten. Regulärer neuer Gleichwertfall prüft die Standmenge, Nachbar und unveränderte Version. |
| P3, Berechnung | Die neue Ausgabezuordnung liest die zu jedem tatsächlich gebildeten Ergebnis gehörenden Eingangspositionen und Kantenmengen einschließlich leerer Kanten. Die bestehende Sperrung, erneute Vorbereitung unter den Sperren, der Auftrags-CAS, die separate Gegenstands-/Rechteprüfung und Ereignisursachenbindung sind im Diff erhalten. Der neue Memory-Fachfall beobachtet verschiedene Eingangsstände, benannten Zweig, leere Kante und getrennte Ausgaben. Der Policygrenz-/Wiederaufnahmefall beobachtet Vermerkwirkung, Audit, zustandsbezogene Ursachenbindung und späteres Vermerkende. Eigener fortbestehender Vermerk siehe M-2. |
| P4, Kontofortschreibung | Die neue Ursachenverwendung stammt vom verifizierten Auftrag und verbleibt in dessen Transaktion. Der Memory-Fachpfad beobachtet Gleichwertfortschreibung, geänderten Zustand, Entfernung einer optionalen Eigenschaft und erhaltenen Nachbar. Die bestehende Paarführung, Verifikations- und Relationslogik bleibt erhalten. Der Legacy-Layout-Abgleich H-1 bleibt zu lösen. |
| Laufbelege | Im R6-Lauf ist `BUILD SUCCESSFUL in 2m 43s` beobachtet. Tatsächlich liefen PG-, Engine-, Testing- und Provisioning-Unit-Einheiten auf beiden JDKs. Die erzeugten Stempel stehen im überprüften Commit. Vertragsbericht, finale Integrationen, Portsignatur, Struktur-/Formprüfungen, Abdeckungsmatrix, vollständiges Gate und serielle E2E-Abnahme auf dem abschließenden Stand sind noch ausstehend. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

**Merge-blockierend:** ja, bis zum konkreten Legacy-Kompositionsbefund und den beiden ausdrücklich vorgesehenen
Belegen. Der R2-Bau besitzt ansonsten die tatsächlichen geprüften Schreiber und gebundenen Wert-/Standpfade.
Die noch laufende Vertrags-/PG- und abschließende unabhängige Verifikation bleibt geschuldet.
