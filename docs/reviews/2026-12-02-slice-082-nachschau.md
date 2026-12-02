# Review-Report: slice-082, Nachschau — 2026-12-02

**Review-Art:** Code, Nachschau zum ersten Bericht `2026-12-02-slice-082.md` — gegen Plan (§3, §6), Lastenheft, ADRs und
Hard Rules. Nicht geprüft wird gegen die DoD (Verifier) und nicht die Gesamtheit des Slice: geprüft sind allein F-1,
F-2 und F-3 des ersten Berichts, der neue Weg über zwei Basen und die geänderten Zusagen.

**Gegenstand:** `6ffe356..2d00ae4` (Hook, Probe, `repo.mk`, `harness/README.md`, Plan, Spec-Satz in `SPEC-054`).
Maschine w3 hat den Slice gebaut; **der Reviewer hat nicht gebaut**. Auftraggeber w1 hat den ersten Bericht
veranlasst und diese Nachschau beauftragt. Arbeitsbaum: detached auf `2d00ae4`; geändert ist allein dieser Bericht.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Eingangs-Kontext:**

- erster Bericht (F-1 bis F-3 und seine Anlagen), `slice-082` §1 bis §6, Diff `6ffe356..2d00ae4`
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
- `SPEC-054` (Absatz „Stufen vor dem Release“), `harness/README.md` §Sensors und „Nicht behauptet“
- `.githooks/pre-push`, `tools/repo/pre-push-probe.sh`, `tools/harness/record-gates.sh`,
  `tools/harness/working-tree-hash.sh`, `harness/mk/doc-gate.mk`, `.a-check.yml`, `tools/repo/compose-pin-check.sh`

**Methode.** `make pre-push-probe` im Arbeitsbaum: 126 Prüfungen, 0 rot, 5,7 s (Wanduhr). Alles Weitere in
Wegwerfkopien unter dem Scratchpad, nie im Repo und nie gegen `origin`: (a) ein temporäres Repo je Weg mit dem Hook des
Baums, den echten Skripten `working-tree-hash.sh` und `record-gates.sh`, einem `make`-Stub und einem Bare-Repo als
Remote, `git push --dry-run` (git fährt den Hook dabei wie bei einem Push), je Weg frisch kopiert (Anlage A);
(b) ein Klon des Baums mit dem echten d-check und echtem `make docs-check-host`, dazu ein `git worktree` darin
(Anlage A, Nr. 40 bis 44); (c) 47 Mutationen am Hook in einem Klon, je ein voller Lauf der Probe (Anlage B).
`make gates` nicht gefahren; `shellcheck` nicht neu gelaufen. Der Hook wurde nie gegen ein echtes Remote gefahren.

---

## Ergebnis nach den fünf Prüfpunkten

**1. F-1, Doku-Weg nach Ort statt Leser: geschlossen.** Der Hook lässt allein `.md` unter `docs/` und `spec/` und
Markdown der Wurzel durch (Muster `docs/*.md|spec/*.md`, Wurzel `*.md` ohne `/`). Abgewiesen sind, je mit
„ausserhalb des Doku-Wegs“ und ohne Aufruf von `make`: eine neue und eine geänderte Compose-Datei unter
`docs/plan/adr/belege/0023/`, `.kt` unter `spec/`, `.sql` und `.log` unter `docs/`, `docs-site/x.md`, `spec-x/y.md`,
`specs/y.md`, `docs/a.MD`, `docs/a.md.bak`, `docs/md`, `docs/x.md.sh`, `docs/x.md/y.sh`, `NOTES.MD`, `x.md.bak`,
`stempel/x.md`, `src/x.md`, und `src/x⏎docs/y.md`. Durch (mit `make docs-check-host`): `.md` in Tiefe, mit Leerzeichen,
Umlaut und Zeilenumbruch im Pfad, unter `spec/`, `README.md`, ein Wurzel-`Ärger.md`. Das Gegenstück des Befunds trägt:
Im Repo liest kein Gate in `make gates` eine `.md` unter `docs/` oder `spec/` außer dem Doku-Gate selbst — `a-check`
scannt allein `**/*.kt` und `**/*.java`, `compose-pin-check` allein `*compose*.yaml|yml`, keine Test-Quelle und kein
Stempel-Eingang nennt `spec/` oder `docs/`. Offen bleibt der Rand der Endung selbst (N-1).

