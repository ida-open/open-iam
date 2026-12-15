#!/usr/bin/env bash
# pre-push-probe.sh — Proben des Hooks .githooks/pre-push gegen echte, temporaere git-Repos (LH-QA-19).
# Zusage: Je Fall ein frisches Repo mit dem Hook dieses Baums, der Hash-Funktion und dem Nachweis-Schreiber
# (tools/harness/working-tree-hash.sh, tools/harness/record-gates.sh) dieses Baums; der Nachweis kommt aus dem echten
# record-gates.sh. Ein Fall prueft Exit UND einen Satz der Meldung, damit ein Fall nicht aus dem falschen Grund gruen
# oder rot ist. Die Faelle 1 bis 16 und 20 bis 25 fuettern dem Hook die Zeilen von stdin; die Faelle 17 bis 19 und 26 pushen mit einem echten
# `git push` in ein Bare-Repo. Der Doku-Weg ruft `make docs-check-host`; ein `make`-Stub im PATH des Hooks haelt die
# Aufrufe fest und endet mit dem Exit aus STUB_MAKE_EXIT.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau eines Falls scheitert.
# Grenze: Die Probe belegt den Hook an den Faellen unten, nicht jeden Pfad; die Ausfuehrbarkeit von `pre-push-traeger`
# gehoert nicht dazu. Kein Netz, kein Docker; eine Probe dauert einige Sekunden, je nach Rechner.
set -euo pipefail

fehler=0
faelle=0
wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
# Exit 1 gilt allein einem roten Fall; jeder andere Abbruch ist ein Aufbau-Fehler mit Exit 2.
trap 'rc=$?; rm -rf "$tmp"; [ "$rc" -eq 0 ] && exit 0; [ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ] && exit 1; echo "pre-push-probe: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT

# Ein frisches git: weder die Konfiguration des Rechners noch eine Umgebung eines umgebenden git-Aufrufs wirkt.
unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE GIT_PREFIX
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_SYSTEM=/dev/null GIT_CONFIG_NOSYSTEM=1

null=0000000000000000000000000000000000000000

mkdir -p "$tmp/stub" "$tmp/stub-sha"
cat > "$tmp/stub/make" <<'STUB'
#!/bin/sh
echo "$*" >> "$STUB_LOG"
exit "${STUB_MAKE_EXIT:-0}"
STUB
cat > "$tmp/stub-sha/sha256sum" <<'STUB'
#!/bin/sh
exit 3
STUB
chmod +x "$tmp/stub/make" "$tmp/stub-sha/sha256sum"

# commit_alle <Nachricht> — alles stagen und committen.
commit_alle() {
  git add -A
  git commit -q -m "$1"
}

# basis_bauen — einmal je Lauf: Repo mit dem Hook des Baums, Wurzel-Commit R, Commit A mit einer Codeaenderung und dem
# Nachweis des echten record-gates.sh ueber A.
basis_bauen() {
  mkdir -p "$tmp/basis"
  cd "$tmp/basis"
  git init -q --template= .
  git symbolic-ref HEAD refs/heads/main
  git config user.email probe@example.invalid
  git config user.name probe
  git config commit.gpgsign false
  mkdir -p .githooks tools/harness .harness docs spec src stempel .claude harness/mk
  cp "$wurzel/.githooks/pre-push" .githooks/pre-push
  cp "$wurzel/tools/harness/working-tree-hash.sh" "$wurzel/tools/harness/record-gates.sh" tools/harness/
  chmod +x .githooks/pre-push
  printf 'state/\n' > .harness/.gitignore
  echo r > docs/a.md
  echo r > spec/s.md
  echo r > src/a.kt
  echo r > stempel/s
  echo r > .claude/c.md
  echo r > harness/mk/m.md
  commit_alle R
  echo a >> src/a.kt
  commit_alle A
  bash tools/harness/record-gates.sh
}

