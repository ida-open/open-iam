# Slice slice-070: Rechtezähler im Bericht der Lastmessung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Scope);
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) (Proposed).

**Berührte Spec-Stellen:** `SPEC-203` Nr. 1 · `SPEC-386` Nr. 1 und Nr. 6 (gelesen, nicht geändert)

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-070`)

**Autor:** Claude Code (Planner, Closure von wave-001-geruest-und-gates). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-203` Nr. 1 verlangt im Bericht der Lastmessung für jede Transaktion, die den Rechtezähler erhöht,
Haltezeit und Wartezeit am Rechtezähler (`SPEC-386` Nr. 6) neben Commit-Latenz und Wartezeit am Kettenkopf. Heute
nennt Nr. 1 allein den Kettenkopf als serielle Grenze je Mandant; im Prototyp von `slice-036` band der Rechtezähler
enger (Messbericht §5), und die Grenze je Mandant für rechterelevante Änderungen bliebe auch nach dem Release-Gate
unbelegt (Steering-Loop-Eintrag von `slice-036`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bau des Rechtezählers oder des Release-Gates der Lastmessung — ein anderer Vorgang; der Zähler kommt mit
  `wave-003-persistenz`, das Gate mit `wave-008-release`. Dieser Slice ändert allein die Spezifikation.
- Die Skalierungsmessung nach `SPEC-203` Nr. 2 — sie trägt `slice-049`.
- Eine Mindestzahl rechterelevanter Mutationen im Lastprofil — `SPEC-189` bleibt; erhöht kein Lauf den Zähler, nennt
  der Bericht die Zahl 0 und macht so sichtbar, dass die Grenze nicht gemessen wurde (Entscheidung des Architects).
- Eine Änderung der Zielwerte von [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) — die Messung
  im Prototyp zeigt Abstand Faktor 35 bis 55; eine Zusage ist nicht berührt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `SPEC-203` Nr. 1 nennt den Rechtezähler als zweite serielle Grenze je Mandant für jede Transaktion, die ihn
      erhöht, und
      verlangt im Bericht dessen Haltezeit und Wartezeit; eigener, reviewter Commit an `spec/`.
- [x] `make gates` und `make docs-check` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die nächste Welle-Closure.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-203` Nr. 1) | update | zweite serielle Grenze und ihre Messgrößen im Bericht |

Die Felder des Berichts der Leistungsmessung stehen allein in `SPEC-203` Nr. 1; die Frage nach einem Feldschema der
Gate-Berichte ist hier nicht anwendbar. Gates: `make docs-check` und `make gates` (DoD), beide ohne Code.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): frei; spätestens vor dem Slice, der den Rechtezähler baut, damit seine Messgrößen
mit ihm entstehen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Messgrößen verlangen eine neue Metrik nach der
  Spezifikation der Telemetrie; dann ein eigener Slice dafür.
- `in-progress` → `open` (blockiert): [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) wird durch eine
  Folge-Entscheidung ersetzt, die die Sperre je Mandant ändert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, die Spec-Änderung liegt auf `main`, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Messung legt fest, was die Spezifikation zur Sperre offen lässt (Art der Sperre, Zeilen- oder Advisory-Sperre).
  — **Ausgang:** bei Closure; → `BEO-ALL/messaufbau-legt-offene-entscheidung-fest`.
- Das Lastprofil muss den Zähler nicht erhöhen; die Zahl 0 erfüllt die Zusage, die Grenze bliebe dann ungemessen.
  — **Ausgang:** weiter offen, benannte Grenze; Trigger: Der Rechtezähler kommt in einem späteren Lauf in den
  Zielbereich, dann eine eigene Spec-Änderung; ob ein Lauf mit 0 das Release-Gate besteht, entscheidet das Gate von
  `wave-008-release`.
- Kein Skript erfüllt die Zusage heute (kein Target `performance-test`; `skalierungsmessung` misst `SPEC-203` Nr. 2).
  — **Ausgang:** weiter offen, benannt statt gebaut; Träger `wave-008-release`, der Bau des Rechtezählers in
  `wave-003-persistenz` geht ihr voraus.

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


**Ergebnis.** `SPEC-203` Nr. 1 nennt den Rechtezähler als zweite serielle Grenze je Mandant: Für jede Transaktion, die
ihn erhöht und committet, nennt der Bericht Haltezeit (von der Sperre bis zum Commit) und Wartezeit (von der Anforderung
der Sperre, bis sie erhalten ist) als p50, p95, p99 in Millisekunden und ihre Zahl; eine abgebrochene Transaktion zählt
nicht, ihre Wiederholung ist eine eigene; erhöht kein Lauf den Zähler, steht die Zahl 0, ein Zielwert besteht nicht.
Geliefert in zwei Commits an `spec/specification.md`: `29d52d01` (Erstfassung) und `4cf2e2d4` (Einarbeitung
des Reviews).
Kein Code, kein Lastenheft berührt.

**Belege:** [Review](../../../reviews/2026-12-03-slice-070.md) (w3; 0 HIGH, 2 MEDIUM, 2 LOW, 3 INFO),
[Verifikation](../../../reviews/2026-12-03-slice-070-verifikation.md) (w1; 0 HIGH, 0 MEDIUM, 0 LOW, 4 INFO; sie liest
`4cf2e2d4` als zweiter Leser ohne Befund). `make docs-check` und `make gates` fuhr der Closure-Lauf, beide grün.

**Die zwei MEDIUM des Reviews.**

- F-1 Wartezeit ohne Beginn, Abbruch und Wiederholung ohne Regel: behoben mit `4cf2e2d4`; die Wartezeit beginnt mit der
  Anforderung der Sperre, eine abgebrochene Transaktion zählt nicht, ihre Wiederholung ist eine eigene. Rest: Die Zahl
  der Abbrüche am Zähler nennt der Bericht nicht (Verifikation N-1, ausdrückliche Entscheidung, ohne Folge).
- F-2 „0 trägt“, die Zusage lässt sich ohne Messung der Grenze erfüllen: entschieden, nicht behoben. Der Architect (w1)
  entschied am 2026-12-03: keine Mindestzahl rechterelevanter Mutationen im Lastprofil, `SPEC-189` bleibt; der Beleg
  der Grenze liegt bei `SPEC-203` Nr. 2 a) (getrennter Ausweis des Durchsatzes). Die Entscheidung steht in §1 und als
  Risiko in §6 (Ausgang unten).
- Die zwei LOW (F-3 Population, F-4 Bezug auf `SPEC-081`) und F-6 (Kopf des Plans) sind in Spec und Plan eingearbeitet,
  F-7 (Zeilenrest) ebenso; F-5 ist die benannte Grenze unten.

**Lerneintrag (gezählt, nicht verkörpert; benannte Spec-Lücke geschlossen, Messgrößen der Lastmessung,
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)).**
(a) Eine neue Messgröße der Spezifikation nennt in ihrem ersten Satz Beginn, Ende, Population und die Behandlung eines
abgebrochenen oder wiederholten Versuchs; die Erstfassung nannte das Ende, nicht den Beginn, und schwieg zum Abbruch
(F-1). (b) Eine Zusage, die ein leerer Wert erfüllt, nennt, wo die Grenze dann belegt wird; sonst ist ein grünes Gate
kein Beleg (F-2). Verkörpert ist nichts, deshalb steht kein Feld `liegt in`.

**Beobachtungs-Register.** `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` trifft (Review F-6: der Kopf nannte hinter dem
Diff `SPEC-386` Nr. 1); Beleg `evidence/slice-070.md` angelegt, der Zähler folgt aus den Dateien und ist nicht gesetzt.
Mit dieser Datei liegen drei Belege in der Klasse (`slice-076`, `slice-088`, `slice-070`); die Schwelle ist
erreicht, die Entscheidung über den Weg in die Steering-Loop-Einträge und eine Regel liegt beim Lauf, der sie
auslöst, nicht in dieser Notiz. Zu `BEO-ALL/messaufbau-legt-offene-entscheidung-fest`: kein neuer Beleg (der Slice
misst nichts).

**Folge-Slices.** Keiner: Die Träger stehen als Wellen (§6). **Carveouts:** keine.

**Validation:** n/a, die Änderung ist eine Festlegung der Messberichte; ein End-Nutzer-Wert, gegen den sich das Richtige
prüfen ließe, entsteht erst mit dem Bau der Messung.

**Risiken aus §6.**

- Die Messung legt fest, was die Spezifikation zur Sperre offen lässt: *entfallen*. Der Slice misst nicht; Haltezeit und
  Wartezeit sind über die Anforderung der Sperre und den Commit bestimmt, nicht über ihre Art (Zeilen- oder
  Advisory-Sperre), die Spezifikation lässt die Art deshalb nicht offen, soweit der Bericht sie braucht.
- Das Lastprofil muss den Zähler nicht erhöhen: *weiter offen*, benannte Grenze; Trigger: Der Rechtezähler kommt in
  einem späteren Lauf in den Zielbereich, dann eine eigene Spec-Änderung. Träger `wave-008-release`, das Gate dort
  entscheidet, ob ein Lauf mit der Zahl 0 besteht (Review F-2, Verifikation N-3).
- Kein Skript erfüllt die Zusage heute: *weiter offen*, benannt statt gebaut; Träger `wave-008-release`, der Bau des
  Rechtezählers in `wave-003-persistenz` geht voraus (Review F-5, Verifikation N-2).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/uebergebener-befund-ohne-traeger` (3×) ist der Anlass: Die
benannte Spec-Lücke von `slice-036` hatte keinen Träger. `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` (1×) als
Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
