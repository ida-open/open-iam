#!/usr/bin/env bash
# angriff.sh <name> <setup.sh|-> <mutation.sh> [lauf: test|arch|keiner]
# setup laeuft im Klon und wird committet; gruener Grundlauf; Stempel aller Einheiten; Mutation; Hashes; Lauf.
set -uo pipefail
S=/tmp/claude-1000/-Development-open-iam/5ef2dd97-ee69-4652-b7a8-aeff0e0302f1/scratchpad/stempel
name="$1"; setup="$2"; mutation="$3"; [ "$setup" = - ] || setup="$(realpath "$setup")"; mutation="$(realpath "$mutation")"; lauf="${4:-test}"
out=$S/out/$name; rm -rf "$out"; mkdir -p "$out"
K=$($S/bin/neu.sh "$name") || exit 2
cd "$K"
if [ "$setup" != - ]; then bash "$setup" >"$out/setup.log" 2>&1; git add -A; git commit -qm setup; fi
st() { bash $S/skripte/stempel.sh -C "$K" "$@"; }
grund=0
if [ "$lauf" = test ]; then bash tools/repo/gradle.sh test >"$out/grund.log" 2>&1 || grund=$?; fi
if [ "$lauf" = arch ]; then A_CHECK_REF=ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7 bash tools/repo/architecture-check.sh "$K" >"$out/grund.log" 2>&1 || grund=$?; fi
echo "grundlauf exit: $grund" >"$out/bericht.txt"
st hashes >"$out/vorher"
STEMPEL_DATEIEN=mit-neuen st hashes >"$out/vorher-mn"
for e in $(st einheiten); do st schreibe "$e" "$out/stempel"; done
bash "$mutation" >"$out/mutation.log" 2>&1
echo "git status: $(git status --short | tr '\n' ' ')" >>"$out/bericht.txt"
st hashes >"$out/nachher" 2>"$out/nachher.err"
STEMPEL_DATEIEN=mit-neuen st hashes >"$out/nachher-mn" 2>>"$out/nachher.err"
geaendert() { awk 'NR==FNR{a[$1]=$2;next}{if(a[$1]!=$2)print $1}' "$1" "$2" | tr '\n' ' '; }
echo "hash geaendert (versioniert): $(geaendert "$out/vorher" "$out/nachher")" >>"$out/bericht.txt"
echo "hash geaendert (mit-neuen): $(geaendert "$out/vorher-mn" "$out/nachher-mn")" >>"$out/bericht.txt"
for e in $(st einheiten); do echo "$e $(st entscheide "$e" "$out/stempel")"; done >"$out/entscheidung"
echo "uebernehmen: $(grep -c uebernehmen "$out/entscheidung") von $(wc -l <"$out/entscheidung")" >>"$out/bericht.txt"
s=0
if [ "$lauf" = test ]; then
  bash tools/repo/gradle.sh test >"$out/lauf.log" 2>&1 || s=$?
  echo "lauf exit: $s; FAILED: $(sed -n 's/^> Task \(:[^ ]*\) FAILED$/\1/p' "$out/lauf.log" | tr '\n' ' ')" >>"$out/bericht.txt"
  for t in $(sed -n 's/^> Task \(:[^ ]*\) FAILED$/\1/p' "$out/lauf.log"); do
    for e in $(grep uebernehmen "$out/entscheidung" | awk '{print $1}' | grep '^test-'); do
      [ "$(st task "$e")" = "$t" ] && echo "BEFUND: $e uebernommen, $t FAILED" >>"$out/bericht.txt"
    done
  done
fi
if [ "$lauf" = arch ]; then
  A_CHECK_REF=ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7 bash tools/repo/architecture-check.sh "$K" >"$out/lauf.log" 2>&1 || s=$?
  echo "architecture-check exit: $s; $(grep -E '^architecture-check: (FAIL|ERROR)' "$out/lauf.log" | head -3 | tr '\n' ';')" >>"$out/bericht.txt"
  grep -q '^architecture-check uebernehmen' "$out/entscheidung" && [ "$s" != 0 ] && echo "BEFUND: architecture-check uebernommen, Exit $s" >>"$out/bericht.txt"
fi
cat "$out/bericht.txt"
