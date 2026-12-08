# Review-Report: slice-264 — Adaptergrenze — 2026-12-08

**Review-Art:** Code und Entwurf gegen Slice-Plan, Architektur, Spezifikation und Hard Rules.

**Gegenstand:** `slice-264`, `59fc40b1..101db9cf`. Fest geprüfter Stand `101db9cf`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- Neu ausgerichteter `slice-264`, ursprünglicher CHECK-Befund aus `slice-251`.
- [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), ARC-009, ARC-027, ARC-064,
  [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) und der Entwurf
  [ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md).
- SPEC-107, SPEC-253, SPEC-254, SPEC-256, SPEC-446 und SPEC-470, `AGENTS.md` §§3–6.
- Alt-/Neu-YAML und unabhängige Vergleichsklasse, JUnit-XML und Protokoll des PostgreSQL-Durchstichs,
  Git-Graph für den Kandidaten und die veröffentlichten Zweige.

---

## Findings

Das Schema folgt dem Reviewer-Skill und
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine offenen Findings | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) und Spezifikationsstraten | Geprüft, ohne Befund in der Produktgrenze. Das portable Quellenprofil deklariert Tabellen, Typen, Schlüssel und relationale Semantik. Der jeweilige Adapter besitzt die SQL-Ausgabe. PostgreSQL ist die konkrete Umsetzung dieses Slice. Ein eigener Oracle-Adapter kann dasselbe Quellenprofil verwenden und sein DDL selbst bestimmen. Der geplante explizite Oracle-Nachzug liegt außerhalb des geprüften Commits. [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md) ist bytegleich und [ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) benennt die Teilablösung. |
| Ressourceneingänge des PostgreSQL-Adapters | Geprüft, ohne Befund. Die volle Ableitung, die Ergänzungsableitung und die Registrierung der Installationstabellen verwenden den gleichen YAML-Leser. Jede Ressource mit `type: check` scheitert mit Ressourcen-, Tabellen- und Constraint-Anker. Die Negativfixture ist ein syntaktisch gültiger SQL-Ausdruck und prüft alle drei Einstiegspunkte. |
| Typisierte CHECKs und Ausgabeformat | Geprüft, ohne Befund. Die ENUM-Namen entsprechen der Regel der Typregistrierung und werden nach Bytefolge wieder als SQL-Literale ausgegeben. Die Boolean-Vorgabe für `singleton` bindet eine vorhandene Boolean-Spalte. Der gemeinsame Validator prüft Name, Typ und Tabellenspalte vor dem Rendern. Die Ausgabeköpfe, die CHECK-Namen und die Formatversion bleiben gleich. |
| PostgreSQL- und Adapter-Fehlerorakel | Geprüft, ohne Befund. Der reale d-migrate-Durchstich wendet das erzeugte DDL an. Er speichert `ACTIVE` und verlangt für die unzulässigen ENUM- bzw. Singleton-Werte SQLSTATE `23514` und den erwarteten Constraint-Namen. Der Audit-Durchstich benutzt den gültigen Installationskopf. Die RecordStore-Probe desselben Laufs belegt die Adapterabbildung einer CHECK-Verletzung auf den Constraint-Namen in `RecordViolation`. |
| Sensoren, Branchhistorie und veröffentlichte Zweige | Geprüft, ohne Befund. Die Sensorzeilen nennen Ressourcen und CHECKs. Die Branch-Abstammung des Kandidaten enthält die lokale frühere Wasm-Integration `2d65acd5` nicht. Der Live-Remote-Check zeigte `main` bei `67a89ba3` und `slice-219` bei `1d21beb0`. Auch deren Historie enthält weder diesen Commit noch die Parserdateien. |

## Laufnachweise

- Der PostgreSQL-Durchstich auf `101db9cf` meldet Erfolg. Die JUnit-Berichte weisen 101 Tests, null Fehler,
  null Fehlschläge und null übersprungene Tests aus. Beide Schemafälle sind grün.
- Ein separater Kompatibilitätslauf vergleicht den vollständigen Adapter-Bestand einschließlich Singleton und
  denselben ENUM-Snapshot auf altem und neuem Stand je JDK. Alle vier Rohdateien sind bytegleich und tragen
  SHA-256 `a14bfbd1e0adca72259a541efa944ada0b863c450008a7cd54b878a919ed0124`. Der Reviewer hat die Rohdateien
  mit `cmp` und `sha256sum` verglichen. Damit ist der zuvor offene Alt-Digest-Nachweis erbracht.
- Die Code-Nachschau startete keine Gradle- oder Docker-Läufe. Der vollständige Gate- und Mutationsnachweis
  gehört zur folgenden Verifikation. [ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) trägt
  am geprüften Stand `Proposed`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** —

## Verdikt

**Merge-blockierend:** nein. Die Adaptergrenze und der unveränderte Ausgabevertrag sind im geprüften Stand belegt.

**Übergabe:** Review an Architect und Verifier. Die ADR-Entscheidung und die vollständigen Gate-Nachweise folgen.
