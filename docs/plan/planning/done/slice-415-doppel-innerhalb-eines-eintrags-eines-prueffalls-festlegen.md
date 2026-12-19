# Slice slice-415: Doppel innerhalb eines Eintrags eines Prüffalls festlegen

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

**Berührte Spec-Stellen:** `SPEC-384` Nr. 4 e) · `SPEC-387` Nr. 9 b) (1).

**Verantwortlich:** —

**Autor:** Claude (Implementer von slice-362, als Träger einer Lücke). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ModelCaseReader` und die Fälle folgen dem Satz zu Doppeln innerhalb eines Eintrags eines Prüffalls
(`SPEC-384` Nr. 4 e) (5), `SPEC-387` Nr. 9 b) (4)) an allen sieben Listen, die er nennt: ein zweites gleiches Element in
`assignedTo`, `permissions` oder `owners` einer Rolle, in `systemRoles` eines Principals, in `reviewers` eines
Datensatzes, in `permissions` von `call` oder in `proposedRelations` der Ressource ist ein Verstoß mit dem Feldpfad
des späteren. Gleiche Elemente im Wert eines `LIST`-Attributs in `attributes` oder `proposed` bleiben zulässig.

Herkunft: [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md) §3 („Benannt statt gebaut“).
Der Leser legt `assignedTo` einer Rolle, `systemRoles` eines Principals und `permissions` von `call` zu Mengen
zusammen, liest `owners` allein auf die Form, und er nimmt doppelte vorgeschlagene Beziehungen an; kein Satz sagt das.
Die doppelte Berechtigung einer Rolle trägt schon `SPEC-308` Nr. 1 a).

**Festgelegt** (slice-558 §3, F41, 2026-12-18) in `SPEC-384` Nr. 4 e) (5) und `SPEC-387` Nr. 9 b) (4): Die dort
genannten Listen innerhalb eines Eintrags sind Mengen: `assignedTo`, `permissions` und `owners` einer Rolle,
`systemRoles` eines Principals, `reviewers` eines Datensatzes, `permissions` von `call` und `proposedRelations` der
Ressource. Der Wert eines `LIST`-Attributs in `attributes` oder `proposed` ist keine dieser Listen; gleiche Elemente
sind dort zulässig, und ein Fall belegt das. In den genannten Listen ist ein zweites gleiches Element ein
Verstoß mit dem Feldpfad des späteren (`owners` gleich nach `issuer` und `principalId`, `proposedRelations` nach
`relationTypeId` und `targetId`). Der Leser legt nicht mehr zusammen und nimmt kein Doppel an; Leser und Fälle folgen
dem Satz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Doppel zwischen Einträgen der Ausgangslage — `SPEC-384` Nr. 4 e) (5) legt sie fest.
- Keine Wirkung von `owners` auf die Auswertung — der Slice betrifft allein, ob ein Doppel ein Verstoß ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Leser und Fälle folgen dem Satz: je der sieben Listen aus §1 ein Fall mit Verstoß und Feldpfad und ein Fall mit
      gleichen Elementen im Wert eines `LIST`-Attributs ohne Verstoß, zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), und je Glied eine rote Mutation in
      einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-384` Nr. 4 e) (5)) | gelesen | festgelegt |
| `blf/core/blf-policy/src/main/` (`ModelCaseReader`) | update | Leser weist jedes Doppel ab, statt zusammenzulegen |
| `blf/core/blf-policy/src/test/` (`ModelCaseReadTest`) | update | Fälle zum Satz |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |

Matrix der Stände und Mutationsliste schreibt der Implementer hier vor dem ersten Fall.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-362 liegt in `done/`, und kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Ein Punkt braucht eine Änderung des Lastenhefts.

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

- Eine Zusage, die ein Doppel abweist, kann Prüffälle ausgelieferter Modelle ungültig machen; der Plan sucht vor dem
  Code nach Modellen im Repo, die solche Fälle tragen.
  — **Ausgang:** entfallen: dieser Slice liefert nichts; das Risiko steht in §6 von
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md).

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

- **Gegenstand:** übernommen von
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md)
  — Zusammenlegung vom 2026-12-19 bei der Einsortierung nach
  [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md): beide ändern
  `ModelCaseReader` und `ModelCaseReadTest`, zusammen acht Dateien in `blf-policy`. Gegenstand, §3 und DoD stehen dort;
  dieser Slice hat nichts geliefert, die Liefer-Punkte der DoD bleiben leer.
- **Was ging anders als geplant:** Der Slice war nach einer Festlegung geschnitten, nicht nach den Dateien; allein
  trüge er den vollen Prozess für zwei Dateien, die slice-365 ohnehin ändert.
- **Steering-Loop-Eintrag:** Ein Schnitt ohne eigene Zusage und mit kleinem Diff geht in einen verwandten Slice
  derselben Welle — gezählt, nicht verkörpert; die Regel steht schon in `.claude/agents/planner.md` · seit slice-326.
- **Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen; die Zusammenlegung folgt dem
  freigegebenen Einordnungsbericht, kein Befund.
- **Folge-Slices:** keine.
- **Risiken aus §6:** jedes mit Ausgang *entfallen* in §6.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation und
`blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (verkörpert) — Erwartungen aus dem Satz, nicht aus dem Ist.

Alle berührten Sub-Areas GF.
