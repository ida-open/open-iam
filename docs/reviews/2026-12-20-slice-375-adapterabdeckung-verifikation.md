# Verifikation der Adapterabdeckung in slice-375

**Rolle** Verifier, GPT-6, 2026-12-20. **Prüfgrundlage**
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0134](../plan/adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md), SPEC-545 Anm. 12 Nr. 2 bis
5, die Lieferpunkte des Slice und die offenen Vorbefunde V-3/V-4. Der Ausgangsstand `e0e1ff7b5` wurde in
einer isolierten Kopie geprüft.

## Abgleich mit [ADR-0134](../plan/adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md)

Der Leser sammelt die Registrierungen aus beiden Testkit-Berichten vor der Zuordnung der Ergebnisse. Der
Schlüssel für die Registrierung umfasst Port und Fixture. Eine weitere Umsetzung muss zum angemeldeten
Adaptersatz und zum zuständigen Bericht gehören. Bei einem FAIL oder fehlenden Ergebnis wird der Port-Fall
nicht als bestanden gezählt. Der Registrierung vorangestellt gelieferte Ergebnisse erreichen denselben
Abgleich. Der bisherige Zweitanspruch über beide Berichte ohne zusätzliche Registrierung bleibt ein
Formbefund. Schreib- und Prüfziel verwenden denselben Leser.

Für die Selbstprobe des Ausgangsstands ist ein ausgeführter PASS mit dem zum Commit passenden Fixture-Hash
belegt. Ihre Ausgaben zeigen die Gegenproben mit beiden Ergebnisreihenfolgen, FAIL an beiden Positionen,
fehlendem Adapter, Wiederholung, falschem Port, mehrfacher Anmeldung und fremdem Bericht. Der Befund M-1
des Code-Reviews betrifft den Sonderfall, dass für einen registrierten Port-Fall sämtliche erwarteten
Ergebniszeilen fehlen.

## Reale Ergebnisdateien

Ich habe aus `kataloge` der zwei Testkit-Berichte die Sollmenge aus Port, Fixture und Adapter gebildet und
die tatsächlichen Zeilen in `befunde` sowie die Contract-Zeilen von `build/spec-abdeckung/faelle.tsv`
unabhängig dagegen geprüft. Alle 589 Ausführungen sind genau einmal vorhanden und PASS. Sie gehören
zu 567 verschiedenen Port-Fixture-Paaren und 495 Fixture-Kennungen. Die zusätzlichen 22 Ausführungen
stammen aus dem zweiten registrierten Policy-Adapter. Die 20 POL-CT-Kennungen sowie ISO-01 und ISO-03
werden an diesem Port jeweils einmal gezählt. Über alle Ports beträgt der Sollwert für ISO-01 damit 24,
für ISO-03 beträgt er 13.

Der unabhängige Vergleich aller 495 errechneten Summen mit den Contract-Spalten der neu erzeugten
Produktionsmatrix ergab null Abweichungen. `make spec-abdeckung` meldete 2.815 Zeilen mit Kennung, 592
Festlegungen ohne Nachweis und null Formbefunde. Die fünf im selben Lauf geprüften Einheiten von `make
integration-test` waren gültig. Beide DDL-Einheiten, PostgreSQL-Archiv und Keycloak wurden mit passendem
Eingangshash übernommen. Die PostgreSQL-Persistenz lief als Stichprobe. Die fünf PASS-Hashes der Ausgabe
stimmen einzeln mit den eingecheckten Stempeln überein.

## Nachschau zur korrigierten Registrierung

`6d429db66` trägt beide Korrekturen. Der Zusammenfassungssatz eines angemeldeten Falls entsteht auch beim
Fehlen aller seiner Ergebnisse, mit Zählwert null. Die Fallliste führt in diesem Fall allein tatsächliche
Ausführungen. Der rohe Modulwert bleibt bis zur Zuordnung erhalten. Die Ersatzanzeige `-` wird erst für
die Ausgabe verwendet. Eine explizite Anmeldung des Adapters `-` verlangt deshalb ein Ergebnis mit genau
diesem Wert. Die Nachschau prüfte die vier Fälle mit allen Läufen fehlend, mit dem expliziten Bindestrich,
mit fehlendem Modulfeld und mit leerem Modul einzeln am korrigierten Produktionsleser. Alle vier bestanden.

## Verdikt

Die DoD zur Adapterabdeckung ist fachlich bestätigt. Auf `6d429db66` haben die vier neuen Gegenproben auch im
regulären Selbsttest bestanden. Die neue Ausführung von `make integration-test` bestätigt alle fünf Einheiten.
`make spec-abdeckung` meldet erneut null Formbefunde. Der zweite unabhängige Abgleich des Produktionsberichts mit
Fallliste und Matrix bestätigt alle erwarteten Ergebnisse und Zählwerte.

V-3 ist an den erzeugten Matrixinhalt `a173278452b029fe5df65179f6b308b4700a2b88` gebunden. Der Blob bezeichnet
`docs/developer/spec-abdeckung.md` aus dem Lauf auf `6d429db66` nach dem Merge von `main` und wird gemeinsam mit
diesem Bericht an die Closure übergeben. V-4 ist inhaltlich geschlossen. Die aktuelle Matrix weist alle drei
Integrationseinheiten als PASS aus, und im Integrationslauf stimmt für jede Einheit der Hash des PASS-Stempels.
Der separate Abschlussbeleg von `make gates` einschließlich `make stempel-check` gehört zum Lieferstand.

