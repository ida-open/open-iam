# Slice slice-464: Spec-Abdeckungs-Selbsttest als Fixture-Satz stempeln

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) §Re-Evaluierungs-Trigger,
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c), 4 b), 7 und 8.

**Berührte Spec-Stellen:** [`SPEC-513`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 6 Nr. 1 und 3, [`SPEC-545`](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 12 Nr. 5.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make spec-abdeckung-selbsttest` übernimmt einen beobachteten grünen Lauf desselben Fixture-Eingangs und nimmt
an der rotierenden Stichprobe von `make gates` teil.

Am 2026-12-14 dauerte der Selbsttest auf `main`-Commit `565b9e0c4` 59,111 s (Exit 0, 28 Beispiele, 58 Mutationen).
Die Vergleichsläufe von `make gates` mit gültigen Stempeln dauerten 405 s auf `e669bfefb` und 438 s auf
`f0b9bdb7b`. Damit beansprucht der Selbsttest knapp eine Minute gegenüber rund sieben Minuten Vollgate im Vergleich.
Das sind Einzelmessungen auf drei Ständen. Die Rohwerte stehen in `selbsttests.tsv`, `spec-abdeckung-selbsttest.log`
und `gate-stichprobe.tsv` im lokalen Messarchiv unter
`.harness/state/runs/wave-011/worktree-archiv/open-iam-wave-011-trigger/runs/wave-011-trigger/`.

[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) §Re-Evaluierungs-Trigger verlangt
bei einem spürbaren Beitrag des Selbsttests zum Vollgate einen Fixture-Satz nach
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c). Die bestehende Entscheidung deckt
die Bindung, wenn der Satz allein Prüfer und Fixtures liest. Vor der ersten Übernahme erhält der Satz seinen
Eintrag in der Spezifikation. Anm. 12 Nr. 5 beschreibt bis dahin den stempelfreien Lauf.

**Abgrenzung**

- `make e2e-report-selbsttest` ist ein eigener Messwert. Das Target prüft die tatsächliche Target- und Taskliste.
  Ein Stempel dafür hat einen eigenen Entscheidungsgegenstand.
- Das Auswerten von Tags am Bestand, das Einlesen von Integrationsergebnissen sowie die Form und Verlinkung der
  Matrix gehören zu den Werkzeug-Slices in §4. Dieser Slice übernimmt ausschließlich den Lauf an gestellten Bäumen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Spezifikation nennt `fixtures-spec-abdeckung-selbsttest`, seinen vollständigen Eingang und seine Bindung.
      Für den ersten Stempel ist ein frischer `PASS` des Satzes beobachtet. `make stempel-check` prüft den erzeugten
      Stempel als Teil der vorhandenen Einheitenliste. Sensorzeile und Sensor-Beschreibung führen die Bindung im
      selben Commit.
- [ ] Gegenproben an einem festen Stand zeigen je benannter Eingangsklasse einen anderen Hash und erneute Ausführung.
      Eine Änderung an einer unabhängigen Projektquelle lässt den Hash des Satzes gleich. Die Beispiel-Solls,
      Exit-Codes, byte-gleiche Matrix und Fallliste sowie rote Mutationsproben entsprechen weiter Anm. 12 Nr. 5.
- [ ] Ein regulärer Lauf mit passendem Eingang belegt die Übernahme als `PASS` mit Kennung und Hash. Der Satz steht
      im regulären Auswahlplan der rotierenden Stichprobe. Eine gezielte Stichprobe belegt Ausführung trotz gültigen
      Stempels. Schlägt diese fehl, endet das Gate rot und der Lauf entwertet den Stempel. §7 verlinkt die Laufbelege.

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. Belege stehen im jeweiligen
      `evidence/`-Verzeichnis. Die Zahl der Belege ergibt sich aus den Dateien. §7 nennt den Ausgang auch
      dann, wenn keine Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen. Die nächste Welle-Closure prüft sie
      auch für Slices ohne Wellen-Zugehörigkeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | `SPEC-513` Anm. 6 Nr. 1 und 3 führen Kennung und vollständige Eingänge, `SPEC-545` Anm. 12 Nr. 5 die Bindung und den Bezug auf den Satz. |
| `repo.mk` | update | Bestehendes Target über den Fixture-Mechanismus aufrufen und nach `make test` sowie vor `make stempel-check` einordnen. |
| `tools/repo/stempel.sh` | update | Laufskript, Eingänge und etwaige durchgereichte Pin-Werte in der bestehenden Registrierung des Satzes. |
| `tools/repo/spec-abdeckung-selbsttest.sh` | update | Kopf und Bindung beschreiben. Die gestellte Wurzel samt deterministischen Fixture-Eingängen bleibt Grundlage des Laufs. |
| `harness/README.md` §Sensors, `harness/sensors/spec-abdeckung.md` | update | Übernahme, Stichprobe, echte Ausführung und Grenze am bestehenden Target erklären. |
| `stempel/fixtures-spec-abdeckung-selbsttest` | vom Lauf erzeugt | Nur nach beobachtetem `PASS` der Einheit einchecken. |

Das Laufskript liest die Mutationsliste in `tools/repo/spec-abdeckung-selbsttest.sh`, die Sollfälle aus
`tools/repo/spec-abdeckung/beispiele.sh` und den Prüfer `tools/repo/spec-abdeckung.sh`. Der Prüfer liest den
AWK-Erkennungsblock aus `tools/repo/umzugsbilanz.sh` über `SPEC_ABDECKUNG_UMZUGSBILANZ`. Dieselbe Datei wird
so auch bei mutierten Prüferkopien gelesen. Diese vier Dateien und `tools/repo/stempel.sh` gehören in den Eingang.
Der Aufruf der Einheit gehört zum Prüfer. Die wirksame Bindung in `repo.mk` sowie jede weitere gelesene versionierte
Datei der Aufrufbindung, Prüferkonfiguration und Sollformen in der Eingangsliste führen. Aufgelöste Werkzeug-Pins,
die das Laufskript erhält, gehen mit Namen und Wert in den Hash ein. Die übrigen verwendeten Programme gegen
das geprüfte Werkzeuginventar abgleichen.

Die Prüfwurzel mit Lastenheft, Spezifikation, Quelltexten, Herkunft und Vertragsbericht entsteht aus Fixtures. Eine
Probe in einer Wegwerfkopie belegt die Abhängigkeiten über neue Läufe bei Änderungen am Laufskript, Prüfer,
AWK-Erkennungsblock, an der Fixture-Sollform und an der Bindung. Festgelegte Pin-Werte werden, falls vorhanden,
ebenfalls einzeln geprüft. Die Stichprobe wird zusätzlich gezielt mit
`STICHPROBE=fixtures-spec-abdeckung-selbsttest` belegt. Für ihre rote Probe ist ein gültiger, vom Lauf erzeugter
Stempel Voraussetzung. In der Wegwerfkopie einen Fehler bei gleichbleibendem Eingang auslösen und die Entwertung
belegen. Den Stempel nicht von Hand schreiben. Zum belegten Stand die Einzelzeiten für Ausführung und Übernahme
festhalten.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der gemessene Trigger steht in §1. Vor dem Anspruch mit
`git grep -l 'spec-abdeckung\|SPEC-545' -- docs/plan/planning/in-progress/` laufende Überschneidungen prüfen.
Gemeinsame Schreibstelle ist `SPEC-545` Anm. 12 mit
[slice-443](../in-progress/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md),
[slice-432](slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md),
[slice-450](slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) und
[slice-451](slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md). Für
slice-443, slice-432 und slice-451 kommen je nach Plan Prüfer, Laufskript, Beispiele und Sensor-Dokumentation hinzu.
Alle Schreibarbeiten an der gemeinsamen Anmerkung laufen nacheinander. Bei der Priorisierung hat der schon
laufende slice-443 Vorrang. Ein danach zuerst gestarteter Slice mit Überschneidung schließt zuerst. Der nächste
zieht den Plan und den Satz-Eingang vor seinem Start auf den neuen Stand von `main`. Vor der Zusammenführung
den Pfadvergleich gegen `main` wiederholen. Bei einer Änderung an einem Satz-Eingang die Proben darauf erneuern.

**Rückführungen**

- `in-progress` → `next`, wenn der geprüfte Lauf einen Eingang vom echten Projektbestand braucht und sich der
  Fixture-Teil nur durch einen neuen Schnitt isolieren lässt. Beleg in §7 festhalten.
- `in-progress` → `open`, wenn ein neuer tatsächlich gelesener Eingang nach
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) nicht erfasst werden darf
  und eine Entscheidung über den Gate-Vertrag aussteht. Beleg in §7 festhalten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Satz ist auf dem geprüften Stand in `make gates` eingebunden und `make stempel-check` prüft seinen durch
den Lauf erzeugten Stempel. Die Laufbelege zeigen Ausführung, Übernahme und rotierende Stichprobe sowie die
rote Gegenprobe. Unabhängiges Review und Verifikation sind abgeschlossen. §7 trägt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein indirekt gelesener Eingang kann einen passenden Hash trotz veränderter Prüfwirkung ergeben. Die Inventur
  und die Änderungsproben in §3 halten den Ausgang fest.
- Eine falsche Reihenfolge der Targets kann die Auswahl der Stichprobe oder die Stempelprüfung vom Satz trennen.
  Die regulären Vollgate-Belege halten die Reihenfolge fest.
- Beim Commit kann eine vom Lauf erzeugte Stempeldatei fehlen. Vor der Zusammenführung den eingecheckten
  Stempel mit dem belegten Stand abgleichen (Beobachtung in §8).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `harness/conventions.md` führt `ALL` als Sub-Area für das Repo.
Der Harness hat eine Regel für Stempel in `AGENTS.md` und einen eigenständig prüfbaren Abgleich von
Stempelbindung und `SPEC-513`. Die unter `tools/repo/` liegenden Prüfer und der Sensor-Index gehören
zur deklarierten Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Auf dem gemergten Stand am 2026-12-14 ist
[BEO-ALL/commit-loescht-stempel-seiner-einheiten](../observations/BEO-ALL/commit-loescht-stempel-seiner-einheiten/state.md)
mit einem Beleg offen. Betroffen ist die Übernahme des vom Lauf erzeugten Stempels in den Commit.

Alle berührten Sub-Areas sind Greenfield. Die Spec-Straten führen und die Werkzeuge folgen.
