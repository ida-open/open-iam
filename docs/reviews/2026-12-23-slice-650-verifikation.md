# Verifikation: slice-650, pseudonymisierte Werte im Prozessbefehl — 2026-12-23

**Review-Art:** Verifikation — geprüft gegen Plan, DoD, Spezifikation und Entscheidungen (Modul 11).

**Gegenstand:** slice-650, Zweig `slice-650` am Stand `7b3d5c246`, Diff ab `7796a8bc9`.

**Rolle:** Verifier · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei.

**Eingangs-Kontext:**

- Plan von slice-650; dazu die Pläne von slice-302, slice-633, slice-636, slice-641 und slice-696
- [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- SPEC-236 Nr. 1, 7 und 8, SPEC-237 Nr. 4, SPEC-242 (`PSEUDO-E2E-024`), SPEC-356 Nr. 7, SPEC-366 Nr. 1 a),
  SPEC-401 Nr. 1 e), 3 und 4 d), SPEC-440 Nr. 5, SPEC-441 Nr. 2 e)
- Teil-Review zu den Abschnitten 1 und 2; Protokolle und Mutationslisten des Implementers

## Ergebnis

Die drei Liefer-Punkte sind erfüllt. Jede Zelle P1 bis P20 b und PB-1 bis PB-5 hat ihren Fall in der genannten Stufe.
Die Befunde V-1 bis V-3 betreffen Plan und Nutzertext, nicht den Code.

## DoD

| Punkt | Ergebnis | Beleg |
|---|---|---|
| Prüfen und Schreiben getrennt | erfüllt | P2, P4, P10; `propose` ruft keine schreibende Operation, `record` prüft Besitzer und Transaktion und gilt einmal |
| Prozessbefehl | erfüllt | P1, P3, P5, P11 bis P13, P18, P20 bis P20 b; der alte Satz in `docs/user/regelpakete.md` ist weg, im Commit `54201c138` mit dem Code |
| Konflikt und Ausfall | erfüllt | P6 bis P9, P14 bis P17, P19 |
| Zellen, rote Mutationen, Satztabelle | erfüllt | Tabellen unten; die rote Mutation zu P8 am Schritt fehlte in den Listen des Implementers und ist hier nachgeholt (v8) |
| `@spec` und Matrix | erfüllt | Jeder neue Fall trägt eine Kennung; `make spec-abdeckung`: 0 Befunde |
| `make e2e-embedded` vor dem Review | erfüllt | Exit 0 auf `6218e42f7` |
| `make gates` | erfüllt auf dem Zweig | Exit 0 auf `6218e42f7`; der Nachweis unter `.harness/state/` nennt diesen Commit und seinen Baum. Der Lauf auf `main` steht aus |
| `make stempel-check` | auf dem Zweig ohne Befund | letzte Zeile in `make gates`; nach dem Einmischen von `main` neu (O-1) |
| E2E an der Closure, Review, Closure-Notiz, Register, Risiko, Paarungen | offen | Closure-Pflichten; das Schluss-Review liegt seit `2f9e0c738` vor (mergereif, unabhängig entstanden) |

Kein DoD-Punkt sagt etwas zu, das „Ausdrücklich NICHT“ oder eine Grenze von slice-302 oder slice-317 ausschließt.

**Kritikalität:** Sicherheitskritisch sind P3, P5, P7, P8, P12, P13, P18 und P20 bis P20 b: Eine Verletzung gäbe der
auslösenden Person ein Recht oder umginge die Prüfung. Korrektheitskritisch sind P1, P2, P4, P6, P9 und P14 bis P17
und P19: Eine Verletzung hinterließe falsche Verweise im Tresor oder verlöre einen Schritt. P10 schützt beides. Für
alle liegen rote Mutationen vor.

## Zellen

