# Slice slice-701: Doku-Weg am Ende eines Agentenlaufs

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle).

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)

**Berührte Spec-Stellen:** `SPEC-054` „Stufen vor dem Release“ — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-701.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Commit, der seit dem letzten grünen `make gates` allein Dokumentation ändert, hält das Ende eines
Agentenlaufs nicht mehr auf, ebenso wenig einer, der seit dem Stand von `main` allein Dokumentation ändert. Beim Push
zählt der geprüfte Inhalt, auch wenn er beim Gate-Lauf noch nicht committet war.

**Herkunft:** Der Operator hat am 2026-12-23 verlangt, dass reine Doku-Änderungen kein `make gates` brauchen, und den
Bau freigegeben. Der Text steht in `SPEC-054`; eine ADR braucht es nicht.

**Ist im Code:** Der Push-Hook hat den Doku-Weg mit dem Stand von `main` auf dem Remote und dem gestempelten HEAD als
Basis. Der Stop-Hook kennt ihn nicht: Jeder neue HEAD mit abweichendem Hash blockiert. Der Nachweis hält den Hash und
den HEAD fest, nicht den geprüften Inhalt; nach einem Code-Commit hinter dem Gate-Lauf gilt deshalb auch ein folgender
Doku-Commit als Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an `tools/harness/working-tree-hash.sh`: Der Hash bleibt der erste Weg beider Hooks.
- Keine Änderung an `repo.mk`: Die Datei ist Eingang jeder gestempelten Einheit, und der Slice braucht sie nicht. Den
  Hilfetext von `make pre-push-probe` zieht `slice-702` nach, der sie ohnehin ändert.
- Keine weitere Dateiart im Doku-Weg: Die Menge steht in `SPEC-054`, und `make gates` liest die übrigen Dateien.
- Kein `make docs-check-host` im Stop-Hook: Nach `SPEC-054` läuft es erst beim Push.
- Kein Stempel für die Dokuprüfung — `slice-702`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Gemeinsame Prüfung:** `tools/repo/doku-weg.sh` trägt `modus_grund` und `basis_versuch`; beide Hooks rufen sie,
      keiner führt eine eigene Fassung. `record-gates.sh` hält den geprüften Inhalt als git-Tree fest.
- [x] **Beide Hooks:** Der Stop-Hook lässt den Doku-Weg zu, der Push-Hook nimmt den geprüften Inhalt als Basis; alle
      Zellen aus §3 sind grün, ihre Mutationen rot.
- [x] **Texte:** Kopfkommentare und die in §3 genannten Stellen beschreiben beide Wege; für einen reinen Doku-Stand
      genügt dort `make docs-check-host`.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in `make pre-push-probe` und wird unter ihrer Mutation rot, in einer Wegwerfkopie
      auf committetem Stand. Das Target ist kein Gate: §7 nennt Exit und Commit des Laufs. Die bestehenden Fälle
      bleiben grün, die in §3 genannten mit dem dort geänderten Stand.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Kein E2E: Keine Datei aus §3 ist Auslöser nach `SPEC-542` Anm. 10 Nr. 7, auch nicht über den Rahmen nach
      `SPEC-513` Anm. 6 Nr. 3. Kommt eine dazu, fährt die Closure alle E2E-Targets auf dem Stand für `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün — offen bis zum Lauf auf `main` nach dem Merge, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/doku-weg.sh` | neu | `modus_grund` und `basis_versuch` aus dem Push-Hook; Basis ist ein Commit oder ein Tree |