# neues_repo — frische Kopie der Basis in $tmp/r, Nachweis vorhanden und HEAD = A.
neues_repo() {
  rm -rf "$tmp/r"
  cp -R "$tmp/basis" "$tmp/r"
  cd "$tmp/r"
}

# neues_repo_ohne_nachweis — wie neues_repo, ohne .harness/state.
neues_repo_ohne_nachweis() {
  neues_repo
  rm -rf .harness/state
}

gates() { bash tools/harness/record-gates.sh; }
kopf() { git rev-parse --verify HEAD; }

# zeile <lokale Ref> <lokale SHA> <entfernte Ref> [<entfernte SHA>] — eine Zeile von stdin des Hooks.
zeile() { printf '%s %s %s %s\n' "$1" "$2" "$3" "${4:-$null}"; }
# main_zeile [<lokale SHA> [<Stand von main auf dem Remote>]] — Ziel main; ohne Angabe HEAD und ein neuer Ref.
main_zeile() { zeile refs/heads/main "${1:-$(kopf)}" refs/heads/main "${2:-}"; }

# lauf <stdin> [<PATH-Zusatz> [<Exit von make>]] — faehrt den Hook im Repo; setzt aus (Ausgabe) und rc.
lauf() {
  : > "$tmp/make.log"
  local zusatz="${2:-$tmp/stub}"
  set +e
  aus="$(PATH="$zusatz:$PATH" STUB_LOG="$tmp/make.log" STUB_MAKE_EXIT="${3:-0}" bash .githooks/pre-push origin file:///entfernt 2>&1 <<<"$1")"
  rc=$?
  set -e
}

# einruecken — die Ausgabe des Hooks, unter der Zeile des roten Falls eingerueckt.
einruecken() {
  local z
  while IFS= read -r z; do echo "        | $z"; done <<<"$aus"
}

# pruefe <Name> <erwarteter Exit> [<Satz der Meldung>] — Exit und, falls genannt, ein woertlicher Satz der Ausgabe.
pruefe() {
  local ok=1
  faelle=$((faelle + 1))
  [ "$rc" -eq "$2" ] || ok=0
  if [ -n "${3:-}" ] && ! grep -qF -- "$3" <<<"$aus"; then ok=0; fi
  if [ "$ok" -eq 1 ]; then
    echo "ok    $1"
  else
    fehler=$((fehler + 1))
    echo "ROT   $1 — Exit $rc (erwartet $2), Satz '${3:-}'"
    einruecken
  fi
}

# pruefe_make <Name> <erwarteter Inhalt des make-Logs> — `make` wurde so oft und so gerufen oder gar nicht.
pruefe_make() {
  local ist
  ist="$(cat "$tmp/make.log")"
  faelle=$((faelle + 1))
  if [ "$ist" = "$2" ]; then
    echo "ok    $1"
  else
    fehler=$((fehler + 1))
    echo "ROT   $1 — make gerufen mit '$ist', erwartet '$2'"
  fi
}

# pruefe_still <Name> — der Hook hat nichts ausgegeben.
pruefe_still() {
  faelle=$((faelle + 1))
  if [ -z "$aus" ]; then
    echo "ok    $1"
  else
    fehler=$((fehler + 1))
    echo "ROT   $1 — Ausgabe nicht leer"
    einruecken
  fi
}

# doku_commit — eine Aenderung allein unter docs/ und spec/.
doku_commit() {
  echo doku >> docs/a.md
  echo doku >> spec/s.md
  commit_alle doku
}

# 1 Nachweis passt
basis_bauen
neues_repo
lauf "$(main_zeile)"
pruefe "1  Nachweis passt, HEAD gepusht, Baum sauber: 0" 0 "deckt den Inhalt von HEAD"
pruefe_make "1  make nicht gerufen" ""

# 2 Hash weicht ab
neues_repo
echo 0000 > .harness/state/gates-passed.diffsha
lauf "$(main_zeile)"
pruefe "2  Hash weicht ab, gestempelter HEAD ist HEAD: 1" 1 "traegt"
pruefe_make "2  make nicht gerufen" ""

