# Verifikations-Report: slice-434 — Speicherantworten und Sperren der Objektpfade der Engine — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-434` am Stand `54c6de901`. Der Diff ist gegen den eingemischten Stand von `slice-296`
(`625794d91`) gelesen. `slice-296` liegt inzwischen auf `main`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-434` §1 bis §8, Code-Review mit Nachschau zu F-1, Bericht des Implementers
- SPEC-172, SPEC-240, SPEC-300 Nr. 5 und Nr. 6, SPEC-386, SPEC-387 Nr. 7, SPEC-388 Nr. 1, SPEC-401 Nr. 3 e), SPEC-440
  Nr. 5 d), SPEC-441 Nr. 1, 2, 4 und 6 d), SPEC-461 Nr. 6, SPEC-542 Anm. 10
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Nr. 17, fremde Zeilen: sicherheitskritisch.** Wird eine fremde Zeile verwendet, entsteht ein Wert, eine Beziehung
  oder eine Berechtigung aus den Daten eines anderen Mandanten.
- **Nr. 3 an der Prüfung auf Vorteile: sicherheitskritisch.** Eine übergangene Störung ließe einen eigenen Vorteil zu.
- **Nr. 3 im Übrigen, Nr. 4, 5 und 7: korrektheitskritisch.** Folgen wären ein falsches Ergebnis, verlorene Urheber
  eines Vermerks, ein falscher Fehlercode oder ein Wettlauf zweier Änderungen.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| 1. Je Stelle folgt der Code der Festlegung | erfüllt | Gelesen; keine Abweichung. Vier eigene Proben zu den Lücken V-1 und V-2 sind am gebauten Code grün |
| 2. Je Stelle Fall und rote Mutation, jede Zelle mit Fall | nicht vollständig | Jede der fünf Stellen hat rote Mutationen. V1 deckt das Ersetzen eines Vermerks nicht ab (V-1), Nr. 17 nicht den Prozessschritt und die Relationen der Neuberechnung (V-2) |
| 2. Einzelzusagen (`RelationRowsOfForeignTenantTest`, `ObjectMutationRightsTest`, `ObjectDeletionCleanupTest`, `PERS-CT-25`, `ContractViolationTest`) | erfüllt | Alle gelesen; Verweise auf den Slice entfernt; V-4 als Hinweis |
| 3. Tags, `make spec-abdeckung` | erfüllt | Skript in der Kopie mit den Testberichten des Laufs gefahren: 0 Befunde, Matrix unverändert |
| 4. `make gates`, Stempel | erfüllt auf `54c6de901` | Gate-Nachweis stimmt mit Commit und sauberem Baum überein. `stempel.sh check` ohne Docker: gültig, keine Einheit genannt; die drei Hashes der Integration nachgerechnet, gleich. Auf dem Stand für `main` offen |
| 5. Review | erfüllt | F-1 behoben, Nachschau frei. F-2 in `slice-791` und `slice-794`, F-3 in `slice-791` §6. Der Report liegt im Zweig, die Nachschau ist dort noch abzulegen |
| 6. Closure-Notiz | offen | §7 |
| 7. Beobachtungs-Register | offen | §7 |
| 8. Ausgang der Risiken | offen | zwei Risiken in §6 |

Keine Zeile der DoD sagt zu, was §1 ausschließt. A4 prüft den Zeitpunkt eines Pfadfehlers mit; die Stelle Nr. 10 bleibt
bei `slice-569`.

## Zellen

Eigene Mutationen, umschaltbar in einer Wegwerfkopie von `54c6de901`. Je Mutation liefen alle Fälle von `blf-engine` und
`blf-testing`. Ohne Mutation sind sie grün, auch mit den eigenen Proben.

| Zelle | Eigene Mutation | Ergebnis |
|---|---|---|
| A1, A2 | Prüfung des Vertrags entfällt | rot |
| A3 | Prüfung der Lesesicht entfällt | rot, auch am ausgelieferten Guard |
| A4 | gescheiterter Pfad stellt die Vorablesung nicht zurück | rot |
| A5 | Pfadfehler übergangen; jeder Pfadfehler beendet die Vorschau | beide rot |
| V1 | `false` übergangen beim Anlegen, beim Entfernen, beim Löschen des Objekts | je rot |
| **V1** | **`false` übergangen beim Ersetzen eines Vermerks** | **grün — V-1** |
| V2 | `false` übergangen beim Löschen des Objekts | rot |
| S1, S2 | jeder Code gilt; jeder Code gilt allein bei `delete` | beide rot |
| L1 | ohne `forUpdate`; ohne Ordnung | beide rot |
| R1 | Objekt nach Kennung nicht verworfen | rot |
| R2 | Relation nach Kennung nicht verworfen; Ziel allein nach Typ geprüft; Ende im Prozessbefehl ungeprüft | je rot |
| R3, R4, R5 | Seite nicht verworfen; Ende nach der Zahl der eigenen Zeilen; dasselbe an der Lesesicht | je rot |
| R6, R9 | Relation ausgelassen; `EVALUATION_ERROR` statt Wiederholung | beide rot |
| R7 | fremde Version nicht verworfen | rot |
| R8 | kein Logeintrag; Zeile im Text | beide rot |
| R10 | `find` der Lesesicht liefert die fremde Zeile | rot |

Prüfung je Klasse abgeschaltet, die einen Speicher annimmt. Die Prüfung in den übrigen Klassen blieb an:

| Klasse | Ergebnis |
|---|---|
| `ObjectComponent`, Objekte und Relationen | je rot |
| `RecalculationRunner`, Objekte | rot |
| **`RecalculationRunner`, Relationen** | **grün — V-2** |
| **`ProcessStepEvaluation`, Objekte und Relationen** | **je grün — V-2** |
| `EngineObjectWriter`, `RecalculationScheduler`, `RecalculationCatchup`, `RuleActivationWork`, `CalculationBrokerRole`, zugleich abgeschaltet | grün — V-3 |
| `ArchivedObjectDeletion`, fehlendes Objekt wieder als Programmfehler | grün — V-3 |

**Eigene Proben**, am gebauten Code grün:

- Eine fremde Kante im Prozessschritt wirkt wie keine Kante, am Kandidaten und am gespeicherten Objekt.
- Ein fremdes und ein fehlendes Ende im Prozessschritt ergeben beide `CONFLICT`.
- Eine doppelte Kante und ein Objekt anderer Kennung im Prozessschritt ergeben `PERSISTENCE_UNAVAILABLE`.
- Geht das Ersetzen eines Vermerks einmal verloren, gelingt der zweite Versuch, und der Vermerk führt beide Urheber.

Unter `ProcessStepEvaluation` ohne Prüfung bzw. unter der Mutation zu V-1 werden die Proben rot.

## Sätze der Festlegung

| Satz | Code | Urteil |
|---|---|---|
| SPEC-300 Nr. 5 und 6, fremde Zeile | `StoreAnswers.own`, `MutationReadView` | stimmt; Beleg mit Lücken (V-2, V-3) |
| SPEC-441 Nr. 1 a), vertragswidrige Antwort | `StoreAnswers.require`, an der Lesesicht `POLICY_UNAVAILABLE` | stimmt, A1 bis A5 |
| SPEC-441 Nr. 1 b), Relation ohne Ende | `CONFLICT` in `RelationExpressionReads`, danach Wiederholung | stimmt, R6, R9, R10 |
| SPEC-441 Nr. 4 a) (2), Seite | liest hinter fremden Zeilen weiter bis `limit` | stimmt, R3, R4 |
| SPEC-441 Nr. 4 c), SPEC-401 Nr. 3 e) | `StoreAnswers.reporting` je Operation | stimmt, S1, S2 |
| SPEC-441 Nr. 6 d), Vermerke | `RecalculationBlockNotes`, `RecalculationScheduler` | stimmt; Beleg fehlt beim Ersetzen (V-1) |
| SPEC-440 Nr. 5 d), Sperre des Objekts | `ObjectRelationWriter`, nach `typeId` und Kennung | stimmt, L1 |
| SPEC-461 Nr. 6, Fehler beim Lesen des Pfads | Fehler bleibt am Pfad, `Evaluator` wirft ihn | stimmt, A4 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Kein Fall hält die Wiederholung, wenn das Ersetzen eines bestehenden Vermerks verloren geht. Der Fall zu V1 deckt Anlegen, Entfernen und Löschen. Würde `false` hier übergangen, gälte der Auftrag als erledigt und seine Urheber fehlten im Vermerk; die spätere Prüfung auf Vorteile sähe sie dort nicht | SPEC-441 Nr. 6 d), Zelle V1 | `RecalculationBlockNotes.kt`, `extend` | ja, Mutation und Probe | Zusage ohne rote Mutation |
| V-2 | MEDIUM | Kein Fall hält die Prüfung im Prozessschritt (Objekte und Relationen) und für die Relationen der Neuberechnung. Fällt sie dort weg, folgt ein Prozessschritt einer fremden Beziehung, und seine Befehle wirken danach; alle Fälle bleiben grün. Die Zellen nennen den Prozessschritt nicht, und die Neuberechnung allein mit einem fehlenden oder fremden Ende | SPEC-300 Nr. 5 und 6, SPEC-441 Nr. 1 a) und b) | `ProcessStepEvaluation.kt`, `RecalculationRunner.kt` | ja, Mutation; Proben zum Prozessschritt | Zusage ohne rote Mutation |
| V-3 | LOW | Auch fünf weitere Klassen mit eigener Prüfung und die Wiederholung beim Nachholen archivierter Löschungen haben keinen Fall. Überwiegend dient die Zeile dort zum Sperren, zur Typauflösung oder zum Anlegen von Aufträgen, ihr Inhalt wirkt nicht unmittelbar | SPEC-300 Nr. 5, SPEC-441 Nr. 1 b) | `EngineObjectWriter.kt`, `RecalculationScheduler.kt`, `RecalculationCatchup.kt`, `RuleActivationWork.kt`, `CalculationBrokerRole.kt`, `ArchivedObjectDeletion.kt` | ja, Mutation | Zusage ohne rote Mutation |
| V-4 | INFO | Der neue Fall zu `PERS-CT-25` entfernt den einzigen Vermerk. Die Vertragszeile verlangt das Entfernen „neben einem zweiten Vermerk desselben Objekts“. Genau das prüft der Bestandsfall, aber unter `PERS-CT-12`; kein Adapterfehler bleibt dadurch unentdeckt | SPEC-441, Zeile `PERS-CT-25` | `RecalculationStoreBlockCases.kt`, `removalComparesVersion` | ja, lesend | Fall deckt den Vertragssatz teilweise |

**Der Code ist in allen vier Punkten richtig;** es fehlen allein Fälle.

**Vorschlag zu V-1:** ein vierter Teil im Fall zu V1: Vermerk mit einem ersten Auftrag, ein zweiter Auftrag trägt bei,
das Ersetzen geht einmal verloren. Danach führt der Vermerk beide Urheber und die nächste Version. Rote Mutation:
„`false` beim Ersetzen übergangen“.

**Vorschlag zu V-2:** eine Zelle R11 in `CandidateReadStandTest` oder einer eigenen Klasse: Prozessschritt mit a)
fremder Kante, b) fremdem und fehlendem Ende, c) doppelter Kante und Objekt anderer Kennung, am Kandidaten und am
gespeicherten Objekt. Dazu in `RecalculationMissingEndTest` eine fremde Kante auf ein eigenes Ziel: Der Wert entsteht
wie ohne sie. Rote Mutationen: Die Prüfung im Konstruktor entfällt, je Speicher.

**Vorschlag zu V-3 und V-4:** V-3 im selben Zug mitnehmen, wo ein Bestandsfall nur ein anderes Double braucht. Der Rest
passt zu `slice-791`, der `CheckedStores.kt` umzieht und dieselben Klassen anfasst. Zu V-4 genügt ein zweiter Vermerk
desselben Objekts im neuen Fall.

## Plan gegen Code

- Die geänderten Dateien entsprechen §3. `harness/README.md` bleibt unverändert; der Plan nennt es nur, wo sich ändert,
  was ein Target fährt, und die Sensor-Beschreibungen sind nachgezogen.
- Die Abweichungen stehen im Plan unter „Abgleich mit dem Bau“, darunter `OBJECT_NOT_FOUND` statt eines Programmfehlers
  bei `deleteRelation`.
- Signaturstand der Ports unverändert (`port-signaturen.sh check`). Umzugsbilanz: 0 Befunde. Beide selbst gefahren.

## Spezifikation auf `main`

- Von `54c6de901` bis `800219d94` ändert sich an den gebauten Stellen nichts. SPEC-300, 172, 235, 236, 240, 366, 383,
  387, 440 und 461 sind gleich. SPEC-386, 388, 401, 402 und 441 bekommen neue Zusagen, die andere Slices bauen.
- Nach `800219d94` kommt in diesen Abschnitten allein ein Satz in SPEC-441 Nr. 1 b) hinzu: das Abschalten eines Kontos
  ohne das fehlende Ende. Er gilt der Provisionierung und liegt bei `slice-794`.
- Der Code des Zweigs passt also zum heutigen `main`. Eine Probe des Merges mit `f91eb3fed` ergibt einen Konflikt allein
  in `docs/developer/spec-abdeckung.md`; außerhalb von `docs/` und `spec/` gleicht das Ergebnis dem Zweig.

## Läufe an der Closure

Reihenfolge nach V-1 und V-2 und nach dem Einmischen von `main`:

1. `make test`: Die neuen Fälle machen Stempel ungültig.
2. `make integration-test`: **fällig**, sobald sich unter `blf/testing/blf-testing` oder `blf/core` etwas ändert und
   `make stempel-check` eine Einheit nennt. Ohne Codeänderung bleiben die drei Stempel gültig.
3. `make spec-abdeckung`: **fällig in jedem Fall**, es löst auch den Konflikt der Matrix.
4. `make gates` auf dem Stand für `main`: **fällig in jedem Fall**.
5. `make e2e-embedded` und `make keycloak-e2e-embedded`: **nach der Regel nicht mehr fällig.** `slice-296` liegt auf
   `main`, mit eigenen Läufen auf `2ea2ea2e3`. Der übrige Diff von `slice-434` ändert keinen Auslöser nach SPEC-542
   Anm. 10 Nr. 7: nichts unter `referenzanwendung/` oder `referenzanwendung-typen/`, keinen Rahmen, kein Laufskript.
   Vorgesehen waren beide für den gemeinsamen Durchgang. Freiwillig bleiben sie sinnvoll, weil die Prüfung in jedem
   Objektpfad sitzt und kein E2E-Lauf sie bisher gesehen hat. Kommt mit einem weiteren Merge eine Datei der
   Auslöser in den eigenen Diff, sind beide Pflicht.

## Verdikt

**Kein Fehler im Code. Vor der Closure V-1 und V-2 schließen**; beides sind allein Testfälle. V-3 und V-4 blockieren
nicht.

## Ausstehend für die Closure

1. V-1 und V-2 mit Fall und roter Mutation, Zelle R11 und Satztabelle im Plan.
2. Entscheidung, wer V-3 trägt; V-4 im selben Zug oder hingenommen.
3. Die Läufe oben, danach der Merge nach `main`.
4. §7 mit Lerneintrag, Register und den Trägern von F-2 und F-3; Ausgang der zwei Risiken aus §6.
5. Nachschau zum Review und dieser Report unter `docs/reviews/`, Häkchen der DoD.