| `tools/harness/record-gates.sh` | update | Tree des Arbeitsbaums samt neuer, nicht ignorierter Dateien nach `.harness/state/gates-passed.tree`, über einen eigenen Index; der Index des Aufrufers bleibt unberührt. Der alte Eintrag fällt vorher weg |
| `.claude/hooks/stop-require-gates.sh` | update | Vor dem Blockieren, außer im strengen Modus: Doku-Weg gegen Tree, gestempelten HEAD und `refs/remotes/origin/main`; die Abfrage „kein Nachweis“ folgt danach. Kopfkommentar |
| `.githooks/pre-push` | update | Funktionen aus `doku-weg.sh`; zweite Basis des Doku-Wegs ist der Tree statt des gestempelten HEAD. Dessen Prüfung auf Modus, Symlink und Gitlink im ersten Weg bleibt. Kopfkommentar |
| `tools/repo/pre-push-probe.sh` | update | Zellen unten, für beide Hooks; der Nachweis kommt aus dem echten `record-gates.sh`. Bestehend geändert: 2 (HEAD ist der geprüfte Inhalt) geht durch und bleibt ohne Tree abgewiesen, 28b läuft ohne Tree; 13 und 15 laufen ohne Tree und bleiben abgewiesen, die Meldung nennt den fehlenden Tree; 9a und 25g bleiben durchgelassen, die Meldung nennt den geprüften Inhalt. Die Probe setzt ihre Locale: 27b liest eine englische Meldung von git und war mit deutscher Locale rot |
| `harness/README.md` | update | §Sensors: Zeile `make pre-push-probe`, Absatz zum Push-Hook; §Minimal agent workflow Nr. 6 |
| `AGENTS.md` §6 Nr. 6 und Nr. 8 | update | Reiner Doku-Stand: `make docs-check-host` genügt, auch als Beleg der Erfolgsmeldung |
| `.claude/commands/implement-slice.md` | update | Absatz „Gate-Nachweis + Stop-Hook“ und Schritt 16 |
| `.claude/commands/close-welle.md` | update | Kopf und Schritt 8, allein die Begründung mit dem Stop-Hook; `make gates` bleibt dort eigenes Kriterium |
| `.claude/commands/plan-welle.md` | update | Absatz zum Stop-Hook: Ein reiner Doku-Commit braucht `make docs-check-host` |

**Rangfolge der Basen:**

- **Stop-Hook:** gleicher HEAD oder gleicher Hash ist frei. Sonst genügt eine von dreien: Tree, gestempelter HEAD oder
  `refs/remotes/origin/main`. Der Hook holt nichts aus dem Netz; fehlt der Ref, entfällt diese Basis. Kein Unterschied
  zählt als frei. Verglichen wird HEAD, nicht der Arbeitsbaum. Im strengen Modus gilt allein der Hash.
- **Push-Hook:** gleicher Hash; sonst Stand von `main` auf dem Remote, dann Tree. Der gestempelte HEAD ist keine Basis
  des Doku-Wegs mehr.

**Zustandsraum:** Hook (Stop, Push) × Änderung seit der Basis (Doku, anderes, gemischt, Modus) × Stand beim Gate-Lauf
(committet, nicht committet, vom Lauf geschriebene Stempel) × Tree (liegt, fehlt, unlesbar) × gestempelter HEAD (liegt,
ungültig) × `origin/main` (trägt, trägt nicht, fehlt) × Arbeitsbaum (sauber, geändert) × Modus des Stop-Hooks (üblich,
streng).

