# Slice slice-082: pre-push-Hook für den Hauptzweig

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
(Scope: „blockieren die Übernahme einer Änderung in den Hauptzweig“).

**Berührte Spec-Stellen:** `SPEC-054` (Absatz „Stufen vor dem Release“, Satz „Grenze“).

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-082`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Push auf `refs/heads/main` geht nach `make hooks-install` nur durch, wenn der gepushte Stand HEAD ist,
der Arbeitsbaum sauber ist und sein Inhalt dem Nachweis des letzten grünen `make gates` entspricht; Kein Nachweis,
ein anderer Inhalt oder ein anderer Stand als HEAD weist den Push ab. Heute hält allein der Stop-Hook eines
Agentenlaufs diesen Nachweis, ein Push von Hand nicht
([LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
Ein zweiter Weg erspart den vollen Gate-Lauf, wenn ein Rebase nach einem verlorenen Wettlauf um `main` allein
Dokumentation anderer Läufe dazuholt: Der Hook fährt dann `make docs-check-host` selbst.

Der Hook ist ein Stolperdraht, keine Sandbox: `git push --no-verify` umgeht ihn, wie `git commit --no-verify` den
`commit-msg`-Hook. Das sagen `harness/README.md` und der Hook selbst.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein Gate in `make gates`, das den Hook prüft — die Zusage ist ein Stolperdraht; seine Proben laufen als
  `make pre-push-probe` ohne Gate-Wirkung, wie die Durchstich-Targets.
- Ein Hook für `commit`, `merge` oder `pre-merge-commit` und ein Schutz vor `git update-ref` — der lokale Hauptzweig
  bleibt beschreibbar; die Übernahme in den *geteilten* Hauptzweig ist der Push, und allein ihn sperrt der Slice.
- Eine Prüfung, *welche* Gates liefen — der Nachweis sagt „`make gates` war grün über diesen Inhalt“, mehr nicht
  (`tools/harness/record-gates.sh`).
- CI oder ein Server-Hook am Remote — das Repo führt keinen, und der Slice baut keinen.
- Ein Hauptzweig mit anderem Namen als `main` — `harness/README.md` und der Stop-Hook nennen keinen anderen; die Menge
  der geschützten Refs ist eine Zeile des Hooks, kein Parameter.
- Die Änderung der Spezifikation und des Lastenhefts durch den Lauf selbst — der Satz steht in §3; seine Fassung
  braucht ein eigenes Review.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `.githooks/pre-push` ist ausführbar und lässt einen Push auf `refs/heads/main` nur durch, wenn gilt: gepusht
      wird HEAD, der Arbeitsbaum ist sauber, und der Inhalts-Hash gleicht `gates-passed.diffsha`; oder die Änderungen
      seit `gates-passed.head` berühren allein Dokumentation und `make docs-check-host` ist grün. Andere Refs und das
      Löschen von `main` passieren ohne Prüfung; jeder Fehler des Hooks auf `main` ist Exit 1. Je Prüfung ein Fall,
      der unter ihrer Entfernung rot wird.
- [ ] `make pre-push-probe` fährt die Fälle gegen ein echtes temporäres Repo, ohne Netz und Docker, mit dem Nachweis
      des echten `record-gates.sh` und mit einem echten `git push`; `make hooks-install` stellt die Ausführbarkeit
      des Hooks her.
- [ ] `harness/README.md` nennt den Hook mit seinen Grenzen. Der Satz zur Spezifikation (§3) liegt als eigener Commit
      vor, sein Review steht aus.
- [ ] `make gates` grün; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` mit Exit 0
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): der Diff berührt
      `.githooks/`, `tools/` und `harness/`).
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
| `.githooks/pre-push` | neu | der Hook; liest die Zeilen von git, kennt allein `refs/heads/main` |
| `tools/repo/pre-push-probe.sh` | neu | die Fälle unten gegen ein temporäres Repo; kein Muster des Repos für Hooks (kein Bats-Test, `selbstpruefung` prüft allein `commit-msg`) |
| `repo.mk` | update | `pre-push-probe` (kein Gate); `pre-push-traeger` als Voraussetzung von `hooks-install`: das Fragment setzt das Ausführbit allein für `commit-msg`, und git verwirft einen nicht ausführbaren Hook still |
| `harness/README.md` | update | „Nicht behauptet“ und zwei Zeilen in §Sensors |
| `spec/specification.md` | update | Spec-Änderung in Commit `1ce6947`, Review ausstehend; der Satz steht unten |
| `stempel/*` (24 Dateien) | update, eigener Commit | `repo.mk` ist Rahmen jeder Test-Einheit (`tools/repo/stempel.sh`): `make test` schrieb alle Stempel neu, der Commit nimmt sie auf (`AGENTS.md` §3.8) |

