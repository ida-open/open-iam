# Slice slice-203: Stempel für `make contract-test` (Läufe des Testkits nicht bei jedem `make gates` wiederholen)

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** `SPEC-513` · `SPEC-081` · `SPEC-299` · `SPEC-024`

**Verantwortlich:** open-iam-w1 (Zweig slice-203)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Dringend, Operator-Anforderung (2026-12-04).** `make gates` dauert etwa 5,5 bis 6 Minuten, vor 24 Stunden waren es
etwa 40 Sekunden. Der Operator: „wir wollten Stempel einsetzen, wir stehen am Anfang“.

**Anlass aus dem Repo:** `make test` fährt stempelbar
([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `stempel/test-*`). Das Gate `contract-test`
(`tools/repo/contract-test.sh`, das `tools/repo/gradle.sh contract` ruft)
fährt dagegen `:blf-testing:test :open-iam-testing:test` ohne Stempel: die vollen Testprojekte (mehr als 1800 Tests
einschließlich der Verletzungstests, rund 409 Contract-Fälle) bei **jedem** `make gates` noch einmal, nur um
`build/reports/contract-test/<modul>/` zu schreiben (gemessen 4 min 44 s bis 4 min 54 s).

**Ziel:** `make gates` wiederholt die Läufe von `blf-testing` und `open-iam-testing` für `contract-test` nicht mehr,
solange ihr Eingang gleich ist: der Bericht je Modul stammt aus einem Stempel oder gespeicherten Ergebnis mit
Herkunft, oder die Prüfeinheit „contract-test je Modul“ ist eine eigene Stempel-Einheit mit dem Hash ihrer Eingänge
wie die übrigen Einheiten — ohne die Zusage zu schwächen (kein Gate gelockert, `AGENTS.md` §3.6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Senkung von Schwelle, Fallzahl oder Verletzungsprobe des Gates — das wäre eine Lockerung nach `AGENTS.md` §3.6
  und braucht eine eigene ADR; übernommen wird ein Ergebnis mit gleichem Eingang, nicht weniger geprüft.
- Die Beschleunigung anderer Gates oder von `make test` — der Operator-Anlass nennt `contract-test` als den Posten;
  was die Messung in Punkt 3 sonst auffällt, bekommt je Befund einen eigenen Slice in `open/`.
- Die Fälle selbst und ihre Ports (`slice-195`, `slice-197` bis `slice-202`) — der Slice ändert, wann sie fahren,
  nicht, was sie prüfen.
- Ein Volllauf zu festen Zeitpunkten oder zum Release —
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) schließt ihn aus; die rotierende Stichprobe
  bleibt deren Mittel.

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Architect-Entscheid: Wie die Einheit „contract-test je Modul“ gestempelt wird (eigene Stempel-Einheit mit Hash der
      Eingänge, oder Bericht aus dem Stempel von `make test` rekonstruiert, wenn `ContractGateTest` den Bericht
      schreibt und derselbe Lauf Test und Bericht liefert), steht in der Spezifikation (`SPEC-513`, `SPEC-081`) oder in
      einer Folge-ADR `Proposed`, die [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) mit
      `Schärft:` ergänzt oder in den genannten Stellen mit `Supersedes:` ablöst; der Architect entscheidet, ob
      `SPEC-513` und `SPEC-081` genügen. Der Entscheid nennt Eingang des Hashes, Selbstprobe und Stichprobenrotation
      der Einheit
      ([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
- [ ] Umsetzung in `tools/repo/` und `tools/repo/gradle.sh` nach dem Entscheid: ein `make gates` bei unverändertem
      Eingang fährt `blf-testing` und `open-iam-testing` nicht und schreibt `build/reports/contract-test/` mit
      Herkunft des Stempels; jeder Fall `FAIL` oder `ERROR` und jede geänderte Eingabe fährt den Lauf voll. Belegt durch
      `make contract-test-probe` (Zweige des Stempels) und eine Mutationsprobe des Stempels (Eingang geändert,
      Stempel von Hand verändert, Stempel ohne `PASS`; `AGENTS.md` §3.8)
      ([LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)).
- [ ] Messung vorher und nachher von `make gates` und `contract-test` steht in der Closure-Notiz (Dauer, Lauf mit und
      ohne Stempeltreffer); die Target-Zeile in `harness/README.md` §Sensors nennt keine Zahl (`AGENTS.md` §4) und
      wird im selben Commit nachgezogen; Doku in `docs/developer/bauen-und-testen.md`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: `docs/developer/bauen-und-testen.md` und die Zeile von `make contract-test` in `harness/README.md`
      §Sensors (Bindung, ohne Zahl).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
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
| `spec/specification.md` oder eine Folge-ADR unter `docs/plan/adr/` | update / neu | Entscheid des Architect (Punkt 1): Einheit „contract-test je Modul“, Eingang des Hashes, Selbstprobe, Rotation; `SPEC-513`, `SPEC-081` |
| `tools/repo/contract-test.sh`, `tools/repo/gradle.sh` | update | Stempel der Einheit lesen und schreiben, Bericht aus dem Stempel rekonstruieren oder den Lauf voll fahren; Herkunft im Bericht |
| `tools/repo/stempel.sh`, `stempel/` | update | Einheit „contract-test“ je Modul; `stempel/` schreibt allein der Lauf (`AGENTS.md` §3.8) |
| `blf-testing`, `open-iam-testing` (`ContractGateTest`) | update, falls der Entscheid es verlangt | derselbe Lauf liefert Test und Bericht |
| `tools/repo/contract-test-probe.sh` | update | Zweige des Stempels: Treffer, Eingang geändert, Stempel ohne `PASS`, Stempel von Hand verändert — [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Beschreibung und Zeile von `make contract-test` (Bindung, ohne Zahl), im selben Commit (`AGENTS.md` §4) |

Welche Dateien der Eingang des Hashes umfasst, bestimmt der Entscheid; die Liste ist der Kandidatenraum.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): sofort, sobald der Mensch ihn priorisiert (Operator-Anforderung, dringend); kein
anderer Slice, der Dateien in `tools/repo/` zu `contract-test`, Stempel oder `gradle.sh` ändert, liegt in
`in-progress/`. Der Slice geht `slice-147` voraus und läuft parallel zu allem, das diese Dateien nicht berührt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Entscheid verlangt einen Umbau von `make test` oder der
  Stempel-Einheiten insgesamt; der Slice teilt sich dann nach Liefer-Punkt.
- `in-progress` → `open` (blockiert — Carveout?): Der Operator entscheidet zu einer Lockerung nach `AGENTS.md` §3.6, die
  eine ADR vor der Umsetzung braucht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Messung vorher und nachher steht in der
Closure-Notiz, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Hash der Eingänge deckt eine Quelle nicht, die den Bericht ändert (etwa `blf-api` oder die Fälle der Ports), und
  ein Stempel übernimmt einen Bericht für einen roten Stand — **Ausgang:** bei Closure; die Mutationsprobe des Stempels
  nennt die Eingänge, die sie ändert.
- Die Stempel-Einheit schwächt die Zusage von `contract-test` (Verletzungstests werden nicht mehr
  gefahren) — **Ausgang:** bei Closure; die Stichprobenrotation von
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) fährt sie weiter.
- Ein Entscheid, der die Doppelnutzung mit `make test` wählt, ändert den Stempel der Test-Tasks beider Module für
  alle Läufe — **Ausgang:** bei Closure.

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
- **Messung:** offen bis zur Closure (Dauer `make gates` und `contract-test`, vorher und nachher).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer, der die Stempel von
`contract-test` nennt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
