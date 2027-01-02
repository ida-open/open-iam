#!/usr/bin/env bash
# klassenauswahl.sh — Auswahl je Testklasse: faehrt allein, was sich geaendert hat, und uebernimmt den Rest (ADR-0249).
# Kein eigener Aufruf; ein Laufskript bindet die Datei ein und ruft in dieser Folge:
#   klassenauswahl_beginnen <ziel> <arbeit> <regelsatz> <freigabe> <modus>
#   <Gradle mit dem Task klassenauswahlVorgabe, Umgebung aus klassenauswahl_beginnen>
#     (OPENIAM_KLASSENAUSWAHL_TASK nennt dem Plugin den Test-Task und setzt das Laufskript)
#   klassenauswahl_waehlen [<compose>[:<compose|skript>...]] [<schema>...]
#   <ist klassenauswahl_offen wahr: Testumgebung starten und den Test-Task fahren, mit klassenauswahl_an wahr unter
#    Aufzeichnung; danach klassenauswahl_gruppen <ereignisse>..., wenn ein Lauf mehrere Testprozesse hat, und
#    klassenauswahl_nachschau <aufzeichnung>..., solange klassenauswahl_nachlauf wahr ist erneut>
#   <Testumgebung abbauen und den Abbau pruefen>
#   klassenauswahl_abschliessen <lauf> <commit> <dienst|-> <abbau|-> <beigaben|-> <ergebnisse[:..]|-> <aufzeichnung...>
# <modus>: auswahl (mit Freigabe), freigabelauf (ohne, allein mit eigener Ablage), voll (Gegenprobe ohne Uebernahme) oder
# aus. <arbeit> ist ein leeres Verzeichnis des Laufs; klassenauswahl_waehlen legt darin laufen, uebernehmen,
# auswahl.tsv und je uebernommene Testklasse uebernommen/<Testklasse>/faelle.tsv samt ihren Beigaben ab.
# OPENIAM_KLASSENAUSWAHL_ABLAGE nennt einen anderen Ort der Eintraege als ${XDG_STATE_HOME:-~/.local/state}/open-iam/klassen.
# Das erste Argument von klassenauswahl_waehlen nennt jede Compose-Datei (.yaml) und jedes Skript, das Dienste startet;
# nennt die Aufzeichnung des Laufs eine weitere Datei dieser Art, ist das Exit 2.
# Hat der Lauf ein eigenes Verzeichnis, legt das Laufskript es samt Inhalt vor klassenauswahl_waehlen an und schreibt
# <arbeit>/orte, je Zeile Ersatz aus der Liste wechselnder Werte und Wert, etwa <lauf>\t/tmp/x; ein Ersatz steht je
# Gruppe einmal. Das Verzeichnis besteht bis nach klassenauswahl_abschliessen.
# zusammen nennt je Zeile Vorgaengerinnen und rote Testklasse in der Folge, in der sie in einer Gruppe fahren. Faehrt ein
# anderer Runner als Gradle, schreibt er reihenfolge: je Testklasse <gruppe>\t<Testklasse> in der Folge des Laufs.
# Jeder Lauf einer Testklasse wirkt auf ihre Eintraege, auch einer ohne Auswahl: Endet er rot, bricht er ab oder gibt es kein
# Urteil je Testklasse, ruft das Laufskript klassenauswahl_verwerfen <ziel> [<datei mit Testklassen>].
# Vor dem ersten Testprozess und vor jedem weiteren mit anderen Testklassen ruft es klassenauswahl_vormerken <ziel>
# [<datei mit Testklassen>], beim geordneten Ende klassenauswahl_erledigt. Endet der Lauf hart, bleibt der Vermerk, und die
# naechste Auswahl des Ziels faehrt die genannten Testklassen.
# klassenauswahl_dateien <regelsatz> nennt alles, was ueber den Vergleich entscheidet; Freigabe, Freigabelauf und der
# Stempel der Einheit benutzen allein diese Aufzaehlung.
# Zusage: Jede Funktion endet mit 0; klassenauswahl_abschliessen mit 1, wenn das Ziel nicht bestanden hat; alles andere
# ist 2, dann gilt kein Ergebnis und entsteht kein Eintrag. klassenauswahl_offen, _an und _nachlauf antworten mit 0 oder 1.
# Kopplung: build-logic openiam.klassenauswahl und openiam.aufzeichnung.Klassenauswahl.

klassenauswahl_wurzel="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"

klassenauswahl_fehler() {
	echo "klassenauswahl: $*" >&2
	return 2
}

