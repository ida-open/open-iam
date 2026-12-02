# Verifikation slice-082: pre-push-Hook für den Hauptzweig — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Zusage in `SPEC-054`, nicht gegen den Diff; das hat das Review getan.

**Gegenstand:** slice-082 mit Bau `bcb7461` bis `7346b02`, Plan-Stände bis `2d00ae4`, Spec-Commits `8a852ed`,
`0a291c2` und `6cb8415`, dazu die Einarbeitung von N-1 bis N-3 in `49eb578` und `79017aa`.

**Zwei Stände:** Angefangen habe ich auf `origin/main` `ebdcbdc` (Hook und Probe wie in der Nachschau, 126 Prüfungen).
**Die Urteile gelten auf `79017aa`** (Arbeitsbaum `verif-082`, nach `git rebase origin/main`; Hook
`.githooks/pre-push` mit geändertem Kopf, Probe mit 142 Prüfungen). Die Befunde V-2 bis V-4 sind unten auf beiden
Ständen belegt; wo nichts steht, gilt der Beleg auf beiden. Eine Implementer-Datei liegt nicht vor; die Behauptung
sind die DoD, die Commit-Folge und die beiden Berichte unter `docs/reviews/`. §7 des Slice steht auf „offen bis zur
Closure“.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2.

