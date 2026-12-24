# Slice slice-630: Gleichheitsformen je Wert speichern und entfernen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln,
c)) · [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Nr. 3)

**Berührte Spec-Stellen:** `SPEC-235` Nr. 7 d) und e) · `SPEC-256` Nr. 5, Nr. 9 e) und Nr. 11 a) · `SPEC-441` Nr. 4 a)
und d) · `SPEC-240` Nr. 1 und Nr. 3 · `SPEC-241` Nr. 2. Geändert ist allein `SPEC-441` Nr. 4 a) (1): Der Satz nennt die
Folge zu Zelle S9. Alle anderen sind gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-630.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Setzt eine Mutation einen stabil pseudonymisierten Wert, legt der Objektspeicher dessen Gleichheitsformen
zusätzlich unter der Form ab, die der Wert im Objektzustand trägt. Dort bleiben sie, wenn das Objekt später einen
anderen Wert erhält. Löschen und `removeForms` entfernen sie.

**Wirkung nach diesem Slice:** Niemand liest die neue Tabelle; Auswahl, Eindeutigkeit und Policy bleiben, wie sie sind.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Leseoperation an der Lesesicht und kein `PDS-CT-07` —
  [slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md); hier prüfen die Fälle
  die
  gespeicherten Zeilen.
- Keine Übernahme eines Bestands —
  [slice-632](../in-progress/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md).
- Keine Bildung der Formen: Der Speicher legt ab, was der Aufrufer in `equalityForms` übergibt; den produktiven Weg
  baut [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).
- Kein Lauf `PURGE_KEY_FORMS` — [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)
  ruft `removeForms` bis 0.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Schreiben:** `insert` und `update` ergänzen die übergebenen Formen unter der Form aus dem Objektzustand und
      lassen dort abgelegte stehen, in PostgreSQL und im Double.
- [x] **Entfernen:** Löschen des Objekts und des Mandanten sowie `removeForms` erfassen beide Tabellen; `removeForms`
      zählt beide gegen `limit`.
