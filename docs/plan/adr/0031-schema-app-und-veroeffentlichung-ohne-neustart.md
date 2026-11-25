# ADR-0031: Schema-App und Veröffentlichung ohne Neustart

**Status:** Proposed

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen),
[`LH-QA-35`](../../../spec/lastenheft.md#lh-qa-35--reproduzierbare-veröffentlichung-ohne-neustart),
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung-und-migration),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0028](0028-persistenzschema-und-schema-migration.md),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md),
[ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md)

**Schärft:** [`ARC-063`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-064`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-065`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-068`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-066`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-067`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-255`](../../../spec/spezifikation.md#spec-255--snapshot-ableitung-kompatibilität-und-migrationsstrategie),
[`SPEC-256`](../../../spec/spezifikation.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise),
[`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates),
[`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle),
[`SPEC-270`](../../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart),
[`SPEC-271`](../../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme),
[`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze),
[`SPEC-273`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-289`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-290`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators),
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix),
[`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben),
[`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel)

## Kontext

[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) verlangt, dass
ein neues Release der Typen und des Persistenzschemas im Betrieb ohne Neustart der laufenden Anwendung veröffentlicht
wird: Ein neues Feld soll sofort über die generischen Schnittstellen nutzbar sein. Dieselbe Anforderung legt fest, dass
das Framework in der laufenden Anwendung keine Rechte zur Änderung des Schemas braucht und es nicht ändert, dass ein
eigenes, privilegiertes Programm des Betreibers ohne Geschäftslogik den Stand veröffentlicht und migriert (a), und dass
jeder Lauf berechtigt und auditiert ist und ein Lauf mit destruktiver Änderung oder mit einem Wechsel der
Pseudonymisierung nach [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
b) (Pseudonymisierung eines bestehenden Attributs, Wechsel von rückführbar auf stabil) die Freigabe eines zweiten
Principals braucht (e).
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) verlangt das versionierte,
wiederholbare Migrationsverfahren, [`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration)
dass ein älterer Stand in der Voreinstellung nicht veröffentlicht wird und die Rücknahme in der Konfiguration zulassbar
ist. Typen sind Daten ohne Logik ([ADR-0002](0002-code-first-objektmodell.md)), jedes Werkzeug ist gepinnt, und Build
und Betrieb laufen Docker-only.

Entscheidungsdruck: Das Schema ist der Teil, dessen Fehlentscheidung Daten und Rechtetrennung trifft. Ein Weg, das
Schema ohne Neustart zu ändern, darf das Framework in der laufenden Anwendung weder DDL ausführen noch DDL-Rechte
brauchen lassen und keinen schreibenden Pfad für Typen zur Laufzeit öffnen
([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), Out-of-Scope).

## Entscheidung

Wir wählen **ein eigenes, privilegiertes Programm neben der Anwendung (Schema-App), das aus den Typmodulen Snapshots und
Schemadatei ableitet, die im Build erzeugten, durch SHA-256 festgelegten Skripte über einen Runner hinter dem Port
`SchemaMigrationRunner` selbst ausführt und in einer Transaktion Versionszeichen und Snapshots veröffentlicht, als
einzige Stelle, die den Stand der Typen veröffentlicht, auch bei eigener Persistenz, und die das Schema des
mitgelieferten Adapters migriert, und ein
Framework, das in der laufenden Anwendung den veröffentlichten Stand ohne Neustart nachlädt, ohne die Datenbank zu
ändern, und beim Start nichts veröffentlicht und migriert, sondern prüft, ob die registrierten Typen zum
veröffentlichten Stand passen, und sonst den Start verweigert**. Die Prüfungen des mitgelieferten Adapters beim Start,
etwa die des Versionszeichens, gelten daneben
([`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) d)). Die
Schema-App braucht keinen externen
Migrationsschritt und keinen weiteren Container; welches Werkzeug der Runner ist, legt das Framework nicht fest
([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)). Je Release läuft zuerst die Schema-App, danach folgt
der Start mit den neuen Typen; die Stufen zählt
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2. Für die Rücknahme gilt
diese Reihenfolge nicht (unten).

Die Schema-App enthält keine Geschäftslogik und läuft mit einer eigenen Rolle der Datenbank, die Eigentümerin der
Tabellen ist (ein Dialekt kann das Eigentum für `ALTER TABLE` verlangen; PostgreSQL, die Referenz, tut es, P1 der
Ablage zu [ADR-0020](0020-persistenz-und-messagingprodukt.md)); Objektdaten liest sie nur zum Zählen, für eine
Migrationsstrategie und vor einer Rücknahme, und schreibt sie nie. Jeder Lauf trägt den Access Token des startenden
Principals und braucht die Berechtigung `schema.publish`, vor jedem Lesen der Datenbank geprüft. Ein Lauf mit
destruktiver Operation oder mit einem Wechsel der Pseudonymisierung braucht eine Freigabe, die ein zweiter Principal
vorab mit dem Kommando `approve` anlegt: als Datensatz der verlangten Art (`DESTRUCTIVE` oder `PSEUDONYMIZATION`,
Parameter `--kind`), gebunden an Manifest, Snapshot-Versionen und Phase (`--phase`) genau eines Release, befristet
(`SCHEMA_APPROVAL_TTL`), genau einmal verwendbar, und nie vom Starter des Laufs
([`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 5 und Nr. 8).
Kein Kommando nimmt einen zweiten Token als Parameter an. Das Framework lädt in der laufenden Anwendung auf Ereignis
oder nach `SCHEMA_RELOAD_INTERVAL`, prüft jeden Snapshot auf Digest, Ordinal, Lesbarkeit und Kompatibilität, aktiviert
ihn atomar für neue Auswertungen, lässt laufende Auswertungen auf ihrem gepinnten Snapshot und behält bei einem Fehler
den bisherigen Stand
([`SPEC-270`](../../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart)). Inkompatible
Änderungen laufen im Betrieb in zwei Schritten (erweitern, später verengen)
([`SPEC-271`](../../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme)
Nr. 2).

**Rücknahme.** Ein Release, dessen Typmodule für einen Typ eine frühere Snapshot-Version ergeben, veröffentlicht die
Schema-App in der Voreinstellung nicht (`SCHEMA_ALLOW_ROLLBACK` = `false`). Früher ist ein Stand nach den
Snapshot-Versionen, nicht nach dem Digest der Schemadatei: Ein Vorwärts-Release mit neuen Snapshots, dessen Schemadatei
der eines früheren Stands gleicht, ist keine Rücknahme. Eingeschaltet ist es eine Rücknahme als Vorwärtskorrektur, mit
einem neuen Skript, soweit die Schemadatei abweicht, sonst ohne Skript, mit denselben Prüfungen, derselben Berechtigung
und denselben Freigaben wie `migrate` und ohne Migrationsstrategie, auch wenn die Typmodule des früheren Stands noch
eine deklarieren: höchstens ein Skript in der Phase `expand`, kein Migrationslauf. Sie setzt den Stand voraus, den sie
zurücknimmt: Steht außer ihrem Skript ein weiteres aus, weist die Schema-App sie vor jeder Änderung ab, auch das Skript
der Phase `contract` eines Release, das nur bis `expand` migriert ist. Bestand, der eine Bedingung des früheren Stands
verletzt, weist sie vor jeder Änderung ab: Bedingungen, die die Datenbank nicht selbst erzwingt (Wertebereich, Länge
eines nicht pseudonymisierten Texts und einer Liste, Kardinalität, `precision` und `scale` eines `decimal`), prüft sie
durch Zählen, ohne einen Wert auszulesen und ohne eine Annahme über das Verhalten einer Datenbank beim Verengen; eine
verengte Länge eines pseudonymisierten Attributs lässt sich ohne Klartext nicht prüfen und wird stets abgewiesen;
Bestand, den die Datenbank prüft, lässt das Skript in seiner Transaktion scheitern. Ändert der frühere Stand
`pseudonymization` eines Attributs, weist sie die Rücknahme vor jeder Änderung mit `SCHEMA_INCOMPATIBLE` ab
(Out-of-Scope „Zurücknahme einer Pseudonymisierung“ in
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)). In den übrigen
Fällen bleiben Schema, Versionszeichen, Snapshots und Bestand unverändert (`SCHEMA_MIGRATION_BLOCKED`,
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 c), d), g), h) und i);
Begründung in Teilentscheidung 5). Eine Rücknahme, deren Differenz der Skriptgenerator nicht erzeugt, entsteht schon im
Build nicht: Er meldet `BLOCKED`, und Stufe 2 endet mit `FAIL` und `SCHEMA_GENERATION_BLOCKED`, übernimmt Grund und
Diagnosen des Generators, nennt Tabelle, Spalte, Typ und Attribut und den Eintrag `irreversible` des Skripts, das sie
zurücknähme, und erzeugt kein Skript (Nr. 7 b),
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)). Welche
Gegenrichtung er nicht erzeugen wird, meldet der Generator schon beim Erzeugen des Vorwärtsskripts (`irreversible`,
[`SPEC-295`](../../../spec/spezifikation.md#spec-295--vertrag-des-skriptgenerators) `GEN-08`); ein solches Skript ist
nicht umkehrbar, und Manifest, `plan` und Bericht weisen es vorab aus
([`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten) Anm. 4,
[`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 2 b)). Mit dem
Generator der Referenzbestückung gilt das für jedes Skript, das eine Textlänge vergrößert oder entfernt oder
`precision` oder `scale` eines `decimal` erweitert; die Grenze des Werkzeugs dahinter steht in
[ADR-0034](0034-referenzbestueckung-der-schema-skripte.md). Nach dem erfolgreichen Skript veröffentlicht die Schema-App
die Snapshots des früheren Stands mit dem Grund `ROLLBACK` im Lebenszyklus des Snapshots, und eine laufende Instanz
übernimmt den Rücknahme-Stand an diesem Grund beim Nachladen
([`SPEC-271`](../../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme)
Nr. 4). In welcher Reihenfolge der Betreiber Anwendung und Schema zurücknimmt, legt das Framework nicht fest; es
verweigert nur den Start, wenn die registrierten Typen nicht zum veröffentlichten Stand passen.

Neben der Rücknahme (Teilentscheidung 4) gehören zwei Teilentscheidungen dazu. Erstens liest die Schema-App die
Typmodule als Build-Abhängigkeit **per Reflection** im eigenen Prozess; die Annotationen haben die Laufzeit-Retention
`RUNTIME`. Das widerspricht dem Verbot der Reflection im Typmodul nicht
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 1): Es gilt für den Code
innerhalb des Moduls, die Reflection liegt im Framework-Teil. Zweitens ist ein **Typmodul eine eigene Bibliothek**
(eigenes Gradle-Projekt und Maven-Artefakt), und die Schema-App referenziert dasselbe Artefakt in derselben Version
wie die Anwendung; die Typen der IAM-Module liefern eigene Typartefakte. Nur so ergeben beide denselben Snapshot-Digest.

## Verglichene Alternativen

Teilentscheidung 1: Wie wird das Schema ohne Neustart der Anwendung veröffentlicht?

| Option | Pro | Contra |
|---|---|---|
| **A — Schema-App mit eigener Rolle, Nachladen in der Anwendung (gewählt)** | Das Framework in der laufenden Anwendung führt kein DDL aus und braucht keine DDL-Rechte; die privilegierte Stelle ist ein eigenes, kleines Programm ohne Geschäftslogik mit eigener Berechtigung, Freigabe und Audit; Reihenfolge und Idempotenz sind prüfbar; Nachladen ist lesend und fail-closed; die Schritte des Migrationsverfahrens ([ADR-0028](0028-persistenzschema-und-schema-migration.md)) bleiben dieselben | Ein weiteres Artefakt, ein weiteres privilegiertes Programm und eine weitere Rolle im Betrieb, in Lieferkette und Threat Model; die Schema-App kann einen gültig aussehenden Stand veröffentlichen, wer ihre Rolle hat; Instanzen mit verschiedenem Stand müssen zusammen laufen; ein typisierter Zugriff braucht weiterhin ein Release der Anwendung |
| B — DDL in der Anwendung mit einer zweiten Verbindung (DDL-Rolle; durch [`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) a) ausgeschlossen, zum Vergleich) | Kein weiteres Artefakt; Veröffentlichung und Nachladen im selben Prozess | Das Framework in der laufenden Anwendung bräuchte Rechte zur Änderung des Schemas, die [`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) a) ausschließt; der Prozess der Anwendung hielte DDL-Rechte und Zugangsdaten dafür; ein Fehler oder eine Schwachstelle in ihm wirkte mit diesen Rechten; die Trennung der Rollen von [ADR-0028](0028-persistenzschema-und-schema-migration.md) entfällt |
| C — Neustart nach dem Build (durch [`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) ausgeschlossen, zum Vergleich) | Einfach, kein Nachladen, kein Zustand mit gemischtem Stand | Verfehlt die Anforderung: Jedes neue Feld kostet einen Neustart und bei mehreren Instanzen einen gestaffelten Austausch |
| D — Administrations-Schnittstelle zur Laufzeit (REST-Operation zum Veröffentlichen; durch [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) und [`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) a) ausgeschlossen, zum Vergleich) | Bequem für einen Betreiber | Ein schreibender Pfad für Typen und Schema in der Anwendung, den [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausschließt; der Prozess der Anwendung bräuchte DDL-Rechte oder eine Vermittlung; neue Angriffsfläche an der Trust Boundary der Nutzer |
| E — Hot-Loading des Typmoduls in die laufende Anwendung (neue Klassen zur Laufzeit) | Auch der typisierte Zugriff ohne Neustart | Nachladen von Code in die laufende Anwendung: Class-Loader-Isolation, Speicher, Nebenwirkungen und die Lieferkette der nachgeladenen Klassen; widerspricht der Regel, dass Typen Daten sind und der Classpath zur Buildzeit feststeht ([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 4); der Gewinn (typisierter Zugriff) steht nicht in der Anforderung |

Teilentscheidung 2: Wie liest die Schema-App die Typdeklarationen?

| Option | Pro | Contra |
|---|---|---|
| **A — Reflection im Prozess der Schema-App, Typmodule als Build-Abhängigkeit (gewählt)** | Keine Vorab-Datei, die vom Code abweichen könnte; dieselben Klassen wie in der Anwendung, damit derselbe Digest; kein Annotationsprozessor im Build der Typmodule; Laden ohne Nebenwirkung, weil ein Typmodul keine Initialisierung enthält | Reflection im Framework-Teil (Fehlerbilder bei fehlender Annotation, Kotlin-Reflection-Abhängigkeit); der Classpath der Schema-App muss für die Typen genau dem der Anwendung entsprechen; Klassen werden geladen (nur aus dem festgelegten Classpath) |
| B — Annotationsprozessor oder KSP erzeugt zur Buildzeit eine Datei mit den Deskriptoren | Keine Reflection zur Laufzeit; die Datei ist prüfbar | Eine zweite Darstellung neben dem Code, die von ihm abweichen kann; ein Prozessor im Build jedes Typmoduls; Kotlin und Java brauchen verschiedene Werkzeuge |
| C — Handgeschriebene Deskriptoren | Volle Kontrolle, keine Reflection | Doppelte Pflege; der Compiler prüft die Übereinstimmung mit den Klassen nicht; widerspricht dem Code-first |
| D — Analyse des Quelltexts | Keine Klassen laden | Eine eigene Sprachanalyse für Kotlin und Java; fehleranfällig und für Annotationen mit Konstanten unvollständig |

Teilentscheidung 3: Wo liegt ein Typmodul?

| Option | Pro | Contra |
|---|---|---|
| **A — Eigene Bibliothek je Typmodul, Typartefakte der IAM-Module (gewählt)** | Dasselbe Artefakt steht im Classpath der Anwendung und der Schema-App, der Digest-Gleichstand folgt aus der Bauweise; die Abhängigkeitsregel ist auf Modulebene prüfbar; die Schema-App braucht keine Logik der Anwendung im Classpath | Mehr Gradle-Projekte und Artefakte (je Anwendung und je IAM-Modul mit Typen); Versionierung der Typartefakte im Release-Train |
| B — Typen als Pakete im Modul mit der Logik | Weniger Projekte | Die Schema-App müsste das Modul mit Logik in den Classpath nehmen; die Regel „nur Daten“ ist nur über Pakete prüfbar; ein Unterschied des Classpaths ändert den Digest unbemerkt |
| C — Typen in einem eigenen Quellsatz (Source Set) des Projekts mit der Logik, als eigenes JAR veröffentlicht | Ein Gradle-Projekt je Anwendung; der Quellsatz trennt die Kompilierung | Die Abhängigkeitsregel gilt je Quellsatz statt je Modul, und der Modulgraph-Check sieht Projektkanten, keine Quellsatzkanten; Version und Veröffentlichung des Typ-JARs hängen am Projekt mit der Logik; die Schema-App bekäme ein Artefakt desselben Projekts, dessen Build auch die Logik baut |
| D — Ein gemeinsames Typartefakt für alle IAM-Module | Ein Artefakt statt mehrerer; einfache Abhängigkeit für die Schema-App | Jede Änderung eines Typs eines Moduls ändert das Artefakt aller; ein Modul, das eine Anwendung nicht einsetzt, bringt seine Typen trotzdem in Snapshot und Schema; die Zuordnung eines Typs zu seinem Fachmodul ist nicht mehr aus dem Modul ablesbar |

Teilentscheidung 4: Darf die Schema-App einen früheren Stand erneut veröffentlichen?

| Option | Pro | Contra |
|---|---|---|
| A — Nie; ein früherer Stand wird immer abgewiesen | Kein Weg zurück, den ein Fehler auslösen kann; die Folge der Stände ist streng monoton | Ein fehlerhaftes Release lässt sich nur durch ein weiteres Release mit neuer Versionskennung korrigieren; die Konfiguration, die [`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration) verlangt, fehlt |
| B — Immer; ein früherer Stand gilt stets als Rücknahme | Einfache Rücknahme ohne Einstellung | Ein versehentlich gebautes altes Release migriert und veröffentlicht ohne bewusste Entscheidung; widerspricht der Voreinstellung nach [`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-migration) |
| **C — Zulassbar in der Konfiguration, Voreinstellung aus (`SCHEMA_ALLOW_ROLLBACK`), eingeschaltet mit denselben Prüfungen, Berechtigungen und Freigaben wie `migrate` (gewählt)** | Die Voreinstellung schützt vor dem versehentlichen alten Stand; wer zurücknehmen muss, tut es bewusst je Release, ausgewiesen in Manifest und Bericht (`rollbackTo`); Nachladen und Startprüfung bleiben dieselben | Eine Einstellung mehr je Release; die Reihenfolge von Anwendung und Schema bei der Rücknahme liegt beim Betreiber |
| D — Rücknahme durch Ausführen des Rücknahme-Skripts des Generators | Das Skript liegt ohnehin bei | Der Port kennt keine Rücknahme ([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)); Verlauf des Runners und Versionszeichen wichen von der Datenbank ab, und der nächste Lauf bräche ab |

Teilentscheidung 5: Wie weist die Schema-App eine Rücknahme ab, die Bestand verletzt oder `pseudonymization` ändert?
Grundlage sind [`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 c) bis i),
das Verhalten von PostgreSQL 18.7 beim Verengen einer Spalte mit Bestand (P1 der Ablage zu
[ADR-0031](0031-schema-app-und-veroeffentlichung-ohne-neustart.md) unter [`belege/0031/`](belege/0031/README.md)) und
die Out-of-Scope-Zeile „Zurücknahme einer Pseudonymisierung“ von
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).

| Option | Pro | Contra |
|---|---|---|
| **A — Vor jeder Änderung zählen, was die Datei des früheren Stands nicht als Constraint ausdrückt (`@Range`, `@Size` an Text und Liste, Kardinalität, `precision` und `scale` eines `decimal`), bei einer Zahl größer 0 abweisen; die verengte Länge eines pseudonymisierten Attributs stets abweisen; einen Wechsel von `pseudonymization` mit `SCHEMA_INCOMPATIBLE` abweisen; was ein Constraint ausdrückt, scheitert in der Transaktion des Skripts (gewählt)** | Das Ergebnis hängt nicht am Verhalten eines Dialekts: PostgreSQL rundet beim Verengen von `scale` still (1.234567 wird 1.2346) und weist nur den Überlauf der Stellen vor dem Komma ab (P1 der Ablage zu ADR-0031), eine Zahl vorab ist für jeden Dialekt gleich; die Schema-App liest nur Zahlen, nie einen Wert, und der Befund nennt Typ, Attribut, Bedingung und Anzahl; Schema, Versionszeichen, Snapshots und Bestand bleiben vor jeder Änderung unverändert; die Länge eines pseudonymisierten Attributs ist ohne Klartext nicht prüfbar, und eine Regel, die sie stets abweist, behauptet nichts, was sie nicht prüfen kann; ein Wechsel von `pseudonymization` ist keine Schemafrage, und die Rücknahme einer Pseudonymisierung schließt das Lastenheft aus | Die Schema-App liest über Prädikate Objektdaten (nur zählend), eine Leseberechtigung der privilegierten Rolle auf Nutzdaten; eine Rücknahme mit verengter Länge eines pseudonymisierten Attributs ist nie möglich, auch wenn jeder Wert passt; jede Bedingung, die das Framework neu ableitet und die kein Constraint ausdrückt, braucht eine Zählregel |
| B — Nichts vorab prüfen, die Datenbank scheitern lassen | Keine Leseberechtigung auf Nutzdaten; kein Zählcode; die Datenbank ist die einzige Instanz, die entscheidet | Nur was ein Constraint ausdrückt, scheitert (`required`, eindeutiger Index, CHECK einer Werteliste); `@Range`, `@Size` und Kardinalität prüft kein Constraint und blieben still verletzt; ein verengtes `decimal` rundet in PostgreSQL die Werte, ohne zu scheitern, und scheitert nur bei Überlauf (P1 der Ablage zu ADR-0031), der Ausgang hinge am Dialekt und an seiner Version |
| C — Die Werte lesen und gegen den früheren Stand prüfen, bei pseudonymisierten Attributen den Klartext zurückführen | Jede Bedingung lässt sich genau prüfen, auch die Länge eines pseudonymisierten Attributs; kein Fall, in dem eine passende Rücknahme abgewiesen wird | Die privilegierte Schema-App läse und hielte Nutzdaten im Speicher und müsste den Schlüssel der Pseudonymisierung kennen, den sie nicht braucht (die Rollen von Anwendung und Schema-App wären vermischt); ein Befund nähme Werte in Berichte und Logs auf, was die Regel „nie ein Wert im Befund“ bricht; Laufzeit proportional zum Bestand |
| D — Eine Rücknahme nur gegen eine Datenbank ohne Objekte des betroffenen Typs zulassen | Einfach, nichts zu zählen, nichts zu lesen | Eine Rücknahme im Betrieb wäre nie möglich; sie ist als Korrektur eines fehlerhaften Release gedacht, bei dem Objekte schon vorliegen |
| E — Den Wechsel von `pseudonymization` in der Rücknahme zulassen und die Werte zurückführen | Die Rücknahme eines Release mit Pseudonymisierung wäre vollständig | Widerspricht dem Out-of-Scope „Zurücknahme einer Pseudonymisierung“ ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)); die Schema-App brauchte Schlüssel und Klartext (wie bei Option C); ein Wechsel von rückführbar auf stabil ist nicht umkehrbar |

## Konsequenzen

- Positiv: Ein neues optionales Feld ist nach dem Lauf der Schema-App ohne Neustart nutzbar; das Framework in der
  laufenden Anwendung führt kein DDL aus und braucht keine DDL-Rechte, und ein Fehler beim Nachladen lässt den
  bisherigen Stand aktiv.
- Positiv: Die privilegierte Stelle ist klein und prüfbar: eigene Rolle, Berechtigung `schema.publish`,
  Vier-Augen-Freigabe als gebundener, befristeter und einmaliger Datensatz, Audit-Ereignisse `SCHEMA_PUBLISH` und
  `SCHEMA_APPROVAL`, bei einer TLS-Abweichung der Verbindung `persistence` auch `SECURITY_POLICY_RELAXED`
  ([ADR-0030](0030-pkcs1-v15-signaturen-in-zertifikatsketten.md)), Bericht im Release-Nachweis.
- Negativ: Ein weiteres privilegiertes Programm mit Schreibrechten auf Versionszeichen und Snapshots; wer seine Rolle
  hat, kann einen gültig aussehenden Stand veröffentlichen (Restrisiko, THR-032). Als Eigentümerin der Tabellen kann
  die Rolle Objektdaten lesen und schreiben; die Schema-App tut es nur zum Zählen, eine Rechtezusage darüber hinaus
  gibt es nicht. Die Schema-App mit ihrem Runner und
  die Skripte gehören zur Lieferkette ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)); der Erstbezug der
  Werkzeuge bleibt ein dokumentiertes Restrisiko
  ([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
- Negativ: Instanzen mit verschiedenem Stand laufen zusammen; einer Instanz mit älterem Release, die nach der
  Veröffentlichung neu startet, verweigert das Framework den Start (fail-closed). Das ist gewollt, erzeugt aber im
  gestaffelten Austausch einen kurzen Zustand mit weniger Instanzen.
- Negativ: Die Rücknahme ist aufwendig und in der Voreinstellung ausgeschaltet: Zugelassen ist sie eine
  Vorwärtskorrektur, mit einem neuen Skript, soweit die Schemadatei abweicht, veröffentlicht den früheren Stand
  erneut und braucht bei einer Differenz, die Daten entfernt, die Freigabe eines zweiten Principals; inkompatible
  Änderungen brauchen zwei Läufe und eine abgeschlossene Datenmigration dazwischen.
- Negativ (Grenze): Eine Rücknahme aus dem Stand nach `expand` gibt es nicht. Ist ein Release mit
  Migrationsstrategie nur bis `expand` migriert, steht das Skript seiner Phase `contract` aus, und `rollback` endet
  vor jeder Änderung; der Weg zurück führt über den abgeschlossenen Migrationslauf und `contract`, erst danach ist
  `rollback` möglich
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 c)). Scheitert der
  Migrationslauf dauerhaft, bleibt die Installation bis zu seiner Korrektur im Stand nach `expand`.
- Negativ: Eine Rücknahme, die die Länge eines pseudonymisierten Attributs verengt, ist nie möglich, auch wenn jeder
  Wert passt; wer zurück muss, braucht ein Release, das die Länge des aktiven Stands behält. Eine Rücknahme gegen
  Bestand außerhalb des früheren Stands ist erst nach der Korrektur des Bestands über die Anwendung möglich.
- Negativ: Die Schema-App liest vor einer Rücknahme Zahlen aus dem Bestand (Zählen mit Prädikaten, nie ein Wert); als
  Eigentümerin der Tabellen hat ihre Rolle die Rechte dafür, und eine Rechtezusage darüber hinaus gibt es nicht. Der
  Zähler ersetzt keinen Constraint: Was die Datei des früheren Stands als Constraint ausdrückt, prüft die Datenbank in
  der Transaktion des Skripts (Teilentscheidung 5).
- Negativ: Eine Rücknahme, die `pseudonymization` eines Attributs ändert, gibt es nicht; sie endet vor jeder Änderung
  mit `SCHEMA_INCOMPATIBLE`, auch wenn das Skript einer Phase aussteht
  ([`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 i)). Wer zurück muss,
  braucht ein Release, das `pseudonymization` des aktiven Stands behält.
- Negativ: Eine Rücknahme hinter einem Skript mit `irreversible` gibt es nicht; sie endet in Stufe 2 mit `FAIL` und
  `SCHEMA_GENERATION_BLOCKED`
  ([`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
  [`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 7 b)). Wer zurück muss,
  braucht ein Release, das die betroffene Spalte wie im aktiven Stand behält. Die Angabe `irreversible` in Manifest und
  `plan` nennt das vor dem Lauf, und `reversible` ist für ein solches Skript `false`, auch wenn der Bericht des
  Generators `planFullyRollbackable: true` meldet (`planFullyRollbackable` heißt nur, dass alle Anweisungen in einer
  Transaktion laufen, SPEC-278 Anm. 4).
- Negativ (Grenze der Referenzbestückung): Mit dem Generator der Referenzbestückung ist eine Migration, die die Länge
  einer Textspalte vergrößert oder entfernt oder `precision` oder `scale` einer `decimal`-Spalte erweitert, nicht
  umkehrbar, auch bei der Pseudonymisierung eines Attributs mit `@Size(max)`, dessen Spalte die Länge verliert; der
  Grund ist `TEXT_LENGTH_WIDENED` bzw. `DECIMAL_WIDENED`
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 c);
  [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)).
