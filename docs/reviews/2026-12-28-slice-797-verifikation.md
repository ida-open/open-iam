# Verifikation von slice-797

Stand `25910d7bb` gegen `69891ac48` auf main. Der [Erstbericht](2026-12-28-slice-797.md) und die
[Nachschau](2026-12-28-slice-797-nachschau.md) tragen F-1 bis F-6. Die Ergänzungen zum MAC-Wechsel und zum
gesperrten Mandanten habe ich gegen die Testkörper geprüft.

## Zusage und Lieferung

Die drei Lieferpunkte aus §2 stimmen mit §1, der Satztabelle und den Grenzen der Vorgänger überein.
Der Diff enthält neben der neuen Auswahl die gemeinsame Seitenbildung, die Typprüfung und die Umstellung des Testkits.
Die Vertragsprobe liegt im Verbraucher der Engine. Die Sollform ändert allein den Konstruktor der Basiskomposition.

1. **Auswahl.** `AttributeSelection.findByAttribute` prüft beide Korrelationen vor den Datenzugriffen.
   Die Rechteprüfung umfasst auch das Attribut bei lesbaren Nichttreffern, einschließlich eigener Policy.
   Erst danach folgen Version, Adressverwendung, Index und Eingaben nach SPEC-238 Nr. 3 c).
   `visiblePage` zählt lesbare Objekte. Der Cursor zeigt auf den letzten Treffer bei weiterer lesbarer Seite.
2. **Pseudonymisierte Werte.** Die Basiskomposition bindet die Gleichheitsformen über die lesbaren Schlüssel ein.
   Der Auswahlweg fordert `pseudonym.query` an. Das Audit schreibt je Aufruf Ausgang und bei Ablehnung den Grund
   vor der Rückgabe fest. Ein Schreibfehler verhindert die Antwort. Die Transaktionsgrenze entspricht
   [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
3. **Nachweis.** `AttributeContractTest` prüft `BLR-SC-11` und `BLR-SC-12` über die Auswahlkomponente.
   Die Basiskomposition trägt die PostgreSQL-Fälle. Die öffentliche Portbindung samt Initialisierungsfall,
   `validate` und `evaluate` samt der Auswertung von `change` verbleiben bei slice-304.
   Die Abhängigkeitsanalyse liegt bei slice-796.
   Weitere Objektportfälle gehören zu slice-798, REST und weitere Sucharten zu slice-512.
   Die Schlüsselprobe von slice-280 ist enthalten. Die Umstellung des Tresors bleibt bei slice-740.

## Gegenproben

Ich habe die Testkörper mit den Mutationsvorlagen, dem XML-Auszug `b797-report.tsv` und den Laufprotokollen
`b797-probe-mut` für U3, U4, P1, K3, X3 und X4 abgeglichen. Die Steuerung je Variante trennt die Prüfpunkte.

| Zellen | Beobachtete Unterscheidung |
|---|---|
| Q1, Q12 | Eine verspätete Prüfung, die Kontrolle nur einer Kennung, das Durchlassen falscher UUID-Formen und die Ausgabe der Kennungen fallen auf. |
| Q2, Q5, Q21 | Die Vertauschungen von Rechten, Version, Adressverwendung, Index und Eingabe kippen jeweils den erwarteten Code. Das Auslassen des Versionsaudits fällt separat auf. |
| Q3, Q4, Q19 | Fremdtyp, gespeicherte Form, Liste, geänderte Dezimalgleichheit, verlorener Sekundenbruchteil sowie verschobene Grenzen und Vorgabe treffen getrennte Prüfungen. |
| Q6, Q17 | Verdeckter letzter Treffer, falscher Cursor und fehlende Attributprüfung bei eigener und ausgelieferter Policy verletzen die Seiten- und Rechteproben. |
| Q7, Q8, Q13 | Fehlendes Suchrecht, falsche Treffer, die Beschränkung auf den aktiven Schlüssel und ein zusätzlicher Tresorschreibzugriff fallen auf. K3 belegt Widerruf und Kompromittierung getrennt. |
| Q9, Q10, Q11 | Ohne Audit, mit ausgegebenem Wert oder Form und bei übergangener Adressprüfung schlagen die Vergleiche an. |
| Q14 bis Q16 | Vorzeitige leere Antwort, ausgelassenes Folgeaudit und verschluckte Ablehnung führen zu Fehlern. |
| Q18, Q20 | Die falsche Mandantenzuordnung vor Transaktionsbeginn und ein zusätzliches Suchaudit bei gesperrtem oder unbekanntem Mandanten werden erkannt. |

Die reine Entfernung des SQL-Mandantenprädikats blieb in X3 grün. Q18 belegt die Isolation der gesamten Auswahl.
Die Kontrollfälle in X4 bestehen, die Umleitung in den anderen Mandanten in `Q18route` und die vorzeitige Antwort
in `Q14empty` scheitern gezielt. Daraus folgt kein eigener Wirksamkeitsnachweis für das einzelne SQL-Prädikat.

## Sensoren und Übergabe

- Gate-Beleg auf `1a4192092`, danach ausschließlich Teststempel. `b797-gates3.log` nennt 602 bestandene Vertragsfälle,
  je JDK 3.955 geprüfte Formen ohne Befund und die gültige Stempelprüfung.
- `b797-docs3.log` meldet 4.421 Fälle mit Kennung und null Befunde der Matrixprüfung. Die Fallliste führt die
  Auswahlproben und die Matrix ordnet den beiden Vertragskennungen je einen Fall zu.
- Eigenes `make stempel-check` auf `25910d7bb` mit Exit 0. Alle Integrations- und Generatoreinheiten sind gedeckt.

**Lieferpunkte bestätigt, keine offenen Verifikationsbefunde.** Übergabe an die Validierung.
Die Referenzanwendung löst beide E2E-Läufe gemäß SPEC-542 Anm. 10 an der Closure aus.
Der Planner trägt Stand, Exit, Messung der Laufzeit aus §6, Risikoausgänge, Register und Lerneintrag nach.
Die Wellen-Closure prüft die drei Paarungen.
