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
Dokumentation anderer Läufe dazuholt oder ein Worktree ohne eigenen Gate-Lauf Doku pusht: Der Hook fährt dann
`make docs-check-host` selbst und liest für die Basis den Stand von `main` auf dem Remote.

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

- [x] `.githooks/pre-push` ist ausführbar und lässt einen Push auf `refs/heads/main` nur durch, wenn gilt: gepusht
      wird HEAD, der Arbeitsbaum ist sauber, und der Inhalts-Hash gleicht `gates-passed.diffsha`; oder die Änderungen
      seit dem Stand von `main` auf dem Remote (ersatzweise seit `gates-passed.head`) berühren allein Markdown-Dateien
      unter `docs/`, `spec/` und der Wurzel und `make docs-check-host` ist grün; auf beiden Wegen weist der Hook einen
      Wechsel von Dateimodus, Symlink oder Gitlink seit der Basis ab (auf dem ersten Weg läuft diese Prüfung nur, wenn
      der Commit von `gates-passed.head` im Repo liegt; sonst entscheidet allein der Hash). Andere Refs und das
      Löschen von `main` passieren ohne Prüfung; jeder Fehler des Hooks auf `main` ist Exit 1. Je Prüfung ein Fall,
      der unter ihrer Entfernung rot wird.
- [x] `make pre-push-probe` fährt die Fälle gegen ein echtes temporäres Repo, ohne Netz und Docker, mit dem Nachweis
      des echten `record-gates.sh` und mit einem echten `git push`; `make hooks-install` stellt die Ausführbarkeit
      des Hooks her.
- [ ] `harness/README.md` nennt den Hook mit seinen Grenzen. Der Satz zur Spezifikation (§3) liegt als eigener Commit
      vor, sein Review steht aus.
