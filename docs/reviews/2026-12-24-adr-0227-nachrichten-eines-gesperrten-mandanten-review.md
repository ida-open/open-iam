# Review-Report: ADR-0227 und Spezifikation, Nachrichten eines gesperrten Mandanten — 2026-12-24

**Review-Art:** Plan und Design — ADR im Status `Proposed`, Entwürfe für Lastenheft und Spezifikation und die Zellen
des künftigen Slice, gemeinsam geprüft vor der Vorlage beim Nutzer.

**Gegenstand:** `broker-sperre.md`, `broker-sperre-1-lastenheft.patch`, `broker-sperre-2-spezifikation.patch`,
`adr-0227.md`, `adr-0227-index.patch`, gelesen gegen `main`, `af0bb60fd`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- SPEC-005 Nr. 6, SPEC-301 Nr. 5 bis Nr. 7, SPEC-386 Nr. 6, SPEC-402 Nr. 3, SPEC-429 Nr. 6 und Nr. 7, SPEC-430 Nr. 3,
  SPEC-446, SPEC-454 Nr. 11, SPEC-462 Nr. 6, SPEC-486, SPEC-492, `SEC-92`, `THR-069`
- [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md),
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
- Code: `BrokerMessageIntake`, `CalculationBrokerRole`, `RecalculationScheduler`, `ProcessKernel`, `ProcessAwaiting`,
  `ProcessWorker`, Basiskomposition

**Selbst gefahren:** allein `git apply` in einer Wegwerfkopie von `spec/` und `docs/plan/adr/` auf `af0bb60fd`, in der
Folge `s296-spec-r2`, `s711-spec`, beide Patches zur Sperre, Index: alle ohne Fehler. Kein Gradle, kein `make`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) lässt die Daten eines gesperrten Mandanten unverändert und nennt als einzige Ausnahme das Anwenden der Ablage. Der Entwurf legt in der Sperre Aufträge der Neuberechnung und ruhende Ereignisse an. Der Patch zum Lastenheft ergänzt allein [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse); der Satz in [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) bleibt dagegen stehen. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b); Lastenheft vor Spezifikation | SPEC-301 Nr. 6 a) und c) | ja, am Text | Widerspruch zum Lastenheft |
| F-2 | MEDIUM | Der neue Satz in [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) sagt „ohne Inhalt mit den auslösenden Personen“. `RestingEvent` trägt aus der Nachricht aber Typ, Art der Änderung, Kennung und Version des Objekts und die Korrelationskennung. Der Satz sagt außerdem „bis die Sperre aufgehoben ist“; der Eintrag bleibt aber, bis er verarbeitet ist, bei dauerhaftem Scheitern ohne Ende. Der Nutzer gäbe eine Aufbewahrung frei, die so nicht gebaut wird. | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | Patch zum Lastenheft; SPEC-462 Nr. 6 g) | ja, am Text | Zusage weicht von der Technik ab |
| F-3 | LOW | Für den Empfang steht, dass der Zustand unter geteilter Sperre des Mandantensatzes gelesen wird, für `PROCESS_RESTING_EVENT` nicht. Wird der Mandant zwischen Auswahl und Verarbeitung erneut gesperrt, ändert die Arbeit Instanzen in der Sperre. Keine Zelle deckt das. | SPEC-386 Nr. 6, SPEC-301 Nr. 6 a) | SPEC-462 Nr. 6 g); B4, B8 | ja, Unit | fehlende Randlage |
| F-4 | LOW | Ein Ereignis, das vor der Sperre schon verarbeitet war und dessen Quittung verloren ging, wird in der Sperre erneut zugestellt und als ruhendes festgehalten. Läuft sein `ExpectedEvent` in einer langen Sperre ab, verarbeitet die Arbeit es ein zweites Mal. Eine zweite Instanz oder Vormerkung verhindern `start_key` und `awaited`; der Eintrag entsteht trotzdem neu, und die Urheber bleiben eine weitere Frist. Dasselbe gilt nach B6, wenn der Mandant vor dem Entfernen des ruhenden erneut gesperrt wird. | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „genau einmal“, SPEC-462 Nr. 6 c) und e) | SPEC-462 Nr. 6 g); B3, B6 | ja, Unit | Doppelzustellung |
| F-5 | LOW | `THR-069` nennt für ruhende Ereignisse Felder und Entfernen, der Nachweis bleibt `SEC-92`. `SEC-92` prüft allein `ExpectedEvent`. | SPEC-057, `THR-069` | `SEC-92` | ja | Zusage ohne passenden Nachweis |
| F-6 | LOW | [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) nimmt `THR-069` mit der Begründung hin, dass jeder Eintrag nach der Frist abläuft. [ADR-0227](../plan/adr/0227-nachrichten-eines-gesperrten-mandanten.md) nimmt den Teil ohne Frist hin und nennt [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) nicht. Auch das dauerhafte Scheitern fehlt unter „Akzeptiert“. | [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md), Zeile (e) | `adr-0227.md`, Bezug und Konsequenzen | ja, am Text | fehlender Bezug |
| F-7 | LOW | Zellen: B3 hat keine Mutation für die doppelte Zustellung. Es fehlt die Lage, dass ein neu zugestelltes erwartetes Ereignis vor dem ruhenden auslösenden verarbeitet wird. | SPEC-462 Nr. 6 c) | B3; neue Zelle | ja, Unit | fehlende Randlage |
| F-8 | LOW | B8 verlangt eine Barriere, sagt aber nicht, wie sie bei richtiger Sperre endet: Dort wartet die zweite Seite, und eine Barriere, auf die beide treffen müssen, löst nie aus. | SPEC-386 Nr. 6 | B8 | ja, Integration | Prüfaufbau |
| F-9 | INFO | Wurde ein erwartetes Ereignis vor der Sperre verarbeitet und ruht das auslösende länger als die Frist, findet die neue Instanz das erwartete nicht mehr. [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Warten auf ein Ereignis“ sagt das ausdrücklich nicht zu. Als akzeptiert in der ADR nennen genügt. | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), SPEC-462 Nr. 6 c) | `adr-0227.md` | nein | Grenze nennen |

