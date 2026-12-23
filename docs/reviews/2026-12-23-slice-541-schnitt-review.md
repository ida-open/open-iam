# Review-Report: Schnitt von slice-541 in sechs Teile — 2026-12-23

**Review-Art:** Plan — der Schnitt gegen den alten Plan, Spezifikation, ADRs und Lastenheft.

**Gegenstand:** fester Stand `7d9629b33` auf dem Zweig `plan-start` (nicht auf `main`), Vergleichsstand vor dem Schnitt
`54450d994`: slice-541, slice-656 bis slice-660, `wave-016`, Roadmap, geänderte Verweise, dazu die
Spezifikationsänderungen `d2d7b9e4c` und `74e9df23f`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- slice-541 am Stand `54450d994`; slice-541 und slice-656 bis slice-660 am Stand `7d9629b33`
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
- SPEC-061, SPEC-079, SPEC-110, SPEC-279, SPEC-532, SPEC-674 bis SPEC-682
- [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
  [ADR-0168](../plan/adr/0168-fehlender-connector-einer-nicht-iam-bindung.md) bis
  [ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md)
- `AGENTS.md` (Hard Rules); eigener Bericht zur Übernahme der vier Entscheidungen vom selben Tag

**Vorgehen:** Ein eigenes Skript hat jede der 290 Tabellenzeilen des alten Plans und jeden Satz außerhalb der Tabellen
in den sechs neuen Plänen gesucht. Geänderte Zeilen und Sätze sind gelesen. Der Abgleich des Planners ist nicht
übernommen. Den Bestand von `open-iam-provisioning` habe ich auf Zustandsübergänge durchsucht und die Fundstellen
gelesen. Tests und Mutationen sind nicht ausgeführt.

---

## Findings

Kein Befund hält `main` auf. F-1 und F-2 gehören erledigt, bevor der genannte Slice nach `next/` geht.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, vor `next/` von slice-541 | G-2 ist so nicht erfüllbar und deckt den wirklichen Weg nicht ab. `TargetSession` ist ein öffentlicher Typ in `blf-provisioning-api` und nimmt `secrets` zu einer Bindung entgegen. Umgekehrt liegt die Stelle, an der der Test und später slice-660 eine Quelle binden, in `blf-provisioning`; dieses Modul prüft weder G-2 noch der Signaturstand. „Intern gebunden“ kann nicht `internal` heißen, weil `blf-testing` und `open-iam-provisioning` andere Module sind. slice-660 nennt das Binden der Quelle von `iam` nicht als Änderung. | SPEC-678 Nr. 1; SPEC-532 Nr. 2 | slice-541 §3 · „Schreibgrenze und Übergang“, G-2; slice-660 §3 · Dateitabelle | ja, am Text | Schutz prüft den falschen Gegenstand |
| F-2 | MEDIUM, vor `next/` von slice-660 | U-9 sagt mehr zu, als es misst. Zugesagt ist, dass kein Zustandsübergang mehr in `open-iam-provisioning` liegt; gemessen werden zwei Dateien. `OrderWriter.eraseSource` setzt `DISCARDED` selbst, ohne `OrderStateMachine`, und `DesiredStateRecorder` legt Aufträge an und verwirft überholte. Der Plan nennt beide Dateien nicht und sagt nicht, was davon bleibt. | SPEC-674 Nr. 2, SPEC-125 e) | slice-660 §3 · U-9 | ja, `OrderWriter.kt` und `DesiredStateRecorder.kt` | Messung enger als die Zusage |
| F-3 | LOW | `PRV-CT-20` verlangt `BINDING_OVERLAP` auch gegen ein Ziel von `iam`. slice-541 führt den Fall ganz, obwohl dort noch keine Bindung von `iam` übertragen ist. U-7 belegt diesen Teil, nennt aber nur `PRV-CT-34`. | SPEC-682 | slice-660 §3 · U-7 | ja | Fallkennung fehlt |
| F-4 | LOW | slice-575 nennt in Dateitabelle und Startbedingung nur noch slice-660. Seine DoD ändert weiter §3 von slice-541, und auch dieser baut SPEC-676. Die Norm könnte sich damit während des Baus der Bibliothek ändern; vor dem Schnitt war das ausgeschlossen. | Maintainability | slice-575 §3 und §4 | ja | Verweis ersetzt statt ergänzt |
| F-5 | LOW | slice-541 lässt die Initialisierung bis slice-656 bei fehlendem Connector für jede Fachdomäne scheitern. Dafür gibt es keine Zelle, und der Stand „fehlt“ ist aus der Achse gestrichen. | Regel „Zusage ohne Prüfform“ | slice-541 §1 und §3 · Zustandsraum | ja | Übergangsverhalten ohne Fall |
| F-6 | LOW | SPEC-110 führt die „Provisionierungszustandsmaschine (SPEC-119 Nr. 3)“ noch als Aufgabe von `open-iam-provisioning`. Nach SPEC-674 Nr. 2 und SPEC-119 Nr. 3 setzt `blf-provisioning` sie um. Die beiden geprüften Commits haben die Zeile nicht berührt. | SPEC-674 Nr. 2 | `spec/specification.md` · SPEC-110, Zeile `open-iam-provisioning` | ja | Folgestelle nicht nachgezogen |

