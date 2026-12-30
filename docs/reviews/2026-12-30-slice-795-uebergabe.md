# Implementer-Übergabe für Slice 795

Der Arbeitsbaum liegt unter /Development/ida-open/open-iam-795 auf slice-795.
Die Vergleichsbasis auf main ist 99eba2592. Der Plan trägt die Kennung slice-795.
Bezug sind [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) und
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Für das Review gelten auch die Punkte
N-2 bis N-4 der
Nachschau vom 29.12. Keine Hauptquelle, Buildkonfiguration, Spec oder Schwelle ändert sich.

## Zuordnung zum Plan

- L1 nutzt für PseudonymizationRunPortTest und ContractGateTest den gemeinsamen coreRunReport mit einer
  eigenen RunFixture je Fall. Der einzelne Katalog zu pseudonymization-run meldet die beiden Adapter core
  und memory. Die neue Assertion prüft die Kennungen und die Grenze des Porttests anhand der Teilvermerke.
  make contract-test weist alle 637 PASS aus, darunter je Adapter PSEUDO-E2E-009.1 bis .11 mit Teilvermerk
  in JSON und JUnit XML. Der erste Lauf steht in /tmp/795-port.log, die Berichte in /tmp/795-evidence/green.
- L2 prüft im stabilen Fall zusätzlich findByAttribute. Im rückführbaren Fall von
  TresorumstellungDurchstichTest tragen 501 verschiedene Objekte je einen pin. Die Uhr und der
  Zufallsstrom für die Token sind steuerbar. Such- und Siegelschlüssel wechseln zusammen. pinFirst
  verschiebt den unabhängigen Auftrag für phone um einen Tag. Die beiden Lesepunkte nutzen beforeClaim
  und heldAtCommit mit after=true. Der Halt erfolgt direkt nach dem Commit mit reseal_entry. Unabhängige
  Verbindungen lesen das Ergebnis. Objektstand und Historie werden für alle verglichen, Abfrage und
  Rückführung für die Positionen 1, 500 und 501 nach vorzeichenloser Kennung. Beide Attributläufe sind
  abgeschlossen, bevor die Schlüsselsicht über destroyedAt die Vernichtung meldet. Die kontrollierte
  Testverwaltung modelliert die Vernichtung. Die Anwendung liefert danach jedes Objekt über Antrag,
  Freigabe und execute zurück.
- L3 und L4 lassen den gebundenen Zugriff auf den Tresor über eine SQLException ausfallen. L3 weist die
  Abweisung ohne Recht und den unveränderten Quarantänezustand nach, L4 liest nach der ersten Gruppe
  500 verarbeitete Objekte. Der Ereignisvergleich ordnet REIDENTIFICATION über die Laufkennung zu,
  prüft Objektverweis, EXECUTED, MIGRATION und Objektzahl. Das erste Ereignis steht schon in Quarantäne.
- L5 ergänzt den in Slice 740 bereits vorhandenen Portaufruf in C11 um ein zweites Objekt mit eigenem
  Klartext. Nach der Vernichtung beider alten Siegelschlüssel liefert execute je Objekt und Attribut
  den erwarteten Text. Die Laufhistorie pro Schlüssel und Attribut prüft eine eigene Hilfsfunktion.
- L6 nutzt den Scanner aus Slice 168 für L2 bis L5. Er durchsucht den Tabellenexport des Mandanten,
  die Ausgaben, protokollierte Fehler und Signale, erkennt auch die hexadezimale Bytefolge und öffnet
  die versiegelten Werte zum Vergleich. Der begrenzte Signalpuffer wird im langen Fall zwischen Aufrufen
  exportiert. Diese Portfälle liefern keine separaten Exporte oder Decision Traces. Gespeicherte Ausgaben
  deckt der Tabellenexport. SQL-Anweisungsprotokolle des JDBC-Treibers bleiben gemäß recordOutputs aus.

## Mutationsbelege

Die Wegwerfarbeitsbäume open-iam-795-unit und open-iam-795-mut besitzen eigene Gradle-Ablagen.
Die dortigen uncommitteten Mutationen gehören ausschließlich zum Nachweis.

- L1 mit /tmp/795-unit.patch auf 9765f2170 in /tmp/795-unit.log, make test Exit 2.
  JDK 21 und 25 haben je drei rote Tests. Der Katalog meldet beim Auslassen des Kernadapters
  [memory] statt [core, memory]. Der Einzeltest am Kern meldet .3 mit unerlaubt gelungenem resume
  und .6 mit falsch sortierter Liste. Der eigene Seitentest wird ebenfalls rot. Die XML-Berichte liegen
  in /tmp/795-evidence/unit21 und /tmp/795-evidence/unit25.
