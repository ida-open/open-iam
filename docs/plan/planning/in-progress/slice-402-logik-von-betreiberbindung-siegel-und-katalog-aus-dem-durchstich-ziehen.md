# Slice slice-402: Logik von Betreiberbindung, Siegel und Katalog aus dem Durchstich ziehen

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

**Verantwortlich:** Claude (Zweig `slice-402`).

**Autor:** Claude (Implementer von `slice-393`, Schnitt nach §4 dort). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Fall der Liste in §3 läuft als Unit gegen Fakes in `make test` und nicht mehr im Quellsatz
`durchstich`. Der Slice trägt den Teil von
[slice-393](../done/slice-393-logik-von-security-und-katalog-aus-dem-durchstich-ziehen.md), den dessen Lauf
nach §4 dort abgab: Betreiberbindung und Siegel aus `blf-security`, alle Fälle von `blf-catalog` und die sechs Katalog-
und Belegfälle, die `slice-385` an `slice-393` übergab, dazu der Katalogfall, den `slice-392` an `slice-393` übergab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Adapterfälle — sie ziehen in die Integration ihres Adapters (Folge-Slices aus `slice-383`).
- Keine neuen Fälle — der Slice zieht um, was es gibt; neue Fälle für die Zeilenabdeckung trägt
  `wave-011-testabdeckung`.
- Keine Untergrenze anheben — die Sperrklinke schreibt `wave-011-testabdeckung` je Modul.
- Kein Umbau des Hauptcodes über eine Testnaht (Sichtbarkeit, Konstruktor) hinaus — ein Umbau ist ein eigener Slice.
- Keine E2E-Fälle — `slice-389`.
- Keine Fälle der Audit-Kette — `slice-393`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Jeder Fall der Liste in §3 läuft in `make test` gegen Fakes und ist aus dem Quellsatz `durchstich` entfernt; ein
      Fake eines Ports mit Vertragsfällen im Testkit besteht sie (Nr. 1 a)).
- [ ] Kein Verlust beim Umzug: §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung des Durchstich-Falls mit
      ihrer Entsprechung oder dem Fall, der den Rest hält; je Fall wird eine Mutation, die den Durchstich-Fall rot
      machte, im Unit-Fall rot beobachtet, in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [ ] `make gates` grün. Die Closure fährt die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
      §Übergang für „jeden anderen Slice mit Code“, Beleg Exit 0 mit Commit; Dauer je Target in §7.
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
| `src/test/` der Module, deren Logik die Fälle prüfen | neu, update | verlagerte Unit-Fälle |
| `referenzanwendung/src/durchstich/` | update, entfernt | verlagerte Fälle verlassen den Quellsatz |
| `stempel/` | update | Stempel der Test-Tasks, die `make gates` schreibt |

Übernommene Fälle (Quelle: Klasse „Fall“ im Quellsatz `durchstich`):

- `OperatorBindingPostgresTest` „die Betreiberbindungs-Vertragsfälle laufen gegen PostgreSQL und die echte
  Auditkette“, „unbekannte Quellprofile werden abgewiesen bevor sie einen Wert belegen“, „Erklaerungen aendern nach
  Wirkung den Rechtezaehler und jede Annahme mit Erklaerung warnt“ (Unit `blf-security` nach `slice-383`).
- `PseudonymKeyStoreDurchstichTest` „MAC Leser behält gebrauchte Kennungen über erneute Komposition und
  Mandantengrenze“, „Erstbindung rollt zurück und ein abweichender Provider ersetzt keinen Siegelstand“ (Unit
  `blf-security`).
- `NeuberechnungTest` „ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der
  Kette“, „ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette“ (Unit
  `blf-catalog`).
