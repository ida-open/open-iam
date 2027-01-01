# Review-Report: slice-568 Teil B — 2027-01-01

**Review-Art:** Code — Diff gegen Plan, Spezifikation und Hard Rules.

**Gegenstand:** slice-568, `b928d8791..dadb23e29`

**Skill:** `.harness/skills/reviewer.md` @ Version 19 (Stand des Diffs) ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis)*. Dieser Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — die Slice-Kennung statt des
> Lifecycle-Pfads, der Name eines Targets statt eines Links auf die
> Sensor-Datei, eine Baseline-Stelle als Tag und Pfad in Inline-Code statt als
> Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht
> betroffen — es zitiert den Stand des Laufs und darf ihn festhalten.

**Eingangs-Kontext:**

- Plan slice-568, §1, §3 B und §4; Plan slice-785 (Herkunft von RE-1)
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)
- SPEC-440 Nr. 5 und Nr. 6 a), b), k), SPEC-386 Nr. 5 und Nr. 6, SPEC-388 Nr. 1 a), SPEC-366 Nr. 1 a), SPEC-356 Nr. 7
- `AGENTS.md` (Hard Rules)

**Verfahren:** Gelesen sind Diff, Aufrufer, Aufbauten der Fälle und Spezifikation. Eine eigene Mutation und ein eigener
Testlauf liefen nicht; die Gegenproben in §3 des Plans sind eine Angabe des Implementers.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | SPEC-440 Nr. 6 b) sagt, mehrere Änderungen seien keine Verletzung, und lässt `NONE` auf benannten Wegen zu. Das KDoc des Vertrags, das KDoc von `requireSingle` und zwei Fälle mit dem Tag zu dieser Stelle nennen beides eine verletzte Vorbedingung, ohne es als Grenze des Baustands mit Träger (slice-770, slice-705) auszuweisen. | SPEC-440 Nr. 6 b); Plan §1 („der KDoc am Vertrag nennt diese Grenze“) | `ObjectWriter.kt` · `Ein Aufruf trägt genau eine Änderung`; `EngineObjectWriter.kt` · `jede andere Zahl ist eine verletzte Vorbedingung`; `ObjectWriterPreconditionsTest.kt` · `Die Änderungsmenge trägt genau einen Eintrag` und `auf jedem Weg, den der Schreiber führt` | nein — Lesen | Grenze des Baustands als Zusage des Vertrags beschrieben |
| F-2 | LOW | Das KDoc spricht vom Teilnehmer, „der beim Mitschreiben sperrt“. Das Double zeichnet in `applied` nur auf und sperrt nicht. Der Abschnitt zu slice-568 in der Sensor-Beschreibung von `make test` nennt diese Grenze nicht, der Abschnitt davor nennt sie für seine Doubles. | `AGENTS.md` §3.7 | `RelationEventsBeforeParticipantTest.kt` · `Der Teilnehmer, der beim Mitschreiben sperrt` | nein — Lesen | Kommentar sagt mehr als der Code |
| F-3 | LOW | Der Fall reicht ein fertiges `CommandRejected` mit `POLICY_UNAVAILABLE` ein; ein unbekannter Code kommt nicht vor. Der Tag nennt „unbekannter Code beim Prozess“. Die Abbildung belegen die Fälle an den Prozessbefehlen in `blf-engine`. | `AGENTS.md` §3.7 | `ProcessStepDeferralTest.kt` · `unbekannter Code beim Prozess: Wiederholung ohne Versuch` | nein — Lesen | Kommentar sagt mehr als der Code |
| F-4 | LOW | An drei Stellen laufen `EventWriter.append` und darunter `OutboxStore.append` jetzt vor `MutationParticipant.applied`. §3 führt keine Zeile je Stelle und Art der Ausnahme und sagt nicht, dass sich kein Ausgang ändert. Der Abgleich unten findet keine Abweichung im Code. | `implement-slice` Schritt 18 | Plan §3 B · `die Ereignisse anhängen, bevor` | nein — Lesen | Zuordnung der Ausnahmen fehlt in §3 |
| F-5 | INFO | Der Plan nennt `833673e95`, `7b3876ff0` und `67e3691d1`. Sie liegen nur auf dem Zweig und lösen auf `main` auf, wenn er als Merge übernommen wird, nicht nach Rebase oder Squash. | `AGENTS.md` §6 | Plan §3 B · `in einem Klon von` | ja — `git merge-base --is-ancestor` nach der Übernahme | Commit löst auf `main` nicht auf |

