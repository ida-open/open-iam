# Slice slice-844: Unveränderte E2E-Testklassen übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md)

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 1, 6 und 7 und `SPEC-540` Anm. 9 Nr. 1. Den Text schreibt der
Architect mit der Folge-ADR zu E2E (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Jeder Lauf von `make e2e-embedded` zeichnet den Eingang je Testklasse auf, und eine Testklasse mit
unverändertem Eingang und beobachtetem `PASS` läuft nicht erneut.

**Anlass.** [slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md) übernimmt Ergebnisse in der
Integration.
Bei E2E ist die Ersparnis je Lauf kleiner, hochgerechnet ein Drittel, weil fast jede Klasse die ganze Komposition
aufbaut. Der Slice entfällt, wenn die Zahlen aus
[slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) den
Aufwand nicht tragen; das entscheidet der Nutzer.

**Ausdrücklich NICHT in diesem Slice**

- Welle-Closure, Release-Kandidat, Release, Freigabe-, Kontroll- und Messläufe fahren jede Klasse.
- Keine eigene Regel für den Start der Komposition, also kein Lauf weniger fester Startfälle anstelle aller betroffenen
  Klassen. Sie kann einen Startfehler bis zur Welle-Closure verdecken; der Nutzer entscheidet sie getrennt.
- `make keycloak-e2e-embedded` bleibt, wie es ist: zu wenige Klassen für eine Auswahl.
- Keine Änderung an Ablageort und Regeln der Freigabe für zwei Gruppen; sie stammen aus
  [slice-841](slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Auswahl mit Begründung.** `make e2e-embedded` zeichnet ohne weitere Angabe auf, fährt jede Klasse mit
      geändertem Eingang oder einem Grund der Liste und übernimmt die übrigen, mit denselben Angaben, derselben Liste
      und demselben Gate wie in `slice-843`. Ein Fehler der Aufzeichnung ändert weder Testergebnis noch Exit.
- [ ] **B. Sicherheitsnachweis.** Jeder gezielt eingebaute Fehler aus §3 wird im Lauf mit Auswahl von denselben Klassen
      rot gemeldet wie im vollen Lauf.
- [ ] **C. Messbares Ziel.** Über die Slices des Messberichts, die E2E nach `SPEC-542` Anm. 10 Nr. 6 auslösten, ist die
      Summe der Aufrufzeiten mit Aufzeichnung, Vergleich, Übersetzen, Auf- und Abbau höchstens 75 % der Summe der vollen
      Läufe ohne Aufzeichnung. Klassen, die allein wegen `UNGUELTIG`, `KIND-UNVOLLSTAENDIG`, `DATEI`, `WECHSELND` oder
      einer Ausnahme laufen, brauchen höchstens 2 % der Klassenlaufzeit des vollen Laufs. Ist eine Grenze überschritten,
      ist der Slice nicht erfüllt.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Vor dem Review läuft `make e2e-embedded` einmal zusätzlich und voll, weil der Slice den Start der Testprozesse
      ändert.
- [ ] Ein Freigabelauf des Runners am Übernahmestand endet mit Exit 0 (`SPEC-542` Anm. 10 Nr. 1, „Freigabe für zwei
      Gruppen“), nach dem letzten Merge von `main` und vor den Abschlussläufen.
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
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts` | update | A: Aufzeichnung ohne Schalter und Filter der Klassen an `durchstichTest` |
| `tools/repo/durchstich.sh` | update | A: Auswahl vor dem Start der Umgebung |
| `EmbeddedInventory.kt`, `EmbeddedResultCheck.kt`, Runner `embedded.py`, `tools/repo/e2e-lauf.sh`, `tools/repo/e2e-report.sh` | update | A: Aufteilung, Abgleich und Nachweis über die ausgewählten Klassen |
| `tools/repo/aufzeichnung-probe.sh` | update | A: Proben |
| Messbericht von `slice-842` | update | C: Werte mit Auswahl bei E2E |
| `docs/developer/bauen-und-testen.md`, `harness/README.md`, Sensor-Beschreibungen, `.claude/agents/`, `.claude/commands/` | update | Verhalten, Grenze, Pflichtläufe |

**Herkunft der Grenzen.** Es gilt allein die gesamte Zeit mit Übernahme; die Mehrzeit der Aufzeichnung zählt darin und
hat keine eigene Grenze. Hochgerechnet bleiben 65 bis 67 % der Laufzeit, dazu Aufzeichnung und Einrichtung, daher
75 %. Die 2 %: Die zwei Klassen mit eigener JVM brauchten am 2027-01-01 zusammen 22 von 1.858 s, also 1,2 %. Die Messung
aus `slice-845` darf jede Grenze vor dem Start senken. Anheben kann sie nur der Nutzer.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Nichts geändert | Zweiter Lauf am selben Stand: keine Klasse läuft, Exit 0, jede übernommene mit Commit; Docker startet nicht | Auswahl ignoriert | Probe ohne Docker, E2E |
| A2 Zellen aus `slice-843` | A2 bis A8 und A11 bis A16 von `slice-843` gelten am E2E-Target: gleiche Proben, gleiche Erwartung | wie dort | Probe |
| A3 Auswahl und Abgleich | Auswahl von 0, 1 und mehreren Klassen, mit einer und mit zwei Gruppen, mit zweien gestellt und nach dem Freigabelauf echt: jede ausgewählte läuft genau einmal, Abgleich vollständig, Nachweis nennt übernommene, kein Speicherabbruch | Abgleich ausgelassen; Klasse in beiden Gruppen | Probe, E2E |
| A4 Volle Läufe | Freigabe-, Kontroll- und Messlauf, Welle-Closure, Release: jede Klasse läuft trotz passender Einträge | Schalter des vollen Laufs wirkungslos | Probe |
| A5 Laufnachweis | Der Lauf mit Aufzeichnung als Vorgabe schreibt den Laufnachweis; er nennt gelaufene und übernommene Klassen | Nachweis fehlt; übernommene als gelaufen genannt | Probe |
| B1 Spaltentyp | Falscher Spaltentyp in `PostgresSchema`: `PostgresSchemaDurchstichTest` läuft und ist rot | Schema nicht im Eingang | E2E |
| B2 Weitere Fehler | Die Arten aus B2 von `slice-843`, dazu einer im Code des Kindprozesses: mit Auswahl dieselben roten Klassen wie im vollen Lauf, der für jeden Fehler mindestens eine meldet. Die Liste mit Datei und Zeile steht im Plan, bevor die Auswahl gebaut ist | Je Fehler der zugehörige Eingang entfernt | E2E |
| B3 Gegenprobe | Ein voller Lauf widerspricht einem Eintrag mit gleichem Eingang: Exit 1, alle Einträge des Targets gelöscht, Klasse genannt | Widerspruch nur gemeldet | Probe |
| C1 Gesamtzeit | Je Slice aus dem Messbericht gerechnet; drei davon als echte Läufe mit Auswahl und voll, in derselben Betriebsart | entfällt, Messung | E2E |
| C2 Anteil der Gründe | Der Bericht rechnet den Anteil aus und endet über 2 % mit Exit 1 | Grenze nicht geprüft | Probe, Messung |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A | A1 bis A5 |
| DoD B | B1, B2; B3 im vollen Lauf |
| DoD C | C1, C2 |
| Fitness Function der [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) | A3 und der Freigabelauf |
| Geänderte Sätze der Spezifikation und Fitness Function der Folge-ADR zu E2E | vor `next → in-progress` je Satz und Zeile eine Zelle mit der dort genannten Teststufe |

## 4. Trigger

**Freigabe:** Die Baufreigabe des Nutzers steht aus. Sie fällt auf den Messwerten aus `slice-845`.

**Start** (`next` → `in-progress`), alle Bedingungen:

- `slice-843`, `slice-841` und `slice-845` liegen in `done/`.
- Eine Folge-ADR zu E2E, entschieden auf den Messwerten aus `slice-845`, ist angenommen, ihr Text der Spezifikation auf
  `main`. Sie regelt auch, dass ein E2E-Lauf mit Aufzeichnung als Pflichtlauf gilt. Die ADR zur Integration schließt
  Einträge für E2E aus.
- Der Nutzer hat den Bau freigegeben, und ein unabhängiges Planreview ist ohne offenen blockierenden Befund.
- Kein Slice in `in-progress/` ändert den Runner oder `tools/repo/durchstich.sh`.

**Reihenfolge:** nach `slice-843`, `slice-841` und `slice-845`. Das ist Planung: Dieser Slice wartet auf Messwerte und
eine eigene ADR, `slice-841` nicht. Fehlt danach die ADR oder die Baufreigabe, meldet der Planner es dem Nutzer, der
über Warten oder Wegfall entscheidet.

**Betriebsart:** Der Slice ändert Eingänge der Freigabe für zwei Gruppen und fährt deshalb einen eigenen Freigabelauf.
Bis dahin laufen die E2E-Läufe auf seinem Stand seriell; die Auswahl läuft damit nie ungeprüft in zwei Gruppen.

- `open` oder `next` → `done`, ohne Lieferung, wenn der Nutzer ihn nach den Zahlen ablehnt. §7 nennt den Grund.
- `in-progress` → `next`, wenn die Messung die Grenzen aus C verfehlt.
- `in-progress` → `open`, wenn ein eingebauter Fehler nur im vollen Lauf rot wird. Die Übernahme bleibt aus, und der
  Architect entscheidet über den fehlenden Eingang.

## 5. Closure-Trigger

Alle eingebauten Fehler sind mit Auswahl rot, die Grenzen aus C gehalten und im Messbericht belegt. Ein voller Lauf
widersprach keinem Eintrag. Review und Verifikation bestätigen §2, §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Ein nicht erkannter Eingang lässt eine rote Klasse als bestanden gelten, bis der nächste volle Lauf sie findet.
  **Ausgang:** offen bis zur Closure.
- Zwei Testprozesse mit Agent könnten mehr Speicher brauchen, als die Grenzen lassen. Das zeigt erst sein
  Freigabelauf. **Ausgang:** offen bis zur Closure.
- Der Agent verschiebt Zeitabläufe und macht einen wackligen Fall rot. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [messwert-nahe-an-seiner-grenze](../observations/BEO-ALL/messwert-nahe-an-seiner-grenze/observation.md), 1 Beleg,
  offen: Der Freigabelauf mit Aufzeichnung misst die Speicherspitze.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