## Fertiger Wortlaut

**Zu F-1**, [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b), Ersatz des Teilsatzes „außer durch
… Aufträge ruhen“:

> seine Daten bleiben unverändert, außer durch das Anwenden der Ablage bei der Initialisierung
> ([LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
> [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d)) und das Festhalten
> zugestellter Ereignisse ([LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)); die
> daraus entstehenden Aufträge ruhen.

Die Zeile der Historie nennt dann auch [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b).

**Zu F-2**, Satz in [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse):

> Wird ein Ereignis innerhalb der Frist zugestellt, während sein Mandant gesperrt oder zur Löschung vorgemerkt ist
> ([LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)), hält das Framework es für die Prozesse fest:
> Typ, Art der Änderung, Kennungen, Version, Zeitpunkt des
> Entstehens und auslösende Personen, ohne weiteren Inhalt. Es verarbeitet es nach dem Aufheben der Sperre, auch nach
> Ablauf der Frist, und bewahrt es, bis es verarbeitet ist; mit dem Löschen des Mandanten entfällt es.

**Zu F-3 und F-4**, SPEC-462 Nr. 6 g), nach „Sie liest ihn unter der Sperre nach d) erneut; fehlt er, wirkt sie
nicht.“:

> Sie prüft in derselben Transaktion unter geteilter Sperre des Mandantensatzes, dass der Mandant `ACTIVE` ist; sonst
> bleibt der Eintrag. Besteht zur `eventId` schon ein `ExpectedEvent`, hält der Empfang kein ruhendes Ereignis fest.
> Verarbeitet die Rolle `process` ein Ereignis im aktiven Mandanten, entfernt sie in derselben Transaktion ein ruhendes
> mit derselben `eventId`.

B4, Ergänzung: „`SUSPEND` zwischen Auswahl und Verarbeitung: Eintrag bleibt, Instanz unverändert“; Mutation „Zustand
allein bei der Auswahl geprüft“. B6, Ergänzung: „vor der Sperre verarbeitet, in der Sperre erneut zugestellt: kein
ruhendes Ereignis; nach dem Aufheben zugestellt und verarbeitet: Das ruhende ist mit derselben Transaktion entfernt“.

**Zu F-5**, `SEC-92`, Ergänzung in der Lage und im Orakel:

> Lage: „ein ruhendes Ereignis in einem gesperrten Mandanten über die Frist hinaus, danach `RESUME`“. Orakel: „das
> ruhende trägt allein die Felder von `RestingEvent`, je `eventId` einmal, und ist nach der Verarbeitung entfernt
> (SPEC-462 Nr. 6 g))“.

