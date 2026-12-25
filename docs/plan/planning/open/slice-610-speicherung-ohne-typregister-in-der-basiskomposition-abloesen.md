# Slice slice-610: Speicherung ohne Typregister in der Basiskomposition ablösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-017-natives-image](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) ·
[ADR-0002](../../adr/0002-code-first-objektmodell.md) · [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 6 d) · `SPEC-253` Nr. 4 · `SPEC-256` · `SPEC-308` Nr. 1 a) · `SPEC-428` Nr. 8
— gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Basiskomposition speichert Objekte und Relationen immer in dem Schema, das aus ihren registrierten Typen
abgeleitet ist. Der zweite Weg ohne Typregister entfällt.

**Herkunft:** `SPEC-283` Nr. 6 d) und Nr. 7 mit dem Review dazu vom 2026-12-22 (Nachtrag 2), Befund F-10 (Schema und
bisherige Speicherung); am selben Tag im Code geprüft. Es gibt noch kein Release.

**Warum ein eigener Slice:** Ohne übergebene Registry nutzt die Komposition heute handgeschriebene Tabellen für
`identity`, `role` und `account`, und `permissions` einer Rolle steht dort als Text. Lädt der Start die Typen aus dem
Classpath, passen Snapshot und Tabellen nicht mehr zusammen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Übernahme von Daten aus den bisherigen Tabellen — es gibt noch kein Release; Entwicklungsdatenbanken werden neu
  eingerichtet.
- Keine Umstellung auf Beschreibungen — [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) liegt
  davor.
- Keine neue Messgröße — Profil A misst dieselben Größen auf dem abgeleiteten Schema.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Laden und Speicher:** Die Basiskomposition lädt ihre Typmodule über `ServiceLoader`; der Fall nach `SPEC-283`
      Nr. 6 d) ist mit allen vier Typmodulen grün, und R-48 aus CO-008 ist aufgelöst. `registry` ist keine wählbare
      Abweichung mehr; `LegacyRoleObjectStore` und die Objekttabellen in `schema/durchstich.sql` entfallen,
      `permissions` ist überall eine Liste.
- [ ] **Fälle und Messung:** Alle E2E-Fälle und Messprofil A laufen auf dem abgeleiteten Schema; kein Fall entfällt ohne
      Ziel.
- [ ] **Einrichtung:** Das Schemaprofil `legacy` ist ersetzt; Betriebsanleitung und Upgrade-Wege nennen, was für den
      Entwicklungsaltbestand noch gilt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `Basiskomposition.kt`, `LegacyRoleObjectStore.kt` | update, entfällt | `ObjectPersistence`, `processObjectSnapshots`, `readsRoleAssignments` und `PostgresRelationStore` unterscheiden heute nach `registry == null` |
| `referenzanwendung/src/main/resources/schema/` (`durchstich.sql`, `legacy-history-provenance.yaml`) | update, entfällt | Tabellen `obj_identity`, `obj_role`, `obj_account`, ihre Historien und Relationen |
| `Referenzschema.kt`, `LegacyStandCauseSetup.kt`, `tools/repo/durchstich-schema.sh`, `tools/repo/gradle.sh` | update | Profil `legacy` und sein Zusammenbau aus drei Quellen; die Ableitung schreibt für die Basiskomposition auch den Nachweis der Modultabellen (`Referenzschema.moduleInventory`), heute allein für das Modellprofil |
| E2E ohne Registry (`DurchstichTest.kt`, `NeuberechnungTest.kt`, `ProzessTest.kt`, `ProzessArbeitsTest.kt`, `KeycloakDurchstichTest.kt`, `GanzerWegTest.kt` und weitere) | update | Direkte SQL-Zugriffe auf Spalten der bisherigen Tabellen |
| `referenzanwendung/src/messung/` (`MessIdentity.kt`, `Messprofil.kt`), `tools/repo/skalierungsmessung.sh` | update | Tabelle, Spaltenpräfix und Textform von Profil A |
| `docs/plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md` | update | R-48 aufgelöst |
| `docs/referenzanwendung/registry-text-upgrade.md`, `docs/developer/bauen-und-testen.md`, `harness/README.md` §Sensors | update | Einrichtung und Upgrade; der Satz, dass ohne Typregistratur kein Nachweis der Modultabellen entsteht, entfällt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Laden | Typmodule des Classpath und Typen des Snapshots gegen die vier erwarteten Module | ein Provider wird direkt übergeben; ein Diensteintrag fehlt; ein fünftes Modul bleibt unbemerkt |
| Speicher | je Typ anlegen, ändern, löschen, frühere Fassung lesen; Rolle mit leerer, einer und mehreren Berechtigungen | `permissions` als Text; Historie ohne Versionsherkunft |
| Bestand der Fälle | Zahl der Fälle je Lauf vorher und nachher | ein Fall ohne Registry bleibt ohne Lauf |
| Einrichtung | leere Datenbank; Datenbank mit bisherigen Tabellen | Start gegen den alten Bestand läuft durch |
| Austragen | leeres Modul der Basiskomposition auf einer neu eingerichteten Datenbank: `DEREGISTERED`; mit einer Zeile `IN_USE` | die Ableitung schreibt keinen Nachweis |
| Messung | Profil A gegen seine Grenzen | Prüfung liest eine Spalte der alten Tabelle |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md),
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) und
[slice-609](slice-609-konten-in-der-basiskomposition-registrieren.md) liegen in `done/`, und kein Slice in
`in-progress/` nennt in §3 `Basiskomposition.kt` oder `durchstich.sql`.

**Bindung nach außen:** `wave-017-natives-image` schließt erst, wenn dieser Slice in `done/` liegt: Bis dahin gilt
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-48. Der Start ihrer Slices wartet nicht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Umstellung der Fälle und Entfernen des alten Wegs gehen nicht in einem Review durch;
  dann ziehen zuerst die Fälle um, je Gruppe in einem eigenen Slice.
- `in-progress` → `open` (blockiert): Messprofil A hält auf dem abgeleiteten Schema eine Grenze nicht; der Architect
  entscheidet.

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

- Die Upgrade-Wege zu Urheberträgern, Versionsherkunft und Registry-Text beginnen beim bisherigen Bestand. Vor dem Start
  nennt §3 je Weg, ob er entfällt oder bleibt — **Ausgang:** bei der Closure.
- Profil A misst danach andere Tabellen; frühere Messwerte sind nicht vergleichbar — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung, ihre
E2E und die Messung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
Projekte und Typen der Referenzanwendung aufgezählt sind).

Alle berührten Sub-Areas GF.