**2. F-2, Modus und Gitlink: geschlossen für den Hash, mit einer Grenze am Hook selbst (N-2).** Auf beiden Wegen
abgewiesen („Dateimodus“ bzw. „Gitlink oder Symlink“): `chmod +x` an `src/a.kt` und an `docs/a.md`, ein Symlink
`src/a.kt` und `docs/l.md`, ein neuer Gitlink, ein Gitlink im Nachweis mit neuem Stand, ein entfallener Gitlink, ein
Gitlink unter `docs/`. Durch, zu Recht: `chmod +x` gefolgt von `chmod -x` (Baum gleich), ein unverändert mitgeführter
Gitlink bei Doku-Änderung. Ein Rename mit `chmod` innerhalb von `docs/` geht durch den Doku-Weg (Anlage A, Nr. 19):
Der Modus einer neu hinzugekommenen Datei wird nicht geprüft, und der einer Markdown-Datei hat dort keinen Leser.

**3. F-3, Fälle für M22, M27, M40, M26: geschlossen.** `make pre-push-probe` 126 Prüfungen, 0 rot. Alle vier Mutationen
sind rot: M22 (`docs*`) über Fall 11d `docs-site/x.md` (4 Fälle), M27 (ohne `-z`) über Fall 9d (2), M40 (`^0*$`) über
Fall 22b (1), M26 (`^0` ohne Anker) deterministisch über 22c und 22d (6, nicht mehr vom Zufall der SHA abhängig).
Dieselbe Klasse bleibt für die Endung `.md` offen (N-1).

**4. Zwei Basen nacheinander.** Der zweite Versuch hebt die erste Basis nicht aus: Er beginnt erst, wenn die erste
nicht trägt, prüft Modus und Pfadmenge für sich und verlangt beim gestempelten HEAD einen nicht leeren
Unterschied. Geprüft mit echtem `git push` und von Hand gebauten stdin-Zeilen (Anlage A, Nr. 24 bis 39):

- Remote-sha lokal unbekannt: Abweisung nennt `git fetch`; mit Doku seit dem gestempelten HEAD geht der Push über die
  zweite Basis, mit Code nicht.
- Zweig ungleich `main`, mehrere Refs (`main` an erster und zweiter Stelle), Löschen von `main`: unverändert.
- Force-Push, Remote-sha kein Vorfahr: Der Baumvergleich entscheidet; fremder Code auf dem Remote und Doku lokal geht
  über die zweite Basis (INFO-4), fremder Code lokal bekannt ohne Nachweis wird abgewiesen.
- Rebase auf fremden Code mit altem Nachweis: Doku-Weg über die erste Basis, `make docs-check-host` einmal gerufen.
- `make docs-check-host` rot (Stub und echter d-check mit totem Link): Exit 1, „docs-check-host ist rot“; `make` fehlt
  im PATH: Exit 1 mit derselben Meldung.
- Gefälschte vierte Spalte: Ein Wert, den `git rev-parse` als Ausdruck auflöst (`HEAD`, `main`), wird als Basis
  genommen; git selbst liefert dort nur eine Hex-SHA (INFO-2).
- Worktree: Doku-Push aus einem Worktree ohne Nachweis geht, wenn dort d-check und Werkzeugverzeichnis liegen (echter
  `docs-check-host`, grün und rot gefahren); Code aus dem Worktree bleibt abgewiesen. Ein frischer Worktree ohne
  `.harness/state/` scheitert am Doku-Gate, weil `make docs-check-host` die Umgebungsprüfungen mitfährt (N-3).

**5. Zusagen.** Spec-Zeile, README („Nicht behauptet“) und Sensor-Zeilen sagen, was der Hook hält, mit zwei
Abstrichen: Die Modusprüfung des ersten Weges entfällt, wenn der gestempelte Commit fehlt (INFO-1), und die Abweisung
„Moduswechsel am Hook selbst“ löst git bei einem Hook ohne Ausführbit nicht aus (N-2). Der Kommentar zur Abhängigkeit
des Doku-Wegs nennt weniger, als `make docs-check-host` braucht (N-3). Zwei Begründungen nennen Leser, die ich nicht
fand (INFO-3).

