# Belege zu ADR-0249

Proben und Rechnungen zu [ADR-0249](../../0249-ergebnisse-je-testklasse-uebernehmen.md) vom 2027-01-01, Linux x86_64,
JDK 21, PostgreSQL aus der Compose-Datei des Projekts. Der Rechner trug starke Fremdlast (mittlere Last 30 bis 70);
Zeiten gelten für diesen Aufbau. Aufgezeichnet hat eine Versuchssonde, für die Rechnung zur Integration die gebaute
Sonde.

## Integration der Persistenz

**Aufzeichnung.** Zwei volle Läufe der Persistenz mit dem gebauten Werkzeug vor dessen Abschluss, mittlere Last 12 bis
20: ohne Sonde 4:24 min, davon 240 s in den Testklassen, mit Sonde 4:01 min und 212 s. Die Rechenzeit stieg von 88,9
auf 96,5 s. In beiden Läufen bestanden alle Fälle der 46 Testklassen. Beide endeten danach mit Exit 1, weil in der
Messkopie der Bericht von `make contract-test` zum Vergleich der Vertragsfälle fehlte. Unter starker Last (30 bis 70)
brauchten die damals 44 Testklassen 330 s.

**Wer eine Initialisierung auslöste, ist Zufall der Reihenfolge.** In statischen Initialisierungen liefen 1035
Methoden, geladen wurden dort 228 Klassen; die Suche nach Testklassen lud 270. Eingang je Testklasse (kleinster,
mittlerer und größter Wert) bei 2653 Klassen der Projekte:

| Zuordnung | Klassen, deren Aufbau zählt | Methoden |
|---|---|---|
| Suche und Initialisierung zählen für alle | 980 / 992 / 1059 | 1151 / 1385 / 5212 |
| allein die Suche ist zugeordnet | 946 / 959 / 1029 | 1151 / 1385 / 5212 |
| beide sind zugeordnet (Entscheidung) | 150 / 240 / 828 | 401 / 682 / 5020 |

Eine neue Methode in `PostgresOutboxStore` trifft bei der ersten und zweiten Zuordnung alle 46 Testklassen, bei der
dritten fünf mit 87 s. Eine neue Testmethode trifft bei der ersten alle, sonst ihre Testklasse.

**Reicht der engere Eingang?** Fünf Testklassen liefen je allein in einer JVM. Was dort in einer Initialisierung lief,
löste die Testklasse selbst aus. Jede dieser Methoden und jede geladene Klasse steht im Eingang, der aus dem gemeinsamen
Lauf berechnet ist. Zwei zu enge Fassungen verfehlen sie:

| Testklasse | allein ausgeführt | fehlt | nur Klassen mit ausgeführter Methode | Kette endet nach einer Stufe |
|---|---|---|---|---|
| `DezimallistenIntegrationTest` | 467 | 0 | 38 | 14 |
| `PostgresCounterStoreIntegrationTest` | 329 | 0 | 43 | 20 |
| `PostgresCommandLockIntegrationTest` | 258 | 0 | 34 | 14 |
| `AuditSchreibpfadIntegrationTest` | 569 | 0 | 64 | 28 |
| `PostgresOutboxStoreIntegrationTest` | 428 | 0 | 43 | 20 |

**Rechnung.** [`integration.tsv`](integration.tsv) nennt je Slice, wie viele Testklassen bei jeder Zuordnung führen und
wie lange. Verglichen sind die Deklarationen im Quelltext vor und nach jedem Commit, ohne Kommentare; eine andere Zahl
von Lambda-Ausdrücken zählt als anderer Aufbau. Ein geändertes Schema zählt für alle. Angewandt ist das auf die
Aufzeichnung vom 2027-01-01, nicht auf eine je Slice. Im Mittel bleiben 65 s (30 %), 65 s (30 %) und 49 s (23 %) von
212 s. Die dritte Zuordnung setzt voraus, dass keine Initialisierung eine Klasse über ihren Namen sucht; die
Aufzeichnung unterscheidet eine solche Suche nicht vom Laden durch die JVM. Zählten alle 228 dort verzeichneten Namen
für alle, blieben 60 s (28 %). In 16 Slices führt keine Testklasse: Sie änderten Kommentare, Unit-Tests, Testdoubles
oder Klassen, die die Integration nicht benutzt.

**Nicht enthalten:** der Aufwand der Auswertung, Auf- und Abbau der Testumgebung, mehrere Läufe je Slice, Änderungen an
Bibliotheken, Compose-Datei und JDK und der volle Lauf je Welle.

## Eingebaute Fehler

**Falscher Spaltentyp im Schema.** `blf_command.created_at_submicro` als `INTEGER` statt `BIGINT` im eingespielten DDL.
`PostgresSchemaDurchstichTest` ist rot, unverändert grün. Seine Aufzeichnung ist leer: Er führt keine Methode der
Hauptklassen aus. Ohne das erzeugte Schema im gemeinsamen Eingang bliebe der Fehler grün. Der Fall ist ein E2E-Fall; in
der Integration entsteht das Schema innerhalb der Test-JVM oder als Ressource, und die Freigabe der Einheit verlangt
den Nachweis dort neu.

**Methoden der Persistenz.** Je Lauf wirft eine aufgezeichnete Methode beim Aufruf eine Ausnahme. Erwartet ist, dass
jede rote Klasse diese Methode aufgezeichnet hat.

