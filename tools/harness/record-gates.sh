#!/usr/bin/env bash
# record-gates — Nachweis schreiben, dass `make gates` den aktuellen
# Arbeitsbaum-Zustand abgedeckt hat. Laeuft als LETZTER gates-Prerequisite (nur
# bei gruenen Gates). Der Stop-Hook vergleicht denselben Hash, den HEAD-Stempel und den
# geprueften Inhalt darunter — ein neuer HEAD, der mehr als Dokumentation aendert, laesst
# ihn ohne frischen Gate-Lauf ueber seinem Inhalt rot.
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"

# HEAD-STEMPEL: neben dem Hash schreibt dieses Skript die
# aufgeloeste Commit-SHA von HEAD nach .harness/state/gates-passed.head — der Stop-Hook
# gibt ein Turn-Ende ohne neuen HEAD damit frei. Format von gates-passed.diffsha bleibt,
# wie es ist (weitere Leser). head_wert ermittelt den Wert genauso wie der Stop-Hook —
# Kopplung: beide Fassungen gleich halten. Ist HEAD nicht aufloesbar und das Repo nicht
# eng als commitlos erkannt, endet das Skript rot, bevor es einen Stempel schreibt.
head_wert() {
  local sha alle
  if sha="$(git rev-parse --verify -q HEAD)"; then
    printf '%s\n' "$sha"
    return 0
  fi
  git symbolic-ref -q HEAD >/dev/null || return 1
  alle="$(git rev-list -n1 --all)" || return 1
  [ -z "$alle" ] || return 1
  printf '%s\n' kein-commit
}

if ! head="$(head_wert)"; then
  echo "record-gates: FEHLER — HEAD ist nicht aufloesbar, und das Repo ist nicht als commitlos erkannt (ungeborener Zweig ohne einzigen Commit) — kein Stempel geschrieben." >&2
  exit 1
fi

# GEPRUEFTER INHALT: der git-Tree des Arbeitsbaums samt neuer, nicht ignorierter Dateien nach
# .harness/state/gates-passed.tree — Basis des Doku-Wegs beider Hooks (tools/repo/doku-weg.sh), auch wenn der Inhalt
# noch nicht committet ist. Er entsteht ueber eine Kopie des Index; der Index des Aufrufers bleibt unberuehrt. Die
# Kopie behaelt die Zeit des Index (`cp -p`): git erkennt daran eine Datei, die im selben Augenblick geaendert wurde.
# Die Kopie verliert assume-unchanged und skip-worktree, damit der Tree den Inhalt der Dateien traegt wie der Hash.
# Der alte Eintrag faellt vorher weg; scheitert der Tree, endet das Skript rot, bevor es einen Stempel schreibt.
# Kein Ref haelt den Tree: `git gc` kann ihn entfernen, dann entfaellt diese Basis.
tree_wert() {
  local index
  index="$(git rev-parse --git-path index)"
  if [ -f "$index" ]; then cp -p -- "$index" "$ablage/index"; fi
  export GIT_INDEX_FILE="$ablage/index"
  git add -A
  git ls-files -z > "$ablage/pfade"
  git update-index -z --no-assume-unchanged --stdin < "$ablage/pfade"
  git update-index -z --no-skip-worktree --stdin < "$ablage/pfade"
  git add -A
  git write-tree
}

mkdir -p .harness/state
rm -f .harness/state/gates-passed.tree
ablage="$(mktemp -d)"
trap 'rm -rf "$ablage"' EXIT
tree="$(set -e; tree_wert)"

bash tools/harness/working-tree-hash.sh > .harness/state/gates-passed.diffsha
printf '%s\n' "$head" > .harness/state/gates-passed.head
printf '%s\n' "$tree" > .harness/state/gates-passed.tree