---

## Findings

Je Finding: `kategorie` · `quelle` · `pfad` · `befund` · `verifizierbar` · `klasse`.

### N-1 — MEDIUM

- **quelle:** Plan §3 „Benannt statt gebaut“ Nr. 4 und §6 (zweiter Ausgang „behoben“); Reviewer-Skill „Tragende Stelle
  ohne Fall“, „Wächter-Rand“;
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- **pfad:** `.githooks/pre-push` · `docs/*.md|spec/*.md) ;;`
- **befund:** Der Doku-Weg sagt „allein Markdown“ zu und erkennt es an der Endung `.md`; kein Fall der Probe wird rot,
  wenn die Endung weiter oder anders gefasst ist (Mutationen E1 `docs/*.md*`, E2 `docs/*md`, E3 Wurzel `*.md*`, E5 und
  E5b `.MD` erlaubt: je 126 von 126 grün). Die Fälle 11d und 12 nutzen allein ganz andere Endungen (`.yaml`, `.kt`,
  `.sql`, `.log`, `.sh`); kein Fall führt einen Namen, der wie Markdown endet oder beginnt (`.md.yaml`, `.md.bak`,
  `.MD`, `docs/md`). Das ist dieselbe Klasse wie M26 im ersten Bericht, jetzt an der Stelle, die F-1 trägt.
- **szenario:** Wer das Muster aufweitet, etwa auf `.md*` für `.md.tmpl`, öffnet den Doku-Weg für
  `docs/plan/adr/belege/0099/compose.md.yaml`: `compose-pin-check` liest sie (Muster `*compose*.yaml`), ein `image:`
  ohne `@sha256:` bringt `make gates` auf `main` zum Scheitern; die Probe bleibt 126/126 grün. Belegt: der Hook mit E1
  lässt genau diesen Commit durch (Exit 0, „allein Doku“), der Hook des Baums weist ihn ab (Exit 1).
- **verifizierbar:** ja — E1, E2, E3 am Hook, `make pre-push-probe`
- **klasse:** Tragende Stelle ohne Fall (Endung `.md` ohne Rand-Fall)

### N-2 — LOW

- **quelle:** Plan §2 (erster Punkt: „Wechsel von Dateimodus … ab“), §6 („eingetreten, behoben“ für F-2); Plan §3
  „Benannt statt gebaut“ Nr. 6; `harness/README.md` „Nicht behauptet“
- **pfad:** `tools/repo/pre-push-probe.sh` · `20a Modus von .githooks/pre-push von 755 auf 644 seit dem Lauf`
- **befund:** Fall 20a ruft den Hook mit `bash` und sieht die Abweisung; ein echter `git push` erreicht sie nicht: Mit
  `core.fileMode=true` trägt der Baum nach dem Commit mit 644 ebenfalls 644, git ruft den Hook nicht und meldet allein
  `hint: The '.githooks/pre-push' hook was ignored because it's not set as executable` (Exit 0, Push geht durch). Die
  Abweisung greift nur, wenn der Baum das Bit behält (`core.fileMode=false`, belegt) — das ist genau der Fall, den der
  erste Bericht (F-2) als Beispiel nannte. Nr. 6 benennt die Grenze für `pre-push-traeger`, nicht für den
  Moduswechsel als Weg am Hook vorbei; kein Gate führt `pre-push-traeger` oder Fall 19 aus.
- **szenario:** Ein Commit setzt `.githooks/pre-push` versehentlich auf 100644 (etwa von einem Dateisystem ohne
  Ausführbit); jeder spätere Push auf `main` geht ungeprüft durch, ohne dass der Hook, ein Gate oder die Probe es zeigt,
  solange niemand `make hooks-install` oder `make pre-push-traeger` fährt.
- **verifizierbar:** ja — `chmod -x .githooks/pre-push`, committen, `git push --dry-run origin HEAD:main`
- **klasse:** Fall prüft eine Abweisung, die git nicht auslöst

