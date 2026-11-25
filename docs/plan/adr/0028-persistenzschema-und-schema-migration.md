# ADR-0028: Persistenzschema und Schema-Migration des JDBC-Adapters

**Status:** Proposed

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0020](0020-persistenz-und-messagingprodukt.md), [ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md),
[ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)

**Schärft:** [`ARC-064`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung),
[`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates),
[`SPEC-259`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-263`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-265`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle),
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators),
[`SPEC-086`](../../../spec/spezifikation.md#spec-086--testumgebung-und-runtime-matrix),
[`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)

## Kontext

[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) verlangt, dass das physische Schema
des Persistenzadapters aus den registrierten Typen abgeleitet und über ein versioniertes, wiederholbares
Migrationsverfahren eingespielt wird; beim Start prüft der Adapter die Version und startet bei Abweichung nicht. Das
Schema folgt den registrierten Typen ([ADR-0002](0002-code-first-objektmodell.md)): Eine Änderung eines Typs ändert
die Tabellen, Spalten, Indizes und Eindeutigkeiten. Eine eigene Persistenz anstelle des mitgelieferten Adapters
erfüllt dieselben Port-Verträge
([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wie sie ihr Schema anlegt
und migriert, legt das Framework nicht fest, und das ableitbare Schema liegt als Hilfsartefakt vor. Für jede
Persistenz gilt [`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen)
d). Das Projekt läuft Docker-only, und jedes Werkzeug im Build und im Betrieb ist per Digest bzw. SHA-256 gepinnt
([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien)). Die Wahl der
Werkzeuge gehört nur in die Beispielimplementierung, die Referenzanwendung
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)), nicht in das
Framework; für den Runner der Skripte legt [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) das mit einem
Port fest, und für den Generator der Skripte entscheidet es diese ADR (Teilentscheidung 5); welches Werkzeug die
Referenzanwendung als Generator einsetzt, steht in [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md).

Ein Aufzählungstyp (`ENUM`) trägt eine Werteliste, die sich mit den Typen ändert. Setzt nur die UnitOfWork sie durch,
nimmt die Datenbank von einem Schreiber an ihr vorbei jeden Text an. Setzt die Datenbank sie mit einem CHECK durch,
muss jede Änderung der Liste als erzeugtes Skript den alten CHECK ersetzen, Datei gegen Datei ohne Blick auf eine
Datenbank. Das gelingt, wenn die Datei den CHECK unter einem Namen führt, den die Ableitung festlegt: Das Skript löst
ihn unter diesem Namen. Führt die Datei den Namen nicht, vergibt ihn die Datenbank, und ein Generator, der ohne
Datenbank arbeitet, kennt ihn nicht und kann den alten CHECK nicht lösen. Wie ein bestimmter Generator damit umgeht,
steht bei der Referenzbestückung ([ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)).

Entscheidungsdruck: Ohne ein festgelegtes Verfahren entstünde in jeder Installation ein eigenes Schema, die Version
von Typen und Datenbank ließe sich nicht prüfen, und eine inkompatible Typänderung träfe die Datenbank erst im
Betrieb. Eine Fehlentscheidung betrifft Daten: Eine falsch erzeugte Migration kann Spalten entfernen oder die
Datenbank in einem Teilzustand lassen. Hinzu kommt, was ins ausgelieferte Image gehört: Ein Werkzeug, das die DDL nur
erzeugt, braucht der Lauf der Schema-App nicht, und als Bestandteil eines ausgelieferten Images unterläge jede seiner
Abhängigkeiten der Lizenzpolicy ([`SPEC-196`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Wer den
Generator im Framework festschreibt, bindet zudem jede Installation an dessen Lieferkette und macht seine Grenzen zu
Regeln des Frameworks. Die Grenzen wandern mit der Version des Werkzeugs, und ein Framework, das sie zu seinen Regeln
machte, trüge sie mit.

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei im neutralen Schemaformat (Version `1.0`, Quelle: Anwenderhandbuch von
d-migrate, Anhang F) aus den Snapshots, die Erzeugung der DDL als versionierte Skripte im Build durch einen
austauschbaren Skriptgenerator hinter einem Vertrag des Frameworks (Container per Digest, ohne Datenbank und ohne
Netz) und die Ausführung dieser Skripte über den austauschbaren Port `SchemaMigrationRunner` im Image der Schema-App,
die selbst migriert, mit einem Versionszeichen in der Datenbank, das der Adapter beim Start und beim Nachladen prüft,
ohne selbst DDL auszuführen**. Den Vertrag des Generators begründet die fünfte Teilentscheidung unten
([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)), den Port und die Wahl des
Runners [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md), die Wahl des Generators der Referenzanwendung
[ADR-0034](0034-referenzbestueckung-der-schema-skripte.md). Das Framework liest die Struktur der Datenbank nicht
zurück (sechste Teilentscheidung unten); der Dialekt der Persistenz ist ein Parameter der Bestückung.

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs) und bildet den Digest über die Bytes
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Einen
Aufzählungstyp bildet sie nach der zweiten Teilentscheidung als Textspalte mit einem benannten CHECK ab, die Spalte
eines pseudonymisierten Attributs nach der vierten als `text` ohne `max_length`. Im Build erzeugt der Generator die
Skripte mit den Operationen des Vertrags: den Anfangsstand als vollständiges DDL der Schemadatei mit `initial`, jeden
Folgestand mit `diff` als Differenz gegen die Datei des Stands des letzten Skripts vor dieser Phase (für `contract`
gegen die Datei von `expand` desselben Release), Datei gegen Datei ohne Datenbank
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2, SPEC-295 Nr. 2). Dass
zwei Erzeugungen byte-gleiche Skripte und Berichte ergeben, verlangt `GEN-01`, und `make schema-check` prüft es in
jedem Lauf selbst ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)). Name und Ablage
der Skripte (`V<n>__<d>.sql`) sind eine eigene Festlegung der Spezifikation, die `make schema-scripts` über die
Ausgabepfade setzt; ein Runner erhält Nummer, Name und Inhalt über den Port. Die Skripte liegen im Repository, sind im
Pull Request prüfbar und tragen ihren SHA-256 im Manifest und im Release-Nachweis
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Das Image der Schema-App ([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)) enthält einen Runner
hinter dem Port, den JDBC-Treiber, die Skripte und das Manifest, aber keinen Skriptgenerator (SPEC-295 Nr. 1);
Artefakte und Images sind per SHA-256 bzw. Digest gepinnt
([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
Die Wahl des Runners begründet [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md), die Wahl des Generators
der Referenzanwendung [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md). Die Schema-App prüft vor jeder
Änderung die Skripte, den Verlauf des Runners und die Struktur, lässt den Runner `migrate` ausführen und schreibt
danach das Versionszeichen; der Verlauf des Runners ersetzt das Versionszeichen der Anwendung nicht, denn dieses
bindet den Digest des Persistenzschemas und die Prüfsummen der angewendeten Skripte. Die Rolle mit DDL-Rechten gehört
der Schema-App. Das Framework führt im Prozess der Anwendung nie DDL aus und braucht dort keine DDL-Rechte
([`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) a)); welche
Rechte der Betreiber der Rolle gibt, mit der die Anwendung verbunden ist, legt das Framework nicht fest. Destruktive
Operationen sind ohne ausdrückliche Freigabe nicht ausführbar
([`SPEC-264`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Der Port kennt keinen Befehl zum Zurücknehmen von Skripten. Eine Rücknahme ist deshalb eine Vorwärtskorrektur: Ein
Release mit dem früheren Stand der Typmodule erzeugt die Differenz als neues Skript, wenn die Rücknahme zugelassen ist
([ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md)). Ob ein Stand früher ist, entscheiden die
Snapshot-Versionen der Typen, die das Manifest je Stand führt, nicht der Digest der Schemadatei
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2 und Nr. 7): Eine
Rücknahme, die nur Snapshots ändert, hat kein Skript, und ein Vorwärts-Release, dessen Schemadatei der eines früheren
Stands gleicht, ist keine Rücknahme. Die Rücknahme setzt den Stand voraus, den sie zurücknimmt: Steht außer ihrem
Skript ein weiteres aus, weist die Schema-App sie vor jeder Änderung mit `SCHEMA_MIGRATION_BLOCKED` ab
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 c)). Erst nach dem
erfolgreichen Skript setzt sie das Versionszeichen und veröffentlicht die Snapshots des früheren Stands mit dem Grund
`ROLLBACK` im Lebenszyklus des Snapshots, den das Nachladen liest. Bestand, der eine Bedingung des früheren Stands
verletzt, weist sie vor jeder Änderung ab: Was die Datenbank nicht selbst erzwingt, zählt sie vorab (Nr. 7 g)), eine
verengte Länge eines pseudonymisierten Attributs weist sie stets ab (Nr. 7 h)), und scheitert das Skript an Bestand,
den die Datenbank prüft, bleiben Versionszeichen, Snapshots und Bestand unverändert (Nr. 7 d)). Eine Rücknahme, deren
Differenz der Generator nicht erzeugt, entsteht nicht: Er meldet `BLOCKED`, und Stufe 2 endet mit `FAIL` und
`SCHEMA_GENERATION_BLOCKED`, übernimmt Grund und Diagnosen des Generators und erzeugt kein Skript (Nr. 7 b) und Nr. 4,
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)). Welche
Gegenrichtung er nicht erzeugen wird, meldet der Generator schon beim Erzeugen des Vorwärtsskripts (`irreversible`,
`GEN-08`), und Manifest, `plan` und Bericht der Schema-App weisen das Skript damit vorab als nicht umkehrbar aus
([`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4). Das Rücknahme-Skript des Generators
liegt als Artefakt bei, die Schema-App führt es nie aus. Die Schema-App migriert das Schema des mitgelieferten
Adapters; wie eine eigene Persistenz ihr Schema anlegt und migriert, legt das Framework nicht fest, es verlangt nur
die Port-Verträge ([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)), und die
Skripte liegen dafür als Hilfsartefakt vor.

**Aufzählungstyp (Teilentscheidung 2).** Die Schemadatei führt die Spalte eines `ENUM` als `type: text` und in
`constraints` ihrer Tabelle genau einen benannten CHECK `{ name: ck_<spalte>, type: check, expression: "<spalte> IN
('A', 'B')" }`, also `ck_a_<attributeId>`, mit den Werten aufsteigend nach der Bytefolge ihrer Namen in UTF-8; `type:
enum` und `custom_types` führt sie nicht
([`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 11 a); Gründe in
den Optionen B bis D unten). Die Reihenfolge der Deklaration führt nur der Snapshot (`enumValues`), und die UnitOfWork
prüft die Werteliste zusätzlich. Den Namen legt die Ableitung fest, nicht der Dialekt: Er ist je Tabelle eindeutig,
weil `attributeId` je Typ eindeutig ist, und hat höchstens 45 Byte
([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)). Weil der Ausdruck die Namen der Konstanten
als Zeichenketten in SQL trägt, entsprechen sie `[A-Za-z][A-Za-z0-9_]*`
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 2). Jeder Generator
behandelt diesen CHECK als Werteliste der Spalte (`GEN-04`): Eine geänderte Liste ergibt in Stufe 2 `DROP CONSTRAINT`
und `ADD CONSTRAINT` unter dem Namen, das Rücknahme-Skript dasselbe mit der alten Liste, beides mit `destructiveCount`
0; eine reine Umordnung der Konstanten ändert die Datei nicht und erzeugt kein Skript, nur einen neuen Snapshot (Nr.
11 b) und c)). Die Datei eines Stands unter `schema/states/`, gegen die Stufe 2 das nächste Skript erzeugt, ist
byte-gleich `schema.yaml` dieses Stands; ihr SHA-256 ist der `persistenceSchemaDigest` ihres Skripts, sie liegt im
Image der Schema-App, und die Schema-App prüft sie vor jedem Datenbankzugriff gegen diesen Digest
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4 (a)). Je `ENUM`-Spalte
führt die Datei den CHECK `ck_<spalte>`; ob die Datenbank ihn mit derselben Wertemenge trägt, prüft der Vergleich des
Betreibers (`compare`, Teilentscheidung 6), der die Wertelisten als Menge vergleicht, weil ein Katalog die Liste in
anderer Schreibweise wiedergeben kann; ein fehlender CHECK, einer mit anderer Wertemenge und einer, den die Datei
nicht führt, sind eine Abweichung.

