# Slice slice-399: Systemfälle der Persistenz umstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 b), Nr. 8, §Übergang Schritt 5) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 8 und Nr. 9 · `SPEC-256`.

**Verantwortlich:** Claude (Zweig `slice-399`).

**Autor:** Claude (Planner). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Persistenz ist vollständig umgestellt: Die Systemfälle, die `slice-383` ihr als Integration zuordnet
(Stufe `I P`), laufen in ihrem Integrations-Quellsatz gegen PostgreSQL ohne Komposition und nicht mehr im Quellsatz
`durchstich`; jedes Migrations-DDL, das sie brauchen, ist ein Paar nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 8; die Persistenz steht unter „Umgestellte Adapter“.

**Übernimmt** aus
[slice-397](../done/slice-397-systemfaelle-der-postgresql-persistenz-auf-die-integrationsstufe-umstellen.md)
(Rückführung „zu groß“, §3 „Plan des Laufs“ dort):

- die Liste der offenen Fälle: Tabelle von `slice-383` mit Stufe `I P` ohne die Läufe aus §3 von `slice-387` und ohne
  `PostgresPolicyDataSourceDurchstichTest` — rund 120 Fälle in 32 Klassen;
- die Kanten Nr. 1 bis 7 aus §3 von `slice-383` (`ChainedAuditWriter`, Typen aus `iam.provisioning` und
  `iam.identity`, Komposition und Schemaableitung, `ArchivePostgresFixture`), je Klasse durch einen Ersatz ohne
  Komposition zu lösen;
- den Schnitt nach Paaren: Die Fälle eines Migrations-DDL ziehen mit ihrem Paar um;
- die Risiken „Worker oder Prozess des Core“ und „Einheit wird lang“ aus §6 dort.

Am Ende verschiebt der Slice die Persistenz aus „Teilweise umgestellte Adapter“ in „Umgestellte Adapter“
(`SPEC-542` Anm. 10 Nr. 9) mit Zeile in der Historie; ab seiner Closure gilt für sie die Ausnahme von den
Durchstichen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein E2E-Fall — was über die Komposition läuft, bleibt im Durchstich bis `slice-389`.
- Keine Änderung am Hauptcode des Adapters — ein Befund gegen den Vertrag bekommt einen Träger in `open/`.
- Kein Vertragsfall für die Sequenz von `audit-log` — kein Port macht sie sichtbar (§6 von `slice-397`).
- Keine Unit-Fälle der Persistenz gegen Fakes — `wave-011-testabdeckung`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Systemfälle: Jeder Fall der Liste aus §1 liegt im Integrations-Quellsatz und nicht mehr im Quellsatz
      `durchstich`, oder geht mit Träger an die E2E (`slice-389`). Zustandsraum ist die Liste; §3 nennt je Fall
      Quelle, Ziel, Paar und die Satztabelle seiner Zusicherungen (je Zusicherung Fall im Integrationssatz oder
      Ausnahme mit Grund). Je Klasse macht eine Mutation, die den Durchstich-Fall rot machte, den Integrationsfall rot.
- [ ] Paare: Jedes Migrations-DDL der umgezogenen Fälle ist ein Paar mit Ableitung in `make test` und in der
      Generator-Einheit.
- [ ] Persistenz unter „Umgestellte Adapter“ und nicht mehr unter „Teilweise umgestellte Adapter“, mit Zeile in der
      Historie der Spezifikation (Architect).
- [ ] `make gates` grün; die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und belegt
      `make stempel-check`.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/` (Integrations-Quellsatz, Paare, `DdlFixtureQuellen`) | neu, update | Systemfälle und Paare |
| `referenzanwendung/src/durchstich/` | entfernt | umgezogene Fälle |
| `spec/specification.md` (`SPEC-542` Anm. 10 Nr. 9, Historie) | update | Zeile der Persistenz (Architect) |
| `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md` | update | Inhalt der Einheit und des Durchstichs |
| `stempel/` | update | Stempel der Läufe |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-398` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Fälle passen nicht in einen Lauf; dann teilt der Planner nach Paaren.
- `in-progress` → `open` (blockiert): Ein Systemfall braucht Worker oder Prozess des Core; er gehört dann in die E2E,
  und seine Zusicherung über den Adapter bekommt einen Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, `make gates` auf `main` grün, Stempel der Persistenz gültig, Closure-Notiz mit Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Systemfall braucht Worker oder Prozess des Core (Neuberechnung unter Sperre); Nr. 1 b) schließt den Core aus.
- Die Einheit wird lang, weil sie je Fall eine Datenbank anlegt; dann trifft der Trigger der ADR „Aggregat länger als
  alle E2E-Targets“.
- Eine Kante aus §3 von `slice-383` lässt sich ohne Komposition nicht ersetzen.
- Ein `PostgresRecordStore` erreicht mit `eraseTenant` allein die Tabellen seiner Module; die Bindung je Modul und
  den Austritt über alle Speicher trägt
  [slice-400](../in-progress/slice-400-satzspeicher-bedient-nur-deklarierte-tabellen.md).
- `PostgresRecordStore` ohne Modulressourcen kommt allein in Testquellsätzen vor; die umgezogenen Durchstich-Fälle
  binden je Speicher die Modulressourcen, deren Tabellen er bedient (aus §6 von slice-400).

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
