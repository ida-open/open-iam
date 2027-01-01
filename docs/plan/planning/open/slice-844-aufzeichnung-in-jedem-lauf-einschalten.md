# Slice slice-844: Aufzeichnung in jedem Lauf einschalten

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
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md)

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10, Satz zur Geltung eines Laufs mit Aufzeichnung, und `SPEC-540` Anm. 9
Nr. 1. Den Text schreibt der Architect mit der kurzen ADR (§4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Jeder Lauf von `make integration-test` und `make e2e-embedded` zeichnet den Eingang je Testklasse auf und
nennt in der Vorschau, welche Klassen warum hätten laufen müssen.

**Anlass.** [slice-842](slice-842-eingang-je-testklasse-aufzeichnen.md) baut das Werkzeug mit ausgeschaltetem Schalter,
weil [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5 einen Lauf mit Agent nicht als Pflichtlauf
gelten lässt. Erst die Aufzeichnung im Alltag zeigt, wie oft jeder Grund an echten Slices zuschlägt, ohne zusätzliche
Läufe. Er ist ein eigener Slice, damit `slice-842` nicht auf die ADR wartet.

**Ausdrücklich NICHT in diesem Slice**

- Kein Test wird übersprungen; das baut [slice-843](slice-843-unveraenderte-testklassen-uebernehmen.md).
- Die Messung der Abdeckung ersetzt weiter keinen Pflichtlauf. Sie benutzt einen anderen Agenten.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Schalter an.** Beide Targets zeichnen ohne weitere Angabe auf, auch mit zwei Gruppen. Ein Fehler der
      Aufzeichnung wird gemeldet und ändert weder Testergebnis noch Exit.
- [ ] **B. Kosten.** Die gesamte Laufzeit wächst je Target um höchstens 5 %, verglichen am Median von je drei
      Läufen mit und ohne Schalter, im Wechsel am selben Stand, E2E mit zwei Gruppen. Liegen die drei Läufe
      einer Seite weiter als 5 % auseinander, entscheidet die Rechenzeit der Testprozesse mit derselben Grenze.
      Darüber bleibt der Schalter aus, und der Slice ist nicht erfüllt.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Ein Freigabelauf des Runners mit Aufzeichnung endet mit Exit 0 (`SPEC-542` Anm. 10 Nr. 1, „Freigabe für zwei
      Gruppen“).
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] Bauanleitung, Sensor-Beschreibungen und die Target-Zeilen in `harness/README.md` sind nachgezogen.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/gradle.sh` | update | A: Vorgabewert des Schalters für beide Targets |
| `tools/repo/aufzeichnung-probe.sh` | update | A: Fälle A1 bis A3 |
| Messbericht von `slice-842` | update | B: Kosten mit zwei Gruppen |
| `docs/developer/bauen-und-testen.md`, `harness/README.md`, Sensor-Beschreibung `aufzeichnung.md` | update | Verhalten und Grenze |

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Vorgabe | Aufruf ohne Angabe zeichnet auf; `0` schaltet ab; mit Messung der Abdeckung bleibt die Aufzeichnung aus | Vorgabe aus; beide Agenten zugleich | Probe ohne Docker |
| A2 Fehler der Aufzeichnung | Ablage nicht beschreibbar, Agent wirft: Ergebnis und Exit der Tests unverändert, Meldung genannt, Klassen danach `UNGUELTIG` oder `NEU` | Fehler bestimmt den Exit; Fehler verschluckt | Probe |
| A3 Zwei Gruppen | Je Testklasse genau eine Datei, gleiche Fälle wie die serielle Kontrolle | Ablage ohne Nummer der JVM | E2E, Freigabelauf |
| B1 Kosten | Je Target drei Paare im Wechsel, ohne weiteren schweren Lauf; Laufzeit und Rechenzeit je Lauf | entfällt, Messung | Integration, E2E |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | A1, A3 |
| DoD A, zweiter Satz | A2 |
| DoD B | B1 |
| Geänderte Sätze der Spezifikation und Fitness Function der kurzen ADR | vor `next → in-progress` je Satz und Zeile eine Zelle |

## 4. Trigger

**Freigabe:** Die Baufreigabe des Nutzers steht aus.

**Start** (`next` → `in-progress`), alle Bedingungen:

- `slice-842` liegt in `done/`.
- Die kurze ADR zur Geltung eines Laufs mit Aufzeichnung ist angenommen, ihr Text der Spezifikation auf `main`.
- Der Nutzer hat den Bau freigegeben, und ein unabhängiges Planreview ist ohne offenen blockierenden Befund.

**Reihenfolge:** nach `slice-842`. Sind diese Bedingungen vor dem Freigabelauf von
[slice-841](slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md) erfüllt, kommen beide auf einen
gemeinsamen Stand, und ein Freigabelauf mit Aufzeichnung gilt für beide. `slice-841` wartet darauf nicht.

- `in-progress` → `open`, wenn B die 5 % überschreitet und eine schnellere Sonde nicht genügt, oder wenn der
  Freigabelauf an der Speichergrenze endet.

## 5. Closure-Trigger

Der Abschlusslauf beider Targets zeichnete ohne Angabe auf, und der Messbericht belegt die Kosten. Review und
Verifikation bestätigen §2, §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Zwei Testprozesse mit Agent brauchen mehr Speicher, als die Grenzen lassen. **Ausgang:** offen bis zur Closure.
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
