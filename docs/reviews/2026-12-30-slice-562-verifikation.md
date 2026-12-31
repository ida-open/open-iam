# Verifikation von slice-562 am 2026-12-30

**Ergebnis.** Die drei Lieferpunkte des Speichervertrags sind bestätigt. Aus der Verifikation bleibt
kein Befund offen. Die Pflichten für den Lieferstand auf dem Hauptzweig folgen in der Closure.

**Prüfstand.** Eigener sauberer Klon des Zweigs `slice-562` nach „Planung zum Neuberechnungsauftrag
übernehmen“, Baum `2a1bdb3772f7d91938a0873cf6cc9167346e7585`. Gegen `3afd3c876` auf
`main` stimmt der vollständige Diff nach Pfad und Änderungsart mit den 187 Zeilen aus
`r4-gesamt.txt` überein. `git diff --check` blieb ohne Befund. Zum geprüften Umfang gehören
§§1 bis 7 des Plans, der Erstbericht und die vier Nachschauen zu F-1 bis F-11.

## Lieferung und Entscheidungen

Geprüft an [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m),
SPEC-402 Nr. 7, SPEC-441 Nr. 4 g) und Nr. 9, SPEC-457 Nr. 5 a) und SPEC-994 Nr. 1, 2, 6, 7 und 11.
[ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 6 und 7
und [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6
tragen die Entscheidungen zur Bestätigung und zum unbestimmten Wert.

1. **Bestätigen.** `MemoryStandCauseStore` und `JdbcStandCauses` sperren in Schlüsselordnung.
   Sie lesen die Menge unter der Sperre und legen fehlende Träger mit deren Ersatzmenge an.
   Ohne Sperre in derselben Transaktion scheitert der Aufruf als Programmfehler. Ein abweichendes
   `expected` führt zum Konflikt und zum Abbruch. `StandCarrier.confirmed` erhält W, setzt V und F
   mit `CAUSES_CONFIRMATION` ein und führt die Bestätigenden getrennt von den übrigen Urhebern.
   Nach der zweiten Bestätigung gilt die neue Grenze. Ein erneutes `unite` kann `unknown` zurückbringen.
2. **Finden.** Die Seitensuche beider Adapter liefert Objekte, Relationsarten und Mitglieder in der
   vorgegebenen Ordnung, auch bei Seitengröße eins. `CauseSubject.stands` ergänzt die Positionen und
   Kantenmengen des Typs. Die Ersatzmenge entscheidet, ob ein Stand ohne eigenen Träger erscheint.
   Die Identität erscheint auch bei unbekannter Herkunft allein über die Kennungsposition.
   Trägerlose Zuweisungs- und Verknüpfungslagen ergänzt das zuständige Modul in slice-792.
   Bei `UndeterminedValue` bleiben der Wert, die Objektversion und die Historie erhalten.
3. **Ab Version.** `StandCarrier.read` ergänzt `unknown` vor der bestätigten Version. Eine abgeleitete
   Position übernimmt die Grenze von `$id`, solange sie dessen Ersatzmenge hat. Außerhalb des
   Einrichtungsstands gilt `OPERATION`. `ProcessStepEvaluation` und `CandidateReads` unterscheiden
   die verwendeten Versionen auch im gemeinsamen Lesestand. In `ProzessHerkunftSpeicherTest` führt O
   in beiden Auswertungsfolgen mit und ohne Rückpfad zu `CAUSES_MISSING` und keiner Zuweisung.
   N erhält die neue Rolle mit W, V und F. Der berechnete Eintrag bringt zusätzlich E und Version 2
   bei Ereignisversion 1 ein. Bestätigung ab Version 2 erlaubt den Schritt, ab Version 3 scheitert er.

## Plan und Diff

In A beziehen die bisherigen Vertragsfälle den Aufbau aus `StandCauseConfirmationFixture`.
Die Auslassung des Schreibers und die fehlende Vereinigung an `Offers` treffen bei beiden Adaptern
die jeweilige Mengenprüfung. In B und C decken API, Adapter, Engine, Testkit, IAM und Referenzanwendung
die Aufrufer des Pflichtparameters `usedVersion` ab. DDL, Upgrade-Werkzeug und Betriebsanleitung
gehören zu B11. Das Verzeichnis der Prozessformen bleibt nach der Übernahme von slice-304 unverändert.
Die drei in §3 umbenannten Fälle bleiben in ihren Quellsätzen. `make umzugsbilanz` bestätigt die Zuordnung.

Die Grenzen aus §1 und „Benannt statt gebaut“ passen zu den Lieferpunkten und den Übergaben aus
slice-561, slice-563 und slice-566. Die Schreiber und die Arten der Stände bleiben erhalten.
Vorlage, Vorschau, Berechtigungen und Freigabe liegen bei slice-792, die Portbindung bei slice-793
und die Bestätigung des unbestimmten Werts bei slice-583. Im Hauptquellsatz der Referenzanwendung
ändert sich allein `Referenzschema.kt`. Start und Verdrahtung der Komposition bleiben unverändert.

B3 prüft die Objektlöschung bei vorhandenen gesperrten Trägern. Beide Adapter ermitteln die Löschmenge
anhand sichtbarer Schlüssel. Auf einen erst in einer anderen Transaktion angelegten Träger allein kann
sich die Serialisierung daher nicht stützen. SPEC-994 Nr. 6 verlangt vor der Trägersperre den exklusiven
Rechtezähler und beim Objekt die Objektsperre. Die Freigabe mit dieser Reihenfolge gehört zu slice-792.

## Gegenproben und Sensoren

Die Zuordnung folgt den Fehlermeldungen aus `red-mem-set.log`, `red-pg-set.log`, `mem-18.txt`,
`pg-19.txt` und den beiden Auszügen `engine-test.txt` und `engine-testJdk25.txt`. Die Vertragsfälle
laufen über `ContractGateTest` und `PersistenzVertragsfaelleTest`, B9 als Unitfälle und B11
als PostgreSQL-Integration.

| Zelle | Beobachtung unter der Mutation |
|---|---|
| B1 | W fehlt oder der Nachbar ändert sich. Der ersetzte unbestimmte Wert fällt am Objektvergleich auf. |
| B2 | Falsche Ersatzmenge und Lesung vor der Sperre liefern eine andere Menge. |
| B3 | Die zweite Sperre wartet nicht. Bei gleichzeitiger Anlage fehlt der erwartete Konflikt. |
| B4 | Ohne Vergleich bleibt der Konflikt der veralteten Menge aus. |
| B5 | Alle Urheber als Bestätigende, fehlende Einträge und Duplikate scheitern an Menge oder Anzahl. |
| B6 | Fehlende Einrichtungsträger oder vertauschte Reihenfolge ändern bereits die erste Seite. |
| B7 | Ausgelassene Mitglieder und unterdrücktes erneutes `unknown` ändern die erwarteten Stände. |
| B8 | Fehler an der Grenze treffen `name`, `code` oder die Prüfung außerhalb der Einrichtung. |
| B9 | Falsche Version und verkürzte Leseschlüssel verändern Menge, Lesefolge oder Ablehnungsgrund. |
| B10 | Schreiben ohne Mandant verändert den Träger im anderen Mandanten. |
| B11 | Nach Verlust des unbekannten Trägers fehlt die Relationsart `missing`. |

Bei B8 ist die Mutation der SQL-Bindung der zweiten Grenze in `r1-pg-boundary.xml` rot.
Bei B9 greift für O ohne verwendete Version die weitere Schranke `OWN_ADVANTAGE_REJECTED`.
Die Prüfung trennt Grund und Rollenwirkung. B10 umfasst auch Rollback, Geltungsraum, Objektlöschung
und Tilgung. B11 erhält im regulären Fall beide Mengen und die Bestätigung über die Wiederholung hinweg.

Die Nachproben zu den Zeitpunkten und den Operandenfolgen liegen in `r1-unit.txt`, `r1-pg-parts.txt`
und `r1-order.txt`. Die Berichte `r2-red.txt`, `r3-red.txt` und `r4-red.txt` belegen die Gegenfälle
zu eigener Ausnahme, verlorener Herkunft vor W, Ausfall der Transaktion und Abweisung am falschen
Aufruf. Die zugehörigen Prüfungen bestehen in `r4-green.txt` auf JDK 21 und 25.

- `r4-code.log`, `r4-pg.log` und `r4-integration.log` enden jeweils mit Exit 0.
  Die Testkit-Einheiten liefen auf JDK 21 und 25. Im PostgreSQL-Bericht `r4-pg-test.xml`
  bestehen alle 18 Fälle einschließlich des Vertrags der Urheberträger. Das Testkit meldet
  `PERS-CT-29` mit `PASS` ohne Teilvermerk. Der Integrationslauf meldet fünf bestandene Einheiten
  und schließt `make gates` ein. Die nachfolgende Übernahme von `main` berührt nur Planungs-
  und Reviewdokumente.
- `r4-check.log` belegt auf dem eingangs genannten Baum ohne Docker die Stempelprüfung.
  Die einzige Ergebniszeile von `make stempel-check` lautet in Zeile 788
  „Selbstprobe und Stempel gueltig“. Keine Integrations- oder Generatoreinheit fehlt oder
  weicht ab. Für alle fünf Einheiten sowie alle 50 im Diff geänderten Stempel habe ich die
  Eingangshashes im eigenen Klon gegen die jeweilige PASS-Zeile der drei Laufprotokolle abgeglichen.
- Die neuen Fälle tragen `@spec`. Die Matrix nennt drei Unitfälle zu `CNF-03`.
  `make spec-abdeckung` meldet 4.938 Fälle mit Kennung, 565 Festlegungen ohne Nachweis und
  null Befunde. `make test` übernimmt alle 53 stempelbaren Einheiten.
  `make contract-test` meldet 637 bestandene Fälle und keinen Fehler.
- Der Lauf in `r4-check.log` schließt mit `make port-signaturen-check`,
  `make process-proof-check` und `make gates` mit Exit 0 ab. Auf jedem der beiden JDKs
  bestehen 3.968 Quell- und JVM-Formen. Kein Modul unterschreitet die Abdeckungsgrenze.

**Nachabgleich der Matrix.** Der direkte Folgebaum `44b6adbb7cfb43f7f5d520bc06131bd09a4db3e6`
ändert ausschließlich die Zeilen 1500 bis 1502 von `docs/developer/spec-abdeckung.md`.
Der Diff stimmt mit `r4-matrix.diff` aus dem Lauf überein. Archiv, Persistenz und Keycloak stehen
auf „Einheit PASS“. Die verlinkten Stempel entsprechen den Ausgaben in `r4-integration.log`,
Zeilen 67, 68 und 142. Auch auf diesem Stand stimmen sämtliche Pfade und Änderungsarten mit der
Lieferliste überein. Die Nachprüfung beschränkte sich auf dieses Delta und `git diff --check`.

## Noch an der Closure

Die Berichte aus Review und Verifikation sind zu übernehmen. Die Closure hält die E2E-Ergebnisse
auf dem Stand für `main`, das grüne Gate-Ergebnis, den Lerneintrag, den Ausgang der Beobachtungen
und den Ausgang des Risikos aus §6 fest. Für `unknownSubjects` zeigt `EXPLAIN ANALYZE` in
`r1-pg-upgrade.xml` einen Indexzugriff über `ix_blf_stand_cause_related_object` mit Filter,
Sortierung, Duplikatentfernung und Begrenzung. Der kleine Bestand lässt die Kosten je Seite
bei großen Mandanten offen. Die drei Paarungen prüft die Wellen-Closure.

Die Verifikation hat die vorliegenden Sensorausgaben ausgewertet. Sie hat gemäß
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) keine E2E-Targets ausgeführt. Die
fachliche Validierung bleibt eine eigene Übergabe.