- [x] **Schema:** Die Ableitung erzeugt je `DETERMINISTIC`-Attribut die Tabelle `pfv_` nach `SPEC-256` Nr. 9 e).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün. Auf `b92e05060` endete es mit Exit 0; der Lauf auf `main` nach dem Merge steht aus und erfolgt
      vor dem Push.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/RegisteredTableNames.kt`, `RegisteredObjectLayout.kt`, `RegisteredObjectValues.kt`, `SnapshotSchemaTables.kt`, `SchemaTableValidation.kt` | update | Name, Tabelle, Index und Präfix `pfv_` |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresRegisteredObjectStore.kt` | update | Schreiben, Löschen, `removeForms` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Persistence.kt` | update | KDoc von `insert`, `update`, `delete`, `removeForms` nennt beide Ablagen; Signaturen bleiben |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/` (`MemoryObjectAndRelationStores.kt`, `MemoryInstallationManifestStore.kt`, `MemoryPersistence.kt`, `Defect.kt`; neu `MemoryValueForms.kt`) | update | Dieselbe Ablage im Double, gezielte Verletzungen zu S2 bis S7 und S9 |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/` (`ObjectStoreRules.kt`, `ObjectStoreContract.kt`, `ObjectStoreIsolation.kt`, `ObjectStoreSupport.kt`, `StoreContractData.kt`) | update | Der Objektzustand der Fälle trägt die Form seines Werts; `removeForms` zählt beide Ablagen |
| `PostgresSchemaTest.kt`, `PostgresRegisteredObjectStoreTest.kt`, `PersistenzVertragsfaelleTest.kt`, `ContractViolationTest.kt`, `MemoryErasureLimitTest.kt`; neu `GleichheitsformenJeWertIntegrationTest.kt` | update, neu | Zellen S1 bis S9 |
| DDL-Paare unter `src/integration/fixtures/ddl/`, deren Ableitung ein `DETERMINISTIC`-Attribut führt (`referenzschema`, `policydaten`, `urhebervertrag`, `berechnungsstand-vorher`, `prozessaktivierung-vorher`, `upgrade-vorher`, `urheberstaende-vorher`, `urhebervertrag-vorher`) | erzeugt | `make integration-ddl-schreiben-blf-persistence-postgresql`; die Stände `*-vorher` leitet der Adapter aus demselben Snapshot ab, ihnen fehlt allein die Tabelle ihres Übergangs |
| `ObjectDeletionCleanupDurchstichTest.kt` (Referenzanwendung) | update | Löschweg am ganzen Weg, neue Tabelle in der Liste der geprüften (Zelle S7) |
| `docs/user/eigenen-adapter-schreiben.md` | update | Pflicht des Objektspeichers |
| `spec/specification.md` | update | `SPEC-441` Nr. 4 a) (1): Formen ohne Form im Objektzustand sind ein Programmfehler vor jedem Zugriff (Zelle S9), samt Zeile der Historie |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Nicht berührt, geprüft:** `PostgresReplayInventory.kt` und `ReplayCatalogReader.kt` führen allein Objekt- und
Relationstabellen, keine Formtabellen. `PostgresObjectStore` (Altform) und das Double `InMemory.kt` in den Tests von
`blf-engine` führen keine Gleichheitsformen und weisen `removeForms` ab; `ObjektUndRelationsspeicherIntegrationTest.kt`
fährt die Altform, die Integrationsfälle stehen deshalb in einer eigenen Klasse am Referenzschema.

**Größe:** etwa 20 Kotlin-Dateien. **Gemeinsame Dateien:** das DDL-Paar `referenzschema` auch mit
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md);
wer als
Zweiter nach `main` geht, erzeugt es neu.
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) ändert
`PostgresRegisteredObjectStoreTest.kt`.
[slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md)
kann daneben laufen (gemeinsam: `PersistenzVertragsfaelleTest.kt`, Matrix, Sensor-Beschreibungen, Stempel) und geht
zuerst nach `main`.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | Ableitung mit einem `DETERMINISTIC`-Attribut mit und einem ohne `@Unique`, einem `TOKENIZED`- und einem gewöhnlichen Attribut | je `DETERMINISTIC`-Attribut genau eine `pfv_` mit denselben 16 Hexziffern wie `pfm_`, Schlüssel `[tenant_id, id, value_form, key_id]`, Fremdschlüssel, Index ohne `unique` auf `[tenant_id, key_id]`; sonst keine | Unit; Generator | `key_id` fehlt im Schlüssel; Index mit `unique`; auch für `TOKENIZED` |
| S2 | `insert` mit Formen unter `k1` und `k2` | zwei Zeilen unter der Form aus dem Objektzustand; `pfm_` unverändert richtig | Unit und Integration | Ablage unter der jeweiligen Form statt unter der des Objektzustands |
| S3 | `update` mit neuem Wert; danach dessen Entfernen | die Zeilen des früheren Werts bleiben, die des neuen kommen hinzu; `pfm_` nennt nur den geltenden Wert | Unit und Integration | frühere Zeilen werden beim Setzen entfernt |
| S4 | derselbe Wert erneut unter demselben aktiven Schlüssel mit einer weiteren Form; Rückkehr eines Werts unter neuem Schlüssel | Zeile ergänzt, vorhandene unverändert; eigener Satz unter der neuen Form | Unit und Integration | vorhandener Satz wird ersetzt; Schreiben scheitert am Primärschlüssel |
| S5 | `update`, das das Attribut nicht nennt oder eine leere Liste nennt | keine neue und keine entfernte Zeile in `pfv_` | Unit und Integration | jede Version schreibt; leere Liste löscht |
| S6 | `removeForms` für `k1` mit `limit` unter, gleich und über der Zahl beider Ablagen, wiederholt bis 0; ein Aufruf, dessen `limit` erst über beide Ablagen ausgeschöpft ist | je Aufruf höchstens `limit`, die Summe beider; 0 erst, wenn beide leer sind; Formen unter `k2` bleiben, auch unter einer Ablageform, die `k1` nennt | Unit und Integration | nur `pfm_`; `limit` je Tabelle; Auswahl nach der Ablageform statt nach `key_id` |
| S7 | Löschen eines Objekts mit früheren Werten; `eraseTenant`; anderes Objekt und anderer Mandant mit gleichen Kennungen | keine Zeile des gelöschten bleibt, die anderen bleiben | Unit und Integration; Löschen auch E2E | Zeilen bleiben stehen; Mandantenbedingung fehlt |
| S8 | Rollback nach `insert` bzw. `update` | keine Zeile | Unit (Vertragsfall am Double) und Integration | Schreiben in eigener Verbindung |
| S9 | `equalityForms` nennt Formen, der Objektzustand trägt für das Attribut keinen pseudonymisierten Wert | Programmfehler vor jedem Zugriff, auch bei veralteter Version; nichts geschrieben, auch wenn die Transaktion die Ausnahme fängt | Vertragsfall `PERS-CT-21` an Double und PostgreSQL, Unit und Integration | Zeilen unter einer erfundenen Ablageform; Prüfung erst nach dem Schreiben; Prüfung erst nach dem Versionsvergleich |

**Zu S9:** `SPEC-441` Nr. 4 a) (1) legt die Folge fest. Dass die Form des Objektzustands eine der genannten ist, stellt
nach derselben Stelle der Aufrufer sicher; der Speicher prüft es nicht, und kein Fall verlangt es.

**Zu S5 und S7:** „Jede Version schreibt“ macht allein den Unit-Fall rot, denn er weist jede nicht erwartete Anweisung
ab; im Integrationsfall bleibt sie unsichtbar, weil dieselben Zeilen schon stehen. Den E2E-Fall zu S7 machen drei
Mutationen rot, die die Verifikation nachgetragen hat:

- Das Löschen erfasst `pfv_` nicht: Der Fremdschlüssel weist das Löschen des Objekts mit `OBJECT_REFERENCED` ab.
- Das Löschen nimmt die Formen aller Objekte des Mandanten mit: Die Form des verbleibenden Objekts fehlt.
- Die Formen je Wert werden nicht abgelegt: Vor dem Löschen stehen 0 statt 3 Zeilen.

Die Mandantenbedingung hält der E2E-Fall nicht, weil er einen einzigen Mandanten führt; sie ist in Unit und Integration
rot belegt.

**Beobachtung am Port:** Bis
[slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md) zeigt
allein die Zählung von `removeForms` die Ablage je Wert. Die Vertragsfälle zählen deshalb in einer abgebrochenen
Transaktion; den Inhalt der Zeilen lesen die Integrationsfälle mit SQL.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-235` Nr. 7 e) Satz 1: Formen zu jedem Wert je Version, je Objekt und Attribut | S2, S3 |
| e) Satz 2: setzende Mutation ergänzt, entfernt keine; eine andere schreibt nichts | S3, S4, S5 |
| e) Satz 3: jede Version findet die Formen über ihren Zustand | [slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md) (`PDS-CT-07`) |
| e) Satz 4: derselbe Wert erneut; Rückkehr nach Schlüsselwechsel | S4 |
| e) Satz 5: allein Regeln lesen sie, Auswahl, Eindeutigkeit und Policy die des geltenden Stands | S3; bestehende Fälle zu `pageByValue` und `@Unique` bleiben grün |
| e) Satz 6 und 7: entfallen mit dem Objekt oder dem Schlüssel; die Ablageform bleibt stehen | S6, S7 |
| Nr. 7 d) und `SPEC-240` Nr. 3: Entfernen nach der Vernichtung | S6; der Lauf mit [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| `SPEC-240` Nr. 1: Löschen entfernt sie | S7 |
| `SPEC-240` Nr. 2: Löschung nach einem Restore erneut anwenden | S7: Die Wiederanwendung ruft dasselbe `delete`; der Lauf für vernichtete Schlüssel mit [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| `SPEC-256` Nr. 9 e) und Nr. 5: Tabelle, Spalten, Schlüssel, Index, Präfix | S1 |
| Nr. 9 e) letzter Satz: vorhandene Zeile bleibt; Schreiben in der Transaktion der Mutation (d)) | S4, S8 |
| Nr. 9 f): Bestand | [slice-632](../in-progress/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md) |
| Nr. 11 a): mandantengebunden | S1, S7 |
| `SPEC-441` Nr. 4 a): zusätzlich ablegen, abgelegte stehen lassen; `delete` entfernt alle | S2 bis S4, S7 |
| `SPEC-441` Nr. 4 a) (1): Formen ohne Form in `instance` sind ein Programmfehler vor jedem Zugriff | S9 |
| `SPEC-441` Nr. 4 d): `removeForms` zählt beide, 0 heißt beide leer | S6 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function: `removeForms` nur am geltenden Stand; Zeilen beim Löschen stehen lassen; frühere Zeilen beim Setzen entfernen | S6, S7, S3; als Vertragsfall mit [slice-631](../done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md) |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile a-check (`make architecture-check`) und Test des Starts (`make test`) | Ausnahme: [slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) |
| dieselbe, Test an der gebauten Komposition; Engine-Tests Werte, Sicht und Ausfall (`make test`) | Ausnahme: [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md); der gesetzte Wert mit [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) |
| dieselbe, Engine-Tests, frühere Version (`make test`) | Ausnahme: [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| dieselbe, Prozesskern-Tests, Ausfall (`make test`) | Ausnahme: [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md) |
| dieselbe, E2E (`PSEUDO-E2E-011`, `-014`, `-023`) | Ausnahme: [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| DoD Schreiben / Entfernen / Schema | S2 bis S5, S8, S9 / S6, S7 / S1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegt auf `main`
in `done/` (erfüllt); einer der drei Plätze ist mit dem Abschluss von slice-614 frei. Der
Operator hat den Bau am 2026-12-23 freigegeben.
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) muss nicht fertig sein: Die
Fälle übergeben die Formen selbst.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Ableitung des Schemas geht mit S1 in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Das Schemaformat drückt den Primärschlüssel aus vier Spalten oder den Index
  nicht aus.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Einrichtung eines Schemas mit Bestand ohne
  [slice-632](../in-progress/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md) ließe frühere Werte ohne
  Formen;
  bis dahin gibt es nur Entwicklungsbestände — **Ausgang:** weiter offen. Träger ist
  [slice-632](../in-progress/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md), dessen Ziel die Übernahme
  ist.
- Eine zusätzliche Zeile je gesetztem Wert und Schlüssel verlangsamt Schreibvorgänge; keine Messung hält das —
  **Ausgang:** weiter offen, im Register als
  [Aufwand der Formen je Wert](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/observation.md).
- `removeForms` sucht bei jedem Aufruf zuerst in `pfm_`, die keinen Index auf `key_id` führt; ein Lauf über viele Formen
  je Wert liest diese Zeilen des Mandanten jedes Mal. Gemessen ist das nicht. Träger ist der Lauf selbst,
  [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) §6 — **Ausgang:** weiter offen,
  bei diesem Träger und im Register unter derselben Beobachtung.
- Der Speicher prüft nicht, ob die Form im Objektzustand unter den übergebenen ist; nach `SPEC-441` Nr. 4 a) (1) sichert
  das der Aufrufer zu. Übergibt er eine andere, liegen die Formen unter einer falschen Ablageform. Produktiv übergibt
  noch niemand Formen — **Ausgang:** weiter offen. Träger ist
  [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) §6, der den Aufrufer baut.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Closure, 2026-12-23.**