# 3 Nachweis fehlt
neues_repo_ohne_nachweis
lauf "$(main_zeile)"
pruefe "3a kein Nachweis: 1" 1 "Nachweis fehlt"
neues_repo
rm .harness/state/gates-passed.diffsha
lauf "$(main_zeile)"
pruefe "3b diffsha fehlt, head liegt: 1" 1 "Nachweis fehlt"

# 4 gepusht ist nicht HEAD
neues_repo
alt="$(kopf)"
git commit -q --allow-empty -m leer
lauf "$(main_zeile "$alt")"
pruefe "4  gepusht wird ein anderer Stand als HEAD: 1" 1 "nicht HEAD"

# 5 Arbeitsbaum unsauber, Nachweis ueber den unsauberen Baum
neues_repo
echo lokal >> docs/a.md
gates
lauf "$(main_zeile)"
pruefe "5a versionierte Aenderung unter dem Nachweis: 1" 1 "nicht sauber"
neues_repo
echo neu > unversioniert.txt
gates
lauf "$(main_zeile)"
pruefe "5b unversionierte Datei unter dem Nachweis: 1" 1 "nicht sauber"

# 6 Loeschen von main
neues_repo_ohne_nachweis
lauf "(delete) $null refs/heads/main $(kopf)"
pruefe "6  Loeschen von main ohne Nachweis: 0" 0
pruefe_still "6  stumm"

# 7 andere Ziele
neues_repo_ohne_nachweis
for ziel in refs/heads/feature refs/heads/main2 refs/heads/feature/main refs/tags/main refs/tags/v1; do
  lauf "$(zeile refs/heads/x "$(kopf)" "$ziel")"
  pruefe "7  Ziel $ziel ohne Nachweis: 0" 0
  pruefe_still "7  Ziel $ziel stumm"
done

# 8 mehrere Zeilen
neues_repo_ohne_nachweis
lauf "$(zeile refs/heads/f "$(kopf)" refs/heads/feature)"$'\n'"$(main_zeile)"
pruefe "8a Feature und main ohne Nachweis: 1" 1 "Nachweis fehlt"
lauf "$(main_zeile)"$'\n'"$(zeile refs/heads/f "$(kopf)" refs/heads/feature)"
pruefe "8b main und Feature ohne Nachweis: 1" 1 "Nachweis fehlt"
lauf "$(zeile refs/heads/f "$(kopf)" refs/heads/feature)"$'\n'"$(zeile refs/tags/v1 "$(kopf)" refs/tags/v1)"
pruefe "8c Feature und Tag ohne Nachweis: 0" 0

# 9 Doku-Weg gruen, auch nach einem Rebase
neues_repo
doku_commit
lauf "$(main_zeile)"
pruefe "9a Doku seit dem Lauf, make gruen: 0" 0 "Doku-Weg"
pruefe_make "9a make genau einmal mit docs-check-host" "docs-check-host"
neues_repo
git branch gestempelt
git checkout -q -B main HEAD~1
echo fremd > docs/f.md
commit_alle fremd
git cherry-pick gestempelt >/dev/null
doku_commit
lauf "$(main_zeile)"
pruefe "9b Doku-Rebase (gestempelter Commit nicht Vorgaenger), make gruen: 0" 0 "Doku-Weg"
pruefe_make "9b make genau einmal mit docs-check-host" "docs-check-host"

# 9c Markdown der Wurzel
neues_repo
echo neu > README.md
echo neu > AGENTS.md
commit_alle wurzel-markdown
lauf "$(main_zeile)"
pruefe "9c Markdown der Wurzel (README.md, AGENTS.md) seit dem Lauf, make gruen: 0" 0 "Doku-Weg"
pruefe_make "9c make genau einmal mit docs-check-host" "docs-check-host"