## Wortlaut zu den Befunden

**F-1**, slice-541 §3: Im Absatz „Schreibgrenze und Übergang“ ersetzt der folgende Text den Satz „`blf-provisioning`
baut eine `TargetSession` allein aus einer intern gebundenen Quelle, und das Modul liefert keine.“:

> `blf-provisioning` baut eine `TargetSession` allein aus einer gebundenen Quelle, und das Modul liefert keine. Die
> Quelle wird an genau einer Stelle je Fachdomäne gebunden; außerhalb von Tests verwendet diese Stelle allein
> `open-iam-provisioning` ab slice-660, und nur für `iam`.

G-2 lautet dann:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| G-2 | V, `make port-signaturen-check` und `make architecture-check` | Kein Port in `blf-api` und `blf-provisioning-api` nimmt je Bindung außer `iam` Zugangsdaten entgegen; `TargetSession` baut allein `blf-provisioning`. Die Stelle zum Binden der Quelle verwendet keine Hauptquelle außerhalb von `blf-provisioning` | Port nimmt eine `SecretRef` je Bindung an; Hauptquelle eines anderen Moduls bindet eine Quelle |

slice-660 §3, neue Zeile der Dateitabelle:

| Datei | Art | Inhalt |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/`, `.a-check.yml` | update | Quelle der Zugangsdaten für `iam` aus der Zielbindung des Betreibers (`SPEC-678` Nr. 1) binden; G-2 lässt allein diese Verwendung zu |

slice-660 §2, Punkt „Bestand“, ergänzen: „G-1 bis G-3 aus slice-541 bleiben grün, G-2 mit der Ausnahme für `iam`.“

**F-2**, slice-660 §3, Erwartung von U-9:

> Übernahme, Prüfung, Schreibaufruf, Verifikation, Wiederholung und Quarantäne eines Auftrags liegen allein in
> `blf-provisioning`: `OrderStateMachine.kt` und die Ausführung in `OrderProcessor.kt` sind gelöscht, `git grep` findet
> keine Verwendung. In `open-iam-provisioning` findet die Suche nach jeder Zuweisung eines Auftragszustands allein die
> Anlage in `PENDING`, das Verwerfen beim Löschen des Quellobjekts (`SPEC-125` e)) und die Abbildung des `OrderStore`;
> das Verwerfen überholter Aufträge läuft über die Bibliothek. §7 nennt jede Fundstelle.

Rote Mutation zusätzlich: „`DesiredStateRecorder` verwirft überholte Aufträge weiter selbst“. Die Dateitabelle nennt
`OrderWriter.kt` und `DesiredStateRecorder.kt` in der Zeile zu `OrderProcessor.kt`. Kommt der Architect mit Frage 1 zu
einer anderen Grenze, gilt seine.

**F-3**, U-7: „I, `PRV-CT-20`, `PRV-CT-34`“. In slice-541 §3 beim Vertragsfallträger ergänzen: „`PRV-CT-20` ohne den
Teil gegen ein Ziel von `iam` (slice-660, U-7)“.

**F-4**, slice-575: Die Zeile der Dateitabelle nennt slice-541 §3 und slice-660 §3 mit „Zellen zu `SPEC-676` Nr. 1 f)
an Bibliothek und IAM-Anschluss“. Die Startbedingung beginnt: „slice-541 und slice-660 liegen nicht in `in-progress/`“.

**F-5**, slice-541 §3, Achse „Umsetzung des Connectors in der Instanz“ um „fehlt“ ergänzen, dazu die Zelle:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Fehlende Umsetzung bis slice-656 | B, Übergangsfall ohne Kennung | Initialisierung mit einer `ACTIVE`-Bindung ohne Umsetzung scheitert mit `PORT_NOT_CONFIGURED`; kein Auftrag läuft. slice-656 ersetzt den Fall durch `PRV-CT-72` | Initialisierung übergeht die fehlende Umsetzung |

**F-6**, SPEC-110: „Zielkonfiguration (SPEC-453) und Provisionierungszustandsmaschine (SPEC-119 Nr. 3)“ wird
„Zielkonfiguration (SPEC-453), Aufträge der Fachdomäne `iam` über die Zustandsmaschine von `blf-provisioning` (SPEC-674
Nr. 2)“.

## Antworten auf die Fragen

1. **Verlust:** keiner gefunden. 243 der 290 alten Zeilen stehen wortgleich genau einmal in den neuen Plänen. 16 kommen
   mehrfach vor: Tabellenköpfe und Zeilen, die mehrere Pläne brauchen, etwa Signaturstand und Abdeckungsmatrix. 31 sind
   geändert: aufgeteilt, ergänzt oder umbenannt. Jede Kennung `PRV-CT`, `PTC-CT` und `Z` des alten Plans kommt weiter
   vor. Die zwölf getrennten Zellen sind `PRV-CT-42`, `44`, `48`, `58`, `60`, `62`, die Zeile zu SPEC-677 Nr. 2 d) und
   e) (1), Z-22, Z-23, Z-26, Z-30 und `PRV-CT-32` (Bericht in slice-656); beide Hälften ergeben je die alte Zusage. Die
   Einplanungsbedingungen zu `DISABLE`, Löschumfang und Prüfung von Z-28 bis Z-30 stehen in slice-541. Die zum Umfang
   ist durch den Schnitt erfüllt, slice-654 liegt in `done/`.
2. **Reihenfolge:** trägt. Ich habe keinen Teil gefunden, der für Bau oder Nachweis etwas Späteres braucht. Teilfälle
   mit Bericht, Zuordnung oder Ablösung liegen jeweils im späteren Teil, die Berichtsfälle von `iam` nach dem Umzug.
3. **Übergang:** Beide Umsetzungen verwalten nie dasselbe Ziel. Bis slice-660 hält G-4 die Bibliothek
   aus jeder Komposition des Repositories mit `iam` heraus, danach sieht die Überschneidungsprüfung die Ziele von `iam`.
   Dass bis slice-657 keine andere Fachdomäne schreibt, belegen G-1 und U-1 für eine Komposition ohne Quelle; dass
   niemand eine bindet, hält G-2 erst mit F-1. Das vollständige Entfernen belegen U-1 bis U-9 noch nicht, siehe F-2.
4. **Ersatz und Entfernen eines Ziels von `iam` in slice-660:** richtig. Ab der ersten Übertragung kann der Betreiber
   ein Ziel ersetzen oder entfernen. Läge SPEC-674 Nr. 4 b) erst in slice-659, zeigten Aufträge und Schreibsperren bis
   dahin auf eine entfernte Bindung. `retireBinding` und `replaces` gibt es vor slice-659 nicht; ihre Abweisung gehört
   dorthin.
5. **Verweise und Startbedingungen:** richtig umgestellt, bis auf slice-575 (F-4). Die verbliebenen Verweise auf
   slice-541 in slice-535, slice-540, slice-577 und slice-578 meinen die Bibliothek und stimmen.
6. **Nachschau und Spezifikation:** F-1 bis F-4 und F-6 stehen am neuen Ort: F-1 in slice-658 und slice-659, F-2 in
   slice-658, F-3 in slice-657, F-4 in slice-541, F-6 in slice-659. `d2d7b9e4c` und `74e9df23f` ziehen nur nach, was
   SPEC-674 Nr. 1 und Nr. 4 festlegen.
   [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) verlangt den Signaturstand von
   `blf-provisioning-api`, `ARCH-NEG-38` und `ARCH-NEG-39` ausdrücklich.
   [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) nennt die damals zwei
   Port-Module; Verfahren, Form und Prüfung bleiben. Keine der beiden steht entgegen.

## Die drei Lücken des Planners

| Lücke | Ergebnis |
|---|---|
| Kein Gate gegen eine zweite Zustandsmaschine | **Bestätigt.** `ARCH-NEG-38` und `ARCH-NEG-39` prüfen allein Abhängigkeiten der Bibliothek und des Kerns. SPEC-674 Nr. 2 hat für „bearbeitet Aufträge nicht selbst“ keine bleibende Prüfform. |
| Alte Instanzen vor der ersten Initialisierung beenden | **Bestätigt.** SPEC-674 Nr. 4 e) und SPEC-675 Nr. 3 c) verlangen es für den Wechsel der Version. Nr. 4 d) sagt es für den ersten Übergang nicht, und die Prüfung je Schreibaufruf schützt dort nicht, weil die alte Instanz sie nicht kennt. |
| Überschneidung mit einer anderen Fachdomäne beim Upgrade | **Teilweise bestätigt.** Für die Bindung von `iam` ist die Antwort da: Nr. 4 d) überträgt „nach b)“, und b) macht sie `BLOCKED`. Offen ist, ob „die betroffenen Bindungen“ in d) auch die schon freigegebene andere meint; `PRV-CT-27` prüft es nicht. |

Alle drei stehen als Bedingung vor `next/` von slice-660 richtig; slice-541 hängt an keiner.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Vertragsfälle `PRV-CT-01` bis `PRV-CT-39` in slice-541 | geprüft; außer F-3 und dem nach slice-656 gelegten Bericht braucht keiner einen späteren Teil |
| Bezug zum Lastenheft | geprüft; a) bis k) in slice-541, l) und [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) in slice-660 |
| Release vor slice-659 | geprüft; in den Plänen, `wave-016` und der Zeile zu `wave-008-release` ausgeschlossen |
| Parallele Slices an `open-iam-provisioning` | geprüft; Startbedingungen der Teile 2 bis 6 schließen sie aus |
| Decken-Regel in Spezifikation und Sicht | geprüft; kein neuer Verweis auf ADR, Slice oder Welle in den zwei Commits |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Schutz prüft den falschen Gegenstand · Messung enger als die Zusage · Fallkennung
fehlt · Verweis ersetzt statt ergänzt · Übergangsverhalten ohne Fall · Folgestelle nicht nachgezogen

## Verdikt

**Reif für `main`: ja.** Der Schnitt verliert nichts, und die Reihenfolge trägt. F-1 gehört vor `next/` von slice-541
erledigt, F-2 vor `next/` von slice-660. F-3 bis F-6 kann der Verfasser mitnehmen. Bei Übernahme des Wortlauts verlange
ich keine weitere Nachschau.