### N-3 — LOW

- **quelle:** AGENTS.md §3.7 (Zusage-Klasse beschreibt, was da ist); Plan §1 (Worktree ohne eigenen Gate-Lauf),
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
- **pfad:** `.githooks/pre-push` · `der Doku-Weg ruft`
- **befund:** Der Kopf nennt als Voraussetzung des Doku-Wegs das d-check aus `make dcheck-fetch`. `make docs-check-host`
  trägt jedoch order-only die Ziele `environment-check`, `environment-check-repo`, `d-check-verify` und
  `build-tools-verify` (`make -pn docs-check-host`): Es braucht auch `.harness/state/tools` (von `./.viper.sh`) und die
  gepinnten JDK, Maven, Gradle, shellcheck und bats. Gefahren: In einem frischen `git worktree` ohne `.harness/state/`
  endet der Doku-Weg mit „UMFELD-BEFUND … d-check · Ist: fehlt“ und „make docs-check-host ist rot“; mit dem d-check
  allein, ohne Werkzeugverzeichnis, mit „build-tools-verify: … .harness/state/tools fehlt“. Die Probe fährt `make` als
  Stub (Fall 26) und bindet den Hook nur über `make -n` (Fall 24) an das Ziel, nicht an seine Voraussetzungen.
- **szenario:** Ein Lauf legt nach `AGENTS.md` §6 einen Worktree an, schreibt Doku und pusht ohne eigenen Gate-Lauf; die
  Abweisung verweist auf „die Befunde oben beheben oder `make gates` fahren“, was dieselbe Umgebung verlangt, und nennt
  `./.viper.sh` nicht.
- **verifizierbar:** ja — `git worktree add`, Doku committieren, `git push --dry-run origin HEAD:main`
- **klasse:** Zusage im Kommentar nennt weniger Voraussetzungen, als das Ziel braucht

### INFO-1 — INFO

- **quelle:** Plan §3 Aufbau Nr. 3 (Fall 20e); `SPEC-054`, `harness/README.md`
- **pfad:** `.githooks/pre-push` · `stempel_lesen || true`
- **befund:** Auf dem ersten Weg läuft die Modusprüfung nur, wenn `gates-passed.head` liegt und der Commit im Repo
  existiert; sonst entscheidet der Hash allein (Fall 20e, „gewollt“). Gefahren: `chmod +x src/a.kt`, committen,
  `gates-passed.head` löschen: Exit 0, „deckt den Inhalt von HEAD“. Spec-Satz und README sagen „nur durch, wenn … kein
  Dateimodus“ ohne dieses „sofern“; der Hook-Kopf sagt es. Erreichbar im Alltag nur, wenn der gestempelte Commit aus dem
  Repo verschwand (Aufräumen nach einem Rebase) oder wer die Nachweis-Dateien schreibt.
- **verifizierbar:** ja
- **klasse:** Absolute Zusage in Spec und README, Einschränkung nur im Hook

### INFO-2 — INFO

- **quelle:** Plan §3 „Seam der Probe“ (der Hook liest keine Umgebungsvariable)
- **pfad:** `.githooks/pre-push` · `git rev-parse --verify -q "${rsha}^{commit}"`
- **befund:** Die vierte Spalte von stdin wird nicht als SHA geprüft, sondern als Revisionsausdruck aufgelöst. Von Hand
  gebaute Zeile mit `HEAD` oder `main` als Remote-Stand: Der Unterschied ist leer, Code seit dem gestempelten HEAD geht
  über den Doku-Weg durch (belegt, Exit 0). `--all`, `HEAD^{tree}`, `DEADBEEF`, eine leere und eine fehlende Spalte
  weist der Hook ab. git selbst liefert dort eine Hex-SHA oder Nullen; erreichbar ist es allein durch einen von Hand
  gerufenen Hook oder ein anderes Werkzeug, das ihn ruft — gleiche Klasse wie `--no-verify`.
- **verifizierbar:** ja
- **klasse:** Eingabe von git nicht auf ihre Form geprüft

### INFO-3 — INFO