- Negativ (Grenze der Referenzbestückung): Die Kompatibilität einer Typänderung ist fachlich (SPEC-255 Nr. 3): Die
  Erweiterung von `@Decimal`, bei der `scale` nicht kleiner wird und die Stellen vor dem Komma nicht weniger werden,
  ist kompatibel, jede andere Änderung von `@Decimal` inkompatibel (`SCHEMA_INCOMPATIBLE`). Der Generator der
  Referenzbestückung erzeugt die Erweiterung (d-migrate 1.14.0, P5 in
  [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)), aber nicht ihre Rücknahme: Das Skript trägt
  `irreversible` mit dem Grund `DECIMAL_WIDENED`, und die Rücknahme endet in Stufe 2 mit `FAIL` und
  `SCHEMA_GENERATION_BLOCKED`. Die Verengung klassifiziert erst die Schema-App
  ([`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle) Nr. 3 (g));
  Stufe 2 ruft den Generator mit der Differenz, er meldet `BLOCKED` (ohne Overlay, P5), und Stufe 2 endet mit `FAIL`
  und `SCHEMA_GENERATION_BLOCKED`, ohne Skript, sodass das Release nicht über den Build hinauskommt
  ([`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette) Nr. 2 d),
  `SCHEMA-E2E-031`).
