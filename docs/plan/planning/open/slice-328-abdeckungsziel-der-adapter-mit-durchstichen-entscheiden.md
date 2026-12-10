# Slice slice-328: Abdeckungsziel der Adapter mit Durchstichen entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und Nr. 9 ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** `SPEC-537` Anm. 8 · `SPEC-538` · `SPEC-539` · die `SPEC-<NNN>` des Messlaufs aus slice-327.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect entscheidet mit einer Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9, wie
`blf-persistence-postgresql`, `blf-archive-postgresql` und `referenzanwendung` das Ziel nach `SPEC-538` erreichen, und
die Spezifikation trägt die Entscheidung. Grundlage ist der Bericht aus
[slice-327](../in-progress/slice-327-abdeckung-durch-die-durchstiche-messen.md): Was die Durchstiche schon decken,
bekommt keinen zweiten Fall ohne Testumgebung nur für die Prozentzahl.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle und kein Umbau des Gates in diesem Slice — er liefert die Entscheidung und ihre Spezifikation; den Bau
  tragen [slice-338](slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md) bis
  [slice-341](slice-341-archiv-und-referenzanwendung-abdecken.md), soweit die Entscheidung Fälle verlangt, sonst ein
  eigener Slice für den Umbau des Gates.
- Keine Änderung an [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) oder
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) — beide sind `Accepted`; die
  Entscheidung ist eine Folge-ADR mit `Supersedes` oder einer Schärfung, `AGENTS.md` §3.5.
- Keine Senkung des Ziels für die übrigen Module — sie liegt außerhalb der Frage dieser ADR.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Folge-ADR zu [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9 ist
      `Accepted` und vergleicht mindestens drei Wege mit gemessenem Beleg aus dem Bericht von slice-327: etwa (a) Fälle
      ohne Testumgebung bis zum Ziel, (b) die Messung der Durchstiche geht mit eigenem Nachweis in die Untergrenze ein,
      (c) für die drei Adapter gilt das Ziel auf dem Bericht der Durchstiche, das Gate hält die Sperrklinke. Sie nennt,
      wo die 80 % dieser drei Module gemessen werden, und eine Fitness Function.
- [ ] Die Spezifikation trägt die Entscheidung in `SPEC-537` bis `SPEC-539` oder der `SPEC-<NNN>` des Messlaufs, mit
      Zeile in der Historie; der ADR-Index nennt die neue ADR.
- [ ] Der Schnitt von slice-338 bis slice-341 ist gegen die Entscheidung geprüft: Jeder Plan nennt, wo seine Fälle
      liegen und woran sein Ziel gemessen wird, oder geht mit `Gegenstand:` nach `done/`.
- [ ] `make gates` grün.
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
| `docs/plan/adr/` (neue ADR, Index) | neu | Folge-ADR zu [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9; Rolle: Architect |
| `spec/specification.md` | update | Festlegung der Entscheidung, Historie |
| `docs/plan/planning/open/` (slice-338 bis slice-341) | update | Schnitt an die Entscheidung angleichen (Planner) |

- Der Architect liest den Bericht aus slice-327 und die Grenze aus
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) „Negativ, akzeptiert: Für die
  drei Adapter mit Durchstichen …“; er misst den Bestand, bevor er das Gate ändert.
- Eine Messung der Durchstiche im Gate verlangt eine Antwort auf
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (Testumgebung außerhalb von
  `make gates`) und [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel je Prüfeinheit); die ADR
  nennt beides.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-327 liegt in `done/`; kein anderer Slice dieser Welle hält `in-progress/`. Der
Bericht aus slice-327 liegt mit Commit vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung braucht eine zweite Frage, die eine eigene
  ADR trägt; dann wird der Slice geteilt.
- `in-progress` → `open` (blockiert): Der Bericht aus slice-327 trägt eine der verglichenen Optionen nicht, weil ein
  Durchstich rot ist oder ein Modul nicht misst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Folge-ADR ist `Accepted`, die Spezifikation trägt sie, `make gates` ist grün, und die Pläne von slice-338 bis
slice-341 sind angeglichen.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Entscheidung kehrt [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) um und macht
  `make gates` von Docker abhängig.
- Die drei Adapter bleiben unter dem Ziel, weil ihr Code nur gegen die Testumgebung läuft und kein Weg ihn im Gate
  misst.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt ADR, Spezifikation und
Pläne.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — die ADR entscheidet vor dem Gate;
`BEO-ALL/verhalten-erst-im-ganzen-weg` — die Adapter zeigen ihr Verhalten erst mit Testumgebung;
`BEO-ALL/umsetzung-vor-der-abloesenden-adr` — der Bau der Adapter-Slices folgt der angenommenen ADR, nicht umgekehrt.

Alle berührten Sub-Areas GF.