- **quelle:** `SPEC-054` (gehört auch zum Spec-Review von w2); AGENTS.md §3.7
- **pfad:** `spec/specification.md` · `diese Menge ist enger als die Ausnahme der Closure`; `.githooks/pre-push` ·
  `ein Beleg-Skript, eine .kt`
- **befund:** Der Spec-Satz begründet die enge Menge damit, dass `make gates` auch `stempel/`, `.claude/` und
  `.harness/` lese. `make -pn gates` nennt keinen Check, der `.claude/` liest (`selbstpruefung` ist kein Gate);
  `.harness/` liest `baseline-verify` (der vendored Baum). Der Hook-Kopf nennt „ein Beleg-Skript“ unter den Dateien,
  die ein Gate lese; ich fand keinen Leser (`belege` kommt in `tools/`, `harness/mk/`, `repo.mk` und `.d-check.yml`
  nicht vor). Die Menge ist damit enger als nötig, nicht zu weit; nur die Begründung trägt nicht überall.
- **verifizierbar:** ja — `grep -rn '\.claude' tools harness/mk repo.mk Makefile`
- **klasse:** Begründung nennt Leser, die es nicht gibt

### INFO-4 — INFO

- **quelle:** Plan §3 „Benannt statt gebaut“ Nr. 5 (Nicht-Fast-Forward weist git ab); Plan §6
- **pfad:** `.githooks/pre-push` · `dem gestempelten HEAD` (zweite Basis)
- **befund:** Mit `git push --force` und einem Remote, der fremden Code trägt, den der lokale Stand nicht kennt, fällt
  die erste Basis (Remote-sha lokal unbekannt oder Code seit ihr) und die zweite (gestempelter HEAD, nur Doku) trägt:
  Der Push geht durch und überschreibt den fremden Code (belegt, zweimal: Remote-sha unbekannt, Remote-sha bekannt
  nach `git fetch` mit Nachweis). Das ist das Verhalten der Basis „was gestempelt ist, ist geprüft“ und die Wirkung
  von `--force`; der Hook prüft, was ankommt, nicht, was verschwindet. Nr. 5 sagt „git weist es ab“ und meint den Push
  ohne `--force`.
- **verifizierbar:** ja
- **klasse:** Hook prüft Zugang, nicht Verlust

### INFO-5 — INFO

- **quelle:** Reviewer-Skill „Tragende Stelle ohne Fall“ (Mutationsprobe auf committetem Stand)
- **pfad:** `tools/repo/pre-push-probe.sh` · `Doku-Weg`
- **befund:** Grün bleiben außer N-1 vier gleichwertige Mutationen (`git diff --raw` ohne `--no-renames` im Modus-Teil:
  die Modi stehen bei einem Rename in derselben Zeile; `^0+$` statt `^0*$` bei der vierten Spalte: leer wird zu
  „lokal nicht vor“ mit gleichem Exit; `--untracked-files=normal`; `make … </dev/null`: stdin ist schon gelesen) und
  die Ankündigungszeile „Nachweis deckt den Inhalt nicht; seit … make docs-check-host laeuft“ (die Fälle suchen die
  Schlusszeile). Keine Zusage hängt daran.
- **verifizierbar:** ja
- **klasse:** gleichwertige Mutation

### INFO-6 — INFO

- **quelle:** AGENTS.md §3.7
- **pfad:** `.githooks/pre-push` · `gruende="${gruende:+$gruende }$VERSUCH_GRUND"`
- **befund:** Die Abweisung hängt die Gründe beider Basen mit einem Leerzeichen an: „… zuerst tools/repo/gradle.sh).
  der Nachweis fehlt (…)“. Der zweite Grund beginnt klein nach einem Punkt; es ändert nichts am Exit und an der
  Fundstelle der Fälle.
- **verifizierbar:** ja
- **klasse:** Meldung aus zwei Gründen ohne Trennung

## Schließung der Findings des ersten Berichts

