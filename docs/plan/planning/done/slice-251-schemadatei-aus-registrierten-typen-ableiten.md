# Slice slice-251: PostgreSQL-Schemadatei aus registrierten Typen ableiten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-254` · `SPEC-255` · `SPEC-256` · `SPEC-259` · `SPEC-446` · `SPEC-470`.

**Verantwortlich:** Codex (Implementer).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die öffentliche Ableitung des PostgreSQL-Adapters bildet aus den Snapshots registrierter Typen und
Schemaressourcen die kanonische Datei nach SPEC-470 samt Digest. Der Nachweis wendet das daraus erzeugte SQL auf
eine leere PostgreSQL-Datenbank an und belegt die Wirkung für zwei Mandanten.

- Die Anwendung des DDL erfolgt im Nachweis. Die Ableitung selbst hat keinen Datenbankzugriff.
- Die Schemaressourcen der IAM-Module liefert
  [slice-053](../done/slice-053-commandledger-verletzungen-und-schemaressource.md).
  Der Adapter liest die Ressourcen über den Classpath. Er braucht dazu keine Abhängigkeit zu IAM-Modulen.
- Die Flyway-Ausführung, Parität aller Kompositionen und der Release-Nachweis gehören nach SPEC-282 und SPEC-283
  zur Referenzanwendung. Dieser Slice trägt den reproduzierbaren Adapter-Nachweis an echter PostgreSQL.

## 2. Definition of Done

- [x] Die öffentliche Ableitung erzeugt aus Objekttypen, Relationen, Typerweiterungen und Schemaressourcen eine nach
      SPEC-470 kanonische Datei. Ungültige Ressourcen scheitern mit einer Diagnose. Zwei unabhängige Registrierungen
      desselben Typmoduls liefern byte-gleiche Dateien mit gleichem `persistenceSchemaDigest`.
- [x] Aus dieser Datei erzeugtes DDL läuft auf leerer PostgreSQL. Die Probe belegt Speichern und Lesen in zwei
      Mandanten, wirksame Eindeutigkeit je Mandant, einen wirksamen Index und die Mandantengrenze der Fremdschlüssel
      nach. Eine Gegenprobe zeigt, dass eine fehlende Schemaeigenschaft den Nachweis bricht.
- [x] `make gates` grün.
- [x] Unabhängiger Review und Verifikation mit Belegen unter `docs/reviews/`.
- [x] Dokumentation der öffentlichen Ableitung und ihrer Aufrufgrenze aktualisiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag und Prüfung des Beobachtungs-Registers geschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang. Die drei Paarungen prüft die Wellen-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | neu | Öffentliche Ableitung aus den vorhandenen Snapshots, Grundschema-Ressource und kanonische Ausgabe samt Digest nach SPEC-256 und SPEC-470 |
| Adapter-Tests | neu | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung): Registrierungen variieren, Ressourcen und Ausgabe prüfen, gleiche Bytes und unabhängigen SHA-256 belegen |
| PostgreSQL-Testumgebung | neu | [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung): Erzeugung aus der Testausgabe, leere Datenbank, Katalog, Lesen und Schreiben, Abweisungen und Indexwirkung |

Beim Start das erwartete Format und die Eingänge am Typkatalog sowie die Akzeptanzfälle aus `slice-016` M-6 und
`slice-017` M-11 gegen die Roadmap prüfen. Eine reine Umordnung der ENUM-Konstanten muss denselben Digest ergeben.

Die YAML-1.2-Ressourcen liest ausschließlich der PostgreSQL-Adapter mit `org.snakeyaml:snakeyaml-engine:2.10`
von Maven Central. Die Signaturen von JAR und POM wurden mit dem Fingerabdruck
`2FC53E6B1F681184F4CCD637F5C81DE10A0B8ECC` geprüft. Die SHA-256-Werte stimmen mit dem Pin des SOLID-Prüfprojekts
überein. Die Modulmatrix und die Kanten-Allowlist führen die Bibliothek als interne Abhängigkeit des Adapters.
Der PostgreSQL-Prüfpfad verwendet den bestehenden Compose-Einstieg. Die produktive Zuordnung der vom Schema
abgeleiteten Spalten zu den Speicheroperationen gehört zum Speicherschnitt in §4 der Welle.
[slice-264](../in-progress/slice-264-check-spalten-im-postgresql-schema-pruefen.md) trägt die Abweisung von CHECKs
aus den Ressourcen und den Nachweis der im Adapter erzeugten und wirksamen CHECK-Ausdrücke.

## 4. Trigger

**Start** (`next` → `in-progress`): `wave-003-persistenz` eröffnet,
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md) und
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) auf `Accepted`, verantwortlicher Implementer
und freier WIP-Slot.

- `in-progress` → `next`: Parser, Grundschema oder Datenbanknachweis müssen einen eigenen lieferbaren Zuschnitt
  bekommen, weil ihre gemeinsame Fertigstellung die DoD nicht in einem Slice hält.
- `in-progress` → `open`: Ein erforderlicher Snapshot-Eingang oder ein Vertrag der Schemaressourcen ist ungeklärt.

## 5. Closure-Trigger

Byte- und Digestvergleich sowie der PostgreSQL-Nachweis laufen grün. Unabhängige Verifikation und Lerneintrag
liegen vor.

## 6. Risiken und offene Punkte

- Ein handgeschriebenes Fixture ersetzt versehentlich das Ergebnis der öffentlichen Ableitung. Der Datenbanknachweis
  verwendet das Artefakt aus dem Testlauf und bindet es über seinen Digest. **Ausgang:** entfallen.
  Die Testausgabe speist den gepinnten Generator. Der separate Digest prüft die registrierten Typen.
- Namens- und Sortierregeln sind ohne Gegenprobe leicht zu verletzen. Register `BEO-ALL/tragende-stelle-ohne-fall`.
  **Ausgang:** entfallen.
  Die Ressourcengrenze und der unabhängige Bytevergleich belegen Ordnung und Namensgrenzen.
- Ein Schlüssel oder Fremdschlüssel lässt den Mandanten aus. Die Probe belegt gleiche Schlüsselwerte in zwei
  Mandanten und weist den mandantenübergreifenden Verweis ab (`BEO-ALL/schluessel-ohne-dimension-des-datenmodells`).
  **Ausgang:** entfallen.
  Der mandantenfremde Verweis scheitert mit SQLSTATE 23503. Ohne Fremdschlüssel bleibt die Ausnahme aus.

## 7. Closure-Notiz

- **Was hat funktioniert:** Unabhängige Registrierungen liefern gleiche kanonische Bytes und denselben SHA-256. Auf
  leerer PostgreSQL belegt die Datei Speicherung in zwei Mandanten, Eindeutigkeit, Index und Fremdschlüssel.
- **Was ging anders als geplant:** Die Anschlussprüfung deckte eine leere Schemaergänzung und eine unzulässige
  Übernahme von Tabellennamen auf. Die Ableitung bricht an beiden Eingangsgrenzen mit Diagnose ab.
- **Steering-Loop-Eintrag:** Der Durchstich verwendet die unmittelbar abgeleitete Datei. Ein Gegenlauf entfernt den
  Fremdschlüssel. Der leere Aufruf prüft die kleinste gültige Datei.
- **Beobachtungs-Register:** BEO-ALL/tragende-stelle-ohne-fall und BEO-ALL/schluessel-ohne-dimension-des-
  datenmodells gesichtet.
- **Folge-Slices:** Slice 264 hält den CHECK-Pfad. Kompositionsmigration und Flyway gehören zu Wave 007.
- **Belege auf `main` (`f4f0eca3`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 122 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-wave-003-folgebelege.md) ·
  [Verifikation des Hauptstands](../../../reviews/2026-12-08-wave-003-hauptstand-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/schluessel-ohne-dimension-des-datenmodells` als Risiken in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
