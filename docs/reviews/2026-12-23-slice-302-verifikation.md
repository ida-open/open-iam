# Review-Report: slice-302 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-302` @ `bd026dda8`, Diff gegen die Basis `c17c6e6f8`. Während der Verifikation kamen die
Commits bis `3c001b3de` dazu (Nachschau, Umbrüche, Merge von `main` mit slice-617, Plan zu slice-704). Sie sind
gelesen, soweit unten genannt. Läufe nach dem Merge gab es noch nicht.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-302, §1 bis §8; beide Code-Reviews vom selben Tag samt Nachtrag
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
- SPEC-461 Nr. 1, 3 und 6, SPEC-123 „Ausgewertete Regeln“, SPEC-341 Nr. 1 f), SPEC-340 Nr. 1 und 3 d), SPEC-440 Nr. 2,
  5 und 6 b), REG-E2E-013
- Pläne von slice-304, slice-434, slice-568, slice-569, slice-623, slice-696 und slice-704
- Lauf- und Mutationsprotokolle des Implementers, dazu eigene Läufe (unten)

---

## DoD-Punkte

Die drei Liefer-Punkte sind korrektheitskritisch: Übergeht der Schreibpfad eine Validierung, speichert er unzulässige
Daten; hält er einen Entzug auf, bleibt ein Zugriff bestehen, der enden muss. Sie brauchen deshalb rote Belege.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1. Übergabe und Abweisung des Pakets | erfüllt | P1, P2, C1 bis C3; `RejectRuleCatalogTest` mit signiertem Paket, Regel und Pfad in der Meldung |
| 2. Schreiben am neuen Stand, Befunde, Audit, Sperre am Prozessbefehl, REG-E2E-013 (Objektteil) | erfüllt auf `bd026dda8`; Endlauf nach dem Merge offen (O-2) | A1 bis H1, PB-1 bis PB-5; `ValidierungDurchstichTest` mit vier Fällen grün |
| 3. Entzug, Löschen, Rückschreiben | Satz 1 erfüllt; Satz 2 nicht belegt | Satz 1: A2, A4, eigene Mutationen V11 und V12; Satz 2: V-1 |
| 4. Tags und Matrix | Tags bis auf zwei Fälle (V-3); Matrix nach dem Merge offen (O-1) | `make spec-abdeckung` Exit 0, 0 Befunde auf `083c21cb4` |
| 5. `make gates` | erfüllt auf `bd026dda8`; nach dem Merge offen (O-1) | Protokoll bis zum letzten Schritt; der Nachweis nennt `bd026dda8` |
| 6. `make e2e-embedded` vor dem Review | erfüllt | Exit 0 vor dem Review des Schreibpfads und auf `bd026dda8` (24 min 45 s, 253 Fälle, keiner übersprungen) vor dem Nachtrag |
| 7. Review | erfüllt | F-1, F-2, F-4 behoben; F-3 und F-5 tragen slice-623 und slice-569; N-1 und N-2 mit `ace065c9d` und `56c9c4425` |
| 8. Verträge und Bedienung | erfüllt bis auf einen ungenauen Satz (V-4) | `docs/user/regelpakete.md`, Signaturstand, Sensor-Beschreibungen |
| 9. bis 12. Closure-Notiz, Register, Risiken, Paarungen | ausstehend | O-3; die Paarungen prüft die Wellen-Closure |

**DoD gegen Abgrenzung:** Eine Zeile sagt etwas zu, das §1 ausschließt: Satz 2 von Punkt 3 (V-1). „Der gemeinsame Kern
bildet Schema- und Regelbefunde für 304 ab“ ist gedeckt: `ValidationRules.evaluate` liefert die Regelbefunde ohne
Ausnahme, die Schemabefunde bildet `objectValueFindings` wie zuvor. Den öffentlichen Aufruf nimmt slice-304 ab.

## LH-FA-12

| Zusage | Stand in diesem Slice |
|---|---|
| Keine Validierung hält einen Entzug auf (Austritt, Fristende, Widerruf, Rezertifizierung) | nicht prüfbar: Diese Wege gibt es im Produkt noch nicht (V-1) |
| Von Hand ausgeführtes Entfernen bleibt geprüft | bestätigt: `deleteRelation` und `removeRelations`, auch gegen PostgreSQL |
| Zurückschreiben wird nicht aufgehalten | bestätigt: Der Wert steht am verletzten Objekt, das Ereignis nennt keine Validierung. Dass ein daran hängendes Recht entfällt, prüft kein Fall dieses Slice |
| Eine Validierung liest kein berechnetes Attribut | bestätigt: direkt, verschachtelt, am Ende eines Pfads |
| Auswertung am fixierten Stand (Boundary) | gelesen: die aktiven Stände kommen einmal aus der Transaktion der Änderung |
| Happy Path (Simulation) | nicht Gegenstand, slice-304 |