# 9d Markdown unter docs/ in beliebiger Tiefe, auch mit Umlaut, Leerzeichen und Zeilenumbruch im Pfad
neues_repo
sonderpfad=$'docs/zeile\nzwei.md'
mkdir -p docs/plan/adr/belege/0023 "docs/Übersicht"
echo neu > docs/plan/adr/belege/0023/notiz.md
echo neu > "docs/Übersicht/neue Seite.md"
echo neu > "$sonderpfad"
commit_alle doku-sonderpfade
lauf "$(main_zeile)"
pruefe "9d Markdown unter docs/ (Tiefe, Umlaut, Leerzeichen, Zeilenumbruch), make gruen: 0" 0 "Doku-Weg"
pruefe_make "9d make genau einmal mit docs-check-host" "docs-check-host"

# 25 Basis ist der Stand von main auf dem Remote; der Weg liest den Nachweis nicht (Worktree ohne eigenen Gate-Lauf)
neues_repo_ohne_nachweis
basis="$(kopf)"
doku_commit
lauf "$(main_zeile "$(kopf)" "$basis")"
pruefe "25a Doku-Push ohne Nachweis, Basis = Stand des Remote, make gruen: 0" 0 "dem Stand von main auf dem Remote"
pruefe_make "25a make genau einmal mit docs-check-host" "docs-check-host"
lauf "$(main_zeile "$(kopf)" "$basis")" "$tmp/stub" 1
pruefe "25b wie 25a, make rot: 1" 1 "docs-check-host ist rot"
neues_repo_ohne_nachweis
basis="$(kopf)"
echo neu >> src/a.kt
commit_alle code
lauf "$(main_zeile "$(kopf)" "$basis")"
pruefe "25c Code seit dem Stand des Remote, kein Nachweis: 1" 1 "ausserhalb des Doku-Wegs"
pruefe_make "25c make nicht gerufen" ""
neues_repo_ohne_nachweis
doku_commit
lauf "$(main_zeile "$(kopf)" deadbeefdeadbeefdeadbeefdeadbeefdeadbeef)"
pruefe "25d Stand des Remote liegt lokal nicht vor, kein Nachweis: 1" 1 "git fetch"
pruefe_make "25d make nicht gerufen" ""
neues_repo_ohne_nachweis
doku_commit
lauf "$(main_zeile)"
pruefe "25e Doku-Commit, neuer Ref (Nullen), kein Nachweis: 1" 1 "Nachweis fehlt"
neues_repo_ohne_nachweis
basis="$(kopf)"
git commit -q --allow-empty -m leer
lauf "$(main_zeile "$(kopf)" "$basis")"
pruefe "25f HEAD traegt nichts Neues gegenueber dem Remote: 0" 0 "Doku-Weg"
neues_repo
basis="$(git rev-parse HEAD~1)"
doku_commit
lauf "$(main_zeile "$(kopf)" "$basis")"
pruefe "25g Code seit dem Stand des Remote, aber nur Doku seit dem gestempelten HEAD: 0" 0 "dem gestempelten HEAD"
neues_repo_ohne_nachweis
basis="$(kopf)"
chmod +x docs/a.md
commit_alle modus-doku
lauf "$(main_zeile "$(kopf)" "$basis")"
pruefe "25h Modus einer Markdown-Datei gegenueber dem Remote: 1" 1 "Dateimodus"
neues_repo_ohne_nachweis
basis="$(kopf)"
mkdir modul
git update-index --add --cacheinfo "160000,$basis,modul"
git commit -q -m gitlink
lauf "$(main_zeile "$(kopf)" "$basis")"
pruefe "25i Gitlink gegenueber dem Remote: 1" 1 "Gitlink oder Symlink"
neues_repo
lauf "$(main_zeile "$(kopf)" deadbeefdeadbeefdeadbeefdeadbeefdeadbeef)"
pruefe "25j Nachweis passt, Stand des Remote unbekannt: 0 (erster Weg)" 0 "deckt den Inhalt von HEAD"