Alle Zellen laufen in `make pre-push-probe`. Außer in S12 fehlt `origin/main` oder trägt nicht, sonst wird keine
Mutation der anderen Basen rot. Wo ein Aufbau mehrere Fälle trägt, stehen sie in einer Zeile.

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| S0 | Stop: gleicher HEAD, Lauf mit nicht committetem Code und weitere Änderung danach; neuer HEAD mit dem geprüften Inhalt, auch ohne Tree | frei, je Fall | der Weg über den gleichen HEAD entfällt samt der Basis gestempelter HEAD (allein entfallen ist er gleichwertig, er spart den Hash); der über den gleichen Hash |
| S1, S7 | Stop: Gate-Lauf, danach ein Doku-Commit; derselbe Stand im strengen Modus, über die Datei und über die Variable; streng ohne Nachweis, HEAD gleich `origin/main` (S7c) | frei; streng blockiert, je Fall | der Doku-Weg entfällt; er gilt auch im strengen Modus |
| S2 | Stop: statt Doku je Code, eine Datei unter `stempel/`, eine `.md` unter `.claude/`, eine `compose.yaml` unter `docs/`; allein und mit Doku gemischt | blockiert, je Fall | die Menge umfasst jede `.md`; jede Datei unter `docs/`; eine Doku-Datei genügt |
| S3 | Stop: an einer `.md` unter `docs/` Dateimodus samt Text geändert, Symlink, Gitlink; der Gitlink auch mit `diff.ignoreSubmodules=all`, dort zusätzlich beim Push | blockiert bzw. abgewiesen, je Fall | der Aufruf von `modus_grund` entfällt; `--ignore-submodules=none` entfällt |
| S4, S5, S13 | Stop: Gate-Lauf mit nicht committeter Codeänderung, neuer Codedatei und geschriebenem Stempel; alles committet, dann ein Doku-Commit; danach weiterer Code ohne Commit | frei, vor und nach dem weiteren Code | die Basis Tree entfällt; der Tree entsteht aus HEAD; neue Dateien fehlen im Tree; verglichen wird der Arbeitsbaum statt HEAD |
| S6 | Stop: Gate-Lauf mit nicht committetem Code, danach allein ein Doku-Commit | frei | die Basis gestempelter HEAD entfällt |
| S8 | Stop: Tree fehlt; Tree unlesbar; je mit gültigem und mit unbrauchbarem gestempeltem HEAD | gültiger HEAD: Doku frei, Code blockiert; unbrauchbarer: blockiert, auch bei Doku | ein fehlender Tree gilt als ohne Unterschied; ein Fehler von git gilt als leerer Unterschied |
| S9 | `doku-weg.sh` fehlt, Stand wie S1 | Stop-Hook Exit 2; Push abgewiesen | das Einbinden ist nachgiebig (`source … \|\| true`) |
| S10 | Push nach S4 | durchgelassen; `make docs-check-host` genau einmal gerufen | zweite Basis ist der gestempelte HEAD statt des Trees; der Aufruf entfällt |
| S11 | Push: nach S6, der Code verworfen, der Baum sauber, Tree liegt; nach S1 mit fehlendem und mit unlesbarem Tree | abgewiesen, je Fall; Dokuprüfung nicht gerufen | der gestempelte HEAD zählt immer; er zählt, wenn der Tree fehlt |
| S12a | Stop: Nachweis alt; HEAD gleich `origin/main` mit neuem Code; danach ein Doku-Commit | frei, je Stand | die Basis `origin/main` entfällt; ein leerer Unterschied zählt nicht |
| S12b | Stop: wie S12a nach dem Doku-Commit, ohne jeden Nachweis und mit einer nicht committeten Datei | frei | die Abfrage „kein Nachweis“ steht vor dem Doku-Weg |
| S12d | Stop: seit `origin/main` Code; seit `origin/main` ein Moduswechsel; Code auch ohne jeden Nachweis bei sauberem Baum | blockiert, je Fall | `origin/main` zählt ohne Prüfung der Pfade; ohne Prüfung der Modi; ohne Nachweis genügt der saubere Baum |
| S9b | wie S9, der Stop hat schon einmal blockiert | frei | das Einbinden steht vor dem Schleifen-Schutz |
| S14 | Stop: `diffsha` fehlt, Tree und gestempelter HEAD liegen, `origin/main` fehlt; kein Nachweis, kein `origin/main`, sauberer Baum | blockiert, je Fall | Tree und HEAD zählen ohne Nachweis; ohne Nachweis genügt der saubere Baum |
| S15 | Stop und Push: beim Lauf eine Datei nur im Arbeitsbaum gelöscht oder verschoben, danach genau dieser Stand committet | frei; durchgelassen, `make docs-check-host` genau einmal | ein leerer Unterschied zählt nicht |
| T1, T2 | `record-gates.sh`: Index mit vorgemerkter Änderung, neue ausführbare, gelöschte, ignorierte und doch geführte, verdeckte Datei | Index Byte für Byte gleich; der Tree ist der des späteren Commits | der Tree entsteht im Index des Aufrufers; `assume-unchanged` und `skip-worktree` bleiben in der Kopie |
| T3 | `record-gates.sh`: der Hash scheitert | rot, der alte Tree ist weg | der alte Eintrag bleibt liegen |
| T4 | `record-gates.sh`: offener Merge-Konflikt im Index | grün, der Tree ist der des späteren Commits | das erste `git add` entfällt |
| T5 | `record-gates.sh`: Datei gleicher Größe mit dem Zeitstempel des Index geändert | der Tree trägt den Inhalt der Datei | `cp -p` wird `cp` |