| Methode | erwartet rot | rot |
|---|---|---|
| `PersistenceSettings.getConnections` | 1 | dieselbe |
| `PostgresRecalculationStore.insert` | 3 | dieselben 3 |
| `ValueFormUpgradeResult.equals` | 1 | dieselbe |
| `PostgresRecalculationStore.removeBlock` | 1 | dieselbe |
| `PostgresAuditChain.getEventKey` | 1 | dieselbe |
| `SchemaTable.getColumns` | 8 | dieselben 8 |
| `SchemaYamlReader.foreignKey` | 9 | dieselben 9 |
| `SchemaYamlReader.constraint` | 9 | dieselben 9 |
| `SchemaYamlReader.integer` | 9 | dieselben 9 |

Je Lauf 20 Testklassen; die drei längsten der Stichprobe liefen nicht mit. Die Methoden sind per Zufall gezogen: fünf,
die eine bis drei Testklassen ausführen, und vier, die vier bis zwölf ausführen. Keine Klasse war rot, ohne vorhergesagt
zu sein. Andere Arten der Änderung, etwa Aufbau und Diensteintrag, sind hier nicht belegt; das verlangt die Freigabe.

## Gelesene Dateien

Die Probe in [`dateien/`](dateien/Ag.java) setzt an den Stellen des JDK an, die Dateien öffnen (`FileInputStream`,
`RandomAccessFile`, Kanäle, Verzeichnislisten). Ein Programm liest sechs Dateien auf sechs Wegen, darunter `Scanner` und
der XML-Parser des JDK, und listet ein Verzeichnis. Alle sieben Pfade sind verzeichnet.

## E2E

Hochrechnung aus 18 Testklassen, einzeln mit Aufzeichnung gefahren, und 24 Slices. Der gemeinsame Eingang zählt nach
Wirkung.

| Eingang je Testklasse | Rest der Laufzeit |
|---|---|
| geladene Klassen | 68 % |
| ausgeführte Methoden und Aufbau | 65 % |
| dazu Komposition aus Bausteinen für die Klassen, die nur Core und Datenbank brauchen | 64 % |
| dazu jedes Objekt nur bei Benutzung gebaut, für alle Klassen | 59 % |
| Methoden im Ablauf; Änderungen, die nur den Start treffen, fahren feste Startfälle | 55 % |

Ein erster Satz aus 15 Testklassen ergab 70, 67 und 51 bis 54 % für die erste, zweite und letzte Zeile.

Die letzte Zeile ist eine Lockerung und hier nicht entschieden. Einen Weg ohne Lockerung gibt es, er bringt aber
höchstens 6 Punkte: Der Ablauf fast jeder Testklasse benutzt fast jedes Modul, weil jede Änderung an einem Objekt
Zugang, Identität, Archiv und Prozesse berührt. Von 18 Klassen benutzen im Ablauf 16 den Zugang, 15 die Prozesse, 15 die
Identität, 15 das Archiv und 12 die Provisionierung.

## Lücke von JaCoCo

[`JacocoLuecke.java`](JacocoLuecke.java) ruft eine Methode, deren erster Aufruf eine Ausnahme wirft. Der Agent von
JaCoCo 0.8.15 lief mit `destfile`, `org.jacoco.core` las die Datei. Sie enthält allein die Klasse `JacocoLuecke`; die
Klasse `H`, deren Methode `a` lief, fehlt.

## Gleiches Ergebnis mit und ohne Sonde

Fünf E2E-Klassen in einer JVM (`TenantPolicyRuleDurchstichTest`, `TenantBoundaryPostgresTest`,
`PseudonymRegelDurchstichTest`, `ProzessTest`, `ReadStandPostgresTest`), 34 Fälle. Die Versuchssonde erfasste die
Hauptklassen und Testfixtures. Jeder Lauf: 34 Fälle bestanden, keiner rot. Ein roter und ein übersprungener Fall sind
damit nicht belegt; das leisten die Proben der Fitness Function.

| Lauf | Sonde | Rechenzeit (s) | Wandzeit (s) |
|---|---|---|---|
| 1 | erste Fassung | 71,1 | 86,6 |
| 2 | ohne | 53,7 | 74,7 |
| 3 | erste Fassung | 55,8 | 61,1 |
| 4 | ohne | 44,8 | 66,0 |
| 5 | zweite Fassung | 65,8 | 95,7 |
| 6 | ohne | 57,8 | 106,2 |
| 7 | zweite Fassung | 68,4 | 102,1 |

Mit Sonde lag die Rechenzeit im Mittel bei 65 s, ohne bei 52 s; die Wandzeit bei 86 s und 82 s. Die Wandzeit der Läufe
ohne Sonde reicht von 66 s bis 106 s. Die zweite Fassung der Sonde kürzt den Weg für schon verzeichnete Methoden ab.

## Zuordnung in der gemeinsamen JVM

Dieselben Klassen je allein und gemeinsam gefahren, Zahl der verzeichneten Methoden:

| Klasse | allein | gemeinsam | fehlt | davon nicht in einer statischen Initialisierung |
|---|---|---|---|---|
| `TenantPolicyRuleDurchstichTest` | 2057 | 2057 | 0 | 0 |
| `TenantBoundaryPostgresTest` | 4458 | 4058 | 400 | 4 |
| `PseudonymRegelDurchstichTest` | 4373 | 3497 | 876 | 71 |
| `ProzessTest` | 5406 | 4503 | 903 | 2 |
| `ReadStandPostgresTest` | 4681 | 3684 | 997 | 71 |

Was eine JVM nur einmal ausführt, steht allein bei der ersten Testklasse. Die Aufzeichnung ordnet es deshalb allen zu.
Der Rest stammt fast ganz aus dem Startarchiv, das je JVM einmal entsteht, sonst aus Hilfsmethoden von Aufzählungen.