**Geänderte Werteliste (Teilentscheidung 3).** Ein zusätzlicher Wert ist kompatibel (ein Skript ohne destruktive
Operation, ohne Freigabe); eine andere Reihenfolge ergibt eine neue Version des Snapshots und kein Skript, weil die
Schemadatei die Werte sortiert führt. Ein entfernter oder umbenannter Wert ist inkompatibel und braucht in der
Migrationsstrategie den Schritt `REPLACE_VALUE(attributeId, von, nach)`, der Bestandswerte auf einen Wert der neuen
Liste setzt, oder `DROP` des Attributs; ohne beides ist er `SCHEMA_INCOMPATIBLE`
([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie) Nr.
3 und Nr. 4). `REPLACE_VALUE` läuft als Migrationslauf zwischen `expand`, dessen CHECK die Vereinigung beider Listen
führt, und `contract`, der verengt (SPEC-256 Nr. 9). Ein entfernter Wert ist nicht destruktiv im Sinn von
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen): Trägt Bestand ihn noch, etwa bei
einer Rücknahme, scheitert das Skript, wird in seiner Transaktion zurückgerollt und endet mit
`SCHEMA_MIGRATION_BLOCKED`; der alte CHECK bleibt stehen.

**`compare` als optionaler Betreiberschritt.** Außerhalb der fünf Stufen kann der Betreiber die Datenbank mit `make
schema-verify` gegen die Datei des aktiven Stands vergleichen, wenn der Generator der Bestückung die optionale
Fähigkeit `compare` des Vertrags anbietet (SPEC-295 Nr. 2); die Datei (`states/S<n>__<d>.yaml`, byte-gleich
`schema.yaml`) erhält er als Release-Artefakt
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2 und Nr. 6). Der Schritt
ist optional, gehört nicht zum Lauf der Schema-App, ist keine Prüfung des Frameworks und hat eine eigene
Vertrauensgrenze: Er ruft das per Digest gepinnte Image des Generators in einem eigenen Container auf, mit
Zugangsdaten über eine Referenz, nie im Klartext, und mit einer eigenen Rolle, die nur liest (`GEN-10`, SPEC-257 Nr. 2
a)). Die Prüfung des Datenbankschemas auf Abweichung liegt beim Betreiber; dieser Schritt ist eine Möglichkeit dafür.
Wie der Generator der Bestückung den Schritt erfüllt und welche Rechte die Rolle dort hat, steht bei der
Referenzbestückung ([ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)).