# 10 Doku-Weg rot
for code in 1 2; do
  neues_repo
  doku_commit
  : > "$tmp/make.log"
  set +e
  aus="$(PATH="$tmp/stub:$PATH" STUB_LOG="$tmp/make.log" STUB_MAKE_EXIT=$code bash .githooks/pre-push origin file:///entfernt 2>&1 <<<"$(main_zeile)")"
  rc=$?
  set -e
  pruefe "10 Doku seit dem Lauf, make Exit $code: 1" 1 "docs-check-host ist rot"
done

# 11 Code seit dem Lauf
neues_repo
echo neu >> src/a.kt
commit_alle code
lauf "$(main_zeile)"
pruefe "11a Code allein seit dem Lauf: 1" 1 "ausserhalb des Doku-Wegs"
pruefe_make "11a make nicht gerufen" ""
neues_repo
echo neu >> src/a.kt
echo doku >> docs/a.md
commit_alle gemischt
lauf "$(main_zeile)"
pruefe "11b Code neben Doku: 1" 1 "ausserhalb des Doku-Wegs"
pruefe_make "11b make nicht gerufen" ""

neues_repo
echo neu > build.gradle.kts
commit_alle wurzel-datei
lauf "$(main_zeile)"
pruefe "11c Datei der Wurzel, kein Markdown (build.gradle.kts): 1" 1 "ausserhalb des Doku-Wegs"
pruefe_make "11c make nicht gerufen" ""

# 11d Dateien unter docs/ und spec/, die kein Markdown sind oder deren Verzeichnis nur so beginnt
for pfad in docs/plan/adr/belege/0023/compose.yaml spec/x.kt docs/q.sql docs/l.log docs/plan/adr/belege/s.sh \
  docs-site/x.md specs/y.md docs/plan/adr/belege/0099/compose.md.yaml docs/x.mdx docs/md docsmd docs/x.markdown \
  README.md.bak docs/x.MD; do
  neues_repo
  mkdir -p "$(dirname "$pfad")"
  echo neu > "$pfad"
  commit_alle pfad
  lauf "$(main_zeile)"
  pruefe "11d allein $pfad seit dem Lauf: 1" 1 "ausserhalb des Doku-Wegs"
  pruefe_make "11d $pfad: make nicht gerufen" ""
done

# 12 Pfade, die make gates liest
for pfad in stempel/s .claude/c.md .harness/h.md harness/mk/m.md harness/README.md tools/t.md iam/i.md blf/b.md \
  referenzanwendung/r.md; do
  neues_repo
  mkdir -p "$(dirname "$pfad")"
  echo neu >> "$pfad"
  commit_alle pfad
  lauf "$(main_zeile)"
  pruefe "12 allein $pfad seit dem Lauf: 1" 1 "ausserhalb des Doku-Wegs"
  pruefe_make "12 $pfad: make nicht gerufen" ""
done

# 13 gestempelter HEAD liegt nicht im Repo
neues_repo
echo deadbeefdeadbeefdeadbeefdeadbeefdeadbeef > .harness/state/gates-passed.head
doku_commit
lauf "$(main_zeile)"
pruefe "13 gestempelter HEAD fehlt im Repo: 1" 1 "nicht im Repo"
pruefe_make "13 make nicht gerufen" ""

# 14 Verschiebung von Code nach docs/
neues_repo
git mv src/a.kt docs/a-kt.md
commit_alle verschoben
lauf "$(main_zeile)"
pruefe "14 Code nach docs/ verschoben: 1" 1 "ausserhalb des Doku-Wegs"

# 15 head-Stempel fehlt
neues_repo
doku_commit
rm .harness/state/gates-passed.head
lauf "$(main_zeile)"
pruefe "15 Hash weicht ab, head-Stempel fehlt: 1" 1 "Nachweis deckt den Inhalt nicht, und .harness/state/gates-passed.head fehlt"

# 16 Fehler des Hooks
neues_repo
lauf "$(main_zeile)" "$tmp/stub-sha"
pruefe "16 sha256sum scheitert mit Exit 3: genau 1" 1 "Fehler im Hook"