## Produktionscode

- **Ereignisse vor dem Teilnehmer.** Die drei Wege folgen jetzt SPEC-440 Nr. 5 l). Auch die Sperrfolge nach SPEC-386
  Nr. 6 stimmt damit: Prozessinstanzen stehen vor den Zielpaaren, das Audit bleibt zuletzt. Die Zähler des
  Identitätsteilnehmers sind schon in `lock` und `lockBeforeObjects` gesperrt; `applied` erhöht sie nur. Die übrigen
  Aufrufe von `applied` (Anlegen, Ändern und Löschen eines Objekts, Objektbefehl des Prozesses, Zurückschreiben,
  Löschprotokoll) hatten die Folge schon.
- **Scheitern des Teilnehmers.** Ereignisse, Aufträge und angelegte Instanzen stehen in derselben Transaktion und
  entfallen mit ihr, im Speicher wie in PostgreSQL. Ein `CONFLICT` wiederholt wie vorher. Die Auftragsplanung liest
  keinen Datensatz, den ein Teilnehmer in `applied` schreibt.
- **Schreiber.** `prepare` und `open` prüfen die Änderungsmenge, `open` danach Validierungsart und Handelnde, alles vor
  Katalog und Speicher. `apply` prüft Herkunft, Faden und Verwendung des Handles vor dem ersten Zugriff. Allein der
  Geltungsraum steht davor. Der erste Handelnde geht an jeder Stelle des Schreibers ins Audit;
  `ObjectMutationRights.check` und `ObjectMutationHooks.rejection` erhalten die ganze Liste, und die Reihenfolge bleibt
  nach der Prüfung erhalten.

## Zellen

| Zelle | Urteil |
|---|---|
| RC-1 | Trifft die Zusage an jedem ändernden Befehl des Objektports und an fünf Prozessbefehlen, je ohne und mit Auswertungen. Abbildung und Ereignis entstehen im Produktionscode. Zum Prozessschritt F-3. |
| RC-2 | Läuft durch den echten Läufer mit gebundenem Speicher; der gespeicherte Stand wird nach jedem Durchlauf neu gelesen. |
| VU-1 | Endende, haltende und gemeinsame Prüfung sind getrennt; die Urhebermengen sind unterscheidbar. |
| BE-1 | Die Gegenprobe mit `done` zeigt, dass die Abhängigkeit abweist und nicht der Aufbau. |
| BE-2 | Ruft `ObjectWriteBack` und den Schreiber direkt. Die Wiederholung bei Ausfall trägt RC-2. |
| SV-1 | Ausnahme, Text, Zugriffe und Wirkung sind je Bedingung geprüft. Zum Wortlaut F-1. |
| SV-3 | Der Fall ruft Wächter und Rechtevergleich selbst mit dem Kontext auf, wie es SPEC-440 Nr. 6 b) dem Aufrufer überlässt. Die Reihenfolge der Urheber weicht von der der Handelnden ab, eine Verwechslung fiele auf. |
| SV-4 | Principal, Prozess, Neuberechnung und Löschprotokoll sind je am eigenen Weg geprüft. |
| MG-1 | Vergleichsinformation an Port und Prozessbefehl und Form am Prozessbefehl treffen die Zusage; die Codes trägt `MutationGuardTest`. |
| RE-1 | Der Vergleich der ganzen Outbox mit dem Stand beim Aufruf von `applied` belegt die Reihenfolge je Weg. Zum Wortlaut F-2. |