**Spalte eines pseudonymisierten Attributs (Teilentscheidung 4).** Die Spalte eines pseudonymisierten Attributs ist
`text` ohne `max_length`, auch bei `@Size(max)` am Attribut
([`SPEC-254`](../../../spec/spezifikation.md#spec-254--datentypen-und-typabbildung)). Sie trägt nur die Form, deren
Länge ihr Format auf höchstens 111 Zeichen begrenzt; `PSEUDONYM_COLUMN_MAX_LENGTH` gilt nur für die Spalte `form` der
Formtabelle ([`SPEC-263`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 10), und `@Size`
prüft die UnitOfWork am Klartext (SPEC-254 Nr. 2). Ein zulässiger Wechsel von `pseudonymization`
([`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel)
Nr. 1) lässt die Spalte damit unverändert oder entfernt die `max_length` eines vorigen `@Size(max)`. Beides ist keine
Verengung der Spalte, und keine Verengung verlangt der Wechsel von einem Generator. Hätte die Spalte eine feste Länge,
bekäme ein Text ohne `@Size(max)` beim Wechsel eine neue `max_length`, eine Verengung, die ein Generator ohne eigenes
Overlay nicht erzeugen muss.

**Generator hinter einem Vertrag (Teilentscheidung 5).** Das Framework legt den Generator der Skripte nicht fest,
sondern einen Vertrag, den jeder Generator erfüllt
([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators)): ein Schritt des Builds in einem
Container per Digest, ohne Datenbank und ohne Netz (Nr. 1), mit den Operationen `initial` und `diff` und der
optionalen Fähigkeit `compare` (Nr. 2), einem Bericht mit festen Feldern, darunter `operationsTotal`,
`destructiveCount`, `planFullyRollbackable` und `irreversible` (Nr. 3), dem Ergebnis `PASS`, `BLOCKED` oder `ERROR`
und der geschlossenen Regelmenge `GEN-01` bis `GEN-10` (Nr. 4). Die Fälle der Regeln laufen in `make contract-test`
gegen den Generator der Bestückung und gegen einen Test-Generator aus `blf-testing` (Nr. 5 und Nr. 6), und
`SCHEMA-E2E-032` zeigt mit beiden Generatoren für dieselben Typmodule eine Datenbank ohne Unterschied im Vergleich der
Struktur mit der Datei des Stands, mit gleichem `persistenceSchemaDigest`, gleichen Snapshots und gleicher `version`
([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)). Meldet der Generator
`BLOCKED`, endet Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`, ohne Skript und mit unverändertem Manifest
(SPEC-257 Nr. 4,
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)). Die
Wahl des Werkzeugs trifft wie beim Runner ([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)) nur die
Bestückung der Referenzanwendung ([ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)). Die
Betriebsadapter-Artefakte und die übrigen veröffentlichten Artefakte legen keinen Generator fest.

Vier Festlegungen gehören dazu. Erstens bleibt das Format der Schemadatei das neutrale Schemaformat von d-migrate,
Version `1.0`, als Format des Frameworks mit seiner Quelle
([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)); ein eigenes
Format brauchte einen eigenen Generator oder eine Übersetzung in ein Format, das ein Generator liest. Innerhalb des
Formats führt die Schemadatei eine Werteliste als `text` mit `ck_<spalte>` (Teilentscheidung 2), weil ein Generator
ohne Datenbank den alten CHECK nur unter einem Namen lösen kann, den die Datei führt, und weil nicht jede Änderung der
Werte eines benannten Typs als DDL aus zwei Dateien entsteht. Der Vertrag macht die gewählte Form für jeden Generator
verbindlich (`GEN-04`). Zweitens ist die Kompatibilität eine fachliche Regel der Ableitung, keine Fähigkeit des
Generators
([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie) Nr.
3): Eine Erweiterung von `@Decimal`, bei der `scale` nicht kleiner wird und die Stellen vor dem Komma (`precision −
scale`) nicht weniger werden, ist kompatibel, jede andere Änderung von `@Decimal` inkompatibel. Erzeugt der Generator
eine kompatible Änderung nicht, meldet er `BLOCKED` (`GEN-06`). `SCHEMA-E2E-031` prüft es mit `@Decimal(12, 4)` nach
`@Decimal(14, 4)` und mit der Verengung von `@Decimal(14, 4)` auf `@Decimal(12, 4)`, die Stufe 2 mit
`SCHEMA_GENERATION_BLOCKED` beendet. Drittens meldet der Generator die Umkehrbarkeit (`irreversible`, `GEN-08`), nicht
eine eigene Vorprüfung von Stufe 2; Stufe 2 übernimmt Grund und Diagnose des Generators und ergänzt Typ und Attribut
aus der Zuordnung der Ableitung (SPEC-257 Nr. 4). Viertens ist `compare` optional, und `make schema-verify` nutzt es
nur, wenn der Generator der Bestückung es anbietet (oben).

**Keine Strukturprüfung im Framework (Teilentscheidung 6).** Das Framework liest die Struktur der Datenbank nicht
zurück: Es gibt keinen Port `SchemaStructureReader`, keinen Leser je Dialekt und keine Vertragsfälle dafür. Das
Lastenheft lässt den Negativfall der Abweichung außerhalb des Verfahrens („wird die Abweichung gemeldet“) vom
Migrationsverfahren des Betreibers oder von der Prüfung des Betreibers erfüllen
([`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)); es verlangt nicht, dass die
Schema-App jede Struktur zurückliest. Die Prüfung des Betreibers ist der optionale Schritt `make schema-verify`
([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2): Bietet der Generator
der Bestückung `compare` an, vergleicht er die Datei des aktiven Stands mit der Datenbank. Das Framework prüft beim
Start und beim Nachladen nur das Versionszeichen gegen den Digest der Typen und schreibt das Versionszeichen erst nach
dem erfolgreichen `migrate` des Runners.

Der zeitliche Ablauf in den fünf Stufen Ableiten, Skripte, Image, Lauf der Schema-App und Start des Frameworks, mit den
Akteuren und der Rollentrennung, steht in der Sicht
([Typregistrierung, Schema-App und
Persistenzschema](../../../spec/architecture.md#typregistrierung-schema-app-und-persistenzschema--arc-063-bis-arc-068)).

## Verglichene Alternativen

Teilentscheidung 1: Wie entsteht die Migration, und wo läuft sie?

| Option | Pro | Contra |
|---|---|---|
| **A — Schemadatei ableiten, ein Skriptgenerator hinter einem Vertrag erzeugt im Build die Skripte, ein Runner führt sie in der Schema-App aus (gewählt)** | Ein neutrales Format statt DDL je Dialekt; die DDL ist lesbares SQL im Pull Request und als Artefakt mit SHA-256 festgelegt; das Image trägt kein Erzeugungswerkzeug und damit keine seiner Abhängigkeiten, nur den JDBC-Treiber des Persistenzprodukts; Generator und Runner sind austauschbar (Teilentscheidung 5, ADR-0032); bei eigener Persistenz liegen die Skripte als Hilfsartefakt vor; im Lauf der Schema-App hat der Generator keine Verbindung zur Datenbank | Zwei Werkzeuge in der Kette, je hinter einem Vertrag bzw. Port; das Format ist das eines fremden Werkzeugs (`schema_format: "1.0"`, AH Anhang F.1) und kann sich ändern; keine Rücknahme durch den Port; der Plan entsteht Datei gegen Datei ohne Blick auf eine Datenbank, ein Zustand außerhalb des Verfahrens fließt nicht ein; was der Generator der Bestückung nicht erzeugt, endet in Stufe 2 mit `FAIL`, und eine Gegenrichtung, die er nicht erzeugt, macht das Skript nicht umkehrbar; das Framework prüft keine Typen (Typen prüft nur der optionale Betreiberschritt `make schema-verify`); die Byte-Gleichheit verlangt der Vertrag (`GEN-01`), und `make schema-check` prüft sie in jedem Lauf selbst, weil nicht jedes Werkzeug sie für jede Operation zusagt; die Werkzeugrisiken des Generators der Referenz stehen in ADR-0034 |
| B — Handgeschriebene Flyway- oder Liquibase-Skripte | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; kein Plan mit Risikoklassifikation; Rücknahme nur, soweit selbst geschrieben |
| C — Dieselbe Erzeugung, ein bestimmtes Ausführungswerkzeug (Flyway oder Liquibase) fest im Framework | Ein Werkzeug, kein Port | Jede Installation erbt Edition, Lizenz und Lieferkette dieses Werkzeugs; ein Wechsel ist eine Änderung des Frameworks; Vergleich und Begründung der Port-Lösung in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) |
| D — Den Generator im Image der Schema-App ausführen (etwa als Native Binary oder Fat JAR) | Plan gegen die echte Datenbank, Vergleich von Schema und Datenbank, Rücknahme mit Prüfung des Zielzustands, ein Werkzeug statt zwei | Das privilegierte Image trüge den Generator mit seinen Abhängigkeiten, die als Bestandteil eines ausgelieferten Images der Lizenzpolicy unterlägen (SPEC-196); mehrere Artefaktformen mit eigenen E2E-Läufen; ein Werkzeug, dessen Lieferkette das Framework nicht festlegt, im privilegierten Betrieb |
| E — Den Generator als Container aus der Schema-App aufrufen | Der Digest ist einfach zu pinnen | Die Schema-App läuft selbst in einem Container: Sie bräuchte einen Container-Daemon oder dessen Socket (Docker-in-Docker) und damit weitreichende Rechte; eine zusätzliche Vertrauensgrenze; ein zweiter Container im Ablauf des Release |
| F — Schemagenerierung durch ein ORM (etwa Hibernate) | Kein eigenes Werkzeug; das Schema folgt den Entitäten | Das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit gibt dem Betrieb der Anwendung DDL-Rechte und liefert keinen Plan, keinen Vergleich und keine Rücknahme |
| G — Eigener DDL-Generator im Adapter | Volle Kontrolle, keine Fremdabhängigkeit | Wir bauen und warten Planung, Diff und Abweichungsprüfung selbst; jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant |
| H — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht, und die Abweichungsprüfung entfällt |

Teilentscheidung 2: Wie bildet die Schemadatei einen Aufzählungstyp ab? Die Option betrifft das Format, das jeder
Generator liest; wie d-migrate als Generator der Referenzbestückung mit den Formen umgeht, belegt
[ADR-0034](0034-referenzbestueckung-der-schema-skripte.md), und `GEN-04` macht die gewählte Behandlung für jeden
Generator verbindlich.

| Option | Pro | Contra |
|---|---|---|
| **A — `text` mit genau einem benannten CHECK `ck_<spalte>` in `constraints` der Schemadatei, Werte sortiert (gewählt)** | Die Datenbank setzt die Werteliste durch, auch gegen einen Schreiber an der UnitOfWork vorbei; den Namen legt die Ableitung fest, er ist je Tabelle eindeutig und kurz (höchstens 45 Byte), kein Name der Datenbank; die Datei eines Stands ist sein `schema.yaml`, ohne zweite Form und ohne eigenen SHA-256; der Generator erzeugt alle Anweisungen nach `GEN-04` (`DROP CONSTRAINT` und `ADD CONSTRAINT` unter dem Namen, Rückweg spiegelbildlich, `destructiveCount` 0), das Framework kein eigenes DDL; derselbe Wertevorrat in anderer Schreibweise des Katalogs ergibt keine Änderung; ein zusätzlicher Wert braucht keine Freigabe, eine Umordnung erzeugt kein Skript | Verlangt von jedem Generator die Regel `GEN-04`; der CHECK trägt einen SQL-Ausdruck (`<spalte> IN (…)`), der vom Dialekt abhängt, eine Ausnahme von der Regel „Prüfung statt Constraint“ (SPEC-254 Nr. 2); die Namen der Konstanten sind auf `[A-Za-z][A-Za-z0-9_]*` begrenzt; das Anlegen eines CHECK prüft jede Zeile der Tabelle und kann je nach Dialekt Zugriffe sperren (SPEC-256 Nr. 11 d)) |
| B — `type: enum` mit `values` (Inline) und eine Katalogform je Stand mit dem Namen, den die Datenbank dem unbenannten CHECK gibt | Die Schemadatei bleibt frei von SQL-Ausdrücken | Zwei Formen je Stand (`schema.yaml` und Katalogform mit eigenem SHA-256); stützt sich auf den Namen, den die Datenbank vergibt: in PostgreSQL `obj_<typeId>_a_<attributeId>_check`, der nur mit höchstens 50 Byte für `typeId` und `attributeId` in 63 Byte passt und nicht kollisionsfrei ist (Typ `foo` mit Attribut `a_bar` und Typ `foo_a` mit Attribut `bar` ergeben denselben Namen, PostgreSQL nummeriert den zweiten, das Up-Skript löst dann nichts und legt einen zweiten CHECK an); nicht als Probe belegt |
| C — `type: enum` mit `values` (Inline), Ist-Datei ohne Namen des CHECK | Eine Datei je Stand; die Datenbank setzt die Liste beim Anfangsstand durch | Eine geänderte Liste lässt sich Datei gegen Datei nicht in ein Skript fassen, weil die Datei den Namen des alten CHECK nicht kennt: Ein Generator ohne Datenbank muss die Änderung blockieren oder ein falsches Skript erzeugen; gegen eine Datenbank wäre der Name bekannt, aber das ist ein Plan gegen eine Datenbank und gehört nicht in den Build, der ohne Datenbank läuft; der Rückweg scheitert ebenso; ein Vergleich meldet die Spalte als Aufzählung der Datei gegen Text der Datenbank mit zusätzlichem CHECK; ungequotete Werte wie `OFF` und `ON` liest YAML 1.1 als Wahrheitswert (ADR-0034, P8) |
| D — Benannter Typ (`custom_types` mit `kind: enum` und `ref_type`, in PostgreSQL `CREATE TYPE … AS ENUM`) | Ein Typ der Datenbank, die Werteliste steht im Katalog | Die Änderung der Werte eines benannten Typs ist ein eigenes DDL (`ALTER TYPE`), das nicht jeder Generator Datei gegen Datei erzeugt; sonst bliebe jede Änderung der Liste DDL von Hand, außerhalb von Stufe 2 und Manifest |
| E — `text` ohne CHECK, nur die UnitOfWork prüft die Liste | Kein CHECK, kein Name, keine Sperre beim Anlegen; jede Änderung der Liste ohne Skript | Keine Durchsetzung in der Datenbank: Ein Schreiber an der UnitOfWork vorbei setzt jeden Text, und ein Abzug trägt die Liste nicht |
| F — `type: enum` mit `values` (Inline) und `values_constraint: ck_<spalte>` | Keine SQL-Ausdrücke in der Schemadatei; der Name steht in der Datei; ein Generator kann den alten CHECK unter diesem Namen lösen; derselbe Name `ck_<spalte>` wie in Option A | Ein Feld des neutralen Formats von d-migrate, das ein anderer Generator nicht kennen muss; der Vergleich (`compare`) müsste die Aufzählung der Datei mit dem Text der Datenbank gleichsetzen, und mit d-migrate meldet er bei passender Datenbank stets einen Unterschied (ADR-0034, P10): Der Betreiberschritt `make schema-verify` ergäbe stets eine Abweichung |
| G — Eigenes DDL für den CHECK neben den erzeugten Skripten | Volle Kontrolle über Name, `NOT VALID` und Reihenfolge | Das Framework erzeugte selbst DDL, das nicht aus derselben Schemadatei stammt; eigener Code für Ersetzen und Rücknahme in jedem Dialekt (wie Option G der ersten Teilentscheidung, im Kleinen) |

Teilentscheidung 3: Wie wird ein entfernter oder umbenannter Wert eines Aufzählungstyps migriert?

| Option | Pro | Contra |
|---|---|---|
| **A — Strategieschritt `REPLACE_VALUE(attributeId, von, nach)` zwischen `expand` und `contract` (gewählt)** | Bestandswerte werden in Gruppen umgesetzt, wiederaufnehmbar wie jeder Migrationslauf; alter und neuer Stand bleiben bis zum Abschluss lesbar; keine Daten anderer Werte gehen verloren, keine Freigabe nötig | Ein weiterer Schritt in der geschlossenen Menge; zwei Läufe der Schema-App und ein Migrationslauf dazwischen |
| B — Nur `DROP` des Attributs und ein neues Attribut | Kein neuer Schritt | Entfernt die Werte aller Objekte, nicht nur die des entfernten Werts; destruktiv und freigabepflichtig für eine Änderung, die keine Daten verlieren muss |
| C — Ein entfernter Wert ist nie zulässig, Listen wachsen nur | Kein Bestand scheitert je am CHECK | Ein Umbenennen ist unmöglich, und ein fachlich weggefallener Wert bleibt für neue Objekte wählbar |
| D — Das Skript scheitert am Bestand, der Betreiber bereinigt vorher von Hand | Kein Schritt im Framework | Eine Änderung der Daten außerhalb des Verfahrens, ohne Audit und nicht reproduzierbar; der Lauf der Schema-App hängt von einem Schritt ab, den kein Nachweis erfasst |

Teilentscheidung 4: Welchen Typ hat die Spalte eines pseudonymisierten Attributs? Grundlage ist die Frage, welche
Typänderungen ein Generator erzeugen muss, wenn ein Attribut pseudonymisiert wird
([`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel)
Nr. 1).

| Option | Pro | Contra |
|---|---|---|
| **A — `text` ohne `max_length`, auch bei `@Size(max)` am Attribut (gewählt)** | Jeder zulässige Wechsel nach SPEC-241 Nr. 1 lässt die Spalte unverändert oder entfernt ihre Länge: kein Overlay und kein eigenes DDL; die Pseudonymisierung eines bestehenden Textes ist mit jeder Höchstlänge und ohne Höchstlänge baubar ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b)) | Die Datenbank begrenzt die Länge der Spalte nicht; ein Schreiber an der UnitOfWork vorbei kann längeren Text setzen, wie bei jeder Prüfung statt Constraint (SPEC-254 Nr. 2); der Wechsel eines Attributs mit `@Size(max)` entfernt die Länge der Spalte und ist mit einem Generator, der die Verengung nicht erzeugt, nicht umkehrbar (`irreversible`, SPEC-278 Anm. 4; `SCHEMA-E2E-011`) |
| B — `text` mit `max_length` gleich `PSEUDONYM_COLUMN_MAX_LENGTH` (128) und ein Overlay mit `USING` für den Wechsel | Die Datenbank begrenzt die Länge der Form | Ein Overlay ist ein SQL-Fragment des Frameworks neben der Schemadatei, nicht aus ihr erzeugt und je Dialekt zu pflegen (wie Option G der zweiten Teilentscheidung); ohne Overlay endet der Wechsel eines Textes ohne `@Size(max)` oder mit größerer Höchstlänge bei einem Generator, der keine Verengung erzeugt, mit `BLOCKED` (neue bzw. kleinere `max_length`) |
| C — `text` mit `max_length` 128 wie bei der Formtabelle, der Wechsel nur für Attribute mit `@Size(max)` von höchstens 128 | Die Datenbank begrenzt die Länge; der Wechsel ist eine größere Länge, die auch ein Generator ohne Overlay erzeugt | Ein Text ohne `@Size(max)` oder mit größerer Höchstlänge ließe sich nicht pseudonymisieren, obwohl [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b) die Pseudonymisierung eines bestehenden Attributs zusagt; die größere Länge ist wie bei A nicht umkehrbar |
| D — `max_length` der Spalte gleich `@Size(max)` des Attributs | Beim Wechsel ändert sich die Spalte nicht, solange `@Size(max)` bleibt | Die Form (bis 111 Zeichen, SPEC-263) passt nicht in eine kürzere Spalte; die Länge der Spalte folgte dem Klartext, den sie nicht trägt |

Teilentscheidung 5: Legt das Framework den Generator der Skripte fest? Grundlage ist der Auftrag, die Wahl der
Werkzeuge nur in der Referenzanwendung zu treffen
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)), und die Port-Lösung
für den Runner ([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)).