# 20 Dateimodus, Gitlink und Symlink: der Hash sieht sie nicht
neues_repo
chmod -x .githooks/pre-push
commit_alle modus-hook
lauf "$(main_zeile)"
pruefe "20a Modus von .githooks/pre-push von 755 auf 644 seit dem Lauf: 1" 1 "Dateimodus"
neues_repo
chmod +x src/a.kt
commit_alle modus-code
lauf "$(main_zeile)"
pruefe "20b chmod +x an einer Quelldatei seit dem Lauf: 1" 1 "Dateimodus"
neues_repo
mkdir modul
git update-index --add --cacheinfo "160000,$(kopf),modul"
git commit -q -m gitlink
lauf "$(main_zeile)"
pruefe "20c Gitlink seit dem Lauf: 1" 1 "Gitlink oder Symlink"
neues_repo
ln -s ../src/a.kt docs/l.md
commit_alle symlink
lauf "$(main_zeile)"
pruefe "20d Symlink unter docs/ seit dem Lauf: 1" 1 "Gitlink oder Symlink"
neues_repo
echo "$null" > .harness/state/gates-passed.head
lauf "$(main_zeile)"
pruefe "20e Nachweis passt, gestempelter Commit fehlt im Repo (kein Vergleich moeglich): 0" 0 "deckt den Inhalt von HEAD"

# 21 Sicht von git status und des Index
neues_repo
git config status.showUntrackedFiles no
echo neu > unversioniert.txt
gates
lauf "$(main_zeile)"
pruefe "21a status.showUntrackedFiles=no, unversionierte Datei unter dem Nachweis: 1" 1 "nicht sauber"
neues_repo
git update-index --assume-unchanged docs/a.md
echo lokal >> docs/a.md
gates
lauf "$(main_zeile)"
pruefe "21b assume-unchanged auf einer geaenderten Datei unter dem Nachweis: 1" 1 "Index verdeckt"
neues_repo
git update-index --skip-worktree docs/a.md
echo lokal >> docs/a.md
gates
lauf "$(main_zeile)"
pruefe "21c skip-worktree auf einer geaenderten Datei unter dem Nachweis: 1" 1 "Index verdeckt"

# 22 Zeilen von stdin
neues_repo_ohne_nachweis
lauf ""
pruefe "22a leere Zeile ohne Nachweis: 0" 0
pruefe_still "22a stumm"
lauf "$(zeile refs/heads/x "" refs/heads/main)"
pruefe "22b Ziel main, lokaler Stand leer: 1" 1 "nicht HEAD"
lauf "$(zeile refs/heads/x 0123456789012345678901234567890123456789 refs/heads/main)"
pruefe "22c lokaler Stand mit fuehrender Null, kein Loeschen: 1" 1 "nicht HEAD"
lauf "$(zeile refs/heads/x 0000000000000000000000000000000000000001 refs/heads/main)"
pruefe "22d lokaler Stand aus Nullen und einer 1, kein Loeschen: 1" 1 "nicht HEAD"
lauf "$(zeile refs/heads/x 000000000000000000000000000000000000000000 refs/heads/main)"
pruefe "22e Loeschen mit mehr Nullen als eine SHA: 0" 0
i=0
while [[ "$(kopf)" != 0* ]]; do
  i=$((i + 1))
  [ "$i" -lt 500 ] || { echo "pre-push-probe: kein Commit mit fuehrender Null in 500 Versuchen" >&2; exit 2; }
  git commit -q --allow-empty -m "n$i"
done
lauf "$(main_zeile)"
pruefe "22f HEAD mit fuehrender Null als Ziel-SHA, kein Nachweis: 1" 1 "Nachweis fehlt"

# 17 bis 19 mit echtem git push
neues_repo_ohne_nachweis
git init -q --template= --bare "$tmp/entfernt.git"
git -C "$tmp/entfernt.git" config receive.denyDeleteCurrent ignore
git remote add origin "$tmp/entfernt.git"
git config core.hooksPath .githooks
entfernt_main() { git -C "$tmp/entfernt.git" rev-parse --verify -q refs/heads/main || true; }