- `TenantAllowlistPostgresTest` „Version null, kanonische Schluessel, Gleichheit und Wertdifferenz in der Kette“,
  „Abweisung nennt changedBy oder system und die Version des weiter geltenden Stands“, „nicht erfassbare Abweisung
  meldet PERSISTENCE_UNAVAILABLE ohne Ereignis und ohne Sperre“, die `@TestFactory` „Kanonische Schluesselhuellen mit
  ungueltigen Punkten aendern den Stand nicht“, „Mandanten gesperrt, geloescht und getrennt“, „Ablehnung, Ersetzung,
  Ablauf und Widerruf betreffen nur neue Aktivierungen“, „Gemischter Altbeleg laedt nach Rotation mit
  operatorgebundenen Altschluesseln“, „warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder
  Folgeaufruf liest neu“, „verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen
  ab“, „Digest und falsche Mandantenbindung werden vor der Schluesselhistorie abgewiesen“ (Unit `blf-catalog`).
- Aus `slice-385` (dort Träger `slice-393`): `TenantModelPostgresTest` „ein defekter aktiver Inhalt liefert
  auditiertes FAILED und keine Modellabwesenheit“, „Compiler prueft historische Signaturen eines reinen Autorenentwurfs
  vor der Auswertung“, „ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit“, „Aktivierungsform wird
  erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt“; `TenantPolicyRuleDurchstichTest` „signierte
  Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“, „fehlendes und leeres Relationsziel nennen
  Fachcode Regel und Feldpfad“ (Katalog).
- Aus `slice-392` (dort Träger `slice-393`, umgestuft von Unit `blf-engine`, Abweisung und Altstand liegen in
  `RulePackageCatalog`): `RuleActivationPostgresTest` „Aktivierung weist gespeicherten Entwurf ab und erhaelt den
  lesbaren Altstand“ (Katalog).

Summe: 23 `@Test` und eine `@TestFactory`.

- Vor dem ersten Code nennt §3 je Fall Stufe, Ziel (Klasse und Testname) und jede Zusicherung mit ihrer Entsprechung;
  einen Rest, den der neue Fall nicht prüft, mit dem Fall, der ihn hält, oder ausdrücklich ohne.
- Ort der Fälle: Die Vertragsfälle der Betreiberbindung laufen allein, wo das Testkit auf dem Klassenpfad liegt
  (`blf-testing`); `blf-security` und `blf-catalog` dürfen nach ihrer Build-Allowlist nicht an `blf-testing` hängen
  (wie in §3 von `slice-393`). Der Satzspeicher im Speicher von `blf-testing` führt allein die Tabelle der
  Vertragsfälle; ein Fall über Tabellen von `blf-security` braucht einen Fake, den die Vertragsfälle von
  `RecordStore` binden, oder er wird nach §4 zurückgeführt.
- `blf-catalog` hat mit `CatalogFixture`, `TenantAllowlistTest`, `UebernommeneAllowlistTest`, `RulePackageCatalogTest`
  und `FreigabenachweisTest` bestehende Fälle; ein Durchstich-Fall, dessen Zusicherungen ein bestehender Fall schon
  hält, wird diesem zugeordnet statt neu geschrieben.
- Erwartungen kommen aus dem Durchstich-Fall und den Spec-Stellen, die er nennt, nicht aus der Ausgabe eines Laufs des
  Ist-Codes.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-393` liegt in `done/`; kein Slice aus `wave-011-testabdeckung` oder
`wave-004-kern`, der dasselbe Modul ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle passen nicht in einen Lauf; dann teilt der Planner
  nach Modulen (`blf-security`, `blf-catalog`, Fälle aus `slice-385`).
- `in-progress` → `open` (blockiert): Ein Fall braucht einen Fake, für dessen Port das Testkit keine Vertragsfälle
  führt, oder eine Naht über Sichtbarkeit oder Konstruktor hinaus; dann bekommt die Lücke einen Träger, und der Fall
  bleibt bis dahin im Durchstich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Durchstich-Targets enden auf dem Closure-Stand mit Exit 0,
und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fake weicht vom Adapter ab, und der verlagerte Fall prüft das Verhalten des Fakes statt der Zusage.
- Der Umzug verliert eine Zusicherung, die der Durchstich nur nebenbei hielt (etwa Audit oder Rechtezähler im selben
  Fall).
- Die Katalogfälle aus `slice-385` binden Compiler, Policy und Objektport zugleich; ihr Rest außerhalb des Katalogs
  braucht einen Träger in einem anderen Modul.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen
dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** beim Start durchzugehen; bekannt beim Anlegen:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`.

Alle berührten Sub-Areas GF.