| Zelle | Fall mit U | Fall mit E |
|---|---|---|
| P1 | „beide Befehle schreiben neue Werte und denselben erneut“ | „beide Befehle schreiben neue Werte“ |
| P2 | „die Vorbereitung allein schreibt nichts“ | — |
| P3, P12 | „der Klartext der eigenen Identität ist ein eigener Vorteil“ | „der Klartext der eigenen Identität führt auf die Ereignisgrundlage“ |
| P4 | „gespeichert wird die geprüfte Form“ | „gespeichert wird das Token der Vorbereitung“ |
| P5 | „ein verworfener Befehl hinterlässt weder Eintrag noch Siegelzeile“ | „ein verworfener Versuch hinterlässt nichts im Tresor“ |
| P6 | „der fremde Eintrag desselben Klartexts wird neu geprüft“, gestellter Wächter | slice-636 |
| P7, P8 | „ein Ausfall in der Vorbereitung …“, „ein Ausfall beim Anwenden …“, „ohne Vergleichsergebnis am geführten Attribut …“; am Schritt „ein Ausfall der Pseudonymisierung führt nicht auf die Ereignisgrundlage“ | — |
| P9, P14 | „ein Konflikt der Pseudonymisierung wiederholt den Schritt samt Wahl“, „der zweite Konflikt gleich welcher Ursache beendet den Versuch“ (alle neun Paare); Code in `StepConflictsTest` | P14: „Konflikte an Siegelzeile und Suchschlüssel teilen sich eine Wiederholung“ |
| P15 | „ein gewöhnlicher Konflikt neben dem der Pseudonymisierung wiederholt weiter“ | — |
| P16 | „ein vergebenes Token ersetzt …“ am Befehl und am Schritt | — |
| P17 | „der erste Konflikt im letzten erlaubten Durchlauf wiederholt nicht“ | wie P14, Lauf mit einem Durchlauf |
| P10 | „der vorbereitete Befehl ist nicht übertragbar …“, „ein fremder Handler nimmt NO_EFFECT nicht an“ | — |
| P11, P20 b | „eine Activity schreibt neue Werte …“, „der eigene Vorteil geht auch in einer Activity …“ | — |
| P13 | „ein vergebener Wert ist schon in der Vorbereitung UNIQUENESS_VIOLATED“ | — |
| P18 | „derselbe Klartext am geführten Attribut …“ | „derselbe Klartext eines geführten Attributs …“ |
| P19 | „TransactionFailed aus dem Tresor bleibt unverändert“, „ein Ausfall der Datenhaltung im Tresor ist ein gescheiterter Versuch“ | „ein SQL-Fehler des Tresors ist ein gescheiterter Versuch“ |
| P20, P20 a | „der eigene Vorteil geht einem vergebenen Wert vor“, „der Ausfall der Vorteilsprüfung …“; am Schritt „ein vergebener Wert mit eigenem Vorteil …“ | — |
| PB-1 bis PB-5 | die fünf Fälle in `ProcessValidationLockTest`; die Sperre steht weiter am Ende von `prepare` | — |

**Satztabelle:** Alle Zeilen stimmen mit dem Bau überein. Die Ausnahmen nennen slice-633, slice-636, slice-641 und
slice-696; zu den Trägern siehe unten.

## Träger der offenen Punkte

| Punkt | Träger | Im Plan geführt |
|---|---|---|
| P6 mit echter Validierung | slice-636 Zelle E9; slice-696 baut die Auswertung am Prozessbefehl und verweist für das Szenario auf slice-636 | ja |
| `PSEUDO-E2E-024` (e), ungezählter Versuch | slice-636 Zelle E10; slice-633 Zellen D1 bis D5 | ja |
| `PSEUDO-E2E-024` (f) | slice-641 | ja |
| Zwei Fälle, die slice-633 anpassen muss | slice-633 | **nein**, siehe V-1 |

## Plan gegen Diff

Die Dateien des Diffs stehen in §3, bis auf `spec/specification.md` (V-3). Der Diff enthält nichts, was §1
ausschließt. `ProcessStandwahl.kt` und `ProcessCommandStep.kt` sind unverändert, wie zugesagt. Die Fall-Bilanz nennt
den einen umgezogenen Fall; `make umzugsbilanz` in `make gates` meldet 0 Befunde.

## Läufe

Aus den Protokollen des Implementers, nicht selbst gefahren:

| Lauf | Commit | Exit | Nachgesehen |
|---|---|---|---|
| `make test` | `b4776e286` | 0 | 20 Einheiten gelaufen, 32 übernommen; die neuen Klassen ohne Fehler und ohne übersprungene Fälle, auf JDK 21 und 25 |
| `make contract-test` | `c27cca7ec` | 0 | 599 Fälle `PASS` |
| `make integration-test` | `c27cca7ec` | 0 | 5 Einheiten `PASS` |
| `make spec-abdeckung` | `c27cca7ec` | 0 | 0 Befunde |
| `make e2e-embedded` | `6218e42f7` | 0 | `ProzessPseudonymDurchstichTest`: 7 Fälle, 0 Fehler |
| `make gates` | `6218e42f7` | 0 | `stempel-check` gültig |

Nach `b4776e286` ändern sich allein Stempel, Matrix und Plan, nach `6218e42f7` allein der Plan. Die Läufe gelten damit
für den Code am Stand `7b3d5c246`.

**Mutationen des Implementers:** Die Ergebnislisten sind gelesen. Die zwei grünen am Speicher sind durch rote ersetzt
(Besitzer des Befehls, Ausfall als Vorteil). Die grüne mit E zu P19 erklärt der Plan zutreffend als Grenze: Nach einem
SQL-Fehler nimmt PostgreSQL in derselben Transaktion nichts mehr an. Die Listen nennen keinen Commit.

