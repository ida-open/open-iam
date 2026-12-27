# Verifikation von slice-772

**Prüfstand** `2ce7c0da1` auf `slice-772`, gegen `ff8f35448` auf `main`.
Die [Erstprüfung](2026-12-28-slice-772.md) und die [Nachschau](2026-12-28-slice-772-nachschau.md) liegen vor.
Die Nachschau schließt alle fünf Befunde.

## Lieferpunkte und Entscheidungen

§1, §2 und „Benannt statt gebaut“ in §3 stimmen für alle drei Lieferpunkte mit der Grenze von slice-771 überein.
Die Zuordnung der Tabellen zum installierten Stand kommt aus 771. Der Adapter liest diesen Nachweis unter eigenem
Ausschluss. Die Einbindung beim Start der Komposition, die fachlichen Verbote, das Austragen durch den Betreiber
und die Stellung zum Rechtezähler nach SPEC-386 Nr. 6 liegen bei slice-572. Die Vertragsfreigabe eines Release
und die Fälle anderer Ports gehören zu ihren bisherigen Trägern.

1. `ModuleUseStore` und `ModuleUse` tragen die Operationen aus SPEC-441 Nr. 2 i) mit KDoc im API-Modul und
   im Signaturstand. Das Register nennt `module-use-store`. Der Nutzerleitfaden beschreibt die separate Sitzung.
2. `ModuleUseContract.run` erhält über das öffentliche Testkit je einen frischen Aufbau mit zwei Arbeitseinheiten.
   `MemoryContracts` und `PersistenzVertragsfaelleTest` verwenden denselben Fall `PERS-CT-30` nach SPEC-441 Nr. 9.
   Die Fehlerprobe am Speicherdouble ignoriert den Schutz beim Ausschluss. Der Vertragskatalog zählt den Port
   und fordert ihn auch in der Adapterliste.
3. [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 2 bis 4 und SPEC-428 Nr. 8 a)
   verlangen Schutz bis Transaktionsende und Bestätigung auf der ursprünglichen Sitzung.
   `PostgresModuleUseStore` bindet die sortierten Namen mit geteilten Sitzungssperren. Bei Teilerfolg und
   anschließendem Fehlschlag schließt er die Sitzung. Die Arbeit nimmt alle geteilten Transaktionssperren vor
   der Bestätigung. Der Ausschluss verwendet denselben Schlüsselraum. Bestätigung und Freigabe teilen den Monitor.
   Die ungültige Sitzung bleibt geschlossen. Das Speicherdouble hält Bindung und Transaktion getrennt.
   Für `provenEmpty` prüft der Adapter den eigenen Ausschluss desselben Namens. Den Bestand liest er über
   die Tabellen des Nachweises. Eine fehlende Nachweistabelle prüft er vor dem Lesen.

## Matrix und Gegenproben

Ich habe die Testkörper mit §3 und den Fehlerstellen der beiden XML-Berichte aus dem vierten Gegenlauf des
Implementers verglichen. 30 Methoden schlagen dort an, zwei Kontrollmethoden bleiben grün. Die linke Spalte nennt
die Planfälle, die rechte die beobachtete Wirkung der Fehler. Die Fehlervarianten liefen im getrennten Arbeitsbaum.

| Fall | Beleg |
|---|---|
| U1 a, e | Ua1 erlaubt den Ausschluss mit aktiver Bindung, Ua2 blockiert ihn bei fremdem Namen. Ue greift beim erneuten Schließen auf die geschlossene Verbindung zu. Der Vertrag prüft den zweiten Halter nach beiden Freigaben. |
| U1 b | Nur der erste Name bleibt geschützt. Ub1 bis Ub4 verlieren den anderen vor dem Ende, einzeln für Installation und Mandant bei Commit und Rollback. |
| U1 c, d | Uc lässt die alte Bindung nach Neubindung zu. Ud wartet im Hintergrund unter Ausschluss über das Zeitfenster hinaus. |
| U1 f | Uf verwirft nachgewiesene Leerheit. Ufunknown, Ufdata und Ufnoproof akzeptieren ein unbekanntes Modul, Daten in B bzw. fehlende Herkunft. |
| U1 g, h | Ug übergeht den eigenen Ausschluss. Uh1 und Uh2 lassen die beiden Aufrufe im Mandantenraum zu. |
| U2 | Schutz nur des ersten Namens erlaubt den zweiten Ausschluss vor Arbeitsende. Die zweite Variante lässt ihn nach dem Transaktionsende gesperrt. |
| U3, U5, U6 | Nach serverseitigem Sitzungsende läuft Arbeit an oder die alte Bindung gilt nach Neubindung wieder. Wiederverbindung öffnet zwei Sitzungen statt einer. |
| U4, U7 | Beim Verlust in der Bestätigung gelingt der Ausschluss zu früh. Der Arbeitsvorrat mit einem Platz meldet bei Belegung durch die Bindung UNAVAILABLE. |
| U8 | U8Case findet die verbliebene Teilsperre. Die wartende Variante überschreitet unter gehaltenem Ausschluss 500 ms. Im grünen Lauf prüft U8 auch die geschlossene Sitzung. |
| U9, U10 | Das Doppel sieht 0 statt 5 Sekunden. Die vorzeitige Rückkehr von close nach der positiven Antwort innerhalb der Bestätigung verletzt das Prüffenster von 300 ms. |
| U11 | Geänderte Prüfsumme, fremder Stand und entfernte Tabelle schlagen getrennt an. Der grüne Fall verlangt nach jedem false einen weiteren erfolgreichen Ausschluss. |

U9 belegt das Argument von `isValid` und die endgültige Entwertung bei sofortigem `false`.
Der Nachweis eines realen Netzausfalls mit gemessener Dauer liegt außerhalb dieser Probe.
U10 beobachtet die Rückkehr des Schließens ab dem Startsignal des zweiten Fadens.

## Laufbelege

- Der Gate-Nachweis nennt `b6bb4df00`. Danach änderten sich allein zwei Integrationsstempel und die Nachschau.
  Das Protokoll von `make gates` und `make integration-test` meldet 602 erfolgreiche Vertragsfälle und fünf
  grüne Integrationseinheiten. Der gesonderte PostgreSQL-Lauf enthält denselben Eingang `d7fe4e779566`
  wie die übernommene Einheit. Die Probe ohne Registrierung scheitert im Katalog mit fehlender Kennung.
- `make spec-abdeckung` meldet 4399 Fälle mit Kennung und null Befunde. Die Fallliste führt den Speicherfall
  als Vertrag und den PostgreSQL-Fall als Integration unter SPEC-441 Nr. 9. U2 bis U11 tragen SPEC-441 Nr. 2 i).
- Selbst gefahrenes `make stempel-check` auf dem Prüfstand endet mit Exit 0. Alle Integrations- und
  Generatoreinheiten sind gültig. Der Diff gegen `main` berührt keinen Auslöser nach SPEC-542 Anm. 10 Nr. 7.

## Übergabe

**Lieferpunkte bestätigt, kein offener Verifikationsbefund.** Die Validierung kann den veröffentlichten Vertrag
aus Sicht eines Adapterautors prüfen. Die Closure trägt den Lauf auf `main`, die Notiz mit Lerneintrag,
Registerabgleich und den Ausgang des Durchsatzrisikos. Die Messung liegt bei slice-572.
Die Paarungen aus §2 prüft die Wellen-Closure.
