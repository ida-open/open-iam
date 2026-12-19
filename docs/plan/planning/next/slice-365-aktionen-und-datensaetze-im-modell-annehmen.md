# Slice slice-365: Aktionen, Datensätze und Doppel eines Prüffalls im Modell annehmen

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

**Berührte Spec-Stellen:** `SPEC-383` · `SPEC-384` Nr. 1, Nr. 2 e), Nr. 4 b) und Nr. 4 e) (5) · `SPEC-387` Nr. 9 b)
(1) und (4).

**Verantwortlich:** Claude (Implementer), Zweig slice-365

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Modell nimmt jede Aktion nach `SPEC-383` an, die zur Ressource passt, auch `calculated.value.*` und
`pseudonym.query` nach `SPEC-384` Nr. 2 e), die Ressource `{ recordKind }` einer Regel und `records` der
Ausgangslage mit `fields` und `links` nach Nr. 4 b); die Auswertung entscheidet über sie. Der Leser der Prüffälle
folgt dem Satz zu Doppeln innerhalb eines Eintrags (`SPEC-384` Nr. 4 e) (5), `SPEC-387` Nr. 9 b) (4)): Die sieben dort
genannten Listen sind Mengen, ein zweites gleiches Element ist ein Verstoß mit dem Feldpfad des späteren, und gleiche
Elemente im Wert eines `LIST`-Attributs bleiben zulässig (Festlegung F41 in
[slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) §1).

**Übernimmt:** [slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) —
Zusammenlegung vom 2026-12-19 bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md)): Beide ändern `ModelCaseReader` und
`ModelCaseReadTest`; zusammen berühren sie acht Dateien in `blf-policy` (Messung in §3).

Abweichung aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6 (Verifikation
A-2): Der Code nimmt nur `object.*`, `attribute.*`, `relation.*`, `schema.read`, `rulepackage.*` und
`policy.model.simulate` an, kein `recordKind` und keine `records`. Die Mutationen C05 und C44 in slice-343 §3 blieben
grün. Der Slice gleicht den Code an; die Spezifikation bleibt.

**Übernommen aus [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md)** (Review F-1):
`SPEC-384` Nr. 4 e) (2) und (3) legen für die Ressource `RECORD` eines Prüffalls nichts fest, und (3) lässt offen, ob
eine Aktion, deren Ressource in `SPEC-383` ein Objekt einer bestimmten Art ist (`O` Identität, Rolle, Einheit, Angebot,
Auftrag), allein an einem Typ dieser Art passt. Festgelegt (slice-558 §3, F31 bis F33, 2026-12-18) in
`SPEC-383` (Passung), `SPEC-384` Nr. 4 d) und e) (2), (3), (5) und `SPEC-387` Nr. 9 b) (4): `RECORD` führt
`recordKind` und `recordId`, keines von `typeId`, `objectId`, `proposed`, `proposedRelations` und in der Anfrage
`attributeId`, `relationTypeId`, `targetRef`; zu ihr passt allein `R(art)` mit `art` gleich `recordKind`; `O` passt
bei jedem Typ. `fields` und `links` eines Datensatzes führen allein die Felder seiner Art nach `SPEC-383` Nr. 2,
ein fehlendes hat keinen Wert, und die Kennungen in `links` verweisen nach `SPEC-384` Nr. 4 d) auf geführte
Identitäten, Rollen und Objekte (`SPEC-384` Nr. 4 b)). Der Leser folgt, je Glied ein Fall mit roter
Mutation (Erwartung und Mutation je Frage in der Tabelle „Festlegungen Policy/Modell/IAM“).

**Bündelung:** Aktionen und Datensätze gehören zusammen: Eine Regel über `{ recordKind }` braucht die Aktionen dieser
Datensätze, und ein Prüffall zu ihr braucht `records` in der Ausgangslage. Aus demselben Punkt „Profil des Modells“ in
slice-343 §6 trägt [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) den Ausdruck.