**Zu F-6 und F-9**, [ADR-0227](../plan/adr/0227-nachrichten-eines-gesperrten-mandanten.md):
[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
in `Bezug` aufnehmen und unter „Akzeptiert“ ergänzen:

> [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
> nimmt `THR-069` für Einträge mit Ablauf hin; diese Entscheidung ergänzt ruhende Ereignisse ohne Ablauf.
> Scheitert eines nach dem Aufheben dauerhaft, bleibt es mit seinen Urhebern, bis die Ursache behoben ist, ohne eigenes
> Signal. Ruht ein auslösendes Ereignis länger als die Frist, zählt ein davor verarbeitetes erwartetes nicht mehr
> ([LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Warten auf ein Ereignis“).

**Zu F-7:** B3, Mutation „Eintrag ohne Prüfung auf Vorhandensein eingefügt“. Neue Zelle: „ruhendes auslösendes
Ereignis; nach `RESUME` wird das erwartete Ereignis derselben Korrelation neu zugestellt und zuerst verarbeitet; danach
das ruhende“ — Erwartung „eine Instanz, der Warteschritt ist erfüllt“, Unit, Mutation „`ExpectedEvent` bei der
Zustellung nach dem Aufheben nicht festgehalten“.

**Zu F-8**, B8: „Die erste Seite hält nach ihrer Sperre an, bis die Datenbank die zweite als wartend ausweist oder diese
ihre Sperre erhalten hat; mit Zeitgrenze“.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Kein Stau anderer Mandanten, SPEC-429 Nr. 6 c) und SPEC-430 Nr. 3 | ohne Befund; `RETRY` bei Kafka liest die Partition erneut, die Quittung löst das |
| Frist, SPEC-429 Nr. 7 und SPEC-402 Nr. 3 c), e) | ohne Befund; geprüft beim Empfang, ein zu spätes Ereignis wird weiter abgewiesen |
| Neuberechnung: Aufträge in der Sperre anlegen | ohne weiteren Befund außer F-1; `receive` bindet je Änderung einmal, eine doppelte Zustellung legt nichts an |
| Wettlauf Empfang gegen Sperren und Aufheben | ohne Befund; Rechtezähler und Mandantensatz geteilt, in der Folge nach SPEC-386 Nr. 6 |
| Wettlauf Empfang gegen Löschlauf | ohne Befund; der Lauf hält beide ausschließlich, `erasureStartedAt` ist danach sichtbar |
| Zwei Worker am selben Eintrag | ohne Befund; Sperre der Korrelation und erneutes Lesen |
| Reihenfolge ruhender gegen neue Ereignisse | ohne Befund; nicht zugesagt, und `ExpectedEvent` gleicht sie innerhalb der Frist aus, siehe F-7 und F-9 |
| Wirkbeginn, SPEC-005 Nr. 6 | ohne Befund; `occurredAt` aus der Zeile, B10 |
| Personenbezogene Daten, [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | außer F-2 ohne Befund; keine Attributwerte, die Korrelationskennung ist dort ausgenommen; der Löschlauf entfernt den Eintrag |
| Geschlossene Listen | verglichen mit jeder Stelle, die `ExpectedEvent` bzw. `PROCESS_CLEANUP` nennt: SPEC-301, SPEC-428, SPEC-446, SPEC-486, Assets und Sicht sind ergänzt; es fehlt allein `SEC-92` (F-5) |
| Restore | ohne Befund; die Tabelle liegt in der Datenhaltung und wird mit ihr wiederhergestellt |
| Alternativen der ADR | ohne Befund; fünf Wege mit Abwägung, A und C tragen die Prozesse nicht |
| Größe | nicht größer als nötig: Die Neuberechnung nutzt vorhandene Aufträge; für Prozesse fehlt nach dem Versand der Inhalt, ein eigener Datensatz ist nötig |
| Decken-Regel | ohne Befund; Lastenheft und Spezifikation nennen keine ADR und keinen Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 6 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Widerspruch zum Lastenheft · Zusage weicht von der Technik ab · fehlende Randlage ·
Doppelzustellung · Zusage ohne passenden Nachweis · fehlender Bezug · Prüfaufbau · Grenze nennen

## Verdikt

**Blockierend vor der Vorlage:** ja, allein F-1 und F-2. Beide sind mit dem angegebenen Wortlaut behoben; der Nutzer
soll genau diesen Text freigeben. Der gewählte Weg trägt. F-3 bis F-9 im selben Zug übernehmen; eine weitere Runde ist
nicht nötig, wenn der Wortlaut unverändert bleibt.

**Übergabe:** an den Architect; die Zellen danach an den Planner. Dieser Report ersetzt keine Verifikation.

## Nachtrag: Nachschau zu r3 — 2026-12-25

**Gegenstand:** `broker-sperre-2-spezifikation-r3.patch` (SHA-256 `2cf0c886…`), `broker-sperre-1-lastenheft-r3.patch`
(`a11405ec…`), `adr-0227-index-r3.patch` (`dbe39a38…`), `adr-0227-r3.md` (`1b5d8944…`), auf `3aaa523a5` nach
`s-492-verarbeitung-signal.patch`. Gelesen sind die Änderungen gegenüber r2 und die seit r2 geänderten Stellen der
Spezifikation. Nicht gefahren sind `make gates`, Tests und Mutationen.

**Befunde: keine.**

| Geprüft | Ergebnis |
|---|---|
| SPEC-462 Nr. 6 g), Signal | richtig; Zählen, Logeintrag und Ausnahmen folgen SPEC-492 Nr. 3 e), SPEC-1009 nennt beide Stellen |
| SPEC-462 Nr. 6 g), eigene Verarbeitung im Prozesskern | richtig; `ProcessStarter` und `WaitingProcesses` nehmen eine Zeile der Outbox, deren Inhalt nach dem Versand fehlt. `RestingEvent` trägt alle Felder, die SPEC-462 Nr. 2 und SPEC-465 Nr. 4 für Auslöser, Objekt und Version brauchen, auch bei deklarierten Ereignissen |
| `SEC-92` | deckt Felder, Frist, gescheiterten Versuch und Zählung |
| [ADR-0227](../plan/adr/0227-nachrichten-eines-gesperrten-mandanten.md) | Kontext stimmt mit SPEC-492 Nr. 5 überein; „Akzeptiert“ nennt dauerhaftes Scheitern mit Signal; die Zeile der Fitness Function hat einen Fall |
| SPEC-492 Nr. 5 (neu seit r2) | kein Widerspruch; ohne Broker ruht die Zeile selbst, mit Broker der eigene Eintrag |
| SPEC-440 Nr. 6 h) (neu seit r2) | kein Widerspruch; der Entwurf grenzt sich ausdrücklich ab |
| SPEC-124 | kein Widerspruch; die Anlage folgt der Verarbeitung der Rolle `process` |
| SPEC-300 Nr. 3 | kein Widerspruch; `MessageIntakePort` liest den Mandanten aus der Nachricht, das Festhalten ist keine Wirkung eines Aufrufs mit Sicherheitskontext |
| Lastenheft 0.134.0 | folgt auf 0.133.0; der Wortlaut aus F-1 und F-2 ist unverändert |
| d-check mit abgelegter ADR | 0 Befunde |

