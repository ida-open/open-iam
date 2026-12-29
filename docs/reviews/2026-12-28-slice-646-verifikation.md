# Verifikation von slice-646

Rolle Verifier, Codex, 2026-12-28. Geprüft sind der Plan §1 bis §8, der Diff ab dem
gemeinsamen Stand mit main, der [Code-Review](2026-12-28-slice-646.md) und die Laufprotokolle.
Maßgeblich sind SPEC-460 Nr. 10, SPEC-461 Nr. 2 bis 4, SPEC-466 und
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md).

## Lieferpunkte und Planabgleich

Die Berechnung ist korrektheitskritisch. Die Validierung schützt die Integrität der
Schreibvorgänge. Eine zugelassene ungültige Änderung beträfe auch Version und Outbox.

- F1 und F2 erfüllen den ersten Teil von REG-E2E-005. Bei fehlendem Familiennamen weist
  die Validierung ab und der Prozess schreibt „nein“. Der Ersatz a führt zur Abweisung
  und zu „ja“, b zur Annahme und zu „nein“. Ein einziger erlaubter Versuch und der
  abgeschlossene Prozess sichern das Ergebnis ab.
- F3 erfüllt den übrigen Teil. Der Test liest den gesetzten Wert vor dem Entfernen der
  Beziehung und danach das leere Ergebnis, den Ersatz oder das leere Ergebnis des strikten
  Ausdrucks mit fehlendem Wert im ungewählten Zweig.
- F4 und F5 prüfen die Folge der Ablehnungen und den Bestand außerhalb des Audits am Objekt
  und an der Beziehung. F7 prüft Fehlercode, Paket und Regel sowie den Bestand nach Übergabe
  einer Validierung auf dem verwalteten Rollentyp. Damit ist der zugesagte Teil von REG-E2E-006
  erfüllt. F6 bleibt bei slice-460. Das Entfernen der Beziehung in F3 lässt das Ziel bestehen.

Der Diff entspricht §3 einschließlich der Satztabelle. Hinzu kommen die Planfortschreibung,
der Reviewbericht und die Teststempel. Der Hauptcode und die gemeinsame Testvorrichtung
bleiben außerhalb des Diffs. Die Szenarien von slice-645 und der verteilte Lauf von slice-512
sind abgegrenzt. Beide Lieferpunkte halten die Grenzen aus §1 ein.

## Sensoren und Gegenproben

Die Protokolle der isolierten Läufe mit jeweils neun Fällen zeigen folgende Ausfälle.
Die gruppierten Änderungen belegen jeweils den Bruch der Gruppe.

| Probe | Änderung und betroffene Fälle |
|---|---|
| A | Fehlende Bedingung als falsch, abweichende Entscheidung, gelockerte strikte Auswertung und zugelassene Rolle treffen F1, F2, F3 und F7. Die verkürzte Liste trifft F4. |
| B | Veränderte Ersatzwertwahl trifft F1 bis F3. Die umgekehrte Prüfung am Relationsweg trifft den Bestandsfall F5. |
| C | Der letzte vorhandene Ersatzwert trifft den Pfadfall F3 schon beim Ausgangswert. |
| D | Die absteigende Regelreihenfolge trifft den Bestandsfall F4. |
| E | Das Herausfiltern der Löschwerte beim Schreiben lässt in F3 den alten Wert stehen. |

Die Matrix führt drei und zwei markierte Methoden. Die Tags entsprechen den geprüften
Teilen der Szenarien nach
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
Das Gate-Protokoll bestätigt 53 von 53 übernommenen
Einheiten und die gültigen Stempel in `make stempel-check`. Es nennt keine ausstehende
Integrations- oder Generatoreinheit. Der Code-Review ist frei von Befunden.

## Übergabe

Beide Lieferpunkte bestätigt, keine Befunde. Der vollständige eingebettete Lauf des
Implementers meldet Erfolg. Die Closure ordnet die E2E-Nachweise nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) dem
Lieferstand zu und bestätigt `make gates` auf main. Sie ergänzt §7 mit Lerneintrag und
Registerausgang. §6 führt die Ziellöschung weiter offen bei slice-460.
Die drei Paarungen prüft die Wellen-Closure.
