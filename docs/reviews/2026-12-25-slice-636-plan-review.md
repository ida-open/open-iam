# Review-Report: slice-636 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-636 (Szenarien zur Gleichheit pseudonymisierter Werte),
Commit `c37425f98`; Code auf `main` und
den Zweigen slice-280 (`032c5e56c`), slice-296 (`2ea2ea2e3`), slice-434 (`97dd47135`), slice-775 (`8273a25b9`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-242 (`PSEUDO-E2E-005`, `-011`, `-014`, `-015`, `-023`, `-024`); SPEC-238 Nr. 1; SPEC-401 Nr. 1 b), Nr. 4 c)
  und f); SPEC-542 Anm. 10 Nr. 6 und Nr. 7
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function;
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `ProzessPseudonymDurchstichTest.kt`, `ProzessPseudonymFixture.kt`, `ProtectedValuesDurchstichTest.kt`,
  `ProtectedValuesFixture.kt`, `SourcePseudonymEqualityDurchstichTest.kt`; auf slice-280
  `PseudonymSchluesselabgleichDurchstichTest.kt`
- Pläne zu slice-168, slice-280, slice-304, slice-615, slice-635, slice-704, slice-739, slice-740, slice-768, slice-787

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | E4 erwartet bei (b) „die Rolle ist entzogen“, sagt aber nicht, wer O danach ändert. Nach der späteren Änderung ergibt der heutige Stand „ungleich“. Der Schritt folgt der Ereignisversion nur, wenn der Entzug eine Person betrifft, die erst nach dem Ereignis geändert hat. Ändert die auslösende Person oder ein Dritter, wirkt der heutige Stand, und die Rolle bleibt. Der Fall wäre rot, obwohl der Code stimmt. Auch fehlt, dass ein Prozess desselben Pakets die Rolle vergeben haben muss; sonst findet `END_ASSIGNMENT` nichts. | SPEC-401 Nr. 4 c), Nr. 1 b) | Plan §3, E4 bis E7 | ja — Fall unten | Aufbau bestimmt das Ergebnis nicht |
| F-2 | MEDIUM | E2 und E11 nennen die Regel `eq` nicht näher. An einem berechneten Attribut zeigt sich der Fehler nur als gezählter Versuch des Auftrags, nicht als `EVALUATION_ERROR` am Aufruf. An einer Validierung ist „wahr“ eine Abweisung. Ohne Festlegung ist die Erwartung nicht prüfbar. | SPEC-461 Nr. 3 b); `PSEUDO-E2E-014`, `-015` | Plan §3, E2, E11 | ja — Fall unten | Aufbau bestimmt das Ergebnis nicht |
| F-3 | LOW | Der Scanner steht allein in E8. `PSEUDO-E2E-014` und `-015` verlangen „der Canary steht nirgends“, `-011` keinen Klartext in Log oder Fehlerantwort, und SPEC-242 sucht auch die gebildeten Formen in Audit, Log, Spans, Metriken, Decision Traces und Fehlerantworten. | SPEC-242 | Plan §3, E2, E8, E11, Satztabelle | ja — Mutation unten | Satz ohne vollständigen Ausgang |
| F-4 | LOW | `PSEUDO-E2E-024` (h) hat keinen Ausgang. Der Fall steht schon auf `main`, ebenso (a) bis (c) und (g). `PSEUDO-E2E-015` fehlt unter „Berührte Spec-Stellen“, und die Rückführung lässt E11 aus. Die Ausnahme zu Typdeklaration und Policy nennt in der Satztabelle keinen Träger; es ist slice-615. | Modul 5; `ProzessPseudonymDurchstichTest.kt` | Plan-Kopf, §3 Satztabelle, §4 | ja — `git grep` | Satz ohne vollständigen Ausgang |
| F-5 | LOW | Die Dateitabelle nennt keine Klassen und übergeht den Bestand. `ProzessPseudonymFixture` stellt die zweite Transaktion zwischen Vorbereitung und `apply`, die Wartezeit und die Zählung der Durchläufe schon bereit, `FailingKeys` den Ausfall von `keys`. E9 und E10 gehören in die bestehende Klasse. | Modul 5 | Plan §3, Dateitabelle | ja — Klassen lesen | Bestand nicht genannt |
| F-6 | LOW | Die Pflicht zum E2E-Lauf ist bedingt formuliert. Dieser Slice ändert immer Dateien unter `referenzanwendung/`; der Lauf ist also in jedem Fall fällig. | SPEC-542 Anm. 10 Nr. 7 | Plan §2 | ja — Dateitabelle | Umfang der Läufe |

## Antworten auf die Fragen

**Was steht schon als Test?** Auf `main` `PSEUDO-E2E-024` (a), (b), (c), (g) und (h) sowie der Teil von `-011` zu
Provider und Tresor. Auf slice-280 kommt `-015` ohne Regel und Auswahl dazu. Auf slice-296, slice-434 und slice-775
steht keines der Szenarien dieses Slice. Keine Zelle E1 bis E11 ist also schon belegt.

**Was tragen andere?**

| Szenario | Hier | Andere |
|---|---|---|
| `PSEUDO-E2E-005` | Pakete, Auswertung (E1) | Typdeklaration und Policy: slice-615, Y1, Y2, P1 bis P7 |
| `PSEUDO-E2E-011` | Relation bei Ausfall von `keys` (E3) | slice-317, erledigt |
| `PSEUDO-E2E-014` | Regel (E2) | slice-740, C8 bis C10; Auswahl slice-304 oder slice-740 |
| `PSEUDO-E2E-015` | Regel (E11) | slice-280, A9; ruhende Läufe slice-739, B9; Auswahl slice-304 |
| `PSEUDO-E2E-023` | ganz (E4 bis E8) | slice-635 belegt dasselbe allein als Unit |
| `PSEUDO-E2E-024` | (d), (e) | (f) slice-787, O14; Rest erledigt |

