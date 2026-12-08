# ADR-0028: Persistenzschema: Ableitung der Schemadatei

**Status:** Accepted

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-07`](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)

**Schärft:** [`ARC-064`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung),
[`SPEC-255`](../../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-259`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-262`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-263`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei)

## Kontext

[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) verlangt, dass der mitgelieferte
Persistenzadapter das physische Schema aus den registrierten Typen ableitet, reproduzierbar und mit demselben Digest bei
gleichen Typen, und nie DDL ausführt. Das Schema folgt den registrierten Typen
([ADR-0002](0002-code-first-objektmodell.md)): Eine Änderung eines Typs ändert die Tabellen, Spalten, Indizes und
Eindeutigkeiten. Eine eigene Persistenz anstelle des mitgelieferten Adapters erfüllt dieselben Port-Verträge
([`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wie sie ihr Schema anlegt,
legt das Framework nicht fest, und das ableitbare Schema liegt als Hilfsartefakt vor. Ob und womit eine Anwendung ihr
Schema anlegt und aktuell hält, gehört zur Anwendung, nicht zum Framework.

Ein Aufzählungstyp (`ENUM`) trägt eine Werteliste, die sich mit den Typen ändert. Setzt nur der Anwendungsfall sie
durch, nimmt die Datenbank von einem Schreiber an ihr vorbei jeden Text an. Setzt die Datenbank sie mit einem CHECK
durch, muss jede Änderung der Liste den alten CHECK ersetzen, und wer aus zwei Dateien ohne Blick auf eine Datenbank ein
Skript erzeugt, kann ihn nur unter einem Namen lösen, den die Datei selbst führt. Führt die Datei den Namen nicht,
vergibt ihn die Datenbank, und ein Werkzeug, das ohne Datenbank arbeitet, kennt ihn nicht.

Entscheidungsdruck: Ohne eine festgelegte Ableitung entstünde in jeder Installation ein eigenes Schema, das den Typen
nicht folgt, und eine Typänderung träfe die Datenbank erst im Betrieb. Eine Fehlentscheidung betrifft Daten und
Rechte: Ein Framework, das in der laufenden Anwendung DDL ausführte, bräuchte dort DDL-Rechte.

## Entscheidung

Wir wählen **die Ableitung einer Schemadatei aus den Snapshots durch den Persistenzadapter im Schemaformat `1.0`, das
die Spezifikation selbst vollständig festlegt, ohne dass das Framework DDL erzeugt oder ausführt**
([`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei)). Die Datei liegt als Artefakt vor;
ihre Verwendung ist Hilfe, kein Zwang. Wie eine Anwendung mit der Datei ihr Schema anlegt und aktuell hält (Werkzeuge,
Zeitpunkt, Rechte der Rolle), legt das Framework nicht fest; es prüft beim Start kein Versionszeichen der Datenbank und
liest die Struktur der Datenbank nicht zurück. Der Dialekt ist Eigenschaft des Persistenzadapters für PostgreSQL
([ADR-0038](0038-postgresql-als-produkt-des-persistenzadapters.md)); weitere Datenbankprodukte bedienen weitere Adapter,
die ihr Schema selbst ableiten.

Der Adapter leitet die Schemadatei deterministisch ab (Tabellen je Typ und Relation, Spalten nach
[`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung), Indizes und Eindeutigkeit aus den
Annotationen, Index auf der Form eines pseudonymisierten Attributs, Grundtabellen des Adapters) und bildet den Digest
über die Bytes
([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-259`](../../../spec/specification.md#3-defaults-und-konstanten)). Gleiche Typen ergeben dieselbe Datei in jeder
Komposition. Einen Aufzählungstyp bildet sie nach der zweiten Teilentscheidung als Textspalte mit einem benannten
CHECK ab, die Spalte eines pseudonymisierten Attributs nach der dritten als `text` ohne `max_length`. Jede
mandantengebundene Tabelle trägt `tenant_id`; Primärschlüssel und Indizes berücksichtigen die Spalte, und
Eindeutigkeitsindizes gelten je Mandant ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)).