Aktivierung: `core.hooksPath` gilt für das ganze Verzeichnis, `make hooks-install` setzt es schon; der Hook braucht
keine zweite Einstellung. `harness/mk/` bleibt unberührt (das Werkzeug schreibt es neu).

Aufbau des Hooks. Er liest alle Zeilen von stdin, bevor er etwas fährt; Zeilen mit anderem Ziel als `refs/heads/main`
und Zeilen mit Nullen als lokalem Stand (Löschen) gehen ohne `git`-Aufruf durch. Für jede übrige Zeile gilt, in dieser
Reihenfolge, je Verstoß Exit 1 mit Grund und Handlung:

1. Der gepushte Stand ist `git rev-parse --verify -q HEAD`. Die Prüfung ruft `head_wert` nicht: dessen Zweig
   `kein-commit` kann nie gepusht werden, die Funktion stünde ein drittes Mal im Repo (`record-gates.sh`, Stop-Hook).
2. `git status --porcelain` ist leer. Der Punkt geht über den Entwurf des Auftrags hinaus: Der
   Inhalts-Hash liest den Arbeitsbaum; ein Baum mit uncommitteter Änderung kann den Nachweis decken, während HEAD, das
   Gepushte, einen nie gelaufenen Inhalt trägt.
3. `gates-passed.diffsha` liegt, und `bash tools/harness/working-tree-hash.sh` gibt genau ihren Inhalt: Exit 0.
4. Sonst der Doku-Weg: `gates-passed.head` liegt und ist ein Commit im Repo (`git rev-parse --verify`); `git diff
   --name-only -z --no-renames <gestempelter HEAD> HEAD` ist nicht leer (leer bei abweichendem Hash heißt: der Lauf
   deckte einen Inhalt, den HEAD nicht trägt); jeder Pfad liegt unter `docs/` oder `spec/` oder ist eine
   Markdown-Datei der Wurzel (`README.md`, `AGENTS.md`; kein `/` im Pfad) — jede andere Datei, auch `harness/README.md`
   und jede `.md` unter `harness/`, `tools/`, `stempel/`, `.claude/`, `.harness/` und den Projektverzeichnissen,
      verlangt `make gates`; dann fährt der Hook `make docs-check-host` (das Gate in `make gates`, ohne Docker): grün
   Exit 0 mit der Meldung „Doku-Weg“, rot Exit 1.

Jeder unerwartete Fehler endet über `set -e` und einen `EXIT`-Trap mit Exit 1. `make docs-check-host` statt
`make docs-check`: das Gate in `make gates` ist `docs-check-host`; `docs-check` fiele ohne abgelegtes d-check auf einen
Docker-Lauf zurück.

Seam der Probe. Die Probe stellt einen `make`-Stub in den `PATH` des Hooks, der seine Argumente festhält und mit einem
vorgegebenen Exit endet. Der Hook liest dafür keine Umgebungsvariable; eine solche wäre eine weitere Umgehung neben
`--no-verify`.