| Option | Pro | Contra |
|---|---|---|
| **A — Vertrag des Frameworks (SPEC-295) mit einem Generator in der Bestückung der Referenzanwendung (gewählt)** | Die Werkzeugwahl trifft nur die Beispielimplementierung, wie beim Runner; kein veröffentlichtes Artefakt des Frameworks und kein Betriebsadapter trägt einen Generator in seiner Lieferkette; die Grenzen eines Werkzeugs werden keine Regeln des Frameworks; die Kompatibilität bleibt fachlich (SPEC-255 Nr. 3); Determinismus, Abgeschlossenheit, destruktiv nur mit Freigabe, Werteliste, kein Teilergebnis und Umkehrbarkeit sind mit jedem Generator prüfbar (`GEN-01` bis `GEN-10`, `SCHEMA-E2E-032`); ein Wechsel ändert nur die Dokumentation der Referenzanwendung | Ein Vertrag mit zehn Regeln, ein Test-Generator und ein Adapter der Bestückung sind zu pflegen; der Vertrag ist der kleinste gemeinsame Nenner, eine Fähigkeit eines Werkzeugs darüber hinaus nutzt das Framework nicht; Kompatibilität und Erzeugbarkeit können auseinanderfallen: Ein Generator kann eine kompatible Änderung oder ihre Gegenrichtung nicht erzeugen, und `irreversible` bestimmt der Generator oder sein Adapter (ADR-0034, SPEC-282); das Format bleibt das eines fremden Werkzeugs, das ein anderer Generator lesen muss; den Wechsel des Generators bei einem Repository mit bestehenden Skripten legt das Framework nicht fest (SPEC-295 Nr. 7) |
| B — Einen bestimmten Generator fest im Framework | Kein Vertrag, kein Adapter, kein Test-Generator; Kommandos, Optionen und Exit-Codes stehen unmittelbar in der Spezifikation; eine Abbildung weniger | Jede Installation erbt den Generator mit seiner Lieferkette (Pflege, Signatur des Releases, Lizenz seiner Abhängigkeiten); die Grenzen des Werkzeugs würden Regeln des Frameworks; ein Wechsel ist eine Änderung des Frameworks; die Zusagen der Erzeugung sind nur mit diesem Werkzeug prüfbar; widerspricht der Regel, die Werkzeugwahl nur in der Referenzanwendung zu treffen, die ADR-0032 für den Runner umsetzt |
| C — Eigener Generator im Framework | Keine Fremdabhängigkeit; die Grenzen liegen in eigener Hand; `irreversible` entsteht dort, wo die Differenz entsteht | Wir bauen und warten Planung, Differenz, DDL je Dialekt und Risikoklassifikation selbst (wie Option G der ersten Teilentscheidung); jeder weitere Dialekt ist eigener Aufwand; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant; auch dieser Generator bindet jede Installation an eine Wahl des Frameworks |
| D — Nur das Format ohne Vertrag des Generators (das Framework legt Schemadatei, Form der Skripte und Manifest fest, wie die Skripte entstehen, bleibt der Bestückung) | Kleinste Festlegung; jede Bestückung ist frei | Die Felder `operationsTotal`, `destructiveCount`, `planFullyRollbackable` und `irreversible` im Manifest hätten keine festgelegte Bedeutung; Determinismus, destruktiv nur mit Freigabe, die Werteliste unter `ck_<spalte>` und das Verbot eines Teilergebnisses wären nicht prüfbar, und ein still falsches Skript fiele keinem Fall auf; Stufe 2 könnte das Ergebnis eines Generators nicht einheitlich auf `PASS`, `FAIL` und `ERROR` abbilden; der Austausch ließe sich nicht belegen |

