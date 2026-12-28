# Validierung von slice-768

**Rolle** Validator · **Stand** `c9035f61d` · **Empfänger** Planner

**Bedarf.** Hängt ein Leserecht an einem berechneten Wert, muss der Betreiber auch nach einem langen
Ausfall der Nachrichtenzustellung darauf vertrauen können, dass die Neuberechnung das Recht entzieht.
Eine verspätete Nachricht darf die Arbeit weder verdoppeln noch einen überholten Prozess starten.
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

**Ergebnis.** Am Kern ist der Bedarf für E2E-042 erfüllt. Die [Testdaten](../../tests/e2e/E2E-042.json)
setzen die Uhr bei angehaltenem Consumer um einen Tag und eine Sekunde vor.
Nach dem Nachholen steht bei der Wertänderung `neu`, beim Entfernen der Relation fehlt der berechnete Wert.
Dieselbe zuvor erlaubte Leseanfrage ergibt jeweils `ACCESS_DENIED`. Das gilt auch nach dem Löschen
der Outbox-Zeile. Pro Ursache bleibt es bei einem Auftrag. Die verspätete Nachricht erhält
`CAUSES_MISSING` und startet keinen Prozess. Die rechtzeitige Zustellung startet genau einen.

Im JUnit-Bericht von `CatchupScenarioDurchstichTest` bestehen beide Fälle ohne Auslassung.
Die [Verifikation](2026-12-28-slice-768-verifikation.md) belegt die Gegenproben.
Die Leseberechtigung entfällt mit der Neuberechnung. Bis dahin gelingt die Leseprobe noch.

**Reichweite.** Der Lauf verwendet PostgreSQL und ein Broker-Double im Prozess der Referenzanwendung.
Den Vergleich mit der verteilten Anwendung nach
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)
trägt slice-512. Die persönliche Betreiberabnahme steht aus.