Fälle der Probe, je mit Exit und Fundstelle des Grundes in der Meldung (ein Fall, der aus dem falschen Grund rot ist,
zählt nicht); die Mutation nennt, was am Hook fehlen muss, damit er rot wird. Die Meldungen sind ASCII wie die des
`commit-msg`-Hooks; die Fundstellen unten stehen in dieser Schreibweise. Zeilen von Hand (Nummer = Nummer in
`make pre-push-probe`):

1. Nachweis passt, HEAD gepusht, Baum sauber: 0, `make` nicht gerufen. Gegenprobe der übrigen.
2. Hash weicht ab, gestempelter HEAD ist HEAD: 1, „traegt“. Mutationen: Hash-Vergleich entfällt; Prüfung auf leeren
   Unterschied entfällt.
3. Kein Nachweis; `gates-passed.diffsha` fehlt bei vorhandenem `gates-passed.head`: je 1, „Nachweis fehlt“. Mutation:
   Prüfung der Datei entfällt.
4. Gepusht wird nicht HEAD: 1, „nicht HEAD“. Mutation: Vergleich mit HEAD entfällt.
5. Geänderte versionierte Datei, ebenso eine unversionierte, mit einem Nachweis, den `make gates` über den unsauberen
   Baum schrieb: 1, „nicht sauber“. Mutation:
   `git status`-Prüfung entfällt.
6. Löschen von `main` ohne Nachweis: 0. Mutation: Ausnahme der Nullen entfällt.
7. `refs/heads/feature`, `refs/heads/main2`, `refs/heads/feature/main`, `refs/tags/main`, `refs/tags/v1` ohne
   Nachweis: je 0. Mutation: Vergleich des Ziels als Muster `*main*`.
8. Zwei Zeilen: Feature und `main`, `main` und Feature, je ohne Nachweis: 1; Feature und Tag: 0. Mutation: allein die
   erste Zeile geprüft.

Doku-Weg:

9. Seit dem Lauf allein eine Datei unter `docs/` und eine unter `spec/` geändert, `make` grün: 0, `make` genau
   einmal mit `docs-check-host` gerufen, Meldung „Doku-Weg“. 9b: derselbe Fall nach einem Rebase, bei dem der
   gestempelte Commit nicht Vorgänger von HEAD ist. Mutationen: Doku-Weg gestrichen; Hash-Vergleich entfällt.
10. Wie 9, `make` rot (Exit 1 und Exit 2): je 1, „docs-check-host ist rot“. Mutation: Ergebnis von `make` ignoriert.
    9c: Markdown der Wurzel (`README.md`, `AGENTS.md`): 0 über den Doku-Weg. Mutation: Wurzel-Markdown abgewiesen.
11. Code allein (`src/a.kt`), Code neben `docs/`, eine Datei der Wurzel, die kein Markdown ist
    (`build.gradle.kts`): je 1, „ausserhalb des Doku-Wegs“, `make` nicht gerufen. Mutation: Pfadmenge erlaubt alles.
12. Je allein eine Datei unter `stempel/` und je eine `.md` unter `.claude/`, `.harness/`, `harness/mk/`,
    `harness/` (`README.md`), `tools/`, `iam/`, `blf/` und `referenzanwendung/`: je 1, „ausserhalb des Doku-Wegs“.
    Mutationen: `*.md` gilt auch in Unterverzeichnissen; die Regel für Unterverzeichnisse entfällt.
13. Der gestempelte HEAD liegt nicht im Repo: 1, „nicht im Repo“. Mutation: die Prüfung mit `git rev-parse --verify`
    entfällt (der leere Unterschied fängt den Fall mit anderer Meldung; die Meldung ist die Fundstelle).
14. Eine Datei von `src/` nach `docs/` verschoben: 1, „ausserhalb des Doku-Wegs“. Mutation: `--no-renames` entfällt
    (git zeigte allein den neuen Pfad).
15. `gates-passed.head` fehlt bei abweichendem Hash: 1, „gates-passed.head fehlt“. Mutation: Prüfung der Datei
    entfällt (`cat` scheitert, die Meldung ist die allgemeine).
