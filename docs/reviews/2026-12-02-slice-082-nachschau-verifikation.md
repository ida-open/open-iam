# Nachschau-Verifikation slice-082: Stand der Befunde V-1 bis V-7 — 2026-12-02

**Rolle:** Verifier, Nachschau auf [2026-12-02-slice-082-verifikation.md](2026-12-02-slice-082-verifikation.md); keine
neue Verifikation. Gegenstand sind die Einarbeitungen von w3 (`a311b45` für Hook, Inventar, Probe und README; `83c2734`
für die Spezifikation), geprüft auf `origin/main` `ee0bdb0` im Arbeitsbaum `verif-082b`.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2. Vorbehalt wie im ersten Bericht: w2 hat
nicht mitgebaut, den Fund zum Worktree-Fall geliefert und die Spec-Zeile gegengelesen. Die Daten des Plans stammen von
w3; jeder Beleg unten ist ein eigener Lauf.

## Urteil

**DoD: teilweise bestätigt.** Die Punkte 1, 2 und 4 sind bestätigt, auch der Durchstich-Beleg (V-1). Punkt 3 trägt eine
Zusage der `harness/README.md`, die die geänderte Bedingung der Modusprüfung nicht nennt (N-1, LOW). Die
Closure-Punkte (Haken, Notiz, Register, Review des Spec-Satzes) stehen wie geplant offen. Kein HIGH, kein MEDIUM.

## Stand je Befund

| Befund | Stand | Eigener Beleg |
|---|---|---|
| V-1 Durchstich | **geschlossen** | `make durchstich` Exit 0 (33 s), `make durchstich-keycloak` Exit 0 (45 s), `make durchstich-ganzer-weg` Exit 0 (38 s) auf `ee0bdb0`; seit `a311b45` ändert sich kein Code. Die im Plan genannten Commits stimmen nicht (N-2) |
| V-3 Ausführbit | **geschlossen** | Satz in Hook-Kopf (AUSFUEHRBIT), `harness/README.md` und Spec-Zeile; Fall 27b und mein Push ohne Bit: Exit 0, `hook was ignored`. Plan §6: „weiter offen → Beobachtung“ |
| V-4 Abweisung | **geschlossen** | Echter Push im frischen Klon ohne `.harness/state/`: Exit 1, `make docs-check-host ist rot`, dann „In diesem Arbeitsbaum fehlt .harness/state … ./.viper.sh legt die Werkzeuge und das d-check an, danach make gates“; Fall 28b: kein Hinweis, wo der Ordner liegt |
| V-5 Modusprüfung | **teilweise** (N-1) | Hook-Kopf, Spec-Zeile, DoD und Plan §3 sagen: erster Weg prüft nur, wenn der Commit von `gates-passed.head` im Repo liegt, sonst entscheidet der Hash. Mein Fall `chmod +x`, Nachweis, `gates-passed.head` gelöscht oder auf unbekannten Commit: weiter Exit 0, jetzt als Bedingung benannt. README sagt es nicht |
| V-6 Inventar | **geschlossen** | `tools/repo/environment-inventory.txt` führt `bash` 4.4, `readlink`, `dirname`; `make gates` (enthält `environment-check-repo`) Exit 0 |
| V-7 Plan §6 | **geschlossen** | §6 trägt Ausgänge für Rand der Endung, Ausführbit, Bedingung der Modusprüfung, Inventar, `.viper.sh` |

**Zur Entscheidung, die Prüfung gegen die Remote-SHA nicht zu bauen:** ehrlich benannt, mit Grund, in Plan §6 („träfe
jeden gate-gedeckten Moduswechsel eigener Commits“). Den Grund trage ich mit: Gegen den Remote verglichen, wiese der
Hook auch einen Moduswechsel ab, den ein grüner `make gates` über den eigenen Commit gedeckt hat. Das Aushebeln bleibt
also, und der Hook-Kopf (MODUS UND GITLINK: „ohne ihn entscheidet der Hash allein“) und die Spec-Zeile sagen es. In der
README fehlt es (N-1). §6 nennt den Ausgang „behoben als Bedingung“; sachlich ist es eine benannte Grenze, kein Fix.

**Spec-Zeile `83c2734` gegen den Hook:** sagt nicht mehr, als der Hook hält. Sie sagt, dass der erste Weg die Basis
„gestempelter HEAD“ hat und die Modusprüfung nur läuft, wenn dessen Commit im Repo liegt (Fall 20e, i1, i2); der
Doku-Weg, das Ausführbit und „prüft Inhalt, Modus und HEAD, nicht welche Gates liefen“ stimmen mit dem Verhalten. Sie
nennt nicht, dass ein von Hand geschriebener Nachweis durchkommt (README und Hook-Kopf tun es).

## Läufe

| Lauf | Exit | Ergebnis |
|---|---|---|
| `make gates` | 0 | 74,7 s; `stempel-check: Selbstprobe und Stempel gueltig` |
| `make pre-push-probe` | 0 | `144 Pruefungen, 0 rot`, 12,9 s |
| eigene Fälle a bis i und N-1 (Endung) | wie im ersten Bericht | 18 Endungsfälle ok; dieselben Abweichungen allein in V-5 (Grenze) |

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| N-1 | LOW | `harness/README.md` sagt weiter unbedingt, der Hook weise ab, „bei dem sich seit der Basis ein Dateimodus, ein Symlink oder ein Gitlink geändert hat“. Hook-Kopf, Spec und DoD nennen die Bedingung (Commit des Stempels im Repo); die README nur das Ausführbit. Der Auftrag nannte die README auch für V-5, das Diff berührt dort allein den Ausführbit-Satz. DoD Punkt 3 („nennt den Hook mit seinen Grenzen“) | `harness/README.md` §Sensors, Absatz „Der Hook ist ein Stolperdraht“ |
| N-2 | INFO | Der Plan nennt Commits, die auf `origin/main` nicht auflösen: `e017ed4`, `0e2f47a`, `52ebaa9`, `37d1097`, `93beb5c` (Stand der Durchstich-Läufe, Spec-Commit, frühere Läufe). Auf main heißt der Spec-Commit `83c2734`, der Code-Commit `a311b45`. Die Läufe selbst habe ich hier wiederholt (V-1) | `docs/plan/planning/in-progress/slice-082-pre-push-hook-fuer-main.md` §3, §6 |
| N-3 | INFO | Plan §3 zitiert den Spec-Satz als „lautet seit `6cb8415`“; der Satz in `spec/specification.md` ist seit `83c2734` ein anderer (Bedingung der Modusprüfung, Ausführbit). Das Zitat ist veraltet | `docs/plan/planning/in-progress/slice-082-pre-push-hook-fuer-main.md` §3 |

## Nicht geprüft

- Die zweite Maschine und ihre Läufe `e017ed4`; die Durchstich-Läufe sind hier wiederholt, nicht übernommen.
- Review des Spec-Satzes (steht aus, Closure-Trigger in §5), Closure-Notiz, Register, Paarungen.
- Rest wie im ersten Bericht: Remote über Netz, macOS, bash unter 4.4.
