# Verifikation von slice-290

**Prüfstand** `1c0316e84` auf `slice-290`. Nach `40bc52332` folgen allein Matrix und Stempel.
Geprüft an §1–3 des Plans, SPEC-043, SPEC-047, SPEC-173, SPEC-386 Nr. 4 f) und SPEC-460 Nr. 3 und 11,
SEC-05 (a) bis (f) und den im Slice verlinkten Architekturentscheidungen.

## Plan und gebaute Fälle

Der Diff reicht von der Konfiguration über die Katalogprüfung und Auswertung bis zu den gebauten Aufrufern.
Die Satztabelle deckt die drei Lieferpunkte. Die Grenzen aus §1 und die Ausnahmen des Plans sind eingehalten.
Der Bau der Laufzeitschnittstelle aus slice-304 und die Aufrufer aus slice-523 und slice-539 sind dort verortet.
Das Entscheidungsmodell folgt in slice-539. Die Behandlung von JVM-Fehlern liegt bei slice-567.
Für slice-512 dokumentiert der Teilbericht die Eingaben, Einstellungen und Ergebnisse der Basiskomposition.

Die Mutationsprotokolle des Implementers zeigen die folgenden Gegenproben.

| Zelle | Bestätigte Gegenprobe |
|---|---|
| G1 | Eigene Vorgaben je Weg. Vorlesen und Fehlermeldung der Neuberechnung sind getrennt geprüft. |
| G2 | Die vorgezogene Grenze verletzt die exakte Gleichheit. Die Überschreitung nennt die Grenze. |
| G3 | Die Katalogproben trennen aktiven Stand, Übergabe und Aktivierung nach der Senkung. |
| G4 | Gemeinsames Konto je Schritt. Das Rücksetzen allein der Eingabebytes wird erkannt. |
| G5 | Ein gemeinsames Konto beider Regeln verhindert die erwarteten beiden Ergebnisse. |
| G6 | Der Modellvergleich prüft die Wertgrenze und behält die Profiltiefe 32. |
| G7 | Die verkürzte Auswahl verletzt die Prüfung der Warnungen je Regel und Schritt. |
| G8 | Die begrenzte Rückwärtssuche lässt den erwarteten Auftrag ausfallen. |
| K1 und K2 | Der Starttest erfasst die fünf Vorgaben, die Übergabe und unzulässige Werte samt Parameternamen. |
| T1 | Die Uhr trennt die exakte Zeitgrenze von einer Nanosekunde darüber. |
| T2 und T3 | Die Tests prüfen Versuchszahl und fehlende Wirkung an Neuberechnung und Prozess. |
| T4 | Das Übergehen der Zeitüberschreitung in der Rechteprüfung fällt auf. |
| T5 | Das Einbeziehen der Lesezeit verletzt die Fälle zu Pfaden und Gleichheitsformen. |

Die Vorschau verwendet bei einem Budgetfehler den gespeicherten Wert.
Der Ladefall prüft Anzahl, größte Tiefe, Inhalt, Wiederholung und Neustart.
Die Nachschau bestätigt die Korrekturen von F-1 und F-2. Die rote Nachprobe belegt jeweils das betroffene
Testorakel. Die Eingabeprobe trifft den gemeinsamen Verbrauch beider Felder. Bei der Neuberechnung
prüft der Fall den gemeldeten Grenznamen.

## Basiskomposition

Vier Fälle tragen sechs Teilprüfungen. Der isolierte Ausgangslauf auf `a1afaa853` bestand.
Die erste Gegenprobe trifft S1 über ignorierte Einstellungen, S2 über die erhöhte Wertgrenze
und S6 über den ausgeschalteten Zyklenschutz.
Die zweite trifft S3 über ausgelassene Eingabebytes, S5 über die vorgezogene Schrittgrenze
und S6 über das Überspringen eines wiederholten Ziels. Die auf null gesetzte verstrichene Zeit trifft S4 in der
dritten Probe.
Bei S6 blieb die entfernte Tiefenzählung allein in der Auswertung grün.
Das Vorlesen zählt ebenfalls. Die Probe ohne beide Zählstellen wurde rot.

Die Betriebsanleitung nennt alle fünf Vorgaben und Bereiche, die Folgen einer Überschreitung,
die Wiederaufnahme nach Quarantäne, den gespeicherten Altwert und das Risiko ausbleibender Entzüge.
Der Teilbericht ordnet die sechs Ergebnisse den beiden Anforderungen aus §2 zu.
Die Tests tragen die technische Kennung zu SEC-05. Die vollständige Zuordnung zur Parität folgt mit slice-512.

## Laufbelege

Die Implementer-Protokolle zu `40bc52332` belegen `make test spec-abdeckung` und `make gates spec-abdeckung`
mit Exit 0. Die Matrix nennt 4349 Fälle mit Kennung und null Befunde.
SPEC-047 ist durch die Prüfung von Fehlercode und Grenznamen abgedeckt.
SPEC-173 ist durch die genaue Zeitgrenze und den erfolglosen Versuch ohne Rückschreiben abgedeckt.
Nach den beiden ungültigen Stempeln im Gate-Lauf erneuerte `make integration-test stempel-check`
die drei Integrationseinheiten. Beide DDL-Belege wurden übernommen. Alle fünf Einheiten bestanden.

## Eigene Läufe zur Abnahme

Die Änderungen der Referenzanwendung lösen nach SPEC-542 Anm. 10 Nr. 7 beide Targets aus.
Auf `1c0316e84` liefen nacheinander `make e2e-embedded` und `make keycloak-e2e-embedded` mit Exit 0.
Die drei Laufnachweise nennen diesen Commit, einen sauberen Arbeitsbaum und jeweils Exit 0.
Das JUnit-XML der Grenzprüfung zeigt vier ausgeführte Fälle ohne Fehler oder Auslassung.
Damit sind S1 bis S6 am Lieferstand bestätigt. `make stempel-check` endete mit Exit 0 und gültigen Stempeln.

`make e2e-report` endete mit Exit 2 vor der Auswertung. Die vorgelagerte Erzeugung der Matrix
aktualisierte drei Integrationszeilen auf PASS. Die geänderte Matrix liegt dem Implementer zur Übernahme vor.
In der isolierten Kopie desselben Commits mit den originalen Laufbelegen und der erzeugten Fallliste lief
`make -o spec-abdeckung e2e-report` mit Exit 2 (Berichtsskript Exit 1).
Bei 63 Anforderungen fehlen 49 Szenarionachweise. Die Auswertung nennt zwei Fälle der Auftragssperrfolge
als unausgeführt und 322 Fälle ohne Szenario. Zu letzteren gehören die vier Fälle mit der technischen Kennung
für SEC-05. Die Zuordnung zur vollständigen Vergleichsmatrix ist gemäß §2 an slice-512 übergeben.

## Übergabe

Alle drei Lieferpunkte sind belegt. Beide Befunde der ersten Prüfung sind geschlossen.
Für die Closure verbleiben die Übernahme der Statusmatrix und der Berichte, die Notiz mit Laufbelegen
und Lerneintrag, der Registerabgleich und die Risikoausgänge. Die drei Paarungen prüft die Wellen-Closure.