**Gleicher Hash bei geändertem Modus:** Der Hash sieht keinen Dateimodus. Ein Commit, der allein einen Modus ändert,
geht am Laufende wie bisher über den gleichen Hash frei; der Push weist ihn ab (Fall 20). S3 ändert deshalb auch Text.

**Frischer Klon:** Ohne Nachweis entscheidet allein `origin/main`. Ein sauberer Baum ohne Nachweis und ohne
`origin/main` blockiert (S14); bisher ging er frei.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Für einen reinen Doku-Stand genügt `make docs-check-host` | S1, S10 |
| Neuer HEAD gegenüber einer der drei Basen allein mit Doku geändert; eine genügt | S1, S4, S6, S8, S12a; Gegenfall S2 |
| … und kein Dateimodus, Symlink oder Gitlink | S3, S12d |
| Der lokal bekannte Stand von `main`; ohne Nachweis allein dieser | S12a, S12b, S12d |
| Das Doku-Gate läuft erst beim Push | S1 ohne, S10 mit genau einem Aufruf |
| Nicht committete Änderungen hält am Laufende nichts auf; der Push verlangt einen sauberen Arbeitsbaum | S12b, S13; bestehende Fälle 5a und 5b |
| Strenger Modus: Jeder nicht gedeckte Inhalt verlangt einen Lauf | S7 |
| Geprüfter Inhalt ist der Arbeitsbaum des letzten grünen Laufs, auch nicht committet | S4, S5, S10 |
| Liegt er nicht vor, entfällt diese Basis beim Push | S11 |
| HEAD gleich dem geprüften Inhalt genügt beim Push auch bei abweichendem Hash | S15, Fall 2 |
| `make stempel-check` und `make umzugsbilanz` lesen auch Markdown; der Hook ist ein Stolperdraht | Ausnahme: Grenze ohne eigenen Fall; Kopfkommentare |
| DoD Gemeinsame Prüfung / Beide Hooks / Texte | S3, S5, S9 / alle Zellen / Review |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Text von `SPEC-054` zum Doku-Weg, samt den drei Basen
am Laufende und dem strengen Modus, ist gegengelesen und liegt auf `main`. Kein anderer Slice in
`in-progress/` nennt in §3 einen der beiden Hooks, `record-gates.sh` oder `pre-push-probe.sh`. Der Operator hat den Bau
am 2026-12-23 freigegeben.

**Bindung nach außen:** `slice-700` kann daneben laufen; gemeinsam sind `harness/README.md` und `AGENTS.md`, je mit
verschiedenen Stellen. Der Slice hat einen eigenen Merge nach `main` und wartet auf keinen anderen, weil er keinen
Stempel ungültig macht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Push-Hook verlangt mehr als eine andere Basis; sein Teil (S10, S11) geht in
  einen eigenen Slice, der Stop-Hook bleibt hier.
- `in-progress` → `open` (blockiert): Ein Fall lässt sich nach dem Wortlaut von `SPEC-054` nicht entscheiden; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Kein Commit hält den Tree fest; `git gc` kann ihn nach einiger Zeit entfernen. Dann bleiben die übrigen
  Basen (S8, S11), und schlimmstenfalls ist ein Gate-Lauf nötig — **Ausgang:** entfallen. S8 und S11 halten,
  dass ein fehlender oder unlesbarer Tree nichts durchlässt.
- Ein erneuter Lauf von `ai-harness-init` kann den Stop-Hook und `record-gates.sh` durch seine Fassung ersetzen. Dann
  blockiert der Hook wieder bei Doku-Commits; durchgelassen wird dadurch nichts — **Ausgang:** weiter
  offen, im Register als [Werkzeuglauf ersetzt angepasste
  Fassung](../observations/BEO-ALL/werkzeuglauf-ersetzt-angepasste-fassung/observation.md). `make pre-push-probe` würde
  dann an S1 rot; das Target ist kein Gate.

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

**Closure, 2026-12-23.** Ein Commit, der allein Dokumentation ändert, hält das Ende eines Agentenlaufs nicht mehr auf.
Beide Hooks prüfen das mit derselben Funktion.