**Schemaformat (Teilentscheidung 4).** Das Framework legt Struktur, Typen, kanonische Schreibweise und Version seiner
Schemadatei selbst fest: ein YAML-Dokument mit geschlossener Schlüsselmenge
([`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei)). Kein Dokument eines Werkzeugs
legt es aus; ob ein Werkzeug der Anwendung es liest, ist deren Sache. Dasselbe Format tragen die Schemaressourcen des
Adapters und der Module ([ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)) und die Schemadatei der Ablage.

**Fremdschlüssel.** Ein Fremdschlüssel des Formats verweist allein auf den Primärschlüssel der Zieltabelle, mit
`on_delete: restrict`; ein Verweis auf andere Spalten, auch auf die eines eindeutigen Index, ist ungültig
([`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei) Nr. 5 b)). Der mitgelieferte
Adapter behandelt die Abweisung durch einen Fremdschlüssel mit SQLSTATE `23001` und `23503` gleich und entscheidet den
Fehlercode nach der Operation, weil ein ohne `ON DELETE RESTRICT` angelegter Fremdschlüssel das Löschen mit `23503`
abweist ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3). So
hängt sein Verhalten nicht daran, ob die Anwendung die Klausel angelegt hat.

**Aufzählungstyp (Teilentscheidung 2).** Die Schemadatei führt die Spalte eines `ENUM` als `type: text` und in
`constraints` ihrer Tabelle genau einen benannten CHECK `{ name: ck_<spalte>, type: check, expression: "<spalte> IN
('A', 'B')" }`, also `ck_a_<attributeId>`, mit den Werten aufsteigend nach der Bytefolge ihrer Namen in UTF-8; `type:
enum` und `custom_types` führt sie nicht
([`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)). Die Reihenfolge der
Deklaration führt nur der Snapshot (`enumValues`), und der Anwendungsfall prüft die Werteliste zusätzlich. Den Namen
legt die Ableitung fest, nicht der Dialekt: Er ist je Tabelle eindeutig, weil `attributeId` je Typ eindeutig ist, und
hat höchstens 45 Byte ([`SPEC-262`](../../../spec/specification.md#3-defaults-und-konstanten)). Weil der Ausdruck die
Namen der Konstanten als Zeichenketten in SQL trägt, entsprechen sie `[A-Za-z][A-Za-z0-9_]*`
([`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung)). Eine geänderte Liste ändert
die Datei und damit den CHECK unter seinem Namen; eine reine Umordnung der Konstanten ändert die Datei nicht, nur den
Snapshot.

