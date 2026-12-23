# Review-Report: slice-639 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Spezifikation und Entscheidung, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-639` @ `05aa61ffd`, Diff gegen die Basis `7c2a395af`. Zwischenstand: vor dem Einarbeiten
von `main`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-639, §1 bis §8, und das Code-Review vom selben Tag
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- SPEC-457 Nr. 1, 2 und 5 a), b), SPEC-402 Nr. 7 d), SPEC-542 Anm. 10 Nr. 1 bis 7
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 8 und Fitness
  Function, [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b)
- Lauf- und Mutationsprotokolle des Implementers, dazu eigene Läufe (unten)

---

## DoD-Punkte

Der Liefer-Punkt ist sicherheits- und korrektheitskritisch. Der Lesestand bestimmt Werte und Urheber, nach denen die
Standwahl zwischen O und N entscheidet. Ein Stand aus einer anderen Transaktion oder einem anderen Mandanten könnte eine
unzulässige Berechtigung oder einen falschen Entzug bewirken. Er braucht deshalb rote Belege.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Lesestand | bestätigt in `make test`; mit PostgreSQL offen | `CandidateReads.kt`, `ProcessStepEvaluation.kt`; Zellen unten; offen: O-3 |
| Jede Zelle mit Fall und roter Mutation, Satztabelle | bestätigt bis auf den Pflichtlauf von L4 | „Zellen“ und „Satztabelle“ |
| `@spec` und Matrix | Tags bestätigt, Matrix offen | jeder neue Fall trägt ein Tag, selbst oder über seine Klasse; Matrix: O-2 |
| `make stempel-check` | offen | O-1: Archiv und Keycloak-Connector ohne gültigen Stempel |
| E2E bei Auslöser | offen | O-3: der neue Fall liegt unter `referenzanwendung/`, das löst aus |
| `make gates` | offen | Exit 0 auf `cfe7defe5`; danach ändert sich `CandidateReads.kt`, wenn auch nur im KDoc: O-4 |
| Review | bestätigt | kein HIGH oder MEDIUM; F-1 und F-2 mit `05aa61ffd` behoben |
| Closure-Notiz, Register, Risiko | ausstehend | O-5 |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt etwas zu, das §1 ausschließt. Der Diff enthält keinen Eintrag in `originalState`, keine Sperre
und keinen Stand über mehrere Schritte.

## Zellen

„Impl.“ ist ein rotes Protokoll des Implementers, „eigen“ ein eigener Lauf auf `05aa61ffd`.

| Zelle | Stand | Tragender Fall | Rot |
|---|---|---|---|
| L1 | bestätigt | `CandidateReadStandTest`: Zielobjekt dazwischen geändert, gelöscht | Impl. |
| L2 | bestätigt | ebenda: Kante entfernt, angelegt; Kantenmenge über mehrere Seiten | Impl. |
| L3 | bestätigt | ebenda: Menge des Ziels, der Position `$id` und der Kanten wächst | Impl., eigen |
| L4 | offen (O-3) | `KandidatenLesestandDurchstichTest`; der Fall lief einzeln grün auf `027a80f2a` | Impl., drei Mutationen einzeln |
| L4a | bestätigt | `ObjektUndRelationsspeicherIntegrationTest`: zweite Lesung sieht die fremde Festschreibung | Impl., unter `REPEATABLE READ` |
| L5 | bestätigt | `CandidateReadsTest`: gleiche, aber andere Transaktion; zwei Mandanten; Freigabe. `CandidateReadStandTest`: nächster Schritt, Rollback, zwei offene Transaktionen | Impl. (7), eigen (2) |
| L6 | bestätigt | `CandidateReadStandTest`: verschiedene Pfade | Impl. (2) |
| L7 | bestätigt | ebenda: gescheiterte Lesung von Ziel, Kanten, Urhebern | Impl. (3), eigen (1) |
| L8 | bestätigt | ebenda: Berechnung nach der eigenen Schreibung | Impl. (2) |
| L9 | bestätigt | ebenda: Aufwand genau an der Grenze und ein Byte darüber | Impl. |
| L10 | bestätigt | ebenda: Pfad und Urheber neu; das Objekt selbst siehe V-1 | Impl. (2), eigen (2) |
| L11 | bestätigt | `ProcessStandwahlTest`, `ProcessOwnWritesTest`: dasselbe Transaktionsobjekt | Impl. (2) |