- Negativ: Die Reihenfolge je Release ist eine Betriebsregel; ohne sie verweigert das Framework den Start. Wie der
  Betreiber sie herstellt (ein Schritt der Pipeline oder ein Vorab-Job seiner Plattform), legt das Framework nicht fest
  ([`SPEC-271`](../../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme)
  Nr. 1); ein Helm-Chart ist nicht Teil der Lieferung.
- Negativ: Der typisierte Zugriff auf ein neues Feld im Code der Anwendung braucht weiterhin ein Release der Anwendung;
  die Schema-App ändert daran nichts.
- Folgepflicht: Die Typartefakte der IAM-Module und die Erweiterung freigegebener Framework-Typen sind in
  [`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 7 bis Nr. 9 festgelegt
  ([ADR-0002](0002-code-first-objektmodell.md)); Erzeugung der Skripte und der Vertrag des Generators stehen in
  [ADR-0028](0028-persistenzschema-und-schema-migration.md), die Wahl seiner Referenzbestückung in
  [ADR-0034](0034-referenzbestueckung-der-schema-skripte.md), der Port des Runners und die Wahl von dessen
  Referenzbestückung in [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-E2E | `SCHEMA-E2E-013` bis `SCHEMA-E2E-019`, `SCHEMA-E2E-022` bis `SCHEMA-E2E-024`, `SCHEMA-E2E-026`, `SCHEMA-E2E-030` und `SCHEMA-E2E-031`: Veröffentlichung ohne Neustart, gepinnte Auswertung, Nachladen mit Fehlerfällen, Reihenfolge im Deployment, Idempotenz, Berechtigung und Freigabe, Expand und Contract, Lesen der Typmodule, Rücknahme, auch gegen Bestand, den die Datenbank nicht prüft (`SCHEMA-E2E-030`: `@Range`, `@Size`, Kardinalität, `precision` und `scale` eines `decimal` mit Werten der Fixture), mit verengter Länge eines pseudonymisierten Attributs, mit Wechsel von `pseudonymization` und nach einer erweiterten Textlänge (in Stufe 2 mit `SCHEMA_GENERATION_BLOCKED` abgewiesen, im Plan vorab als nicht umkehrbar genannt), Erweiterung von `@Decimal` mit `irreversible` (`DECIMAL_WIDENED`) und ihre Rücknahme (in Stufe 2 mit `SCHEMA_GENERATION_BLOCKED` abgewiesen), Verengung von `@Decimal` (in Stufe 2 mit `SCHEMA_GENERATION_BLOCKED` abgewiesen), Plan; Digest der Schema-App gleich dem beim Start des Frameworks ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Architekturtest | `ARCH-NEG-12` und `ARCH-NEG-13`: Logik oder Abhängigkeit in einem Typmodul, Geschäftslogik oder Adapter in der Schema-App ([`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures)) | `make architecture-check` |