## Satztabelle

| Satz | Stand | Fall |
|---|---|---|
| SPEC-461 Nr. 1: Form, `when` fehlt | bestätigt | P1, P2, C3 |
| Nr. 3: kein verwalteter Typ | bestätigt | C1, alle vier Typen |
| Nr. 3 a): Anlegen, Ändern, Relation an der Quelle, am neuen Stand | bestätigt am Objektport | A1, A2, B1 bis B6 |
| Nr. 3 a): „gleich wer schreibt“ | Prozess gesperrt, nicht ausgewertet | PB-1 bis PB-5; Auswertung: slice-696 |
| Nr. 3 a): nicht beim Löschen; Ruhen ab der Anlage; ohne Wirkung keine Auswertung | bestätigt | A4, G2, G3, A3 |
| Nr. 3 b): wahr, fehlend oder ohne Wert; alle; Reihenfolge; nichts gespeichert; nach der Eindeutigkeit | bestätigt | K1, C1, D1, H1 |
| Nr. 3 b), mit dem Merge von `main`: eine der beiden Sichten genügt; nie `EVALUATION_BASIS_DORMANT` | Satz 1 bestätigt; Satz 2 im Kern anders, dort nicht erreichbar | G1, G5; V-2 |
| Nr. 3 c): entferntes Objekt prüft nicht erneut | bestätigt | A4 |
| Nr. 3 d): ausgenommener Entzug | nicht gebaut | V-1 |
| Nr. 3 d): jedes andere Entfernen geprüft | bestätigt, am Prozess gesperrt | A2, PB-1 |
| Nr. 3 e): Rückschreiben | bestätigt | A4 mit PostgreSQL |
| Nr. 3 f): kein berechnetes Attribut | bestätigt | C2 |
| Nr. 6: Fehler des Pfads, fehlender Pfad | bestätigt; unbekanntes Attribut trägt slice-569 | K3, L2, F1 |
| SPEC-123: ein Eintrag je Auswertung, geordnet; ohne Auswertung fehlt das Feld | bestätigt | E1, G5, `ohne Regel und Modell fehlt das Feld` |
| SPEC-123 a): Berechtigungsmodell je Änderung einmal | bestätigt | E2, E3 |
| SPEC-123 b): Treffer nennt die abweisenden Regeln, beim Modell leer | bestätigt | C2 des Anschlusses, E2 |
| SPEC-123 c): Ereignis der Abweisung; andere Abweisungen führen die Stände | bestätigt am Objektport; je Versuch eines Prozesses: slice-696 | C2 des Anschlusses, E3 |
| SPEC-341 Nr. 1 f): je Eintrag in Reihenfolge | bestätigt | S6, G2 |
| SPEC-341 Nr. 1 f): neue Beziehung ruht genau dann, wenn ihre Anlage einen Eintrag schreibt | bestätigt | G2 mit Abgleich gegen den Teilnehmer, G3 |
| SPEC-341 Nr. 1 f): Validierungen fragen auch nach angelegten Beziehungen | bestätigt | G3 |

## Rote Belege

**Protokolle des Implementers:** Jede Zeile der beiden Matrizen hat mindestens ein Protokoll mit Exit 1, ohne
Übersetzungsfehler und mit dem genannten Fall. B3 deckt die Mutation zu B2. Zwei zuerst grüne Mutationen (B6 je Art,
E2 an der verneinten Frage) sind nach neuen Fällen rot. Die Belege zu K1 bis K6 und A1 bis F3 liefen vor
`7943abf46`, das `ValidationRules.kt` umbaut; deshalb die eigenen Läufe.

**Eigene Mutationen auf `bd026dda8`** (Wegwerfkopie, `blf-engine`, unverändert grün):

| Nr. | Änderung | Ergebnis |
|---|---|---|
| V1 | Bedingung ohne Wert lehnt nicht ab | rot |
| V2 | dezimale Aufrufe nicht übergeben | rot |
| V3 | unbestimmter Wert als Ablehnung statt Fehler | rot |
| V4 | Typ der Regel nicht verglichen | rot |
| V5 | Sperre am Prozess sieht allein den ersten Stand an | **grün**; dasselbe wie N-1 der Nachschau |
| V6 | zweite Sicht nicht gewertet | rot |
| V7 | Validierung vor der Eindeutigkeit | rot |
| V8 | Sperre im Relationshandler entfernt | rot |
| V9 | Modell am Ereignis des eigenen Vorteils entfernt | rot |
| V10 | eine einzelne Ablehnung bleibt ohne Folge | rot |
| V11 | `deleteRelation` ungeprüft | rot |
| V12 | Löschen des Objekts geprüft | rot |