Teilentscheidung 6: Wer prüft die Struktur der Datenbank auf Abweichung? Grundlage sind das Lastenheft
([`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)), die Entscheidung, Produkte nur
in der Referenzbestückung zu wählen
([`SPEC-187`](../../../spec/spezifikation.md#spec-187--referenzbestückung-der-referenzanwendung)), und die Proben P1
und P2 der Ablage zu [ADR-0020](0020-persistenz-und-messagingprodukt.md).

| Option | Pro | Contra |
|---|---|---|
| **A — Keine Strukturprüfung im Framework; die Prüfung auf Abweichung liegt beim Betreiber, optional mit `compare` des Generators (gewählt)** | Entspricht dem Lastenheft (Migrationsverfahren oder Prüfung des Betreibers); kein Port, kein Leser je Dialekt, kein Test-Leser, keine Vertragsfälle; das Framework bleibt dialektneutral und ohne Katalog; `compare` prüft auch die Typen | Eine Abweichung der Struktur bei unverändertem Versionszeichen meldet das Framework nicht selbst; wer sie melden lassen will, führt `compare` aus (nur mit einem Generator, der es anbietet) oder prüft anders; der Betreiberschritt hat eine eigene Vertrauensgrenze |
| B — Port `SchemaStructureReader` mit Vertrag, ein Leser je Dialekt als Adapter (verworfen) | Das Framework bleibt dialektneutral; was die Schema-App prüft, steht im Framework, wie ein Dialekt es liest, in der Bestückung; jeder Leser besteht dieselben Fälle (Katalogform wie `contype = 'n'` oder `= ANY (ARRAY[…])` ist durch `STRUCT-02` und `STRUCT-04` geprüft, nicht Regel des Frameworks); ein Test-Leser führt die Strukturprüfung ohne Katalog aus; ein Wechsel oder ein weiterer Dialekt ändert nur die Bestückung | Ein Port mit sechs Regeln, ein Test-Leser und ein Leser je Dialekt sind zu pflegen; der Port ist der kleinste gemeinsame Nenner (er führt keine Typen, die vergleicht nur `compare`); die Fälle brauchen eine Testdatenbank des Dialekts ; das Lastenheft verlangt die Rückleseprüfung im Framework nicht, und sie macht aus einem „oder“ des Lastenhefts eine feste Pflicht des Frameworks |
| C — Katalogabfrage für PostgreSQL fest im Persistenzadapter, ohne Port (verworfen) | Kein Port, kein Test-Leser, ein Code; der Katalog ist für PostgreSQL ausgelesen und belegt (P1 der Ablage zu ADR-0020) | PostgreSQL wird Festlegung des Frameworks, obwohl Produkte nur in der Referenz stehen; jeder weitere Dialekt ändert das Framework; Katalogformen von PostgreSQL (`contype = 'n'` ab 18, `= ANY (ARRAY[…])`) würden Regeln des Frameworks ohne Vertragsfall; die Strukturprüfung ließe sich ohne Katalog nicht prüfen |
| D — Nur die Metadaten der JDBC-Verbindung (`DatabaseMetaData`), ohne CHECKs (verworfen) | Dialektneutral, kein Katalog, kein eigener Leser | `DatabaseMetaData` hat keine Methode zu CHECK-Constraints (P2 der Ablage zu ADR-0020, `javap`): Die Wertemenge eines `ENUM` (Teilentscheidung 2) bliebe ungeprüft, ein fehlender oder abweichender `ck_<spalte>` fiele nicht auf, und gerade die Durchsetzung in der Datenbank wäre die Lücke der Strukturprüfung |
| E — Vergleich über `compare` im Lauf der Schema-App statt eines eigenen Lesers (verworfen) | Kein Leser im Framework; `compare` prüft auch die Typen | `compare` ist optional, nicht jeder Generator bietet es; der Lauf der privilegierten Schema-App riefe einen Container mit dem Generator und einer Verbindung zur Datenbank auf (Option E der ersten Teilentscheidung: ein Container-Daemon im Image der Schema-App, eine zusätzliche Vertrauensgrenze); ein Generator mit Verbindung zur Datenbank im privilegierten Betrieb; das Ergebnis hängt an der Berichtsform des Werkzeugs, nicht an einem Vertrag des Frameworks |

Das Ausführungswerkzeug, seine Form in der Schema-App (Bibliothek im Prozess statt Container), seine Alternativen und
die Quellen und Vertrauensgrenzen der Artefakte der Referenzbestückung stehen in
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md) und in
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze).
Die Lieferkette des Generators der Referenzbestückung steht in
[ADR-0034](0034-referenzbestueckung-der-schema-skripte.md).

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; Umfang, Risiko und Umkehrbarkeit jedes Skripts stehen vor der
  Ausführung im Bericht des Generators und im Manifest, die Umkehrbarkeit dort mit der Angabe `irreversible`, die der
  Generator meldet (`GEN-08`), und sind als Nachweis archivierbar
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
  [`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4, SPEC-295 Nr. 3).
- Positiv: Das Framework in der laufenden Anwendung führt nie DDL aus; beim Start prüft es, ob die registrierten Typen
  zum veröffentlichten Stand passen, mit `blf-persistence-jdbc` dazu das Versionszeichen, und verweigert sonst den
  Start. Das ausgelieferte Image enthält keinen Skriptgenerator; seine einzige Treiberabhängigkeit ist der
  JDBC-Treiber des Persistenzprodukts.
- Positiv: Die Wahl des Generators gilt nur für die Referenzanwendung; kein veröffentlichtes Artefakt des Frameworks,
  auch kein Betriebsadapter, legt einen fest. Ein anderer Generator ist zulässig, wenn er `GEN-01` bis `GEN-10` besteht;
  Schemaformat, Form der Skripte, Manifest, Prüfungen und Betriebsregel bleiben gleich
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 6). Die
  Kompatibilität einer Typänderung ist eine fachliche Regel und hängt nicht an seinen Grenzen (SPEC-255 Nr. 3).