16. `sha256sum` scheitert mit Exit 3: genau 1, „Fehler im Hook“. Mutation: `EXIT`-Trap entfällt.

Mit echtem `git push` gegen ein Bare-Repo (`core.hooksPath=.githooks`; bestätigt das Format von stdin):

17. Push auf `main` ohne Nachweis scheitert, das Remote hat kein `main`. Nach dem echten `record-gates.sh` geht er,
    `main` des Remote ist HEAD. Ein weiterer Commit ohne Lauf scheitert; mit `--no-verify` geht er (der Stolperdraht
    ist umgehbar, die Probe sagt das).
18. Push auf einen Feature-Zweig, ein Tag und das Löschen von `main` gehen ohne Nachweis.
19. `git ls-files -s` führt `.githooks/pre-push` mit Modus 100755.

Boundary und Negative von
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung):
Der Diff berührt allein den ersten Teil der Anforderung (die Übernahme in den Hauptzweig). Die Messmethode der
Anforderung nennt keinen Fall für diesen Weg; die Fälle 1 bis 8 sind seine. Ausnahmen mit Regel-ID und Ablaufdatum und
die Aussage zu SOLID-Heuristiken berührt der Diff nicht.

Benannt statt gebaut, vor dem ersten Code:

1. Ungehaltene Verbote: ein Commit oder Merge auf `main` im eigenen Klon, `git update-ref`, ein Push mit
   `--no-verify`, ein Klon ohne `make hooks-install`, ein anderer Name als `main` für den Hauptzweig; ebenso ein Server
   ohne Hook. Das Lastenheft bestimmt „Hauptzweig“ nicht.
2. Der Nachweis ist eine Datei unter `.harness/state/`; wer sie mit dem Hash von Hand schreibt, kommt durch. Der Hook
   prüft Inhalt und HEAD, nicht, *welche* Gates liefen oder dass `make gates` lief.
3. Doku-Weg, gestempelter HEAD: Er gilt als der Stand, der geprüft wurde. Lief `make gates` auf einem unsauberen
   Baum, deckt der Stempel den Baum und nicht den Commit; der Hook erkennt allein den Fall ohne Unterschied zu HEAD
   (Fall 2).
4. Doku-Weg, Pfadmenge: Ein Pfad unter `docs/` oder `spec/` oder eine Markdown-Datei der Wurzel, die ein anderes Gate
   als `docs-check-host` liest, wird als Doku behandelt. Gemessen: `.a-check.yml` und `solid-check` nehmen `docs/`
   aus, und kein Make-Fragment liest `spec/`. Eine `.md` in einem Projekt- oder Werkzeugverzeichnis, die ein Test zur
   Laufzeit liest oder die ein Stempel als Eingang führt
   ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), Belege `testressource-md` und `projekt-md`),
   gehört nicht zur Menge. Ob eine Wurzel-Datei oder ein Pfad unter `docs/` oder `spec/` von einem Test gelesen wird,
   prüft kein Wächter.
5. Ein Push, bei dem der Remote-Stand nicht der Vorgänger des gestempelten Stands ist, wird nicht erkannt; der
   Baumvergleich fragt allein nach dem Unterschied seit dem Lauf, nicht nach dem Vorgänger auf `main`.
6. Die Ausführbarkeit von `pre-push-traeger` belegt kein Fall der Probe, sondern ein Lauf im Wegwerf-Klon (Bericht).
7. Ein Rebase, der Code anderer Maschinen holt, fällt auf den vollen `make gates`-Lauf; nur Doku anderer Maschinen
   spart ihn, und für sie prüft allein `make docs-check-host`, nicht ein Review. `make docs-check-host` fährt vorab
   die Werkzeugprüfungen (gemessen etwa 2 s).
8. Die Probe läuft etwa 2 s und ist ein Aufruf von Hand; kein Gate hält sie, ein Hook, der die Probe nicht mehr
   besteht, wird erst beim nächsten Aufruf sichtbar.