**Inhalt und Löschen** ([LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)):

- Der Eintrag trägt keine Attributwerte, Namen, Pseudonyme oder externen Kennungen. Personenbezug haben allein die
  Kennungen, die auslösenden Personen (Aussteller und Kennung des Principals) und die Korrelationskennung.
- **Länger als 30 Tage:** ja, für die Dauer der Sperre und bis zur Verarbeitung. Das Lastenheft 0.134.0 sagt genau das
  zu und nennt die auslösenden Personen; die ADR nimmt es mit einem Trigger zu Löschfristen hin.
- **Löschen einer Person in der Sperre:** Ein Command dazu ist im gesperrten Mandanten nicht möglich, nur das Anwenden
  des Löschprotokolls nach einem Restore. Der Eintrag bleibt dann mit seinen Kennungen, wie `causes` an anderen
  Datensätzen. Attributwerte sind nicht betroffen.
- **Löschen des Mandanten:** Der Löschlauf entfernt die Einträge; nach `erasureStartedAt` legt der Empfang keinen neuen
  an.
- Die rechtliche Einordnung der längeren Aufbewahrung von Aussteller und Kennung nimmt nach
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) der
  Datenschutzbeauftragte des Auftraggebers vor. Der Nutzer sollte diesen Punkt bei der Freigabe kennen.

**Verdikt zu r3: frei**, sofern der Patch zum Signal vorher auf `main` steht. Annahme der ADR und Freigabe des
Lastenhefts bleiben beim Nutzer.
