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
[slice-249](../in-progress/slice-249-belegung-von-zugangsdaten-und-orten-je-mandant.md).
Dieser Slice liefert den Speichervertrag für die installweiten Claims und erneuert den Port-Signaturstand.
Der Installationspfad bedient allein Tabellen aus den gebundenen Modulressourcen. Schemaressourcen für Bestandswege
und der Löschlauf bleiben bei
[slice-053](../done/slice-053-commandledger-verletzungen-und-schemaressource.md) und
[slice-059](../done/slice-059-werte-und-typen-der-datenhaltung.md).

`slice-059` trägt die Schlüsselsperre für fehlende Datensätze nach
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-7 auch für Installationsschlüssel.
Der Trigger für `slice-249` setzt den gebundenen Installationspfad voraus. Der Konkurrenznachweis für Claims
in `slice-249` setzt die Schlüsselsperre voraus, soweit er auf einem noch fehlenden Schlüssel beruht.

## 2. Definition of Done

- [x] Die Port-Signaturen und betroffenen Aufrufer, Testdoubles und Vertragsfälle halten die Mandanten- und
      Installationsformen. Der Signaturstand ist aus den Quellen erneuert und `make port-signaturen-check` ist grün.
- [x] Der PostgreSQL-Adapter belegt Lesen, Einfügen, Ändern, Löschen, Listen und Zählen in der Installation
      in derselben Transaktion wie einen Mandantendatensatz. Der Adapter weist falsche Paarungen und Installationsnamen
      außerhalb der gebundenen Modulressourcen vor dem Datenzugriff ab. Die Gegenprobe erreicht eine vorhandene
      Adaptertabelle ohne Moduldeklaration.
- [x] `make gates` und die für den Code-Slice vorgesehenen Durchstiche sind grün.
- [x] Unabhängiges Review, Verifikation und Closure-Notiz mit Lerneintrag liegen vor.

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
  Datenhaltung (`BEO-ALL/tragende-stelle-ohne-fall`). **Ausgang: entfallen.** Die falsche Paarung wird vor JDBC
  abgewiesen. Die Rücknahme des Wächters erreicht die Schlüsselaufbereitung und macht den Datenbankfall rot.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die sieben Installationsoperationen, ihr Zusammenspiel mit dem Mandantenpfad und der
  Port-Signaturstand sind belegt.
- **Was ging anders als geplant:** Die Gegenprobe an einer vorhandenen Adaptertabelle schließt die Lücke zu einer rein
  namensbasierten Zulassung. Das Testkit weist auch eine pauschale Abweisung aller Installationsaufrufe nach.
- **Steering-Loop-Eintrag:** Geschärfter Sensor im PostgreSQL-Durchstich. Der Versuch mit der vorhandenen Audit-Tabelle
  prüft die tatsächlich gebundene Modulressource.
  liegt in
  `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/PostgresSchemaDurchstichTest.kt`
- **Beobachtungs-Register:**
  [BEO-ALL/tragende-stelle-ohne-fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-254.md).
- **Folge-Slices:** `slice-249` nutzt den Installationspfad. `slice-053` trägt weitere Modulressourcen und `slice-059`
  die Schlüsselsperre für fehlende Datensätze.
- **Risiken aus §6:** Die Ausgänge stehen bei den Einträgen.
- **Nachweise auf `main` (`e38f43e4`):** `make gates` mit 556 grünen Port-Vertragsfällen und Stempelcheck.
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` jeweils mit Exit 0.
  [Nachschau](../../../reviews/2026-12-08-slice-254-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-254-verifikation.md)

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` trägt die Gegenprobe aus §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
