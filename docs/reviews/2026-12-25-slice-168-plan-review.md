# Review-Report: slice-168 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-168 (Szenarien der Rückführung und der Läufe mit dem Kern),
Commit `c37425f98`; Code auf `main` und
den Zweigen slice-280 (`032c5e56c`), slice-296 (`2ea2ea2e3`), slice-434 (`97dd47135`), slice-775 (`8273a25b9`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-242 (`PSEUDO-E2E-006`, `-009`, `-020`); SPEC-057 (`SEC-24`); SPEC-239; SPEC-241 Nr. 2 und Nr. 3; SPEC-252;
  SPEC-484; SPEC-299 Nr. 2; SPEC-542 Anm. 10 Nr. 6 und Nr. 7
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md);
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `ReidentificationScenarios.kt` mit den Teilen zu Person, Codes und Wiederholung, `PseudonymizationRunScenarios.kt`,
  `ObjectPortKernelContractTest.kt`, `ProtectedValuesDurchstichTest.kt`, `ProtectedValuesFixture.kt`
- Pläne zu slice-279, slice-280, slice-664, slice-739, slice-740, slice-768

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Plan hat keine Matrix, keine Satztabelle, keine Teststufe und keine rote Mutation je Fall. Was „laufen gegen den Kern grün“ heißt, ist offen. | Modul 5; Modul 11 | Plan §2, §3 | ja — lesen | Plan ohne Prüfform |
| F-2 | HIGH | Die Szenarien liegen im Plan als Kernfälle mit Testdoubles in `blf-security`. SPEC-242 verlangt sie als E2E in der Basiskomposition mit dem Scanner über Speicher, Versionen, Outbox, Tresor, Audit, Log und die weiteren Orte. In PostgreSQL liefe nach dem Plan allein `006.24`. `PSEUDO-E2E-009` hätte damit in keinem Slice einen E2E-Lauf. | SPEC-242; [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) | Plan §1, §2, §3 | ja — Dateitabelle | Falsche Teststufe |
| F-3 | MEDIUM | `SEC-24` (d) und der letzte Teil von `PSEUDO-E2E-006` sind am Port nicht herstellbar. `execute` nimmt allein die `grantId`, auch über REST; Objekt und Attribute stehen in der Freigabe. Niemand kann eine Freigabe für ein anderes Objekt vorlegen, und `REIDENTIFICATION_DENIED` entsteht dafür nie. Auch slice-279 hat dazu keine Zelle. | SPEC-484; SPEC-252; SPEC-239 Nr. 4; `SEC-24` | Plan §1, §2, §3 („Freigabe für ein anderes Objekt oder Attribut“) | ja — Signatur | Orakel ohne Eingang |
| F-4 | MEDIUM | Ein Teil ist doppelt. slice-279 belegt `SEC-24` (a), (b), (c) und (f) als Unit (G2, G3, G4, G7, G9), G1, einen Teil von G3 und R1 auch im E2E. slice-739 belegt `list`, `read` und `resume` (B10 bis B12), slice-740 Gruppen, Quarantäne, Wiederaufnahme und Migrationsereignis mit kleinen Zahlen (C7, C12 bis C15, M2). Als Kernfälle entfallen sie hier. | Modul 5 | Plan §2, §3 | ja — Matrizen der drei Pläne | Doppelter Gegenstand |
| F-5 | MEDIUM | Zwei Gegenstände mit verschiedenen Vorgängern in einem Slice. Die Rückführung braucht allein slice-279, die Läufe brauchen zusätzlich slice-739 und slice-740. Zusammen warten beide auf den letzten. | Modul 5, Schnitt nach Lieferwert | Plan §2, §4 | ja — §4 | Schnitt |
| F-6 | MEDIUM | Der Plan nennt weder die Stempel der Integration noch die E2E-Läufe an der Closure. Beide Teile ändern `referenzanwendung/`; alle E2E-Targets sind fällig. | SPEC-542 Anm. 10 Nr. 6 und Nr. 7 | Plan §2 | ja — lesen | Umfang der Läufe |
| F-7 | LOW | Die Dateitabelle nennt keine Dateien; Sensorbeschreibungen und Fixture-Klassen fehlen. Die Fälle mit dem Kern gehören nach `blf-testing`, wie `ObjectPortKernelContractTest`, und nicht nach `blf-security`. | `AGENTS.md` §4 | Plan §3 | ja — Bestand lesen | Dateitabelle unvollständig |

## Antworten auf die Fragen

**Was steht schon als Test?** Auf `main` laufen `PSEUDO-E2E-006.1` bis `.24` und `-009.1` bis `.11` gegen das Double,
keiner gegen den Kern. Den stabilen Teil von `-009` belegt `ProtectedValuesDurchstichTest` („nach einem
Schlüsselwechsel gelten Gleichheit Eindeutigkeit und Token weiter“); dort fehlt allein der Tag. Die Zweige slice-280,
slice-296, slice-434 und slice-775 bringen nichts dazu. slice-768 berührt den Slice nicht.