# klassenauswahl_dateien <regelsatz>: je Zeile ein Pfad: der Regelsatz, jede Liste und jede Datei unter skripte, die er
# nennt, dieses Skript und das Werkzeug. Der Regelsatz steht relativ zur Wurzel oder absolut; so stehen auch die Listen da. Eine Datei, die fehlt, ist 2.
klassenauswahl_dateien() {
	local satz="$1" vorn="" davor="$klassenauswahl_wurzel/" name wert ort
	local -a namen=() pfade=("$1")
	# Absolut stehen die Pfade der Wurzel voran, relativ beginnen sie an ihr.
	case "$satz" in /*) vorn="$davor" davor="" ;; esac
	while IFS=$'\t' read -r name wert; do
		case "$name" in
		einmalig | wechselnd | ausnahmen | erzeugt) ort="${satz%/*}/" ;;
		skripte) ort="$vorn" ;;
		*) continue ;;
		esac
		[ "$wert" != keine ] || continue
		IFS=, read -r -a namen <<<"$wert"
		for name in "${namen[@]}"; do pfade+=("$ort$name"); done
	done < <(cat "$davor$satz")
	for name in tools/repo/klassenauswahl.sh build-logic/src/main/java/openiam/aufzeichnung \
		build-logic/src/main/kotlin/openiam.klassenauswahl.gradle.kts \
		build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts; do
		pfade+=("$vorn$name")
	done
	for name in "${pfade[@]}"; do
		[ -e "$davor$name" ] || { klassenauswahl_fehler "${name##*/} fehlt, entscheidet aber ueber den Vergleich"; return 2; }
	done
	printf '%s\n' "${pfade[@]}"
}

# klassenauswahl_vermerken <ort> <ziel> <name> <kopf> [<datei>]: schreibt unter <ziel>.offen den Vermerk <name>: <kopf>,
# danach die Testklassen aus <datei>, ohne sie jede des Ziels.
klassenauswahl_vermerken() {
	local ordner="$1/$2.offen" neu
	mkdir -p "$ordner" 2>/dev/null && neu="$(mktemp "$ordner/.neu.XXXXXX" 2>/dev/null)" || return 2
	{ echo "$4" && if [ -n "${5:-}" ]; then cat "$5"; else echo '*'; fi; } >"$neu" && mv -T "$neu" "$ordner/$3"
}

# klassenauswahl_verwerfen <ziel> [<datei>]: entwertet jedes bestandene Ergebnis des Ziels oder allein die der
# Testklassen, die <datei> je Zeile nennt. Es schreibt einen Vermerk ohne Prozess, und die naechste Auswahl loest ihn wie
# den eines harten Endes ein; was eine rote oder wechselnde Testklasse festhaelt, bleibt. Braucht weder Java noch Gradle.
# Ohne Eintraege des Ziels ist nichts zu tun; laesst sich der Vermerk nicht schreiben, ist das 2.
klassenauswahl_verwerfen() {
	local ort="${OPENIAM_KLASSENAUSWAHL_ABLAGE:-${XDG_STATE_HOME:-$HOME/.local/state}/open-iam/klassen}"
	[ -n "${1:-}" ] || { klassenauswahl_fehler "verwerfen: ohne Ziel"; return 2; }
	[ -d "$ort/$1" ] || return 0
	[ -z "${2:-}" ] || [ ! -f "$2" ] || [ -s "$2" ] || return 0
	klassenauswahl_vermerken "$ort" "$1" "verworfen.$$.$(date +%s%N)" "ohne Prozess" "${2:-}" ||
		{ klassenauswahl_fehler "die Eintraege von $1 stehen noch"; return 2; }
	echo "klassenauswahl: bestandene Eintraege von $1 verworfen, der Lauf endete ohne Urteil je Testklasse" >&2
}

# klassenauswahl_erklaert <exit>: wahr, wenn das Ergebnis von klassenauswahl_abschliessen das Ende des Testprozesses
# erklaert: Exit 0, oder eine Testklasse ist rot. Sonst verwirft das Laufskript, was es gefahren hat.
klassenauswahl_erklaert() {
	[ "$1" -eq 0 ] || [ -s "$klassenauswahl_arbeit/rot" ] || {
		echo "klassenauswahl: Exit $1 des Testprozesses, aber keine Testklasse ist rot; kein Ergebnis dieses Laufs gilt" >&2
		return 1
	}
}