**Nach der Korrektur auf `ace065c9d`:** PB-1 aktiviert jetzt je einen Stand ohne Validierung davor und danach. Sieht die
Sperre allein den ersten oder allein den letzten Stand an, sind beide Fälle rot; unverändert sind sie grün. V5 ist damit
erledigt.

## Plan gegen Diff

- Jede geänderte Produktdatei steht in §3. `EngineObjectWriter.kt` ist unverändert, wie der Plan sagt.
- In §3 fehlt `RulePackageReaderTest.kt`; `Runtime.kt` steht dort, ist aber unverändert (V-5).
- Die drei als „bestehend“ genannten Durchstichfälle sind unverändert und liefen im Lauf auf `bd026dda8` mit.
- Der Merge ändert an `blf-engine` allein Dateien aus slice-617. Beide Zusätze zu SPEC-461 Nr. 3 a) und b) stehen, kein
  Konfliktzeichen ist geblieben. `PORT_NOT_CONFIGURED` löst auch mit slice-617 kein Weiterlaufen mit O aus.
- Träger: slice-696 kehrt PB-1 um, slice-704 führt den Vergleich pseudonymisierter Werte mit eigener DoD, slice-623 die
  neue ruhende Beziehung beim eigenen Vorteil, slice-569 das unbekannte Attribut am Pfadende. Alle nehmen es auf.

## Findings

§Output-Schema des Reviewer-Skills, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | DoD-Punkt 3, Satz 2 sagt zu, der gemeinsame Writer prüfe Anwendungsaufrufe und bewahre die Ausnahme für den ausgenommenen Entzug. Beides trifft nicht zu. `open` weist `validations = NONE` stets mit `IllegalArgumentException` ab, wie schon auf `main`; ein Austritt oder Fristende, das den Vertrag nach Spezifikation nutzt, bräche ab. Und die Prüfung sitzt in `ObjectComponent`: Ein direkter Aufruf von `ObjectWriter` mit `APPLY` schriebe ohne Auswertung. Heute ruft im Produkt niemand so auf, deshalb kein Fehlverhalten. §1 verweist die Entzugswege an spätere Umbauten, aber kein offener Plan nennt `NONE`: slice-568 baut die Vorbedingungen, ohne diese zu nennen, slice-623 den Austritt, slice-508 die Zugriffe. | DoD Punkt 3; SPEC-440 Nr. 6 b); SPEC-461 Nr. 3 d) | `EngineObjectWriter.kt` · `require(write.validations == WriteValidations.APPLY)` | ja — Stelle lesen; Suche nach `validations = NONE` in den offenen Plänen | DoD sagt Ausgeschlossenes zu, ohne Träger |
| V-2 | LOW | Mit dem Merge sagt SPEC-461 Nr. 3 b), eine Validierung ende nie mit `EVALUATION_BASIS_DORMANT`. `ValidationRules` wirft diesen Code bei einem unbestimmten Wert, und K6 hält das fest. Erreichbar ist die Stelle nicht, weil die Übergabe berechnete Attribute abweist. Fall und Text widersprechen sich trotzdem. | SPEC-461 Nr. 3 b) | `ValidationRules.kt` · `UndeterminedValue -> throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)` | ja — Text und Fall lesen | Text von `main` gegen Fall des Zweigs |
| V-3 | LOW | Zwei neue Fälle tragen kein `@spec`, auch ihre Klasse nicht: ohne gebundene Validierung und Vorgabe der Bindung. Der gleiche Fall am Prozess (PB-5) nennt SPEC-461 Nr. 3 a). | DoD Punkt 4 | `ObjectValidationTest.kt` · `aktive Staende ohne gebundene Validierung weisen Schreiben ab`, `die Vorgabe der Bindung liest die Staende der Neuberechnung` | ja — KDoc lesen | Fall ohne Tag |
| V-4 | LOW | Die Bedienung sagt, `evaluations` nenne je ausgewertetem Stand Paket und Version. Es steht aber je Validierung ein Eintrag; ein Paket mit zwei Validierungen erscheint zweimal mit derselben Version. Wer das Audit liest, hält das für eine doppelte Auswertung. | SPEC-123 „Ausgewertete Regeln“; DoD Punkt 8 | `docs/user/regelpakete.md` · „`evaluations` nennt je ausgewertetem Stand Paket und Version“ | ja — Vergleich mit H1 | Bedienung ungenau |
| V-5 | INFO | Dateitabelle: `RulePackageReaderTest.kt` fehlt, `Runtime.kt` ist genannt und unverändert. | Plan §3 | Plan slice-302 §3 | ja — Diffstat | Plan-Tabelle neben dem Code |
| V-6 | INFO | Der Plan von slice-304 sagt noch, slice-302 liefere den Validierungspfad auch am Prozessweg. Das trägt jetzt slice-696. | Plan slice-304 §1 | „Validierungsregelpfad am schreibenden Objekt-/Relations-/Prozessweg“ | ja — Plan lesen | Verweis auf geänderten Umfang |