**Vorbehalt:** Gebaut hat slice-082 die Maschine w3, reviewt hat w1
([Review](2026-12-02-slice-082.md), [Nachschau](2026-12-02-slice-082-nachschau.md)). Diese Maschine (w2) hat nicht
mitgebaut, den Fund zum Worktree-Fall geliefert und die Spec-Zeile gegengelesen; an Hook, Probe und Plan hat sie keinen
Anteil. Der Hook ist hier also nicht gegen eigenen Code geprüft, die Spec-Zeile aber gegen eine Lesart, die diese
Maschine mitgeprägt hat. Der Spec-Satz ist nicht Gegenstand dieser Verifikation, allein seine Zusage gegen den Hook.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-082-pre-push-hook-fuer-main.md` (§1 bis §8)
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a);
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md);
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md); `SPEC-054` (Absatz „Stufen vor dem
  Release“)
- `.githooks/pre-push`, `tools/repo/pre-push-probe.sh`, `repo.mk` (`pre-push-probe`, `pre-push-traeger`,
  `hooks-install`), `tools/harness/record-gates.sh`, `tools/harness/working-tree-hash.sh`,
  `.claude/hooks/stop-require-gates.sh`, `harness/README.md` §Sensors und „Nicht behauptet“
- die Inventare `tools/harness/environment-inventory.txt` und `tools/repo/environment-inventory.txt`;
  `AGENTS.md` §3.1 bis §3.8

## Urteil

**Die DoD ist teilweise erfüllt, der Hook selbst hält seine Zusage.** Auf 53 eigenen Fällen mit echtem `git push`
gegen Bare-Repos, auf beiden Ständen gleich, weist er ab und lässt durch, was Spec-Zeile und DoD-Punkt 1 sagen, mit
Ausnahme von V-5 (Modusprüfung entfällt ohne gestempelten Commit, im Alltag selten). Auf `79017aa` färbt jede der
vierzehn eigenen Mutationen die Probe rot; auf `ebdcbdc` blieben die zwei Mutationen der Endung grün. N-1 ist
geschlossen. `make gates` ist grün (Exit 0, 46,2 s auf `79017aa`; 71,6 s auf `ebdcbdc`), `make pre-push-probe` ist
grün (142 Prüfungen, 0 rot, 12,5 s).

**Nicht erfüllt ist** der Punkt „drei Durchstich-Targets mit Exit 0“: kein Beleg, hier auf Anordnung nicht gefahren
(V-1, MEDIUM, [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). Teilweise
erfüllt sind die Punkte, an denen N-2 und N-3 hängen: Der Fall mit echtem Push (27a, 27b) und die Voraussetzungen des
Doku-Gates im Hook-Kopf und in §3 liegen vor; die Grenze „Hook ohne Ausführbit“ steht aber nur im Plan (V-3), und die
Abweisung nennt die Umgebung nicht (V-4). Offen sind außerdem die Closure-Pflichten, die §7 selbst „offen bis zur
Closure“ nennt: kein DoD-Haken gesetzt, Closure-Notiz, Beobachtungs-Register, Spec-Review des Satzes.

**Kein HIGH.** Ein MEDIUM (V-1), vier LOW (V-3 bis V-6, dazu V-7), drei INFO; V-2 ist geschlossen.

## DoD je Punkt

| DoD-Punkt (§2) | Urteil | Beleg |
|---|---|---|
| **1** Hook ausführbar, lässt `main` nur durch, wenn HEAD, sauber, Hash gleich; oder Doku-Weg; Modus, Symlink, Gitlink ab; andere Refs und Löschen ohne Prüfung; Fehler = Exit 1; je Prüfung ein Fall | **bestätigt mit Abstrich** (V-5) | `git ls-files -s`: `100755`. Eigene Fälle (Anlage): kein Nachweis 1; Nachweis auf anderem Inhalt 1; passender Nachweis 0, Remote trägt HEAD (a1 bis a3); `HEAD~1:main` und `other:main` mit HEAD ungleich 1 „nicht HEAD“ (g4, d8); uncommitteter Baum, `showUntrackedFiles=no`, `assume-unchanged` je 1 (g1 bis g3); Modus, Symlink, Gitlink neu je 1 auf beiden Wegen (c2 bis c6b); Löschen von `main`, `feature`, `main2`, Tag je 0 (d1, d2, d4, d11); feature und `main` in einem Push 1 (d9, d9b); `sha256sum` Exit 3 und entfernter Trap: die Probe wird rot (M9). V-5: Modusprüfung des ersten Weges entfällt ohne gestempelten Commit, der Text von DoD und Spec ist unbedingt. Rand der Endung: auf `79017aa` mit Fällen in 11d, M1 und M2 rot (V-2 geschlossen) |
| **1** Doku-Weg: allein `.md` unter `docs/`, `spec/`, Wurzel; `make docs-check-host` grün | **bestätigt** | 32 von 32 Pfadfällen wie erwartet (b.sh, Anlage): `.md` in Tiefe, Umlaut, Leerzeichen, Zeilenumbruch, `docs/x.md/y.md`, `.md` in der Wurzel, Löschen: Doku-Weg, `make` einmal gerufen. Abgewiesen ohne Aufruf von `make`: Compose-Datei unter `docs/plan/adr/belege/`, `.kt`, `.sql`, `.log`, `docs-site/x.md`, `specs/y.md`, `docs/a.MD`, `docs/a.md.bak`, `docs/md`, `compose.md.yaml`, `harness/`, `stempel/`, `tools/`, `.claude/`, `src/x.md`, Zeilenumbruch `src/zeile⏎docs/zwei.md`, Verschiebung `src/` nach `docs/`. `make` rot: Exit 1 „docs-check-host ist rot“ (a4b). Worktree ohne Nachweis: Doku 0, Code 1 (e1, e2), aber V-4 |
| **1** Endung genau `.md` (Auftrag w2, `79017aa`) | **bestätigt** | Eigene Fälle abgewiesen mit „ausserhalb des Doku-Wegs“, `make` nicht gerufen: `compose.md.yaml`, `x.mdx`, `docs/md`, `docsmd`, `x.markdown`, `README.md.bak`, `x.MD`, `docs/x.MD`, `spec/z.markdown`, `docs/.md.yaml`, `docs/x.md.tmpl`, `docs/x.md~`; Gegenprobe `docs/x.md`, `README.md`, `spec/q.md` über den Doku-Weg |
| **2** `make pre-push-probe` gegen echtes temporäres Repo, ohne Netz und Docker, echter `record-gates.sh`, echter `git push`; `make hooks-install` stellt Ausführbarkeit her | **bestätigt** | `make pre-push-probe`: Exit 0, `142 Pruefungen, 0 rot`, 12,5 s (`ebdcbdc`: 126, 11,1 s). Die Probe fährt `record-gates.sh` und `git push` (Fälle 17, 18, 26, 27 im Lauf). `hooks-install: pre-push-traeger`; im Klon: Ausführbit entfernt, `make pre-push-traeger` und `make hooks-install` setzen `rwxrwxr-x`. Ohne das Bit ruft git den Hook nicht; Fall 27b der Probe und mein Fall N-2b belegen es (V-3) |
| **3** `harness/README.md` nennt den Hook mit Grenzen; Satz zur Spezifikation als eigener Commit, Review steht aus | **bestätigt** | README §Sensors (`make pre-push-probe`, `make pre-push-traeger`) und „Nicht behauptet“: Stolperdraht, `--no-verify`, Klon ohne `make hooks-install`, Commit auf lokalem `main`, Nachweis von Hand. Spec-Satz in eigenen Commits `8a852ed`, `0a291c2`, `6cb8415` (je nur `spec/specification.md`). Review des Satzes steht aus, wie die DoD sagt; ein Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) liegt nicht vor |
| **4** `make gates` grün; `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` Exit 0 ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | **`make gates` bestätigt; Durchstich nicht belegt** (V-1) | `make gates` auf `79017aa`: Exit 0, 46,2 s Wanduhr (`ebdcbdc`: Exit 0, 71,6 s); `26 von 28 stempelbaren Einheiten uebernommen`, `compose-pin-check: 11 Image-Zeile(n)`, `solid-check … 0 FAIL`, `stempel-check: Selbstprobe und Stempel gueltig`. Der Diff berührt `.githooks/`, `tools/` und `harness/`: die drei Durchstich-Targets sind Pflicht, auf Anordnung nicht gefahren; im Plan steht kein Beleg |
| **5** Review durchgeführt, Report liegt vor, kein Self-Review | **bestätigt; N-1 und N-3 im Hook geschlossen, N-2 teilweise** | [Review](2026-12-02-slice-082.md) und [Nachschau](2026-12-02-slice-082-nachschau.md) von w1, Bau w3. F-1 bis F-3 hier geschlossen belegt (Mutationen M11, M6, M10, M14); Stand von N-1 bis N-3 siehe unten |
| **6** Doku-Update | **bestätigt** | `harness/README.md` (siehe Punkt 3), `SPEC-054`, Plan §3 |
| **7** Closure-Notiz mit Lerneintrag | offen bis Closure | §7: „offen bis zur Closure“ |
| **8** Beobachtungs-Register fortgeschrieben | offen bis Closure | §7 offen; Verzeichnis `docs/plan/planning/observations/BEO-ALL/` ohne Eintrag zu slice-082 |
| **9** Jedes Risiko aus §6 trägt einen Ausgang | **bestätigt, Plan nicht fortgeschrieben** (V-7) | Alle sieben Risiken tragen einen Ausgang (entfallen, eingetreten und behoben, weiter offen, Folge). N-1 bis N-3 stehen in §3 („Benannt statt gebaut“ Nr. 6 und 9, Fall 23, Fall 27), nicht in §6 |
| **10** Drei Paarungen (Anker, Folge-Slice, Register) | offen bis Closure | Zwei Ausgänge „weiter offen → Beobachtung“ und ein „Folge: Wortlaut nachziehen“ warten auf die Closure |

Kein DoD-Haken ist gesetzt; der Slice liegt in `in-progress/`.

## Sensoren und Proben

Alle Läufe im Arbeitsbaum `verif-082`, bis zu den Mutationen auf `ebdcbdc`, danach auf `79017aa`; Proben allein in
Wegwerf-Repos und Bare-Repos unter dem Scratchpad, nie gegen `origin`. Jede Mutation am Hook mit `git checkout --
.githooks/pre-push` zurückgesetzt, danach `git status` leer. Exit: `make` meldet ein gescheitertes Target mit 2, der
Exit der Probe steht dahinter.

| Befehl bzw. Probe | Erwartet | Exit | Maßgebliche Zeilen |
|---|---|---|---|
| `make gates` `ebdcbdc` | grün | 0 | 71,6 s; `26 von 28 …`, `gesamt: 0 Befund(e)`, `solid-check: 8 Befund(e), davon 0 FAIL` |
| `make gates` `79017aa` | grün | 0 | 46,2 s, Gradle übernimmt Stempel |
| `make pre-push-probe` | grün | 0 | `ebdcbdc`: 126 Prüfungen, 11,1 s; `79017aa`: `142 Pruefungen, 0 rot`, 12,5 s (die Nachschau maß 5,7 s) |
| `shellcheck -x` auf Hook und Probe | ohne Befund | 0 | keine Ausgabe |
| Eigene Fälle a bis i | wie die Zusage | – | 53 Fälle, siehe Anlage; abweichend allein i1 und i2 (V-5) und f1 (V-3) |
| `make pre-push-traeger`, `make hooks-install` im Klon ohne Ausführbit | Bit gesetzt | 0 | `rwxrwxr-x` |
| echter Push aus einem Klon ohne `.harness/state/`, beide Stände | rot mit Grund | 1 | `UMFELD-BEFUND … d-check · Ist: fehlt`, `make docs-check-host ist rot` (V-4) |
| N-2a: Index 644, Baum 755, `core.fileMode=false`, echter Push | Hook läuft, weist ab | 1 | „Dateimodus“ |
| N-2b: Standard, Hook im Baum 644, echter Push von Code ohne Nachweis | git ruft den Hook nicht | 0 | `hook was ignored because it's not set as executable`, Push geht ungeprüft durch |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | Exit 0 | – | nicht gefahren (V-1) |

