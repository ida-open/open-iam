# Neuberechnung vor und nach Anbindung der Modulschreibsperren

**Urteil des Architects vom 31.12.2026.** Der Messauslöser von
[ADR-0137](../../0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) ist eingetreten.
Die Entscheidung gilt unverändert. Mit Sitzungsbestätigung erreicht Profil A **1,34783763** bei einem
Mindestwert von **1,6**. Bereits vor der Anbindung lag die Quote unter dem Ziel. Die beiden Reihen
lassen offen, welchen Einfluss die Bestätigung auf den Durchsatz hat.

## Ergebnisse

Die [Messstände und Eingaben](README.md) gehören zum Vergleich in Slice 572. Ein Mandant und eine
aktive Audit-Kette gelten für beide Profile. Profil A verwendet die Identity-Komposition und schreibt
parallelisierbare Werte zurück. Profil B schreibt im registrierten Modell rechterelevante Werte zurück.
Gemäß `SPEC-203` Nr. 2 a) hat B kein Quotenziel.

| Stand | Profil | Replikate | Median s | Aufträge/s | Zusätzliche Bindungssitzungen | Warteanteil Rechte | Warteanteil Kette |
|---|---|---:|---:|---:|---:|---:|---:|
| Vorlauf | A | 1 | 199,789685138 | 50,05 | 0 | 0,79 % | 0,66 % |
| Vorlauf | A | 2 | 130,190705242 | 76,81 | 0 | 0,92 % | 1,46 % |
| Nachlauf | A | 1 | 165,820648267 | 60,31 | 1 | 0,36 % | 0,60 % |
| Nachlauf | A | 2 | 123,027169109 | 81,28 | 2 | 0,46 % | 1,58 % |
| Vorlauf | B | 1 | 278,121480488 | 35,96 | 0 | 0,63 % | 0,45 % |
| Vorlauf | B | 2 | 234,769227412 | 42,60 | 0 | 36,97 % | 0,28 % |
| Nachlauf | B | 1 | 297,351303125 | 33,63 | 1 | 0,33 % | 0,44 % |
| Nachlauf | B | 2 | 210,547185848 | 47,50 | 2 | 35,31 % | 0,28 % |

Für jede Tabellenzeile ist der Median der dritte Wert der fünf aufsteigend geordneten Dauern
(`LAUF dauer_ns` im [Vorlauf](vorlauf/protokoll.txt) und [Nachlauf](nachlauf/protokoll.txt)).
Die Sekunden ergeben sich durch Division durch 10⁹. Der Durchsatz ist 10.000 × 10⁹ geteilt durch den
Median in Nanosekunden. Die Quote in `Messauswertung.kt` teilt den Median mit einem Replikat durch
den mit zwei Replikaten. Die Einzelpaarquoten unter `QUOTE` dienen nur der Ergänzung.

- [Vorlauf A](vorlauf/laeufe.tsv) ergibt 199789685138 / 130190705242 = **1,53459254** gerundet.
- [Nachlauf A](nachlauf/laeufe.tsv) ergibt 165820648267 / 123027169109 = **1,34783763** gerundet.

Der Warteanteil je Lauf beträgt 100 × `rechte_warten_summe` bzw. `kette_warten_summe` geteilt durch
`schreib_tx_summe` aus `COMMIT_ZEITEN_NS`. Die Tabelle nennt den Median dieser fünf Anteile.
In jeder A-Zelle übersteigt `kette_halten_summe` die Wartezeit am Kettenkopf. Die Daten belegen weder
eine dominierende Wartezeit am Kettenkopf nach
[ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md) noch den Rechtezähler als
Ursache der Zielverfehlung nach [ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md).

## Bestätigungen und Ergebnisprüfung

`GRUNDEINSTELLUNG` nennt pro Replikat einen Faden, 16 Aufträge je Übernahme, zehn Arbeitsverbindungen,
30 Sekunden Wartegrenze und 30 Minuten Höchstalter. Die Null bei den Sitzungen des Vorlaufs folgt aus
dem [Quellstand](vorlauf/pfade.txt). Die Referenzanwendung ruft dort in den Quellsätzen `main` und
`messung` weder `ModuleUseStore` noch `ModuleWriteUnitOfWork` auf. Die Zählung fehlt in diesem Stand.

Im [Nachlauf](nachlauf/statistik.tsv) zählt `Messbindung` in `Verbindungen.kt` je Replikat eine
Bindungssitzung außerhalb des Vorrats. Sie ordnet die Bestätigung der Ausleihe im selben Faden zu.
In jedem Lauf stimmen `bestaetigte_schreibvorgaenge` und `abgeschlossene_commits` je Replikat überein.
Die Summe über 2 Profile × 5 Paare × 2 Läufe zu je 10.000 beträgt **200.000 bestätigte Rückschreibungen
mit Outbox**. Der Nachweis erfasst diese Schreibvorgänge. Die Abdeckung anderer Transaktionseinstiege
gehört zum gesonderten Nachweis K3 von Slice 572.