**Vorschläge**

- **V-1:** Satz 2 auf das Gebaute begrenzen, etwa: „Jeder Objekt- und Relationsbefehl am Objektport ist geprüft; `NONE`
  weist der Writer ab, bis der Umbau des Entzugswegs es braucht.“ Dazu einen Träger mit DoD-Zeile benennen: `NONE`
  zulassen, wenn die Änderung allein ausgenommene Beziehungen entfernt, sonst abweisen; dazu den Fall „Entzug trotz
  Validierung“ aus
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik).
  Passend ist slice-568 für den Writer. Der Planner entscheidet.
- **V-2:** Im Plan bei K6 und am Fall sagen, dass der Kern hier strenger ist als sein erreichbarer Bereich, oder den
  Zweig auf `EVALUATION_ERROR` stellen.
- **V-3 und V-4:** je eine Zeile, vor den Endläufen.

## Offen: was der Nachtrag belegt

Kein Befund, sondern geschuldete Läufe und Einträge am Stand, der nach `main` geht.

| Nr. | Was |
|---|---|
| O-1 | `make spec-abdeckung` mit committeter Matrix und `make gates` nach dem Merge |
| O-2 | `make integration-test`: Auf `bd026dda8` nennt `make stempel-check` drei Einheiten ohne gültigen Stempel (Archiv, Persistenz, Keycloak-Connector). Danach `make e2e-embedded` und `make keycloak-e2e-embedded` je einmal; der Diff ändert `referenzanwendung/` |
| O-3 | Closure-Notiz, Register, Ausgang der Risiken aus §6; das neue Risiko zu `ne(a, a)` trägt slice-704 |

## Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make e2e-embedded` (Protokoll) | `bd026dda8` | Exit 0; vorher zweimal rot: ein Fall las die Ruhenssicht vor dem Commit, einer hing an der Folge der Prozesse. Beide Korrekturen sind richtig, keine schwächt den Fall |
| `ValidierungDurchstichTest`, sechsmal (Protokoll) | `083c21cb4` | sechsmal grün |
| `make gates` (Protokoll) | `bd026dda8` | Exit 0; 599 Vertragsfälle, `make process-proof-check` 0 Befunde |
| `make spec-abdeckung` (Protokoll) | `083c21cb4` | Exit 0, 0 Befunde |
| eigene Mutationen | `bd026dda8`, `ace065c9d` | siehe oben |
| `make docs-check-host` | Stand mit diesem Bericht | Exit 0, 0 Befunde |

Nicht gefahren: E2E-Targets, `make integration-test`, `make gates`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Stelle der Validierung in Anlegen, Ändern, `createRelation`, `deleteRelation` | gelesen, ohne Befund |
| Auswertungen bei wiederholter Transaktion | je Versuch neu gesammelt, nichts doppelt |
| Sperre am Prozess: Typ, Wirkung, Folge nach dem eigenen Vorteil | gelesen und gemutet, ohne Befund |
| `RestingRelations`: eine Bedingung für Teilnehmer und Lesesicht | gelesen, ohne Befund |
| „Kein Rest“ gegen PostgreSQL | der Fall vergleicht jede Tabelle außer dem Audit |
| Attributwerte im Audit | der Fall sucht die verwendeten Werte in jeder Auditzeile, keiner steht dort |
| Beide Kompositionen binden die Validierungen | gelesen, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 2 |

## Verdikt

**Der Objektschreibpfad ist richtig gebaut und belegt.** Abschlussreif ist der Slice noch nicht: Vor der Closure
braucht V-1 eine Änderung an DoD und Träger, keine am Code. V-2 bis V-4 gehen als kleine Korrekturen mit. Danach folgen
O-1 bis O-3 am gemergten Stand.

