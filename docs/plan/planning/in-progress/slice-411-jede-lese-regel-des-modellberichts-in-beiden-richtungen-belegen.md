# Slice slice-411: Jede Lese-Regel des Modellberichts in beiden Richtungen belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (4), alle sechs Punkte, und Nr. 10 c).

**Verantwortlich:** Claude (Zweig `slice-411`).

**Autor:** Claude (Planner). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Bericht von `PolicyModelCompiler.checkCandidate` folgt jeder Lese-Regel aus `SPEC-387` Nr. 9 b) (4), und
jede Lese-Regel hat einen Fall in beiden Richtungen: Ihr Folgeverstoß entfällt, wenn das gelesene Feld keinen Wert hat,
und eine Prüfung am selben Ort, die das Feld nicht liest, läuft weiter und meldet ihren Verstoß.

Herkunft: Nachschau des Reviews und Verifikation von
[slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md). Übernommen werden:

- **N-1** (MEDIUM): Ohne Wert von `resource` prüft `ModelPackageReader` nichts unter einem eingeschränkten `target`,
  auch keine Prüfung, die `resource` nicht liest — eine unbekannte Funktion in `target.condition`, ein unbekannter
  Schritt in `target.path`, ein unbekannter `target.typeId`. Bei der Regel selbst laufen dieselben Prüfungen. Der
  Bericht verschweigt damit Verstöße, die (4) verlangt; die Abweisung bleibt.
- **N-2** (MEDIUM): Kein Fall belegt, dass das Doppel der Beziehungen eines Prüffalls ohne Wert von `objects` entfällt
  (`ModelCaseReader`, Mutation M2 der Nachschau und V-M13 der Verifikation überleben). Hier nicht mehr zu bauen:
  [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md) belegt ihn mit der Zelle D7 (Probe C42c)
  und die Gegenrichtung der Doppel aus `SPEC-384` Nr. 4 e) (5) mit D8 bis D10; beide zählen für die Auflage der
  Nachschau wie die Fälle aus slice-363 und stehen in der Satztabelle beim Fall.
- **V-2** (LOW): `docs/user/autorisierung-einrichten.md` fasst die Folgeverstöße enger als (4): Sie nennt nicht, dass
  ein Feld, dessen eigene Prüfung entfallen ist, keinen Wert hat, und nicht die Regel unter einem Knoten mit
  unbekannter Funktion.
- **V-3** (INFO): (4) legt nicht fest, ob die Prüfung, dass eine Relation oder ein Typ bekannt ist, dieselbe Prüfung ist
  wie die, ob der Schritt oder `target.typeId` zum Typ passt („ein Schritt liest den Typ, an dem der Weg beginnt“). Der
  Code liest in `path` einer Regel nur die Passung als abhängig, unter `target` beides.

**Übernommen aus slice-363 §6** (zuvor slice-360 §6, Review F-4): Nr. 10 c) ordnet Verstöße ohne Feldpfad, und
`ModelContentError.fieldPath` ist optional, obwohl der Compiler nach (1) stets einen nennt; die Seeds in
`PolicyQueryModelCases` führen einen Verstoß ohne Feldpfad. Der Architect entscheidet im selben Durchgang wie V-3, ob
Nr. 10 c) und der Typ nachgezogen werden, oder hält die Freiheit ausdrücklich fest.

**Reihenfolge:** Zuerst legt der Architect die Lesart zu V-3 in (4) fest, mit Zeile in der Historie; erst danach
entstehen Matrix und Fälle zu N-1, sonst hält ein Fall eine der beiden Lesarten fest
(`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`).

**Auflage der Nachschau:** Die Klasse wird vollständig geschlossen, nicht N-1 und N-2 einzeln. Jede Lese-Regel aus (4)
— dritter bis sechster Punkt, dazu die Regel des ersten Punkts für Felder und Knoten ohne Prüfung darunter — bekommt
einen Fall in jeder Richtung; was slice-363 schon belegt (K1 bis K11, J7, „jede Lese-Regel …“) und slice-362 (D7 bis
D10), zählt mit und wird in
der Satztabelle beim Fall genannt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein zweiter Ort für den Kopf der Datei: `TenantModelPolicy.header` und `PackageEnvelope.read` prüfen
  `formatVersion`, `packageId` und `version` beide (F-5 aus slice-363); slice-363 nimmt das als bekannt hin, ein
  Änderungsbedarf am Kopf entsteht hier nicht.
