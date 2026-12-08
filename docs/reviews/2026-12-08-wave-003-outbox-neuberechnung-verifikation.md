# Verifikation für Welle 003 · Outbox und Neuberechnung · 2026-12-08

**Prüfstand** · `main` auf `f4f0eca37cad2127e097984d43c4a526518b065d`. Der veröffentlichte Nachfolger `856028f0` ändert
ausschließlich Stempel und liegt in der Historie von `origin/main`. Die Verifikation gleicht die unabhängigen Reviews,
Git-Objekte, vorhandene Ausführungsprotokolle und Roh-JUnit-Dateien ab.

**Verdikt** · Die fachlichen Lieferzusagen von `slice-258` und `slice-259` sind bestätigt. Die Gates und drei
Durchstiche sind grün. Die gezielten Gegenproben erreichen die jeweiligen Testorakel. Für die Closure bleiben
Lerneinträge, Beobachtungen und dokumentierte Risikoausgänge.

## Slice-258 · PostgreSQL-Outbox

| Lieferzusage | Verifikation |
|---|---|
| Bearbeitung, Versand und Aufbewahrung | Der öffentliche PostgreSQL-Vertrag prüft unbekannte Kennungen, Wiederholung, Reihenfolge und Mandantengrenze. `markHandled` wirkt einmal auf einer offenen Zeile. `markSent` setzt den Zeitpunkt einmal und löscht im selben UPDATE Nutzdaten und beide Bearbeitungsfelder. Die reale Datenbankprobe hält beide Operationsfolgen, liest die beiden Bearbeitungsfelder als SQL-NULL und erwartet bei einer erneuten Bearbeitung `false`. `trace` erhält den Nachrichtendigest, die Urheber und Zeitpunkte. `purgeSent` schließt die exakte Nanosekundengrenze ein und verwendet eine materialisierte Schlüsselauswahl mit fester Batch-Grenze. |
| Reihenfolge und exakte Nutzwerte | Das exklusive Keyset ordnet nach Zeit, Submikrosekundenrest und vorzeichenlosen UUID-Bytes. Der Durchstich belegt die Ordnung innerhalb einer Mikrosekunde. Alte `bytea`-Zeilen mit Text-Headern bleiben lesbar und versendbar. Ein Altbestand mit JSONB-Urhebern bleibt vor und nach der Umstellung auf Text lesbar. Auf dem abgeleiteten Schema hält der Positivfall U+0000 in Urhebern, Headern und Trace. |
| Adapter-CHECKs und Review | Drei typisierte BIGINT-Regeln erzeugen aus dem dialektfreien Schema die benannten CHECKs für die Submikrosekundenreste. Die Datenbankprobe belegt für jede Restspalte SQL-NULL, genau 0 und 999 sowie die Abweisung beider Überläufe mit SQLSTATE `23514` und dem erwarteten Constraint-Namen. Damit sind die Versand- und JSON-Text-Befunde aus Review R1/R2 im produktiven Pfad gehalten. |

Die isolierte Gegenprobe auf `f4f0eca3` fährt 122 Fälle und endet mit Make-Exit 2, drei erwarteten Fehlschlägen sowie
null weiteren Fehlern oder Skips. Die gemeinsame Mutation lässt die Bearbeitungsfelder stehen und Bearbeitung nach
Versand wieder zu, entfernt die drei abgeleiteten CHECKs und setzt allein den Urhebertyp der Outbox auf JSONB zurück.
Die Rohberichte belegen den unerlaubt gesetzten Bearbeitungszeitpunkt, das ausbleibende PostgreSQL-Ausnahmeorakel für
den Restüberlauf sowie die PostgreSQL-Diagnose zur Unicode-Escape-Sequenz beim Schreiben des Urhebers. Der grüne
unveränderte Durchstich umfasst alle drei JSON-Text-Feldgruppen.

Die Broker-Zustellung und die Aufrufpfade der Worker gehören ihren eigenen Wellen. Dieser Slice belegt den Speicher und
den Aufbewahrungsvertrag von PostgreSQL.

## Slice-259 · RecalculationStore