- **Was hat funktioniert:** Der Schnitt hielt; `repo.mk` und `working-tree-hash.sh` blieben unberührt, kein Stempel
  wurde ungültig. Am echten Arbeitsbaum gab der Stop-Hook den Doku-Commit `4da3f2ec6` nach dem Lauf auf `8898d06d5`
  frei.
- **Was ging anders als geplant:**
  - F-1: Mit `diff.ignoreSubmodules=all` blieb ein neuer Gitlink unsichtbar. Beide Vergleiche setzen die Einstellung
    jetzt selbst (S3).
  - F-2: Der Push wies einen Stand ab, der genau der geprüfte Inhalt war, wenn eine Datei beim Lauf nur im Arbeitsbaum
    gelöscht war. Jetzt geht er durch (S15, Fall 2).
  - V-1: `plan-welle.md` verlangte nach jedem Commit weiter `make gates`; §3 nannte die Datei nicht.
  - V-2: Dass `cp -p` eine im selben Augenblick geänderte Datei erkennbar hält, belegte kein Fall. T5 belegt es.
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-701-doku-weg-am-ende-eines-agentenlaufs-review.md): 2
  LOW, behoben mit `a2951fc47`. [Verifikation](../../../reviews/2026-12-23-slice-701-verifikation.md): 2 LOW,
  behoben mit
  `d39b3b48f`; O-1 ist der Gate-Lauf auf dem Endstand.
- **Läufe:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make gates`, ohne Stichprobe; jeder Stempel übernommen | `8898d06d5` | 0 |
  | Mutationen aus §3, jede rot; die zu T5 | `a2951fc47`; `d39b3b48f` | 1 je Mutation |
  | `make pre-push-probe` nach dem Merge von `main` (`b4cd342a8`) | `cecffa888` | 0 |
  | `make pre-push-probe` bei der Closure, 211 Prüfungen | `17e4778be` | 0 |
  | Prüfung von `make stempel-check` (`tools/repo/stempel.sh check`): keine Einheit ohne gültigen Stempel | `17e4778be` | 0 |

  Kein E2E ist geschuldet: Der Diff enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

  **Ausstehend:** `make gates` auf `main` (§2, §5). Seit `8898d06d5` änderten sich beide Hooks, `doku-weg.sh`, die Probe
  und `plan-welle.md`. Der Lauf erfolgt nach dem Merge und vor dem Push.
- **Lerneintrag, neuer Sensor:** Seit slice-082 (2026-12-02) brauchte ein reiner Doku-Stand beim Push kein `make gates`.
  Der Stop-Hook kannte die Regel nicht und verlangte den Lauf weiter; niemand hielt beide Hooks gegeneinander. Jetzt
  steht die Regel einmal in `tools/repo/doku-weg.sh`, und `make pre-push-probe` fährt beide Hooks mit dem Nachweis aus
  dem echten `record-gates.sh`. Eine neue Ausnahme an einem der Hooks bekommt dort ihren Fall für beide.
- **Beobachtungs-Register:** neu
  [Regel nur an einem Wächter](../observations/BEO-ALL/regel-gilt-nur-an-einem-von-zwei-waechtern/evidence/slice-701.md)
  und
  [Werkzeuglauf ersetzt angepasste
  Fassung](../observations/BEO-ALL/werkzeuglauf-ersetzt-angepasste-fassung/evidence/slice-701.md); Belege zu
  [Folgestelle nicht benannt](../observations/BEO-ALL/folgestelle-der-zusage-nicht-benannt/evidence/slice-701.md) (V-1)
  und
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-701.md) (V-2).
  Der Stand von
  [Nachweis deckt den Baum](../observations/BEO-ALL/nachweis-deckt-den-baum-nicht-den-commit/state.md) nennt die
  Wirkung dieses Slice.
- **Weitergegebener Teil:** Hilfetext und Kommentar von `make pre-push-probe` in `repo.mk`:
  [slice-702](../in-progress/slice-702-lokale-stempel-fuer-dokupruefung-und-build-werkzeuge.md) §3.
- **Risiken aus §6:** eines entfallen, eines weiter offen; Begründung dort.

Die drei Paarungen prüft die nächste Wellen-Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die beiden Hooks
und den Gate-Nachweis.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (Menge der
Doku-Dateien).

Alle berührten Sub-Areas GF.
