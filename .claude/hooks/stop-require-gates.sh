#!/usr/bin/env bash
# stop-require-gates — das Handoff-Gate am Stop von Claude Code. Nutzt
# dieselbe inhaltsbasierte Hash-Funktion wie record-gates (keine Logik-Dopplung).
#
# DEFAULT — BINDUNG AN DEN COMMIT. Der Hook laesst ein Turn-Ende zu, wenn eines gilt:
#  1. HEAD ist der, den der letzte gruene `make gates`-Lauf gestempelt hat (.harness/state/gates-passed.head), auch mit
#     ungedeckter Aenderung im Arbeitsbaum.
#  2. Der Inhalts-Hash des Arbeitsbaums ist der des Nachweises (.harness/state/gates-passed.diffsha).
#  3. DOKU-WEG: HEAD aendert gegenueber einer Basis allein Dokumentation oder nichts, und keinen Dateimodus, Symlink
#     oder Gitlink. Menge und Vergleich stehen in tools/repo/doku-weg.sh, das auch .githooks/pre-push einbindet. Eine
#     Basis genuegt: der gepruefte Inhalt (.harness/state/gates-passed.tree), der gestempelte HEAD oder der lokal
#     bekannte Stand von main (refs/remotes/origin/main); der Hook holt nichts aus dem Netz. Ohne Nachweis gilt allein
#     der Stand von main. Verglichen wird HEAD, nicht der Arbeitsbaum. `make docs-check-host` laeuft erst beim Push.
# Sonst blockiert er.
#
# STRENG — jedes Turn-Ende mit ungedecktem Inhalt blockiert, es gilt allein der Hash —, wenn die Datei
# .harness/stop-gate-streng existiert (versioniert, Inhalt bedeutungslos; dieses
# Werkzeug schreibt und loescht sie nie) ODER STOP_GATE_STRENG genau `1` ist. Jeder
# andere Wert der Variablen sagt nichts und hebt die Datei nicht auf.
#
# FAIL-CLOSED. Jeder unerwartete Fehler endet mit Exit 2 (blockierend), nie mit einem
# anderen Code (Trap unten). Den HEAD-Wert ermittelt head_wert genauso wie
# record-gates.sh — Kopplung: beide Fassungen gleich halten.
#
# GRENZEN. Zugesagt ist "HEAD gleich geblieben", nicht "kein Commit": wer nach einem
# Commit auf die gestempelte SHA zurueckgeht, kommt frei durch. Eine "fertig"-Meldung
# ohne neuen HEAD geht ohne Gate-Lauf durch; das Netz dort ist, nach `make hooks-install`,
# der Hook `.githooks/pre-push`. Fehlt refs/remotes/origin/main und der Nachweis, blockiert jedes Turn-Ende, bis ein
# gruener Lauf ihn schreibt. `git gc` kann den geprueften Inhalt entfernen; dann gelten die uebrigen Basen.
set -euo pipefail
rc=0
trap 'rc=$?; [ "$rc" -eq 0 ] || exit 2' EXIT
cd "$(git rev-parse --show-toplevel)"

state_file=".harness/state/gates-passed.diffsha"
head_file=".harness/state/gates-passed.head"
tree_file=".harness/state/gates-passed.tree"

approve() {
  printf '%s\n' '{"decision":"approve"}'
  exit 0
}

block() {
  printf '{\n  "decision": "block",\n  "reason": "%s"\n}\n' "$1"
  exit 0
}

# head_wert — die aufgeloeste SHA von HEAD; `kein-commit` nur auf einem ungeborenen
# Zweig in einem Repo ohne einzigen Commit; jede andere Lage ist ein Git-Fehler (Exit 1).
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

# Schleifen-Schutz: Hat dieser Hook den Stop bereits einmal blockiert
# (stop_hook_active), nicht erneut blockieren — sonst Endlosschleife bei
# dauerhaft rotem Gate.
input="$(cat || true)"
if grep -q '"stop_hook_active"[[:space:]]*:[[:space:]]*true' <<<"$input"; then
  approve
fi

current_head="$(head_wert)"

streng=0
if [ -e .harness/stop-gate-streng ]; then streng=1; fi
if [ "${STOP_GATE_STRENG:-}" = 1 ]; then streng=1; fi

if [ "$streng" -eq 0 ] && [ -e "$head_file" ]; then
  recorded_head="$(cat "$head_file")"
  if [ "$current_head" = "$recorded_head" ]; then approve; fi
fi

if [ -f "$state_file" ]; then
  current="$(bash tools/harness/working-tree-hash.sh)"
  recorded="$(cat "$state_file")"
  if [ "$current" = "$recorded" ]; then approve; fi
fi

# doku_basis <Basis> <Name> — der Doku-Weg gegen eine Basis; kein Unterschied zaehlt als frei.
doku_basis() {
  if basis_versuch "$1" "$2" 1; then approve; fi
}

if [ "$streng" -eq 0 ]; then
  # shellcheck source=tools/repo/doku-weg.sh
  source tools/repo/doku-weg.sh
  if [ -f "$state_file" ]; then
    if [ -f "$tree_file" ]; then doku_basis "$(cat "$tree_file")" "dem geprueften Inhalt"; fi
    if [ -f "$head_file" ]; then doku_basis "$(cat "$head_file")" "dem gestempelten HEAD"; fi
  fi
  if main="$(git rev-parse --verify -q 'refs/remotes/origin/main^{commit}')"; then
    doku_basis "$main" "dem Stand von main"
  fi
fi

if [ ! -f "$state_file" ]; then
  block "No recorded successful make gates run, and HEAD is not a documentation-only change against refs/remotes/origin/main (or strict mode is on). Run \`make gates\`."
fi

block "Repo content is not covered by the last recorded gates run (a new HEAD that changes more than documentation without a gates run, or strict mode via .harness/stop-gate-streng / STOP_GATE_STRENG=1). Run \`make gates\` again."