**Entfällt der Slice?** Teilweise. Es entfallen die Kernfälle aus F-4. Es bleiben drei Dinge, die niemand sonst trägt:
die Portszenarien gegen den Kern, `PSEUDO-E2E-006` mit Scanner und gespeichertem Ablauf im E2E, und `PSEUDO-E2E-009` mit
501 Objekten samt der Rückführung am Ende von `-020`.

**Schnitt:** slice-168 behält die Rückführung und startet nach slice-279. Die Läufe gehen in einen neuen Slice nach
slice-168 und slice-740; er benutzt dessen Fixture. Die Nummer vergibt der Planner.

## Wortlaut

### slice-168, neu: Rückführung

**Titel:** Szenarien der Rückführung mit dem Kern und im E2E.

**Ziel:**

> Die Szenarien von `ReidentificationPort` laufen gegen den Kern, und `PSEUDO-E2E-006` läuft in der Basiskomposition mit
> PostgreSQL, mit Scanner und je Versuch einem Ereignis.

**Liefer-Punkte:**

> - [ ] **Port:** `PSEUDO-E2E-006.1` bis `.24` laufen in `make contract-test` gegen den Kern (S1 bis S4).
> - [ ] **E2E:** `PSEUDO-E2E-006` und `SEC-24` (a) bis (c) und (f) laufen in `make e2e-embedded` (S5 bis S7).

**Closure-Pflichten**, in beiden Slices:

> - [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
>       fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
> - [ ] Der Diff ändert `referenzanwendung/`: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`;
>       §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).

**Ausdrücklich nicht:** `SEC-24` (e) (slice-664); die Läufe (neuer Slice); die weitere Komposition (slice-512);
Kernfälle zu Berechtigung, Frist, Schlüsselzustand und Wiederholung (slice-279, G2 bis G10).

**Matrix** (A fordert an, B gibt frei, C hat keine Berechtigung):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `ReidentificationScenarios` gegen den Kern, alle Mittel der Fixture umgesetzt, auch `ReidentificationIdentityObservations` und `ReidentificationResolutionObservations` | alle 24 `PASS`; die Vermerke zu fehlender Beobachtung stehen nicht im Bericht | Unit (`make contract-test`) | Person beim `APPROVE` nicht verglichen (`.19`); Frist mit `<=` (`.3`) |
| S2 | `G-219-1`: `request` von A mit Leserecht allein an einem anderen Objekt; Objekt gelöscht; Wiederholung mit derselben `commandId` | `ACCESS_DENIED`, Fall in `.22` | Unit (`make contract-test`) | Leserecht am anderen Objekt genügt nach dem Löschen; dieselbe Verletzung am Double: `REPEAT_AFTER_DELETE_OBJECT_LEVEL` |
| S3 | `G-217-2`: Zuordnung von A und B zu derselben Person, Identitätsverwaltung nicht eingebunden; B gibt frei | `APPROVED`, Fall in `.19`. Lässt der Kern eine Zuordnung vor der Einbindung nicht zu, bleibt der Vermerk mit diesem Grund, und S3 entfällt | Unit (`make contract-test`) | Person auch ohne Einbindung verglichen (`PERSON_CHECKED_UNBOUND`) |
| S4 | `G-219-2`: `request` im gesperrten und im vorgemerkten Mandanten | Abweisung; Zahl der Zeilen in `blf_reidentification_grant` unverändert | Unit | Zeile entsteht vor der Prüfung des Mandanten |
| S5 | `PSEUDO-E2E-006`: Anforderung, Freigabe, Ausführung; Selbstfreigabe; zweite Ausführung; C ruft `request`, `decide` und `execute`; stabiles Attribut; Ausführung nach `expiresAt` | Codes nach `SPEC-242`; je Aufruf genau ein Ereignis `REIDENTIFICATION` mit Phase und Ergebnis, abgewiesene mit `REJECTED` und Code; Klartext genau einmal, in der Antwort der Ausführung | E2E | abgewiesener Aufruf ohne Ereignis; zweites Ereignis bei der Ausführung |
| S6 | Scanner nach S5, auch nach einer mit `PERSISTENCE_UNAVAILABLE` gescheiterten Ausführung | Canary und Formen an keinem Ort nach `SPEC-242`, im Tresor allein versiegelt | E2E | Klartext im Ereignis bzw. in der Fehlermeldung |
| S7 | `PSEUDO-E2E-006.24`: Frist verstrichen, je `REQUESTED` und `APPROVED`; zuerst Aufruf durch C, danach berechtigt je `read`, `decide` und `execute`; Uhr zurückgestellt; frische Verbindung | nach C steht der alte Zustand in der Zeile, nach dem berechtigten Aufruf `EXPIRED`, auch nach dem Zurückstellen | E2E | Ablauf mit der Abweisung zurückgerollt; Frist vor der Berechtigung |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `PSEUDO-E2E-006` | S5, S6; „Freigabe für ein anderes Objekt oder Attribut“: nach der Antwort auf Frage 1 |
| `PSEUDO-E2E-006.1` bis `.24` | S1; `.19` S3, `.22` S2, `.24` auch S7 |
| `SEC-24` (a), (b), (c), (f) | S5 |
| `SEC-24` (d) | nach der Antwort auf Frage 1 |
| `SEC-24` (e) | Ausnahme: slice-664 |
| `SEC-24`, Spalte „beide“: weitere Komposition | Ausnahme: slice-512 |
| `SPEC-239` Nr. 5: ein Ereignis je Versuch | S5 |
| `SPEC-239` Nr. 3 g): gespeicherter Ablauf | S7 |
| `SPEC-242`: Scanner, gesteuerte Uhr | S6; S5, S7 |
| `SPEC-300` Nr. 3 d) | S4 |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md): Driving-Port-Szenarien je Umsetzung | S1 |

**Dateitabelle:**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing`, `src/test`: `ReidentificationKernelContractTest.kt`, `ReidentificationKernelFixture.kt` | neu | S1 bis S4 |
| `blf-testing`, `src/main`: `ReidentificationPersonScenarios.kt`, `ReidentificationRepetitionScenarios.kt` | update | S2, S3; das Leserecht je Objekt als eigenes, zusätzliches Mittel, damit bestehende Fixtures weiter laufen (`SPEC-299` Nr. 2 c)) |
| `blf-testing`, `src/testFixtures` und `src/test`: `MemoryReidentification.kt`, `RepetitionDefect.kt`, `RepetitionViolations.kt` | update | Verletzungen zu S2 und S3 |
| `referenzanwendung/src/durchstich/`: die Klasse aus slice-279 zur Rückführung, `ProtectedValuesFixture.kt` | update | S5 bis S7 |
| `harness/README.md`, `harness/sensors/durchstich.md`, `harness/sensors/contract-test.md` | update | neue Fälle der Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix; Stempel schreibt allein der Lauf |