# klassenauswahl_vormerken <ziel> [<datei>]: haelt fest, dass dieser Prozess die Testklassen aus <datei> faehrt, ohne sie
# jede des Ziels. Ein neuer Aufruf ersetzt den Vermerk des Prozesses. Laesst er sich nicht schreiben, ist das 2; allein
# ohne Eintraege des Ziels ist dann nichts zu schuetzen.
klassenauswahl_vormerken() {
	local ort="${OPENIAM_KLASSENAUSWAHL_ABLAGE:-${XDG_STATE_HOME:-$HOME/.local/state}/open-iam/klassen}" beginn
	[ -n "${1:-}" ] || { klassenauswahl_fehler "vormerken: ohne Ziel"; return 2; }
	beginn="$(sed 's/.*) //' "/proc/$$/stat" | cut -d' ' -f20)" || return 2
	klassenauswahl_vermerken "$ort" "$1" "$$-$beginn" "$$ $beginn $(cat /proc/sys/kernel/random/boot_id)" "${2:-}" || {
		[ -d "$ort/$1" ] || return 0
		klassenauswahl_fehler "der Vermerk zu $1 laesst sich nicht schreiben"
		return 2
	}
	klassenauswahl_vermerk="$ort/$1.offen/$$-$beginn"
}

# klassenauswahl_erledigt: entfernt den Vermerk dieses Prozesses; ohne Vermerk ist nichts zu tun.
klassenauswahl_erledigt() {
	[ -n "${klassenauswahl_vermerk:-}" ] || return 0
	rm -f "$klassenauswahl_vermerk" || return 2
	rmdir "${klassenauswahl_vermerk%/*}" 2>/dev/null || true
	klassenauswahl_vermerk=""
}

# klassenauswahl_ablage: wahr, wenn sich die Ablage der Eintraege anlegen und beschreiben laesst; sonst faehrt das
# Laufskript jede Testklasse ohne Auswahl und nennt den Grund.
klassenauswahl_ablage() {
	local ort="${OPENIAM_KLASSENAUSWAHL_ABLAGE:-${XDG_STATE_HOME:-$HOME/.local/state}/open-iam/klassen}" probe
	mkdir -p "$ort" 2>/dev/null && probe="$(mktemp -d "$ort/.probe.XXXXXX" 2>/dev/null)" && rmdir "$probe"
}

