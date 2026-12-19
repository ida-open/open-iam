# Slice slice-377: Wege, Aufwand und Ansatz eines Schritts der Relationsauswertung angleichen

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
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-385` Nr. 6, Nr. 8 c) und Nr. 9 · `SPEC-387` Nr. 9 b) (4).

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
Den Aufwand legt `SPEC-385` Nr. 6 fest (slice-558 §3, F36 und F37): Er zählt jede Beziehung, die die Auswertung
liest und gegen einen Schritt hält, im Durchlauf ohne die ruhenden (Nr. 9) auch die übersprungene ruhende (V05 wird
rot), und bei `NEW` je Verbot mit `path` jede vorgeschlagene Beziehung der Anfrage einmal, auch eine, mit der die
Kette nicht beginnen kann. Das Buchen jeder vorgeschlagenen Beziehung (V06) ist damit das Soll; rot werden muss das
Buchen allein der Art eines möglichen Anfangs, wie es der Code tut. Dazu liest der Ansatz eines Schritts
(`path[i].relation` einer Regel) im Modellbericht nach `SPEC-387` Nr. 9 b) (4) den Typ am Beginn, die Schritte davor und
`direction` des eigenen Schritts, nicht `repeat` und kein anderes Feld (slice-558 §3, F42; Abweichung und Festlegung
in [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) §1). Der Slice gleicht Code und
Fälle in `blf-policy` an.

**Übernimmt:** [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) — Zusammenlegung vom
2026-12-19 bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md)): Beide ändern `ModelRelations`, den
Weg einer Regel; zusammen berühren sie sieben Dateien in `blf-policy` (Messung in §3).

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
Die Angleichung des Anfangs ändert genau die Menge, die V06 zählt; deshalb gehen beide in einen Diff.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an der Tiefe auf dem kürzesten Weg und ihrer Schranke — slice-330 belegt sie (`SPEC-385` Nr. 5).
- Keine Änderung an der Bedeutung ruhender Beziehungen (Nr. 9) — allein ihr Aufwand nach Nr. 6 ist Gegenstand.
- Keine Änderung an Lastenheft und Spezifikation — `SPEC-385` Nr. 6 und Nr. 8 c) sind festgelegt.
- Keine Relationsfrage ohne Ziel —
  [slice-375](../in-progress/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md),
  der den Gegenstand von
  [slice-378](../done/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md) übernommen hat.
- Keine Fälle für Nachbarfelder anderer Einträge oder Felder — die belegt
  [slice-433](../done/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md); der Schritt selbst ist
  dort Ausnahme 2, die Schritte dahinter sind dort Nachbarn und bleiben es.
- Keine Änderung der Reihenfolge der Prüfungen nach `SPEC-387` Nr. 10 c) — sie hängt nicht am Ansatz.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Anfang der Kette: Fälle in `ModelPathDecisionTest` je Zelle der Matrix zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
      nach `SPEC-385` Nr. 8 c), mit `ALLOW` und `DENY`; die Probe aus slice-330 §6 entscheidet nach Nr. 8 c). Der Code
      folgt.
- [ ] Aufwand: Fälle an der Grenze des Aufwands je Zelle nach `SPEC-385` Nr. 6; V05 und die Mutation „Buchen allein
      der Art eines möglichen Anfangs“ sind rot, jedes Glied der
      geänderten Bedingungen ist einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Ansatz eines Schritts: Hauptcode (`ModelRelations`) und Fälle stimmen mit `SPEC-387` Nr. 9 b) (4) überein; je
      Feld des eigenen Schritts (`direction`, `repeat`, unbekanntes Feld) belegt ein Fall, ob der Ansatz es liest: ein
      Fall mit Wert am Ansatz und Verstoß am Feld; jede Mutation „der Ansatz hängt vom Feld ab“ bzw. „der Ansatz hängt
      nicht vom Feld ab“ wird in einem eigenen Arbeitsbaum rot gesehen. Die Fälle gehören in die Zellen R16 und R19 der
      Matrix von slice-433.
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
| `spec/specification.md` (`SPEC-385` Nr. 6 und Nr. 8 c)) | read | Constraint; festgelegt in slice-558 (F36, F37) |
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (4)) | read | Constraint; festgelegt in slice-558 (F42) |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelPath.kt` | update | Anfang der Kette und Aufwand |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelRelations.kt` | update | Anfang der Kette, Aufwand; der Ansatz liest `direction`, nicht den ganzen Schritt |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelPackageReader.kt` | update | Lesen des Schritts, soweit der Ansatz es verlangt |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelPathDecisionTest.kt` | update | Fälle je Zelle der Matrix zu Anfang und Aufwand |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelRuleReadingTest.kt`, `ModelReadings.kt`, `ModelNeighbors.kt` (dasselbe Paket) | update | Fälle für `direction`, `repeat` und ein unbekanntes Feld des eigenen Schritts; in `ModelNeighbors` der Nachbar im selben Schritt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: §3 trägt die Matrix mit der Erwartung je Zelle und ihrer Spec-Stelle, dazu je Feld des eigenen
  Schritts Fall und Mutation nach `SPEC-387` Nr. 9 b) (4), und die Satztabelle der Stellen im Kopf.
- Umfang der Zusammenlegung (2026-12-19): sieben Dateien, 38 Fälle im Bestand; gemessen mit

  ```bash
  git ls-files blf/core/blf-policy | grep -cE '/(ModelPackageReader|ModelPath|ModelRelations)\.kt$|/(ModelNeighbors|ModelPathDecisionTest|ModelReadings|ModelRuleReadingTest)\.kt$'
  ```
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planänderung 2026-12-19** (Planner): Die Festlegung aus slice-558 (F36, F37) ist eingearbeitet; der Liefer-Punkt
  „Festlegung“ entfällt. V06 bucht jede vorgeschlagene Beziehung und ist damit das Soll; rot wird die Mutation, die
  allein die Art eines möglichen Anfangs bucht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-375](../in-progress/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md)
liegt in `done/`; der
Strang in `blf-policy` läuft nacheinander. Kein Slice,
der `blf-policy` ändert, liegt in `in-progress/` (Ort: die Pläne in `in-progress/`).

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
- `SPEC-387` Nr. 9 b) (4) ändert den Code von `ModelRelations`; dann ändern sich die Stempel der Einheit `blf-policy`
  und jeder Einheit, die sie im Klassenpfad nennt (aus
  [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) §6).
- Die Angleichung des Ansatzes berührt die Reihenfolge der Verstöße eines Schritts nach `SPEC-387` Nr. 10 c); dann
  prüft der Slice die Erwartung der Fälle von slice-433 an R16 und R19 gegen die neue Ordnung (aus
  [slice-452](../done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) §6).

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