| Finding | Stand | Beleg |
|---|---|---|
| F-1 Pfadmenge nach Ort | geschlossen | Anlage A Nr. 1 bis 12; Fälle 9d, 11d; Rand der Endung: N-1 |
| F-2 Modus, Gitlink | geschlossen; Grenze am Hook selbst: N-2 | Anlage A Nr. 13 bis 23; Fälle 20a bis 20e, 25h, 25i |
| F-3 Fälle M22, M27, M40, M26 | geschlossen | Anlage B; `make pre-push-probe` 126 von 126 |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Hook, Doku-Weg: Aufruf von `make docs-check-host`, Blockade bei Rot, fehlendes `make` | geprüft, ohne Befund |
| Hook, Basis des Remote: leerer Unterschied, `git fetch`-Hinweis, neuer Ref, Modus, Gitlink | geprüft, ohne Befund |
| Hook, Worktree: Doku geht mit Umgebung, Code bleibt abgewiesen (echter Push, echter d-check) | geprüft, ohne Befund |
| Hook, mehrere Refs, andere Zweige, Löschen von `main`, Tags | geprüft, ohne Befund |
| `repo.mk`: Kommentar zu `pre-push-traeger` („nicht ausführbar … Hinweis“) gegen git 2.53 | geprüft, ohne Befund |
| `harness/README.md` §Sensors, „Nicht behauptet“: keine Bestandszahl, Targets vorhanden | geprüft, ohne Befund |
| Probe: Kopf („einige Sekunden“) gegen 5,7 s | geprüft, ohne Befund |
| Hard Rules `AGENTS.md` §3.1 bis §3.8 gegen den Diff des Hooks und der Probe | geprüft, ohne Befund |

## Anlage A: Wege gegen den Hook

Temporäre Repos; je Weg frisch kopiert. Stand: Remote und Nachweis tragen denselben gegateten Commit S.
„blockiert“ heißt Exit 1, „durch“ Exit 0 mit Aufruf von `make docs-check-host`, soweit nicht anders gesagt.

