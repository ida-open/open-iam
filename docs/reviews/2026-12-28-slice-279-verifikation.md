# Verifikation von slice-279

Stand `89319404f` gegen `249b6b048` auf main. Der [Erstbericht](2026-12-28-slice-279.md),
die [Nachschau](2026-12-28-slice-279-nachschau.md) und die [Integrationsprüfung](2026-12-28-slice-279-integration.md)
decken F-1 bis F-7 ab. Die Prüfung gegen die Zusage in §2 und die Matrix in §3 ergibt zwei offene Befunde.

## Zusage und Lieferung

1. Die Basiskomposition bindet die vier Operationen an `DefaultReidentification`. `GrantRights` trennt Anforderer,
   entscheidende Person und Rechte am Objekt. Die Prüfungen vor dem Zugriff auf den Tresor und die Bindung der
   Mandantenpolicy nach slice-073 tragen G1 bis G3 und G7. Der PostgreSQL-Fall mit zwei Konten derselben Person
   unterscheidet die Identität vom Principal.
   Das entspricht [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md).
2. G4, G6, G8 und G11 trennen die beiden Fristen, die Wiederholung der Befehle und die Rückgabe nach dem Commit.
   `GrantRecords.change` vergleicht den alten Status beim Schreiben. Die Antwort der Ausführung bleibt außerhalb
   des Ledgers. Die Transaktionsführung entspricht [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
   Für G5 und G13 gelten die Befunde unten.
3. Bei G9, G10, G12, G14, R1 und R2 unterscheiden die Kernfälle den Schlüsselstand beim Anbieter und im Bestand,
   das gelöschte Objekt, das geleerte oder neu belegte Attribut, die Typrechte und die Fehlerquelle. Im SQL-Fehlerfall
   bleibt die Zusage nach der Störung genehmigt. Die Ausgabe nach Behebung gelingt einmal.

Die drei Lieferpunkte wahren die Grenzen der Vorgänger 280 und 073. Die breite Szenarioprüfung und der Scanner
bleiben bei slice-168, die Läufe bei 739 und 740, die Auftragsbehandlung bei 664 und 665. Der Diff enthält zusätzlich
die Schemaressource, abgeleitete Stände, die Betriebsanleitung und den Abgleich der Konstruktorformen nach 073.

## Offene Befunde

- **V-1, G5, fehlendes Testorakel.** In `ReidentificationPostgresTest` vergleicht der Fall „zwei Transaktionen
  verbrauchen dieselbe Freigabe nur einmal“ die sortierten Antworten und den Zustand `USED`. Er zählt die
  erfolgreichen Ausführungsereignisse der betreffenden Freigabe nicht. Ein doppelter Auditeintrag bei gleichem
  Ergebnis und gleichem Zustand bliebe unbemerkt. Die serielle Unit-Probe in `GrantWorkflowTest` beobachtet ein
  anderes Aufrufmuster. Im Rennen für die konkrete Freigabe genau ein Ereignis mit Phase und Ausgang `EXECUTED`
  prüfen und die Verdoppelung gezielt rot belegen. Die Phase allein erfasst auch abgewiesene Aufrufe.
- **V-2, G5 und G13, fehlende Gegenbelege.** Der Implementer bestätigt die fehlenden isolierten Rotläufe.
  Für G5 die fehlende Zustandsbedingung beim Verbrauch prüfen. Die vorangehende Sperre kann eine fehlende
  Schreibbedingung verdecken. Für G13 Migration, Auslassung im Löschlauf und fehlende Fortschreibung des
  Modulnachweises getrennt gegen die zugehörigen Prüfungen halten. Die Datenbankfälle wurden positiv belegt.
  §3 verlangt zusätzlich den ursächlichen Fehler je Mutation. Die Nachprüfung muss die gesamte Klasse der
  Nachweislücken über die Matrix abgleichen, einschließlich früher Abbrüche in zusammengefassten Fällen.

## Belege

- Eigene Prüfung `make stempel-check` auf `89319404f` mit Exit 0. Die letzten Änderungen seit `f9a3c4898`
  betreffen nur Dokumentation. Das Protokoll `279-combined2.log` nennt 602 Vertragsfälle ohne Fehler,
  je JDK 3.955 Formen ohne Befund und die beiden übernommenen PostgreSQL-Einheiten.
- `279-combined.log` nennt 4.467 Fälle mit Kennung und null Formbefunde. Die Fallliste führt
  `ReidentificationPostgresTest` und `GrantLifetimeTest`. Die erste Probe vergleicht den gespeicherten
  Wert mit der einmaligen Antwort für den Happy-Fall der Pseudonymisierung,
  die zweite prüft eine Stunde Standard sowie beide
  Randwerte für SPEC-247. Beide Positionen stehen in der Matrix unter den Festlegungen mit Fällen.
- Die XML-Ergebnisse von `NeutralesUpgradeIntegrationTest` und `ModultabellenNachweisIntegrationTest`
  zeigen 12 und 35 Fälle ohne Fehler oder Auslassung. Der vorgelegte PostgreSQL-Bericht zur Rückführung
  enthält vier bestandene Fälle. Die Closure trägt beide E2E-Läufe mit Stand und Exit nach.
- Die roten Läufe in `279-probe1.log` bis `279-probe5.log` zeigen unter anderem den Verlust des
  Ablaufnachweises in decide, die Wiederholung, den Ausfall des Audits und die Schlüsselprüfung allein am
  gespeicherten Stand. Aus einem frühen Abbruch ergibt sich kein Nachweis für nachfolgende Behauptungen.

**Abschluss gesperrt.** Übergabe an den Implementer für V-1 und V-2 und anschließend zur unabhängigen Nachprüfung.