## Kritische Zusagen am Code

| Zusage | Beleg |
|---|---|
| Kein Stand in eine andere Transaktion | Der Schlüssel vergleicht die Identität von `tx`. `PostgresUnitOfWork` weist verschachtelte Transaktionen ab und gibt jeder ein eigenes Objekt |
| Kein Stand in einen anderen Mandanten | Alle drei Schlüssel führen `tenantId`; der Mandant des Kandidaten wird vor dem ersten Zugriff geprüft (bestehender Fall in `ProcessStepEvaluationTest`) |
| Kein Stand hinter eine eigene Schreibung | `ProcessCommandStep.candidate` wählt, bereitet vor und schreibt zuletzt; danach wertet dieselbe Transaktion keinen Kandidaten mehr aus. Die Berechnung liest über ihren eigenen Leser (L8) |
| Lesung mit Sperre geht vorbei | `find` mit `forUpdate` geht an den Speicher und legt nichts ab; beide Hälften rot |
| Fehler werden nicht gemerkt | `Remembered.of` trägt erst nach der Rückkehr der Lesung ein |
| Gespeichertes Objekt immer neu | `subject` liest über `objects`, Pfade und Urheber der gespeicherten Auswertung über `sources` |

## Rote Belege

Die Protokolle des Implementers führen je Mutation Exit 1 ohne Übersetzungsfehler, mit einer Ausnahme: `L7-urheber` war
zuerst grün. Nach der Schärfung des Falls (`67682be11`) ist sie rot. Alle liefen auf `027a80f2a` oder diesem Stand samt
Schärfung. Bis `05aa61ffd` ändern sich an Kotlin-Dateien allein dieser Fall und das KDoc von `CandidateReads.kt`; die
Belege gelten also für den geprüften Stand.

Eigene Läufe in einer Wegwerfkopie von `05aa61ffd`, je `CandidateReadsTest` und `CandidateReadStandTest`:

| Mutation | Exit | Roter Fall |
|---|---|---|
| keine | 0 | — |
| Lesestand an gleicher statt derselben Transaktion | 1 | eine gleiche, aber andere Transaktion hat ihren eigenen Lesestand |
| Urhebermenge ohne Mandant im Schlüssel | 1 | gleiche Kennungen in zwei Mandanten sind verschiedene Lesungen |
| Lesung mit Sperre aus dem Lesestand | 1 | eine Lesung mit Sperre geht an den Speicher … |
| Lesung mit Sperre legt ihr Ergebnis im Lesestand ab (neu) | 1 | derselbe |
| gescheiterte Kantenlesung als leer gemerkt | 1 | eine gescheiterte Lesung bleibt ein Fehler … |
| Urhebermenge wird neu gelesen | 1 | eine dazwischen gewachsene Urhebermenge … |
| Pfade der gespeicherten Auswertung aus dem Lesestand | 1 | die Auswertung am gespeicherten Objekt … |
| gespeichertes Objekt selbst aus dem Lesestand (neu) | 0 | keiner in diesen zwei Klassen; siehe V-1 |
| dieselbe, mit `blf-engine`, `blf-process` und den Prozessklassen aus `blf-testing` | 1 | `ProcessStepEvaluationTest`: Regel verwendet den gebundenen Stand … |

Ein erster Durchgang ab der gescheiterten Kantenlesung ist verworfen: Zwei eigene Skripte liefen zugleich in derselben
Kopie. Die Tabelle nennt die Wiederholung.

## Satztabelle

Jede Zeile hat einen Fall oder eine Ausnahme mit Träger, und sie stimmt mit dem gebauten Stand überein. „Mandant vor
jedem Zugriff“ und die direkten Lesungen halten unveränderte Fälle. Die Zuordnung der Zeile aus der Fitness Function
trägt: Eine Integrationseinheit darf den Core nicht im Klassenpfad haben, also belegt sie allein den Speicher.

## Plan gegen Diff

Jede geänderte Datei steht in §3, neun Kotlin-Dateien wie angekündigt. `RelationExpressionReads.kt`,
`RecalculationPreparation.kt`, `RuleGraphCalculationPreview.kt` und `blf-api` sind unverändert. Die Sollstände unter
`tools/repo/process-proof/` ändern sich nicht; der Plan bindet sie an ein Delta, und `make gates` auf `cfe7defe5` nennt
3562 geprüfte Formen mit 0 Befunden.