## Nachtrag: Delta bis `f0f8534c4` — 2026-12-23

**Gegenstand:** `2c9c24f72..f0f8534c4`, dazu `ace065c9d` und die Merges `2a9abd061` (slice-617) und `2a4a517f5`
(slice-546). Gelesen wurden Diffs, Plan und Protokolle; eigene Läufe außer `make docs-check-host` gab es nicht.

### Stand der Befunde

| Befund | Stand | Beleg |
|---|---|---|
| V-1 | behoben | `af0352467`: DoD 3 sagt, was der Code tut. Der Writer wertet selbst nicht aus und weist `NONE` ab; den ausgenommenen Entzug und die Prüfung bei Aufrufen anderer Module trägt slice-705 mit eigenen DoD-Punkten und Zellen (N1 bis N4, A1 bis A3) |
| V-2 | behoben | `cbd734343`: Ein unbestimmtes Ergebnis endet mit `EVALUATION_ERROR`, wie SPEC-461 Nr. 3 b) es verlangt. Beide roten Mutationen zu K6 belegt das Protokoll des Implementers: eigener Zweig mit `EVALUATION_BASIS_DORMANT`, Ergebnis als Zulassung |
| V-3 | behoben | `cbd734343`: beide Fälle in `ObjectValidationTest` tragen ihren Tag |
| V-4 | behoben | `0ba75a394`: Die Bedienung nennt je Validierung einen Eintrag, je Stand des Berechtigungsmodells einen |
| V-5 | behoben | `bc5a34c96`: K6 und Dateitabelle stimmen mit dem Diff überein |
| V-6 | behoben | `8f22dbe79`: slice-304 nennt den Prozessweg bei slice-696 |
| N-1, N-2 | behoben | `ace065c9d`; die eigenen Mutationen dazu stehen oben |

### Besonders geprüft

| Gegenstand | Ergebnis |
|---|---|
| Konfliktauflösung in SPEC-461 Nr. 3 | richtig: a) behält Ruhen ab Anlage und „ohne Wirkung keine Auswertung“ vom Zweig, b) die Regel zu beiden Sichten und den Ausschluss von `EVALUATION_BASIS_DORMANT` von `main`. Die Historie führt die Zeilen beider Seiten |
| Sperre am Prozessbefehl und Eintrag der Ereignisgrundlage | richtig: `ProcessCommandStep` bereitet den Befehl vor, bevor es den Eintrag vorbereitet. Weist die Sperre ab, entsteht keiner. Der Rückgriff auf O hängt allein an `OWN_ADVANTAGE_REJECTED`; `PORT_NOT_CONFIGURED` ist nach SPEC-401 Nr. 4 k) vom Weiterlaufen ausgenommen |
| Merge von slice-546 | berührt außer Doku und Stempeln allein die Upgrade-Werkzeuge der Referenzanwendung, keine Validierung |

Neue Befunde: keine.

### Läufe am Endstand

Alle Zeilen beruhen auf den Protokollen des Implementers; den Stand der ersten vier nennt er. Zwischen `4db46274b` und
`f0f8534c4` ändern sich allein die Matrix und drei Stempeldateien von `test-referenzanwendung`.

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test` | `4db46274b` | Exit 0; beide Einheiten der Referenzanwendung gelaufen, 50 von 52 übernommen |
| `make contract-test` | `4db46274b` | Exit 0; 599 Fälle, beide Testkits übernommen |
| `make integration-test` | `4db46274b` | Exit 0; 5 Einheiten `PASS`, Persistenz und Keycloak-Connector übernommen |
| `make spec-abdeckung` | `4db46274b` | Exit 0; 0 Befunde |
| `make gates` | `f0f8534c4` | Exit 0; der Gate-Nachweis nennt diesen Commit, `make stempel-check` ohne Befund |
| `make e2e-embedded` | `f0f8534c4` | Exit 0; Ergebnisdateien: 257 Fälle, keiner rot oder übersprungen |
| `make keycloak-e2e-embedded` | `f0f8534c4` | Exit 0; Ergebnisdateien: 14 Fälle und der ganze Weg, keiner rot oder übersprungen |

### Verdikt des Nachtrags

**Erfüllt.** Die Liefer-Punkte, Tags, Matrix, Gates und Endläufe sind belegt; O-1 und O-2 sind erledigt. O-3
(Closure-Notiz, Register, Ausgang der Risiken) liegt beim Planner und ist hier nicht geprüft.