**Eigene Mutationen am Hook** (`make pre-push-probe` danach; `rot` zählt die roten Prüfungen von 126):

| Mutation | Probe | Erste rote Prüfung |
|---|---|---|
| M3 Prüfung `git status` entfällt | 3 rot | 5a „nicht sauber“ |
| M4 Vergleich der gepushten SHA mit HEAD entfällt | 4 rot | 4 „nicht HEAD“ |
| M5 Hash-Vergleich immer wahr | 36 rot | 2 „traegt“ |
| M6 Modusprüfung im Doku-Weg entfällt | 2 rot | 25h Modus gegenüber dem Remote |
| M7 Ergebnis von `make docs-check-host` ignoriert | 9 rot | 9a |
| M8 `--untracked-files=all` zu `=no` | 2 rot | 5b |
| M9 `EXIT`-Trap entfällt | 1 rot | 16 `sha256sum` Exit 3 |
| M10 `break` nach der ersten Zeile mit Ziel `main` | 74 rot | 1 |
| M11 Pfadmenge nach Ort (`docs/*\|spec/*` statt `*/*`) | 20 rot | 11d `docs-site/x.md` |
| M12 Modusprüfung auf dem ersten Weg entfällt | 2 rot | 20a |
| M13 Index-Flags nur `S`, nicht Kleinbuchstaben | 1 rot | 21b |
| M14 Nullen-Regel `^0*$` statt `^0+$` | 1 rot | 22b |
| M1 Endung `docs/*.md*\|spec/*.md*` | `ebdcbdc`: **0 rot, 126 von 126**; `79017aa`: 4 rot | 11d `compose.md.yaml` |
| M2 Endung `docs/*md\|spec/*md` | `ebdcbdc`: **0 rot**; `79017aa`: 2 rot | 11d `docs/md` |
| M2b Endung ohne Rücksicht auf Groß-/Kleinschreibung (`.[mM][dD]`) | `79017aa`: 2 rot | 11d `docs/x.MD` |
| E3 Wurzel `*.md*` | `79017aa`: 2 rot | 11d `README.md.bak` |

