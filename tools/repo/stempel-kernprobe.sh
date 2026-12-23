#!/usr/bin/env bash
# stempel-kernprobe.sh — Kernprobe von `stempel.sh satz` (SPEC-513 Anm. 6 Nr. 10; ADR-0070, LH-QA-19).
# Aufruf: stempel-kernprobe.sh
# Zusage: Eine Kopie von tools/repo/stempel.sh faehrt in einem gestellten git-Baum den Satz fixtures-stempel-probe mit
# einem Stellvertreter des Laufskripts, der eine Marke setzt und mit einem gestellten Ausgang endet. Je Fall gelten
# Marke, Exit und Stempel danach; die Ausgabe zaehlt nicht.
#   Uebernahme: ohne Stempel faehrt der Satz, bei gleichem Eingang nicht, nach der Aenderung je eines Eingangs wieder.
#   Roter Ausgang: neben einem alten Stempel endet Exit 1 des Laufskripts mit 1, Exit 2, Signal und fehlendes Laufskript
#   mit 2, eine Stichprobe mit Exit 1 mit 1; danach liegt kein Stempel.
# Exit 0: jeder Fall wie erwartet. Exit 1: mindestens ein Fall anders. Exit 2: der Aufbau scheitert.
# Kopplung: repo.mk ruft sie in einer Zeile vor dem Satz, ungestempelt in jedem Lauf. EINGAENGE nennt die Eingaenge des
# Satzes unabhaengig von SATZ_EINGANG in stempel.sh; wer dort einen ergaenzt, ergaenzt ihn hier.
# tools/repo/stempel-probe.sh haelt die Kernprobe gegen Mutationen von stempel.sh.
# Grenze: Sie sieht weder einen Defekt, der allein ausserhalb des gestellten Baums wirkt, noch eine Datei, die ein
# Laufskript ohne Eintrag liest; beides trifft allein ein Lauf, in dem der Satz faehrt. Die Stichprobe mit Exit 2 haelt
# stempel-probe.sh.
set -euo pipefail

wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
fehler=0
faelle=0
trap 'rc=$?; rm -rf "$tmp"; [ "$rc" -eq 0 ] && exit 0; [ "$rc" -eq 1 ] && [ "$fehler" -gt 0 ] && exit 1
	echo "stempel-kernprobe: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT
unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE GIT_PREFIX GIT_OBJECT_DIRECTORY GIT_ALTERNATE_OBJECT_DIRECTORIES
export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null

SATZ=fixtures-stempel-probe
EINGAENGE=(stempel.sh stempel-kernprobe.sh stempel-probe.sh gradle.sh)
t="$tmp/baum"
skripte="$t/tools/repo"
stempel="$t/stempel/$SATZ"

mkdir -p "$skripte" "$t/build/stempel"
git init -q --template= "$t"
printf 'build/\n' >"$t/.gitignore"
for f in "${EINGAENGE[@]}"; do printf '#\n' >"$skripte/$f"; done
cp "$wurzel/tools/repo/stempel.sh" "$skripte/stempel.sh"
cat >"$skripte/stempel-probe.sh" <<LAUF
: >"$tmp/marke"
read -r ausgang <"$tmp/ausgang"
[ "\$ausgang" != signal ] || kill -TERM \$\$
exit "\$ausgang"
LAUF

# fall <Name> <Ausgang des Laufskripts> <gefahren ja|nein> <Exit> <Stempel danach ja|nein>
fall() {
	local rc=0 marke=nein danach=nein
	rm -f "$tmp/marke"
	printf '%s\n' "$2" >"$tmp/ausgang"
	bash "$skripte/stempel.sh" satz "$SATZ" >/dev/null 2>&1 || rc=$?
	[ ! -e "$tmp/marke" ] || marke=ja
	[ ! -e "$stempel" ] || danach=ja
	faelle=$((faelle + 1))
	[ "$marke $rc $danach" != "$3 $4 $5" ] || return 0
	echo "stempel-kernprobe: $1: gefahren $marke, Exit $rc, Stempel $danach; erwartet $3, $4, $5" >&2
	fehler=$((fehler + 1))
}

fall "ohne Stempel" 0 ja 0 ja
fall "gleicher Eingang" 0 nein 0 ja
for f in "${EINGAENGE[@]}"; do
	printf '# geaendert\n' >>"$skripte/$f"
	fall "Eingang $f geaendert" 0 ja 0 ja
done

# Ohne Stempel an dieser Stelle ist schon ein Fall rot; der rote Ausgang braucht einen alten.
if [ -e "$stempel" ]; then
	cp "$stempel" "$tmp/alt"
	printf '%s\tstichprobe\t%s\n' "$SATZ" "$(sed -n 's/^hash //p' "$stempel")" >"$t/build/stempel/saetze"
	fall "Stichprobe mit Exit 1" 1 ja 1 nein
	rm "$t/build/stempel/saetze"
	printf '# rot\n' >>"$skripte/gradle.sh"
	mkdir -p "$t/stempel"
	for paar in 1:1 2:2 signal:2; do
		cp "$tmp/alt" "$stempel"
		fall "geaenderter Eingang, Laufskript endet mit ${paar%:*}" "${paar%:*}" ja "${paar#*:}" nein
	done
	rm "$skripte/stempel-probe.sh"
	cp "$tmp/alt" "$stempel"
	fall "Laufskript fehlt" 0 nein 2 nein
fi

[ "$fehler" -eq 0 ] || exit 1
echo "stempel-kernprobe: PASS; $faelle Faelle"
