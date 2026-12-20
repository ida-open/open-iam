# Slice slice-366: Quellen principal im Modellausdruck lesen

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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-460` Nr. 3 b) · `SPEC-384` Nr. 2 d) und Nr. 8 · `SPEC-382` Nr. 3.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Ausdruck des Modells liest `principal.principalId`, `principal.principalType` und
`principal.systemRoles`, wie `SPEC-460` Nr. 3 b) und `SPEC-384` Nr. 2 d) sie als Quellen nennen. Die `systemRoles` eines
Principals im Prüffall wirken damit auf eine Bedingung. Das Modell der Installation nennt `principal.systemRoles` nach
`SPEC-384` Nr. 8 weiter nicht.

Abweichung aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6 (Verifikation
A-2): Der Parser des Ausdrucks weist die Namen ab, weil `IDENTIFIER` in `blf-model` (`RulePackage.kt`) keine
Großbuchstaben zulässt; die Zweige in `ModelPackageReader` sind unerreichbar (Proben P77, P80, P81 in slice-343 §3
grün). Das Code-Review von slice-343 nennt diese Abweichung die schwerste, weil ihre Ursache in `blf-model` liegt und
sie das Modell der Installation nach Nr. 8 mitbetrifft. Der Slice gleicht den Code an; die Spezifikation bleibt.

**Bündelung:** „`systemRoles` ohne Wirkung“ aus slice-343 §6 ist Folge derselben Ursache: Ohne die Quelle kann keine
Regel die Systemrollen beobachten. Beide Punkte schließt dieselbe Änderung.

**Gleichlauf mit dem Änderungsvergleich:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet Bedingungen in
`MutationConditionReader` aus;
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) legt in seiner
Frage 1 fest, ob dieser die Auswertung aus `ModelEvaluation` mitbenutzt. Mitbenutzt: Jede Änderung dieses Slice an der
Auswertung wirkt auch im Wächter, die Fälle von slice-391 laufen mit, und ein roter ist eine Plan-Änderung. Nicht
mitbenutzt: Dieser Slice gleicht `MutationConditionReader` im selben Diff an, mit einem Fall je geänderter Zelle durch
`RightsChangeGuard.check`. Betroffen sind die neuen Quellen `principal.*`: Im Vergleich sind sie offen (`SPEC-386` Nr. 4
a)), nicht gelesen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine weiteren Operatoren oder Typen im Ausdruck —
  [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Kein weiterer Bezeichnerraum für Regelpakete — nur die Quellen, die `SPEC-460` Nr. 3 b) nennt, werden lesbar; ein
  Bezeichner eines Regelpakets folgt weiter seiner Form.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `blf-model`: Der Parser liest die drei Quellen nach `SPEC-460` Nr. 3 b); ein Fall in `blf-model-tests` je Quelle
      und ein Gegenfall, dass ein anderer Bezeichner mit Großbuchstaben weiter abgewiesen wird.
- [ ] `blf-policy`: je Quelle ein Prüffall mit `ALLOW` und `DENY` über `checkCandidate` zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); `systemRoles` eines Principals wirken
      auf eine Bedingung; die Proben P77, P80, P81 aus slice-343 §3 werden rot.
- [ ] Installation: Ein Modell der Installation mit `principal.systemRoles` wird nach `SPEC-384` Nr. 8 abgewiesen, ein
      Fall zu [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); jedes Glied
      einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `blf/domain/blf-model/src/main/` (`RulePackage.kt`) | update | Quellen im Parser |
| `blf/testing/blf-model-tests/src/test/` | update | Fälle zum Parser |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelEvaluation`) | update, falls nötig | Quellen und Prüfung der Installation |
| `blf/core/blf-policy/src/test/` | update | Prüffälle |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Die Untergrenzen von `blf-model` und `blf-policy` gelten weiter; wer Code ändert, bringt die Fälle mit
  (`wave-011-testabdeckung` §5).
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
[slice-377](../in-progress/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md) liegt in `done/` (der Strang in
`blf-policy` läuft nacheinander: slice-365, slice-375, slice-377, dieser). Kein Slice, der `blf-model` oder
`blf-policy` ändert, liegt in `in-progress/` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Änderung am Parser berührt die Form der Bezeichner in
  Regelpaketen; dann trennt der Planner den Teil von `blf-model` ab.
- `in-progress` → `open` (blockiert): Die Form der Quellen verlangt eine Entscheidung über `SPEC-460` Nr. 3 b) hinaus.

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

- Der Parser liest jedes Regelpaket; eine Änderung an `IDENTIFIER` kann Pakete annehmen, die heute abgewiesen werden.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-model`,
`blf-model-tests` und `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.