- L2 bis L6 im PostgreSQL-Durchstich, begrenzte Auswahl in der Wegwerfkopie über --tests.
  Das ist ein Mutationsbeleg. Den vollständigen E2E-Nachweis fährt die Closure.
  Auf 76f98dcf2 mit /tmp/795-mut2.patch fünf grüne Positivkontrollen und neun gezielte Fehlschläge.
  Beleg unter /tmp/795-evidence/red2. L2 dauerte 27,942 s, L3 2,027 s und L4 14,286 s.

| Zelle | Variante | Beobachtung |
|---|---|---|
| stabil | L2stable | Allein der aktive Suchschlüssel findet nur das zweite Objekt. |
| L2 | L2skip | Der vorzeitige Abschluss ergibt nach der ersten Gruppe COMPLETED statt RUNNING. |
| L2 | L2search | Nach der ersten Gruppe findet die Suche allein unter dem aktiven Schlüssel das letzte Objekt nicht. |
| L2 | L2total | total ist schon bei der Anlage 501. |
| L3 | L3right | Das unberechtigte resume wirft keine Ausnahme. |
| L4 | L4restart | Das Zurücksetzen des Cursors und des Fortschritts liefert [500, 501] statt [500, 1]. |
| L5 | L5old | Ein unter V0 belassener Eintrag führt zu REIDENTIFICATION_NOT_POSSIBLE. |
| L6 | L6clear, L6form | Der Klartext und die tatsächliche Form im Migrationsereignis werden jeweils in public.blf_audit gefunden. |

## Hinweise zur Übergabe

Der erste Stand des verschobenen pinFirst brauchte den JUnit-Import. Auf 76f98dcf2 ist die Übersetzung
grün. Die Erweiterung von C11 überschritt die Grenzen für Länge und Komplexität. Die Auslagerung von
checkHistory hält die Prüfung an denselben vier Stellen bei. Die Tresorstörung steht in failUntilQuarantined.
Für die Closure bleiben die vollständigen E2E-Läufe gemäß SPEC-542 Anm. 10 Nr. 6 und 7 auf dem
Integrationsstand erforderlich. Dauer von L2 und L4 aus den aktuellen JUnit-Berichten übernehmen,
das Risiko in §6 und die Beobachtung zur Dauer der Durchstiche auswerten. Kein Endnutzerverhalten geändert.
Der Zweig bleibt in-progress. Review und Verifikation in getrennten Kontexten stehen aus.

## Geprüfter Lieferstand

Der Diff gilt für 99eba2592..b08e865d7. Der Stand der Quellen ist 11cf00f40. Danach kamen ausschließlich
die vom Lauf erzeugte Matrix und die Stempel hinzu. Der Tree von b08e865d7 ist
8a942686ebf76584e0ba4c80660e1e69678e5c79 und stimmt mit .harness/state/gates-passed.tree überein.
git diff --check und git status sind sauber. Kein Merge auf main und kein Push.

Auf 76f98dcf2 liefen die Integrationen von PostgreSQL für das Archiv, von PostgreSQL für die Persistenz
und von Keycloak frisch mit PASS. Beide Generatoren wurden mit PASS übernommen. Der Lauf ist in
/tmp/795-gates2.log dokumentiert. Das damalige solid-check meldete die oben genannten beiden Befunde.
Eine noch ungebuchte Warteanforderung für den Folgelauf wurde durch das für die beobachteten Spitzen
ausreichende Profil 3 GiB plus 1,5 GiB für Dienste ersetzt.

Auf 11cf00f40 lief make -k solid-check test contract-test integration-test spec-abdeckung gates erfolgreich
mit Exit 0 in /tmp/795-gates4.log. Start nach 27 s, Laufzeit 299,78 s. Die Integrations- und Generatorbelege
waren gültig. stempel-check ist grün. Die Matrix meldet keine Befunde. Die Fallliste weist je Adapter
elf PASS unter pseudonymization-run aus. Sie liegt auszugsweise in /tmp/795-evidence/green/port.tsv.
Die Umzugsbilanz zählt vier hinzugekommene und keinen bilanzpflichtigen Fall.

## Gegenprobe auf den ausgelieferten Quellen

In open-iam-795-mut liefen auf 11cf00f40 mit /tmp/795-mut3.patch (SHA-256
3d266eb10dff56ef451502bf84fb763c25f4896d0830d24143e9dd5772de7c59) die vier betroffenen
Durchstichklassen gegen PostgreSQL. Die Mutationen sind nur in den red795-Fällen aktiv.
Von 35 Fällen waren 26 grün. Ausschließlich die neun oben beschriebenen red795-Varianten
schlugen mit dem erwarteten Befund fehl, keine weiteren Fehler oder übersprungenen Tests.
Die unveränderten Kontrollen benötigten für L2 23,014 s, für L3 1,577 s, für L4 10,589 s und
für C11 3,330 s. Der Lauf dauerte 364 s nach 310,32 s Wartezeit und lieferte erwartungsgemäß
Exit 2. Scope und Dienste waren mit je 3 GiB gebucht. Messungen und XML stehen unter
/tmp/795-evidence/795-e2ered3.log und /tmp/795-evidence/red3.