- Positiv: Die Datenbank setzt die Werteliste eines `ENUM` unter einem Namen durch, den die Ableitung festlegt, und
  jede Änderung der Liste ist ein erzeugtes, transaktionales Skript mit Rücknahme-Skript; ein zusätzlicher Wert braucht
  keine Freigabe, ein entfernter keinen Datenverlust (`REPLACE_VALUE`), eine Umordnung kein Skript. Die Datei eines
  Stands ist seine Schemadatei; sie braucht keine eigene Form und keinen eigenen SHA-256, und `make schema-verify`
  vergleicht gegen dieselbe Datei.
- Negativ: Zwei Werkzeuge sind Abhängigkeiten der Werkzeugkette, je hinter einem Vertrag bzw. Port
  ([`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
  [`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten)); ein Vertrag mit zehn Regeln, ein
  Test-Generator und der Adapter der Referenzbestückung sind zu pflegen, und der Vertrag erfasst kein Verhalten
  außerhalb seiner Regeln. Pins, Supply-Chain-Prüfung und der ungesicherte Erstbezug der Referenzbestückung stehen für
  den Runner in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md), für den Generator in
  [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md).
- Positiv: Das Framework liest die Struktur der Datenbank nicht zurück: kein Port, kein Leser je Dialekt, kein
  Test-Leser und keine Vertragsfälle dafür; ein weiterer Dialekt braucht nur Generator und Runner.