set +e
aus="$(git push origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "17a git push auf main ohne Nachweis scheitert" 1 "Nachweis fehlt"
faelle=$((faelle + 1))
if [ -z "$(entfernt_main)" ]; then echo "ok    17a main des Remote bleibt unberuehrt"; else fehler=$((fehler + 1)); echo "ROT   17a main des Remote liegt"; fi

gates
set +e
aus="$(git push origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "17b git push auf main mit Nachweis geht" 0 "deckt den Inhalt von HEAD"
faelle=$((faelle + 1))
if [ "$(entfernt_main)" = "$(kopf)" ]; then echo "ok    17b main des Remote ist HEAD"; else fehler=$((fehler + 1)); echo "ROT   17b main des Remote ist nicht HEAD"; fi

echo neu >> src/a.kt
commit_alle ohne-lauf
vorher="$(entfernt_main)"
set +e
aus="$(git push origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "17c git push auf main nach einem Commit ohne Lauf scheitert" 1 "ausserhalb des Doku-Wegs"
faelle=$((faelle + 1))
if [ "$(entfernt_main)" = "$vorher" ]; then echo "ok    17c main des Remote bleibt"; else fehler=$((fehler + 1)); echo "ROT   17c main des Remote bewegt"; fi
set +e
aus="$(git push --no-verify origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "17d git push --no-verify geht (der Stolperdraht ist umgehbar)" 0
faelle=$((faelle + 1))
if [ "$(entfernt_main)" = "$(kopf)" ]; then echo "ok    17d main des Remote ist HEAD"; else fehler=$((fehler + 1)); echo "ROT   17d main des Remote ist nicht HEAD"; fi

# 26 Push aus einem verknuepften Worktree ohne eigenen Nachweis
git worktree add -q -b wt "$tmp/wt" HEAD
echo doku >> "$tmp/wt/docs/a.md"
git -C "$tmp/wt" add -A
git -C "$tmp/wt" commit -q -m doku
: > "$tmp/make.log"
set +e
aus="$(cd "$tmp/wt" && PATH="$tmp/stub:$PATH" STUB_LOG="$tmp/make.log" git push origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "26a Doku-Push aus einem Worktree ohne Nachweis geht" 0 "dem Stand von main auf dem Remote"
pruefe_make "26a make genau einmal mit docs-check-host" "docs-check-host"
faelle=$((faelle + 1))
if [ "$(entfernt_main)" = "$(git -C "$tmp/wt" rev-parse HEAD)" ]; then echo "ok    26a main des Remote ist der Stand des Worktrees"; else fehler=$((fehler + 1)); echo "ROT   26a main des Remote bewegt sich nicht"; fi
echo neu >> "$tmp/wt/src/a.kt"
git -C "$tmp/wt" add -A
git -C "$tmp/wt" commit -q -m code
vorher="$(entfernt_main)"
: > "$tmp/make.log"
set +e
aus="$(cd "$tmp/wt" && PATH="$tmp/stub:$PATH" STUB_LOG="$tmp/make.log" git push origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "26b Code-Push aus einem Worktree ohne Nachweis scheitert" 1 "ausserhalb des Doku-Wegs"
pruefe_make "26b make nicht gerufen" ""
faelle=$((faelle + 1))
if [ "$(entfernt_main)" = "$vorher" ]; then echo "ok    26b main des Remote bleibt"; else fehler=$((fehler + 1)); echo "ROT   26b main des Remote bewegt"; fi