## Findings

Schema: §Output-Schema des Reviewer-Skills, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
Reviewer-Skill. Keines betrifft den Code, keines blockiert.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Der neue Fall zu L10 ändert Ziel, Kante und Urheber, nicht das auslösende Objekt. Dass dieses neu gelesen wird, hält allein der bestehende Fall in `ProcessStepEvaluationTest` über die Liste der Zugriffe. Die Zusage ist belegt; Vorschlag: ihn in §7 bei L10 nennen | Plan §3, L10 | `CandidateReadStandTest.kt` · `liest in einer Transaktion jedes Mal neu` | ja — Mutation oben | Träger einer Zelle nicht genannt |
| V-2 | INFO | L4 nennt „L1 bis L3“; der E2E-Fall entfernt eine Kante, legt aber keine an. Das Anlegen halten L2 an der Engine und L4a am Speicher. Vorschlag: ein Halbsatz in §7, kein weiterer Fall | Plan §3, L4 | `KandidatenLesestandDurchstichTest.kt` · `case("Kante"` | ja — Lesen des Falls | Zelle nennt mehr als der Fall |

F-3 des Reviews bleibt für die Closure-Notiz: Die Fitness Function nennt `make integration-test`, die Bedingung mit
PostgreSQL trägt `make e2e-embedded`.

## Offen: was der Nachtrag belegt

Alles läuft auf dem Stand nach dem Einarbeiten von `main`, slice-640 zuerst.

| ID | Zu belegen |
|---|---|
| O-0 | Merge: `CandidateReads.kt`, `ProcessStepEvaluation.kt`, `CandidateReadsTest.kt`, `CandidateReadStandTest.kt` und `KandidatenLesestandDurchstichTest.kt` sind gleich mit `05aa61ffd`. Dann braucht es keine neue Mutation. `StandwahlFixture.kt` führt weiter `evaluatedIn`. Ein Probe-Merge mit slice-640 @ `1fdd11049` hat allein in der Matrix einen Konflikt |
| O-1 | `make test`, `make contract-test`, dann `make integration-test` je Exit 0, Stempel committet; `make stempel-check` nennt keine Integrations- oder Generator-Einheit mehr. Auf `cfe7defe5` nennt es `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` |
| O-2 | `make spec-abdeckung` Exit 0 mit 0 Befunden nach O-1; die committete Matrix nennt alle drei Integrationseinheiten mit „Einheit PASS“ |
| O-3 | `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander, je Exit 0 mit Commit in §7; im ersten ist `KandidatenLesestandDurchstichTest` gelaufen und nicht übersprungen. Das schließt L4 und den Liefer-Punkt |
| O-4 | `make gates` Exit 0 auf dem Endstand bei sauberem Arbeitsbaum, `make process-proof-check` darin mit 0 Befunden; nach dem Merge ebenso auf `main` (§5) |
| O-5 | §7 mit Lerneintrag, F-3, V-1 und V-2; Ausgang des Risikos aus §6 („entfallen“, belegt mit L8 und der Reihenfolge in `ProcessCommandStep`); Register fortgeschrieben |

## Läufe

| Target | Stand | Exit | Herkunft |
|---|---|---|---|
| `make gates` | `cfe7defe5` | 0 | Protokoll des Implementers |
| `make test`, `make contract-test`, `make integration-test-blf-persistence-postgresql`, `make spec-abdeckung` | vor `cfe7defe5`, das ihre Stempel und die Matrix committet | 0 | Protokolle des Implementers |
| `:blf-engine:test` | `05aa61ffd`, vor dem Commit | erfolgreich | Protokoll des Implementers |
| Mutationen oben | `05aa61ffd` | je Zeile | eigen |

**Abgebrochener Lauf im Arbeitsbaum des Slice:** Ein eigener Aufruf von `make stempel-check` zog `make test` nach sich
und endete am Zeitlimit. Versionierte Dateien blieben unverändert. Unter `build/reports/contract-test/` fehlt seither
`contract-test.json`; `make integration-test` braucht deshalb vorher `make contract-test`, wie in O-1.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/main` gegen SPEC-457 Nr. 5 a), b) und SPEC-402 Nr. 7 d) | geprüft, ohne Befund |
| Neue und geänderte Fälle, Name und KDoc gegen Inhalt | geprüft, V-1 und V-2 |
| `harness/README.md`, `harness/sensors/` | geprüft, ohne Befund |
| `main` seit der Basis | keine Kotlin-Datei geändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Träger einer Zelle nicht genannt · Zelle nennt mehr als der Fall