**Gleichlauf mit dem Änderungsvergleich:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet Bedingungen in
`MutationConditionReader` aus;
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) legt in seiner
Frage 1 fest, ob dieser die Auswertung aus `ModelEvaluation` mitbenutzt. Mitbenutzt: Jede Änderung dieses Slice an der
Auswertung wirkt auch im Wächter, die Fälle von slice-391 laufen mit, und ein roter ist eine Plan-Änderung. Nicht
mitbenutzt: Dieser Slice gleicht `MutationConditionReader` im selben Diff an, mit einem Fall je geänderter Zelle durch
`RightsChangeGuard.check`. Betroffen sind die Felder eines Datensatzes als `resource.<field>`, die der Vergleich für
einen Datensatz `x` liest (`SPEC-386` Nr. 4).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Operatoren und Typen im Ausdruck —
  [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Keine Struktur der Prüffälle über Nr. 4 b) und die Ressource `RECORD` (oben) hinaus —
  [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md).
- Kein Weg, auf dem die Anwendungsfälle die Aktionen fragen — der Slice belegt, dass das Modell sie annimmt und
  auswertet; wer sie fragt, legen die Anwendungsfälle fest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Lesen: `ModelPackageReader` nimmt jede Aktion nach `SPEC-383` an, die zur Ressource passt, und die Ressource
      `{ recordKind }`; `ModelCaseReader` liest `records` mit `fields` und `links`; je Aktion und Ressourcenart ein Fall
      zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit Gegenfall unpassender Ressource.
      Doppel: je der sieben Listen aus §1 ein Fall mit Verstoß und Feldpfad und ein Fall mit gleichen Elementen im Wert
      eines `LIST`-Attributs ohne Verstoß; je Glied eine rote Mutation in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Auswertung: Regeln über Datensätze entscheiden nach `SPEC-385`; Prüffälle mit `records` und `links` mit
      `ALLOW` und `DENY` über `checkCandidate`; die Proben C05 und C44 aus slice-343 §3 werden rot; jedes Glied einzeln
      mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelPackageReader.kt` | update | Aktionen nach `SPEC-383`, Ressource `{ recordKind }` |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseReader.kt` | update | `records` mit `fields` und `links`; jedes Doppel in den sieben Listen abweisen, statt zusammenzulegen |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelEvaluation.kt` | update | Entscheidung über Datensätze nach `SPEC-385` |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/MutationCondition.kt` | update | nur, wenn [slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) Frage 1 die Auswertung nicht mitbenutzt (§1, Gleichlauf) |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelPackageReadTest.kt` | update | Fälle zu Aktionen und Ressourcen |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseReadTest.kt` | update | Fälle zu `records` und zu den Doppeln |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelDecisionTest.kt` | update | Entscheidung über Datensätze, Proben C05 und C44 |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/MutationConditionReaderTest.kt` | update | Felder eines Datensatzes im Vergleich, falls nicht mitbenutzt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Beim Start misst der Lauf, welche Teile die Auswertung schon trägt; §3 nennt sie, bevor Code entsteht.
- Umfang der Zusammenlegung (2026-12-19): acht Dateien, 109 Fälle im Bestand; gemessen mit

  ```bash
  git ls-files blf/core/blf-policy | grep -cE '/(ModelCaseReader|ModelEvaluation|ModelPackageReader|MutationCondition)\.kt$|/(ModelCaseReadTest|ModelDecisionTest|ModelPackageReadTest|MutationConditionReaderTest)\.kt$'
  ```

- Vor dem ersten Fall nennt §3 die Matrix der Stände (Aktion × Ressourcenart × passend · unpassend; Liste × einfach ·
  doppelt · im Wert eines `LIST`-Attributs) mit Erwartung und Mutation je Zelle und die Satztabelle der Stellen im Kopf.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) liegt in `done/`,
weil seine Frage 1 festlegt, wo dieser Slice den Vergleich angleicht, und
[slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md) liegt in `done/`. Kein Slice, der `blf-policy`
ändert, liegt in `in-progress/` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Auswertung über Datensätze passt nicht in denselben
  Lauf wie das Lesen; dann trennt der Planner sie.
- `in-progress` → `open` (blockiert): Die Felder eines Datensatzes nach `SPEC-383` Nr. 2 tragen eine Art nicht, die
  eine Regel braucht.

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

- Neue Aktionen erweitern, was ein Modell erlauben kann; ein Fehler gewährt ein Recht. Jede Aktion braucht einen
  `DENY`-Fall.
- Eine Zusage, die ein Doppel abweist, kann Prüffälle ausgelieferter Modelle ungültig machen; der Plan sucht vor dem
  Code nach Modellen im Repo, die solche Fälle tragen (aus
  [slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) §6).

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

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.