Auf `ebdcbdc` fing die Probe zwölf von vierzehn; nicht gefangen waren M1 und M2 (N-1). Auf `79017aa` fängt sie alle
vierzehn und die zwei neuen (M2b, E3); M3, M12 und M14 wurden dort wiederholt und bleiben rot (3, 3 und 1 rot). Eine
Mutation „ohne `-z`“ und „`docs*` ohne Schrägstrich“ habe ich nicht neu gefahren; die Nachschau belegt sie rot (M27,
M22), und M11 deckt dieselbe Stelle.

## Plan gegen Code

| Plan-Stelle | Code | Ergebnis |
|---|---|---|
| §3 Tabelle: Hook, Probe, `repo.mk`, `harness/README.md`, `spec/specification.md`, `stempel/*` | jede Datei wie genannt; Diff `6ffe356..ebdcbdc` berührt allein Hook, Probe, `repo.mk`, README | konform; „24 Dateien“ unter `stempel/` ist überholt, heute 28 Einheiten (V-9) |
| §3 Aufbau Nr. 1 und 2 (gepusht ist `rev-parse HEAD`, `status --untracked-files=all`, `ls-files -v`) | `main_pruefen`, wie beschrieben | konform (g1 bis g4) |
| §3 Aufbau Nr. 3 (erster Weg, Modus gegen gestempelten Commit, Hash) | `main_pruefen`, `modus_grund` | konform; Abweichung: ohne gestempelten Commit keine Modusprüfung, im Plan als „Fall 20e“ benannt, in Spec und README nicht (V-5) |
| §3 Aufbau Nr. 4 (Doku-Weg, zwei Basen, `-z`, `--no-renames`) | `doku_weg`, `basis_versuch` | konform (b.sh, c.sh) |
| §3 „Seam der Probe“ (keine Umgebungsvariable im Hook) | Hook liest keine | konform |
| §3 Fälle 1 bis 26 | `pre-push-probe.sh`, 126 Prüfungen | konform bis auf den Rand der Endung (V-2); Fall 20a prüft eine Abweisung, die git bei fehlendem Ausführbit nicht auslöst (V-3) |
| §3 „Benannt statt gebaut“ Nr. 6 (Ausführbarkeit belegt ein Lauf im Klon) | `pre-push-traeger` | konform, hier im Klon belegt |
| §3 „Benannt statt gebaut“ Nr. 8 (Zeit) | Probe 11,1 s | abweichend (V-9, INFO) |
| §3 „Benannt statt gebaut“ Nr. 9 (Inventar: `mapfile -d` ab 4.4, `readlink`) | Inventare unverändert | Plan benennt, §6 trägt keinen Ausgang (V-6) |
| §6 zweiter Ausgang „eingetreten, behoben“ (Doku-Weg nach Ort) | Menge nach Endung | behoben für die Orte; der Rand der Endung ist ohne Fall (V-2) |
| §6 dritter und vierter Ausgang | Fälle 20, 9d, 11d, 22 | konform |
| §6 Folge-Fund „CI auf dem Push“ in `implement-slice.md` und Stop-Hook | `.claude/hooks/stop-require-gates.sh` Kopf nennt es weiter | als Folge vorgesehen, Closure legt den Slice an; hier unverändert |
| §1 Out-of-Scope: kein Gate für den Hook, kein Server-Hook, kein anderer Hauptzweig | `GATE_CHECKS` unverändert, `pre-push-probe` kein Gate | konform |