Der Satz zur Spezifikation (`SPEC-054`, Absatz „Stufen vor dem Release“) ersetzt den Satz „Grenze: …“ ab „in den
Hauptzweig halten heute …“ bis „kein Hook prüft ihn.“ durch (Commit `1ce6947`, Review ausstehend):

> Grenze: Die Übernahme in den Hauptzweig halten der Gate-Nachweis am Ende eines Agentenlaufs, nach
> `make hooks-install` der Hook `.githooks/pre-push` und die Definition of Done jedes Slice. Der Hook lässt einen Push
> auf `main` nur durch, wenn HEAD gepusht wird, der Arbeitsbaum sauber ist und sein Inhalt dem Nachweis des letzten
> grünen `make gates` entspricht; deckt der Nachweis ihn nicht, genügt, dass sich seit dem gestempelten HEAD allein
> Dateien unter `docs/` oder `spec/` und Markdown-Dateien der Wurzel geändert haben und das Doku-Gate
> `make docs-check-host` grün ist. Der Hook ist ein Stolperdraht: `git push --no-verify` umgeht ihn, ein Commit ohne
> grünen Gate-Lauf bleibt technisch möglich, und er prüft Inhalt und HEAD, nicht, welche Gates liefen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Freigabe des Operators vom 2026-12-02, einen kleinen pre-push-Hook zu bauen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der zweite Weg (Doku) braucht mehr als einen Baumvergleich und
  einen Aufruf von `make docs-check-host`; dann geht er in einen eigenen Slice, und dieser liefert den ersten Weg.
- `in-progress` → `open` (blockiert — Carveout?): Der Operator entscheidet, dass eine ADR vor dem Hook steht (§6).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Spec-Änderung ist reviewt und die Closure-Notiz
nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Hook trägt keine ADR; das Baseline-Regelwerk (`modul-04-adrs.md` §Kernidee, Gate-Erweiterung) fragt im Zweifel
  nach einer — **Ausgang:** entfallen: keine ADR. Der Hook ist ein Stolperdraht wie `.githooks/commit-msg`, den
  der Operator am 2026-12-02 freigab („ok für b“), und er lockert kein Gate, sondern fügt eine Prüfung hinzu. Trigger
  für eine ADR: Der Schutz wird ein Server-Hook oder CI (viertes Risiko).
- Der Doku-Weg zählte eine `.md` in einem Projektverzeichnis als Doku, die ein Test zur Laufzeit liest oder die ein
  Stempel als Eingang führt ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) — **Ausgang:**
  entfallen: Die Menge ist enger gefasst (`docs/`, `spec/`, Markdown der Wurzel; Fälle 9c, 11c, 12).
- Der Doku-Weg vertraut dem gestempelten HEAD als dem geprüften Stand; lief `make gates` auf einem unsauberen Baum,
  trägt der Stempel den Baum, nicht den Commit — **Ausgang:** weiter offen → Beobachtung im Register bei der
  Closure; tritt ein Fall ein, stempelt `record-gates.sh` nur auf sauberem Baum.
- Ein Klon ohne `make hooks-install` und jedes `git push --no-verify` bleiben ungeschützt; das Lastenheft bestimmt
  „Hauptzweig“ nicht (`docs/reviews/2026-12-02-pr-stufe.md` F-1) — **Ausgang:** weiter offen → Beobachtung im
  Register bei der Closure; ein Server-Hook oder CI wäre ein eigener Slice mit ADR.
- Fund: `.claude/commands/implement-slice.md` und der Kopf von `.claude/hooks/stop-require-gates.sh` nennen „CI auf
  dem Push“ als Netz; das Repo führt keine CI. Der Slice fasst beide Dateien nicht an — **Ausgang:** Folge:
  Wortlaut nachziehen (die Closure legt den Slice in `open/` an).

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`,
`BEO-ALL/tragende-stelle-ohne-fall` und `BEO-ALL/zusage-ohne-prueffall` betreffen jeden neuen Wächter; ihr Gegenmittel
ist die Fall-Liste in §3.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