**Eigene Mutationen** in einer Wegwerfkopie von `7b3d5c246`, je mit den Klassen `ProcessValidationLock*`,
`ObjectProcessObjectCommandsTest`, `StepConflictsTest`, `ObjectPseudonymProcessTest`, `ProcessPseudonymStepTest` und
`PseudonymProposalTest`; ohne Änderung grün:

| Nr. | Änderung | Zelle | Ergebnis |
|---|---|---|---|
| v1 | Der Durchlauf nach einem Konflikt der Pseudonymisierung zählt nicht gegen die Höchstzahl | P15, P17 | rot, 4 Fälle |
| v2 | `propose` nimmt den gefundenen Eintrag, ohne ihn zu binden | P2, P7, P19 | rot, 3 |
| v3 | Sperre bei aktiver Validierung entfernt | PB-1, PB-5 | rot, 2 |
| v4 | Sperre vor der Prüfung auf eigene Vorteile | PB-4 | rot, 2 |
| v5 | Sperre auch ohne Wirkung | PB-3, PB-4 | rot, 2 |
| v6 | Sperre vor der Eindeutigkeit | — | **grün**, V-4 |
| v7 | `record` legt den Eintrag mit zwei Verweisen an | P1, P4 | rot, 5 |
| v8 | Ausfall in `apply` führt auf die Ereignisgrundlage | P8 | rot, 1 |

Nicht gefahren: die E2E-Targets (Aufgabe der Closure), `make gates` und die Mutationen mit E.

## Befunde

### V-1 (LOW, Plan): slice-633 nennt die zwei Fälle nicht, die er umkehrt

slice-633 nimmt den zweiten Konflikt der Pseudonymisierung vom Zählen aus (Zelle D1). Zwei Fälle von slice-650 erwarten
heute einen gezählten Versuch:

- `ProcessPseudonymStepTest` „der zweite Konflikt gleich welcher Ursache beendet den Versuch“ (Versuche 1),
- `ProzessPseudonymDurchstichTest` „Konflikte an Siegelzeile und Suchschlüssel teilen sich eine Wiederholung“
  (`RUNNING`, 1), dort allein im Lauf mit mehreren Durchläufen; der Lauf mit einem Durchlauf zählt weiter.

Der Plan von slice-633 nennt keine der beiden Dateien. **Vorschlag:** beide Fälle mit der neuen Erwartung in dessen §3
aufnehmen, spätestens an der Closure von slice-650.

### V-2 (LOW, Nutzertext): „früheren Regelstand“ ist der falsche Begriff

`docs/user/pseudonymisierung.md` sagt zum Ausfall, der Prozess weiche „nicht auf einen früheren Regelstand aus“. Gemeint
ist die Ereignisgrundlage, also der Stand der Daten beim Ereignis; ein Regelstand ist ein aktiviertes Regelpaket.
`docs/user/regelpakete.md` nennt sie „Stand des Ereignisses“. **Vorschlag:** „weicht dabei nicht auf den Stand des
Ereignisses aus“.

### V-3 (LOW, Plan): Die Änderung der Spezifikation steht nicht im Plan

Der Zweig ändert SPEC-401 Nr. 4 d) und SPEC-440 Nr. 5 (`f07d9e92f`, `cab3fa67e`). Der Plankopf sagt „gelesen, nicht
geändert“, nennt SPEC-440 nicht, und §3 führt `spec/specification.md` nicht. Der Text selbst ist im Teil-Review geprüft,
und der Code folgt ihm. **Vorschlag:** Kopf und Tabelle nachziehen.

### V-4 (INFO): Die Folge von Eindeutigkeit und Sperre hält kein Fall

Die Satztabelle sagt, die Sperre komme nach der Eindeutigkeit. Vertauscht bleibt alles grün (v6). Beide Fehler weisen
ohne Wirkung ab, die Folge ist unkritisch. slice-696 ersetzt die Sperre und prüft die Folge in Zelle B1; hier ist nichts
zwingend zu tun. Das Schluss-Review führt denselben Punkt als G-1 und schlägt einen kurzen Fall vor.

## Offen

- **O-1:** `main` ist weiter (`efe27d895`, darin slice-680, slice-700 und slice-702). Ein Probe-Merge meldet einen
  Konflikt, in `spec/specification.md`. Nach dem Einmischen laufen `make gates`, `make stempel-check` und, soweit es
  Einheiten nennt, `make integration-test` neu.
- **O-2:** Die E2E-Targets an der Closure auf dem Stand für `main`.
- **O-3:** Das Risiko aus §6 (geteilte Sperre der Siegelzeile) braucht seinen Ausgang.

## Verdikt

**Bestätigt.** Der Code hält Plan, DoD und Spezifikation. Vor der Closure sind V-1 bis V-3 als Textänderungen zu
erledigen; eine neue Verifikation braucht es dafür nicht.
