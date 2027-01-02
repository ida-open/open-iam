# ADR-0253: Ein Test am Ganzen je Komposition, alle übrigen E2E schmal

**Status:** Accepted

**Datum:** 2027-01-02

**Autor:** Claude Code (Architect)

**Bezug:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-FA-22](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)

**Supersedes:** teils [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1 c) und
[ADR-0015](0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md), Abschnitt Kompositions-Harness, allein nach
§Umfang der Ablösung.

**Schärft:** [SPEC-283](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 2, 4
und 6 d), [SPEC-111](../../../spec/specification.md#spec-111--solid-regelmatrix),
[SPEC-086](../../../spec/specification.md#spec-086--testumgebung-und-kompositionsmatrix),
[SPEC-488](../../../spec/specification.md#spec-488--ausfall-und-wiederanlauf-der-weiteren-kompositionen),
[SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 1 c),
[SPEC-995](../../../spec/specification.md#spec-995--betrieb-im-nativen-image) Nr. 7 a)


**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

54 Dateien im Quellsatz `durchstich` bauen auf `main` am 2027-01-02 die ganze `Basiskomposition`, zwölf davon sind
Hilfen ohne eigenen Testfall. Dadurch hängt fast jede E2E-Klasse am Code fast jedes Moduls. Der Lauf ist lang, und eine
Übernahme unveränderter Klassen fände wenig zu übernehmen. Die Komposition wird in Bausteine zerlegt; damit kann eine
Klasse allein starten, was sie prüft.

Der Operator gibt vor: In der vollen Basiskomposition läuft ein Test, alle anderen E2E-Klassen starten schmal.

**Voraussetzung:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) in Version
0.139.0 lässt das nicht zu: „Gemeinsame fachliche E2E-Fixtures laufen gegen die Basiskomposition und jede weitere
Komposition“. Diese ADR wird erst angenommen, wenn der Operator Version 0.140.0 freigegeben hat.

## Entscheidung

Wir wählen **genau einen Test am Ganzen je Komposition** (Option C).

1. **Ausschnitt ist der Regelfall.** Jedes Szenario und jede andere E2E-Klasse startet die Bausteine, deren Wirkung sie
   prüft, so zusammengesetzt wie in der Komposition. Ein Ausschnitt enthält keine eigene Verdrahtung.
2. **Der eine Test** startet die Komposition bis `READY`, geht einen Weg über alle Bausteine, startet auf demselben
   Bestand erneut und beendet sie geordnet. Ein Fall vergleicht die Bausteine der Wurzel mit den Schritten des Wegs.

   | Komposition | Testklasse und Target | Weg |
   |---|---|---|
   | Basiskomposition | `GanzerWegTest`, `make keycloak-e2e-embedded` | bis in die Keycloak-Testinstanz; `KeycloakDurchstichTest` bleibt mit allen Fällen und startet einen Ausschnitt |
   | weitere Komposition | `GanzerWegDistributedTest`, `make e2e-distributed` | jeder Service, Broker, Workflow-Engine; dazu Ausfall und Wiederanlauf |

   Das Kubernetes-Deployment und `make embedded-smoke` fahren dieselbe Klasse in ihrer Umgebung.
3. **Kein Grund für eine zweite Klasse.** Was bisher die volle Anwendung begründet hätte, etwa Wiederanwendung des
   Archivs, Restore oder Austritt über alle Module, prüft ein Ausschnitt mit den nötigen Bausteinen oder ein Fall des
   einen Tests.
4. **Gate.** Jeder andere volle Start in den E2E ist ein Befund von `make solid-check` (`SOLID-E2E-01`). Erkannt wird er
   am Aufruf der Wurzel im Quelltext, auch in Hilfsdateien: Startet keine Hilfe das Ganze, erreicht keine Klasse es auf
   diesem Weg.
5. **Übergang.** Eine vorhandene Datei mit vollem Start bekommt eine Ausnahme mit dem offenen Slice, der sie umstellt
   ([ADR-0221](0221-ausnahme-nennt-den-aufloesenden-slice.md)). Neue kommen nicht hinzu; das hält das Review am Diff von
   `tools/repo/solid/ausnahmen.txt`. Mit der letzten entfällt auch die Möglichkeit.
6. **Keine Sonderregel für die Übernahme.** Diese ADR lässt keine Übernahme von E2E-Ergebnissen zu. Wo eine andere
   Entscheidung sie je Testklasse zulässt, gilt sie auch für den einen Test.

`GanzerWegTest` besteht. Sein Weg durchläuft jeden Baustein, den die Komposition bindet, und keinen, den sie noch nicht
bindet. Kommt ein Baustein dazu, etwa Rollenfreigabe oder der Löschlauf beim Austritt eines Mandanten, kommt sein
Schritt mit derselben Änderung dazu. Heute fehlen ihm Pseudonyme, Ablage mit Wiederanwendung, Wiederanlauf und Beenden
mit Prüfung. Sie kommen als Schritte oder Fälle dazu, bevor die letzte Klasse umgestellt ist.

## Was der eine Test und die Ausschnitte nicht finden

Ein Fehler, der erst entsteht, wenn alle Worker gleichzeitig unter Last laufen: Der gemeinsame Vorrat an
Datenbankverbindungen ist erschöpft, oder zwei Worker aus Bausteinen, die kein Ausschnitt zusammen startet, sperren
einander. Der eine Test startet sie zusammen, hat aber kaum Daten. Auch die heutigen E2E-Klassen suchen das nicht. Sein
Ort ist die Messung an der ganzen Komposition unter Last
([LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance)), die unverändert bleibt.

Eine falsche Übergabe an einen Baustein, die nur in einem Sonderfall wirkt, findet der eine Test erst mit einem Fall
dafür. Der Umbau der Komposition verlangt deshalb je Übergabe einen Fall an der ganzen Anwendung, in Unit oder hier.

## Umfang der Ablösung

| Stelle | Ausgang |
|---|---|
| [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1 c), „die Referenzanwendung über den ganzen Weg, je Komposition, mit Szenarien“ | der ganze Weg gilt für den einen Test je Komposition; Szenarien laufen gegen Ausschnitte und bleiben E2E |
| [ADR-0015](0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md), „Derselbe Runner lädt dasselbe Fixture in der Basiskomposition und in der weiteren Komposition“ | ein Ausschnitt der jeweiligen Komposition genügt; Parität, Orakel und Gate gelten fort |
| [ADR-0037](0037-aufbau-der-referenzanwendung.md) Nr. 1 und Nr. 2 | gelten fort: Ein Ausschnitt ist keine Komposition und keine Wurzel, und er nutzt dieselben Bausteine |

Die Abdeckungsmatrix führt weiter jede LH-FA-Kennung mit mindestens einem Szenario je Komposition. Neu weist der Bericht
den einen Test je Komposition aus. Die Messungen brauchen weiter die ganze Komposition; der Lauf im nativen Image fährt
den einen Test und dieselben Ausschnitte wie auf der JVM.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — jedes Szenario in der ganzen Komposition (heute) | Kein Umbau | Jede Klasse hängt an fast jedem Modul; der Lauf bleibt lang |
| B — Liste zulässiger Gründe für weitere volle Klassen | Sonderfälle bleiben, wo sie sind | Die Liste wächst; für jeden geprüften Grund genügt ein Ausschnitt oder ein Fall des einen Tests |
| **C — ein Test am Ganzen je Komposition (gewählt)** | Einfach zu prüfen; kleiner Eingang für alle übrigen | Alle Dateien sind umzubauen; der eine Test ist lang und hängt an allem |
| D — kein Test am Ganzen, allein Ausschnitte | Kleinster Lauf | Fehlt in der Wurzel ein Baustein oder startet sie falsch, merkt es niemand |

## Konsequenzen

- Positiv: Eine Änderung an einem Modul trifft die Klassen, deren Ausschnitt es enthält, und den einen Test.
- Negativ: 53 Dateien, am selben Stand gezählt, brauchen zuerst eine Ausnahme und dann die Umstellung. Wie viel Zeit das
  spart, ist nicht gemessen; der erste umgestellte Satz misst es.
- Negativ: Ob ein Ausschnitt heimlich eigene Verdrahtung enthält, sieht kein Gate. Das hält das Review.
- `AuftragsdurchsatzMessung` ist eine Messung im Quellsatz der E2E; sie zieht zu den Messungen um.
- Folgepflicht (Planung): Geplante Prüfungen am ganzen Dienst, in der aufgeteilten Referenzanwendung wie in der weiteren
  Komposition, bekommen keine eigene Testklasse. Ihre Fälle, darunter die REST-Prüfung am laufenden Dienst und die der
  befristeten Rolle dort, kommen in den einen Test oder laufen gegen einen Ausschnitt mit REST-Adapter.

## Fitness Function

| Festlegung | Probe und Erwartung | Rote Mutation | Lauf |
|---|---|---|---|
| Nr. 4, Erkennung | Je Form des Starts ein Beispiel, auch in einer Hilfsdatei: Befund. Begleitobjekt, Kommentar, Unit-Test: keiner | je Form ihre Erkennung entfernt; Hilfsdateien ausgelassen | `make solid-fixtures` |
| Nr. 2, genau einer | Klasse fehlt oder startet das Ganze nicht: Befund an ihrem Pfad | Prüfung auf Vorhandensein entfernt | `make solid-fixtures` |
| Nr. 5 | Ausnahme mit offenem Slice: kein Befund; mit abgeschlossenem: Exit 2 | Regel nicht unter den ausnehmbaren; Slice nicht geprüft | `make solid-fixtures` |
| Nr. 2, alle Bausteine | Baustein der Wurzel ohne Schritt: Fall rot | Schritt eines Bausteins entfernt | `make keycloak-e2e-embedded` |
| Nr. 2, Start und Beenden | Anfrage vor `READY` und nach Beginn des Beendens abgewiesen; zweiter Start arbeitet auf demselben Bestand weiter | `READY` vor der Initialisierung; Beenden ohne Sperre | `make keycloak-e2e-embedded` |
| Nr. 1 | Umgestellte Klasse lädt `Basiskomposition` nicht | Ausschnitt ruft die Wurzel über eine Hilfe der Hauptquellen | Unit-Fall je Ausschnitt in `make test` |
| Bericht | Test am Ganzen fehlt oder ist nicht bestanden: Exit 1 | Prüfung entfernt | `make e2e-report-selbsttest` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn ein Fehler auf `main` oder in einem Release gefunden wird, den die ganze Komposition zeigt und weder
der eine Test noch ein Ausschnitt zeigen konnte (Messort: Closure-Notiz des Slice, der ihn behebt), oder wenn die
Ausnahmen zu `SOLID-E2E-01` eine Welle-Closure lang nicht weniger werden (Messort: `tools/repo/solid/ausnahmen.txt`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-01 | Proposed | Vorgabe des Operators: ein Test in der vollen Basiskomposition, alle anderen schmal |
| 2027-01-02 | Accepted | Entscheidung des Auftraggebers samt Lastenheft 0.140.0 und den zugehörigen Spezifikationstexten; Review `2027-01-01-adr-0253-review`, dessen Befunde vor der Annahme eingearbeitet sind |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen
entstehen als neue ADR mit `Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs).