## Verdikt

**Abschlussreif:** noch nicht, allein wegen O-0 bis O-5. Der Code erfüllt den Liefer-Punkt, soweit `make test` ihn
belegt; an Code und Fällen ist nichts zu ändern. Sind O-0 bis O-4 belegt, genügt ein kurzer Nachtrag zu diesem Bericht.

## Nachtrag: O-0 bis O-4 am Endstand

**Stand:** `81ac1ffbf`, `main` @ `b5a89d298` eingearbeitet (`434378897`). Bestätigt an den Protokollen des Implementers,
kein eigener Lauf außer `make docs-check-host`.

| ID | Stand | Beleg |
|---|---|---|
| O-0 | bestätigt | Seit `05aa61ffd` ändern sich nur Dateien unter `docs/`, `spec/` und `stempel/`. Die Belege samt Mutationen gelten fort. slice-640 ist nicht enthalten und liegt nicht auf `main`; slice-639 geht damit zuerst |
| O-1 | bestätigt | `make test`, `make contract-test` (599 Fälle `PASS`), `make integration-test` (5 Einheiten `PASS`) je Exit 0 auf `434378897`; Stempel mit `ae93afd1f` committet; `make stempel-check` darauf Exit 0 und ohne ungültige Einheit |
| O-2 | bestätigt | `make spec-abdeckung` Exit 0 mit 0 Befunden; die Matrix in `81ac1ffbf` nennt alle drei Integrationseinheiten mit „Einheit PASS“ |
| O-3 | bestätigt | auf `81ac1ffbf` nacheinander `make e2e-embedded` Exit 0 (238 Fälle) und `make keycloak-e2e-embedded` Exit 0 (14 und 1 Fälle), keiner übersprungen; `KandidatenLesestandDurchstichTest` lief mit 1 Fall, 0 Fehlern |
| O-4 | bestätigt für den Zweig | `make gates` Exit 0 auf `81ac1ffbf` bei sauberem Arbeitsbaum, `make process-proof-check` darin mit 0 Befunden. `make gates` auf `main` folgt nach dem Merge |

Damit sind L4, der Liefer-Punkt Lesestand und die DoD-Punkte zu Zellen, Matrix, Stempeln und E2E bestätigt.

**Übernommener Stempel der Persistenz.** Er reicht. SPEC-542 Anm. 10 Nr. 6 a) verlangt an der Slice-Closure einen
gültigen Stempel je Einheit, keinen neuen Lauf. Nach Nr. 4 übernimmt `make integration-test` eine Einheit, deren
Stempel nach SPEC-513 Anm. 6 Satz 2 passt, als `PASS`. Der Lauf auf `67682be11` meldet „gelaufen PASS“ mit demselben
Eingangs-Hash (`edda98fd…`), den der Lauf auf `434378897` neu berechnet. Seither ändern sich außerhalb von `docs/`,
`spec/` und `stempel/` nur `CandidateReads.kt` im KDoc und `harness/README.md`; beide sind kein Eingang der Einheit, der
Core gehört nach Nr. 2 nicht in ihren Klassenpfad. Die verlangte Stichprobe fuhr der Lauf an
`ddl-blf-archive-postgresql`. L4a liegt in dieser Einheit und ist damit am Endstand belegt.

**Vor dem Merge nach `main`:** Kommt vorher noch etwas außerhalb der Ausnahme nach SPEC-054 auf den Zweig, etwa
slice-640 über `main`, laufen beide E2E-Targets erneut (SPEC-542 Anm. 10 Nr. 6 b)), ebenso `make gates` und die Matrix.
Die Closure-Notiz und dieser Nachtrag liegen unter `docs/` und lösen keinen E2E-Lauf aus.

**Endverdikt — abschlussreif:** ja. Es fehlen allein die Closure-Pflichten aus O-5, die der Planner führt, und
`make gates` auf `main` nach dem Merge. Eine weitere Verifikation braucht es nicht.