- Kein Code der Abweisung durch `RulePackageCatalog` bei mehreren Verstößen — `SPEC-384` Nr. 3 und Nr. 5, Träger
  [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md).
- Keine Form des Feldpfads und keine neuen Felder — tragen slice-360 und slice-361 bzw. slice-362.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Lesart: (4) legt fest, ob „bekannt“ und „passt zum Typ“ eine Prüfung oder zwei sind (V-3), und Nr. 10 c)
      entscheidet über den optionalen `fieldPath` (Zusage oder ausdrücklich Freiheit), mit Zeile in der Historie; die
      Nutzerdoku nennt den Wert eines Felds nach entfallener Prüfung und die Regel unter einem Knoten mit unbekannter
      Funktion (V-2).
- [ ] Code: Unter einem Feld ohne Wert läuft jede Prüfung, die es nicht liest; unter `target` ohne Wert von `resource`
      melden `condition`, `path` und `typeId` ihre Verstöße, soweit sie nach der Lesart `resource` nicht lesen (N-1).
- [ ] Fälle zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): §3 trägt vor dem ersten Fall
      den Zustandsraum — je Lese-Regel aus (4) die Stände „gelesenes Feld mit Wert“ und „ohne Wert“, je Stand eine
      Prüfung, die es liest, und eine, die es nicht liest — und die Satztabelle: jeder Satz von (4) mit Zelle und Fall
      oder Ausnahme mit Grund. Je Lese-Regel ist die Mutation in beiden Richtungen rot (Abhängigkeit entfernt;
      Abhängigkeit über die Regel hinaus ausgedehnt), in einem eigenen Arbeitsbaum
      (`AGENTS.md` §6).
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b);
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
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
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (4), Historie) | update | Lesart zu V-3 |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, ggf. `ModelCaseReader`) | update | N-1 |
| `blf/core/blf-policy/src/test/` (`ModelViolationReportTest`, `ModelCaseReadTest`) | update | Fälle beider Richtungen (N-2 liegt bei slice-362) |
| `docs/user/autorisierung-einrichten.md` | update | V-2 |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |

Ausgangspunkte im Code (Stand slice-363): `ModelPackageReader.kt` · `resource == null || actions == null -> {` (N-1)
(N-2 ist an `ModelCaseReader.kt` · `objects != null && ENDS.all { violations.clean("${item.path}.$it") }` durch
slice-362 belegt).

Matrix, Satztabelle und Liste der Fälle mit geänderter Erwartung schreibt der Implementer hier vor dem ersten Fall,
nach der Festlegung zu V-3.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-363 liegt in `done/`, und kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Die Lesart zu V-3 verlangt eine Änderung über (4) hinaus, etwa an `SPEC-384`
  oder am Lastenheft; dann wartet der Slice auf die Entscheidung.
- `in-progress` → `next` (zu groß): Die Satztabelle ergibt mehr Lese-Regeln ohne Fall, als ein Lauf belegt; dann
  trennt der Planner Regel und Prüffall.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Lesart zu V-3 ändert die Erwartung bestehender Fälle aus slice-363 (K2, K4, „jede Lese-Regel …“); jeder steht vor
  dem Commit der Fälle in der Liste der geänderten Erwartungen.
- N-2 trägt [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md) mit der Zelle D7 und der
  Probe C42c, die Gegenrichtung der Doppel aus `SPEC-384` Nr. 4 e) (5) mit D8 bis D10; §1 und §2 sind abgeglichen,
  die Erwartung der Fälle ändert sich nicht.
- Die Fälle beider Richtungen vervielfachen die Fälle von `ModelViolationReportTest`; die Komplexitätsschwelle von
  `solid-check` kann Helfer verlangen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jede Lese-Regel einzeln mutieren;
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` — Matrix aller Stände vor dem ersten Fall;
`BEO-ALL/praezisierung-laesst-lesart-offen` — Lesart vor den Fällen festlegen.

Alle berührten Sub-Areas GF.
