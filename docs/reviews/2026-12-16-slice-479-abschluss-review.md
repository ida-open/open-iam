# Review-Report: Slice 479 — 2026-12-16

**Review-Art:** Code und Sensorbeschreibungen gegen Slice-Plan, Entscheidungen und Konventionen.

**Gegenstand:** `slice-479`, Quell-Diff `008725842e3f5cb48d9893ba4ac4c318bf771839..80e3a5ee5`.
Geprüfter Quellcommit `80e3a5ee5681f96a5cc4be15e79a09202ba32e96`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-479` §1 und §3, `wave-011-testabdeckung`, `AGENTS.md` §3, §4 und §6.
- [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) Happy und Negative,
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), `SPEC-256` Nr. 2, 4, 6 und 11,
  `SPEC-542` Anm. 10 Nr. 6–8, `ARC-009` und `ARC-064`.
- [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- `slice-350` für die offene Persistenzabdeckung und die jüngeren Persistenz-Reviews zu
  `slice-338`, `slice-339`, `slice-340`, `slice-474` und `slice-478` für Tag-Reichweite, Sensorbindung
  und die Nachweisbindung an den jeweils geprüften Stand.

---

## Findings

Keine offenen Code-Review-Befunde im geprüften Quell-Diff.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Schema-Happy · `PostgresSchemaIntegrationTest.kt` | Geprüft, ohne Befund. Zwei Ableitungen vergleichen die vollständigen Bytes und den Digest. Die neutrale Fixture stimmt bytegleich mit der Ableitung überein. Das vorhandene, durch die Generatoreinheit gebundene DDL wird auf der Fixture-Datenbank installiert. PostgreSQL meldet beim doppelten Feldwert im selben Mandanten `23P01`. Der `EXPLAIN`-Plan weist den Feldindex aus und verliert ihn bei der vorhandenen Constraint-Gegenprobe. |
| Fachwert und Transaktionsgrenze | Geprüft, ohne Befund. Der gültige Typ `schema_device` trägt den eindeutigen TEXT-Wert und einen zulässigen ENUM-Wert. Der öffentliche Objektadapter schreibt in die Live- und Historientabelle. Der zweite Aufruf von `execute` leiht eine eigene Verbindung und liest den vollständigen `ObjectInstance` per Objektkennung. `assertEquals` beobachtet Mandant, Kennung, Typ, Schemaversion des Objekts, Objektversion und beide Attributwerte. |
| Schema-Negative · Rollen- und Kataloggrenze | Geprüft, ohne Befund. Die frische Kopie derselben Fixture erhält eine eigene Login-Rolle mit `USAGE`, `SELECT` und `INSERT` auf den erforderlichen Tabellen. Die getrennte Admin-Abfrage prüft vor und nach dem Lauf fehlende Schema-, Datenbank- und Temporär-CREATE-Rechte und fehlende Mitgliedschaft in den Tabelleneigentümerrollen. Die Verbindung des unter Test stehenden Pfads wird mit dieser Login-Rolle geöffnet. Die Katalogprojektion vergleicht Relationen, Spalten, Constraints und Indizes. |
| JDBC-Beobachter und Initialisierung | Geprüft, ohne Befund. Der Beobachter steht vor den öffentlichen Konstruktoren von Objektadapter und Unit of Work. Nach ihrem Aufbau ist die Verbindungszahl null. Danach beobachtet er je Transaktion die JDBC-Aufrufe, Vorbereitung, Ausführung und Commit. Es sind genau zwei Inserts und ein Select am echten Treiber. Der Beobachter reicht Werte und ursprüngliche Treiberausnahmen weiter. Die Spur bezeichnet die JDBC-API-Aufrufe am geprüften Adapterpfad. `schema_version` im Objekt-Insert schreibt den fachlichen Objektwert. |
| Architektur und Messstufe | Geprüft, ohne Befund. Der Diff betrifft den Integrationsquellsatz und seine Doku. Rollen-Setup und Katalogabfrage laufen im isolierten PostgreSQL-Aufbau. Die JDBC-Dekoration beobachtet den realen Treiber. Produktcode, Coverage-Grenzen, Fixture-DDL und Werkzeuginventar sind außerhalb des Diffs. Die Auslöserliste der E2E-Pflicht enthält seine Pfade nicht. |
| Sensoren und Testtags | Geprüft, ohne Befund. Sensorindex und Beschreibung führen jeweils die neuen Prüfungen. Die zwei neuen KDoc-Tags stehen an den jeweiligen Testmethoden und verwenden `Happy` beziehungsweise `Negative`. `Boundary` bleibt offen. Der Matrixstatus der Integrationseinheit bindet an die Prüfung des Eingangshashs. Die Tags allein tragen die Fallzählung. |

### Abgleich mit dem Plan

Die Dateipfade des Quell-Diffs entsprechen dem Plan §3. Beide Fälle beobachten die geplanten Ausgänge.
Der Happy-Fall verwendet dieselbe Schema-Fixture für die registrierte Adapter-Rundreise und die physische
Prüfung von Eindeutigkeit und Index. Der Negative-Fall verwendet einen eigenen Klon und beobachtet den
Aufbau des Objektadapters, seine Transaktionen und die getrennte Katalog- und Rechteprüfung. Die Testabdeckung
des Anwendungsstarts für `SEC-26` (b) ist ein eigener vertraglicher Prüfträger.

Die Nachweise für PostgreSQL-Ausführung, Matrixabgänge, echte Stempel und Gegenproben gehören in die
Lieferbelege. Der Quellreview prüfte ihren Träger statisch. Der Verifier prüft ihre Bindung an §2 und den
exakten Lieferstand.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein im Quellreview auf `80e3a5ee5`.

**Übergabe:** Verifikation auf dem technischen Lieferstand nach dem PostgreSQL-Lauf, einschließlich
Matrixdifferenz, Integrationsstempeln, Gegenproben und Vollgate-Beleg.
