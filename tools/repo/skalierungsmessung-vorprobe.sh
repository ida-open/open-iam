#!/usr/bin/env bash
# Die isolierten Gegenproben verwenden denselben Seed und Replikateinstieg wie der Diagnosemodus.

vorprobe_replikat() {
	local fall="$1" signal="$2" id rc=0 worker_rc stoerung="" modul=() aktiv=()
	case "$fall" in
		aus) modul=(-e 'JAVA_TOOL_OPTIONS=--limit-modules=java.se,jdk.crypto.ec') ;;
		ohne-jfr)
			modul=(-e 'JAVA_TOOL_OPTIONS=--limit-modules=java.se,jdk.crypto.ec')
			aktiv=(-e "MESSUNG_MARKEN_LAUF=$fall")
			mkdir "$signal/aufnahme" ;;
		ohne-ziel)
			aktiv=(-e "MESSUNG_MARKEN_LAUF=$fall")
			: >"$signal/aufnahme" ;;
		dump)
			aktiv=(-e "MESSUNG_MARKEN_LAUF=$fall")
			mkdir "$signal/aufnahme" ;;
		*) die "Unbekannte Replikatprobe $fall" ;;
	esac
	id="$("${compose[@]}" run -d -T -e MESSUNG_REPLIKAT=1 -e MESSUNG_SIGNAL="/arbeit/signal/$fall" \
		"${modul[@]}" "${aktiv[@]}" replikat-a)" || die "Replikatprobe $fall startet nicht"
	if [ "$fall" = dump ]; then
		vorprobe_dump_stoeren "$signal" &
		stoerung=$!
	fi
	local modus=an
	[ "$fall" != aus ] || modus=aus
	steuerung messen A 1 1 2 lauf "/arbeit/signal/$fall" "$modus" || rc=$?
	if [ "$fall" = dump ]; then wait "$stoerung" || die "Dump-Störung nicht nach Freigabe wirksam"; fi
	worker_rc="$(docker wait "$id")" || die "Replikatprobe $fall ohne Prozessstatus"
	docker logs "$id"
	docker rm "$id" >/dev/null
	vorprobe_ergebnis "$fall" "$signal" "$rc" "$worker_rc"
	diagnose_export "$signal" "$marken/$fall"
	echo "REPLIKAT-GEGENPROBE $fall steuerung=$rc worker=$worker_rc"
}

vorprobe_dump_stoeren() {
	local signal="$1" bis=$((SECONDS + 30))
	until [ -f "$signal/start" ]; do
		[ "$SECONDS" -lt "$bis" ] && [ ! -f "$signal/stopp" ] || return 1
		sleep 0.01
	done
	mkdir "$signal/aufnahme/marker-1.jfr"
	[ ! -f "$signal/fertig-1" ]
}

vorprobe_ergebnis() {
	local fall="$1" signal="$2" rc="$3" worker_rc="$4"
	case "$fall" in
		aus)
			[ "$rc" -eq 0 ] && [ "$worker_rc" -eq 0 ] && [ ! -e "$signal/aufnahme" ] || die "Aus-Probe fehlerhaft" ;;
		ohne-jfr|ohne-ziel)
			local erwartung='fehler=java.lang.IllegalStateException: JFR nicht verfügbar'
			if [ "$fall" = ohne-ziel ]; then erwartung='fehler=java.nio.file.FileSystemException: .*: Not a directory'; fi
			if [ "$rc" -ne 2 ] || [ "$worker_rc" -eq 0 ] || [ -f "$signal/bereit-1" ] || [ -f "$signal/start" ] ||
				! grep -Exq "$erwartung" "$signal/fertig-1"; then
				die "Aufnahmefehler vor Freigabe nicht erkannt: $fall"
			fi ;;
		dump)
			if [ "$rc" -ne 2 ] || [ "$worker_rc" -ne 0 ] || ! grep -qx 'fehler=-' "$signal/fertig-1" ||
				! grep -qx 'status=FEHLER' "$signal/aufnahme/marker-1.manifest" ||
				! awk -F '\t' 'NR == 2 {digest=$6}
					NR > 1 && $6 == digest && $7 == "PASS" && $14 == 0 && $15 == 0 {ok++}
					END {exit !(NR == 3 && ok == 2)}' "$MESSUNG_ARBEIT/ergebnisse.tsv"; then
				die "Dump-Fehler und fachliches Ergebnis nicht getrennt"
			fi ;;
	esac
}

diag_vorprobe() {
	local fall mutante ursprung="$MESSUNG_ARBEIT/markenvorprobe" rohbeleg="$marken/markenvorprobe"
	mkdir "$marken"
	bash "$root/tools/repo/durchstich-schema.sh" "$MESSUNG_ARBEIT" legacy
	steuerung laden bestand_a 2 || die "Laden der Vorprobe gescheitert"
	steuerung vorbereiten bestand_a lauf || die "Bestandskopie der Markerprobe gescheitert"
	mkdir "$ursprung"
	steuerung markenvorprobe lauf /arbeit/markenvorprobe || die "Markerprobe gescheitert"
	mkdir "$rohbeleg"
	cp "$ursprung"/marker-1.{jfr,manifest} "$rohbeleg/"
	for mutante in fehlender-chunk lesbare-luecke; do
		mkdir "$rohbeleg/$mutante"
		cp "$ursprung/$mutante"/marker-1.{jfr,manifest} "$rohbeleg/$mutante/"
	done
	for fall in aus ohne-jfr ohne-ziel dump; do
		steuerung vorbereiten bestand_a lauf || die "Bestandskopie der Replikatprobe gescheitert"
		mkdir -p "$MESSUNG_ARBEIT/signal/$fall"
		vorprobe_replikat "$fall" "$MESSUNG_ARBEIT/signal/$fall"
	done
}
