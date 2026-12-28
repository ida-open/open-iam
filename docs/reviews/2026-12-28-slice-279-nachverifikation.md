# Nachverifikation von slice-279

Stand `887b4e7e8` gegen `fc55cb9de` auf main. Seit der [Verifikation](2026-12-28-slice-279-verifikation.md)
ändern sich drei Testdateien, die Matrix und die Teststempel. Die Prüfung umfasst beide offenen Befunde
und die zugehörigen Zustands-, Audit- und Migrationsprüfungen.

## V-1 geschlossen

`ReidentificationPostgresTest` prüft nach beiden Antworten und dem Lesen von `USED` die Zahl der erfolgreichen
Ausführungen. `ProzessPseudonymFixture.executions` grenzt die SQL-Zählung auf Mandant, Freigabe, Aktion,
Phase und Ausgang ein. Die Ablehnung mit derselben Phase erhöht den Zähler nicht. Der Fall nach dem
Tresorausfall prüft dieselbe Zusage im seriellen Weg. Die Verdoppelung des Erfolgsereignisses färbt genau diese
zwei Fälle in `279-red-audit.log` rot, an den Zählungen in Zeile 51 und 85. Die Kontrolle besteht in allen vier Fällen.

## V-2 geschlossen

| Zelle | Änderung in der Wegwerfkopie | Beobachteter Ausfall |
|---|---|---|
| G5 | Schreiben ohne Bedingung auf dem Vorgängerstatus | Die zweite Änderung mit altem Stand in `PseudonymWriteFormsTest` bleibt ohne den erwarteten Konflikt. Auf JDK 21 und 25 je ein Fehler in 95 Fällen laut `279-red-status.log`. |
| G13 | Hinweg nach dem Rückweg durch `SELECT 1` ersetzt | Alle vier Abläufe in `ReidentificationPostgresTest` scheitern bei der Anforderung laut `279-red-migration.log`. |
| G13 | Freigabetabelle beim Löschen übergangen | `NeutralesUpgradeIntegrationTest` scheitert an der Löschprüfung in Zeile 197, ein Fehler in 47 Fällen laut `279-red-erase.log`. |
| G13 | Modulnachweis nicht fortgeschrieben | H10 in `ModultabellenNachweisIntegrationTest` scheitert am Manifest in Zeile 447 laut `279-red-manifest.log`. |

Die simulierte veraltete Zeile prüft die Schreibbedingung unabhängig von der vorgelagerten Sperre.
Das tatsächliche Rennen prüft die einmalige Ausgabe und den protokollierten Erfolg. Vor der ersten Anforderung
führt der Aufbau das Rückwärts- und Vorwärtsskript aus. Der vollständige Ablauf nach dem Wiederaufbau,
die Trennung beim Mandantenlöschen und die Zuordnung zum Sicherheitsmodul haben getrennte Prüfpunkte.
Die übrigen Matrixfälle und die Grenzen der Vorgänger aus dem Erstbericht bleiben getragen.

## Sensoren und Übergabe

- Der vollständige PostgreSQL-Lauf in `279-green-postgres.log` liefert denselben Stempel wie
  `279-vfinal.log`. Die XML-Berichte weisen 12 und 35 Fälle ohne Fehler oder Auslassung aus.
- `279-vfinal.log` nennt 602 bestandene Vertragsfälle und je JDK 3.955 geprüfte Formen ohne Befund.
  Der ungefilterte Lauf in `279-vfull.log` endet nach 21 Minuten und vier Sekunden erfolgreich.
  Die Closure prüft beide E2E-Ziele auf dem Lieferstand.
- Die eigene Stempelprüfung bestätigt die Integrations- und Generatoreinheiten.

**V-1 und V-2 sind geschlossen.** Übergabe an die unabhängige Validierung.