## Kopplung und Hard Rules

| Prüfpunkt | Ergebnis |
|---|---|
| Kopplung an `record-gates.sh` | konform: `DIFFSHA` und `HEADSTEMPEL` nennen dieselben zwei Dateien; `record-gates.sh` und `working-tree-hash.sh` sind seit `6ffe356` unverändert. Die Probe schreibt den Nachweis mit dem echten `record-gates.sh`, ein Umbenennen der Dateien dort färbte Fall 1 rot. Eigene Proben a3, g8b, g8c mit demselben Skript |
| Kopplung an den Stop-Hook | konform: derselbe Hash (`bash tools/harness/working-tree-hash.sh`) und dieselben zwei Dateien (`stop-require-gates.sh` Zeilen 31, 32, 84); der Stop-Hook wurde nicht berührt |
| Inventar (`AGENTS.md` §3.1) | abweichend: V-6. `make environment-check-repo` ist grün, weil es `readlink` und `dirname` nicht kennt |
| `AGENTS.md` §3.2 Suppression | konform: keine Inline-Suppression; `shellcheck -x` ohne Befund |
| `AGENTS.md` §3.3 git mv | konform: kein Move im Diff des Hooks |
| `AGENTS.md` §3.4 Sicht | konform: `spec/architecture.md` nicht berührt |
| `AGENTS.md` §3.5 Accepted-ADRs | konform: keine ADR im Diff |
| `AGENTS.md` §3.6 Gates nicht lockern | konform: der Hook fügt eine Prüfung hinzu, `GATE_CHECKS` unverändert |
| `AGENTS.md` §3.7 Kommentare | konform bis auf eine Stelle: der Kopf nennt als Voraussetzung des Doku-Wegs weniger, als das Ziel braucht (V-4); die Meldungen sind ASCII |
| `AGENTS.md` §3.8 Stempel | konform: alle Stempel kommen aus `make test`/`make gates` (`5345e21`); `git status` nach `make gates` leer |
| SOLID-Schwellen | nicht anwendbar: `make solid-check` prüft 82 Kotlin- und 0 Java-Dateien, kein Shell. Längste Hook-Funktion 31 Zeilen (`doku_weg`), Probe ein flaches Skript von 581 Zeilen |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | MEDIUM | Der Diff berührt `.githooks/`, `tools/` und `harness/`; DoD Punkt 4 und [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangen Exit 0 von `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf dem verifizierten Stand. Kein Beleg im Plan, hier auf Anordnung nicht gefahren. Der Hook berührt keinen Durchstich-Pfad; die Pflicht hängt an den Pfaden, nicht an der Wirkung | DoD §2 Punkt 4 | `docs/plan/planning/in-progress/slice-082-pre-push-hook-fuer-main.md` |
| V-2 | geschlossen | Der Rand der Endung (Nachschau N-1) hat auf `79017aa` Fälle: 11d führt `compose.md.yaml`, `x.mdx`, `docs/md`, `docsmd`, `x.markdown`, `README.md.bak`, `x.MD`; M1, M2, M2b und E3 färben die Probe rot (auf `ebdcbdc` M1 und M2 grün, 126 von 126). Eigene Fälle: zwölf Namen abgewiesen, drei Gegenproben über den Doku-Weg (N-1-Block der Anlage). Plan §3 Fall 23 nennt die Fälle | DoD §2 Punkt 1, Nachschau N-1 | `tools/repo/pre-push-probe.sh` · Fall 11d |
| V-3 | LOW | Teilweise geschlossen (Nachschau N-2). Fall 27a belegt mit echtem Push, dass der Hook bei Index 644 und Baum 755 (`core.fileMode=false`) läuft und abweist (eigener Fall N-2a: Exit 1, „Dateimodus“); Fall 27b und mein N-2b belegen, dass ein Hook ohne Ausführbit im Baum nicht gerufen wird und ein Push von Code ohne Nachweis ungeprüft durchgeht (Exit 0, git meldet allein „hook was ignored“). Plan §3 „Benannt statt gebaut“ Nr. 6 benennt das ehrlich. Der Hook-Kopf (GRENZEN), `harness/README.md` („Nicht behauptet“) und `SPEC-054` nennen die Grenze nicht; sie sagen allein „ein Klon ohne `make hooks-install` trägt ihn nicht“. Wer `make hooks-install` fährt, bekommt das Bit (`pre-push-traeger`), kein Gate hält es (Fall 19 der Probe ist kein Gate) | DoD §2 Punkt 2, Nachschau N-2 | `.githooks/pre-push` · GRENZEN; `harness/README.md` |
| V-4 | LOW | Teilweise geschlossen (Nachschau N-3). Der Hook-Kopf (`ABHAENGIGKEIT`) und §3 Nr. 9 nennen auf `79017aa` `environment-check`, `environment-check-repo`, `d-check-verify`, `build-tools-verify` (gleich der Voraussetzungen-Liste von `make -pn docs-check-host`), d-check, `.viper.sh` und den frischen Worktree. Echter Push in einem frischen Klon ohne `.harness/state/`: rot, Exit 1, mit dem Grund von make (`d-check · Ist: fehlt`). Offen: Die Abweisung des Hooks rät weiter „die Befunde oben beheben oder make gates fahren“, was dieselbe Umgebung verlangt, und nennt `./.viper.sh` nicht; README und Spec sagen nicht, dass der Doku-Weg die Werkzeuge des Rechners braucht | Plan §1, `AGENTS.md` §3.7, Nachschau N-3 | `.githooks/pre-push` · `abweisen "make docs-check-host ist rot."` |
| V-5 | LOW | DoD Punkt 1, `SPEC-054` und README sagen unbedingt, der Hook weise auf beiden Wegen einen Wechsel von Dateimodus, Symlink oder Gitlink seit der Basis ab. Auf dem ersten Weg läuft die Prüfung nur, wenn `gates-passed.head` liegt und der Commit im Repo ist. Beleg: `chmod +x src/a.kt`, committen, Nachweis schreiben, `gates-passed.head` löschen oder auf einen unbekannten Commit setzen: Exit 0 „deckt den Inhalt von HEAD“ (i1, i2). Der Plan nennt es Fall 20e „gewollt“, der Hook-Kopf sagt es nicht ausdrücklich. Im Alltag erreichbar, wenn der gestempelte Commit aus dem Repo verschwand. Nachschau INFO-1; hier LOW, weil die DoD-Zeile unbedingt lautet | DoD §2 Punkt 1, `SPEC-054` | `.githooks/pre-push` · `stempel_lesen \|\| true` |
| V-6 | LOW | Inventar (`AGENTS.md` §3.1, [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)): Der Hook nutzt `mapfile -d` (bash ab 4.4), das Inventar fordert `bash` 4.0; `readlink` im Hash-Skript, auf dem der Hook jetzt beruht, und `dirname` in der Probe stehen in keinem Inventar. Der Plan nennt `mapfile` und `readlink` unter „Benannt statt gebaut“ Nr. 9, trägt aber keinen Ausgang; `dirname` fehlt auch dort. Ein Rechner mit bash 4.0 bis 4.3 weist jeden Push auf `main` mit „Fehler im Hook“ ab (fail-closed) | `AGENTS.md` §3.1, Plan §3 Nr. 9 | `tools/repo/environment-inventory.txt` |
| V-7 | LOW | Der Plan ist nach der Nachschau in §3 nachgeführt (Fälle 23 und 27, Nr. 6 und 9), §6 trägt keinen Ausgang für N-2 (Grenze nur im Plan) und keinen für V-5 und V-6; §6 nennt F-1 „behoben“, ohne den Rand der Endung zu erwähnen. Die Closure-Pflicht „jedes Risiko trägt einen Ausgang“ ist für die bisherigen sieben erfüllt | DoD §2 Punkt 9 | `docs/plan/planning/in-progress/slice-082-pre-push-hook-fuer-main.md` §6 |
| V-8 | INFO | Zwei Zusagen sind mit der Spec zu lesen, nicht mit dem Hook: Die enge Menge begründet `SPEC-054` mit Lesern in `.claude/` und `.harness/`; Nachschau INFO-3 fand keinen Gate-Leser in `.claude/`. Ein Force-Push mit fremdem Code auf dem Remote passiert den Hook über die zweite Basis (INFO-4 der Nachschau, ein Fall d14 mit Doku hier: Exit 0). Von Hand geschriebene `gates-passed.diffsha` allein reicht für den ersten Weg (i4); beides ist als Grenze benannt (§3 Nr. 2, README) | Nachschau INFO-3, INFO-4 | `spec/specification.md` · `SPEC-054` |
| V-9 | INFO | Messwerte und überholte Zahlen: Probe 11,1 s hier gegen 3 bis 4 s in §3 Nr. 8 (Nachschau 5,7 s; die Last liegt in `sys`, 9,7 s); `make gates` 71,6 s; §3 nennt „24 Dateien“ unter `stempel/`, heute 28 Einheiten | Plan §3 | `docs/plan/planning/in-progress/slice-082-pre-push-hook-fuer-main.md` |
| V-10 | INFO | Die Meldung der Abweisung hängt die Gründe beider Basen mit einem Leerzeichen aneinander (Nachschau INFO-6); unverändert | Nachschau INFO-6 | `.githooks/pre-push` · `gruende=` |

### Aus der Nachschau: Stand auf `79017aa`

| Finding | Stand | Beleg |
|---|---|---|
| N-1 MEDIUM (Rand der Endung) | **geschlossen** | M1, M2, M2b, E3 rot; zwölf eigene Namen abgewiesen (V-2) |
| N-2 LOW (Fall 20a, Ausführbit) | **teilweise**: Fall 27 vorhanden, Grenze nur im Plan | N-2a, N-2b; Hook-Kopf, README und Spec nennen sie nicht (V-3) |
| N-3 LOW (Voraussetzungen des Doku-Wegs) | **im Hook-Kopf und in §3 geschlossen**, Abweisungstext offen | Klon ohne `.harness/state/`: rot mit Grund (V-4) |
| INFO-1 | offen, reproduziert auf `79017aa` | i1, i2 (V-5) |
| INFO-2 bis INFO-6 | unverändert | Hook-Logik seit `7346b02` unverändert, allein der Kopf geändert |

## Nicht geprüft

- `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` (V-1); Docker lief nicht.
- Ein Push gegen ein Remote über ein Netz (`ssh`, `https`); alle Proben nutzen Bare-Repos im Dateisystem. Das Format von
  stdin ist dasselbe, die Rechte des Servers nicht.
- Ein Server-Hook und CI: das Repo führt keinen, der Slice baut keinen.
- Ein Windows- oder macOS-Rechner (bash 3.2, `sha256sum` fehlt dort); allein die Inventar-Zeilen (V-6) sagen etwas.
- Der Doku-Weg mit einem echten `make docs-check-host` im Worktree mit vollständiger Umgebung: die Nachschau belegt ihn
  grün und rot; hier lief `make` als Stub und einmal echt in einem Klon ohne Umgebung (V-4).
- Die Mutationen „ohne `-z`“ und „`docs*`“ am Hook (die Nachschau belegt sie, M11 deckt die Stelle).
- Ein Push mit `--no-verify` und der Rest der Stolperdraht-Grenzen: als Grenze benannt, nicht als Zusage geprüft.
- Die Wahrheit der Spec-Begründung („`make gates` liest `.claude/`“): Nachschau INFO-3, hier nicht nachgemessen.
- Inhalt des Spec-Satzes gegen Lastenheft und Architektur: ein Spec-Review nach
  [MR-005](../../harness/conventions/MR-005-spec-review.md) steht aus.

## Offen bis Closure

- DoD Punkt 4: Exit 0 der drei Durchstich-Targets auf dem Closure-Stand (V-1).
- Die Grenze „Hook ohne Ausführbit“ in Hook-Kopf, README oder Spec (V-3); die Abweisung des Doku-Weges mit Hinweis auf
  `./.viper.sh` (V-4); Ausgänge für V-5 bis V-7 in §6.
- Review des Spec-Satzes (`SPEC-054`), Voraussetzung des Closure-Triggers in §5.
- Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Paarungen, Finding-Klassen der drei Berichte in §7.

## Anlage: eigene Fälle

Alle mit dem Hook des Baums, den echten `working-tree-hash.sh` und `record-gates.sh`, einem `make`-Stub, einem echten
`git push` gegen ein Bare-Repo; Skripte `lib.sh` bis `i.sh` im Scratchpad, unabhängig von
`tools/repo/pre-push-probe.sh`. Fälle, deren Erwartung allein an meinem Aufbau scheiterte (Ref-Namenskonflikt
`feature` und `feature/main`, ein Push ohne Änderung ruft den Hook nicht), sind wiederholt und nicht gezählt.

| Gruppe | Fälle | Ergebnis |
|---|---|---|
| a Nachweis | kein Nachweis (Code, neuer Ref), Nachweis auf anderem Inhalt, passender Nachweis, danach Doku grün und rot | wie erwartet (6 Fälle) |
| b Doku-Weg | 28 Pfade, Zeilenumbruch, Doku neben Code, Verschiebung in beide Richtungen, Löschen | wie erwartet (32 Fälle) |
| c Modus | `chmod +x` auf Code und Doku, `+x` dann `-x`, `update-index --chmod` bei `core.fileMode=false`, Symlink neu, Datei zu Symlink, Gitlink neu in Wurzel und `docs/`, Gitlink unverändert | wie erwartet (10 Fälle) |
| d Refs | `feature`, `main2`, Tag `v1`, Tag `main`, `feature2/main`, `other:main` bei HEAD ungleich, zwei Refs in beiden Reihenfolgen, Löschen von `main`, Nicht-Fast-Forward, `--force` mit Doku | wie erwartet (11 Fälle) |
| e Worktree | `git worktree add`, Doku ohne Nachweis, Code ohne Nachweis | Doku 0, Code 1 |
| f Ausführbit | Push ohne Bit; `make pre-push-traeger` und `make hooks-install` im Klon | Push geht durch (V-3); Bit gesetzt |
| g Baum | uncommitteter Baum, `showUntrackedFiles=no`, `assume-unchanged`, `HEAD~1:main`, detached HEAD, Push aus Unterverzeichnis, `.gitignore` der Wurzel, `amend` mit Doku und mit Code, Nachweis für anderen Inhalt, Symlink in der Basis, `head`-Datei fehlt | wie erwartet (11 Fälle) |
| N-1 bis N-3 (`79017aa`) | zwölf Namen mit nur ähnlicher Endung, drei Gegenproben, Index 644 und Baum 755 mit `core.fileMode=false`, Hook ohne Bit, frischer Klon ohne `.harness/state/` | wie in V-2 bis V-4 |
| i Grenzen | Modus ohne `head`-Datei und mit unbekanntem Commit, Nachweis von Hand | Exit 0 (V-5, V-8) |