- Negativ: Eine Abweichung der Struktur bei unverändertem Versionszeichen (von Hand geändertes Schema, ein teilweise
  angewendetes Skript ohne Transaktion) erkennt weder der Start noch die Schema-App; sie ist Sache der Prüfung des
  Betreibers. Wer sie braucht, führt `compare` aus.
- Negativ: Die Rücknahme ist eine Vorwärtskorrektur; eine Rücknahme mit Prüfung des Zielzustands durch das Werkzeug
  und ein signiertes Plan-Artefakt gibt es nicht. Das Framework prüft die Struktur nicht; Typen und CHECKs vergleicht
  nur `compare`, wenn der Generator der Bestückung es anbietet.
- Negativ: Zwischen DDL und Versionszeichen liegt kein atomares Fenster; ein Start dazwischen wird abgewiesen, die
  Wiederholung des Zeichenschritts schließt es. Scheitert ein Skript, bleiben früher angewendete Skripte des Laufs
  angewendet; das fehlgeschlagene hinterlässt keinen Teilzustand, wenn der Generator für das Skript
  `planFullyRollbackable` `true` meldet (`GEN-07`,
  [`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 4).
- Negativ: Die Abbildung des `ENUM` verlangt von jedem Generator `GEN-04`. Der Vertragsfall `GEN-04` und die Fälle
  `SCHEMA-E2E-028` und `SCHEMA-E2E-029` prüfen sie in jedem Lauf gegen eine echte Testdatenbank. Der CHECK trägt einen
  SQL-Ausdruck (`<spalte> IN (…)`, SPEC-254 Nr. 2), und die Namen der Konstanten sind auf `[A-Za-z][A-Za-z0-9_]*`
  begrenzt.
- Negativ: Nicht jede Phase hat ein eigenes Skript. Ein Skript trägt die Phase, in der es entsteht, eine Phase ohne
  Änderung erzeugt keines, und ein Release nur mit neuen Snapshots migriert nichts. Prüfung des Digests und Ziel des
  Runners einer Phase beziehen sich deshalb auf das maßgebliche Skript: das letzte bis einschließlich dieser Phase
  dieses Release, ohne eigenes Skript das letzte davor; gleicht sein `persistenceSchemaDigest` der Datei der Phase
  nicht, gehört das Image nicht zu den Typmodulen (Exit 2). `contract` entsteht gegen die Datei von `expand` desselben
  Release ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2,
  [`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4).
- Negativ: Ändert ein Skript die Werteliste eines `ENUM`, prüft die Datenbank beim Anlegen des CHECK jede Zeile der
  Tabelle und kann dabei Zugriffe sperren (PostgreSQL: Sperre `ACCESS EXCLUSIVE`, P1 der Ablage zu
  [ADR-0020](0020-persistenz-und-messagingprodukt.md)). Für die Dauer der Prüfung einer großen Tabelle sind Zugriffe
  auf sie blockiert ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei)
  Nr. 11 d)).
