# Verifikation von slice-740 am 29.12.2026

**Ergebnis.** Zwei offene Abnahmebefunde. Die Nacharbeit betrifft die Aussagekraft von M1 und die Zuordnung
der Durchstiche zu den Abnahmekriterien. Aus diesen Befunden folgt keine Änderung des Produktverhaltens.

Grundlage war der saubere Arbeitsbaum auf dem Zweig `slice-740` nach „Fallübersicht umbrechen und Nachweise
der Korrekturen aktualisieren“, ab dem gemeinsamen Stand `41cce2bb7` auf main. Gelesen wurden Plan und DoD,
Erstbericht und Nachschau, die Übergaben zu Bau und Korrekturen, die Testkörper und ihre Gegenproben sowie der
Produktdiff. Maßgeblich sind
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
c) und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).

## Offene Abnahmebefunde

**V-1 · M1 lässt einen Teil des festgeschriebenen Zustands ungeprüft.** §3 verlangt für jeden Versuch auf A
unveränderten `cursor` und unveränderte Tresoreinträge. `PseudonymRekeyDurchstichTest` vergleicht in
„fehlende Schlüssel zählen …“ je Versuch `pin()` mit der erwarteten Sicht. `PseudonymizationRunView` enthält den
Cursor der Gruppe gar nicht. `attempts()` liest allein den Versuchszähler. Der Vergleich am Tresor liest allein
den Eintrag von `first`, dort Siegelbytes, Referenzzahl und Suchschlüsselkennungen. Auch die Anlage während
der Einführung hat einen eigenen Eintrag für `pin`. Der abschließende Vergleich prüft `COMPLETED` und
einen bisherigen Suchschlüssel. Ein vorgerückter Cursor mit übersprungenen Objekten kann so unentdeckt bleiben.
Die rote Cursorprobe C3 trifft nur den Verlust der Lease bei der zweiten Gruppe.

Die Nacharbeit muss für beide Zwecke den Cursor der Laufzeile und den vollständigen Tresorstand des Mandanten
gegen den Ausgang vor den Versuchen vergleichen. `ProtectedValuesFixture.rows()` liest auch die Tabellen im
Schema `blf_vault`. Maßgeblich sind alle Versuche bis zur Quarantäne und die vollständige Verarbeitung nach
Wiederaufnahme auf B. Gegenproben sollen einen vorgezogenen Cursor und eine Abweichung am zweiten Eintrag
jeweils am betroffenen Vergleich aufdecken. Klasse „Zusage weiter als Testorakel“.

