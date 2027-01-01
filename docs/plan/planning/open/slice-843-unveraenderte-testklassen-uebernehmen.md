# Slice slice-843: Unveränderte Testklassen übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md) ·
[ADR-0221](../../adr/0221-ausnahme-nennt-den-aufloesenden-slice.md)

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 4, 6 und 7, `SPEC-513` Anm. 6 Nr. 1 und 7. Den Text schreibt der
Architect mit der ADR zu Ergebnissen je Testklasse (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Eine Testklasse mit unverändertem Eingang und beobachtetem `PASS` läuft nicht erneut, zuerst in
`make integration-test`, nach eigener Freigabe auch in `make e2e-embedded`.

**Ausdrücklich NICHT in diesem Slice**

- Welle-Closure, Release-Kandidat, Release, Freigabe-, Kontroll- und Messläufe fahren jede Klasse. Dort sichert ein
  voller Lauf ab, was die Auswahl übersehen könnte.
- Keine eigene Regel für den Start der Komposition bei E2E, also kein Lauf weniger fester Startfälle anstelle aller
  betroffenen Klassen. Sie kann einen Startfehler bis zur Welle-Closure verdecken; der Nutzer entscheidet sie getrennt.
- `make keycloak-e2e-embedded` und `make test` bleiben, wie sie sind: zu wenige Klassen für eine Auswahl, und der
  Unit-Lauf ist je Projekt gestempelt.
- Keine Übernahme von einem anderen Rechner. Die Einträge nennen Umgebung und Werkzeuge dieses Rechners.
- Kein allgemeiner Zweifel als Grund für einen Lauf. Es gilt die geschlossene Liste aus
  [slice-842](slice-842-eingang-je-testklasse-aufzeichnen.md) §3, ergänzt um `WECHSELND` (§3).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Auswahl mit Begründung.** Ein Lauf fährt jede Klasse mit geändertem Eingang oder einem Grund der Liste und
      übernimmt die übrigen. Er nennt je gelaufener Klasse die konkrete Ursache, je Ursache Klassenzahl und Laufzeit und
      je übernommener Klasse den Commit ihres `PASS`. Dauerhaft ausgenommene Klassen stehen mit Grund und auflösendem
      Slice in der Liste, und ein Gate prüft sie.
- [ ] **B. Sicherheitsnachweis.** Jeder gezielt eingebaute Fehler aus §3 wird im Lauf mit Auswahl von denselben Klassen
      rot gemeldet wie im vollen Lauf.
- [ ] **C. Messbares Ziel.** Über die 24 Slices aus dem Messbericht gilt für die gesamte Zeit des Aufrufs mit
      Aufzeichnung, Vergleich, Übersetzen, Auf- und Abbau gegen den vollen Lauf ohne Aufzeichnung: Integration
      höchstens 50 %, E2E höchstens 75 %. Je Target zählen die Slices, die es nach `SPEC-542` Anm. 10 Nr. 6
      auslösten. Die Grenze gilt für die Summe ihrer Aufrufzeiten geteilt durch die Summe der vollen Läufe. Der
      Bericht nennt Zahl, Median und höchsten Wert der Slices dazu. Klassen, die allein wegen `UNGUELTIG`,
      `KIND-UNVOLLSTAENDIG`, `DATEI`, `WECHSELND` oder einer Ausnahme laufen, brauchen je Target höchstens 2 %
      der Klassenlaufzeit des vollen Laufs. Ist eine Grenze überschritten, ist der Slice nicht erfüllt.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Ändert der Slice einen Eingang der Freigabe, endet ein neuer Freigabelauf des Runners am Übernahmestand mit
      Exit 0 (`SPEC-542` Anm. 10 Nr. 1, „Freigabe für zwei Gruppen“). Vor dem Review läuft `make e2e-embedded` einmal
      zusätzlich und voll.
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] Bauanleitung, Sensor-Beschreibungen, die Target-Zeilen in `harness/README.md` und die Rollen-Anweisungen zu den
      Pflichtläufen sind nachgezogen.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `build-logic/src/main/java/openiam/aufzeichnung/` | update | A: Auswahl und Übernahme aus der Vorschau, dauerhafte Ablage je Rechner, wechselnde Ergebnisse |
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts` | update | A: Filter der Klassen an `integrationTest`, in Stufe 2 an `durchstichTest` |
| `tools/repo/integration-test.sh`, `tools/repo/stempel.sh` | update | A: Stempel der Einheit aus gelaufenen und übernommenen Klassen |
| `tools/repo/aufzeichnung/ausnahmen.tsv`, `tools/repo/aufzeichnung-probe.sh`, `repo.mk`, `Makefile` | update | A: Gate für die Ausnahmeliste in `make gates`, Proben |
| `tools/repo/d-check-gestempelt.sh` | update | A: auflösender Slice noch offen, auch bei einem reinen Doku-Stand |
| Stufe 2: `tools/repo/durchstich.sh`, `EmbeddedInventory.kt`, `EmbeddedResultCheck.kt`, Runner `embedded.py`, `tools/repo/e2e-report.sh` | update | A: Aufteilung, Abgleich und Nachweis über die ausgewählten Klassen |
| Messbericht von `slice-842` | update | C: Werte mit Auswahl |
| `docs/developer/bauen-und-testen.md`, `harness/README.md`, Sensor-Beschreibungen, `.claude/agents/`, `.claude/commands/` | update | Verhalten, Grenze, Pflichtläufe |

**Zwei Stufen.** Stufe 1 ist die Integration. Stufe 2, E2E, beginnt erst, wenn Stufe 1 ihre Werte aus C erreicht und der
Nutzer E2E auf den gemessenen Zahlen freigibt. Gibt er sie nicht frei, liefert der Slice die Integration; der Planner
streicht E2E vor dem Abschluss als Planänderung aus DoD und §3.

**Liste der Ausnahmen.** Jede Zeile nennt Testklasse, Kennung, Ursache und den offenen Slice, der sie auflöst. Das Gate
endet mit Exit 2 bei fehlendem oder unbekanntem Grund, leerer Ursache, unbekannter Klasse, doppelter Zeile und
fehlendem oder abgeschlossenem Slice.

**Neuer Grund der Liste**, mit der ADR:

| Kennung | Bedeutung | Warum der Eingang nicht bestimmbar ist | Was ihn bestimmbar macht |
|---|---|---|---|
| `WECHSELND` | Bei gleichem Eingang gab es `PASS` und Fehlschlag | Das Ergebnis hängt an etwas, das die Aufzeichnung nicht zeigt, etwa Zeit oder Last | Ursache beheben; mit geändertem Eingang endet der Grund |

**Herkunft der Grenzen.** Integration: 29 % der Klassenläufe nach geladenen Klassen, dazu Auf- und Abbau der
Testumgebung, daher 50 %. E2E: 65 bis 67 % der Laufzeit ohne eigene Regel für den Start, dazu Aufzeichnung und
Einrichtung, daher 75 %. Die 2 % folgen aus dem Bestand: Die zwei E2E-Klassen mit eigener JVM brauchten am 2027-01-01
zusammen 22 von 1.858 s, also 1,2 %; in der Integration der Persistenz startet keine eine JVM. `NEU` und
`NICHT-BESTANDEN` zählen nicht dazu, weil dort kein Ergebnis zum Übernehmen besteht; der Bericht weist sie eigens aus.
Die Messung aus `slice-842` darf jede Grenze vor dem Start senken. Anheben kann sie nur der Nutzer.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Nichts geändert | Zweiter Lauf am selben Stand: keine Klasse läuft, Exit 0, jede übernommene mit Commit; Docker startet nicht | Auswahl ignoriert | Probe ohne Docker, Integration |
| A2 Je Eingangsart | Jede Änderung aus den Zellen A2 bis A10, B1 bis B3 und B8 von `slice-842`: genau die vorhergesagten Klassen laufen, mit konkreter Ursache | Je Eingangsart ihr Vergleich entfernt | Probe |
| A3 Je Grund | Je Kennung der Liste: Klasse läuft, Kennung genannt | Kennung führt zur Übernahme | Probe |
| A4 Lauf ohne Ursache | Gestellte Klasse läuft ohne Ursache: Exit 2, Klasse genannt | Auffanggrund mit Exit 0 | Probe |
| A5 Gemeinsamer Eingang | Auslösende Datei, Klassenzahl und Laufzeit genannt | Meldung ohne Datei | Probe |
| A6 Bestand der Klassen | Neue und umbenannte laufen als `NEU`; die gelöschte erscheint nicht als übernommen | Auswahl aus den Einträgen statt aus dem Bestand | Probe |
| A7 Wechselndes Ergebnis | `PASS` und Fehlschlag bei gleichem Eingang: `WECHSELND`, gemeldet, bis der Eingang sich ändert; ein späteres `PASS` genügt nicht | Letztes `PASS` genügt | Probe |
| A8 Roter Lauf | Andere Klassen mit `PASS` behalten ihr Ergebnis, wenn der Abbau gelang; sonst keine | Abbau nicht geprüft | Probe |
| A9 Ausnahmeliste | Je Fehler der Liste ein Beispiel: Exit 2 mit Zeile. Gültige Zeile: Exit 0, Klasse läuft | Je Regel ihre Prüfung entfernt | Probe, Gate |
| A10 Auflösender Slice | Der genannte Slice geht nach `done/`: Gate und `make docs-check-host` rot | Nur `make gates` prüft | Probe |
| A11 Volle Läufe | Welle-Closure, Release, Freigabe-, Kontroll- und Messlauf: jede Klasse läuft trotz passender Einträge | Schalter des vollen Laufs wirkungslos | Probe |
| A12 Beschädigter Eintrag | Unlesbar, fremdes Format, falsche Prüfsumme, symbolischer Link: `UNGUELTIG`, Klasse läuft | Lesefehler gilt als passend | Probe |
| A13 Zwei Läufe zugleich | Zwei Arbeitsbäume mit verschiedenen Ständen: kein Eintrag vermischt, keiner verloren | Ablage ohne Sperre | Probe |
| A14 Zwei Gruppen, Stufe 2 | Auswahl von 0, 1 und mehreren Klassen: jede ausgewählte läuft genau einmal, Abgleich vollständig, Nachweis nennt übernommene | Abgleich ausgelassen | Probe, E2E |
| B1 Spaltentyp | Falscher Spaltentyp in `PostgresSchema`. Integration: die Ableitung des eingecheckten DDL folgt ihm, und die Klasse, die die Spalte prüft, läuft und ist rot. Stufe 2: `PostgresSchemaDurchstichTest` läuft und ist rot | Schema nicht im Eingang | Integration, E2E |
| B2 Weitere Fehler | Je einer in ausgeführter Methode, Abweisung am Methodenanfang, Konstante, neuem Überschreiber, Ziel einer Reflexion, Diensteintrag, Ressource, Aufbau der geteilten Testumgebung und einmaliger Hilfe; in Stufe 2 dazu im Code des Kindprozesses: mit Auswahl dieselben roten Klassen wie im vollen Lauf. Der volle Lauf meldet für jeden Fehler mindestens eine rote Klasse; sonst ist er ungeeignet und wird ersetzt. Die Liste der Fehler mit Datei und Zeile steht im Plan, bevor die Auswahl gebaut ist | Je Fehler der zugehörige Eingang entfernt | Integration, E2E |
| B3 Gegenprobe | Ein voller Lauf widerspricht einem Eintrag mit gleichem Eingang: Exit 1, alle Einträge des Targets gelöscht, Klasse genannt | Widerspruch nur gemeldet | Probe |
| C1 Gesamtzeit | Je Slice aus dem Messbericht gerechnet; je Target drei davon als echte Läufe mit Auswahl und voll | entfällt, Messung | Integration, E2E |
| C2 Anteil der Gründe | Der Bericht rechnet den Anteil aus und endet über 2 % mit Exit 1 | Grenze nicht geprüft | Probe, Messung |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | A1 bis A3, A6 bis A8, A11 bis A14 |
| DoD A, zweiter Satz | A1 bis A5 |
| DoD A, dritter Satz; `SPEC-080`, Absatz zum auflösenden Slice | A9, A10 |
| DoD B | B1, B2; B3 im vollen Lauf |
| DoD C | C1, C2 |
| `SPEC-542` Anm. 10 Nr. 6 c) und d), Welle-Closure und Release | A11 |
| Geänderte Sätze der `SPEC-513` und `SPEC-542`; Fitness Function der ADR zu Ergebnissen je Testklasse | vor `next → in-progress` je Satz und Zeile eine Zelle mit der dort genannten Teststufe |

**Entscheidungen vor dem Start**

| Nr. | Frage | Vorschlag | Wer |
|---|---|---|---|
| E-1 | Fährt die Integration an der Welle-Closure ohne Übernahme? [ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md) Nr. 1 sieht dort heute gültige Stempel vor | Ja, als Gegenprobe zur Auswahl; die neue ADR ändert diesen Punkt | Nutzer mit der ADR |
| E-2 | Behalten grüne Klassen eines roten Laufs ihr Ergebnis? | Ja, wenn der Abbau gelang; A7 schützt vor wackligen Klassen | Nutzer mit der ADR |
| E-3 | Gelten die Grenzen aus C? | 50 %, 75 % und 2 %, vor dem Start anhand der Messung nur zu senken | Nutzer |

## 4. Trigger

**Freigabe:** Die Baufreigabe des Nutzers steht aus. Sie setzt die Messwerte aus `slice-842` voraus.

**Start** (`next` → `in-progress`), alle Bedingungen:

- `slice-842` liegt in `done/`.
- Die ADR zu Ergebnissen je Testklasse ist angenommen und ihr Text der Spezifikation auf `main`. Sie löst den Satz der
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ab, der Stempel je Testklasse verwirft, und enthält
  die geschlossene Liste der Gründe, die Angabe der Ursache je Klasse, die Ausnahmeliste mit Gate und die Obergrenze aus
  C.
- Jeder Grund, der in der Messung mehr als ein Zehntel der vermeidbaren Laufzeit trug, ist beseitigt oder in diesem Plan
  einzeln begründet.
- E-1 bis E-3 sind entschieden, der Nutzer hat den Bau freigegeben, und ein unabhängiges Planreview ist ohne offenen
  blockierenden Befund.
- [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) liegt in `done/`; ohne Aufzeichnung in jedem Lauf
  gibt es nichts zu übernehmen.
- Kein Slice in `in-progress/` ändert den Runner oder `tools/repo/stempel.sh`.

**Reihenfolge:** unmittelbar nach Annahme der ADR und `slice-844`.

- `in-progress` → `next`, wenn die Integration ihre Grenzen aus C verfehlt. Die Ursachen stehen im Messbericht; der
  Planner schneidet ihre Beseitigung, oder der Nutzer beendet das Vorhaben.
- `in-progress` → `open`, wenn ein eingebauter Fehler nur im vollen Lauf rot wird. Die Übernahme bleibt aus, und der
  Architect entscheidet über den fehlenden Eingang.

## 5. Closure-Trigger

Alle eingebauten Fehler sind mit Auswahl rot, die Grenzen aus C gehalten und im Messbericht belegt. Ein voller Lauf
jedes Targets mit Auswahl widersprach keinem Eintrag. Review und Verifikation bestätigen §2, §7 hält den Lerneintrag
fest.

## 6. Risiken und offene Punkte

- Ein nicht erkannter Eingang lässt eine rote Klasse als bestanden gelten, bis der nächste volle Lauf sie findet. Die
  Gegenprobe an der Welle-Closure begrenzt die Dauer. **Ausgang:** offen bis zur Closure.
- Ausgewählte Klassen laufen in anderer Nachbarschaft als im vollen Lauf. Eine Klasse, die von einer früheren abhängt,
  fällt dann auf und gehört behoben. **Ausgang:** offen bis zur Closure.
- Bei E2E könnten die 75 % unerreichbar sein. Dann endet der Slice bei der Integration. **Ausgang:** offen bis zur
  Closure.
- Die Ausnahmeliste wächst, um die Auswahl zu umgehen. Die Obergrenze zählt ausgenommene Klassen mit.
  **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [eingang-eines-stempels-fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md), 3 Belege, offen:
  Hier führt der fehlende Eingang zu einem übersprungenen Test; B1, B2 und die Gegenprobe B3 sind die Antwort.
- [dod-messung-auf-anderem-weg-erhoben](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/observation.md),
  6 Belege, offen: C nennt Gegenstand, Bezugswert und Umfang der Zeit.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