**RE-1 und echte Sperren.** Ein Fall mit echten Sperren ist nicht nötig. Zugesagt ist die Folge zweier Aufrufe in
einem Faden, unabhängig vom Speicher. Welche Zeilen danach in welcher Folge gesperrt werden, zeichnet
`SperrfolgeAmPortTest` mit dem Provisionierungsteilnehmer beim Ändern eines Objekts auf, ebenfalls an Doubles.
`AuftragssperrfolgeDurchstichTest` belegt Paar vor Auftrag in PostgreSQL. Die Folge Instanz vor Paar an einem
Relationsweg belegt kein Fall in PostgreSQL; ein Deadlock wäre nach SPEC-441 Nr. 2 `CONFLICT` mit Wiederholung.
Die E2E-Fälle fahren Anlegen und Löschen von Relationen an der Closure.

**Gleichheit bei MG-1 (`AGENTS.md` §3.9).** Ob zwei Texte gleich sind, entscheidet `PseudonymValueEquality`, nicht der
geänderte Code; die Fälle zu MG-1 geben das Ergebnis vor. Zwei zulässige Kodierungen desselben Werts belegen
`PseudonymEqualityFormsTest` am Vergleich und `ObjectPseudonymWriteTest` am Objektport (zusammengesetzt und zerlegt).
Der Diff ändert keine Gültigkeitsprüfung.

## Aufrufe von Driven Ports

| Stelle | Art | Satz | Ausgang im Code | Urteil |
|---|---|---|---|---|
| `ObjectComponent.createRelation`, `deleteRelation`: `EventWriter.append` vor `applied` | `TransactionFailed` | SPEC-441 Nr. 2 | geht unverändert an die Transaktion, `CONFLICT` wiederholt | unverändert |
| dieselben Stellen | jede andere | SPEC-440 Nr. 5, Rollback | kein Fang um den Aufruf, vorher wie nachher | unverändert |
| `ObjectProcessRelationCommands.write` | `TransactionFailed` | SPEC-441 Nr. 2 | `rejected` fängt sie nicht | unverändert |
| dieselbe Stelle | `BlfException` aus Ereignis oder Teilnehmer | SPEC-401 Nr. 3 e) | derselbe Fang umschließt beide Aufrufe, vorher wie nachher | unverändert |
| `EngineObjectWriter.prepare`, `open` | `IllegalArgumentException` | SPEC-440 Nr. 6 b) | vor jedem Aufruf eines Ports | Fall SV-1 |

Der Diff führt keine neue Aufrufstelle ein und ändert keinen Fang.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/main` | geprüft, ohne Befund am Verhalten (F-1 zum KDoc) |
| `blf/ports/blf-api/src/main` | geprüft; allein KDoc geändert (F-1) |
| `blf/core/blf-engine/src/test` | geprüft; F-1, F-2 |
| `blf/testing/blf-testing/src/test` | geprüft; F-3 |
| `iam/application/open-iam-access/src/test`, `iam/application/open-iam-identity/src/test` | geprüft, ohne Befund |
| `harness/` | geprüft; F-2 |
| Spezifikation: Suche nach `SPEC-440 Nr. 5 l)`, `Nr. 5 l)`, „vor jedem Datenzugriff“, „leeres `actors`“ | gelesen SPEC-440 Nr. 5 und 6, SPEC-386 Nr. 6, SPEC-653 Nr. 2 b); zur Reihenfolge und zu den Vorbedingungen ohne Abweichung |
| Inline-Suppression, Zeilenlänge in `src/main`, Importe der Schichten | geprüft, ohne Befund |
| `stempel/` | nicht nachgerechnet; seit dem letzten Lauf mit Stempeln ändern sich nur `docs/`, `spec/`, `stempel/` und Markdown |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Grenze des Baustands als Zusage des Vertrags beschrieben · Kommentar sagt mehr als der
Code · Zuordnung der Ausnahmen fehlt in §3 · Commit löst auf `main` nicht auf

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-4 betreffen Wortlaut in KDoc, Tag, Sensor-Beschreibung und Plan und gehören in
diesen Slice, vor der Übergabe an den Verifier. Eine Nachschau ist dafür nicht nötig.

**Übergabe:** Findings gehen an den Implementer, die Klassen in die Closure. Der Report ersetzt keine Verifikation.
