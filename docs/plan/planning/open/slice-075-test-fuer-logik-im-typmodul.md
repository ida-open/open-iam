# Slice slice-075: Test für Logik im Typmodul

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-013-architekturregeln` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) (Scope);
[ADR-0002](../../adr/0002-code-first-objektmodell.md),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
· Träger der Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative
nach [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Test nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** `SPEC-076` · `SPEC-253` — Träger von `SPEC-076` nach slice-491 (Klasse Test; der Test zu d)
wird zuletzt fertig).

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründung je Punkt.

**Ziel:** Ein Test in `make test` hält, dass ein Typmodul nur Typdeklarationen, Annotationen und reine Datenklassen
enthält: keine Methode mit Rumpf, keinen `init`-Block, keinen Zugriff auf Zustand außerhalb der Klasse
(`SPEC-253` Nr. 1 b)). Heute prüft das kein Gate; `architecture-check` sieht allein Abhängigkeiten und Namen
(`SPEC-076` d)), und bis zu diesem Slice hält das Review die Regel.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Abhängigkeiten und Sperrliste der Typmodule — `architecture-check` hält sie schon.
- Logik in anderen Modulen — `HEX-06` ist eine andere Regel mit eigener Prüfung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein Test über die Quelltexte der Typmodule weist Methoden mit Rumpf, `init`-Blöcke und Zustand außerhalb der
      Klasse ab; je Fall ein Beispiel, rot unter Mutation.
- [ ] Der Test liest Quelltext: Sein Stempel hängt am Quelltext der Typmodule und nicht allein an der Classpath-Hülle
      ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)), oder er läuft ungestempelt; ein Fall
      belegt, dass eine Änderung am Typmodul ihn fahren lässt.
- [ ] Mit dem Test entfällt das „bis dahin das Review“ in `SPEC-076` d) und `SPEC-253` Nr. 1 b) und die Zeile für die
      Logik im Typmodul im Reviewer-Skill; die Zusage von
      [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) („lässt den Build
      fehlschlagen“) ist damit gehalten.
- [ ] Die Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative und
      die Stelle `SPEC-076` d) tragen je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und
      Kriterium nennt und der ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Typmodule (Test im Testkit oder je Typmodul) | neu | Test über Quelltext der Typmodule |
| Stempel der Test-Tasks | update | Eingang des Tests schließt den Quelltext ein |
| `harness/sensors/architecture-check.md` | update | Die Grenze „Logik im Typmodul“ nennt den Test |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Das erste Typmodul mit Inhalt entsteht (`wave-002-ports`), spätestens mit der
Annahme von [ADR-0002](../../adr/0002-code-first-objektmodell.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Test braucht einen Syntaxbaum-Leser außerhalb der gepinnten Werkzeuge; die
  Wahl gehört dann in eine ADR davor.
- `in-progress` → `open` (blockiert): Es gibt noch kein Typmodul mit Inhalt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Test erkennt Logik in einer Form nicht, die das Typmodul erlaubt (etwa ein Ausdruck als
  Eigenschaftsinitialisierer) — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` — dieser Slice ist der Fall zu
einer Zusage, die bisher das Review hält.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
