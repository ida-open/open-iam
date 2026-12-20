# Slice slice-571: Abweichungen zwischen Fällen und Festlegungen von Persistenz und Archiv angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 e), g) und h), Nr. 4 a), c) und d), Nr. 5, Nr. 6, Nr. 7 und Zeilen
`PERS-CT-11`, `PERS-CT-12` · `SPEC-256` Nr. 1 a) und Nr. 3 · `SPEC-446` Nr. 3 h) und i) · `SPEC-470` Nr. 2 ·
`SPEC-401` Nr. 3 c) · `SPEC-445`.

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)).
**Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Nummern **1, 3, 5 bis 8, 16, 17 und 19 bis 21** der Liste in §1 von
[slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
(Festlegungen F50, F52, F54
bis F57 und F65 bis F69 in [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md)
§3), geschnitten bei der Einsortierung am 2026-12-19 (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 448c). Frage, Lesarten und
Festlegung stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Hauptcode und Fälle der PostgreSQL-Persistenz, der Testkit-Verträge `PERS-CT-11` und `PERS-CT-12` samt
Double und der Fälle zu den Wechseln der Sperre stimmen mit den Festlegungen der elf Nummern überein; je Nummer trägt
der Fall den Tag der festgelegten Stelle, oder er bleibt ohne Tag, wo die Festlegung es nennt (Nr. 19 nach F67).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Nummern —
  [slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  (Nr. 2, 4, 13, 14, 15, 18) und
  [slice-570](../in-progress/slice-570-abweichungen-von-blf-security-angleichen.md) (Nr. 9 bis 12).
- Der Abbruchzustand nach `RecordViolation` im gebundenen Double —
  [slice-557](../done/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md); er ändert dieselben
  Dateien (`MemoryDatabase.kt`, `PostgresUnitOfWork.kt`, `PostgresUnitOfWorkTest.kt`) und läuft davor (§4).
- Keine Fälle über die hinaus, die die Festlegung je Nummer nennt, und keine Änderung der Spezifikation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Persistenz: Hauptcode und Fälle von `blf-persistence-postgresql` stimmen für Nr. 1, 3, 5 bis 8, 16, 17 und 19 mit
      F50, F52, F54 bis F57, F65, F66 und F67 überein; Nr. 19 mit Fall über den registrierten Pfad beider Bindungen und
      Gegenfall im zweiten Mandanten, der Fall auf der Altform bleibt ohne Tag.
- [ ] Verträge und Kern: `PERS-CT-11` prüft zwei gleichzeitige `insert` desselben Mandantensatzes gegen Adapter und
      Double (Nr. 17, F66); die Fälle zu `due` tragen `PERS-CT-12` nach `SPEC-441` Nr. 6 (Nr. 20, F68); ein Fall
      belegt das Ende erschöpfter Wechsel der Sperre mit `CONFLICT` ohne Wirkung als gescheiterten Versuch (Nr. 21,
      F69). Eine Mutation je geänderter Reaktion wird in einem eigenen Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [ ] Tags: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5).
- [ ] `make gates` grün; die Stempel sind committet. `make stempel-check` nennt keine Integrations- oder
      Generator-Einheit ohne gültigen Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a));
      der Diff ändert Integrationsfälle, und die Closure fährt `make integration-test` für die Einheiten, deren Stempel
      fehlen; ändert er einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1
      dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Festlegungen stehen |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (`PostgresAuditLogTest`, `PostgresConnectionPoolTest`, `RecordErasureTest`, `BindTest`, `PostgresSchemaTest`, `PersistenceSettingsTest`, `PostgresVaultSetupTest`, `PostgresUnitOfWorkTest`) | update | die Fälle der Nummern 1, 3, 5 bis 8, 16 und 17, ihre KDocs und Tags |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` | update | Hauptcode nach der Spalte „Erwartung für den Bau“ (etwa `AuditLog.append` nach F50, Vorrat nach F66); vor dem Code nennt §3 je Nummer die Datei |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`ObjektUndRelationsspeicherIntegrationTest`, `PersistenzVertragsfaelleTest`) | update | Nr. 19 (F67) und Nr. 20 (F68) |
| `blf/testing/blf-testing/src/main/` (`RecalculationStoreContract.kt`, `TenantRegistryContract.kt`), `blf/testing/blf-testing/src/test/` (`ContractGateTest.kt`), `blf/testing/blf-testing/src/testFixtures/` (Double des Mandantensatzes) | update | Nr. 17 (`PERS-CT-11`) und Nr. 20 (`PERS-CT-12`) |
| `blf/core/blf-process/src/test/` | update | Nr. 21 (F69): Ende erschöpfter Wechsel der Sperre; der Hauptcode ändert sich, wo er `TransactionFailed(CONFLICT)` nicht als gescheiterten Versuch behandelt |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` und `make integration-test` schreiben (`AGENTS.md` §3.8) |

Vor `next → in-progress` nennt §3 je Nummer die Zustandsmatrix aus dem Wortlaut der Festlegung (etwa Nr. 17:
SQL-Zustand × Operation mit gelesenem Schlüssel · andere Operation) mit Erwartung und Mutation je Zelle und die
Satztabelle der zitierten Stellen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-557](../done/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md) liegt in `done/`;
beide ändern `MemoryDatabase.kt`, `PostgresUnitOfWork.kt` und `PostgresUnitOfWorkTest.kt`. Kein Slice in `in-progress/`
ändert Haupt- oder Testquelltext von `blf-persistence-postgresql` oder die Verträge `RecalculationStoreContract` und
`TenantRegistryContract` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Nr. 21 verlangt eine Änderung des Hauptcodes von `blf-process`; sie geht in
  einen eigenen Slice danach, und dieser Slice behält die übrigen Nummern.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht einer Festlegung so, dass sie eine Änderung des
  Lastenhefts verlangt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der elf Nummern hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist grün,
die Integrationsstempel sind gültig, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Festlegungen ändern das Ist des Hauptcodes (etwa F50, F52, F55); dann ändern sich die Stempel der Einheit des
  Moduls, jeder Einheit, die es im Klassenpfad nennt, und die drei Integrationsstempel (aus
  [slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  §6). —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
