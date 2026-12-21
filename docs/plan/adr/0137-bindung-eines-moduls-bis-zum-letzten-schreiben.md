# ADR-0137: Bindung eines Moduls bis zum letzten Schreiben

**Status:** Accepted

**Datum:** 2026-12-20

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
teils, Nr. 7 und die Grenze des Austragens unter Konsequenzen. Nr. 1 bis 6, ihre Nachweise, die übrigen
Konsequenzen und Trigger gelten fort. Der letzte Trigger zum Austragen wird durch diese Vorlage bearbeitet.

**Bezug:** [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Schärft:** [SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 c), 7 und 8,
[SPEC-256](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 1,
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 2 und 9,
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6,
[SPEC-279](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 1,
[SPEC-299](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
Nr. 6, [SPEC-101](../../../spec/specification.md#spec-101--bootstrap-in-der-jvm-der-anwendung),
[SPEC-514](../../../spec/specification.md#3-defaults-und-konstanten),
[ARC-008](../../../spec/architecture.md#arc-008), [ARC-009](../../../spec/architecture.md#arc-009),
[ARC-103](../../../spec/architecture.md#arc-103).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die Löschung eines Mandanten muss auch Moduldatensätze erreichen. Eine leere Tabelle belegt die Stilllegung
nur, wenn zwischen Prüfung und nächster Registrierung kein Prozess darin schreiben kann. Eine Komposition
verwendet für gewöhnliche Schreibtransaktionen andere Verbindungen als für ihre Initialisierung.

## Entscheidung

1. Jede schreibende Komposition hält für ihre Module nach SPEC-428 Nr. 8 a) eine eigene Bindung beim
   Persistenzadapter. Mehrere Bindungen desselben Moduls sind miteinander verträglich. Vor dem Eintragen und vor
   jedem Modulschreiben erwirbt die Initialisierung die Bindung. Sie schaltet die Komposition erst nach dem Commit
   der Registrierung zum weiteren Schreiben frei. Scheitert die Initialisierung, gibt sie ihre Bindung nach ihren
   Rücknahmen frei. Das reguläre Abschalten lässt aufgenommene Arbeit nach SPEC-428 Nr. 7 enden und schließt die
   Bindung. Nach Fehler in `INITIALIZING` gilt `CREATED`, ein neuer Versuch derselben Komposition erwirbt eine
   frische Bindung. Eine gescheiterte Rücknahme des Brokermerkmals folgt SPEC-428 Nr. 3 d). Bei leerer Modulmenge
   entfallen Sitzung, Portpflicht und Registrierungsphase. Alle übrigen Lebenszyklusschritte gelten weiter.
2. Der Driven Port `ModuleUseStore` in `blf-api` bindet installationsweit. Die Datenhaltung ist gemeinsame Instanz
   für alle Replikate. Jeder schreibfähige Transaktionseinstieg derselben Komposition erwirbt vor fachlicher Arbeit
   einen geteilten Schutz aller gebundenen Artefaktnamen bis Commit oder Rollback und bestätigt **danach** die
   fortbestehende eigene Bindung. Damit schließt sich auch der Übergang von der langlebigen Bindung auf eine
   getrennte Arbeitsverbindung. Verlust dieser Bindung beendet ihre Schreibberechtigung. Ein neuer Prozess mit
   gleichen Artefaktnamen berechtigt den alten nicht. Eine schon erfolgreich geschützte Transaktion darf enden.
3. PostgreSQL hält die Bindung auf einer eigenen physischen Sitzung je schreibender Komposition. Sie hält geteilte
   Sitzungssperren im selben Namensraum wie die Transaktionssperren auf den Artefaktnamen. Der Test der Bindung
   antwortet auf **dieser ursprünglichen Sitzung**, unter Ausschluss der lokalen Freigabe und ohne Wiederverbindung.
   Ein Verbindungsfehler entwertet die Bindung. Der Adapter schließt die Sitzung physisch. Der Server gibt ihre
   Sperren spätestens mit dem erkannten Sitzungsende frei. Dafür wird keine feste Zeit zugesagt. Eine Anwendung
   im Zustand `READY` beginnt beim Erkennen des Verlusts das Abschalten nach SPEC-428 Nr. 7 und wird `CLOSED`.
   Weitere Arbeit schreibt erst eine neu initialisierte Komposition. Bereits geschützte Transaktionen enden nach 2.
4. Ein separater Betreiberlauf mit der Deklaration des Moduls und ohne eigene Laufzeitbindung versucht zuerst
   die ausschließliche Transaktionssperre desselben Artefakts, auch bei fehlender Verzeichniszeile. Bei Belegung
   liefert er sofort `IN_USE`. Unter dieser Sperre und der ausschließlichen Zeilensperre liest er alle Tabellen der
   Ressource, Typen und Relationsarten einschließlich Historie und früherer Layouts, die der installierte Stand
   dem Modul zuordnet, über sämtliche Mandanten. Vollständigkeit setzt den Nachweis nach 6 voraus. Bei Daten,
   fehlendem Nachweis oder unlesbarer Tabelle bleibt das Verzeichnis unverändert (`IN_USE`). Sonst entfernt er den
   Eintrag, liefert nach bestätigtem
   Commit `DEREGISTERED` und protokolliert `INFO` mit dem Artefaktnamen. Bei bereits fehlendem Eintrag gilt unter
   denselben Prüfungen dasselbe Ergebnis. Die leeren Tabellen entfernt der Betreiber. Das Framework führt kein DDL
   aus. Eine Komposition ohne die Deklaration liefert `IN_USE`. Ein unbekannter Commit-Ausgang bleibt ein
   technischer Fehler nach SPEC-441 Nr. 2 d).
5. Die Regeln des Verzeichnisses bleiben bestehen: dieselben Artefakte vor dem ersten Modulschreiben eintragen,
   `keeps_restriction_log` bis zum Austragen erhalten, mit dem Bestand wiederherstellen und beim Anwenden beider
   Protokolle sowie beim Löschen eines Mandanten lesen. Die Laufzeitbindung selbst ist kein wiederherstellbarer
   Datensatz. Bei Einführung der Sperre darf das neue Werkzeug erstmals nach Stilllegung aller schreibenden
   Instanzen mit altem Vertrag verwendet werden. Danach brauchen Kompositionen mit anderen Modulen nicht anzuhalten.
6. Die Schemabereitstellung führt im Installationsbestand einen eigenen Nachweis der Herkunft nach SPEC-256 Nr. 1.
   Der Wiederanwendungskatalog weist Typ/Art und Layout aus. Er belegt weder das liefernde Artefakt noch dessen
   Ressourcentabellen. Der neue Nachweis ordnet sie und die physischen Tabellen des Typs einschließlich Historie,
   Relation und Altstand ihren Artefakten zu. Gemeinsam getragene Tabellen zählen bei jedem belegten Artefakt.
   Für Upgrades und Restore prüft die Bereitstellung Versionen, Ressourcendeklarationen, Providerbindungen und
   Migrationsunterlagen gegen ein unabhängig dem tatsächlich installierten Ausgangsstand zugeordnetes
   vollständiges Inventar einschließlich der Herkunft und gegen das physische Schema. Ohne belastbare Zuordnung
   bleibt das Austragen gesperrt. Die Bereitstellung schließt laufende Bindungen und Werkzeugläufe des betroffenen
   Bestands aus und gibt Schema und Nachweis gemeinsam frei. Ein Restore bringt beides auf denselben Stand.

## Verglichene Alternativen

| Option | Vorteil | Nachteil |
|---|---|---|
| Betreiber hält Prozesse wie bisher an | Keine Änderung am Adapter | Die Datenhaltung kann die Stilllegung nicht bestätigen. |
| Frist seit letztem Lebenszeichen | Keine eigene Sitzung | Eine lange Pause lässt eine schreibbereite Instanz ablaufen. Auch mit Schreibschutz würde das Werkzeug eine nur pausierte Bindung austragen. |
| Sitzung und Schutz der einzelnen Transaktion | Ruhende Instanzen blockieren, unabhängige Arbeitsverbindungen bleiben parallel nutzbar | Eigene Sitzung und eine Bestätigung je schreibfähiger Transaktion. |

## Konsequenzen

Die zusätzliche Sitzung belegt keinen Platz im Arbeitsvorrat. Auch ein Vorrat der Größe eins kann arbeiten.
Datenbank und eigene Verbindungsquelle müssen die zusätzliche Sitzung bereitstellen. Die Bestätigung mehrerer
Arbeitsverbindungen an derselben Sitzung wird serialisiert. Ihr Durchsatz ist vor einem Leistungsversprechen zu messen.
Der Aufwand für den Herkunftsnachweis wächst mit den Zuordnungen zwischen Artefakten und installierten Tabellen
einschließlich Altlayouts. Die Bereitstellung pflegt Metadaten je Schemawechsel. Beim Austragen prüft der Lauf
die zugeordneten Tabellen installationsweit auf mindestens eine Zeile. Es entstehen keine Einträge je fachlicher
Datenzeile und keine Prüfung des Tabellenbestands in der gewöhnlichen Schreibtransaktion. Fehlen einem Betreiber
die historischen Unterlagen, bleibt das Modul im Verzeichnis und für die Mandantenlöschung erforderlich.
Der Bau umfasst den Port, den Referenzadapter, das Testdouble, die Kompositionen, die Vertragsanleitung und den
Umstieg bestehender Adapter. Die Adapterversion folgt SPEC-063 und SPEC-079 bei Inkompatibilität mit einem Release.

## Fitness Function

| Träger | Beobachtung | Make-Target |
|---|---|---|
| Portfall | Zwei unabhängige Bindungen, Verlust einer Bindung, Schutz bis Commit, Wiederanlauf und beide Geltungsräume nach SPEC-441 Nr. 9 | `make contract-test` |
| PostgreSQL-Integration | Physische Sitzungen, unterbrochene Bindung mit weiter funktionierendem Arbeitsvorrat, offener Schreibvorgang und unabhängiges Werkzeug | `make integration-test-blf-persistence-postgresql` |
| Bestandsmigration | In einer alten Sicherung hat dasselbe Artefakt eine Ressourcentabelle und eine inzwischen entfernte Typ-/Relationsdeklaration. Verbliebene Daten allein im Altbestand, auch nur in der Historie: `IN_USE`. Leere Tabellen bei lückenloser Zuordnung: `DEREGISTERED`. Fehlende Herkunft auch bei leeren Tabellen: `IN_USE`. | `make integration-test-blf-persistence-postgresql` |
| Lebenszyklus | Start ohne Module und Port gelingt ohne Sitzung. Nach gescheitertem Binden oder Bestätigen beim Start gelingt ein neuer Versuch derselben Komposition. Verlust nach READY führt zum Stopp und CLOSED. | `make test` |
| Reguläre Komposition | Schreiben des neu gestarteten Replikats nach erneuter Registrierung, alte Bindung bleibt unwirksam, Verzeichniseintrag über Mandanten wirksam | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

Ein Persistenzadapter führt schreibfähige Arbeit außerhalb der geschützten Transaktion aus, oder die
Skalierungsmessung im Profil der schreibenden Komposition verfehlt nach Einführung der Sitzungsbestätigung ihr Ziel.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-20 | Proposed | [slice-560](../planning/in-progress/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md) |
| 2026-12-20 | Accepted. Der Operator nimmt die Entscheidung an und gibt die Spezifikation in Fassung R2 frei. | [Design- und Planreview](../../reviews/2026-12-20-slice-560-architektur-review.md) und [Nachschau](../../reviews/2026-12-20-slice-560-architektur-nachschau.md) |
