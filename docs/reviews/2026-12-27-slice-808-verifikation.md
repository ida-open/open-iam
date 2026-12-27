# Verifikation von slice-808

**Stand** `bb44e9b3d` auf `slice-808`. Seit `4da8199a0` ändern sich nur Stempel.
Geprüft an §1–3 des Plans, den dort verlinkten Anforderungen, SPEC-441 Nr. 7,
SPEC-222 Nr. 4 und [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
sowie [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

## Plan und Lieferpunkte

Die Prüfung der Installation liest beim Adapter alle Kennungen. Die drei Bereiche der Abfrage umfassen
kleinere, eigene und größere Kennungen. Der strikte Paarvergleich entscheidet auch an gleicher Position.
Die äußere Sortierung mit Limit liefert die gemeinsame Seite. Die Nachschau des Reviews bestätigt die
Korrektur von F-1. Gewöhnliches Lesen und Mandantenabfragen binden auch den Cursor an den Eigentümer.

| Zelle | Planabgleich und rote Probe |
|---|---|
| I1 | Der bisherige Filter verbarg die fremde Zeile am Ende. |
| I2 | Der Vergleich allein nach Position verlor Ereignisse derselben Position bei Seitengröße eins. |
| I3 | Die geänderte Kennung der mittleren Zeile muss zwischen beiden eigenen Ereignissen erscheinen. |
| I4 | Der bisherige Startwert übersprang die Positionen −1 und 0. Die Tests lesen beide Wege und Bereiche seitenweise. |
| I5 | Die Öffnung des gewöhnlichen Lesens und separat die Öffnung nur der Cursorsuche schlugen jeweils fehl. |
| I6 | Das Verwerfen der beschädigten Zeile verletzte die Prüfung von Kennung und Folgeseite. |
| I7 | Der aufgehobene Mandantenfilter ließ Daten des zweiten Mandanten sichtbar werden. |
| U1 | Ohne Eigentümerprüfung blieb die eigene Erfassung nach dem fremden Restore aus. |
| U2 | Frühes Filtern der ersten hundert fremden Zeilen verhinderte das Erkennen der vorhandenen Erfassung. |
| U3 | Bei einem fremden Kopf verletzt die Übernahme seiner Zeit den erwarteten Beginn der Lücke an der Epoche. |
| E1 | Beim Filter auf die eigene Installation wurde die Prüfung von Exit 1 in Zeile 166 rot. |

Beim Restore zählen die unveränderten Seiten für Fortschritt und Cursor.
Die Auswahl eigener lesbarer Ereignisse erfolgt vor der Auswertung von Kopfzeit und Restore-Kennung.
Die Grenzen aus §1 sind eingehalten. Die Tabelle und die Betreiberanleitung stimmen mit den Lieferpunkten überein.

## E1 und Sensorbelege

E1 legt in einer eigenen Datenbank hinter dem Prüfpunkt ein lesbares Ereignis an, ändert dessen
Installationskennung und setzt den Kopf auf das letzte eigene Ereignis zurück.
Der Betreiberlauf muss mit Exit 1 enden. Im Installationsbericht verlangt der Fall den Kettenbruch
an der Kennung des eingefügten Ereignisses. Die fremde Kennung darf nirgends in der Ausgabe stehen.

Das JUnit-XML des Betreibertests belegt E1 als bestanden.
Die roten Belege des Implementers zeigen I1 und I4 am Ausgangsstand, U1–U3 und E1 in der ersten Probe,
I2 und I5–I7 in der zweiten sowie die getrennte Cursormutation von I5 in der dritten.
Die separate Probe mit dem Filter auf die eigene Kennung zeigt den roten Fall I3 für die mittlere Zeile.
Die Implementer-Protokolle zeigen den erfolgreichen Gate-Lauf und fünf bestandene Integrationseinheiten
auf `4da8199a0`. Die neuen Fälle tragen Tags. Die erzeugte Abdeckung zählt 4324 Fälle mit Kennung
und null Befunde.

Auf `bb44e9b3d` liefen nacheinander `make e2e-embedded`, `make keycloak-e2e-embedded` und
`make stempel-check` mit jeweils Exit 0. Die drei Laufnachweise nennen denselben sauberen Stand und Exit 0.
Die Stempel sind gültig.

## Ergänzende Auswertung

`make e2e-report` endete auf `bb44e9b3d` mit Exit 2 vor der Auswertung.
Die vorgelagerte Erzeugung der Abdeckung aktualisierte die Statuszeilen von drei Integrationseinheiten auf PASS.
Die generierte Matrix liegt dem Implementer zur Übernahme vor.

In einer Wegwerfkopie desselben Commits mit den originalen Laufnachweisen und der erzeugten Fallliste lief
`make -o spec-abdeckung e2e-report` mit Exit 2 (Berichtsskript Exit 1).
Bei 63 Anforderungen fehlen 49 Szenarionachweise. Die Auswertung nennt 318 Fälle ohne Szenario
und zwei als unausgeführt geführte Fälle zur Auftragssperrfolge.
Gegenüber slice-807 kommt E1 mit technischer Kennung ohne Szenariokennung hinzu.
Die Closure verlangt beide E2E-Targets gemäß §2.

## Übergabe

Alle drei Lieferpunkte sind belegt. Zu erledigen bleiben die Übernahme der Statusmatrix und beider Berichte,
die Notiz mit Laufbelegen und Lerneintrag, der Registerabgleich und die Ausgänge der Risiken.
Die Prüfung der drei Paarungen liegt bei der Wellen-Closure.