**V-2 · Die Zuordnung zu [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
geht über die geprüften Teile hinaus.** §2 verlangt Kennung, Kriterium und
Teil. Nach [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f)
und Nr. 5 muss die Zuordnung am einzelnen Fall stimmen. Die Fallliste zeigt in `PseudonymRekeyDurchstichTest`
folgende Unterschiede.

- C1 bindet eine Anlage und eine Gruppe in beiden Reihenfolgen. Der Tag behauptet die gleichzeitige Anlage
  zweier Objekte unter verschiedenen aktiven Schlüsseln. Erst C9 führt zwei solche Anlagen aus.
- C9 prüft diese Gleichzeitigkeit vor dem Lauf. Bei `RUNNING` legt eine Instanz mit dem früheren aktiven
  MAC-Schlüssel den bereits bekannten Klartext an. Der Tag lässt den Unterschied offen. Die gleichzeitig
  angelegten neuen Werte während des Laufs aus dem Lastenheft brauchen einen genauen Beleg oder eine
  ausdrückliche Zuordnung des Restes. Für die Gleichheitsregel in PSEUDO-E2E-014 trägt slice-636 den Rest.
- Der eigene C10-Fall zum fehlenden MAC-Schlüssel bei einem Wechsel der Siegelzeile nennt PSEUDO-E2E-014
  und SPEC-241. Der Bezug zum Negative-Kriterium am Fall fehlt.
- C11 prüft die Stände der Läufe und die Rückführung nach der Vernichtung. Die Anlagen und Löschungen
  während und nach dem Wechsel aus dem Boundary-Kriterium sind darin nur teilweise enthalten. Den weiteren
  Ablauf von PSEUDO-E2E-017 trägt nach §1 slice-463. C19 prüft einen Restore mit bereits verlorenem Schlüssel.
  Das ist ein anderer Ausgang als die gelingende Rückführung aller vorhandenen Objekte nach geordnetem Wechsel.

Tags und KDoc auf die tatsächlichen Teile begrenzen, den verbleibenden Umfang mit Träger benennen und die
Zuordnung in §3 sowie die Matrix nachziehen. Klasse „Teilnachweis als vollständiges Kriterium“.

## Plan, Entscheidungen und Umsetzung

- **Umstellung.** C1 bis C5 und C16 bis C18 passen zum Gruppenpfad in `RekeyVault.migrate` und
  `migrateEntry`. Je Gruppe werden alle Versionen gelesen und gemeinsame Token innerhalb dieser Gruppe einmal
  bearbeitet. C3 prüft an den ersten beiden Objekten drei Umsiegelungen, bei Übernahme den Fortschritt 2, 4, 5
  und anschließend dieselben Versionen. C4 zählt O1 und O3 als unlesbar, O2 und O3 als geöffnet. C5 belegt
  Rollback und Wiederholung. C18 prüft nach der Reparatur durch Objekt 4 die Rückführung von Objekt 1.
  Die Bindung über `getForUpdate` und der Erhalt unbekannter Suchschlüssel entsprechen
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md).
- **Versuche, Fortschritt und Audit.** `PseudonymizationGroups` trennt Übernahme, Zählung und Gruppe.
  Die Gruppe schreibt Fortschritt und Ende mit Versionsvergleich. `RunEvents.worker` verwendet für
  `MIGRATION` den seit Start oder Wiederaufnahme fortgeschriebenen Zähler `opened_count`. C6, C6a, C7,
  C12 bis C15, C20 und M2 belegen Rückgabe, Abbruch, Zähler und letzten Fehlercode nach SPEC-239 Nr. 7,
  SPEC-241 Nr. 2 und SPEC-486 Nr. 1 b). Bei M1 gilt V-1. Die Transaktionsführung entspricht
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- **Betrieb.** Dieselbe Basiskomposition bindet den Tresor für Mutation und Worker. C8 bis C11, C19 und
  C21 verwenden PostgreSQL. Die Auswahl erfolgt über `findByAttribute`, die Rückführung über den Port mit
  Antrag, Freigabe und Ausführung. Zur Reichweite der Abnahmekriterien gilt V-2.
  Die Trennung von Objektzustand und Tresor entspricht ARC-061 und
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md).
- **Umfang.** Die Grenzen der Vorgänger slice-280 und slice-739 zur Ausführung des Tresorlaufs entfallen.
  Der Teil Anlage bei fehlendem Schlüssel ist in slice-317 belegt. Die Folge mit 501 Objekten und den
  Rückführungen zu allen Zeitpunkten liegt bei slice-795, die übrigen Teile des Restore bei slice-707.
  REST und die Szenarien PSEUDO-E2E-017 und -021 sind ausgenommen. Der Diff deckt die geplanten Module,
  die Nachrüstung, die API-Ergänzung, Testkit, Referenzanwendung, Prozessform, Dokumentation und Sensoren ab.
  Die Anleitung nennt den Richtwert, die Vernichtungsbedingungen und die Folgen für Token und Eindeutigkeit.

## Laufbelege und Übergabe

Mein Lauf von `make stempel-check port-signaturen-check` endete mit Exit 0. Keine Integrations- oder
Generatoreinheit ohne gültigen Stempel. Alle fünf Hashes stimmen mit dem übergebenen Integrationslauf überein.
Der Signaturdiff ergänzt nur `AuditPseudonymizationRun.unreadable`. Der Arbeitsbaum blieb sauber.

Die übergebenen Ausgaben belegen `make test`, 626 bestandene Vertragsfälle, die drei frisch ausgeführten
Integrationseinheiten und zwei übernommene DDL-Einheiten. `make spec-abdeckung` meldete 4.688 Fälle mit
Kennung, 578 Festlegungen ohne Nachweis und 0 Befunde. Die Matrix liegt im geprüften Stand. Nach dem
Zeilenumbruch endete `make umzugsbilanz gates` mit Exit 0, einem zugeordneten Umzug, 3.956 geprüften Formen
je JDK und keinem Modul unter der Untergrenze. Formale Tag-Prüfung und inhaltliche Zuordnung sind getrennt.

Die Patches und roten JUnit-Ausgaben wurden den Zellen einschließlich der Teilproben zur Auswahl in C8,
C10 und M1 zugeordnet. Für C18 und C20 zählen die korrigierten Proben zum abweichenden Token und zum
Zwischenstand 2 statt 1. Die Nachschau zu F-1 und F-2 ist durch die fünf unterdrückten Unterbrechungen
und die falsche Bindung der Zusatzdaten auf beiden JDKs belegt. Die Einzelmessung an 10.001 Objekten ohne
Wert nennt rund 42 ms für die Zählung und 141 ms für den Aufruf einschließlich der ersten Gruppe.
Viele Versionen und mehrere fällige Aufträge bleiben ungemessen.

Der zusätzliche Embedded-Lauf des Implementers vor dem Review weist 424 bestandene Fälle bei Exit 0 aus.
Er liegt vor der Korrektur des Gruppenabbruchs. Die Verifikation hat keine E2E-Targets ausgeführt.
Nach der Nacharbeit folgen Nachschau und Nachverifikation. Für die Closure bleiben die sequenziellen
E2E-Läufe auf dem Lieferstand, die Ablage der Berichte, §7 mit Lerneintrag, Register- und Risikoausgängen
sowie die Prüfung der Paarungen an der Wellen-Closure.
