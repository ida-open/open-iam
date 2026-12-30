#!/usr/bin/env bash
# e2e-lauf.sh — Laufnachweis eines E2E-Laufs fuer make e2e-report (SPEC-089; ADR-0102 Nr. 1 c)).
# Aufruf: e2e-lauf.sh beginn <komposition> <target> <task> <runId>
#         e2e-lauf.sh ende <komposition> <task> <exit>
# Ablage: build/e2e/<komposition>/<task>/lauf.tsv und darunter junit/ mit den JUnit-Berichten des Gradle-Tasks <task>
# der Referenzanwendung (referenzanwendung/build/test-results/<task>/).
# Zusage: `beginn` entfernt die Ablage des Laufs und die JUnit-Berichte des Tasks und schreibt lauf.tsv mit den Zeilen
# `<feld>\t<wert>`: lauf, target, runtime (die Komposition), runId, commit (HEAD), artifactDigest (`sha256:` vor der
# Ausgabe von tools/harness/working-tree-hash.sh), sauber (`ja`, wenn git status ohne Eintrag ausserhalb
# von stempel/ ist, sonst `nein`; wie in tools/repo/e2e-report.sh) und
# toolVersion (Name der Gradle-Distribution aus dem Wrapper). `ende` kopiert die JUnit-Berichte nach junit/ und haengt
# die Zeile `exit\t<exit>` an. Beim überwachten Embedded-Lauf ergänzt der Runner den Erfolg erst nach seiner
# Abschlussprüfung. Ein Lauf ohne diese Zeile ist unvollständig. Exit 0, sonst 2.
# Kopplung: die Aufrufer tools/repo/durchstich.sh und tools/repo/durchstich-keycloak.sh, der Leser
# tools/repo/e2e-report.sh, die Liste der Laeufe tools/repo/e2e-report/laeufe.tsv und Beispiele und Mutationen in
# tools/repo/e2e-report-selbsttest.sh.
set -euo pipefail

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
die() { echo "e2e-lauf: $*" >&2; exit 2; }

[ $# -ge 1 ] || die "Aufruf: e2e-lauf.sh beginn|ende …"
aufruf="$1"
shift
case "$aufruf" in
beginn)
	[ $# -eq 4 ] || die "Aufruf: e2e-lauf.sh beginn <komposition> <target> <task> <runId>"
	komposition="$1" target="$2" task="$3" run_id="$4"
	;;
ende)
	[ $# -eq 3 ] || die "Aufruf: e2e-lauf.sh ende <komposition> <task> <exit>"
	komposition="$1" task="$2" code="$3"
	;;
*) die "Aufruf: e2e-lauf.sh beginn|ende …" ;;
esac
ablage="$root/build/e2e/$komposition/$task"
junit="$root/referenzanwendung/build/test-results/$task"

if [ "$aufruf" = beginn ]; then
	rm -rf "$ablage" "$junit" || die "die Ablage von $task ist nicht leerbar"
	mkdir -p "$ablage/junit" || die "die Ablage von $task ist nicht anlegbar"
	commit="$(git -C "$root" rev-parse HEAD)" || die "kein Commit"
	status="$(git -C "$root" status --porcelain -- . ':(exclude)stempel')" || die "git status scheitert"
	sauber=ja
	[ -z "$status" ] || sauber=nein
	digest="$(cd "$root" && bash tools/harness/working-tree-hash.sh)" || die "der Hash des Arbeitsbaums scheitert"
	werkzeug="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' "$root/gradle/wrapper/gradle-wrapper.properties")"
	[ -n "$werkzeug" ] || die "die Gradle-Distribution steht nicht im Wrapper"
	printf 'lauf\t%s\ntarget\t%s\nruntime\t%s\nrunId\t%s\ncommit\t%s\nartifactDigest\tsha256:%s\nsauber\t%s\n' \
		"$task" "$target" "$komposition" "$run_id" "$commit" "$digest" "$sauber" >"$ablage/lauf.tsv" ||
		die "lauf.tsv ist nicht schreibbar"
	printf 'toolVersion\t%s\n' "$werkzeug" >>"$ablage/lauf.tsv" || die "lauf.tsv ist nicht schreibbar"
	exit 0
fi

[ -f "$ablage/lauf.tsv" ] || die "$ablage/lauf.tsv fehlt — e2e-lauf.sh beginn"
if [ "$komposition" = embedded ] && [ "$task" = durchstichTest ] && [ "$code" = 0 ]; then
	for file in "$junit"/*.xml; do
		[ -s "$file" ] || die "JUnit-Bericht fehlt"
		cp -- "$file" "$ablage/junit/" || die "JUnit-Bericht nicht kopierbar"
	done
	if [ -n "${OPENIAM_EMBEDDED_CONTROL:-}" ]; then exit 0; fi
elif [ -d "$junit" ]; then
	find "$junit" -maxdepth 1 -name '*.xml' -type f -exec cp {} "$ablage/junit/" \; ||
		die "die JUnit-Berichte von $task sind nicht kopierbar"
fi
printf 'exit\t%s\n' "$code" >>"$ablage/lauf.tsv" || die "lauf.tsv ist nicht schreibbar"