slice-615 (V1, V3) und slice-704 (B1) fahren einzelne Vergleiche im E2E, aber ohne Schlüsselwechsel über den Port, ohne
Lauf `PURGE_KEY_FORMS` und ohne Ausfall. Das ist keine doppelte Arbeit. slice-768 berührt den Slice nicht.

**Entfällt etwas?** Nein.

**Vorgänger:** vollständig. slice-280 kommt über slice-739, slice-296 über slice-615, slice-740 ist keiner.

**E2E-Läufe:** Während des Baus `make e2e-embedded`. An der Closure alle E2E-Targets einmal, nacheinander.

## Wortlaut

**F-1**, §3, vor der Matrix:

> **Aufbau zu E4 bis E8:** Ein Prozess desselben Regelpakets vergibt P zuvor die Rolle mit `ASSIGN_ROLE`. X löst das
> Ereignis aus, indem X O von L auf K ändert. X und P sind verschiedene Personen. In (b) und (c) ändert P danach O auf
> L; P ist damit hinzugekommen, und der Schritt folgt nach `SPEC-401` Nr. 4 c) der Ereignisversion.

E4 neu:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| E4 | `PSEUDO-E2E-023` (a) und (b); Gegenprobe zu (b): X statt P ändert O auf L | (a) und (b) wahr für die Ereignisversion, die Rolle endet genau einmal; in (b) nennt das Audit die Wahl der Ereignisgrundlage. Gegenprobe: Der heutige Stand wirkt, die Rolle bleibt | E2E | Formen des geltenden Werts für die Ereignisversion |

**F-2**, in E2 und E11:

> Die Regel ist eine Validierung (`REJECT`) mit `eq` über einen Pfad von O3 zu O1. Ausgewertet wird sie, indem der Fall
> ein anderes, nicht pseudonymisiertes Attribut von O3 ändert. „Wahr“ heißt `VALIDATION_RULE_REJECTED`; nach der
> Vernichtung endet dieselbe Änderung mit `EVALUATION_ERROR`, `version` von O3 bleibt. Gegenprobe vor der Vernichtung:
> Mit verschiedenem Klartext in O1 wird die Änderung geschrieben.

In E11 steht „nach der Vernichtung“ nicht; dort bleibt es bei „wahr“, je nach Widerruf und Kompromittierung.

**F-3**, Satz unter der Matrix:

> **Scanner:** Jeder Fall E1 bis E11 endet mit ihm. Er sucht den Canary in allen Tabellen des Mandanten, Archiven,
> Audit, Log, Spans, Metriken, Decision Traces und Fehlerantworten und die gebildeten Formen in den letzten sechs.
> Mutation: Die Meldung des gescheiterten Vergleichs nennt die Form.

**F-4**, im Kopf `-015` ergänzen; in §4 „E1 bis E3 mit E11 und E4 bis E10 trennen sich“; Satztabelle:

| Satz | Ausgang |
|---|---|
| `PSEUDO-E2E-005`: Typdeklarationen; Anfrage an die Policy | Ausnahme: Träger slice-615, Y1, Y2, P1 bis P7 |
| `PSEUDO-E2E-024` (d), (e) | E9, E10; (a) bis (c), (g) und (h) slice-650, erledigt; (f) slice-787, O14 |
| `SPEC-242`: Scanner | jeder Fall; E8 nach dem Löschen |

**F-5**, Dateitabelle statt der ersten beiden Zeilen (Pfad wie dort):

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PseudonymRegelDurchstichTest.kt` | neu | E1, E2, E3, E11, auf `ProtectedValuesFixture` |
| `PseudonymProzessvergleichDurchstichTest.kt` | neu | E4 bis E8 mit Rolle und `END_ASSIGNMENT` |
| `ProzessPseudonymDurchstichTest.kt` | update | E9, E10 neben (a) bis (c), (g), (h) |
| `ProtectedValuesFixture.kt`, `ProzessPseudonymFixture.kt` | update | Regelpaket, Ausfall über `FailingKeys`, beschädigte Form |

**F-6**, §2:

> Der Diff ändert `referenzanwendung/` und ist damit Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle
> E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit.

## Negativbefunde

| Gegenstand | Ergebnis |
|---|---|
| E1, E3 | geprüft, ohne Befund; slice-704 (R4) belegt den Ausfall allein als Unit |
| E5: Vergleich ohne lesbaren Schlüssel bei Ereignisversion und heutigem Stand | geprüft, ohne Befund: Der Prozess hat O nicht geschrieben, also gibt es keine offene Position und keinen Entzug im Zweifel nach slice-648 |
| E6 (e): Validierung bei `DELETE_RELATION` | geprüft, ohne Befund: SPEC-461 Nr. 3 d) nimmt den Entzug durch einen Prozess nicht aus |
| E9, E10 gegen `PSEUDO-E2E-024` (d), (e) | geprüft, ohne Befund |
| [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Zeile E2E | geprüft, ohne Befund: `-011`, `-014` und `-023` haben Zellen |

## Summary

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 2 | 4 | 0 |

**Finding-Klassen:** Aufbau bestimmt das Ergebnis nicht, Satz ohne vollständigen Ausgang, Bestand nicht genannt, Umfang
der Läufe.

## Verdikt

**Baubar nach Übernahme von F-1 und F-2** und nach seinen Vorgängern; F-3 bis F-6 gehen im selben Zug mit. Eine
Nachschau ist nicht nötig, wenn die Wortlaute übernommen sind.

**Übergabe:** an den Planner.
