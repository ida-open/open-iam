# ADR-0136: Registrierungsunabhängige Bestandslesung beim Löschprotokoll

**Status:** Accepted

**Datum:** 2026-12-20

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-34](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0129](0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 4 und 7 b),
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3.

**Schärft:** [SPEC-125](../../../spec/specification.md#spec-125--relationen-und-löschen) g) (7) und (8),
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 und 9,
[SPEC-120](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[SPEC-256](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 1.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Nach einem Restore kann das Objekt O noch bestehen, obwohl sein Typ T in der startenden Komposition fehlt.
Bei registriertem T kann eine Relation einer dort fehlenden Art R von oder zu O bestehen. Das Modulverzeichnis
kennt Artefaktnamen. Ein Artefakt gleichen Namens kann eine andere Menge von Typen registrieren. Die Menge
seiner Arten belegt außerdem noch keine tatsächlich bestehende Relation zu O.

`DeletionEntry` enthält Mandant, Objektkennung und Löschzeitpunkt. Die Wirkungen richten sich nach dem Stand
der wiederhergestellten Datenhaltung. `ObjectStore.typeOf` liefert höchstens den Typ. `RelationStore.bySource`
und `byTarget` setzen die Art voraus. Ein Blick allein auf die beim Start registrierten Tabellen ließe einen
Prozess das Objekt für gelöscht halten oder vor der Entfernung zu wenige Wirkungen anwenden.

## Entscheidung

Der bestehende Port `ObjectStoreDeletions` erhält eine gemeinsame, transaktionsgebundene Leseoperation.
Die Sperrplanung verwendet zunächst `ObjectStore.typeOf` in einer eigenen Lesetransaktion. Sie ermittelt den
gespeicherten Typ auch bei eingeschränkter Registrierung und nimmt keine Objektzeilensperre. Sie entscheidet
weder über das Bestehen bei der Löschung noch über die Zulässigkeit der Registrierung. So kann der Teilnehmer
in der anschließenden Anwendungstransaktion die Sperren passend zum geplanten Löschziel nehmen, etwa die
Revisionssperren einer Identität. Vor der Objektzeilensperre stehen die nach SPEC-386 Nr. 6 früheren Sperren.
An der vorgesehenen Stelle prüft der Speicher die tatsächlichen Objekt- und Relationszeilen des Mandanten.
Er sperrt eine vorhandene Objektzeile exklusiv und hält sie bis zum Transaktionsende. Die Antwort unterscheidet
ein fehlendes Objekt von einem vorhandenen Objekt mit seinem Typ und der gegebenenfalls leeren Menge
tatsächlich beteiligter Relationsarten. Ein- und ausgehende Kanten zählen gleichermaßen. Für den Befund
fehlender Registrierung gilt der Fehlervertrag aus SPEC-125 g) (8). Eine vollständig mögliche Lesung ist
Voraussetzung für die Aussage, das Objekt fehle. Unlesbare oder unvollständige Grundlagen führen vor einem
Aufruf von `replayDeletion` zum Fehler. Ein fehlender oder unfertiger Nachweis nach erfolgreicher Lesung
ist der fachliche Einrichtungsfehler. Ein nicht lesbarer Katalog, insbesondere eine fehlende Tabelle, ist
ein technischer Speicherfehler nach SPEC-441 Nr. 2 h) (5), d) und e). Besteht das Objekt unter der Sperre mit einem Typ,
für den die Vorablesung keine Sperren geplant hatte, rollt der Versuch mit allen Sperrfolgen zurück. Ein neuer
Versuch plant neu. Das Budget für den ganzen Eintrag folgt SPEC-441 Nr. 2 e). Fehlt das Objekt unter der Sperre,
endet der Eintrag ohne Teilnehmerwirkung und ohne festgeschriebene Änderungen an den Revisionszählern.

