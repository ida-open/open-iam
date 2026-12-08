# Slice slice-119: Zuordnung der Teile „für den Bau“ und der sieben Gates zu Wellen in der Roadmap

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene).

**Berührte Spec-Stellen:** `SPEC-088` (geändert: eine Angabe in der Release-Zeile, Spec-Commit nach dem Review);
sonst nur gelesen

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-119`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Jeder Befund der Tabelle „Die übrigen für den Bau, je Teil“ in `done/wave-009-spec-review-results.md`, den
kein Slice trägt, nennt als Träger eine Welle der Roadmap („liest vor dem Bauen“), und die Roadmap führt die sieben
Gates `threat-model-check`, `supply-chain-check`, `dependency-check`, `library-first-e2e`, `release-evidence-check`,
`publication-check` und `api-compatibility-check` im Umfang einer Welle. Heute sagt die Ergebnisnotiz: „Die Zuordnung
steht aus“, und die Zeile von `wave-008-release` nennt keines der Gates; das Makefile führt sie nicht.

Befunde: Nachverifikation `slice-016` V-8 (die Gates), `slice-014` V-6 und `slice-017` V-10 (Zuordnung Teil zu Welle,
soweit ihn kein Slice trägt). Ausgang je Befund: eine Zeile im Abgleich der Closure-Notiz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Befunde, die ein Slice schon trägt (`slice-009`, `slice-018`, `slice-051`, `slice-094` bis `slice-098`,
  `slice-100`, `slice-101`) — ein zweiter Träger wäre doppelter Anspruch; der Abgleich nennt sie und rührt sie nicht an.
- Der Bau der Gates — Gegenstand der Welle, der sie zugeordnet werden; hier ändert sich allein die Roadmap.
- Eine Änderung der Spezifikation über die eine Angabe hinaus, die die Release-Zeile von `SPEC-088` um
  `usability-check` ergänzt (Freigabe des Architects, eigener Spec-Commit nach dem Review, §3 Frage 2) — gelesen, nicht
  geändert.
- Eine neue Prüfung, ob die Spezifikation einen Befund heute noch zeigt — die Zuordnung ist keine Behebung; die Welle,
  die den Befund liest, prüft ihn an ihrem Stand, und eine Prüfung hier gäbe einen Stand, der bis dahin altert.
- Die ungelesenen Teile der Spec-Reviews — Entscheidung des Menschen (E4 der Inventur
  `docs/reviews/2026-12-03-nacharbeit-inventur.md`), nicht dieser Slice.

## 2. Definition of Done

- [x] Abgleich: Eine Tabelle in der Closure-Notiz ordnet jedes MEDIUM der Teile „Gates, Release, Lieferkette“,
      „Persistenz und Restore“, „Threat Model, Sicherheitsfälle, Nachweise“ und „Leistung, Usability, Observability,
      Keycloak-E2E“ einem Slice (mit Zustand) oder einer Welle zu; Befunde, die ein Slice in `done/` behob, sind als
      erledigt markiert.
- [x] Roadmap: Die Zeilen der Wellen, die die Teile bauen, tragen „liest vor dem Bauen“ mit den Kennungen; der Umfang
      der Welle, die die sieben Gates baut, nennt sie; eine Zeile im Drift-Log nennt die Umplanung.
- [x] Nachtrag in `done/wave-009-spec-review-results.md`, Abschnitt „Zuordnung Teil → Welle“: Die Zuordnung steht
      dort oder verweist auf die Roadmap; der Nachtrag sagt datiert, dass „steht aus“ nicht mehr gilt (der alte Satz
      bleibt als Historie stehen).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/planning/in-progress/roadmap.md` | update | Spalte „Wichtigstes“ der Wellen, Drift-Log |
