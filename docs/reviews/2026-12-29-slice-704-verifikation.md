# Verifikation von slice-704 am 29.12.2026

Der Verifier bestätigt die drei Lieferpunkte im Zweig `slice-704` nach der
[Nachschau](2026-12-29-slice-704-nachschau.md). Grundlage ist der Diff ab `1b99bff4a` einschließlich des
[Reviews](2026-12-29-slice-704.md), der Fallliste, der JUnit-Berichte und der Prüfprotokolle.

## Plan, Entscheidungen und Code

- **T1 und T2.** In `RuleChecker.attributeValueType` ist der Pfad für geschützte Einzelwerte bei `REJECT` offen.
  Die Prüfung des Attributkontexts und das Verbot berechneter Attribute bleiben wirksam. Die Fälle prüfen die
  gelesenen Pfade und bei verbotener Verwendung die Abweisung samt Ausdruckspfad. Der alte Fall zur Pfadsperre
  ist gemäß §3 durch die Prüfung der zulässigen Lesungen ersetzt. Die Umzugsbilanz meldet hierzu einen Hinweis
  und keinen Befund.
- **R1 bis R8, C1 und C2.** `ObjectComponent` reicht die geplanten Formen an `ObjectValidations`.
  `PlannedObject.find` gibt auch am Ende eines Rückwegs dasselbe geplante Objekt zurück. `ProtectedEquality.planned`
  nutzt für dessen gesetztes Attribut die Formen der Änderung und sonst den gespeicherten Wert. Auch beim
  Selbstvergleich zweier stabiler Formen muss ein lesbarer Schlüssel vorliegen. Die Prüfung zur neuen
  Selbstbeziehung trennt die am Port abgewiesene Beziehung von der direkten Prüfung des geplanten Objekts.
  `ValidationReads` bindet beide Lesesichten an denselben Vergleich. In `Basiskomposition` liefert
  `policySources.evaluation` die dekorierte Quelle. `ProcessEqualityViews` öffnet sie erst bei Bedarf
  in der Transaktion des Mandanten. Der Tokenvergleich benötigt sie nicht. Dies entspricht SPEC-238 Nr. 1
  und [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md).
  Die Fehlerproben prüfen Zustand, Versionen, Aufträge, Ereignisse und Audit. Die Ausgabeproben suchen
  nach Formen und Schlüsselkennungen in Fehler, Audit und Log sowie nach Klartext im Fehler und Audit.
- **B1 bis B3.** `ObjectProcessObjectCommands` verwendet die Formen des jeweiligen Kandidaten,
  `ObjectProcessRelationCommands` den geplanten Relationsstand. Beide werten die Wächter vor
  `requireBoundReaders` aus. Ein Quellenausfall geht der Vorteilsprüfung vor, ein nicht entscheidbarer
  Vergleich folgt ihr. Die Fälle am Prozesskern zeigen den Rückgriff auf O mit anderen Werten als bei N
  bei gemeinsamer Sicht sowie den unveränderten Versuchszähler bei Ausfall. Das wahrt SPEC-401 Nr. 4 d).

Die Lieferung bindet den Vergleich aus slice-615 an die Wege aus slice-302 und slice-696. Die Prozessfelder
aus slice-635 verwenden dieselbe Sicht. Der ungeprüfte Entzug mit `NONE` bleibt bei slice-705 N1 (c), der
gewöhnliche Aufruf `deleteRelation` mit `APPLY` prüft beide Fehler und die erfolgreiche Entfernung.
Vorgegebene Werte bei `validate` und `evaluate` bleiben bei slice-304, die vollständigen Szenarien bei
slice-636. Die drei Lieferpunkte halten diese Grenzen ein.

## Belege

Die JUnit-Berichte der fünf betroffenen Unit-Klassen sind auf beiden JDKs grün. Die Änderungen der beiden
Mutationsproben und die zugehörigen Fehler belegen 23 und weitere 10 Treffer. Ohne die Übergabe der
geplanten Formen scheitern Anlage und Änderung. Fehlt der Vergleich in der zweiten Sicht, ändern sich die
Lesungen. Eine neue Sicht je Abruf ergibt fünf statt einer. Ein früh gemeldeter Ausfall verdrängt die
Wächterabweisung. Die sechs gezielten Embedded-Gegenproben schlagen fehl, die unveränderte Kontrolle besteht.

Der zusätzliche Vorab-Lauf von `make e2e-embedded` auf dem sauberen Stand `93f6abbbc` belegt 403 Fälle
mit Exit 0. Die einzige spätere Änderung im Hauptcode fasst denselben Aufruf von `ProcessStepEvaluation`
mit unveränderten Argumenten auf einer Zeile zusammen. Die Nacharbeit zum Review korrigiert die Zuordnung
von R3, R5 und der Teilzusage zum Schlüsselwechsel. Die Fallliste führt diese Teilzusage unter
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) als Boundary c).

Der Prüfbaum von `make gates` stimmt mit dem Baum nach Übernahme der Matrix und Stempel überein.
Danach kam allein die Nachschau hinzu. Der Lauf endete mit Exit 0. Die Protokolle bestätigen 602 Vertragsfälle,
3955 Prozessformen je JDK und keine Unterschreitung der Abdeckungsgrenzen. Die beiden Änderungen der Sollform
betreffen `RuleChecker.attributeValueType` und den Konstruktor der Basiskomposition. `make spec-abdeckung`
meldet 4612 Fälle mit Kennung und keine Formbefunde. `make stempel-check` ist grün. Alle fünf Hashes der
Integrations- und Generatoreinheiten stimmen mit den geprüften PASS-Stempeln überein.

## Übergabe

Kein offener Lieferbefund. Die Zusammenführung nach §4 muss die beiden Handler mit U allein aus der Schutzlage
von slice-563 und ohne U prüfen. Auch die Bindungen und Fälle aus slice-738, die gemeinsame Sollform, die
Matrix und die Gates sind am Integrationsstand nachzuweisen. Beide E2E-Abschlussläufe und ihre Belege in §7
stehen aus. Für die Risiken aus §6 belegt R3 den Fehler ohne Schreibwirkung nach der Schlüsselvernichtung.
R7 prüft die Zahl der Sichten. Der Zeitaufwand der einzelnen Lesungen bleibt ungemessen. Der Planner ergänzt
die Risikoausgänge, den Lerneintrag und das Register. Die Wellen-Closure prüft die drei Paarungen.