- **Was hat funktioniert:** Der Objektspeicher legt die Gleichheitsformen eines stabil pseudonymisierten Werts
  zusätzlich unter der Form ab, die der Wert im Objektzustand trägt. Sie bleiben stehen, wenn das Objekt einen anderen
  Wert erhält. Löschen, Tilgung des Mandanten und `removeForms` entfernen sie. Speicher und PostgreSQL bestehen
  dieselben Vertragsfälle. Gelesen wird die neue Tabelle noch nicht.
- **Was ging anders als geplant:** Das Double wies Formen ohne Form im Objektzustand erst ab, nachdem Objekt und Version
  geschrieben waren (F-1). Der Fall sah es nicht, weil er nach dem Rollback las. Jetzt prüft das Double vor dem ersten
  Zugriff, und `PERS-CT-21` fängt die Ausnahme, schreibt fest und findet nichts. Die Spezifikation nannte dazu keine
  Folge (F-2); der Satz steht seit `28398a6ee` dort.
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-630-review.md) mit Fix-Nachweis: 0 HIGH, 0 MEDIUM, 2
  LOW, 4 INFO; [Verifikation](../../../reviews/2026-12-23-slice-630-verifikation.md): 0 HIGH, 0 MEDIUM, 2 LOW. V-1 und
  V-2 betrafen den Plan und sind mit der Closure berichtigt.