| Lieferzusage | Verifikation |
|---|---|
| Aufträge, offene Urheber und Vermerke | Die öffentlichen RecalculationStore-Fälle laufen gegen PostgreSQL im abgeleiteten und im additiv erweiterten Referenzschema. Die Fälle halten Auftragsversionen und Lease-Grenzen, vorhandene Auftragszeilen, die Fortsetzung über Seitengrenzen und die kanonische Rückgabe der strukturierten Werte. Alte JSONB-Urheber bleiben am nativen Typ und nach Umstellung auf Text lesbar. Der neue Speicher hält den Submikrosekundenrest, verlustfreien JSON-Text und U+0000 in Urhebern. |
| Schlüssel und Geltungsraum | Offene Eingaben speichern die optionalen Dimensionen als verlustfreien Schlüssel. Keyset und SQL-Sortierung behandeln fehlende Werte zuerst und vergleichen Texte nach UTF-8-Bytes. Ein eigener Anker zählt über seine Schlüsselwerte. Fremde Urheber- und Vermerkcursor ergeben in TENANT und INSTALLATION `ScopeViolation` vor JDBC. Der frühere Platzhalterbefund R2-F-1 ist durch echte Portfälle und ein eigenes `ScopeViolation`-Orakel für 14 Aufrufe in fremder Transaktion behoben. |
| Konkurrenz und Ausgangswert | Der Job-Abschluss sperrt die betroffenen Urheberzeilen in Schlüsselreihenfolge und verändert die Auftragslisten atomar. Der Datenbankfall beobachtet den Endzustand nach zwei konkurrierenden Abschlüssen. Ein pseudonymisierter Ausgangswert behält seine Form und ist von gleichlautendem Text unterscheidbar. Ein unbestimmter Ausgangswert wird vor dem dauerhaften Schreiben abgewiesen. Der Durchstich liest die unveränderte festgeschriebene Zeile samt Version zurück. |
| Gemeinsamer Löschgrenzwert | Der frühere rote Lauf enthält drei Fehler. Der erste Batch löscht bei Limit 2 drei Zeilen statt zwei. PERS-CT-26 löscht bei Limit 4 in beiden Schemata fünf statt vier. `4c4df1f5` materialisiert die einmalige Auswahl der Mandanten- und Zeilenschlüssel vor dem DELETE und trägt den Rest über alle vier Tabellen ab. Auf dem Hauptstand bestehen die Zielreihen `[2, 1, 0]` und `[4, 2, 0]` samt Fremdbestand. Die Outbox verwendet dieselbe SQL-Form seit `a089b1b1`. Das historisch rote Löschorakel betrifft die Neuberechnung. |

Der auf `f4f0eca3` isolierte Neuberechnungs-Mutant fuhr 122 Fälle und endete mit Make-Exit 2, fünf erwarteten
Fehlschlägen sowie null weiteren Fehlern oder Skips. Ohne `FOR UPDATE` taucht der bereits abgeschlossene Auftrag im
verbliebenen offenen Urheber wieder auf. Das Roh-XML enthält diesen Endzustand. Die Gruppenauswertung erwartete den
Meldungstext des schwächeren Warteorakels. Ihr abweichender Textvergleich ändert den beobachteten fachlichen Fehlschlag
nicht. Die fehlenden Cursorabweisungen schlagen im direkten PostgreSQL-Fall und für den Urhebercursor in beiden
öffentlichen Vertragsläufen an. Der abgeflachte Ausgangswert kommt als `Text` zurück, während das Orakel
`PseudonymizedValue` verlangt.

Eine weitere Probe entfernte allein die Mandantenprüfung am Vermerkcursor. Von 122 Fällen zeigen genau die beiden
öffentlichen ISO-06-Fälle der beiden Schemata und der explizite PostgreSQL-Fall die fehlende Abweisung. Das ergibt drei
Fehlschläge, null weitere Fehler oder Skips und Make-Exit 2. Damit ist das zweite Cursor-Orakel unabhängig vom
Urhebercursor beim tatsächlichen Bruch rot.

Die fachliche Neuberechnung und die Entscheidung über Aufträge liegen in W004. Dieser Slice belegt den gespeicherten
Stand und die Transaktionsgrenzen. Die separate Festlegung zum allgemeinen physischen CauseSet-Typ trägt slice-059.

## Exakte Laufnachweise

- `make gates` endete auf `f4f0eca3` mit Exit 0. Der gespeicherte Gate-HEAD nennt genau diesen Commit. `contract-test`
  meldet 556 PASS und 0 FAIL, `stempel-check` ist grün. Zwei von 44 stempelbaren Einheiten wurden im exakten Lauf als
  Stichproben gefahren. Die übrigen Einheiten wurden bei unveränderten Eingängen übernommen. Der Hauptstand-Bericht hält
  den zuvor korrigierten Port-Textstand fest.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `f4f0eca3` jeweils mit Exit
  0. Die gesicherten Original-XML zählen 122 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Ganzer-Weg-Fall ohne Fehler,
  Fehlschläge oder Skips. Der PostgreSQL-Lauf enthält acht grüne Outbox- und sechs grüne Neuberechnungsfälle sowie die
  gemeinsamen Scope- und Löschproben.
