# Slice slice-320: Testabdeckung als Gate festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md). Keine Anforderung des Lastenhefts:
Die Abdeckung ist ein Werkzeug der Entwicklung, keine Zusage an den Auftraggeber.

**Berührte Spec-Stellen:** `specification.md` §7 (Festlegungen der Harness-Werkzeuge) · `specification.md` §3
(Defaults und Konstanten).

**Verantwortlich:** Claude (Zweig `slice-320`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make gates` misst die Abdeckung der Kotlin-Hauptquellen durch die Tests in `make test` und bricht unter
einer festgelegten Schwelle.

Heute führt weder die Spezifikation noch der Build ein Werkzeug oder eine Schwelle für die Abdeckung von Zeilen oder
Zweigen. „Abdeckung“ meint dort die Matrix Anforderung → Szenario und die Abdeckung des Bedrohungsmodells.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Anforderung im Lastenheft — die Abdeckung bleibt Werkzeug der Entwicklung, ihre Werte schärft eine ADR ohne
  Change Request (Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Spezifikation, „Obligatorisch“).
- Kein Mutationstest — seine Laufzeit darf die Entwicklung nicht bremsen; ob und wann ein Mutationssensor außerhalb
  von `make gates` läuft, entscheidet der Operator als eigenen Vorgang. Die ADR führt ihn allein als verglichene
  Alternative.
- Keine Abdeckung der Durchstiche (`src/durchstich`) — sie laufen mit Testumgebung außerhalb von `make gates`
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); die SPEC nennt diese Grenze.
- Kein Nachziehen fehlender Tests in Bestandsmodulen — liegt ein Modul unter der Schwelle, nennt die Spezifikation
  den Anfangswert oder die Ausnahme mit Grund; das Schließen der Lücke ist Arbeit der Slices des Moduls.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine ADR wählt Werkzeug, Messgröße (Zeilen, Zweige) und Messort und vergleicht mindestens drei Alternativen,
      darunter Kover, JaCoCo und Mutationstest; sie nennt die Fitness Function, die gemessene Laufzeit von `make test`
      mit und ohne Messung und den Re-Evaluierungs-Trigger.
- [ ] `specification.md` §7 und §3 führen mit neuen `SPEC-<NNN>` Werkzeug, Messgegenstand, Schwellwerte,
      Ausnahmen mit Ort und Form, Berichtsformat und Exit-Codes sowie die Behandlung übernommener Stempel und der
      JDK-Matrix; die ADR schärft sie in `Schärft:`.
- [ ] Das Gate steht in `make gates` mit Pin und Prüfsumme des Werkzeugs, Zeile in `harness/README.md` §Sensors und
      einem Fall, der unter der Schwelle rot wird.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind in der Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` und ADR-Index | neu / update | Wahl von Werkzeug, Messgröße und Messort |
| `spec/specification.md` §3, §7 und Historie | update | Festlegungen und Schwellwerte als `SPEC-<NNN>` |
| `gradle/libs.versions.toml`, `gradle/verification-metadata.xml`, Build-Konfiguration | update | Werkzeug gepinnt und ohne Netz lauffähig ([ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)) |
| `repo.mk`, `harness/README.md` §Sensors, `harness/sensors/` | neu / update | Target in `make gates`, Bindung und Grenze des Gates |
| Fall des Gates | neu | Ein Messstand unter der Schwelle ergibt den Bruch, einer auf der Schwelle besteht |

Vorab zu klären, und deshalb Gegenstand der ADR:

- **Stempel** ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)): Eine übernommene Einheit läuft
  nicht und liefert keine Messdaten. Entweder liegen die Messdaten beim Stempel, oder das Gate misst allein gelaufene
  Einheiten und nennt das als Grenze.
- **JDK-Matrix:** Je Modul laufen mehrere Test-Tasks; festzulegen ist, welcher misst und ob Ergebnisse
  zusammengeführt werden.
- **Lizenz und Herkunft:** Das Werkzeug kommt mit Version, Repository und geprüfter Signatur in den Plan, bevor die
  Prüfsumme committet wird (`AGENTS.md` §3.1).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator priorisiert den Slice; kein anderer Slice hält `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Messung mit Stempeln verlangt eine Änderung des
  Stempelformats; dann trägt ein eigener vorgelagerter Slice diese Änderung.
- `in-progress` → `open` (blockiert): Kein Werkzeug ist mit geprüfter Herkunft ohne Netz lauffähig.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die ADR ist angenommen, `make gates` bricht im Fall unter der Schwelle und ist auf dem Hauptzweig grün, und die
Closure-Notiz verankert den Review.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Messung verlängert `make test` spürbar oder hebt die Übernahme der Stempel faktisch auf; die ADR nennt die
  gemessene Laufzeit mit und ohne Messung.
- Ein Anfangswert unter dem Bestand wirkt nicht; einer darüber bricht Bestandsmodule ohne eigenen Slice.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Der Slice berührt allein Build, Gate-Kette und Spezifikation; das Repo
führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.