- **Mutationen:** 19 vor dem Review, danach „jede Version schreibt“ zu S5 im Unit-Fall und zu S9 je zwei
  am Double und am PostgreSQL-Adapter; drei am E2E-Fall zu S7 in der Verifikation. Alle rot, die Kontrollläufe grün.
- **Läufe:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make test`, `make contract-test` | `84e20957e` | je 0 |
  | `make integration-test` | `84e20957e` | 0 |
  | `make e2e-embedded` | `b92e05060` | 0 |
  | `make keycloak-e2e-embedded` | `b92e05060` | 0 |
  | `make gates` | `b92e05060` | 0 |
  | `make spec-abdeckung`, `make stempel-check` | `4864effe9` | je 0 |

  Auslöser der E2E-Läufe ist `ObjectDeletionCleanupDurchstichTest.kt` (`SPEC-542` Anm. 10 Nr. 7). `4864effe9` ist der
  Merge von `main` (`1ef8d8a37`). Von `84e20957e` bis `b92e05060` ändern sich allein Stempel und Matrix, danach allein
  Dateien unter `docs/` und `spec/`; das löst nach Nr. 6 dort keinen neuen E2E-Lauf aus.

  `make gates` auf dem Merge steht aus: Der Zweig geht ohne Squash nach `main`, und der Lauf erfolgt dort vor dem Push.
  Bringt `main` vorher eine Datei außerhalb dieser Ausnahme, laufen auch die E2E-Targets erneut.
- **Lerneintrag, benannte Spec-Lücke:** `SPEC-441` Nr. 4 a) (1) ließ offen, was gilt, wenn `equalityForms` ein Attribut
  nennt, das im Objektzustand keine Form trägt. Double und Adapter füllten die Lücke verschieden. Die Stelle nennt jetzt
  Folge und Zeitpunkt, auch bei veralteter Version, und weist die Zusage über die passende Form dem Aufrufer zu.
  `PERS-CT-21` hält die Folge an jeder Umsetzung.
- **Beobachtungs-Register:** neu
  [Aufwand der Formen je Wert](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-630.md);
  Belege zu
  [Double und Adapter](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/evidence/slice-630.md)
  (dritter Beleg, die Wellen-Closure weist den Ausgang zu),
  [Ist
  festgeschrieben](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-630.md)
  und [Datei-Tabelle des Plans](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-630.md).
- **Finding-Klassen ohne eigene Beobachtung:** F-3 (Zusage des Aufrufers) trägt slice-317. F-4 und V-2 (Mutation
  genannt, nicht gefahren) sind mit den nachgetragenen Mutationen erledigt, F-6 (Matrix im Merge) mit dem Neuerzeugen.
- **Folge-Slices:** slice-631 (Lesen über die Lesesicht), slice-632 (Bestand), slice-317 (Formen produktiv übergeben),
  slice-280 (Lauf `PURGE_KEY_FORMS`, Laufzeit von `removeForms`).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert
`blf-persistence-postgresql` und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen und vor dem Start gesichtet am 2026-12-23, im
[Register](../observations/README.md): `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (beide
Ablagen bei `removeForms`).

Alle berührten Sub-Areas GF.
