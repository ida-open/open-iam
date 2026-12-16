# Slice slice-479: Schemaableitung und DDL-freien Betrieb belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) Happy Path
und Negative · [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).

**Berührte Spec-Stellen:**
[SPEC-256](../../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 2, 4, 6 und 11 ·
SPEC-542 Anm. 10.

**Verantwortlich:** Codex (Zweig `slice-479`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Zwei reguläre PostgreSQL-Fälle belegen, dass die abgeleitete Schema-Fixture den Objektadapter trägt und
dass derselbe Adapter im Betrieb mit DML-Rechten auskommt. Der Slice liefert Integrationsnachweise für
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) Happy und Negative.
Die drei Boundary-Kriterien (Mandanten, Pseudonymindex und eigene Persistenz)
haben eigene Prüfumfänge. Änderungen an Produktcode, Coverage und Fixture-DDL sind außerhalb des Schnitts.

## 2. Definition of Done

- [ ] Die zweimalige Ableitung stimmt in Bytes und Digest überein. Die Schema-Fixture entspricht der Ableitung.
      Ein typisiertes Objekt wird über den Adapter gespeichert und aus einer zweiten Transaktion vollständig
      gelesen. Die Datenbank weist den Eindeutigkeitsverstoß ab. Das Abfrageorakel weist den Index nach.
- [ ] Initialisierung, Speicherung und Lesen sind mit einer regulären Anwendungsrolle beobachtet. Das Orakel
      erfasst fehlende Schemaänderungsrechte, den gleichbleibenden Katalog, die JDBC-Grenze der Initialisierung
      und die Abwesenheit DDL- oder Versionsabfragen am geprüften Adapterpfad.
- [ ] JUnit-Bericht und aus dem bestandenen PostgreSQL-Lauf geschriebener Stempel tragen genau zwei neue
      Matrixzuordnungen zu [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen).
      Die Matrixdifferenz und die fachlichen Gegenproben stehen in §7.
- [ ] `make contract-test`, `make gates` und `make stempel-check` bestätigen den Lieferstand.
- [ ] Getrennte Reviewer- und Verifier-Berichte liegen in `docs/reviews/`.
- [ ] §7 enthält die Closure, die Registersichtung, den Steering-Loop-Eintrag und den Ausgang aller Risiken.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresSchemaIntegrationTest.kt` | ergänzen | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) Happy. Speicher-/Leserundreise auf der vorhandenen Schema-Fixture. Die Digest-, Index- und Constraint-Prüfungen laufen im selben Fall. |
| Integrationstests im Modul `blf-persistence-postgresql` | ergänzen | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) Negative. Getrennte Fixture-DB und Testrollen, Zugriffsspur vom Aufbau bis zum zweiten Transaktionsabschluss. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Integrationssensor](../../../../harness/sensors/integration-test.md) | ergänzen | Die fachliche Prüfbindung des vorhandenen Targets nennen. |
| [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) und `stempel/` | erzeugt | Nur Ergebnisse regulär bestandener Prüfungen übernehmen. |

| Fall | Eingabe und Beobachtungsgrenze | Erwartung |
|---|---|---|
| Happy | Dieselben Typ-Snapshots zweimal ableiten. Vorhandenes Schema `schemaableitung` auf frischer Fixture-DB; gültiges `schema_device` mit eindeutigem Wert. | Neutrale Dateien und Digests gleich; Objekt nach Commit identisch lesbar; PostgreSQL weist den doppelten Wert ab (`23P01`); der Index trägt die Gleichheitsabfrage. |
| Negative | Zweite DB derselben Fixture, App-Login mit `USAGE` und DML auf erforderlichen Objekttabellen. Katalog vorher und nachher; beobachtete Initialisierungsgrenze und regulärer JDBC-Verkehr. | Kein Datenbankzugriff zur Schemaversionsprüfung beim Aufbau; Speicher- und Lesezugriff schließen mit beobachteten DML-/Leseanweisungen ab. Katalog und Berechtigungsgrenze bleiben gleich. |

Die Gegenproben beobachten die fehlende Rundreise oder ein falsches Speicherorakel, den Indexabgleich und die
Initialisierungs-/Anweisungsgrenze mit synthetischen Testdaten in einem getrennten Prüfstand.

## 4. Trigger

**Start** (`next` → `in-progress`): Beide Kriterien stehen auf `main` im Matrixblock „Ohne Nachweis“.
Der Komponentenabgleich nach Welle §5 weist freie PostgreSQL-Integrationsquellen und keine kollidierende
Lieferung von Matrix und Stempeln aus. Die vorbereitete Fixture `schemaableitung` ist vorhanden.

- `in-progress` → `next`: Die Kriterien verlangen eine zusätzliche fachliche Fallgruppe außerhalb von §3.
- `in-progress` → `open`: Das bestehende Adapter- oder Fixture-Verhalten trägt eines der Orakel nicht,
  oder ein anderer Lieferlauf belegt dieselben Pfade.

## 5. Closure-Trigger

Regulärer PostgreSQL-Lauf, Matrix mit beiden neuen Kriterien, gültige Stempel, Vollgate und unabhängige
Rollenberichte sind auf dem veröffentlichbaren Stand nachgewiesen. Der Schnitt berührt allein Integrationsquellen und
Nachweise. Die E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7 sind am Lieferdiff geprüft. §7 verankert die Belege.

## 6. Risiken und offene Punkte

- Die bestehende SQL-Probe kann die Adapter-Rundreise nicht belegen. Der fachliche Objektwert wird am
  Adapter gelesen. **Ausgang** · siehe §7.
- Ein gleichbleibender Katalog allein erfasst keine Versionsabfrage und keinen abgefangenen DDL-Versuch.
  Rollengrenze und Zugriffsspur ergänzen den Katalogabgleich. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Die Lieferbelege, Rollenberichte, Registersichtung und Risikoausgänge werden vor dem Lifecycle-Move eingetragen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die deklarierte Repo-Sub-Area `*` (ALL) umfasst die
PostgreSQL-Testquellen und die Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
führt die Regelspur für Testtags. Die beiden Kriterien erhalten die in §3 beschriebenen Orakel.

Alle berührten Sub-Areas sind GF.
