# Slice slice-394: Logik von Identity und Access aus dem Durchstich ziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang Schritt 4) ·
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** Eintrag der Teststufen aus `slice-382` · `SPEC-024`. Die Spec-Stellen der Fälle selbst nennt
die Inventur je Fall.

**Verantwortlich:** Claude (Zweig `slice-394`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall, den `slice-383` als Unit von `open-iam-identity` und `open-iam-access` führt (17 `@Test` in 3
Klassen), läuft gegen Fakes in `make test` seines Moduls und nicht mehr im Quellsatz `durchstich`. Der Slice ist ein
Folge-Slice von `slice-385` aus dem Schnitt je Modul in §3 von `slice-383`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (`slice-384`, `slice-387`, `slice-388` und die
  Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`.
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul mit WIP-Limit eins
  (`tools/repo/coverage/untergrenzen.txt`, `SPEC-539`); ein Hinweis von `make coverage-check` auf eine höhere
  Untergrenze bleibt stehen.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice; ein
  Fall, der ihn bräuchte, bleibt bis dahin im Durchstich und steht in §6.
- Keine E2E-Fälle — `slice-389`.
- Keine Unit-Fälle anderer Module — `slice-385` und die übrigen Folge-Slices nach dem Schnitt von `slice-383`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Module `open-iam-identity`, `open-iam-access`: Jeder Fall, den `slice-383` als Unit eines dieser Module führt,
      läuft in `make test` seines Moduls gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt; ein Fake eines
      Ports mit Vertragsfällen im Testkit besteht sie (Nr. 1 a)).
- [ ] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung; je Fall wird eine Mutation, die den Durchstich-Fall rot machte, im Unit-Fall rot beobachtet,
      in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [ ] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“: die drei Durchstich-Targets nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und das Aggregat der
      Integration für die Einheiten, die es dann gibt (Nr. 4 a)), Beleg Exit 0 mit Commit; Dauer je Target in §7.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `src/test/` der Module, die die Inventur nennt | neu, update | verlagerte Unit-Fälle |
| `referenzanwendung/src/durchstich/` | update, entfernt | verlagerte Fälle verlassen den Quellsatz |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

- Die Datei-Liste je Modul übernimmt der Lauf aus der Zuordnungstabelle von `slice-383`; Reihenfolge: Core vor Adapter
  vor Referenzanwendung, im Core das Modul mit den meisten Unit-Fällen zuerst.
- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes.
- Je Modul ein Commit; ein Modul, dessen Fälle nicht in den Lauf passen, wird zum Folge-Slice (§4).

### Befund vor dem ersten Code: blockiert

Stand der Quelle ist `main` `c7473b645`. Gelesen wurden Nr. 1 a) von
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md), die Zeilen unter `shapes` in `.a-check.yml` für
`open-iam-identity`, `open-iam-access`, `blf-testing` und `open-iam-testing`, `MemoryRecordStore` im Testquellsatz von
`blf-testing`, `Basiskomposition.accessReads` und `Basiskomposition.identityReads` sowie die drei Durchstich-Klassen.
Kein Fall kommt ohne eine der beiden Lücken aus; der Lauf ändert deshalb keinen Code und führt den Slice nach §4 zurück
(`in-progress` → `open`, blockiert). Die Fälle bleiben im Durchstich.

- **Ort.** Gebunden nach Nr. 1 a) sind die `Memory*`-Doubles, die `MemoryContracts` fährt; sie liegen im Testquellsatz
  von `blf-testing` und sind nur in dessen Test-Task erreichbar. Die Allowlist lässt aus `open-iam-identity` und
  `open-iam-access` in jeder Konfiguration nur `open-iam-api`, `open-iam-domain`, `blf-api` und `blf-model` zu, aus
  `blf-testing` nur Projekte `blf-*`, aus `open-iam-testing` weder die beiden Module noch die Testausgabe von
  `blf-testing`. Kein Test-Task in `make test` sieht eines der Module und die gebundenen Doubles zugleich. Allein
  `referenzanwendung` hat keine Zeile unter `shapes`; dort hinge der Fall an einer neuen Build-Anweisung, die die
  Testausgabe von `blf-testing` in den Test-Klassenpfad legt — eine Eigenschaft des Builds über den Slice hinaus, die
  nach Schritt 13 von `.claude/commands/implement-slice.md` an eine ADR geht —, und er wäre Unit von
  `referenzanwendung` (`slice-395`).
- **Satzspeicher.** `MemoryRecordStore` bedient allein die Tabellen des Vertrags (`id`, `(grp, rank)`, `code`) und
  weist jede andere ab. Alle 17 Fälle lesen oder schreiben IAM-Tabellen über `RecordStore` (Spalte „IAM-Tabellen“
  unten). Ein eigener Fake im Modul wäre ein Fake eines Ports mit Vertragsfällen ohne Vertragslauf.
- **Träger** beider Lücken:
  [slice-404](../in-progress/slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md).
  Der Start dieses Slice wartet auf dessen Closure (§4).

### Zuordnung Fall → Ziel

Stufe aller Fälle nach der Inventur: Unit. Das Ziel ist geplant, nicht gebaut; „Bindet außerdem“ nennt, was der
Durchstich-Fall über die Logik des Moduls hinaus hält und beim Umzug einen Träger braucht.

| Durchstich-Fall | Modul (Inventur) | IAM-Tabellen über `RecordStore`, darunter | Bindet außerdem |
|---|---|---|---|
| `AccessReadDurchstichTest` „Rollen aus Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter“ | access | `iam_role_assignment`, `iam_identity_lifecycle` | Anträge über `Basiskomposition.accessReads` |
| … „Vormerkungen stammen aus den Access-Sätzen des Mandanten“ | access | `iam_access_grant` | `PORT_NOT_CONFIGURED` aus `Basiskomposition.accessReads`; `TransactionFailed` `UNAVAILABLE` bei fehlender Tabelle (Adapter) |
| … „Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal“ | identity | `iam_principal_link`, `iam_principal_state`, `iam_dormant_link` | `RoleResponsibilities` (access) mit `RecordPrincipalIdentity` und `RecordDormancy` (identity), verbunden in der Komposition |
| … „Owner-Paare verlangen die kanonische Schreibweise“ | identity | `iam_principal_link` | wie die Zeile davor |
| `AccessSourcesContractDurchstichTest` „Rollenquelle hält den ISO-01-Katalog in PostgreSQL“ | access | `iam_role_assignment`, `iam_identity_lifecycle`, `iam_principal_state` | Quellen aus `Basiskomposition.accessReads`; Zählung der JDBC-Anweisungen |
| … „Vormerkungsquelle hält den ISO-01-Katalog in PostgreSQL“ | access | `iam_access_grant` | wie die Zeile davor |
| … „Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL“ | access | `iam_principal_link`, `iam_dormant_link` | wie die Zeile davor; Owner über identity |
| `PrincipalIdentityDurchstichTest` „fachliche Personenanlage schreibt Objekt und Lifecycle einmalig“ | identity | `iam_identity_lifecycle` | Objektport der Engine, Berechtigung |
| … „direkte Organisationsanlage wird ohne Fachänderung erfasst“ | identity | `iam_org_revision` | Objektport der Engine, Audit |
| … „führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an“ | identity | `iam_org_revision` | Objektport der Engine, Audit |
| … „gewöhnliche Relation wartet auf Revision und legt den Ruheeintrag im Commit ab“ | identity | `iam_identity_lifecycle`, `iam_assignment_revision` | Objektport der Engine; Warten auf die Sperre einer zweiten Transaktion, beobachtet in PostgreSQL |
| … „geführtes Attribut bleibt unverändert und die freie Änderung hält die Person des Principals fest“ | identity | `iam_source`, `iam_source_configuration`, `iam_source_link` | Objektport der Engine, Audit |
| … „Objektlesepfad verwendet die Zuordnung und erfasst Abweisungen am Mandanten“ | identity | `iam_principal_link` | `Basiskomposition.identityReads` |
| … „Objektlesepfad verlangt die erfasste Mandantenzeitzone“ | identity | `iam_tenant_time_zone`, `iam_principal_state` | `Basiskomposition.identityReads` |
| … „Lesesicht bindet Typregistratur und listet die registrierte Relation“ | identity | `iam_principal_link` | Objektport der Engine, `PORT_NOT_CONFIGURED` der Komposition |
| … „anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel“ | identity | `iam_principal_link` | Komposition ohne Schlüssel |
| … „Ruhenssicht bewahrt die Stellung nach dem Umhängen und liefert Relationen in Eingabereihenfolge“ | identity | `iam_dormant_link`, `iam_principal_link` | Komposition ohne Schlüssel |

Meldung an die Inventur: Die Spalte „Bindet außerdem“ zeigt, dass mehrere Fälle neben der Logik ihres Moduls die
Engine (`blf-engine`), das jeweils andere Modul oder die Komposition binden. Nach R-6 a) aus `slice-383` wäre ihr Modul
`referenzanwendung`; „gewöhnliche Relation wartet auf Revision …“ hält die Sperre einer zweiten Transaktion und ist nach
Nr. 1 c) eher E2E. Die Stufung je Fall nimmt `slice-404` mit der Entscheidung über den Ort auf.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-383` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`. Läuft neben `slice-384`, `slice-385`, `slice-386`,
`slice-387`, `slice-388` und den übrigen Folge-Slices, soweit die Module verschieden sind. Dazu liegt
[slice-404](../in-progress/slice-404-gebundene-doubles-fuer-die-iam-anwendungsmodule.md)
in `done/` (§3, Befund vor dem ersten Code).
Diese Bedingung ist erfüllt: slice-404 ist geschlossen, der Start ist frei. Die Kante
`testImplementation(testFixtures(project(":blf-testing")))` setzt dieser Slice in die Build-Dateien der beiden Module
([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 a)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Gegenstand eines Moduls passt nicht in den Lauf; dann
  teilt der Planner nach Modulen.
- `in-progress` → `open` (blockiert): Ein Fall braucht einen Fake, für dessen Port das Testkit keine Vertragsfälle
  führt, oder eine Naht über Sichtbarkeit oder Konstruktor hinaus; dann bekommt die Lücke einen Träger (Architect bzw.
  eigener Slice), und der Fall bleibt bis dahin im Durchstich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die drei Durchstich-Targets enden auf dem Closure-Stand mit Exit
0, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fake weicht vom Adapter ab, und der verlagerte Fall prüft das Verhalten des Fakes statt der Zusage; bis die
  Integration seines Adapters dieselben Vertragsfälle fährt, sieht das kein Lauf.
- Der Umzug verliert eine Zusicherung, die der Durchstich nur nebenbei hielt (etwa Audit oder Outbox im selben Fall).
- Ein verlagerter Fall hebt die Zeilenabdeckung eines Moduls, dessen Slice in `wave-011-testabdeckung` noch aussteht;
  dessen Ist beim Start ist höher als im Plan genannt.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — der dritte Liefer-Punkt;
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — ein Fall mit Wechselwirkung der Worker bleibt E2E;
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — Fakes mit Fäden; verkörpert und zu beachten:
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`.

Alle berührten Sub-Areas GF.
