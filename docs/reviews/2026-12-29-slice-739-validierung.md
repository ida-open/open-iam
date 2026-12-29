# Validierung von slice-739 am 29.12.2026

**Rolle** Validator · **Empfänger** Planner · **Grundlage** [Verifikation](2026-12-29-slice-739-verifikation.md)

Nach der Vernichtung eines MAC-Schlüssels muss der Betreiber auch eine ältere Datenbankkopie bereinigen können.
Die Suche mit den übrigen Schlüsseln muss weiter funktionieren. Bei einer Störung braucht der Betrieb einen
erkennbaren Fehler und einen Weg, die Bereinigung fortzusetzen.
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)

## Nutzprobe

- In `PseudonymPurgeDurchstichTest` findet die frühere Suchform zunächst zwei Treffer. Nach der
  Bereinigung findet sie keinen mehr. Die Formen von `mac-2` bleiben vollständig und die Suche
  darüber liefert das erwartete Objekt. Die Auditprüfung meldet `OK`.
- Die Kopie vor der Vernichtung enthält Formen von `mac-1` und zunächst keinen Lauf. Der erste
  Abgleich erfasst zwei Läufe. Die Summe der entfernten Formen entspricht dem kopierten Bestand
  für diesen Schlüssel. Die Kopie ist danach davon frei. Die Quelle behält ihren Bestand.
- Fehlt die Wertformtabelle, sieht der Betrieb die Quarantäne und den Speicherfehler. Nach Übernahme
  und Freigabe endet derselbe Lauf mit `COMPLETED`. In `PseudonymizationRunPortTest` scheitert die
  Wiederholung nach Rechteentzug mit `ACCESS_DENIED` und hinterlässt eine auditierte Abweisung.

## Ergebnis für den Planner

Der Bedarf für die Bereinigung der MAC-Suchformen und ihre Wiederaufnahme ist erfüllt. Die
[Betriebsanleitung](../user/pseudonymisierung.md) begrenzt die Vernichtung auf Mandanten ohne
rückführbares Attribut. Die Tresorläufe warten auf ihre Ausführung. Ein Abschluss bezeichnet die
leere Gruppe zum Prüfzeitpunkt. Bereits offene Schreibvorgänge können danach noch Formen nachtragen.

Statische Prüfung der Fälle und Laufprotokolle während der exklusiven Paarmessung. Das Gate-Protokoll
nennt drei ungültige Stempel, der Integrationslauf meldet fünf Einheiten PASS. Der zusätzliche
Embedded-Lauf meldet BUILD SUCCESSFUL bei 1352,28 Sekunden Gesamtdauer. Die sequenziellen
E2E-Läufe der Closure stehen aus.