**Start:** slice-279 liegt in `done/`. **Größe:** etwa 9 Kotlin-Dateien.

### Neuer Slice: Läufe der Pseudonymisierung

**Ziel:**

> `PSEUDO-E2E-009` läuft mit 501 Objekten in der Basiskomposition mit PostgreSQL, die Rückführung über den Port gelingt
> nach jeder Vernichtung, und die Szenarien von `PseudonymizationRunPort` laufen gegen den Kern.

**Liefer-Punkte:**

> - [ ] **Port:** `PSEUDO-E2E-009.1` bis `.11` laufen in `make contract-test` gegen den Kern (L1).
> - [ ] **E2E:** `PSEUDO-E2E-009` läuft vollständig, `-020` endet mit der Rückführung über den Port (L2 bis L5).

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | `PseudonymizationRunScenarios` gegen den Kern, mit `setReady`, `principal` samt Aussteller, `setTenantState`, `advance`, `commandIdRetention` | alle 11 `PASS` | Unit (`make contract-test`) | Kennungen vorzeichenbehaftet geordnet (`.6`); `resume` ohne Recht (`.3`) |
| L2 | 501 Objekte, je eigener Klartext, Gruppengröße 500; Worker angehalten vor der Übernahme und nach dem Commit der ersten Gruppe; danach zu Ende, alter Schlüssel vernichtet | `read`: `PENDING` ohne `total` und `unreadable`; `RUNNING` mit 500 und 501; `COMPLETED` mit 501, 501 und 0. Objektzustand unverändert. Rückführung über den Port vor dem Lauf, an beiden Haltepunkten und nach `COMPLETED` am ersten, 500. und 501. Objekt gleich; nach der Vernichtung an jedem Objekt. Genau ein Ereignis `MIGRATION` mit `objectCount` 501 | E2E | zweite Gruppe entfällt; Suche allein unter dem neuen Schlüssel während des Laufs; `total` schon bei der Anlage |
| L3 | Tresor fällt aus bis `QUARANTINED`; `resume` ohne und mit `pseudonymization.run.resume` | ohne Recht `ACCESS_DENIED`, der Lauf bleibt `QUARANTINED`; mit Recht `COMPLETED` | E2E | Recht nicht geprüft |
| L4 | Ausfall nach dem Commit der ersten Gruppe bis `QUARANTINED`, danach `resume` | `COMPLETED`; genau zwei Ereignisse `MIGRATION` mit 500 und 1 | E2E | Wiederaufnahme beginnt von vorn |
| L5 | Ende von `PSEUDO-E2E-020` nach der Vernichtung von V0 und V1 | `execute` liefert je Objekt den Klartext | E2E | Eintrag bleibt unter V0 gesiegelt |
| L6 | Scanner nach L2 bis L5 | Canary und Formen an keinem Ort nach `SPEC-242`, im Tresor allein versiegelt | E2E | Klartext im Laufereignis |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `PSEUDO-E2E-009`, stabil | bestehender Fall in `ProtectedValuesDurchstichTest`; er bekommt den Tag |
| `PSEUDO-E2E-009`, rückführbar; zweiter Fall; dritter Fall | L2; L3; L4 |
| `PSEUDO-E2E-009.1` bis `.11` | L1 |
| `PSEUDO-E2E-020`: Rückführung am Ende | L5; übrige Schritte slice-740, C11 |
| `SPEC-241` Nr. 3: gleiche Ergebnisse vor, während und nach dem Lauf | L2 |
| `SPEC-239` Nr. 7 b) | L2, L4 |
| `SPEC-242`: Scanner | L6 |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md): Driving-Port-Szenarien je Umsetzung | L1 |

