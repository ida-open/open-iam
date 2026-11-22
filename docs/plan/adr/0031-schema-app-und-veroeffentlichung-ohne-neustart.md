# ADR-0031: Schema-App und Veröffentlichung ohne Neustart

**Status:** Proposed

**Datum:** 2026-11-22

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
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)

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
[`SPEC-278`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-282`](../../../spec/spezifikation.md#spec-282--referenzbestückung-der-schema-werkzeugkette),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-110`](../../../spec/spezifikation.md#spec-110--iam-artefaktmatrix),
[`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben)

## Kontext

[`LH-FA-35`](../../../spec/lastenheft.md#lh-fa-35--schema-ohne-neustart-der-anwendung-veröffentlichen) verlangt, dass
ein neues Release der Typen und des Persistenzschemas im Betrieb ohne Neustart der laufenden Anwendung veröffentlicht
wird: Ein neues Feld soll sofort über die generischen Schnittstellen nutzbar sein. Bisher gilt
([ADR-0028](0028-persistenzschema-und-schema-migration.md)): Das Schema ändert ein Migrationslauf des Betreibers, das
Framework braucht im Betrieb keine DDL-Rechte und prüft beim Start das Versionszeichen; ein neues Release der Typen
bedeutet damit einen Neustart. Das Framework muss ohne DDL-Rechte auskommen, Typen sind Daten ohne Logik
([ADR-0002](0002-code-first-objektmodell.md)), jedes Werkzeug ist gepinnt, und Build und Betrieb laufen Docker-only.

Entscheidungsdruck: Das Schema ist der Teil, dessen Fehlentscheidung Daten und Rechtetrennung trifft. Ein Weg, das
Schema ohne Neustart zu ändern, darf dem Framework in der laufenden Anwendung keine DDL-Rechte geben und keinen
schreibenden Pfad für Typen zur Laufzeit öffnen
([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), Out-of-Scope).

## Entscheidung

Wir wählen **ein eigenes, privilegiertes Programm des Betreibers (Schema-App), das aus den Typmodulen Snapshots und
Schemadatei ableitet, die im Build erzeugten, durch SHA-256 festgelegten Skripte über einen Runner hinter dem Port
`SchemaMigrationRunner` selbst ausführt und in einer Transaktion Versionszeichen und Snapshots veröffentlicht, als
einzige Stelle, die den Stand der Typen veröffentlicht, auch bei eigener Persistenz, und die das Schema des
mitgelieferten Adapters migriert, und ein
Framework, das in der laufenden Anwendung den veröffentlichten Stand ohne Neustart nachlädt, ohne die Datenbank zu
ändern, und beim Start nur prüft, ob die registrierten Typen zum veröffentlichten Stand passen, und sonst den Start
verweigert**. Beim Start veröffentlicht und migriert das Framework nichts. Die Schema-App braucht keinen externen
Migrationsschritt und keinen weiteren Container; welches Werkzeug der Runner ist, legt das Framework nicht fest
([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)). Je Release läuft zuerst die Schema-App, danach folgt
der Start mit den neuen Typen; die Stufen zählt
[`SPEC-257`](../../../spec/spezifikation.md#spec-257--migrationsablauf-und-nachweise) Nr. 2.

Die Schema-App enthält keine Geschäftslogik und läuft mit einer eigenen Rolle der Datenbank; ihr Start ist berechtigt
und auditiert, ein destruktiver Lauf braucht die Freigabe eines zweiten Principals
([`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle)). Das Framework
lädt in der laufenden Anwendung auf Ereignis oder nach `SCHEMA_RELOAD_INTERVAL`, prüft jeden Snapshot auf Digest,
Ordinal, Lesbarkeit und Kompatibilität, aktiviert ihn atomar für neue Auswertungen, lässt laufende Auswertungen auf
ihrem gepinnten Snapshot und behält bei einem Fehler den bisherigen Stand
([`SPEC-270`](../../../spec/spezifikation.md#spec-270--veröffentlichung-und-nachladen-ohne-neustart)). Inkompatible
Änderungen laufen im Betrieb in zwei Schritten (erweitern, später verengen), die Rücknahme in umgekehrter Reihenfolge
als Vorwärtskorrektur
([`SPEC-271`](../../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme)).

Zwei Teilentscheidungen gehören dazu. Erstens liest die Schema-App die Typmodule als Build-Abhängigkeit **per
Reflection** im eigenen Prozess; die Annotationen haben die Laufzeit-Retention `RUNTIME`. Das widerspricht dem Verbot
der Reflection im Typmodul nicht
([`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 1): Es gilt für den Code
innerhalb des Moduls, die Reflection liegt im Framework-Teil. Zweitens ist ein **Typmodul eine eigene Bibliothek**
(eigenes Gradle-Projekt und Maven-Artefakt), und die Schema-App referenziert dasselbe Artefakt in derselben Version
wie die Anwendung; die Typen der IAM-Module liefern eigene Typartefakte. Nur so ergeben beide denselben Snapshot-Digest.

## Verglichene Alternativen

Teilentscheidung 1: Wie wird das Schema ohne Neustart der Anwendung veröffentlicht?

| Option | Pro | Contra |
|---|---|---|
| **A — Schema-App mit eigener Rolle, Nachladen in der Anwendung (gewählt)** | Das Framework in der laufenden Anwendung bleibt ohne DDL-Rechte; die privilegierte Stelle ist ein eigenes, kleines Programm ohne Geschäftslogik mit eigener Berechtigung, Freigabe und Audit; Reihenfolge und Idempotenz sind prüfbar; Nachladen ist lesend und fail-closed; die Schritte des Migrationsverfahrens ([ADR-0028](0028-persistenzschema-und-schema-migration.md)) bleiben dieselben | Ein weiteres Artefakt, ein weiteres privilegiertes Programm und eine weitere Rolle im Betrieb, in Lieferkette und Threat Model; die Schema-App kann einen gültig aussehenden Stand veröffentlichen, wer ihre Rolle hat; Instanzen mit verschiedenem Stand müssen zusammen laufen; ein typisierter Zugriff braucht weiterhin ein Release der Anwendung |
| B — DDL in der Anwendung mit einer zweiten Verbindung (DDL-Rolle) | Kein weiteres Artefakt; Veröffentlichung und Nachladen im selben Prozess | Der Prozess der Anwendung hielte DDL-Rechte und Zugangsdaten dafür; ein Fehler oder eine Schwachstelle in ihm wirkte mit diesen Rechten; die Trennung der Rollen von [ADR-0028](0028-persistenzschema-und-schema-migration.md) entfällt |
| C — Neustart nach dem Build (der Stand vor dem Release) | Einfach, kein Nachladen, kein Zustand mit gemischtem Stand | Verfehlt die Anforderung: Jedes neue Feld kostet einen Neustart und bei mehreren Instanzen einen gestaffelten Austausch |
| D — Administrations-Schnittstelle zur Laufzeit (REST-Operation zum Veröffentlichen) | Bequem für einen Betreiber | Ein schreibender Pfad für Typen und Schema in der Anwendung, den [`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ausschließt; der Prozess der Anwendung bräuchte DDL-Rechte oder eine Vermittlung; neue Angriffsfläche an der Trust Boundary der Nutzer |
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

## Konsequenzen

- Positiv: Ein neues optionales Feld ist nach dem Lauf der Schema-App ohne Neustart nutzbar; das Framework in der
  laufenden Anwendung bleibt ohne DDL-Rechte, und ein Fehler beim Nachladen lässt den bisherigen Stand aktiv.
- Positiv: Die privilegierte Stelle ist klein und prüfbar: eigene Rolle, Berechtigung `schema.publish`,
  Vier-Augen-Freigabe, Audit-Ereignis `SCHEMA_PUBLISH`, Bericht im Release-Nachweis.
- Negativ: Ein weiteres privilegiertes Programm mit Schreibrechten auf Versionszeichen und Snapshots; wer seine Rolle
  hat, kann einen gültig aussehenden Stand veröffentlichen (Restrisiko, THR-032). Die Schema-App mit ihrem Runner und
  die Skripte gehören zur Lieferkette ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)); der Erstbezug der
  Werkzeuge bleibt ein dokumentiertes Restrisiko
  ([`SPEC-272`](../../../spec/spezifikation.md#spec-272--werkzeugkette-der-schema-skripte-form-pinning-und-vertrauensgrenze)).
- Negativ: Instanzen mit verschiedenem Stand laufen zusammen; einer Instanz mit älterem Release, die nach der
  Veröffentlichung neu startet, verweigert das Framework den Start (fail-closed). Das ist gewollt, erzeugt aber im
  gestaffelten Austausch einen kurzen Zustand mit weniger Instanzen.
- Negativ: Die Rücknahme ist aufwendig: Sie ist eine Vorwärtskorrektur mit einem neuen Skript, veröffentlicht den
  früheren Stand erneut und braucht bei einer Differenz, die Daten entfernt, die Freigabe eines zweiten Principals;
  inkompatible Änderungen brauchen zwei Läufe und eine abgeschlossene Datenmigration dazwischen.
- Negativ: Die Reihenfolge je Release ist eine Betriebsregel; ohne sie verweigert das Framework den Start. Mit Helm
  lässt sie sich als Hook `pre-install` und `pre-upgrade` umsetzen; die Aussage, `post-upgrade` führe mit `--wait` zu
  einer Verklemmung, ist für `post-upgrade` gegen die Helm-Dokumentation zu prüfen, belegt ist sie dort für
  `post-install`
  ([`SPEC-271`](../../../spec/spezifikation.md#spec-271--betriebsregel-reihenfolge-idempotenz-inkompatible-änderungen-und-rücknahme)
  Nr. 5). Ein Helm-Chart ist nicht Teil der Lieferung.
- Negativ: Der typisierte Zugriff auf ein neues Feld im Code der Anwendung braucht weiterhin ein Release der Anwendung;
  die Schema-App ändert daran nichts.
- Folgepflicht: Die Typartefakte der IAM-Module und die Erweiterung freigegebener Framework-Typen sind in
  [`SPEC-253`](../../../spec/spezifikation.md#spec-253--typdeklaration-und-registrierung) Nr. 7 bis Nr. 9 festgelegt
  ([ADR-0002](0002-code-first-objektmodell.md)); Erzeugung der Skripte und Pinning stehen in
  [ADR-0028](0028-persistenzschema-und-schema-migration.md), der Port des Runners und die Wahl der Referenzbestückung in
  [ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Schema-E2E | `SCHEMA-E2E-013` bis `SCHEMA-E2E-019`, `SCHEMA-E2E-022` und `SCHEMA-E2E-023`: Veröffentlichung ohne Neustart, gepinnte Auswertung, Nachladen mit Fehlerfällen, Reihenfolge im Deployment, Idempotenz, Berechtigung, Expand und Contract, Lesen der Typmodule; Digest der Schema-App gleich dem beim Start des Frameworks ([`SPEC-258`](../../../spec/spezifikation.md#spec-258--schema-e2e-szenarien-und-gates)) | `make schema-e2e-embedded`, `make schema-e2e-distributed`, `make schema-e2e-report` |
| Architekturtest | `ARCH-NEG-12` und `ARCH-NEG-13`: Logik oder Abhängigkeit in einem Typmodul, Geschäftslogik oder Adapter in der Schema-App ([`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures)) | `make architecture-check` |
| Schema-Prüfung | Ableitung und Skripte byte-gleich, Kompatibilität, Erweiterungen, SHA-256 der Artefakte ([`SPEC-266`](../../../spec/spezifikation.md#7-festlegungen-der-harness-werkzeuge)) | `make schema-check` |
| Security-Negativtest | `SEC-28`: Berechtigung, Freigabe, veränderter Snapshot beim Nachladen, Rolle der Anwendung ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber den typisierten Zugriff auf neue Felder ohne Release der Anwendung verlangt (Option E der ersten
  Teilentscheidung);
- der Betrieb die Schema-App nicht mit einer eigenen Rolle der Datenbank oder nicht vor dem Start der Anwendung
  ausführen kann (etwa durch eine Plattform ohne Hooks oder Vorab-Jobs);
- die Reflection im Framework-Teil ein Fehlerbild erzeugt, das der Annotationsprozessor (Option B der zweiten
  Teilentscheidung) vermiede, oder die Kotlin-Reflection nicht mehr gepflegt wird;
- ein Release von d-migrate, des Runners oder des Treibers eine Signatur oder Attestierung trägt, mit der der Erstbezug
  abgesichert werden kann.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