PostgreSQL hält die fachlichen Kennungen und unterstützten Tabellenlayouts des installierten Schemas in einem
Installationskatalog. Der Bereitstellungsschritt kennt die Zuordnung aus den Typdeklarationen und den
Migrationsartefakten. Verwendet die Referenz ein älteres Layout, muss der Katalog auch dieses Layout ausweisen.
Der Adapter kann so die vorhandene Objektzeile sperren und beide Enden der Relationszeilen lesen, auch wenn
der aktuelle Typkatalog den fachlichen Namen nicht führt. Ergebnis und Eingabe sind mandantengebunden.
Der Katalog enthält keine Objekt-, Relationsinstanz- oder Personenkennungen, Attributwerte oder Mandantendaten.
Solche Kennungen bleiben in den regulären Tabellen und folgen deren Lösch- und Aufbewahrungsregeln.
Die gelesenen Kennungen werden nicht als neue Liste außerhalb der Sicherung geführt.

Die Migration nimmt nur vollständig belegte Schemaausgangsstände an. Ein neuer Stand wird erst für den
Betrieb freigegeben, wenn sein Katalog und alle zugehörigen Tabellen zueinander passen. Während der Umstellung
darf kein Schreiber einen abweichenden Schemastand verwenden. Die referenzeigene Schemamigration folgt
SPEC-282, fremde Anwendungen binden ihre eigene Bereitstellung ein. Keine Initialisierung ergänzt den Katalog
aus ihrer zufälligen Auswahl von Modulen. Ein Restore bringt den Katalog mit den Datentabellen zurück.
Bei einer älteren Sicherung kommt der Nachweis aus den zu ihr gehörenden, vollständigen Migrationsunterlagen.
Die Prüfung vergleicht den zur Übernahme vorgesehenen Bestand mit dem unabhängig dem Sicherungsstand
zugeordneten Installationsinventar. Fehlen die Unterlagen oder fehlt in der Übernahme eine früher installierte
Art, wird kein vollständiger Nachweis ausgestellt. Ein tatsächlich fehlender Typ und eine
technisch fehlende Grundlage für die Bestimmung bleiben unterscheidbar.

## Verglichene Alternativen

| Verfahren | Auswirkung |
|---|---|
| Installierte Layouts verzeichnen und vorhandene Zeilen lesen | Die Zuordnung zu Objekt und Mandant bleibt allein in den Fachtabellen. Der Aufwand der Lesung wächst mit der Zahl installierter Typen und Arten. |
| Zusätzliches Inventar jeder Objekt- und Relationsinstanz | Schnelle direkte Abfrage. Jeder Schreib- und Löschweg muss personenbezogene Objekt- und Endpunktkennungen zusätzlich konsistent halten. Auch dieser Weg benötigt einen vollständigen Altbestandsnachweis. |
| Aktuelles Modulverzeichnis und laufende Typregistrierung verwenden | Aus beiden ist eine früher installierte, aktuell nicht registrierte Art bei tatsächlich vorhandener Kante nicht ableitbar. |
| Archiv um Typ und Relationsarten des gelöschten Objekts erweitern | Der Stand beim ursprünglichen Löschen kann vom Wiederherstellungsstand abweichen. Bestehende Archive liefern diese Angaben ebenfalls nicht. |

## Konsequenzen