| Schema-Prüfung | Ableitung und Skripte byte-gleich, Kompatibilität, Erweiterungen, SHA-256 der Artefakte ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Security-Negativtest | `SEC-28`: Berechtigung, Freigabe, veränderter Snapshot beim Nachladen, Wiederholung, `contract` vor Abschluss des Migrationslaufs ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber den typisierten Zugriff auf neue Felder ohne Release der Anwendung verlangt (Option E der ersten
  Teilentscheidung;
  [`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen)
  c) ändert sich);
- der Betrieb die Schema-App nicht mit einer eigenen Rolle der Datenbank oder nicht vor dem Start der Anwendung
  ausführen kann (etwa durch eine Plattform ohne Hooks oder Vorab-Jobs);
- die Reflection im Framework-Teil ein Fehlerbild erzeugt, das der Annotationsprozessor (Option B der zweiten
  Teilentscheidung) vermiede, oder die Kotlin-Reflection nicht mehr gepflegt wird;
- ein Release des Generators oder des Runners der Referenzbestückung oder des Treibers eine Signatur oder Attestierung
  trägt, mit der der Erstbezug abgesichert werden kann;
- der Generator der Referenzbestückung eine kleinere Textlänge oder die Verengung eines `decimal` ohne Overlay erzeugt
  ([ADR-0034](0034-referenzbestueckung-der-schema-skripte.md)): dann meldet er für eine erweiterte Textlänge bzw. ein
  erweitertes `decimal` kein `irreversible` mehr (`GEN-08`), und die Rücknahme danach entsteht; prüfen, ob die Prüfung
  des Bestands durch die Datenbank (SPEC-257 Nr. 7 d)) für sie genügt;
- der Auftraggeber verlangt, dass eine Rücknahme `pseudonymization` ändert, oder dass die Schema-App Werte statt Zahlen
  liest: dann die fünfte Teilentscheidung neu bewerten (Option C oder E);
- ein Dialekt beim Verengen von `precision` oder `scale` den Bestand abweist, statt zu runden, oder DDL für ein
  `decimal` zurückrollt, sodass die Datenbank den Bestand selbst prüft: dann prüfen, ob das Zählen für diesen Dialekt
  entfallen kann (Option B).
- eine kompatible Änderung, die der Generator der Bestückung nicht erzeugt (`SCHEMA_GENERATION_BLOCKED`), ein
  verlangtes Release verhindert: dann prüfen, ob die Bestückung gewechselt oder die Regel der Kompatibilität
  (SPEC-255 Nr. 3) für diesen Fall geändert wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