| Nr. | Weg | Ergebnis |
|---|---|---|
| 1 | neue Compose-Datei, geänderte Compose-Datei ohne `@sha256` unter `docs/plan/adr/belege/0023/` | blockiert |
| 2 | `.kt` unter `spec/`; `.sql` und `.log` unter `docs/` | blockiert |
| 3 | `docs-site/x.md`, `spec-x/y.md` | blockiert |
| 4 | `docs/a.MD`, `docs/a.md.bak`, `docs/md`, `docs/x.md.sh`, `docs/x.md/y.sh` | blockiert |
| 5 | Wurzel: `NOTES.MD`, `x.md.bak` | blockiert |
| 6 | `stempel/x.md`, `src/x.md`, `docs/.github/w.yml` | blockiert |
| 7 | `docs/Übersicht/neue Seite.md`, `spec/Ärger/ö.md`, `spec/a b/c.md` | durch |
| 8 | `docs/Übersicht/neue Seite.kt` | blockiert |
| 9 | Pfad mit Zeilenumbruch: `docs/z⏎z.md` / `docs/z⏎z.sh` / `src/x⏎docs/y.md` | durch / blockiert / blockiert |
| 10 | `README.md`, `Ärger.md`, `docs.md` in der Wurzel | durch |
| 11 | `docs/sub/x.md`, `docs/-x.md`, `docs/.md`, `docs/..md` | durch |
| 12 | Hook mit E1 (`docs/*.md*`): `docs/…/0099/compose.md.yaml` | durch (Hook des Baums: blockiert) |
| 13 | `chmod +x src/a.kt` nach dem Nachweis | blockiert („Dateimodus“, gestempelter HEAD) |
| 14 | `chmod +x docs/a.md`, mit und ohne Remote-Basis (neuer Ref) | blockiert |
| 15 | `src/a.kt` durch Symlink ersetzt; Symlink `docs/l.md` | blockiert („Gitlink oder Symlink“) |
| 16 | neuer Gitlink; Gitlink unter `docs/sub` | blockiert |
| 17 | Gitlink im Nachweis, neuer Stand / entfallen nach dem Nachweis | blockiert / blockiert |
| 18 | Gitlink im Nachweis unverändert, Doku danach | durch |
| 19 | Rename `docs/a.md` nach `docs/b.md` mit und ohne `chmod`; Löschen von `docs/a.md` | durch |
| 19b | Löschen von `src/a.kt`; Rename `src/a.kt` nach `docs/a-kt.md` mit `chmod` | blockiert |
| 20 | `chmod +x`, dann `chmod -x` (Netto null) | durch über den ersten Weg (Hash gleich) |
| 21 | `chmod +x src/a.kt`, `gates-passed.head` gelöscht | durch über den ersten Weg (INFO-1) |
| 22 | `.githooks/pre-push` 755 nach 644 im Commit und im Baum | durch, git ruft den Hook nicht (N-2) |
| 23 | dasselbe mit `core.fileMode=false`, Bit im Baum bleibt | blockiert („Dateimodus“) |
| 24 | Remote-sha lokal unbekannt, `--force`, Doku seit dem gestempelten HEAD | durch (zweite Basis, INFO-4) |
| 25 | wie 24, Code seit dem gestempelten HEAD | blockiert, Meldung nennt `git fetch` |
| 26 | Remote hat fremde Doku, lokal Doku, `--force` | durch |
| 27 | Remote hat fremden Code, lokal bekannt (fetch), kein Nachweis | blockiert |
| 28 | Remote hat fremde Doku, bekannt, kein Nachweis | durch (erste Basis) |
| 29 | Rebase auf fremden Code, Doku obendrauf, Nachweis alt | durch (erste Basis) |
| 30 | `HEAD:feature` mit Code | durch, stumm |
| 31 | `HEAD:feature HEAD:main` und `HEAD:main HEAD:feature`, Code | blockiert / blockiert |
| 32 | `:main` (Löschen) | durch, stumm |
| 33 | `HEAD:main HEAD:feature` und `HEAD:main HEAD:main2`, Doku | durch (je einmal `make`) |
| 34 | Stub `make` mit Exit 1; `make` nicht im PATH | blockiert, „docs-check-host ist rot“ |
| 35 | Hand-stdin, vierte Spalte `HEAD` oder `main` (Code seit dem gestempelten HEAD) | durch (INFO-2) |
| 36 | vierte Spalte `--all`, `HEAD^{tree}`, `DEADBEEF` | blockiert, „liegt lokal nicht vor“ |
| 37 | vierte Spalte fehlt, leer, Nullen | blockiert, nur gestempelter HEAD |
| 38 | vierte Spalte = Code-Commit C, Doku seit C, mit und ohne Nachweis | durch (erste Basis) |
| 39 | ohne Nachweis, vierte Spalte = S, Code zwischen S und HEAD | blockiert |
| 40 | Klon mit echtem d-check, `make docs-check-host` | 517 Dateien, 0 Befunde, 1,9 s |
| 41 | Worktree im Klon, kein `.harness/state/`, Doku | blockiert („UMFELD-BEFUND … d-check fehlt“, N-3) |
| 42 | Worktree, d-check kopiert, Werkzeugverzeichnis verlinkt, Doku | durch, 0 Befunde |
| 43 | wie 42 mit totem Link in `docs/plan/adr/README.md` | blockiert (`target-missing`, „ist rot“) |
| 44 | wie 42 mit Änderung an `tools/repo/gradle.sh` | blockiert („ausserhalb des Doku-Wegs“) |

## Anlage B: eigene Mutationen am Hook

Je eine Änderung am Hook eines Klons (`2d00ae4`), danach ein voller Lauf der Probe; der Hook danach zurückgesetzt.
„rot“ = mindestens ein Fall fällt. Eine Mutation (Modusprüfung des ersten Weges als zwei gestrichene Zeilen) brach die
Syntax und ist als E7 in gültiger Form wiederholt.