klassenauswahl_beginnen() {
	local ablage="${XDG_STATE_HOME:-$HOME/.local/state}/open-iam/klassen" wechselnd
	[ "$#" -eq 5 ] || { klassenauswahl_fehler "beginnen: fuenf Angaben erwartet"; return 2; }
	klassenauswahl_ziel="$1" klassenauswahl_arbeit="$2" klassenauswahl_regelsatz="$3" klassenauswahl_freigabe="$4"
	klassenauswahl_modus="$5"
	klassenauswahl_eintraege="$(realpath -m "${OPENIAM_KLASSENAUSWAHL_ABLAGE:-$ablage}")" || return 2
	# Ein Freigabelauf laesst die Eintraege des Benutzers unberuehrt.
	if [ "$5" = freigabelauf ] && [ "$klassenauswahl_eintraege" = "$(realpath -m "$ablage")" ]; then
		klassenauswahl_fehler "ein Freigabelauf braucht OPENIAM_KLASSENAUSWAHL_ABLAGE mit eigener Ablage"
		return 2
	fi
	case "$klassenauswahl_eintraege/" in
	"$klassenauswahl_wurzel"/*) klassenauswahl_fehler "die Ablage der Eintraege liegt im Arbeitsbaum"; return 2 ;;
	esac
	mkdir -p "$2" || return 2
	[ -z "$(ls -A "$2")" ] || { klassenauswahl_fehler "$2 ist nicht leer"; return 2; }
	wechselnd="$(sed -n 's/^wechselnd\t//p' "$3")" || return 2
	klassenauswahl_entscheidend="$(klassenauswahl_dateien "$3" | paste -sd:)" && [ -n "$klassenauswahl_entscheidend" ] || return 2
	export OPENIAM_KLASSENAUSWAHL="$2" OPENIAM_KLASSENAUSWAHL_EINTRAEGE="$klassenauswahl_eintraege"
	export OPENIAM_KLASSENAUSWAHL_WECHSELND="${3%/*}/$wechselnd"
}

# klassenauswahl_java <klasse> <klassenpfad davor|-> <argument>...
klassenauswahl_java() {
	local klasse="$1" davor="$2" java pfad
	shift 2
	java="$(sed -n 's/^java\t//p' "$klassenauswahl_arbeit/werkzeug")/bin/java" || return 2
	pfad="$(sed -n 's/^klassenpfad\t//p' "$klassenauswahl_arbeit/werkzeug")" || return 2
	[ "$davor" = - ] || pfad="$davor:$pfad"
	env -u JAVA_TOOL_OPTIONS "$java" -Xmx1g -XX:+UseSerialGC -cp "$pfad" "openiam.aufzeichnung.$klasse" "$@"
}

klassenauswahl_ruf() {
	local befehl="$1" IFS=:
	shift
	klassenauswahl_java Klassenauswahl - "$befehl" "ziel=$klassenauswahl_ziel" "wurzel=$klassenauswahl_wurzel" \
		"arbeit=$klassenauswahl_arbeit" "eintraege=$klassenauswahl_eintraege" "regelsatz=$klassenauswahl_regelsatz" \
		"dateien=$klassenauswahl_entscheidend" \
		"compose=$klassenauswahl_compose" "schemata=${klassenauswahl_schemata[*]:--}" "$@"
}

klassenauswahl_waehlen() {
	local testklassen
	klassenauswahl_compose="${1:--}"
	klassenauswahl_schemata=("${@:2}")
	IFS=: read -r -a testklassen <"$klassenauswahl_arbeit/testklassen" || [ "${#testklassen[@]}" -gt 0 ] || return 2
	# Ein Laufskript, das seinen Bestand selbst ermittelt, legt ihn vorher ab.
	if [ ! -f "$klassenauswahl_arbeit/bestand" ]; then
		klassenauswahl_java Bestand "$(cat "$klassenauswahl_arbeit/klassenpfad")" "$klassenauswahl_arbeit/bestand" \
			"${testklassen[@]}" || return 2
	fi
	klassenauswahl_ruf waehlen "modus=$klassenauswahl_modus" "freigabe=$klassenauswahl_freigabe" || return 2
}

klassenauswahl_offen() { [ -s "$klassenauswahl_arbeit/laufen" ]; }
klassenauswahl_an() { grep -qx $'uebernahme\tan' "$klassenauswahl_arbeit/zustand"; }
klassenauswahl_nachlauf() { [ -s "$klassenauswahl_arbeit/nachlauf" ]; }

# Danach nennt uebernehmen auch die schon gefahrenen: Der Nachlauf faehrt allein, was nachlauf nennt.
klassenauswahl_nachschau() {
	local IFS=:
	klassenauswahl_ruf nachschau "aufzeichnungen=${*:--}" || return 2
	if klassenauswahl_nachlauf; then
		grep -vxFf "$klassenauswahl_arbeit/nachlauf" "$klassenauswahl_arbeit/bestand" \
			>"$klassenauswahl_arbeit/uebernehmen" || [ "$?" -eq 1 ] || return 2
	fi
}

# klassenauswahl_gruppen <ereignisse>...: je Testprozess eine Datei, je Zeile Art, Fall, Testklasse, Name und Zeit durch
# Tabulator getrennt. Die Folge ihrer Zeilen `start` ist die Folge der Testklassen in dieser Gruppe; eine innere gehoert
# zu der aeusseren, wenn der Bestand sie nicht selbst nennt.
klassenauswahl_gruppen() {
	local datei nummer
	: >>"$klassenauswahl_arbeit/gruppen" || return 2
	nummer="$(cut -f1 "$klassenauswahl_arbeit/gruppen" | sort -u | wc -l)" || return 2
	for datei in "$@"; do
		nummer=$((nummer + 1))
		awk -F'\t' -v OFS='\t' -v gruppe="$nummer" '
			FNR == NR { bestand[$0] = 1; next }
			$1 == "start" {
				klasse = $3
				while (!(klasse in bestand) && sub(/\$[^$]*$/, "", klasse)) { }
				if (!(klasse in bestand)) { print "unbekannte Testklasse " $3 > "/dev/stderr"; fehler = 1; exit }
				if (!gesehen[klasse]++) print gruppe, klasse
				zeilen++
			}
			END { exit fehler || !zeilen }' "$klassenauswahl_arbeit/bestand" "$datei" \
			>>"$klassenauswahl_arbeit/gruppen" || { klassenauswahl_fehler "gruppen: $datei nennt keine Folge"; return 2; }
	done
}

klassenauswahl_abschliessen() {
	local lauf="$1" commit="$2" dienst="$3" abbau="$4" beigaben="$5" ergebnisse="$6" rc=0 IFS=:
	shift 6
	klassenauswahl_ruf abschliessen "lauf=$lauf" "commit=$commit" "dienst=$dienst" "abbau=$abbau" \
		"beigaben=$beigaben" "ergebnisse=$ergebnisse" "aufzeichnungen=${*:--}" || rc=$?
	case "$rc" in 0 | 1) return "$rc" ;; *) return 2 ;; esac
}
