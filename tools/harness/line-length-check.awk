# line-length-check.awk — meldet Prosazeilen ueber max Zeichen in Markdown-Dateien.
#
# Aufruf nur ueber tools/harness/line-length-check.sh; der Wrapper setzt LC_ALL=C, die Schwelle
# und den Pruefbereich.
#
# Zusage: Eine Zeile zaehlt in Unicode-Codepunkten ohne Zeilenende (ein abschliessendes CR
# zaehlt nicht mit). Gezaehlt wird byteweise unter LC_ALL=C: die Folgebytes eines UTF-8-Zeichens
# (0x80-0xBF) fallen vor der Laengenmessung weg. Voraussetzung ist UTF-8-Text.
#
# Ausnahmen, feste Regeln dieses Programms (kein Marker im Text):
#   1. Zeilen in einem umzaeunten Code-Block (``` oder ~~~, auch Mermaid), Zaunzeilen eingeschlossen;
#      der Block endet an einer Zaunzeile desselben Zeichens, mindestens so lang wie die oeffnende.
#   2. Ueberschriften (bis zu drei Leerzeichen, dann 1 bis 6 Rauten und Leerraum oder Zeilenende).
#   3. Tabellenzeilen (erstes Zeichen nach Einrueckung ist |).
#   4. Link-Referenzdefinitionen ([marke]: ziel).
#   5. Zeilen, die ausser Einrueckung, oeffnenden Klammern oder Hervorhebungszeichen davor und
#      schliessenden Klammern oder Satzzeichen danach genau ein Element tragen: einen Inline-Code-Span,
#      einen Markdown-Link [text](ziel), einen Autolink <https://...> oder eine blanke URL.
#
# Ausgabe: je Befund "datei:zeile: laenge Zeichen (hoechstens max)"; mit probe=1 nur die
# Zeilennummer. Die letzte Zeile ist immer "__ENDE__ <anzahl>": fehlt sie, ist der Lauf nicht
# bis zum Ende gekommen. Exit 1 bei mindestens einem Befund, sonst 0.

function zeichen(s) {
	gsub(/[\200-\277]/, "", s)
	return length(s)
}

BEGIN {
	if (max == "") max = 120
	befunde = 0
	vor = "^[ \t]*[([{\"'*_]*"
	nach = "[])}.,;:!?\"'*_]*[ \t]*$"
	code1 = "`[^`]+`"
	code2 = "``([^`]|`[^`])+``"
	link = "!?\\[[^]]*\\]\\([^ \t()]+\\)"
	autolink = "<https?://[^ \t<>]+>"
	url = "https?://[^ \t]+"
	element = vor "(" code1 "|" code2 "|" link "|" autolink "|" url ")" nach
}

FNR == 1 { zaun = "" }

{
	zeile = $0
	sub(/\r$/, "", zeile)
}

zaun != "" {
	if (zeile ~ /^[ \t]*(```+|~~~+)[ \t]*$/) {
		z = zeile
		gsub(/[ \t]/, "", z)
		if (substr(z, 1, 1) == substr(zaun, 1, 1) && length(z) >= length(zaun)) zaun = ""
	}
	next
}

zeile ~ /^[ \t]*(```+|~~~+)/ {
	match(zeile, /(```+|~~~+)/)
	zaun = substr(zeile, RSTART, RLENGTH)
	next
}

{
	n = zeichen(zeile)
	if (n <= max) next
	if (zeile ~ /^ ? ? ?#+([ \t]|$)/ && zeile !~ /^ ? ? ?#######/) next
	if (zeile ~ /^[ \t]*\|/) next
	if (zeile ~ /^ ? ? ?\[[^]]+\]:[ \t]*[^ \t]+[ \t]*$/) next
	if (zeile ~ element) next
	befunde++
	if (probe == 1) print FNR
	else printf "%s:%d: %d Zeichen (hoechstens %d)\n", FILENAME, FNR, n, max
}

END {
	print "__ENDE__ " befunde
	exit (befunde > 0) ? 1 : 0
}