- [x] `make gates` grün; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` mit Exit 0
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): der Diff berührt
      `.githooks/`, `tools/` und `harness/`).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `spec/specification.md` | update | Spec-Änderung in `8a852ed` (Satz), `80bf83b` (Pfadmengen, von w2), `0a291c2` (nur Markdown, Modus), `6cb8415` (Basis des Remote) und `83c2734` (Bedingung der Modusprüfung, Hook ohne Ausführbit), alle auf `main`; ein eigenes Spec-Review steht aus; der Satz steht unten |
| `stempel/*` (24 Dateien) | update, eigener Commit | `repo.mk` ist Rahmen jeder Test-Einheit (`tools/repo/stempel.sh`): `make test` schrieb alle Stempel neu, der Commit nimmt sie auf (`AGENTS.md` §3.8) |

Aktivierung: `core.hooksPath` gilt für das ganze Verzeichnis, `make hooks-install` setzt es schon; der Hook braucht
keine zweite Einstellung. `harness/mk/` bleibt unberührt (das Werkzeug schreibt es neu).

Aufbau des Hooks. Er liest alle Zeilen von stdin, bevor er etwas fährt, und teilt jede an einzelnen Leerzeichen (ein
leeres Feld bleibt ein Feld); Zeilen mit anderem Ziel als `refs/heads/main` und Zeilen mit Nullen als lokalem Stand
(Löschen) gehen ohne `git`-Aufruf durch. Für jede übrige Zeile gilt, in dieser Reihenfolge, je Verstoß Exit 1 mit
Grund und Handlung:

1. Der gepushte Stand ist `git rev-parse --verify -q HEAD`. Die Prüfung ruft `head_wert` nicht: dessen Zweig
   `kein-commit` kann nie gepusht werden, die Funktion stünde ein drittes Mal im Repo (`record-gates.sh`, Stop-Hook).
2. `git status --porcelain --untracked-files=all` ist leer, und `git ls-files -v` trägt keinen Eintrag mit
   Kleinbuchstaben oder `S` (assume-unchanged, skip-worktree). Der Punkt geht über den Entwurf des Auftrags hinaus: Der
   Inhalts-Hash liest den Arbeitsbaum; ein Baum mit uncommitteter Änderung kann den Nachweis decken, während HEAD, das
   Gepushte, einen nie gelaufenen Inhalt trägt. Die beiden Aufrufe nehmen dem Aufrufer die Einstellung
   `status.showUntrackedFiles` und die Index-Flags aus der Hand.
3. Erster Weg: `gates-passed.diffsha` und `gates-passed.head` liegen, der Commit des Stempels liegt im Repo, und
   `git diff --raw --no-renames` zwischen ihm und HEAD nennt keinen Gitlink (160000), keinen Symlink (120000) und keinen
   Wechsel zwischen zwei Modi (der Hash sieht Inhalte, nicht Modi); `bash tools/harness/working-tree-hash.sh` gibt genau
   den Inhalt von `gates-passed.diffsha`: Exit 0. Liegt der Commit des Stempels nicht im Repo, gibt es nichts zu
   vergleichen, und der Hash allein entscheidet (Fall 20e).
4. Sonst der Doku-Weg, mit zwei Basen nacheinander; die erste, die trägt, genügt:
   a) Basis ist der Stand von `main` auf dem Remote, die vierte Spalte von stdin. Er gilt, wenn er keine Null-SHA
   ist und das Objekt lokal liegt (`git rev-parse --verify`); der Weg liest den Nachweis nicht und trägt darum
   einen Push aus einem Worktree ohne eigenen Gate-Lauf. Ein leerer Unterschied heißt: HEAD trägt nichts Neues,
   das gilt.
   b) Basis ist der gestempelte HEAD, wenn beide Nachweis-Dateien liegen und der Commit im Repo liegt; hier ist
   ein leerer Unterschied bei abweichendem Hash ein Block (der Lauf deckte einen Inhalt, den HEAD nicht trägt).
   Die zweite Basis trägt, wenn der Remote mehr als Doku zeigt, weil zuvor Code gelaufen ist (erst `make gates`,
   dann Doku).
   Je Basis: kein Wechsel von Modus, Symlink oder Gitlink gegenüber ihr, und `git diff --name-only -z --no-renames
   <Basis> HEAD` nennt allein Pfade, die eine Markdown-Datei (`.md`) unter `docs/` oder `spec/` oder eine
   Markdown-Datei der Wurzel (`README.md`, `AGENTS.md`; kein `/` im Pfad) sind. Jede andere Datei verlangt
   `make gates`: eine Compose-Datei, ein Beleg-Skript oder Quelltext unter `docs/` oder `spec/` (ein Gate liest
   sie), `harness/README.md`, jede `.md` unter `harness/`, `tools/`, `stempel/`, `.claude/`, `.harness/` und den
   Projektverzeichnissen. Dann fährt der Hook `make docs-check-host` (das Gate in `make gates`, ohne Docker): grün
   Exit 0 mit der Meldung „Doku-Weg“, rot Exit 1. Trägt keine Basis, nennt die Abweisung jeden Grund; liegt das
   Objekt des Remote nicht lokal, nennt sie `git fetch`.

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

20. Seit dem Lauf allein ein Wechsel von Modus 755 auf 644 an `.githooks/pre-push` (20a), `chmod +x` an einer
    Quelldatei (20b), ein Gitlink (20c) oder ein Symlink unter `docs/` (20d): je 1, „Dateimodus“ bzw. „Gitlink oder
    Symlink“. 20e: der gestempelte Commit liegt nicht im Repo, der Nachweis passt: 0. Mutationen: Modusprüfung nicht
    gerufen; Zweig für Gitlink und Symlink entfällt; Zweig für den Moduswechsel entfällt.
21. `status.showUntrackedFiles=no` mit einer unversionierten Datei unter dem Nachweis (21a): 1, „nicht sauber“;
    `assume-unchanged` (21b) und `skip-worktree` (21c) auf einer geänderten Datei unter dem Nachweis: 1, „Index
    verdeckt“. Mutationen: `--untracked-files=all` entfällt; Prüfung der Index-Flags entfällt.
22. Zeilen von stdin: eine leere Zeile (22a): 0, stumm; Ziel `main` mit leerem lokalem Stand (22b), mit führender Null
    ohne Nullen-Rest (22c), mit Nullen und einer 1 am Ende (22d): je 1, „nicht HEAD“; Löschen mit mehr Nullen als eine
    SHA (22e): 0; HEAD, dessen SHA mit `0` beginnt, ohne Nachweis (22f): 1, „Nachweis fehlt“. Mutationen: Nullen-Regel
    als `^0*$` und als `^0` ohne Ende-Anker; Teilung der Zeile ohne leeres Feld (`read -a`).
23. Fälle 9d und 11d: Markdown unter `docs/` in Tiefe und mit Umlaut, Leerzeichen und Zeilenumbruch im Pfad: 0 über
    den Doku-Weg (Mutation: ohne `-z`). Je 1, „ausserhalb des Doku-Wegs“: `compose.yaml`, `.sh` unter
    `docs/plan/adr/belege/`, `.kt` unter `spec/`, `.sql` und `.log` unter `docs/`, `docs-site/x.md`, `specs/y.md` und
    Namen, die wie Markdown enden oder beginnen (`compose.md.yaml`, `x.mdx`, ein Name `md` unter `docs/`, `docsmd`,
    `x.markdown`, `README.md.bak`, `x.MD`). Mutationen: Pfadmenge nach Ort statt nach Endung; Muster `docs*` ohne
    Schrägstrich; Endung `.md*`, `md` und `.MD` erlaubt.
24. `make -n docs-check-host` im Baum gelingt: das Ziel, das der Stub vertritt, gibt es.

25. Basis ist der Stand des Remote (Fälle 25a bis 25j): Doku seit dem Stand des Remote ohne Nachweis, `make` grün: 0,
    „dem Stand von main auf dem Remote“ (25a); `make` rot: 1 (25b); Code seit dem Stand des Remote, kein Nachweis: 1,
    „ausserhalb des Doku-Wegs“ (25c); Objekt des Remote liegt lokal nicht vor: 1, „git fetch“ (25d); neuer Ref ohne
    Nachweis: 1, „Nachweis fehlt“ (25e); HEAD trägt nichts Neues: 0 (25f); Code seit dem Stand des Remote, aber allein
    Doku seit dem gestempelten HEAD: 0, „dem gestempelten HEAD“ (25g); Modus (25h) und Gitlink (25i) gegenüber dem
    Remote: 1; Nachweis passt, Remote unbekannt: 0 über den ersten Weg (25j). Mutationen: Basis des Remote ignoriert;
    vierte Spalte nicht gereicht; Hinweis `git fetch` entfällt; leerer Unterschied nie gültig; gestempelter HEAD nicht
    als zweite Basis; Modusprüfung in der Basis entfällt.
26. Echter `git push` aus einem verknüpften Worktree (`git worktree add`) ohne eigenen Nachweis: Doku geht (26a, das
    Remote trägt den Stand), Code scheitert, „ausserhalb des Doku-Wegs“ (26b).

Boundary und Negative von
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung):
Der Diff berührt allein den ersten Teil der Anforderung (die Übernahme in den Hauptzweig). Die Messmethode der
Anforderung nennt keinen Fall für diesen Weg; die Fälle 1 bis 8, 20 bis 22 und 25 sind seine. Ausnahmen mit Regel-ID und
Ablaufdatum und die Aussage zu SOLID-Heuristiken berührt der Diff nicht.

Pflichtläufe nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): Der Code des
Slice steht seit `a311b45` auf `main`; seither ändern allein Pläne, Berichte und die Spezifikation. Der Verifier
fuhr die Läufe auf `ee0bdb0` (`origin/main`, kein Unterschied an `.githooks/`, `tools/` und `repo.mk` zu `a311b45`):
`make durchstich` Exit 0 in 33 s, `make durchstich-keycloak` Exit 0 in 45 s, `make durchstich-ganzer-weg` Exit 0 in
38 s, `make gates` Exit 0 in 74,7 s, `make pre-push-probe`: 144 Prüfungen, 0 rot. Das sind die Belege dieses Plans
([Nachschau der Verifikation](../../../reviews/2026-12-02-slice-082-nachschau-verifikation.md), V-1). Die Läufe des
Implementers auf lokalen Ständen, die der Rebase ersetzte, nennt der Plan nicht: Ein Hash, der nach dem Rebase nicht
mehr auflöst, belegt nichts.

Benannt statt gebaut, vor dem ersten Code (fortgeschrieben nach dem Review `docs/reviews/2026-12-02-slice-082.md`):

1. Ungehaltene Verbote: ein Commit oder Merge auf `main` im eigenen Klon, `git update-ref`, ein Push mit
   `--no-verify`, ein Klon ohne `make hooks-install`, ein anderer Name als `main` für den Hauptzweig; ebenso ein Server
   ohne Hook. Das Lastenheft bestimmt „Hauptzweig“ nicht. Jede Abweisung nennt `--no-verify`; der Befehls-Wächter
   `.claude/hooks/pretooluse-command-guard.sh` kennt das Flag nicht, nichts hält einen Agenten danach auf.
2. Der Nachweis ist eine Datei unter `.harness/state/`; wer sie mit dem Hash von Hand schreibt, kommt durch. Der Hook
   prüft Inhalt, Modus und HEAD, nicht, *welche* Gates liefen oder dass `make gates` lief.
3. Doku-Weg über den gestempelten HEAD (zweite Basis): Er gilt als der Stand, der geprüft wurde. Lief `make gates` auf
   einem unsauberen Baum, deckt der Stempel den Baum und nicht den Commit; der Hook erkennt allein den Fall ohne
   Unterschied zu HEAD (Fall 2).
4. Doku-Weg, Pfadmenge: Entschieden wird nach Endung und Ort, nicht nach Leser. Eine `.md` unter `docs/` oder `spec/`
   kann ein Skript lesen; `docs-check` liest sie ohnehin, und den fährt der Hook selbst. Gemessen (nach dem Review):
   `make compose-pin-check` liest jede `compose*.yaml` des Repos, auch unter `docs/plan/adr/belege/`; `.a-check.yml`
   nimmt `docs/**`, aber nicht `spec/` aus, und `solid-check` nimmt `docs/`, `tools/` und `.harness/` aus. Darum
   gehört keine andere Endung als `.md` zur Menge. Eine `.md` in einem Projekt- oder Werkzeugverzeichnis, die ein Test
   zur Laufzeit liest oder ein Stempel als Eingang führt
   ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), Belege `testressource-md` und `projekt-md`),
   gehört ebenfalls nicht zur Menge.
5. Die Basis des Remote ist der Stand, den git beim Push kennt (vierte Spalte von stdin), nicht der aktuelle: Der
   Hook fragt das Remote nicht; ein Stand ohne `git fetch` oder ein Push gegen ein Remote, das sich nach dem Fetch
   bewegt hat, wird von git selbst als Nicht-Fast-Forward abgewiesen. Code aus einem Worktree ohne eigenen Gate-Lauf
   bleibt abgewiesen (richtig, nicht falsch rot): Der Nachweis liegt je Arbeitsbaum unter `.harness/state/`.
6. Ausführbit des Hooks: Git ruft einen Hook ohne Ausführbit nicht und meldet allein einen Hinweis; der Push geht
   ungeprüft durch (Fall 27b). Der Moduswechsel von `.githooks/pre-push` auf 644 wird deshalb nur abgewiesen, wenn der
   Baum das Bit behält, etwa mit `core.fileMode=false` (Fall 27a); mit der Standardkonfiguration trägt der Baum nach
   dem Commit 644, und der Hook läuft nicht. Fall 20a ruft den Hook mit `bash` und belegt allein die Prüfung, nicht
   den Weg über git. Gehalten wird das Bit von `make hooks-install` (über `pre-push-traeger`, geprüft in einem
   Wegwerf-Klon, kein Fall der Probe) und vom Fall 19 der Probe; kein Gate führt eines von beiden. `pre-push-traeger`
   genügt also nur, wo jemand `make hooks-install` fährt.
7. Ein Rebase, der Code anderer Maschinen holt, fällt auf den vollen `make gates`-Lauf; nur Doku anderer Maschinen
   spart ihn, und für sie prüft allein `make docs-check-host`, nicht ein Review.
8. Zeit, gemessen im Review am echten Baum (1978 Dateien): Die Hash-Funktion braucht 6,7 bis 7,5 s (ein
   `sha256sum`-Prozess je Datei), der Hook auf dem ersten Weg etwa 7 s, auf dem Doku-Weg 9 bis 10 s; der Stop-Hook
   zahlt dieselbe Hash-Zeit je Turn-Ende. Die Probe dauert 3 bis 4 s, ist ein Aufruf von Hand, und kein Gate hält
   sie: Ein Hook, der sie nicht mehr besteht, wird erst beim nächsten Aufruf sichtbar.
9. Inventar: `mapfile -d` verlangt bash 4.4, das Inventar nennt 4.0 (`tools/repo/stempel.sh` nutzt es ebenso);
   `readlink` im Hash-Skript steht in keinem Inventar. Der Doku-Weg braucht mehr als d-check: `make docs-check-host`
   zieht über Ordnungskanten in `repo.mk` `environment-check`, `environment-check-repo`, `d-check-verify` und
   `build-tools-verify` mit (der Hook ruft das Target, nicht d-check, damit er dasselbe Gate fährt wie
   `make gates`); ein frischer Worktree ohne `.harness/state` und ohne die gepinnten Werkzeuge scheitert dort rot,
   die Meldung nennt den Grund. Ein Aufruf des Targets ohne diese Voraussetzungen gibt es nicht. `make
   hooks-install` bestätigt in seiner Zeile allein `commit-msg`; das Fragment schreibt das Werkzeug.
10. Ein Arbeitsbaum, dessen `.harness/state` ein Symlink ist, meldet `?? .harness/state`; der Hook wiese dort jeden
    Push als „nicht sauber“ ab. Jeder Lauf hat nach `AGENTS.md` §6 einen eigenen Arbeitsbaum.
11. Ein Submodul mit geändertem Arbeitsbaum meldet `git status` nach der Konfiguration des Aufrufers; der Hook liest
    es nicht gesondert. Gitlinks seit dem Lauf weist die Modusprüfung ab.

Der Satz zur Spezifikation (`SPEC-054`, Absatz „Stufen vor dem Release“) lautet seit `83c2734` (ein eigenes Spec-Review
steht aus; `8a852ed` setzte ihn, `80bf83b` trennte die Pfadmengen von Hook und Closure, `0a291c2` beschränkte ihn auf
Markdown und nannte Modus und Gitlink, `6cb8415` nannte die Basis des Remote):

> Grenze: Die Übernahme in den Hauptzweig halten der Gate-Nachweis am Ende eines Agentenlaufs, nach
> `make hooks-install` der Hook `.githooks/pre-push` und die Definition of Done jedes Slice. Der Hook lässt einen Push
> auf `main` nur durch, wenn HEAD gepusht wird, der Arbeitsbaum sauber ist, sich seit der Basis kein Dateimodus,
> Symlink oder Gitlink geändert hat und sein Inhalt dem Nachweis des letzten grünen `make gates` entspricht; auf dem
> ersten Weg ist die Basis der gestempelte HEAD, und die Prüfung auf Modus, Symlink und Gitlink läuft nur, wenn dessen
> Commit im Repo liegt. Deckt der Nachweis den Inhalt nicht oder liegt keiner vor, genügt, dass sich seit dem Stand von
> `main` auf dem Remote, ersatzweise seit dem gestempelten HEAD, allein Markdown-Dateien unter `docs/` oder `spec/` und
> Markdown-Dateien der Wurzel geändert haben und das Doku-Gate `make docs-check-host` grün ist; diese Menge ist enger
> als die Ausnahme der Closure, weil `make gates` auch `stempel/`, `.claude/` und `.harness/` liest und andere Dateien
> unter `docs/` und `spec/` (Compose-Dateien, Quelltext) in die Prüfungen eingehen. Der Hook ist ein Stolperdraht: `git
> push --no-verify` umgeht ihn, ein Hook ohne Ausführbit im Arbeitsbaum läuft nicht (git meldet nur einen Hinweis), ein
> Commit ohne grünen Gate-Lauf bleibt technisch möglich, und er prüft Inhalt, Modus und HEAD, nicht, welche Gates
> liefen; Code aus einem Arbeitsbaum ohne eigenen Gate-Lauf bleibt abgewiesen. Ein Commit ohne Slice erreicht die
> Prüfungen mit Testumgebung erst an der nächsten Closure.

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
- Der Doku-Weg entschied nach Ort, nicht nach Leser: `make compose-pin-check` liest `compose*.yaml` auch unter
  `docs/plan/adr/belege/`, `make architecture-check` prüft eine `.kt` unter `spec/`, und eine `.md` in einem
  Projektverzeichnis kann ein Test lesen ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) —
  **Ausgang:** eingetreten, behoben: Der Doku-Weg lässt allein Markdown-Dateien unter `docs/` und `spec/` und
  Markdown-Dateien der Wurzel durch; jede andere Datei dort und jede `.md` anderswo verlangt `make gates` (Fälle 9d,
  11d, 12). Der Review `docs/reviews/2026-12-02-slice-082.md` (F-1) hat die Lücke belegt.
- Der Hash sieht keinen Dateimodus und keinen Gitlink — **Ausgang:** eingetreten, behoben: Die Modusprüfung (Fall 20)
  weist auf beiden Wegen ab (F-2). Dieselbe Klasse bleibt für Dateien, die der Hash gar nicht liest (Dateien außerhalb
  von `git ls-files`, ignorierte Dateien).
- Tragende Stellen des Hooks ohne Fall (Pfadmuster `docs*`, Pfade mit Sonderzeichen, Nullen-Regel) — **Ausgang:**
  eingetreten, behoben: Fälle 9d, 11d und 22 färben die Mutationen M22, M27, M40 und M26 rot (F-3).
- Fall der Endung am Rand (`.md.yaml`, `.mdx`, `.MD`, ein Name `md`): die Probe führte ihn nicht — **Ausgang:**
  eingetreten, behoben: Fall 11d führt sieben solcher Namen, die Lockerungen `.md*`, `md` und `.MD` färben die Probe
  rot (Nachschau N-1; zu F-1 gehört dieser Rand).
- Ein Hook ohne Ausführbit im Baum läuft nicht; git meldet nur einen Hinweis (Fälle 27a, 27b) — **Ausgang:** weiter
  offen → Beobachtung im Register bei der Closure; Hook-Kopf, `harness/README.md` und die Spezifikation nennen es,
  `make hooks-install` setzt das Bit (Nachschau N-2, V-3). Träger: `BEO-ALL/stolperdraht-umgehbar-ohne-erzwingung`.
- Die Prüfung von Modus, Symlink und Gitlink auf dem ersten Weg läuft nur, wenn der Commit von `gates-passed.head` im
  Repo liegt (V-5) — **Ausgang:** weiter offen: benannte Grenze, kein Fix. DoD, §3, `harness/README.md`, Hook-Kopf und
  Spezifikation nennen die Bedingung; ein `chmod +x` bei gelöschtem `gates-passed.head` geht durch. Gegen den Stand des
  Remote verglichen, wiese der Hook auch einen Moduswechsel ab, den ein grüner `make gates` über den eigenen Commit
  gedeckt hat. Träger: `BEO-ALL/stolperdraht-umgehbar-ohne-erzwingung` (§7).
- Das Inventar nannte bash 4.0, der Hook und `tools/repo/stempel.sh` brauchen `mapfile -d` (4.4); `readlink` und
  `dirname` fehlten (V-6) — **Ausgang:** eingetreten, behoben: `tools/repo/environment-inventory.txt` führt bash 4.4,
  `readlink` und `dirname`.
- Die Abweisung in einem Arbeitsbaum ohne `.harness/state` nannte `.viper.sh` nicht (V-4) — **Ausgang:** eingetreten,
  behoben: Die Meldung nennt es (Fall 28).
- Der Doku-Weg vertraut dem gestempelten HEAD als dem geprüften Stand; lief `make gates` auf einem unsauberen Baum,
  trägt der Stempel den Baum, nicht den Commit — **Ausgang:** weiter offen → Beobachtung im Register bei der
  Closure; tritt ein Fall ein, stempelt `record-gates.sh` nur auf sauberem Baum. Träger:
  `BEO-ALL/nachweis-deckt-den-baum-nicht-den-commit`.
- Ein Klon ohne `make hooks-install` und jedes `git push --no-verify` bleiben ungeschützt; das Lastenheft bestimmt
  „Hauptzweig“ nicht (`docs/reviews/2026-12-02-pr-stufe.md` F-1) — **Ausgang:** weiter offen → Beobachtung im
  Register bei der Closure; ein Server-Hook oder CI wäre ein eigener Slice mit ADR. Träger:
  `BEO-ALL/stolperdraht-umgehbar-ohne-erzwingung`.
- Fund: `.claude/commands/implement-slice.md` und der Kopf von `.claude/hooks/stop-require-gates.sh` nennen „CI auf
  dem Push“ als Netz; das Repo führt keine CI. Der Slice fasst beide Dateien nicht an — **Ausgang:** weiter
  offen: Wortlaut nachziehen. Träger: keiner; kein Slice in `open/`, `next/` oder `in-progress/` nennt ihn, und die
  Closure legte keinen an. Dem Operator gemeldet (§7).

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

**Vorbehalt:** Diese Notiz schrieb der Planner (w3 baute, w1 reviewte, w2 verifizierte); er ist kein Reviewer seiner
eigenen Notiz, und ein anderer Kontext hat sie nicht gelesen.

- **Ergebnis:** `.githooks/pre-push` lässt einen Push auf `main` nur durch, wenn HEAD gepusht wird, der Arbeitsbaum
  sauber ist, seit der Basis kein Modus, Symlink und Gitlink wechselte und der Inhalt dem Nachweis des letzten grünen
  `make gates` entspricht; allein Markdown unter `docs/`, `spec/` und der Wurzel geht über `make docs-check-host`. 144
  Prüfungen in `make pre-push-probe` mit echtem `git push`; `make hooks-install` setzt das Ausführbit. Bestätigt von
  Review, Nachschau, Verifikation und deren Nachschau
  ([Review](../../../reviews/2026-12-02-slice-082.md),
  [Nachschau](../../../reviews/2026-12-02-slice-082-nachschau.md),
  [Verifikation](../../../reviews/2026-12-02-slice-082-verifikation.md),
  [Nachschau der Verifikation](../../../reviews/2026-12-02-slice-082-nachschau-verifikation.md)): DoD Punkte 1, 2 und 4
  bestätigt, Durchstich-Läufe vom Verifier auf `ee0bdb0` wiederholt (V-1).
- **DoD, was offen bleibt:** Punkt 3 (README und Spezifikation). Die Nachschau der Verifikation bestätigte ihn
  teilweise: Die README nannte die Bedingung der Modusprüfung auf dem ersten Weg nicht (N-1). Der Planner trug sie nach
  (eigener Commit, Betreff „README nennt die Bedingung der Modusprüfung“); ein anderer Kontext hat das nicht gelesen.
  Der Spec-Satz hat kein eigenes Review nach `harness/conventions/MR-005-spec-review.md`; Beleg ist die
  Nachschau-Verifikation, die ihn gegen den Hook prüfte („sagt nicht mehr, als der Hook hält“, siehe „Abweichung von
  §5“ unten). Offen bleibt außerdem das Kästchen der drei Paarungen; der Wortlaut „CI auf dem Push“ ist nach dem
  Abschluss korrigiert (Commit „Wortlaut Netz auf dem Push“ in `implement-slice.md` und `stop-require-gates.sh`).
- **Was hat funktioniert:** Der Schnitt in zwei Wege hielt; die Fallliste in §3 trug Mutationen je Prüfung, und das
  Review färbte vier Stellen rot (F-3), ohne dass der Hook seine Zusage änderte. Die Probe mit echtem `git push`
  gegen ein Bare-Repo fand den Weg über git selbst (Format von stdin, Ausführbit), den ein Aufruf mit `bash` nicht
  sieht. Vier Läufe getrennter Kontexte (Bau, Review, Verifikation, Nachschau) schlossen je eine Lücke, die der
  vorige nicht sah.
- **Was ging anders als geplant:** (1) Die Pfadmenge des Doku-Wegs entschied zuerst nach Ort, nicht nach Leser; erst
  das Review (F-1) maß, welches Gate welche Datei liest (`compose-pin-check`, `architecture-check`), die Menge
  schrumpfte auf Markdown. (2) Die Lücke in der Probe am Rand der Endung (`.md.yaml`, `.mdx`, `.MD`) fand erst die
  Nachschau (N-1), nicht das Review: Die Korrektur von F-1 trug selbst einen Rand ohne Fall. (3) Der Doku-Weg war im
  frischen Worktree rot, weil `.harness/state`, d-check und die gepinnten Werkzeuge fehlen; die Meldung nannte den
  Grund nicht (V-4), seither nennt sie `.viper.sh`. (4) Der Plan nannte Commits, die der Rebase ersetzte (F-5, N-2,
  N-3), und zitierte einen Spec-Satz, der nach der Korrektur anders lautete. (5) Zeiten: Die Probe braucht je nach
  Last 3 bis 13 s, nicht 2 s; die Hash-Funktion allein 7 s am echten Baum (F-6, INFO-2, V-9).
- **Steering-Loop-Eintrag:** Der Lese-Schritt des Registers fand zwei Klassen ab 3×, beide jetzt verkörpert in
  `.harness/skills/reviewer.md`: `liegt in` `.harness/skills/reviewer.md` §Klassifikation, MEDIUM „Werkzeug ohne
  Inventar“ · seit slice-082 (`BEO-ALL/werkzeug-eines-skripts-ohne-inventar`, 4×), und `liegt in`
  `.harness/skills/reviewer.md` §Klassifikation, LOW „Commit löst auf `main` nicht auf“ · seit slice-082
  (`BEO-ALL/review-zitiert-stand-vor-dem-rebase`, 3×). Beide haben kein Gate; das Review hält sie. Benannte Lücke, kein
  Sensor: Dass eine Probe ihre tragenden Stellen hält, zeigt allein eine Mutation von Hand
  (`BEO-ALL/tragende-stelle-ohne-fall`, zuvor verkörpert, mit diesem Slice 10×); die Regel stand im Skill und griff
  erst im zweiten Durchgang (N-1), nicht im Plan.
- **Beobachtungs-Register (`../observations/`):** neue Verzeichnisse
  [`BEO-ALL/stolperdraht-umgehbar-ohne-erzwingung`](../observations/BEO-ALL/stolperdraht-umgehbar-ohne-erzwingung/observation.md)
  und
  [`BEO-ALL/nachweis-deckt-den-baum-nicht-den-commit`](../observations/BEO-ALL/nachweis-deckt-den-baum-nicht-den-commit/observation.md);
  weitere `evidence/slice-082.md` in
  [`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/observation.md),
  [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md),
  [`BEO-ALL/werkzeug-eines-skripts-ohne-inventar`](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/observation.md),
  [`BEO-ALL/review-zitiert-stand-vor-dem-rebase`](../observations/BEO-ALL/review-zitiert-stand-vor-dem-rebase/observation.md)
  und
  [`BEO-ALL/korrektur-erzeugt-neue-luecke`](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/observation.md).
  Kein Zähler gesetzt. Die Ausgänge der beiden gelesenen Klassen stehen in ihren `state.md`.
- **Folge-Slices:** keine angelegt. Offener Punkt ohne Träger: Der Wortlaut „CI auf dem Push“ in
  `.claude/commands/implement-slice.md` und im Kopf von `.claude/hooks/stop-require-gates.sh` nennt ein Netz, das das
  Repo nicht führt; kein Slice in `open/` trägt ihn, die Entscheidung über einen Träger liegt beim Operator.
- **Risiken aus §6:** keine ADR: entfallen. Doku-Weg nach Ort statt Leser, Hash ohne Modus, Tragende Stellen ohne Fall,
  Rand der Endung, Inventar, Hinweis auf `.viper.sh`: eingetreten, behoben. Ausführbit, Modusprüfung ohne gestempelten
  Commit (V-5, benannte Grenze), Stempel auf unsauberem Baum, Klon ohne `make hooks-install` und `--no-verify`: weiter
  offen, Träger in den beiden neuen Verzeichnissen des Registers. „CI auf dem Push“: weiter offen, ohne Träger. Nicht
  in §6 und unverändert: INFO V-8 (Force-Push über die zweite Basis, von Hand geschriebener Nachweis; beide benannt),
  V-9 und V-10 (Messwerte, aneinandergehängte Gründe der Abweisung).
- **Abweichung von §5:** Der Closure-Trigger verlangt eine reviewte Spec-Änderung. Der Satz in der Spezifikation hat
  kein Review nach MR-005; die Nachschau-Verifikation von w2 prüfte ihn ausdrücklich gegen den Hook und fand ihn ohne
  Befund. Das ist der Beleg, und kein Review nach MR-005. Die Lücke ist hier benannt, damit sie nicht als erfüllt
  gelesen wird. Eine Anweisung des Operators zur Closure gibt es dazu nicht.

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