| `docs/plan/planning/done/wave-009-spec-review-results.md` | update | Nachtrag zu „Zuordnung Teil → Welle“ |
| `docs/reviews/<datum>-slice-119-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

### Ist-Stand der Zuordnung

Quelle der Befunde: Berichte zu `slice-014` bis `slice-017` und Nachschau zu `slice-031` (Archiv von
`wave-009-spec-review`), Liste der Teile in der Ergebnisnotiz. Die Roadmap-Zeilen und der Nachtrag der Ergebnisnotiz
sind geschrieben; der Abgleich der Closure-Notiz übernimmt diese Tabelle.

**Die sieben Gates.** Alle in `wave-008-release`: Die Release-Stufe von `SPEC-088` nennt `library-first-e2e`,
`dependency-check` und `release-evidence-check`; `SPEC-065` nennt `publication-check` und `api-compatibility-check`
als Pflichtcheck des Release; `wave-008-release` trägt
[ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md)
(`threat-model-check`), [ADR-0013](../../adr/0013-sbom-und-software-supply-chain-security.md) (`supply-chain-check`)
und [ADR-0042](../../adr/0042-lizenzpruefung-der-images-und-keine-image-veroeffentlichung.md) in ihrem Trigger, und
`slice-069` nennt `api-compatibility-check` dort schon.

| Befund | Gegenstand | Träger | Begründung der Welle |
|---|---|---|---|
| 014 M-1 bis M-10 | Identitäten, Governance | `slice-094` (open) | Slice trägt |
| 015 M-3 | AD: Wortlaut Sollzustand | `wave-006-adapter` | Connector Active Directory |
| 015 M-4, M-5, M-8, M-10 | Drift-Prüfung, Metrik, Klassenwechsel | `wave-005-iam` | `open-iam-provisioning` |
| 015 M-6 | unbekannter Ausgang | `slice-060` (done) | erledigt |
| 015 M-11 | Fremdbestand, SCIM-`members` | `wave-006-adapter` | Connectoren SCIM und AD |
| 031 N-M-1 | `reasonCode` bei zwei Teilen | `slice-065` (done) | erledigt |
| 031 N-M-5 | Rücknahme eines Werts | `slice-034` (done) | erledigt |
| 031 N-M-8 | Bezug der Meldung | `slice-051` (open) | Slice trägt |
| 031 N-M-10 | Anleitung `refint` | `slice-096` (open) | Slice trägt |
| 016 M-1 | Felder der Gate-Berichte | `slice-069` (done), Rest `wave-008-release` | Rest: Berichtsform nach `SPEC-065` |
| 016 M-2, M-8, M-9, M-10 | Lieferkette, Ablage, Neubewertung | `wave-008-release` | `supply-chain-check`, Publikation |
| 016 M-3 | Fixtures der Architekturprüfung | `wave-002-ports`, Nr. 13 `wave-005-iam` | Kern, `blf-policy`; Nr. 13 braucht ein IAM-Modul |
| 016 M-4, M-5 | `e2e-conformance`, Schema des Fixtures | `wave-007-kompositionen` | E2E und Konformität |
| 017 M-1, M-4 | Frist, Signatur fremder Identität | `wave-008-release` | `supply-chain-check` |
| 031 N-M-2 | Felder der Berichte | `slice-069` (done) | erledigt |
| 031 N-M-3, N-M-9 | Ablage der Nachweise, Anker | `slice-098` (open) | Slice trägt |
| 016 M-6, 017 M-11 | Schemadatei auf leerer Datenbank | `wave-003-persistenz` | Schemaableitung, Persistenzadapter |
| 017 M-10 | Restore-Test als Gate | `wave-008-release` | Wiederherstellungsmessung der Zeile |
| 017 M-13 | Abgleich der Verfahren | `wave-003`, `wave-004`, `wave-005` | je Verfahren die Welle, die es baut |
| 017 M-5 | Gegenprobe `threat-model-check` | `wave-008-release` | das Gate |
| 017 M-7, M-16 | Bedrohungsmodell, Prüfpunkte | `slice-018` (open) | Slice trägt |
| 017 M-8, M-14 | Secrets im Audit, REST-Adapter | `wave-007-kompositionen` | Sicherheitsfälle, Referenzanwendung |
| 017 M-9 | Fehlerrate der Lastmessung | `slice-097` (open) | Slice trägt |
| 017 M-12 | `usability-check` | `wave-008-release` | Release-Nachweis nach `SPEC-204` Nr. 1; Annahme, Frage 2 |
| 017 M-15, M-17 | OTLP-Adapter, Keycloak-Runner | `wave-006-adapter` | `blf-observability-otel`, Keycloak-Connector |
| 017 X-1 | Anleitung eigene Policy | `slice-096` (open) | Slice trägt |

**Fragen an den Architect — entschieden am 2026-12-03:**

1. `threat-model-check` steht nach `SPEC-054` im Gate-Lauf (`make gates`), `SPEC-111` nennt die Security-Gates im
   Release. **Entschieden:** `threat-model-check` steht nach `SPEC-054` im Gate-Lauf; gebaut wird es mit
   `wave-008-release` (Trigger [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md)), bis dahin ohne
   das Gate: akzeptiertes Negativ, keine Schwellen-Senkung. Es ist eine Abweichung des Standes vom Ziel, kein
   Widerspruch der Spezifikation mit sich selbst; wer es früher will, braucht einen Slice im Gate-Bau, keine
   Spec-Änderung.
2. `usability-check` (017 M-12) ist keines der sieben Gates. `SPEC-204` Nr. 1 sagt: „Nr. 2 und jeder andere Nachweis
   gelten für jedes Release“; die Spezifikation trägt also die Stufe Release, allein die Release-Zeile von `SPEC-088`
   führt das Target nicht. **Entschieden:** `wave-008-release` als Annahme, der Vermerk in der Zeile bleibt. Die
   Ergänzung der Release-Zeile von `SPEC-088` um `usability-check` ist eine Spec-Zeile mit Freigabe des Architects
   (w1, 2026-12-03); w2 setzt sie als eigenen Spec-Commit nach dieser Einarbeitung, nicht der Planner. Sie ist eine
   Folgeänderung nach dem Review und kein weiterer Liefer-Punkt der DoD.
3. 017 M-13 betrifft eine Tabelle der Spezifikation und vier Wellen. **Entschieden:** kein Spec-Slice vorab; jede Welle
   liest ihren Teil.
4. Die Gates nennen [ADR-0017](../../adr/0017-open-iam-library-first.md),
   [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) und
   [ADR-0064](../../adr/0064-betriebsart-der-genehmigungen.md); der Trigger von `wave-008-release` führt sie nicht.
   **Entschieden:** Trigger unverändert; die Prüfung der ADRs liegt bei `slice-121`
   ([ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) ebenso).
5. 016 M-3 liegt bei `wave-002-ports`, Nr. 13 bei `wave-005-iam`. **Entschieden:** so.

**Beobachtung:** [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md) ist `Proposed`, der Trigger von
`wave-008-release` verlangt `Accepted`; die Welle startet erst mit der Annahme. Die Zuordnung ist davon nicht berührt.

## 4. Trigger

**Start** (`next` → `in-progress`): Kein anderer Slice in `in-progress/` ändert `roadmap.md` (beobachtbar: keine
Roadmap-Zeile in dessen §3), damit der Abgleich nicht gegen eine wechselnde Tabelle läuft.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Ein Gate lässt sich keiner Welle zuordnen, weil die Spezifikation es keiner
  Komponente zuweist — das ist eine Spec-Lücke und ein eigener Slice, keine Entscheidung in der Roadmap.
- `in-progress` → `next` (zu groß): Der Abgleich ergibt mehr als drei Liefer-Punkte je Welle — der Punkt wird
  geteilt, eine Welle je Slice.

## 5. Closure-Trigger

DoD vollständig, Abgleich und Roadmap stimmen überein, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Ein MEDIUM passt zu keiner Welle — **Ausgang:** bei Closure; der Abgleich nennt es mit Begründung und legt einen
  Slice in `open/` an.
- Die Umplanung widerspricht der Reihenfolge der Wellen — **Ausgang:** bei Closure; die Zeile im Drift-Log nennt den
  Grund.
- Beobachtung: `SPEC-090` verlangt einen Bericht für jedes Target der Release-Zeile von `SPEC-088`, auch für
  `usability-check`; `SPEC-204` legt seine Form nicht fest — **Ausgang:** weiter offen, Träger `wave-008-release`
  („liest vor dem Bauen“ in der Roadmap).

## 7. Closure-Notiz

**Ergebnis.** Jeder Befund der Tabelle „Die übrigen für den Bau, je Teil“ der Ergebnisnotiz von
`wave-009-spec-review` hat genau einen Träger: einen Slice oder eine Welle („liest vor dem Bauen“ in der Roadmap).
Die Zeile von `wave-008-release` führt die sieben Gates `threat-model-check`, `supply-chain-check`,
`dependency-check`, `library-first-e2e`, `release-evidence-check`, `publication-check` und `api-compatibility-check`
im Umfang, dazu `usability-check`; das Drift-Log nennt beide Umplanungen. Der Nachtrag der Ergebnisnotiz ist datiert und
verweist auf die Roadmap. Ein Bau ist es nicht: Das Makefile führt keines der Gates, und ob die Spezifikation einen
Befund heute noch zeigt, prüft die Welle, die ihn liest. Geliefert in `6cec9864` (Roadmap), `e18c8c3e` (Nachtrag),
`9220fa87` (Ist-Stand), den Einarbeitungen von Review und Verifikation und dem Spec-Commit `01d65cca`.

**Belege:** [Review](../../../reviews/2026-12-03-slice-119.md) (w3; 0 HIGH, 0 MEDIUM, 5 LOW, 4 INFO),
[Verifikation](../../../reviews/2026-12-03-slice-119-verifikation.md) (w1; 0 HIGH, 0 MEDIUM, 3 LOW, 5 INFO; sie liest
den Spec-Commit `01d65cca` als zweiter Leser ohne Befund: Die Angabe in der Release-Zeile von `SPEC-088` stimmt mit
`SPEC-204` überein). Review F-1 bis F-9 und Verifikation L-1 bis L-3 sind eingearbeitet; die INFO sind Beobachtungen
oder Grenzen ohne Folge außer N-2 (§6). `make docs-check` und `make gates` fuhr der Closure-Lauf, beide grün.

**Abgleich (Stand 2026-12-03; „Welle“ heißt: liest vor dem Bauen, offen bis zu ihrem Bau).**

| Befund | Träger | Zustand |
|---|---|---|
| 014 M-1 bis M-10 | `slice-094` | `open/` |
| 015 M-3, M-11 | `wave-006-adapter` | Welle |
| 015 M-4, M-5, M-8, M-10 | `wave-005-iam` | Welle |
| 015 M-6 | `slice-060` | erledigt (`done/`) |
| 031 N-M-1 | `slice-065` | erledigt (`done/`) |
| 031 N-M-5 | `slice-034` | erledigt (`done/`, Archiv `wave-010-durchstich`) |
| 031 N-M-8 | `slice-051` | `open/` |
| 031 N-M-10, 017 X-1 | `slice-096` | `open/` |
| 016 M-1 | `slice-069` (SPEC-Berichte), Rest `wave-008-release` | erledigt bzw. Welle |
| 016 M-2, M-8, M-9, M-10; 017 M-1, M-4, M-5, M-10, M-12 | `wave-008-release` | Welle |
| 016 M-3 | `wave-002-ports`, Nr. 13 `wave-005-iam` | Welle |
| 016 M-4, M-5; 017 M-8, M-14 | `wave-007-kompositionen` | Welle |
| 031 N-M-2 | `slice-069` | erledigt (`done/`) |
| 031 N-M-3, N-M-9 | `slice-098` | `open/` |
| 016 M-6, 017 M-11 | `wave-003-persistenz` | Welle |
| 017 M-13 | `wave-003-persistenz`, `wave-004-kern`, `wave-005-iam` | Welle, je Verfahren |
| 017 M-7, M-16 | `slice-018` | `open/` |
| 017 M-9 | `slice-097` | `open/` |
| 017 M-15, M-17 | `wave-006-adapter` | Welle |

Entschieden vom Architect (w1) am 2026-12-03 und in §3 festgehalten: `threat-model-check` bleibt in
`wave-008-release` (akzeptiertes Negativ, keine Senkung einer Schwelle); `usability-check` dort als Annahme; kein
Spec-Slice vorab für 017 M-13; Trigger von `wave-008-release` unverändert.

**Lerneintrag (gezählt, nicht verkörpert; kein Feld `liegt in`).**
(a) Ein Nachtrag in einem Zeitdokument verweist auf die lebende Quelle, statt ihren Zustand im Präsens oder die
Zuordnung in Kurzform zu führen; der Nachtrag trug beides und nach der Einarbeitung die Kurzform noch einmal
(Review F-1, Verifikation L-2). (b) Das Drift-Log trägt je Umplanung des Umfangs eine Zeile und keine bloße Zuordnung
(Review F-2, Verifikation L-3). (c) Kommt nach dem Review ein Spec-Commit, zieht der Plan Kopf und Abgrenzung nach
(Verifikation L-1).

**Beobachtungs-Register.** Neu `BEO-ALL/zeitdokument-fuehrt-zustand-der-lebenden-quelle` (Lerneintrag a und b), Beleg
`evidence/slice-119.md`, Stand offen. Beleg `evidence/slice-119.md` in `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`
(Lerneintrag c; die Klasse war schon verkörpert und trat nach dem Spec-Commit erneut auf) und in
`BEO-ALL/spec-commit-nach-dem-review` (die Regel trug: zweiter Leser w1). Ein Zähler ist nicht gesetzt. Erreichte
Schwelle: beide vorhandenen Klassen liegen über 3× und stehen auf `verkörpert`; ob das Wiederauftreten die Regel in
`.claude/commands/implement-slice.md` schärft, entscheidet nicht diese Notiz. Kein neuer Beleg zu
`BEO-ALL/uebergebener-befund-ohne-traeger` und `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt`: Der Slice ist der
Träger dieser Befunde, kein neues Auftreten.

**Folge-Slices.** Keiner neu. Die Zeile von `SPEC-088` setzte w2 als eigenen Spec-Commit (`01d65cca`); die Bauten der
Gates tragen die Wellen. **Carveouts:** keine.

**Validation:** n/a, der Slice ändert Planungsdokumente und eine Angabe der Spezifikation; ein End-Nutzer-Wert, gegen
den sich die Zuordnung prüfen ließe, entsteht erst mit dem Bau der Gates und Teile.

**Risiken aus §6.**

- Ein MEDIUM passt zu keiner Welle: *entfallen*. Alle Befunde der Tabelle haben einen Träger (Verifikation:
  Vollständigkeit, kein Fehlender, keine Doppelung); ein Slice in `open/` entstand nicht.
- Die Umplanung widerspricht der Reihenfolge der Wellen: *entfallen*. Trigger und Reihenfolge der Tabelle sind
  unverändert; das Drift-Log nennt die Gates und `usability-check` mit Grund.
- Berichtsform von `usability-check` (Beobachtung aus Verifikation N-2): *weiter offen*, benannt statt gebaut;
  Trigger: Die Welle `wave-008-release` baut das Gate, Träger ist ihre Zeile in der Roadmap.

**Nicht entschieden in dieser Notiz.** [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md) steht
auf `Proposed`, der Trigger von `wave-008-release` verlangt `Accepted`; das gehört in den Trigger-Audit der Welle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt` und
`BEO-ALL/uebergebener-befund-ohne-traeger` treffen den Gegenstand; der Slice berührt sie nicht.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
