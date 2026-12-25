# Slice slice-799: Mandanten vor Modell, Regelständen und Abbildungen prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-300` Nr. 3 d) und e) · `SPEC-386` Nr. 6 · `SPEC-440` Nr. 5 a) · `SPEC-302` · `SPEC-304`
Nr. 1 (`ISO-07`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein ändernder Aufruf in einem unbekannten oder gesperrten Mandanten wird abgewiesen, bevor Modell, Regelstände
oder Abbildungen dieses Mandanten gelesen werden. Wird der Mandant während des Aufrufs gesperrt, lautet die Antwort
`TENANT_SUSPENDED`.

**Bestand:** `ObjectComponent.plannedMutation` bestimmt die Sperrart in einer Lesetransaktion ohne Prüfung des
Mandanten, und `commandAccess` prüft ihn erst nach `verify`. Beide Stellen gelten für alle fünf Operationen von
`ObjectCommandPort`. `IdentityPort.create` und `OrganisationPort.createUnit` laufen über dieselbe Komponente. Geprüft
und ohne Änderung: die lesenden Operationen von `ObjectComponent`, `AdoptOperatorBindings`, `RecalculationRunner` und
die Objektbefehle der Prozesse.

**Weg:** `ObjectComponent` erhält den vorhandenen Port `TenantRegistry`. Vor jedem Versuch liest eine eigene
Transaktion von `unitOfWork` den Mandantensatz mit `find` und `NONE`; erst danach beginnt die Lesetransaktion über
`readUnitOfWork`. Diese nimmt den Rechtezähler schon beim Beginn und eignet sich deshalb nicht für die Vorprüfung.
Die zweite Prüfung ist der vorhandene Aufruf von `beginMutation` bzw. `resolve` mit `SHARED`, vor `verify` gezogen.
`beginMutation` liest allein den Mandanten. Ist `rightsMutation` gebunden und `TenantRegistry` nicht, scheitert der
Aufbau mit `PORT_NOT_CONFIGURED`. Kein Port ändert sich.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht der Nachweis über die Datenbank mit Anweisungsprotokoll (`E2E-020`) —
  [slice-798](slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md), M7.
- Nicht Aufrufe ohne Mandanten oder mit zwei verschiedenen: Sie erreichen die Datenhaltung schon heute nicht.
- Nicht der Text der Spezifikation — er entsteht beim Architect und liegt vor dem Start auf `main` (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vorprüfung:** Vor der Bestimmung der Sperrart prüft der Aufruf den Mandanten ohne Sperre und liest dabei allein
      den Mandantensatz (V1 bis V4, V7, V10, V11).
- [ ] **Zweite Prüfung:** Nach dem Rechtezähler prüft er erneut, vor dem Vergleich der Versionen (V5, V6).
- [ ] **Driving Ports der Identität:** `IdentityPort.create` und `OrganisationPort.createUnit` verhalten sich ebenso
      (V8, V9).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander auf
      dem
      Stand für `main`; §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
- [ ] Der Slice ändert Start und Verdrahtung: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem
      Review.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` | update | Vorprüfung in `plannedMutation`, zweite Prüfung in `commandAccess` vor `verify` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | bindet `TenantRegistry` an `ObjectComponent`; `BlfModelComposition` bindet `rightsMutation` nicht und bleibt unverändert |
| Tests in `blf-engine` und `blf-testing`, die `rightsMutation` binden | update | binden `TenantRegistry` |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/`: `ObjectMutationRightsOrderTest.kt`, `ObjectMutationCommandRightsTest.kt`, `ObjectComponentSpecTest.kt` | update | V1 bis V7; geänderte Lesefolge in bestehenden Fällen |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`, neue Testklasse | neu | V8, V9 mit `PersonCreation`, `OrganisationRootCreation` und `IdentityReadAuthorization` über `ObjectComponent` |
| `harness/README.md` §Sensors, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** etwa zwölf Kotlin-Dateien (Schätzung), 11 Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | gesperrter Mandant mit aktivem Modell, Änderung, die den Rechtezähler erhöht; je Operation von `ObjectCommandPort` | `TENANT_SUSPENDED`; gelesen wird allein der Mandantensatz, der Rechtezähler wird nicht gesperrt | Unit | Modell zuerst gelesen |
| V2 | unbekannter Mandant, sonst wie V1; dazu `DELETED` | `TENANT_UNKNOWN`; gelesen wird allein der Mandantensatz | Unit | Modell zuerst gelesen |
| V3 | gesperrter Mandant, dessen Modell nicht lesbar oder beschädigt ist | `TENANT_SUSPENDED` | Unit | Fehler des Modells statt der Sperre |
| V4 | Zustand `DELETION_PENDING` | `TENANT_SUSPENDED`; gelesen wird allein der Mandantensatz | Unit | allein `SUSPENDED` geprüft |
| V5 | Sperre zwischen Vorprüfung und Rechtezähler, je mit unverändertem und mit inzwischen geändertem Modell | `TENANT_SUSPENDED`; keine Mutation, kein Ereignis; eine Erhöhung des Rechtezählers ist zurückgerollt | Unit | zweite Prüfung entfällt; zweite Prüfung steht nach `verify` |
| V6 | Transaktion wird wegen eines geänderten Modells wiederholt; vor der Wiederholung wird der Mandant gesperrt | `TENANT_SUSPENDED`; im zweiten Versuch wird kein Modell gelesen | Unit | Vorprüfung allein vor dem ersten Versuch |
| V7 | aktiver Mandant, dieselben Aufrufe | gelingen; die Vorprüfung hält keine Sperre am Mandantensatz | Unit | Vorprüfung sperrt den Mandantensatz vor dem Rechtezähler |
| V8 | `IdentityPort.create` im gesperrten und im unbekannten Mandanten | wie V1 und V2; keine Zuordnung eines Principals gelesen | Unit | Modell zuerst gelesen; Zuordnung des Principals vor dem Mandanten gelesen |
| V9 | `OrganisationPort.createUnit` im gesperrten und im unbekannten Mandanten | wie V1 und V2; keine Zuordnung eines Principals gelesen | Unit | Modell zuerst gelesen; Zuordnung des Principals vor dem Mandanten gelesen |
| V10 | gesperrter und unbekannter Mandant, `unitOfWork` und `readUnitOfWork` getrennt aufgezeichnet | eine Transaktion von `unitOfWork`, keine von `readUnitOfWork`; bei aktivem Mandanten beide in dieser Folge | Unit | Vorprüfung in der Lesetransaktion der Sperrart |
| V11 | Aufbau mit `rightsMutation` ohne `TenantRegistry` | `PORT_NOT_CONFIGURED` | Unit | Aufbau gelingt, die Vorprüfung entfällt still |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 3 d): bei unbekanntem und gesperrtem Mandanten allein Mandantensatz und Rechtezähler (Text ausstehend, §4) | V1, V2, V4, V8, V9; im E2E: Ausnahme, [slice-798](slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md), M7 |
| Nr. 3 d): Sperre nach der Vorprüfung; Erhöhung zurückgerollt (Text ausstehend) | V5 |
| Nr. 3 e): Vorprüfung ohne Sperre vor den Ständen (Text ausstehend) | V1, V3, V7, V10 |
| Nr. 3 e): nach dem Rechtezähler erneut, vor dem Vergleich der Versionen (Text ausstehend) | V5 |
| `SPEC-386` Nr. 6: Reihenfolge der Sperren; Wiederholung | V7; V6 |
| `SPEC-440` Nr. 5 a): Prüfung vor der Bestimmung der Sperrart (Text ausstehend) | V1 |
| `SPEC-302`: Codes | V1, V2, V4 |
| `ISO-07`: Sperre wartet auf die laufende Mutation | Ausnahme: bestehende Fälle in Double und PostgreSQL; sie bleiben grün |
| DoD Vorprüfung / Zweite Prüfung / Driving Ports der Identität | V1 bis V4, V7, V10, V11 / V5, V6 / V8, V9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): alle:

1. [slice-434](../in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt auf
   `main`: Er ändert `ObjectComponent.kt`.
2. Der Text zu `SPEC-300` Nr. 3, `SPEC-302`, `SPEC-386` Nr. 6 und `SPEC-440` Nr. 5 a) liegt auf `main`. Er ist geprüft;
   die Freigabe des Nutzers steht aus.
3. Kein Zweig eines Slice in `in-progress/` ändert gegenüber `main` `ObjectComponent.kt` oder
   `Basiskomposition.kt` (`git diff --name-only main...<zweig>`), und kein Plan dort nennt eine davon in §3.

Der Nutzer hat den Bau noch nicht freigegeben.

**Berührung:** [slice-063](slice-063-log-der-ablehnungen.md),
[slice-568](slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md),
[slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md),
[slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md),
[slice-750](slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) und
[slice-770](slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md) ändern `ObjectComponent.kt`; keiner läuft
daneben.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-798](slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): V8 und V9 gehen als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Ein weiterer Driving Port bestimmt die Sperrart vor der Prüfung des Mandanten, und
  seine Änderung liegt außerhalb von `ObjectComponent`.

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

- Die Vorprüfung ist eine weitere Lesung je Änderung; ihre Wirkung auf `make skalierungsmessung` ist nicht gemessen —
  **Ausgang:** bei der Closure.
- Ein gesperrter Mandant mit beschädigtem Modell antwortet künftig mit `TENANT_SUSPENDED` statt mit dem Fehler des
  Modells (V3) — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, die Tests in
`blf-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag`,
`BEO-ALL/pruefung-nach-der-sperre-ohne-festes-lesebild`.

Alle berührten Sub-Areas GF.