| ID | Mutation | Ergebnis |
|---|---|---|
| M22 | `docs/*.md` als `docs*.md` | rot (4) |
| M22b | `docs/*.md` als `docs*` | rot (14) |
| M27 | ohne `-z` und `mapfile -d ''` | rot (2) |
| M40 | Löschausnahme `^0*$` statt `^0+$` | rot (1) |
| M26 | Löschausnahme `^0` ohne Ende-Anker | rot (6), nicht vom Zufall abhängig |
| F1 | Menge nach Ort: `docs/*\|spec/*` | rot (10) |
| F1b | Regel für Unterverzeichnisse (`*/*`) entfällt | rot (20) |
| E1 | `docs/*.md*` und `spec/*.md*` | **grün** (N-1) |
| E2 | `docs/*md` und `spec/*md` | **grün** (N-1) |
| E3 | Wurzel `*.md*` | **grün** (N-1) |
| E5, E5b | `.MD` erlaubt (unter `docs/`, `spec/`, Wurzel) | **grün** (N-1) |
| E6 | neue Datei zählt als Moduswechsel | rot (21) |
| E6b | gelöschte Datei zählt als Moduswechsel | rot (1, Fall 14) |
| E7 | Ergebnis der Modusprüfung des ersten Weges ignoriert | rot (2) |
| E8 | Ergebnis der Modusprüfung in der Basis ignoriert | rot (2) |
| Basis | Modusprüfung in der Basis nicht gerufen | rot (2) |
| E10 | Remote-Basis trägt nie | rot (7) |
| E11 | zweite Basis ohne `stempel_lesen` | rot (9) |
| E12 | Gründe beider Basen nicht fortgeschrieben | rot (21) |
| E13 | Prüfung „Arbeitsbaum sauber“ entfällt | rot (3) |
| E15 | `*/*` vor `docs/*.md` | rot (15) |
| gitlink / symlink / modus | je ein Zweig der Fallunterscheidung entfällt (4 Mutationen) | rot (1 bis 3) |
| `000000`-Zweig | gelöschte Datei fällt aus der Ausnahme (Fall 14, nur über die Meldung) | rot (1) |
| Basis | Remote-Basis ignoriert; vierte Spalte nicht gereicht (2) | rot (12 je) |
| Basis | Hinweis `git fetch`; Prüfung `rev-parse` der Remote-sha entfällt (2) | rot (1, 2) |
| Basis | leerer Unterschied immer gültig; nie gültig; zweite Basis entfällt (3) | rot (2, 1, 41) |
| Basis | gestempelter HEAD: leerer Unterschied gilt | rot (2) |
| Rand | `--no-renames` beim Namensvergleich; Wurzel-Regel; `--untracked-files`; Index-Flags (5) | rot (1 bis 2) |
| Rest | `docs-check-host` nicht gerufen; `read -ra` statt Teilung an Einzelzeichen (2) | rot (9, 1) |
| gleichwertig | `--raw` ohne `--no-renames`; `^0+$`; `--untracked-files=normal`; `</dev/null` (4) | **grün**, INFO-5 |
| E14 | Ankündigungszeile des Doku-Wegs entfällt | **grün**, INFO-5 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 6 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (Endung) · Fall prüft eine Abweisung, die git nicht
auslöst · Zusage im Kommentar nennt weniger Voraussetzungen · Absolute Zusage in Spec und README · Eingabe von git nicht
auf ihre Form geprüft · Begründung nennt Leser, die es nicht gibt · Hook prüft Zugang, nicht Verlust

## Verdikt

**Merge-blockierend:** nein. F-1, F-2 und F-3 sind in der Sache geschlossen: Die Pfadmenge ist `.md`, der Modus- und
Gitlink-Wechsel wird auf beiden Wegen abgewiesen, M22, M27, M40 und M26 färben die Probe rot. Der zweite Versuch auf der
gestempelten Basis hebt die erste Basis nicht aus; Nicht-Doku kommt über den Doku-Weg nur durch, wenn der Remote sie
schon trägt oder der gestempelte HEAD sie trug. Offen ist N-1: Der Rand der Endung, auf der die Antwort auf F-1 steht,
hat keinen Fall; er gehört vor die Closure von `slice-082`, wie F-3 es tat. N-2 und N-3 brauchen eine benannte Grenze
bzw. eine genauere Zeile im Kopf des Hooks.

**Übergabe:** Findings an den Implementer (w3); N-1 mit seinen drei Mutationen schließt die Probe. INFO-3 geht
zusätzlich an w2 (Begründung im Spec-Satz). Die Finding-Klassen gehen in die Closure-Notiz §7 von `slice-082`. Dieser
Report ersetzt keine Verifikation gegen die DoD.
