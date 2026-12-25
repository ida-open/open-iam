# Verifikations-Report: slice-735 — Wartende Prozessinstanzen ohne Broker nach dem Commit fortsetzen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-735`, Zweig `slice-735`. Code, Tests und Läufe am Stand `d3022a3c0`; bis `7b06cd3a4` ändern sich
allein Dateien unter `docs/` und `spec/`, in der Spezifikation keiner der hier geprüften Abschnitte.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-735` §1 bis §8, Code-Review mit Nachschau, beide Berichte des Implementers
- SPEC-005 Nr. 4 c), SPEC-041 i), SPEC-166, SPEC-301 Nr. 5 b) und Nr. 6, SPEC-386 Nr. 6, SPEC-420, SPEC-429 Nr. 5 d),
  SPEC-440 Nr. 6 h), SPEC-441 Nr. 5, SPEC-446 Nr. 3 d), SPEC-454 Nr. 7, SPEC-462 Nr. 6, SPEC-486, SPEC-492 Nr. 3 bis 6
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)
- [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Trennung und Verarbeitung: korrektheitskritisch.** Geht ein Ereignis verloren oder wirkt es doppelt, bleibt ein
  Prozess stehen oder läuft zu Unrecht weiter. Seine Befehle weisen Rollen zu und entziehen sie.
- **Ruhen im gesperrten Mandanten (I5): sicherheitskritisch.** Im gesperrten Mandanten darf kein Prozess weiterlaufen.
- **Lauf (I9, I10, I15): korrektheitskritisch.** Ohne Worker bzw. Prozessrolle setzt niemand wartende Instanzen fort.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Trennung | erfüllt | I6, I7, I8, I11 rot unter ihren Mutationen |
| Verarbeitung | Verhalten erfüllt, Beleg mit zwei Lücken | I1 bis I3, I5, I12, I13 rot; V-1 und V-2 |
| Lauf | erfüllt | I9, I10, I15 rot unter ihren Mutationen; V-3 zur neutralen Komposition |
| Jede Zelle mit Fall und roter Mutation, Satztabelle stimmt | nicht vollständig | Die Zellen ja; die Zeile zu SPEC-462 Nr. 6 d) trägt den Satz nicht ganz (V-1) |
| `@spec` und Matrix | erfüllt | In der Kopie an `7b06cd3a4` neu erzeugt: 0 Befunde, Matrix unverändert |
| Signaturstand, Prozessbeleg | erfüllt | `port-signaturen.sh check` selbst gefahren, neu allein `WaitingProcesses`; Prozessbeleg über den Gate-Nachweis |
| Anwenderdokumentation | erfüllt | Absatz „Warten auf ein Ereignis“, mit und ohne Broker richtig |
| `make e2e-embedded` vor dem Review | erfüllt | Laut Bericht des Implementers auf `c5ca9ea01`, Exit 0; Protokoll nicht gesehen |
| `make stempel-check` ohne ungültige Integrations- oder Generator-Einheit | erfüllt | Skript selbst gefahren, ohne Docker |
| E2E an der Closure | erfüllt für `7b06cd3a4` | Abschnitt „Läufe der E2E“; ein Nachtrag im Testcode verlangt sie neu |
| `make gates` | erfüllt auf `d3022a3c0` | Nachweis stimmt mit Commit und Baum überein; auf `main` nach dem Merge offen |
| Review | erfüllt | F-1 bis F-5 und N-1 behoben |
| Closure-Notiz, Register, Ausgang der Risiken | offen | §6 und §7 |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Zellen

Eigene Mutationen, umschaltbar in einer Wegwerfkopie von `d3022a3c0`. „U“ ist ein Lauf der Unit-Fälle, „E“ einer gegen
PostgreSQL.

| Zelle | Eigene Mutationen | Ergebnis |
|---|---|---|
| I1 | `handledAt` in eigener Transaktion (U, E); Schreiber setzt im Commit fort (U, E) | rot |
| I2 | (a) `handledAt` vorab festgeschrieben (E); (b) `false` von `markHandled` übergangen, allein (U, E) und mit dem vorhandenen Eintrag (E) | rot |
| I3 | Eintrag nur bei wartender Instanz (U) | rot |
| I5 | Zustand ungeprüft: ganz, allein je Zeile, allein für `SUSPENDED`, allein für `DELETION_PENDING` (U) | rot |
| I6 | Schreiber setzt im Commit fort (U, E) | rot |
| I7 | Verarbeitung legt an; auslösendes Ereignis zählt (U) | rot |
| I8 | Instanz vor den Korrelationen; eigene Korrelation nicht vorab (E) | rot, je ein `40P01` |
| I9 | Bereitschaft beim Eintritt bzw. in der Gruppe ungeprüft (U); Adapter ungeprüft (U, E); Komposition meldet den Adapter nicht (E) | rot |
| I10 | Worker nicht eingebunden (E) | rot |
| I11 | Schreiber setzt im Commit fort; Audit des Abbruchs fehlt (U) | rot |
| I12 | Vergleich der vermerkten Kennungen entfällt; keine Gruppen (U, E) | rot |
| I13 | Ausnahme beendet den Lauf; gescheiterte Zeilen verdecken spätere; Backoff ohne Wirkung; gescheiterte Zeile gilt als verarbeitet, also Verlust; Konflikt gilt dem Mandanten (U) | rot |
| I14 | kein Audit der Ladeabweisung (U) | rot |
| I15 | (a) Rolle `process` fehlt (U, E); (b) Schreiber legt mit Adapter an; Empfang setzt nicht fort (E) | rot |

Zusätzlich über die Zellen hinaus:

| Mutation | Ergebnis |
|---|---|
| Verarbeitung ohne Sperre der Korrelation (U, E) | rot |
| Vorhandener Eintrag allein nicht beachtet (U) | rot in `ProcessActivationTest` |
| **Anlage ohne Sperre der Korrelation** (U, E) | **grün — V-1** |
| **Ereignis vor dem Auslöser zählt** (U, E) | **grün — V-2** |
| Gruppe in umgekehrter Folge verarbeitet (U, E) | grün, kein Befund: SPEC-492 Nr. 3 c) sagt keine Reihenfolge zu |
| Mandant allein bei der Auswahl ungeprüft (U) | grün, kein Befund: Die Prüfung je Zeile hält |

36 Mutationen, 32 rot. Die Unit-Fälle sind ohne Mutation grün. Für E ist der Grundlauf der volle Lauf auf
`d3022a3c0`. Zu V-1 und V-2 liefen zusätzlich alle Fälle `Process*` in `blf-testing` und `Prozess*` im E2E: Kein
Bestandsfall wurde durch diese Mutationen rot. Ein Fall in `ProzessAktivierungDurchstichTest` scheiterte dort in jedem
Lauf an den Datenbanknamen der Kopie, nicht am Code.

## Verlust und Reihenfolge von Ereignissen

- **Transaktion:** `handledAt`, Eintrag, Vormerkung und Audit stehen in einer Transaktion. Jede Ausnahme nimmt alles
  zurück.
- **Rennen zwischen Anlage und Verarbeitung:** Der Speicher arbeitet mit `READ COMMITTED`; nach dem Warten auf die
  Sperre der Korrelation sieht die zweite Seite den Commit der ersten. Zwei eigene Proben gegen PostgreSQL lassen beide
  Seiten sich überschneiden, je eine Reihenfolge: Mit dem gebauten Code ist das Ereignis beide Male vorgemerkt. Ohne die
  Sperre in der Anlage geht es beide Male verloren.
- **Älteres Ereignis:** Ein noch offenes Ereignis, das vor dem Auslöser entstand, wirkt mit dem gebauten Code nicht
  (eigene Probe).

## Sätze der Festlegung

| Satz | Code | Urteil |
|---|---|---|
| SPEC-492 Nr. 3 und Nr. 3 a), Anlage im Commit, Fortsetzung danach | `ProcessEvents.start` legt allein an, `EventProcessing` setzt fort | stimmt |
| SPEC-492 Nr. 4, Urheber aus der Zeile | `EventTrigger` aus der Zeile der Outbox | stimmt, I1 |
| SPEC-492 Nr. 5, SPEC-301 Nr. 6 a), Ruhen | geprüft bei der Auswahl und unter geteilter Sperre je Zeile | stimmt, I5 |
| SPEC-492 Nr. 6, Lauf | Bereitschaft beim Eintritt und je Zeile, Adapter, Backoff | stimmt, I9, I10, I13 |
| SPEC-440 Nr. 6 h), SPEC-429 Nr. 5 d) | beide Rollen folgen aus dem Adapter | stimmt, I15 |
| SPEC-462 Nr. 6, zählendes Ereignis | `occurredAt` gegen den Auslöser in Verarbeitung und Anlage | stimmt, Beleg fehlt (V-2) |
| SPEC-462 Nr. 6 d), SPEC-386 Nr. 6 | Reihenfolge der Sperren; Sperre in Anlage und Verarbeitung | stimmt, Beleg der Anlage fehlt (V-1) |
| SPEC-486 Nr. 1, 1 a), 1 b) und 3, SPEC-420, SPEC-166 | Gruppe, `more`, übrige Mandanten, Fehlercodes | stimmt |
| SPEC-005 Nr. 4 c), SPEC-041 i) | Abbruch mit Audit in der Transaktion; Ladeaudit in eigener | stimmt, I11, I14 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Kein Fall hält die Sperre der Korrelation in der Anlage. Ohne sie geht ein Ereignis verloren, wenn Anlage und Verarbeitung sich überschneiden, und alle Fälle bleiben grün. Vor dem Slice nahm derselbe Aufruf beide Teile vor; jetzt laufen sie getrennt und regelmäßig nebeneinander. I8 belegt allein, dass sich nichts verklemmt | SPEC-462 Nr. 6 d), Festlegung 4 des Plans | `ProcessKernel.kt`, `ProcessEvents.start` | ja, Mutation und Probe | Zusage ohne rote Mutation |
| V-2 | LOW | Kein Fall hält die Zeitgrenze in der Verarbeitung. Ein offenes Ereignis von vor dem Auslöser ist seit der Trennung ein gewöhnlicher Fall, etwa Änderung und Anlage mit derselben `correlationId`. Ohne die Grenze liefe die Instanz zu früh weiter | SPEC-462 Nr. 6 | `ProcessWaitingEvents.kt`, `markOne` | ja, Mutation und Probe | Zusage ohne rote Mutation |
| V-3 | INFO | Dass `BlfModelComposition.worker()` die Arbeit einbindet, hält kein Fall; geprüft ist dort allein die Abweisung vor dem Start. Gelesen, nicht mutiert | SPEC-440 Nr. 6 h) | `BlfModelComposition.kt` | ja, lesend | Verdrahtung ohne Fall |
| V-4 | INFO | §3 „Dateien“ nennt `harness/README.md` als geändert; der Diff ändert sie nicht. Das Neue steht in den Sensor-Beschreibungen | Plan §3 | Plan, Tabelle „Dateien“ | ja, Diff | Plan weicht vom Diff ab |

Der Code ist in allen vier Punkten richtig; es fehlen Belege bzw. eine Planzeile.

**Vorschlag zu V-1:** eine Zelle I16 in E2E, in beiden Reihenfolgen: Die erste Seite hält ihre Transaktion offen, bis
PostgreSQL die zweite als wartend meldet; danach steht das Ereignis in `awaited`. Rote Mutation: „Anlage ohne Sperre der
Korrelation“. Die Satztabelle nennt bei SPEC-462 Nr. 6 d) dann I8 und I16.

**Vorschlag zu V-2:** ein Fall in `EventProcessingTest`: Ereignis `UPDATED` mit einem Zeitpunkt vor dem Auslöser, erst
nach der Anlage verarbeitet; `handledAt` ist gesetzt, `awaited` bleibt leer. Rote Mutation: „Vergleich mit
`triggerOccurredAt` entfällt“.

## Plan gegen Code

- Die geänderten Dateien entsprechen §3, mit der Ausnahme V-4. Über die Tabelle hinaus wandert allein die Berechnung des
  Backoffs in `RecalculationRunner.kt` in eine gemeinsame Funktion, ohne anderes Verhalten.
- Die Abweichungen des Implementers stehen im Plan und sind begründet: `markHandled` vor der Verarbeitung, der
  PostgreSQL-Teil von I1, I2 und I12 im E2E, die Zelle I14.
- `processEventsFromBroker` kommt im Code nicht mehr vor. `make umzugsbilanz`, als Skript selbst gefahren: 0 Befunde.

## Läufe der E2E

Der Diff ändert Dateien unter `referenzanwendung/`, also einen Auslöser nach SPEC-542 Anm. 10 Nr. 7. Geprüft sind die
Laufnachweise und JUnit-Berichte, nicht selbst gefahren:

| Target | Commit | Exit | Fälle |
|---|---|---|---|
| `make e2e-embedded` | `d3022a3c0`, Baum sauber | 0 | 285, kein Fehler, keiner übersprungen |
| `make keycloak-e2e-embedded` | `d3022a3c0`, Baum sauber | 0 | 14 und 1, kein Fehler, keiner übersprungen |

Bis `7b06cd3a4` ändern sich allein Ausnahmedateien nach SPEC-542 Anm. 10 Nr. 6; die Läufe gelten dort weiter.

## Verdikt

**Kein Fehler im Code. Vor der Closure V-1 schließen**, V-2 im selben Zug; beides sind allein Testfälle. V-3 und V-4
blockieren nicht.

## Ausstehend für die Closure

1. V-1 und V-2 mit Fall und roter Mutation. Danach `make test`, Stempel, Matrix, `make gates` und beide E2E-Targets
   erneut, denn die Fälle sind keine Ausnahmedateien.
2. V-4 als Planzeile.
3. Merge nach `main`, `make gates` dort.
4. §7 mit Exit und Commit je Target, Lerneintrag und Beobachtungs-Register.
5. Ausgang der sechs Risiken aus §6.
6. Dieser Report unter `docs/reviews/`, Häkchen der DoD.