Die Schemabereitstellung verantwortet die Vollständigkeit des Layoutkatalogs. PostgreSQL prüft beim Start keine
Datenbankstruktur und führt kein DDL aus. Andere Speicher können die verlangte Lesung aus ihren eigenen Daten
erfüllen. Die zusätzliche Operation am bestehenden öffentlichen Port erweitert die Pflichten eigener Adapter.
Der API-Diff und das Testkit gehören zur Lieferung. Eine inkompatible Änderung braucht die Versionsentscheidung
nach [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
Eine Standardimplementierung mit der aktuellen Registrierung erfüllte den Vertrag nicht.

## Fitness Function

| Fall | Beobachtung | Make-Target |
|---|---|---|
| `PERS-CT-22`: vorhandenes und wirklich fehlendes Objekt | Auch bei eingeschränkter Registrierung liefert der Speicher den gespeicherten Typ. Nur bei fehlendem Objekt liefert er `null`. Ohne beteiligte Relation ist die Artenmenge leer. | `make contract-test` |
| `PERS-CT-22`: eingehende, ausgehende und Selbstrelation, mehrere Kanten gleicher Art, anderer Mandant | Das Ergebnis nennt genau die beteiligten Arten des Mandanten, jede einmal. Eine deklarierte Art ohne Kante zu O fehlt. | `make contract-test` |
| Fehlender Objekttyp, fehlende Art einzeln in beiden Richtungen | PostgreSQL mit echten Zeilen und eingeschränkter Typregistrierung, Module vollständig gebunden. Nach den nötigen Teilnehmersperren und vor dem ersten Aufruf von `replayDeletion` endet die Initialisierung mit `PORT_NOT_CONFIGURED` und der konkreten Kennung. Objekt, Relationszeilen und Protokoll bleiben unverändert. | `make integration-test`, `make e2e-embedded` |
| Sperrplanung bei Identity | Gespeicherter Typ `identity` aus der Vorablesung: Teilnehmer erhält das typisierte Löschziel vor der Objektzeilensperre. Ein Fehler wegen fehlender Registrierung rollt auch die Revisionsänderungen zurück. | `make integration-test` |
| Verschwinden nach der Vorablesung | Die erste Anwendung sieht nach ihren Sperren das inzwischen gelöschte Objekt nicht mehr. Der Eintrag endet ohne erneute Wirkung und ohne bleibende Revisionsänderung. Ein erst nach leerer Vorablesung gefundenes Objekt erzwingt die Neuplanung mit seinem Typ. | `make integration-test` |
| Katalogfehler | Tabelle technisch nicht lesbar oder fehlend: `UNAVAILABLE` und `PERSISTENCE_UNAVAILABLE`. Tabelle lesbar, Einrichtungsnachweis fehlt: `INSTALLATION_CONFIGURATION_INVALID`, Parameter `replaySubjectCatalog`. Kein `replayDeletion` in beiden Fällen. | `make integration-test` |
| Negativfall der Übernahme | Sicherung mit Daten in früherer Typtabelle T. Die formal gültigen Unterlagen der aktuellen Version lassen T weg. Das zur Sicherung gehörende Inventar weist T aus: Übernahme abgebrochen, kein vollständiger Einrichtungsnachweis, keine Freigabe. Mit vollständigen Unterlagen liefert die anschließende Lesung T. | `make integration-test` |
| Öffentlicher Aufbau für Drittadapter | Zwei unabhängig konfigurierte Lesekompositionen auf denselben zuvor festgeschriebenen Daten: einmal ohne Objekttyp, einmal mit Objekttyp ohne beteiligte Relationsart. Beide liefern den fachlich vorhandenen Bestand. | `make contract-test` |
| Migration und Restore | Älterer Stand mit vollständig belegten Layouts liefert dieselben Aspekte vor und nach Restore. Ohne vollständige Einrichtung scheitert die Bestandslesung auch bei leerem Suchergebnis. Ein später hinzugekommenes oder inzwischen entferntes Layout wird gemäß dem wiederhergestellten Stand behandelt. | `make integration-test` |
| Sperre, Commit und Rollback | Zweite Transaktion kann die gefundene Objektzeile bis zum Ende der ersten nicht löschen. Vor dem Commit verworfene Änderungen werden bei der nächsten Lesung nicht als Bestand gemeldet. | `make integration-test` |

## Re-Evaluierungs-Trigger

Ein unterstützter Speicher kann bestehende Objekte und Relationen aus einem vorher vollständig bekannten
Layout mit den bisherigen fachlichen Kennungen nicht adressieren, oder Messungen im Löschlauf belegen, dass
die Suche über die installierten Arten eine geltende Laufzeitgrenze verletzt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-20 | Proposed | `slice-564` |
| 2026-12-20 | Accepted. Der Operator nimmt die Entscheidung an und gibt die Spezifikation in Fassung R2 frei. | [Design-Review](../../reviews/2026-12-20-slice-564-bindungsnachweis-spec-review.md) und [Nachschau](../../reviews/2026-12-20-slice-564-bindungsnachweis-spec-nachschau.md) |