- Negativ: Der Generator übernimmt Namen unverändert (`GEN-05`) und muss keine Namenslänge prüfen; das neutrale Format
  drückt weder Namensräume noch Rollen aus. Die Längen hält die eigene Festlegung
  ([`SPEC-262`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), Namensraum und Rolle des Tresors legt der
  Betreiber an ([`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr.
  7).
- Negativ: Die Kompatibilität einer Typänderung ist fachlich, ihre Erzeugbarkeit hängt am Generator. Im Framework ist
  die Erweiterung von `@Decimal` kompatibel; die Verengung und jede andere Änderung von `@Decimal` ist inkompatibel,
  und kein Schritt der Strategie deckt sie ab: Die Schema-App klassifiziert sie als `SCHEMA_INCOMPATIBLE`, Stufe 2
  ruft den Generator mit der Differenz, und der meldet `BLOCKED`
  ([`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 3 (g));
  eine kleinere Länge und ein neues `@Size(max)` sind inkompatibel
  ([`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie)
  Nr. 3; `SCHEMA-E2E-031`). Erzeugt ein Generator eine kompatible Änderung nicht, endet Stufe 2 mit `FAIL` und
  `SCHEMA_GENERATION_BLOCKED`.
- Negativ: Eine Gegenrichtung, die der Generator nicht erzeugt, macht das Skript nicht umkehrbar: Ihre Rücknahme endet
  in Stufe 2 mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 b)). Der Generator
  meldet es vorab (`irreversible`, `GEN-08`), und Manifest, `plan` und Bericht der Schema-App weisen das Skript damit
  vorab als nicht umkehrbar aus, mit Tabelle, Spalte, Typ und Attribut; `planFullyRollbackable` behält die Bedeutung,
  die der Vertrag ihm gibt (`GEN-07`, [`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4,
  SPEC-269 Nr. 2 b)). Das betrifft auch die Pseudonymisierung eines Attributs mit `@Size(max)` (Teilentscheidung 4,
  `SCHEMA-E2E-011`). Welche Skripte der Generator der Referenz so ausweist, steht in
  [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md).
- Negativ: Die Datenbank begrenzt die Länge der Spalte eines pseudonymisierten Attributs nicht; die Länge der Form
  hält ihr Format (höchstens 111 Zeichen,
  [`SPEC-263`](../../../spec/spezifikation.md#3-defaults-und-konstanten)), `@Size` prüft die UnitOfWork am Klartext.
- Folgepflicht: Skripte, Rücknahme-Skripte, Berichte, Manifest und der Bericht der Schema-App sind Nachweise des
  Release-Nachweises ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)). Wer den
  Generator austauscht, ändert die Bestückung ([ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)) und besteht
  dieselben Fälle (SPEC-295 Nr. 5).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-Prüfung | Ableitung und Skripte zweimal erzeugt byte-gleich, Prüfung der Schemadatei gegen das Schemaformat, Kompatibilität, Skripte gleich Manifest, SHA-256 der Artefakte und Digest der Images ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Generator-Contract-Test | `GEN-01` bis `GEN-10` gegen den Generator der Bestückung und den Test-Generator, `GEN-10` nur bei `compare`; ein fehlender, doppelter oder nicht ausführbarer Fall blockiert ([`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) Nr. 5) | `make contract-test` |
| Schema-E2E | `SCHEMA-E2E-001` bis `SCHEMA-E2E-012`, `SCHEMA-E2E-023`, `SCHEMA-E2E-024`, `SCHEMA-E2E-026`, `SCHEMA-E2E-028`, `SCHEMA-E2E-029`, `SCHEMA-E2E-031` und `SCHEMA-E2E-032` laufen in beiden Runtimes gegen eine echte Testdatenbank bzw. in Stufe 2 Datei gegen Datei: Migration aus der leeren Datenbank, Folgeversion, Wiederholung, Rücknahme, auch mit einem weiteren ausstehenden Skript, destruktive Änderung, Abweichung, Prüfsummenabweichung auch einer veränderten oder fehlenden Datei eines Stands im Image, Versionszeichen, Plan, Spalte eines pseudonymisierten Attributs ohne Länge, `ENUM` mit zusätzlichem Wert, mit Umordnung ohne Skript, mit Rücknahme gegen Bestand und mit entferntem Wert im Fixture nach `SCHEMA-E2E-019` (in beiden Fällen zeigt der Katalog der Testdatenbank genau den CHECK `ck_a_state` mit der neuen Wertemenge), dessen Phase `expand` kein eigenes Skript hat, Erweiterung von `@Decimal` mit Skript und `irreversible` (`DECIMAL_WIDENED`), deren Rücknahme mit `SCHEMA_GENERATION_BLOCKED` endet, Verengung von `@Decimal`, die in Stufe 2 mit `SCHEMA_GENERATION_BLOCKED` endet, nicht umkehrbare Erweiterung einer Textlänge, deren Rücknahme mit `SCHEMA_GENERATION_BLOCKED` endet, und Austausch des Generators gegen den Test-Generator mit gleichem Ergebnis ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Betriebsprüfung | Optional `compare` des Generators der Bestückung gegen die Datei des aktiven Stands mit einer nur lesenden Rolle, mit der Referenz und der Rolle mit `REFERENCES` `PASS` bei passender Struktur, auch für einen Stand mit `ENUM` (Dokumentation der Referenzanwendung) ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise)) | `make schema-plan`, `make schema-verify` |
| Port-Contract-Test | `RUNNER-01` bis `RUNNER-07` gegen jeden Runner ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung));  | `make contract-test` |
| Security-Negativtest | `SEC-26`: verändertes Skript oder Manifest, abweichender SHA-256 eines Artefakts bzw. Image-Digest, Typmodul mit Logik, Abweichung, veränderter Verlauf ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Generator verlangt wird, der eine der Regeln `GEN-01` bis `GEN-10` nicht erfüllen kann, oder ein Generator eine
  Fähigkeit bietet, die das Framework nutzen soll und die der Vertrag nicht kennt: dann den Vertrag erneut bewerten;
- das neutrale Schemaformat von d-migrate, die Quelle des Formats, inkompatibel ändert oder nicht mehr gepflegt wird:
  dann die Festlegung auf das Format (erste Festlegung der fünften Teilentscheidung) erneut bewerten;
- ein Generator den Umgang mit einem benannten Wertevorrat-CHECK an einer Textspalte nicht nach `GEN-04` leistet oder
  der Vertragsfall `GEN-04`, `SCHEMA-E2E-028` bzw. `SCHEMA-E2E-029` fehlschlägt: dann die zweite Teilentscheidung
  erneut bewerten, bei einem CHECK ohne `NOT VALID` auch die Sperre beim Anlegen;
- ein weiterer Dialekt neben dem der Referenzbestückung verlangt wird
  ([`SPEC-260`](../../../spec/spezifikation.md#3-defaults-und-konstanten)): dann braucht er einen Generator, der
  `GEN-01` bis `GEN-10` besteht; der CHECK `ck_<spalte>` trägt den Ausdruck `<spalte> IN (…)`, den nicht jeder Dialekt
  gleich wiedergibt;
- das Lastenheft die Rückleseprüfung der Struktur im Framework verlangt oder der Betreiber die Prüfung auf Abweichung
  nicht leisten kann, oder `DatabaseMetaData` eine Methode zu CHECK-Constraints erhält: dann Teilentscheidung 6 erneut
  bewerten (Option B oder D);
- der Auftraggeber eine Rücknahme mit Zustandsprüfung in der Schema-App verlangt (der Port kennt sie nicht,
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