Je Messstand ergeben sich aus `PRUEFUNG`, `AUFTEILUNG` und `LAUF_EXIT` 20 erfolgreiche Einzelprüfungen
mit Exit 0, ohne Rollback, Restbestand oder Mehrfachübernahme. Der Rechtevorschub beträgt je Lauf
in A null und in B 10.000. `AUSWERTUNG` bestätigt je Profil und Stand denselben Ergebnisdigest über
alle zehn Kopien. Die Steuerung erzeugt pro Reihe einen neuen Bestand mit neuen Objekt-IDs, die
`Pruefung.kt` in den Digest einbezieht. Die Gleichheitsaussage gilt innerhalb jeder Reihe je Profil.

Beide Protokolle enthalten unter `GEGENPROBE` 30/30 richtige Ergebnisse für A und 19/19 für B sowie
`ARCHIV pruefung=ausgaben ergebnis=PASS`. Allein die verfehlte A-Quote erklärt in beiden Reihen
`ENDE … status=1`. Der äußere Aufruf meldet jeweils Rezeptfehler 1 und Make-Exit 2. Die Unterscheidung
der Ausgänge steht in der [Sensorbeschreibung](../../../../../harness/sensors/skalierungsmessung.md).

## Fremdlast und Aussagegrenze

Auf demselben Rechner teilen sich Anwendung und PostgreSQL die logischen CPUs 1 bis 3.
Steuerung und Archiv nutzen 4 bzw. 5. Nach der [Kernzuordnung](kerne.txt) teilen sich 2 und 3 sowie
4 und 5 jeweils einen physischen Kern. Je Profil A reichen die Stichproben `AUSLASTUNG` über CPU 1 bis 3
im [Vorlauf](vorlauf/statistik.tsv) von 67 bis 100 %, im [Nachlauf](nachlauf/statistik.tsv) von 41 bis 99 %.
Die Grenzen sind Minimum und Maximum über alle drei CPU-Spalten der zehn Läufe des jeweiligen Profils.

Die Zuordnung der zeitgleichen Arbeiten verwendet das Fenster von `start_ns` bis `start_ns + dauer_ns`
je Lauf, umgerechnet von Unixzeit in MEZ. `FREMDE_CONTAINER` ist eine Momentaufnahme vor dem Lauf.

- Im [Vorlauf](vorlauf/umgebung.txt) überschnitten sich Architekturprüfungen aus 567 mit A-lauf3-r1
  und B-lauf1-r1, eine weitere aus 798 mit B-lauf3-r2. Daneben liefen Mutationsproben von 572.
- Im [Nachlauf](nachlauf/umgebung.txt) war die serielle Kontrolle von 816 während A aktiv.
  A-lauf3-r2 zeigt zusätzlich einen fremden Testcontainer. B-lauf1-r1 überlappte den Gatelauf von 816.
  Um 04:19:41 während B-lauf1-r2 zeigt das Prozessbild den Abschlusslauf von 816. Das folgende Inventar
  vor B-lauf2-r1 enthält dessen Container. Um 04:52:58 sind beide Läufe noch im Prozessbild.

Beide absoluten Durchsätze in A liegen im Nachlauf höher. Der relative Zuwachs ist bei einem Replikat
größer. Fremdlast und Messstände unterscheiden sich. Zudem besitzen zwei Replikate zwei getrennte
Sitzungen. Der Versuch isoliert keine Konkurrenz mehrerer Fäden um die Bestätigung auf derselben Sitzung.
Er erlaubt keine kausale Zuordnung des Durchsatzunterschieds zur Modulbindung.

## Entscheidung und Reichweite

Der Messauslöser greift bereits bei Verfehlung nach Einführung der Bestätigung. Die ursprüngliche Sitzung
schützt die Komposition zwischen Transaktionen. Nach Erwerb der geteilten Sperren auf der Arbeitsverbindung
bestätigt diese Sitzung vor der Facharbeit die eigene Bindung. Eine neue Instanz kann nach Verbindungsverlust
die Berechtigung der alten damit nicht wiederherstellen. Das sichert das Austragen und die Vollständigkeit
des Modulverzeichnisses für die Mandantenlöschung nach
[LH-FA-37](../../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
[LH-RB-12](../../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
`SPEC-428` Nr. 8 und `SPEC-441` Nr. 2 i). Die Messung liefert keinen Grund, diesen Schutz zu ändern.
Ein ungeschützter Schreibweg bliebe ein unabhängiger Anlass zur Neubewertung.

Nach [ADR-0071](../../0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4 liegt die Messung
außerhalb von `make gates`. Die isolierte Quotenverfehlung verlangt keinen Carveout.
[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und
`SPEC-190` gelten unverändert. Für die Veröffentlichung ist die Release-Messung mit den Pflichtgegenproben
nach `SPEC-121` und `SPEC-203` erforderlich. Eine fehlende, ungültige oder zielverfehlende Pflichtmessung
sperrt die Veröffentlichung.
