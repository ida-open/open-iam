# Slice slice-377: Wege und Aufwand der Relationsauswertung angleichen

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

**Berührte Spec-Stellen:** `SPEC-385` Nr. 6, Nr. 8 c) und Nr. 9.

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

**Ziel:** Bei `NEW` beginnt die Kette nach `SPEC-385` Nr. 8 c) mit jeder vorgeschlagenen Beziehung, die einen Anfang
der Kette bildet. Ist der erste Schritt `ZERO_OR_MORE`, ist das auch eine Beziehung der Art des nächsten Schritts.
Zuerst legt ein **Architect-Durchgang** in Nr. 6 fest, wie der Aufwand zählt: eine ruhende Beziehung, die der
Durchlauf ohne die ruhenden (Nr. 9) liest und überspringt, und eine vorgeschlagene Beziehung, die nicht Anfang der
Kette ist. Danach gleicht der Implementer Code und Fälle in `blf-policy` an.

**Festgelegt** (slice-558 §3, F36 und F37, 2026-12-19): `SPEC-385` Nr. 6 zählt jede Beziehung, die die Auswertung
liest und gegen einen Schritt hält: im Durchlauf ohne die ruhenden die übersprungene ruhende (V05 wird rot) und bei
`NEW` je Verbot mit `path` jede vorgeschlagene Beziehung der Anfrage einmal, auch eine, mit der die Kette nicht
beginnen kann. Damit ist das Buchen jeder vorgeschlagenen Beziehung (V06) das Soll; rot werden muss das Buchen allein
der Art eines möglichen Anfangs, wie es der Code tut.

Herkunft: [slice-330](../done/wave-011-testabdeckung/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md)
§6 (Verifikation
r6, Auflage A-2). Abweichung: Bei `[document_parent ZERO_OR_MORE, document_editor]` und der vorgeschlagenen Beziehung
`document_editor` zur Identität nimmt der Code als Anfang allein vorgeschlagene Beziehungen der Art des ersten Schritts.
Lücken: Der Code bucht die ruhende Beziehung (Mutation V05, die das unterlässt, bleibt grün), und er bucht allein
vorgeschlagene Beziehungen der Art des ersten Schritts (Mutation V06, die jede bucht, bleibt grün).

**Zustandsraum:** Der erste Schritt mit `ONCE`, `ONE_OR_MORE` und `ZERO_OR_MORE`, je mit einer vorgeschlagenen
Beziehung der Art des ersten Schritts, der Art des nächsten Schritts und einer anderen Art. Für den Aufwand die
Beziehung aktiv oder ruhend im Durchlauf mit und ohne die ruhenden, und die vorgeschlagene Beziehung als Anfang oder
nicht. Je Zelle der Aufwand an der Grenze um eins.

**Bündelung:** Abweichung und Lücken liegen in `ModelPath` und `ModelRelations` unter `SPEC-385` Nr. 6 und Nr. 8 c).
Die Angleichung des Anfangs ändert genau die Menge, die V06 zählt; getrennt legte der Architect den Aufwand für eine
Menge fest, die der nächste Slice ändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an der Tiefe auf dem kürzesten Weg und ihrer Schranke — slice-330 belegt sie (`SPEC-385` Nr. 5).
- Keine Änderung an der Bedeutung ruhender Beziehungen (Nr. 9) — allein ihr Aufwand ist offen.
- Keine Relationsfrage ohne Ziel — [slice-378](slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung: Eine Entscheidung des Architects legt in `SPEC-385` Nr. 6 den Aufwand der ruhenden Beziehung im
      Durchlauf ohne sie und der vorgeschlagenen Beziehung, die nicht Anfang ist, fest, mit Zeile in der Historie; eine
      ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit der Stelle in `Schärft:`.
- [ ] Anfang der Kette: Fälle in `ModelPathDecisionTest` je Zelle der Matrix zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
      nach `SPEC-385` Nr. 8 c), mit `ALLOW` und `DENY`; die Probe aus slice-330 §6 entscheidet nach Nr. 8 c). Der Code
      folgt.
- [ ] Aufwand: Fälle an der Grenze des Aufwands je Zelle nach der Festlegung; V05 und V06 sind rot, jedes Glied der
      geänderten Bedingungen ist einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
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
| `spec/specification.md` (`SPEC-385` Nr. 6, Historie) | update | Festlegung des Architects |
| `blf/core/blf-policy/src/main/` (`ModelPath`, `ModelRelations`) | update | Anfang der Kette und Aufwand |
| `blf/core/blf-policy/src/test/` (`ModelPathDecisionTest`) | update | Fälle je Zelle der Matrix |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: §3 trägt die Matrix mit der Erwartung je Zelle und ihrer Spec-Stelle.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält slice-331 nicht `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Aufwand braucht eine Änderung am Durchlauf mit und ohne
  die ruhenden, die über `ModelPath` und `ModelRelations` hinausgeht; dann teilt der Planner nach Stelle im Code.
- `in-progress` → `open` (blockiert): [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md) hält
  `in-progress/` und ändert die Struktur von `path`; dieser Slice wartet auf dessen Closure.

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

- Mehr Anfänge der Kette erweitern, was eine Erlaubnis trifft; ein Fehler dort gewährt ein Recht. Jede Zelle, deren
  Ergebnis sich ändert, braucht deshalb einen `DENY`-Fall.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy` und
`spec/specification.md`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (offen, 1×; Regel in `.claude/agents/` schon verkörpert) — die
Matrix steht vor dem ersten Fall.

Alle berührten Sub-Areas GF.