**Spalte eines pseudonymisierten Attributs (Teilentscheidung 3).** Die Spalte eines pseudonymisierten Attributs ist
`text` ohne `max_length`, auch bei `@Size(max)` am Attribut
([`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung)). Sie trägt nur die Form, deren
Länge ihr Format auf höchstens 111 Zeichen begrenzt; `PSEUDONYM_COLUMN_MAX_LENGTH` gilt nur für die Spalte `form` der
Formtabelle ([`SPEC-263`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)), und `@Size` prüft
der Anwendungsfall am Klartext (SPEC-254).

## Verglichene Alternativen

Teilentscheidung 1: Was leistet das Framework für das Schema der Datenbank?

| Option | Pro | Contra |
|---|---|---|
| **A — Der Persistenzadapter leitet die Schemadatei aus den Snapshots ab, erzeugt und führt kein DDL aus, die Anwendung entscheidet über die Verwendung (gewählt)** | Ein neutrales Format statt DDL je Dialekt; das Schema folgt den Typen aus einer Quelle; gleiche Typen ergeben dieselbe Datei und denselben Digest; das Framework braucht in der laufenden Anwendung keine DDL-Rechte; kein Werkzeug zur Migration ist im Framework festgelegt; bei eigener Persistenz liegt die Datei als Hilfsartefakt vor | Das Framework pflegt das Format selbst (Teilentscheidung 4); das Framework meldet eine Abweichung zwischen Typen und Datenbank nicht selbst, weder beim Start noch im Betrieb; wer das Schema anlegt und aktuell hält, ist die Anwendung, und das Framework liefert dafür kein Verfahren |
| B — Handgeschriebene Skripte eines Migrationswerkzeugs, keine Ableitung | Verbreitete, gut bekannte Werkzeuge; volle Kontrolle über das DDL | Die Skripte folgen nicht automatisch den Typen: Jede Typänderung braucht von Hand ein Skript, und die Abweichung zwischen Typ und Schema zeigt sich erst im Betrieb; [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) verlangt die Ableitung aus den Typen |
| C — Der Adapter führt das DDL beim Start oder zur Laufzeit selbst aus (eigene Automigration oder Generierung durch ein ORM, etwa Hibernate) | Kein eigener Schritt der Anwendung; das Schema folgt den Typen | Die laufende Anwendung bräuchte DDL-Rechte; das Framework hat keine JPA-Entitäten und verbietet JPA im Kern (`ARCH-NEG-01`); die Generierung zur Laufzeit liefert keinen prüfbaren Plan und keine Rücknahme; widerspricht [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), nach dem der Adapter nie DDL ausführt |
| D — Eigener DDL-Generator im Adapter, der das DDL als Skript ablegt | Volle Kontrolle, keine Fremdabhängigkeit | Wir bauen und warten Planung, Differenz und DDL je Dialekt selbst; die Fehlerklassen eines Migrationswerkzeugs (Teilzustand, Sperren, Umbenennen) sind aufwendig und riskant; jedes weitere Datenbankprodukt ist eigener Aufwand, und das Framework legte damit ein Verfahren fest, das [`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) der Anwendung überlässt |
| E — Schemaloser JSON-Speicher (eine Tabelle, ein Dokument je Objekt) | Kein Schema, keine Migration der Tabellen | Eindeutigkeit und Index je Feld nur über Ausdrucksindizes; Referenzintegrität (`restrict`) und Pflichtfelder liegen nicht in der Datenbank; ein Abzug trägt die Struktur nicht |

Teilentscheidung 2: Wie bildet die Schemadatei einen Aufzählungstyp ab? Die Option legt fest, was das Format ausdrückt
und woraus ein Werkzeug der Anwendung das Schema erzeugt; B, C und E wären Erweiterungen des Formats.

| Option | Pro | Contra |
|---|---|---|
| **A — `text` mit genau einem benannten CHECK `ck_<spalte>` in `constraints` der Schemadatei, Werte sortiert (gewählt)** | Die Datenbank setzt die Werteliste durch, auch gegen einen Schreiber an der UnitOfWork vorbei; den Namen legt die Ableitung fest, er ist je Tabelle eindeutig und kurz (höchstens 45 Byte), kein Name der Datenbank; ein Werkzeug ohne Datenbank kann den alten CHECK unter dem Namen lösen, den die Datei führt; derselbe Wertevorrat in anderer Schreibweise ergibt keine Änderung der Datei; eine Umordnung ändert die Datei nicht | Der CHECK trägt einen SQL-Ausdruck (`<spalte> IN (…)`), der vom Dialekt abhängt, eine Ausnahme von der Regel „Prüfung statt Constraint“ (SPEC-254); die Namen der Konstanten sind auf `[A-Za-z][A-Za-z0-9_]*` begrenzt; das Anlegen eines CHECK prüft jede Zeile der Tabelle und kann je nach Dialekt Zugriffe sperren |
| B — `type: enum` mit `values` (Inline), ohne Namen des CHECK | Die Schemadatei bleibt frei von SQL-Ausdrücken; eine Datei je Stand | Eine geänderte Liste lässt sich Datei gegen Datei nicht in ein Skript fassen, weil die Datei den Namen des alten CHECK nicht kennt (die Datenbank vergibt ihn); gegen eine Datenbank wäre der Name bekannt, aber das ist ein Plan gegen eine Datenbank; ungequotete Werte wie `OFF` und `ON` liest YAML 1.1 als Wahrheitswert |
| C — Benannter Typ (`custom_types` mit `kind: enum` und `ref_type`, in PostgreSQL `CREATE TYPE … AS ENUM`) | Ein Typ der Datenbank, die Werteliste steht im Katalog | Die Änderung der Werte eines benannten Typs ist ein eigenes DDL (`ALTER TYPE`), das nicht jedes Werkzeug Datei gegen Datei erzeugt; sonst bliebe jede Änderung der Liste DDL von Hand |
| D — `text` ohne CHECK, nur der Anwendungsfall prüft die Liste | Kein CHECK, kein Name, keine Sperre beim Anlegen; jede Änderung der Liste ohne Skript | Keine Durchsetzung in der Datenbank: Ein Schreiber an der UnitOfWork vorbei setzt jeden Text, und ein Abzug trägt die Liste nicht |
| E — `type: enum` mit `values` (Inline) und `values_constraint: ck_<spalte>` | Keine SQL-Ausdrücke in der Schemadatei; der Name steht in der Datei | Ein weiterer Schlüssel des Formats, den jedes Werkzeug oder jede Überführung kennen muss; ein Vergleich der Datei mit einer Datenbank müsste die Aufzählung der Datei mit dem Text der Datenbank gleichsetzen, und ein Werkzeug, das das nicht leistet, meldet bei passender Datenbank stets einen Unterschied |

Teilentscheidung 3: Welchen Typ hat die Spalte eines pseudonymisierten Attributs?

| Option | Pro | Contra |
|---|---|---|
| **A — `text` ohne `max_length`, auch bei `@Size(max)` am Attribut (gewählt)** | Die Spalte trägt nur die Form, deren Länge das Format begrenzt, nicht den Klartext, dessen Höchstlänge `@Size(max)` angibt; die Länge steht nur einmal fest, im Format der Form | Die Datenbank begrenzt die Länge der Spalte nicht; ein Schreiber an der UnitOfWork vorbei kann längeren Text setzen, wie bei jeder Prüfung statt Constraint (SPEC-254) |
| B — `text` mit `max_length` gleich `PSEUDONYM_COLUMN_MAX_LENGTH` (128) | Die Datenbank begrenzt die Länge der Form | Eine zweite Festlegung der Länge neben dem Format der Form (höchstens 111 Zeichen); ändert sich das Format, ändert sich die Spalte mit |
| C — `max_length` der Spalte gleich `@Size(max)` des Attributs | Die Länge der Spalte folgt dem Attribut | Die Form (bis 111 Zeichen, SPEC-263) passt nicht in eine kürzere Spalte; die Länge der Spalte folgte dem Klartext, den sie nicht trägt |

Teilentscheidung 4: Wer legt das Format der Schemadatei fest, und welche Form hat es?

| Option | Pro | Contra |
|---|---|---|
| **A — Eigene Festlegung in der Spezifikation, YAML mit geschlossener Schlüsselmenge (gewählt)** | Der öffentliche Vertrag ändert sich nur durch das Framework; er steht vollständig im Repository und ist prüfbar; zeilenweise lesbar | Format, Version und Prüfung pflegt das Framework; ein Werkzeug, das die Form nicht liest, braucht eine Überführung, die die Anwendung baut; YAML braucht Regeln gegen mehrdeutige Schreibweisen |
| B — Schemaformat `1.0` von d-migrate mit Anhang F seines Anwenderhandbuchs als normativer Quelle | Weniger eigener Text; d-migrate liest die Datei ohne Überführung | Ein Release des Werkzeugs kann den Vertrag des Persistenzadapters ändern; das Framework bevorzugte ein Produkt; die Quelle liegt außerhalb des Repositorys |
| C — Eigene Festlegung als kanonisches JSON wie der Snapshot ([`SPEC-255`](../../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich)) | Eine Regel der Schreibweise für Snapshot und Datei | Ohne Leerraum ist eine Änderung im Diff nicht prüfbar |
| D — SQL-DDL eines Dialekts als Austauschform | Jedes Datenbankwerkzeug liest es | Das Framework erzeugte DDL, was Teilentscheidung 1 ausschließt; je Dialekt ein anderes Format |

Die Kompatibilitätsprobe P11 in [ADR-0034](0034-migrationsschritt-generator-d-migrate.md) verwendet von Hand
geschriebene Dateien nach `SPEC-470`. Derselbe erwartete PostgreSQL-Katalog entsteht mit d-migrate `1.17.0` aus dem
Anfangsskript für den Folgestand und aus der Migration vom Vorgänger. Die Ableitung aus den registrierten Typen
und die Byte-Gleichheit mit gleichem Digest sind Gegenstand des unten beschriebenen Ableitungstests des
Persistenzadapters.

## Konsequenzen

- Positiv: Das Schema folgt den Typen aus einer Quelle; gleiche Typen ergeben in jeder Komposition dieselbe Datei und
  denselben Digest ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
  [`SPEC-259`](../../../spec/specification.md#3-defaults-und-konstanten)).
- Positiv: Das Framework führt in der laufenden Anwendung nie DDL aus und braucht dort keine DDL-Rechte; welche Rechte
  der Betreiber der Rolle gibt, mit der die Anwendung verbunden ist, legt es nicht fest.
- Positiv: Das Framework legt kein Werkzeug zur Migration fest; kein veröffentlichtes Artefakt des Frameworks trägt
  eines in seiner Lieferkette. Ein weiteres Datenbankprodukt ist ein weiterer Adapter, der sein Schema selbst ableitet.
- Positiv: Die Datenbank setzt die Werteliste eines `ENUM` unter einem Namen durch, den die Ableitung festlegt.
- Negativ: Das Framework meldet eine Abweichung zwischen den registrierten Typen und der Datenbank nicht: Es prüft beim
  Start kein Versionszeichen, liest keinen Katalog zurück und veröffentlicht keinen Stand der Typen. Eine Anwendung, die
  das braucht, prüft es selbst, etwa mit dem Vergleich zweier Snapshots
  ([`SPEC-255`](../../../spec/specification.md#spec-255--snapshot-ableitung-version-und-vergleich)) oder
  ihrem Migrationsverfahren.
- Negativ: Ändert eine Anwendung die Werteliste eines `ENUM`, prüft die Datenbank beim Anlegen des CHECK jede Zeile der
  Tabelle und hält je nach Dialekt eine Sperre
  ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)).
- Positiv: Der Vertrag der Schemadatei steht vollständig in der Spezifikation; ein Versionswechsel eines Werkzeugs
  ändert ihn nicht.
- Negativ: Wer ein Werkzeug nutzt, das die Form nicht liest, überführt die Datei selbst.
- Negativ: Das Format drückt keinen Verweis auf eindeutige Spalten außerhalb des Primärschlüssels aus; ein Grundschema
  verweist allein auf Primärschlüssel.
- Akzeptiertes Negativ: Ein Werkzeug kann ein eigenes Format mit derselben Versionskennung `1.0` führen, ohne dass beide
  gleich sind. Die Kennung bleibt, weil allein
  [`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei) das Format festlegt und eine
  andere Kennung die Datei ohne Nutzen für die Anwendung änderte.
- Folgepflicht: Ein weiterer Schlüssel, Typ oder Wert des Formats ist eine neue Formatversion
  ([`SPEC-470`](../../../spec/specification.md#spec-470--schemaformat-der-schemadatei) Nr. 8); jede Änderung der
  Ableitung ändert den Digest.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Gibt der Betreiber der Rolle, mit der die Anwendung verbunden ist, DDL-Rechte, kann ein kompromittierter Prozess der Anwendung das Schema ändern; kein Test des Frameworks deckt das (`THR-031`) | `ARC-064` | Das Framework führt nie DDL aus und braucht keine DDL-Rechte; die Rechte der Rolle vergibt der Betreiber, der sie verantwortet | das Framework in der laufenden Anwendung DDL-Rechte braucht |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Ableitungstest des Persistenzadapters | Dieselben Typmodule zweimal abgeleitet ergeben byte-gleiche Dateien und denselben Digest; die Datei ist nach `SPEC-470` gültig und kanonisch geschrieben, eine Ressource mit unbekanntem Schlüssel oder Typ lässt die Ableitung scheitern; ein `ENUM` ergibt `text` mit `ck_<spalte>`; jede mandantengebundene Tabelle führt `tenant_id` ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)) | `make test` |
| Architekturtest | Der Persistenzadapter führt kein DDL aus; Kern, IAM-Module und Application-Schicht importieren keinen Datenbanktreiber ([`SPEC-022`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)) | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Ableitung oder ein Grundschema eine Struktur braucht, die das Format nicht ausdrückt, etwa einen Typ für
  Bytefolgen, ein anderes `on_delete` oder einen Verweis auf andere Spalten als den Primärschlüssel;
- eine Anwendung mit der Datei kein Schema anlegen kann, etwa weil das Format einen Typ der Typabbildung nicht
  ausdrückt;
- ein Wert der Werteliste eines `ENUM` die Namensregel `[A-Za-z][A-Za-z0-9_]*` nicht erfüllen kann und der Auftraggeber
  ihn verlangt;
- der Auftraggeber eine Prüfung des Schemas beim Start oder im Betrieb verlangt: dann ist das eine neue Anforderung im
  Lastenheft, und diese ADR wird durch eine Folge-ADR abgelöst;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |
