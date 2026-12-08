# Slice slice-254: RecordStore für die Installation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0028](../../adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-357` Nr. 2 a) · `SPEC-446` Nr. 2, Nr. 3 a) und Nr. 5 · `SPEC-532`.

**Verantwortlich:** Codex (Implementer, Zweig `slice-254`).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** `RecordStore` speichert Datensätze der Installation mit `tenantId = null` und ohne Spalte `tenant_id`.
Die sieben Einzel- und Listenoperationen halten die Geltungsraumpaarung nach SPEC-446. Der Löschlauf eines
Mandanten behält die Pflichtangabe `tenantId`.

Die fachliche Belegung von Zugangsdaten, Restore und Freigabe bleiben bei
[slice-249](../open/slice-249-belegung-von-zugangsdaten-und-orten-je-mandant.md).
Dieser Slice liefert den Speichervertrag für die installweiten Claims und erneuert den Port-Signaturstand.
Der Installationspfad bedient allein Tabellen aus den gebundenen Modulressourcen. Schemaressourcen für Bestandswege
und der Löschlauf bleiben bei [slice-053](../open/slice-053-commandledger-verletzungen-und-schemaressource.md) und
[slice-059](../open/slice-059-werte-und-typen-der-datenhaltung.md).

`slice-059` trägt die Schlüsselsperre für fehlende Datensätze nach
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-7 auch für Installationsschlüssel.
Der Trigger für `slice-249` setzt den gebundenen Installationspfad voraus. Der Konkurrenznachweis für Claims
in `slice-249` setzt die Schlüsselsperre voraus, soweit er auf einem noch fehlenden Schlüssel beruht.

## 2. Definition of Done

- [ ] Die Port-Signaturen und betroffenen Aufrufer, Testdoubles und Vertragsfälle halten die Mandanten- und
      Installationsformen. Der Signaturstand ist aus den Quellen erneuert und `make port-signaturen-check` ist grün.
- [ ] Der PostgreSQL-Adapter belegt Lesen, Einfügen, Ändern, Löschen, Listen und Zählen in der Installation
      in derselben Transaktion wie einen Mandantendatensatz. Der Adapter weist falsche Paarungen und Installationsnamen
      außerhalb der gebundenen Modulressourcen vor dem Datenzugriff ab. Die Gegenprobe erreicht eine vorhandene
      Adaptertabelle ohne Moduldeklaration.
- [ ] `make gates` und die für den Code-Slice vorgesehenen Durchstiche sind grün.
- [ ] Unabhängiges Review, Verifikation und Closure-Notiz mit Lerneintrag liegen vor.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`, Port-Signaturstand und Testdoubles | update | `TenantId?` nach SPEC-446 Nr. 3 a), aktualisierter Stand nach SPEC-532 |
| `blf-persistence-postgresql` | update | Modulressourcen als Schranke des Installationspfads und Scope-Prüfung nach SPEC-446 |
| `referenzanwendung` PostgreSQL-Fälle | update | Deklarierte Installationssätze und Adaptergrundschema auf PostgreSQL prüfen |
| Vertragsfälle und Memory-Adapter | update | Positive und negative Installationsfälle mit Gegenprobe einer Abweisung aller Null-Aufrufe |

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet, SPEC-446 Nr. 3 a) und Nr. 5 sind festgelegt und der
parallele Implementer hat einen getrennten Klon.

- `in-progress` → `next`: Andere Persistenz-Ports brauchen für denselben Pfad ebenfalls eine neue Signatur.
- `in-progress` → `open`: Der Transaktionspfad kann die benötigte Mischform auch nach Eingrenzung nicht tragen.

## 5. Closure-Trigger

Signaturprüfung, Datenbankprobe und unabhängige Verifikation liegen vor. Die Closure hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Eine falsche Mandantenpaarung erreicht den SQL-Aufruf. Die Gegenprobe beobachtet die Abweisung vor der
  Datenhaltung (`BEO-ALL/tragende-stelle-ohne-fall`). **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` trägt die Gegenprobe aus §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
