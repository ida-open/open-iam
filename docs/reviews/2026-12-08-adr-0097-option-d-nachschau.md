# Unabhängige Nachschau ADR-0097 und Startgrenze für Slice 270

Lokaler Proposed-Text auf Basis `4c8d30cba` , GitHub-Status am 2026-12-08, keine produktiven Änderungen und keine
Läufe.

## Ergebnis

**Die Betreiberwahl für D ist annehmbar.** Beide upstream Issues sind tatsächlich offen.
[#93](https://github.com/pt9912/d-migrate/issues/93) deckt neutrale Gleichheit/exakte Eindeutigkeit
für lange Werte ab. [#94](https://github.com/pt9912/d-migrate/issues/94) deckt die als JSON-String
werttreue und revisionsgebundene Typmigration ab. Sie sind Implementierungsabhängigkeiten der
angenommenen Architekturentscheidung. Die isolierte PostgreSQL-Probe und der aktuelle Toolstand
tragen kein Urteil über den späteren vollständigen Migrationspfad.

**Ein Satz vor der Annahme präzisieren.** Mit „PostgreSQL-Ausdrücke … liegen beim jeweiligen
Zieldialekt“ und „die vollständige PostgreSQL-DDL“ ist in
[ADR-0097](../plan/adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md) die Zuständigkeit für die zwei
neuen Regeln und ihre kombinierte DDL gemeint. Diesen Umfang ausdrücklich neben der bestehenden
Adapter-CHECK-Ausgabe aus [ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) und den
weiterhin im Adapter verantworteten Laufzeitabfragen
benennen. Damit präzisiert 0097 die in 0096 vorgesehene Entscheidung zu einer zusätzlichen
fachlichen Regel. Eine Ablösung wird erst bei tatsächlicher Änderung einer Accepted-Zusage
notwendig, etwa falls die Upstream-Syntax eine inkompatible Änderung des gebundenen Formats
verlangt. Bis dahin weder unbekannte endgültige Syntax noch ein neues Format in der ADR festschreiben.

Den Entscheidungseintrag und den Index synchron auf Accepted setzen und in der Geschichte den
Betreiberentscheid, diese Nachschau und den noch fehlenden Release-Nachweis trennen. Der verlinkte
R3-Bericht über den anderen Umsetzungsweg taugt für die physische Machbarkeit, nicht als Review
der Option D. `make durchstich` existiert. Seine drei Zeilen unter Fitness Function sind für
0097 Soll bis zum First-Pass mit dem neuen Pin.

## Formale Startgrenze

270 bleibt in `open/`, solange es keinen gemeinsamen veröffentlichten, revisions- und
digestgebundenen Nachweis beider Fähigkeiten gibt. Eine Issue-Schließung oder die native
PostgreSQL-Probe allein erfüllt das nicht. Die 1.17.0-Fälle zeigen am Gegenteil die bestehende
Grenze: EXCLUDE ist im Zieldialekt als GiST festgelegt und der vorhandene SQL-Overlay-Mechanismus
verwirft die getestete Textüberführung. Der gepinnte aktuelle Durchstich verwendet 1.17.0.

Vor produktiver Nutzung sind aus dem tatsächlichen Release die neutrale Schema-/Übergangsform,
der gleiche Katalog aus generate und migrate, die echte Katalog-/Altwert-Grenze sowie die
Werkzeug-Pin-Prüfungen zu belegen. Als Laufzeitvertrag muss der Adapter denselben Wertvergleich
und den indexierbaren Zugriff der emittierten Regel verwenden können. Analyse und Vorbereitung
bleiben möglich, ohne einen Start oder einen Release-Stand zu behaupten. Bleibt 270 Wave 003
zugeordnet, bleibt sein Nachweis W003-Closure-Bedingung. Eine spätere Neuplanung bräuchte
einen eigenen sichtbaren Beschluss.