**Dateitabelle:**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing`, `src/test`: `PseudonymizationRunKernelContractTest.kt`, `PseudonymizationRunKernelFixture.kt` | neu | L1 |
| `referenzanwendung/src/durchstich/`: `TresorumstellungDurchstichTest.kt` | neu | L2 bis L4, L6; eigener Mandant, dessen Typ genau 501 Objekte führt |
| ebenda, die Klasse aus slice-740 zu `PSEUDO-E2E-020` | update | L5 |
| ebenda, `ProtectedValuesDurchstichTest.kt`, `ProtectedValuesFixture.kt` | update | Tag; Haltepunkte über die Beobachtung von `commit` |
| `harness/README.md`, `harness/sensors/durchstich.md`, `harness/sensors/contract-test.md` | update | neue Fälle der Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix; Stempel schreibt allein der Lauf |

**Start:** slice-168, slice-739 und slice-740 liegen in `done/`. **Größe:** etwa 6 Kotlin-Dateien.

**Nachzug:** slice-739 (B15, Satztabelle) und slice-740 (§1, Satztabelle) nennen als Träger der Läufe den neuen Slice.
slice-279 bleibt bei slice-168. Welle und Roadmap führen beide.

### Frage 1 an den Architect

`execute` nennt weder Objekt noch Attribut. Empfehlung: das Orakel an den Port anpassen, statt einen Parameter
einzuführen. Vorschlag für `SEC-24` (d), sinngemäß auch für `PSEUDO-E2E-006`:

> (d) eine Freigabe für O1 und Attribut T, während A auch O2 und Attribut U lesen darf. Erwartung: `execute` liefert
> allein T von O1; für O2 und U gibt es ohne eigene Freigabe keinen Klartext.

Der Satz in SPEC-239 Nr. 4 und die Zeile zu `REIDENTIFICATION_DENIED` verlieren dann „Attribut oder Objekt außerhalb der
Freigabe“, ebenso `docs/user/pseudonymisierung.md`. S5 bekommt den Fall dazu; Mutation: `execute` liefert alle
rückführbaren Attribute des Objekts.

## Negativbefunde

| Gegenstand | Ergebnis |
|---|---|
| Abgrenzung zu slice-664 (`SEC-24` (e)) | geprüft, ohne Befund |
| slice-739, B15 gegen L1 | geprüft, ohne Befund: B15 fährt `BGW-SC`, L1 den Laufport |
| Haltepunkte von `PSEUDO-E2E-009` | geprüft, ohne Befund: `ProtectedValuesFixture` beobachtet `commit` schon; das Risiko aus §6 entfällt |
| `G-217-2`, `G-219-1`, `G-219-2` | geprüft, ohne Befund: kein anderer Slice trägt sie |

## Summary

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 2 | 4 | 1 | 0 |

**Finding-Klassen:** Plan ohne Prüfform, falsche Teststufe, Orakel ohne Eingang, doppelter Gegenstand, Schnitt, Umfang
der Läufe, Dateitabelle unvollständig.

## Verdikt

**Nicht baubar.** Mit dem Schnitt und den Tabellen oben sind beide Teile baubar, der erste nach slice-279, der zweite
nach slice-740. Frage 1 hält den Bau nicht auf; der Teilfall (d) wartet auf die Antwort, und slice-168 schließt erst
danach. Nach der Übernahme genügt eine kurze Nachschau der beiden Pläne.

**Übergabe:** an den Planner (Schnitt, Pläne) und den Architect (Frage 1).