# 18 Feature-Zweig, Tag und Loeschen von main, bei veraltetem Nachweis
echo neu >> src/a.kt
commit_alle noch-ein-code
set +e
aus="$(git push origin HEAD:refs/heads/feature 2>&1)"
rc=$?
set -e
pruefe "18a git push auf einen Feature-Zweig geht" 0
faelle=$((faelle + 1))
if grep -q "pre-push:" <<<"$aus"; then fehler=$((fehler + 1)); echo "ROT   18a der Hook hat gesprochen"; else echo "ok    18a der Hook schweigt"; fi
git tag v1
set +e
aus="$(git push origin v1 2>&1)"
rc=$?
set -e
pruefe "18b git push eines Tags geht" 0
set +e
aus="$(git push origin :main 2>&1)"
rc=$?
set -e
pruefe "18c git push zum Loeschen von main geht" 0
faelle=$((faelle + 1))
if [ -z "$(entfernt_main)" ]; then echo "ok    18c main des Remote ist weg"; else fehler=$((fehler + 1)); echo "ROT   18c main des Remote liegt noch"; fi

# 27 Ausfuehrbit des Hooks bei einem echten git push
neues_repo
git init -q --template= --bare "$tmp/entfernt2.git"
git remote add origin "$tmp/entfernt2.git"
git config core.hooksPath .githooks
git config core.fileMode false
git update-index --chmod=-x .githooks/pre-push
git commit -q -m modus-index
set +e
aus="$(git push origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "27a Hook im Index ohne Ausfuehrbit, im Baum mit (core.fileMode=false): git ruft ihn, er weist den Moduswechsel ab" 1 "Dateimodus"
neues_repo
git init -q --template= --bare "$tmp/entfernt3.git"
git remote add origin "$tmp/entfernt3.git"
git config core.hooksPath .githooks
chmod -x .githooks/pre-push
git commit -q -a -m modus-baum
set +e
aus="$(git push origin HEAD:main 2>&1)"
rc=$?
set -e
pruefe "27b Hook ohne Ausfuehrbit im Baum: git ruft ihn nicht, meldet einen Hinweis, der Push geht" 0 "not set as executable"

# 19 Modus des Hooks im Baum
cd "$wurzel"
faelle=$((faelle + 1))
modus="$(git ls-files -s -- .githooks/pre-push | cut -d' ' -f1)"
if [ "$modus" = 100755 ]; then
  echo "ok    19 .githooks/pre-push liegt mit Modus 100755 im Index"
else
  fehler=$((fehler + 1))
  echo "ROT   19 .githooks/pre-push hat im Index den Modus '$modus'"
fi

# 28 Bei fehlender Laufumgebung verweist die Meldung auf die vorhandene Werkzeugpruefung.
neues_repo_ohne_nachweis
lauf "$(main_zeile)"
pruefe "28a Abweisung ohne .harness/state nennt die Werkzeugpruefung" 1 "make environment-check-repo build-tools-verify"
if grep -qF -- './.viper.sh' <<<"$aus"; then
  fehler=$((fehler + 1))
  echo "ROT   28a Abweisung verweist auf die Rechnereinrichtung"
fi
neues_repo
echo 0000 > .harness/state/gates-passed.diffsha
lauf "$(main_zeile)"
faelle=$((faelle + 1))
if grep -qF -e 'In diesem Arbeitsbaum fehlt .harness/state' \
             -e 'Binde die bereitgestellten gepinnten Werkzeuge ein.' \
             -e 'make environment-check-repo build-tools-verify' <<<"$aus"; then
  fehler=$((fehler + 1))
  echo "ROT   28b Abweisung mit .harness/state enthaelt den Hinweis fuer frische Worktrees"
else
  echo "ok    28b Abweisung mit .harness/state ohne Hinweis auf fehlende Laufumgebung"
fi

# 24 Das Ziel, das der Stub im Doku-Weg vertritt, gibt es.
faelle=$((faelle + 1))
if make -C "$wurzel" -n docs-check-host >/dev/null 2>&1; then
  echo "ok    24 make docs-check-host ist ein Ziel dieses Baums"
else
  fehler=$((fehler + 1))
  echo "ROT   24 make docs-check-host ist kein Ziel dieses Baums"
fi

echo "pre-push-probe: $faelle Pruefungen, $fehler rot"
[ "$fehler" -eq 0 ] || exit 1
